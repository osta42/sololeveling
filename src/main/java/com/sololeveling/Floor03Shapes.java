package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

/** What is carved for floor 3 (docs/floors/03-instrument-works.md, "Carved models"): the hall's machines and the three kinds of hands. */
final class Floor03Shapes {
   /** Stacks of crates: x, y, z, how many blocks high; each three by three. */
   static final int[][] CRATES = {{-11, 4, 49, 3}, {-12, 4, 41, 2}, {10, 4, 50, 3}, {11, 4, 39, 2}, {25, 0, 33, 2}};
   /** The posts at the third belt: lantern, saw, hook, needle, and the one with nothing to give. */
   static final int[] STATIONS = {-32, -16, 0, 16, 24};
   /** Racks of dividers that are only dividers. */
   static final int[][] RACKS = {{6, 14}, {20, 13}, {10, 6}};
   /** Pieces lying on each belt, eight blocks apart. */
   static final int[] LOADS = {14, 14, 12};
   /** Lengths of the fifth arm, in blocks, and how high its shoulder lies. */
   static final double UPPER = 2.1, FORE = 2.2, SHOULDER = 0.75;

   private static final Sculpt.Mat HOT = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xff5a36), HOTTER = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xffa05a), STRAW = Sculpt.mat(Sculpt.GLOW, 1.6, 0, 0xe0b050),
      REDLAMP = Sculpt.mat(Sculpt.GLOW, 5, 0, 0xff3a24), SCALE = Sculpt.mat(Sculpt.ROCK, 0, 0, 0x5a2a20, 0x46211b, 0x6b3325),
      VERD = Sculpt.mat(Sculpt.METAL, 0, .5, 0x477a6b, 0x3f6d60, 0x528a79), COPPER = Sculpt.mat(Sculpt.METAL, 0, .5, 0x94593a, 0x834e32, 0xa56a47),
      DEAD = Sculpt.mat(Sculpt.METAL, 0, .3, 0x3b3642, 0x332f39, 0x443e4c), HAY = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xb0954f, 0x9a8142, 0xc4a95f),
      PAPER = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xd2c6aa, 0xc4b89c, 0xdfd4ba), ASH = Sculpt.mat(Sculpt.PLANK, 0, .1, 0x8a6a42, 0x7c5e39, 0x98764b);

   private Floor03Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "caliper" -> caliper(s);
         case "journeyman" -> journeyman(s);
         case "walkingpress" -> walkingPress(s);
         case "rivet" -> {
            s.bone("rivet", "root", v(0, 2, 0));
            s.limb(v(0, 0, 0), v(0, 5, 0), 2.4, HOT);
            s.disc(v(0, 5.4, 0), v(0, 1, 0), 2.6, 1.6, 4, HOTTER);
            s.disc(v(0, 6.6, 0), v(0, 1, 0), 1.7, .9, 3, HOT);
            s.box(-1.4, -.4, -1.4, 1.4, .8, 1.4, SCALE);
            // where it lies, the floor glows
            s.bone("spot", "root", v(0, 0, 0));
            for (int i = 0; i < 9; i++) {
               double a = i * 2.4, r = 4 + 9 * hash(i, 4, 4);
               s.bar(v(Math.cos(a) * 2, .5, Math.sin(a) * 2), v(Math.cos(a) * r, .4 + i * .03, Math.sin(a) * r), v(-Math.sin(a), 0, Math.cos(a)), 1 + 1.6 * hash(i, 1, 4), .2, i % 3 == 0 ? HOTTER : HOT);
            }
         }
         case "grip" -> s.box(-.5, 0, -.5, .5, 1, .5, Sculpt.IRON);
         case "hall" -> hall(s);
         default -> {
         }
      }
   }

   // ================================================================ the hands

   /** Measuring dividers that walk: a sharp letter A with one dial. */
   private static void caliper(SculptProps s) {
      s.bone("body", "root", v(0, 32, 0));
      s.bone("head", "body", v(0, 32, 0));
      // the hinge: plates before and behind, a bolt through them
      s.disc(v(0, 32, 0), v(0, 0, 1), 3.4, 5.2, 5, Sculpt.OLDBRASS);
      s.disc(v(0, 32, 2.9), v(0, 0, 1), 4.7, 1.1, 7, Sculpt.BRASS);
      s.disc(v(0, 32, -2.9), v(0, 0, 1), 4.2, 1, 6, Sculpt.BRASS);
      s.disc(v(0, 32, -3.6), v(0, 0, 1), 1.7, 1.2, 3, Sculpt.IRON);
      s.ring(v(0, 32, 3.6), v(0, 0, 1), 4.3, .7, 1.1, 14, Sculpt.OLDBRASS, 0);
      // the handle dividers are held by
      s.limb(v(0, 36, 0), v(0, 39.4, 0), 2, Sculpt.OLDBRASS);
      s.disc(v(0, 37.2, 0), v(0, 1, 0), 1.9, .8, 4, Sculpt.BRASS);
      s.limb(v(0, 39.2, 0), v(0, 42, 0), 1.3, Sculpt.IRON);
      s.disc(v(0, 42.2, 0), v(0, 1, 0), 1.6, 1.1, 4, Sculpt.BRASS);
      // the arc with its scale, fast to the hinge by a stem
      for (int i = 0; i < 9; i++) {
         double a = Math.toRadians(-62 + 15.5 * i - 90 + 0), b = Math.toRadians(-62 + 15.5 * (i + 1) - 90);
         if (i == 8) {
            continue;
         }
         s.bar(v(Math.cos(a) * 14, 32 + Math.sin(a) * 14, 0), v(Math.cos(b) * 14, 32 + Math.sin(b) * 14, 0), v(0, 0, 1), 1.1, 1, Sculpt.BRASS);
         s.bar(v(Math.cos(a) * 13.6, 32 + Math.sin(a) * 13.6, .75), v(Math.cos(a) * (i % 2 == 0 ? 11.8 : 12.5), 32 + Math.sin(a) * (i % 2 == 0 ? 11.8 : 12.5), .75), v(0, 0, 1), .4, .4, Sculpt.STEEL);
      }
      s.limb(v(0, 28, -1.2), v(0, 17.8, -.4), .8, Sculpt.OLDBRASS);
      s.disc(v(0, 18, .9), v(0, 0, 1), 1.5, 1.2, 4, Sculpt.IRON);
      // its one eye
      s.bone("eye", "head", v(0, 32, 3.6));
      s.disc(v(0, 32, 3.7), v(0, 0, 1), 3.5, .5, 6, Sculpt.AMBER);
      s.bone("dial", "head", v(0, 32, 4));
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.limb(v(Math.cos(a) * 2.5, 32 + Math.sin(a) * 2.5, 4.1), v(Math.cos(a) * 3.4, 32 + Math.sin(a) * 3.4, 4.1), .35, Sculpt.HOOD);
      }
      s.bone("needle", "head", v(0, 32, 4.4));
      s.bar(v(0, 31, 4.4), v(0, 35, 4.4), v(1, 0, 0), .7, .3, Sculpt.HOOD);
      s.disc(v(0, 32, 4.5), v(0, 0, 1), .8, .5, 3, Sculpt.BRASS);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         double[] top = v(side * .9, 32, side * .9), knee = v(side * 5.6, 15.5, side * .5), tip = v(side * 9.2, 0, 0);
         s.bone("leg" + n, "body", top);
         for (int q = -1; q <= 1; q += 2) {
            // two blades with air between them
            s.bar(v(side * 1.2, 31, side * .9 + q * .95), v(knee[0], knee[1], knee[2] + q * .95), v(1, .3, 0), 2.5, .6, Sculpt.STEEL);
         }
         for (int i = 1; i < 4; i++) {
            double[] p = mix(top, knee, i / 4.0 + .05);
            s.limb(v(p[0], p[1], p[2] - 1.7), v(p[0], p[1], p[2] + 1.7), .9, Sculpt.BRASS);
         }
         s.bar(mix(top, knee, .55), mix(top, knee, .74), v(1, .3, 0), 3.1, 2.9, Sculpt.LEATHER);
         s.bone("shin" + n, "leg" + n, knee);
         s.disc(knee, v(0, 0, 1), 2.1, 3.4, 4, Sculpt.IRON);
         s.disc(knee, v(0, 0, 1), 1.1, 4.4, 3, Sculpt.BRASS);
         double[] low = mix(knee, tip, .55);
         s.bar(knee, low, v(1, .2, 0), 1.9, 1.5, Sculpt.STEEL);
         s.limb(mix(knee, tip, .3), mix(knee, tip, .42), 2.5, Sculpt.OLDBRASS);
         // the thumbscrew that sets the point
         s.limb(mix(knee, tip, .5), v(low[0] + side * 3, low[1] + .6, low[2]), .7, Sculpt.IRON);
         s.disc(v(low[0] + side * 3.2, low[1] + .7, low[2]), v(1, .2, 0), 1.3, .7, 3, Sculpt.BRASS);
         s.limb(mix(knee, tip, .5), mix(knee, tip, .62), 2.2, Sculpt.BRASS);
         s.shard(mix(knee, tip, .58), tip, 1.6, Sculpt.STEEL);
      }
   }

   /** A works hand: a barrel of a body and a lamp where a head should be. */
   private static void journeyman(SculptProps s) {
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         double[] hip = v(side * 3.9, 15, 0), knee = v(side * 4.4, 8, .8), foot = v(side * 4.6, 2, -.2);
         s.bone("leg" + n, "root", hip);
         s.limb(hip, knee, 3.4, Sculpt.IRON);
         s.limb(mix(hip, knee, .2), mix(hip, knee, .7), 4.1, Sculpt.LEATHER);
         s.disc(knee, v(1, 0, 0), 2.2, 3.8, 4, Sculpt.OLDBRASS);
         s.bone("shin" + n, "leg" + n, knee);
         s.limb(knee, foot, 2.6, Sculpt.IRON);
         s.limb(v(side * 4.5, 7, -1.4), v(side * 4.6, 2.6, -1.9), .8, Sculpt.STEEL);
         s.box(side * 4.6 - 2.4, 0, -2.8, side * 4.6 + 2.4, 1.2, 4.6, Sculpt.BLACK);
         s.box(side * 4.6 - 2.1, 1.1, -2.5, side * 4.6 + 2.1, 3.3, 2.4, Sculpt.IRON);
         s.box(side * 4.6 - 2.2, 1, 2.2, side * 4.6 + 2.2, 2.5, 4.3, Sculpt.OLDBRASS);
      }
      s.bone("body", "root", v(0, 15, 0));
      s.disc(v(0, 14.2, 0), v(0, 1, 0), 5.2, 2.4, 6, Sculpt.IRON);
      // the barrel: staves with a belly, and hoops
      double[] ys = {15, 20, 26.5, 32.5}, rs = {5.6, 7, 7.5, 6.6};
      for (int k = 0; k < 3; k++) {
         s.disc(v(0, (ys[k] + ys[k + 1]) / 2, 0), v(0, 1, 0), Math.min(rs[k], rs[k + 1]) * .86, ys[k + 1] - ys[k], 5, Sculpt.HOOD);
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12, c = Math.cos(a), d = Math.sin(a);
            s.bar(v(c * rs[k], ys[k], d * rs[k] * .86), v(c * rs[k + 1], ys[k + 1], d * rs[k + 1] * .86), v(-d, 0, c), rs[k + 1] * .47, .9 + (i & 1) * .25, (i & 1) == 0 ? Sculpt.IRON : Sculpt.OLDBRASS);
         }
      }
      for (double y : new double[] {16.2, 23, 30.8}) {
         double r = y < 17 ? 6.4 : y < 24 ? 7.9 : 7.5;
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12, b = Math.PI * 2 * (i + 1) / 12;
            s.bar(v(Math.cos(a) * r, y, Math.sin(a) * r * .87), v(Math.cos(b) * r, y, Math.sin(b) * r * .87), v(0, 1, 0), 1.2, .7, Sculpt.BRASS);
         }
      }
      // a plate that can fall off: the hide
      s.bone("plate", "body", v(0, 30, -7));
      s.box(-3.6, 22, -8.4, 3.6, 31.4, -7.3, Sculpt.OLDBRASS);
      s.box(-2.8, 23, -8.9, 2.8, 30.4, -8.2, Sculpt.IRON);
      for (int i = 0; i < 4; i++) {
         s.disc(v(i < 2 ? -3 : 3, i % 2 == 0 ? 22.8 : 30.6, -8.6), v(0, 0, 1), .6, .6, 3, Sculpt.BRASS);
      }
      s.bone("apron", "body", v(0, 26, 7));
      s.bar(v(0, 31, 6.6), v(0, 17.5, 7.6), v(1, 0, 0), 8.6, .7, Sculpt.LEATHER);
      s.bar(v(0, 24, 7.9), v(0, 19.6, 8.2), v(1, 0, 0), 6, .8, Sculpt.HOOD);
      for (int i = 0; i < 4; i++) {
         // its own rivets, cold
         s.limb(v(-2.1 + i * 1.4, 23.2, 8.4), v(-2.1 + i * 1.4, 25 + (i & 1) * .5, 8.4), .8, i == 2 ? Sculpt.BRASS : Sculpt.STEEL);
      }
      s.bar(v(-3.6, 30.6, 6.9), v(-6.4, 35, 2), v(1, 0, .4), 1.4, .6, Sculpt.LEATHER);
      s.bar(v(3.6, 30.6, 6.9), v(6.4, 35, 2), v(1, 0, -.4), 1.4, .6, Sculpt.LEATHER);
      s.bone("skirt", "apron", v(0, 17.5, 7.4));
      for (int i = -1; i <= 1; i++) {
         s.bar(v(i * 2.8, 18, 7.5 - Math.abs(i) * .3), v(i * 3.3, 6 + 2.4 * hash(i + 2, 6, 6), 7.9 - Math.abs(i) * .5), v(1, 0, 0), 3, .6, i == 0 ? Sculpt.LEATHER : Sculpt.HOOD);
      }
      s.bone("body", "", null);
      // shoulders
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 4, 33.4, 0), v(side * 9.4, 32.4, 0), 4.6, Sculpt.IRON);
      }
      s.disc(v(0, 33.6, 0), v(0, 1, 0), 6.4, 1.6, 7, Sculpt.OLDBRASS);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), d = Math.sin(a);
         // a collar, open in front
         if (d < .8) {
            s.bar(v(c * 4.3, 34, d * 3.9), v(c * 5.4, 37.4 - d * 1.2, d * 4.9), v(-d, 0, c), 3, .7, i % 2 == 0 ? Sculpt.OLDBRASS : Sculpt.BRASS);
         }
      }
      // a small flue on its back
      s.limb(v(3, 32, -6), v(3.6, 40.5, -7.4), 1.7, Sculpt.IRON);
      s.disc(v(3.7, 40.8, -7.5), v(0, 1, -.1), 1.5, .8, 4, Sculpt.OLDBRASS);
      s.bone("lamp", "body", v(0, 35, 0));
      s.disc(v(0, 35, 0), v(0, 1, 0), 2.9, 1, 5, Sculpt.BRASS);
      for (int i = 0; i < 4; i++) {
         double x = i < 2 ? -2.1 : 2.1, z = i % 2 == 0 ? -2.1 : 2.1;
         s.limb(v(x, 35.4, z), v(x, 41.2, z), .55, Sculpt.OLDBRASS);
      }
      s.disc(v(0, 41.5, 0), v(0, 1, 0), 3, .8, 5, Sculpt.BRASS);
      s.disc(v(0, 42.4, 0), v(0, 1, 0), 1.9, 1, 4, Sculpt.OLDBRASS);
      s.ring(v(0, 44, 0), v(0, 0, 1), 1.2, .4, .5, 8, Sculpt.IRON, 0);
      s.bone("flame", "lamp", v(0, 36, 0));
      s.box(-1.7, 35.6, -1.7, 1.7, 41, 1.7, Sculpt.AMBER);
      s.box(-.7, 36.4, -1.85, .7, 39.6, 1.85, Sculpt.LAMP);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         double[] sh = v(side * 10, 32, 0), el = v(side * 12, 22.5, .6), wr = v(side * 11.2, 14, 4.4);
         s.bone("arm" + n, "body", sh);
         s.disc(v(side * 10, 32.4, 0), v(side, .35, 0), 4.3, 2.2, 6, Sculpt.BRASS);
         s.disc(v(side * 11.2, 32.9, 0), v(side, .35, 0), 2.8, 1.4, 5, Sculpt.OLDBRASS);
         s.disc(v(side * 12.1, 33.2, 0), v(side, .35, 0), 1, 1, 3, Sculpt.IRON);
         s.limb(sh, el, 3, Sculpt.IRON);
         s.limb(mix(sh, el, .42), mix(sh, el, .8), 3.7, Sculpt.LEATHER);
         s.bone("fore" + n, "arm" + n, el);
         s.disc(el, v(1, 0, 0), 2.1, 4, 4, Sculpt.OLDBRASS);
         s.limb(el, wr, 2.7, Sculpt.IRON);
         s.limb(mix(el, wr, .3), mix(el, wr, .85), 3.5, Sculpt.LEATHER);
         s.limb(mix(el, wr, .82), mix(el, wr, .94), 4, Sculpt.BRASS);
         double[] palm = v(wr[0], wr[1] - 1.8, wr[2] + 1.4);
         s.limb(wr, palm, 3, Sculpt.HOOD);
         for (int i = 0; i < 3; i++) {
            s.limb(v(palm[0] - 1.1 + i * 1.1, palm[1] - .2, palm[2] + .9), v(palm[0] - 1.1 + i * 1.1, palm[1] - 1.9, palm[2] - .2), .95, Sculpt.IRON);
         }
         if (side > 0) {
            // the square hammer, its shaft forward
            s.bone("hammer", "foreR", palm);
            s.limb(v(palm[0], palm[1] - .8, palm[2] - 4), v(palm[0], palm[1] - .8, palm[2] + 12.4), 1.3, ASH);
            s.limb(v(palm[0], palm[1] - .8, palm[2] - 4.6), v(palm[0], palm[1] - .8, palm[2] - 3), 1.8, Sculpt.OLDBRASS);
            double z = palm[2] + 11.4, y = palm[1] - .8;
            s.box(palm[0] - 2.2, y - 3.4, z - 2.2, palm[0] + 2.2, y + 3.4, z + 2.2, Sculpt.IRON);
            s.box(palm[0] - 2.7, y - 5, z - 2.7, palm[0] + 2.7, y - 3.2, z + 2.7, Sculpt.STEEL);
            s.box(palm[0] - 2.7, y + 3.2, z - 2.7, palm[0] + 2.7, y + 5, z + 2.7, Sculpt.STEEL);
            s.box(palm[0] - 2.4, y - .7, z - 2.4, palm[0] + 2.4, y + .7, z + 2.4, Sculpt.BRASS);
         } else {
            for (int q = -1; q <= 1; q += 2) {
               s.bone(q < 0 ? "tongA" : "tongB", "foreL", v(palm[0], palm[1] - .8, palm[2] + 2));
               s.limb(v(palm[0] - q * 1.1, palm[1] - .8, palm[2] - 5), v(palm[0], palm[1] - .8, palm[2] + 2), .9, Sculpt.IRON);
               s.limb(v(palm[0], palm[1] - .8, palm[2] + 2), v(palm[0] + q * 2, palm[1] - .8, palm[2] + 5), 1, Sculpt.IRON);
               s.limb(v(palm[0] + q * 2, palm[1] - .8, palm[2] + 5), v(palm[0] + q * .9, palm[1] - .8, palm[2] + 9.4), 1, Sculpt.STEEL);
            }
            s.bone("foreL", "", null);
            s.disc(v(palm[0], palm[1] - .8, palm[2] + 2), v(0, 1, 0), 1, 1.6, 3, Sculpt.BRASS);
            s.bone("hot", "foreL", v(palm[0], palm[1] - .8, palm[2] + 9));
            s.limb(v(palm[0], palm[1] - 2.4, palm[2] + 8.8), v(palm[0], palm[1] + 1.4, palm[2] + 8.8), 1.5, HOT);
            s.disc(v(palm[0], palm[1] + 1.8, palm[2] + 8.8), v(0, 1, 0), 1.6, .9, 3, HOTTER);
            // a casting straight off the belt, its crust still on it
            double cx = palm[0], cy = palm[1] - .8, cz = palm[2] + 12.5;
            s.bone("cast", "foreL", v(cx, cy, cz - 3.5));
            s.box(cx - 5.2, cy - 3, cz - 3.4, cx + 5.2, cy + 3, cz + 3.4, HOT);
            s.box(cx - 3.4, cy - 4.2, cz - 2.4, cx + 3.4, cy + 4.2, cz + 2.4, HOTTER);
            s.box(cx - 6.1, cy - 3.5, cz - 3.9, cx - 3.8, cy + 3.5, cz + 3.9, SCALE);
            s.box(cx + 3.8, cy - 3.5, cz - 3.9, cx + 6.1, cy + 3.5, cz + 3.9, SCALE);
            s.disc(v(cx, cy, cz + 3.6), v(0, 0, 1), 2.4, 1.2, 5, SCALE);
            s.disc(v(cx, cy, cz + 4), v(0, 0, 1), 1.3, 1, 4, HOTTER);
         }
      }
   }

   /** A press that has left the line: a table with a fist in it. */
   private static void walkingPress(SculptProps s) {
      s.bone("body", "root", v(0, 42, 0));
      // the bed plate the legs hang from, the crown in three steps
      s.box(-19, 41, -16, 19, 45, 16, Sculpt.BLACK);
      s.box(-20.4, 42, -17.4, 20.4, 44, 17.4, VERD);
      s.box(-16.6, 45, -13.6, 16.6, 52, 13.6, Sculpt.BLACK);
      s.box(-17.6, 50.6, -14.6, 17.6, 52.6, 14.6, VERD);
      s.box(-11.5, 52.4, -10, 11.5, 60, 10, Sculpt.BLACK);
      s.box(-12.6, 58.4, -11, 12.6, 60.4, 11, VERD);
      s.disc(v(0, 61.4, 0), v(0, 1, 0), 6, 2, 7, Sculpt.OLDBRASS);
      s.disc(v(0, 62.8, 0), v(0, 1, 0), 3.4, 1.4, 5, Sculpt.IRON);
      for (int i = 0; i < 14; i++) {
         // bolts along the front and back
         double x = -17.2 + (i % 7) * 5.73, z = i < 7 ? 17.6 : -17.6;
         s.disc(v(x, 43, z), v(0, 0, 1), .8, .9, 3, Sculpt.BRASS);
      }
      for (int side = -1; side <= 1; side += 2) {
         // ribs on the crown's sides, a rail over them
         for (int i = -1; i <= 1; i++) {
            s.bar(v(i * 6, 45, side * 14.2), v(i * 5, 52, side * 13.9), v(1, 0, 0), 1.6, 1.4, Sculpt.OLDBRASS);
            s.bar(v(i * 4, 52.6, side * 10.4), v(i * 3.4, 58.4, side * 10.3), v(1, 0, 0), 1.4, 1.2, Sculpt.OLDBRASS);
         }
      }
      // gauge and maker's plate in front: an X
      s.disc(v(6.8, 55.4, 10.4), v(0, 0, 1), 2.3, 1, 5, Sculpt.BRASS);
      s.disc(v(6.8, 55.4, 10.8), v(0, 0, 1), 1.7, .8, 4, PAPER);
      s.bar(v(6.8, 55, 11.4), v(7.8, 56.6, 11.4), v(1, 0, 0), .4, .2, Sculpt.HOOD);
      s.box(-9.8, 53.6, 10, -4, 57.2, 10.6, Sculpt.BRASS);
      s.bar(v(-8.2, 54.2, 10.7), v(-5.6, 56.6, 10.7), v(1, 0, 0), .6, .3, Sculpt.HOOD);
      s.bar(v(-5.6, 54.2, 10.8), v(-8.2, 56.6, 10.8), v(1, 0, 0), .6, .3, Sculpt.HOOD);
      // the boiler on its back, and the whistle
      s.limb(v(-9, 48.4, -17), v(9, 48.4, -17), 7, Sculpt.IRON);
      s.disc(v(-9.4, 48.4, -17), v(1, 0, 0), 4.4, 1.2, 6, Sculpt.OLDBRASS);
      s.disc(v(9.4, 48.4, -17), v(1, 0, 0), 4.4, 1.2, 6, Sculpt.OLDBRASS);
      s.disc(v(0, 48.4, -17), v(1, 0, 0), 4.6, 1.2, 6, Sculpt.BRASS);
      s.limb(v(-7, 51, -16), v(-7, 65, -12.6), 2.2, Sculpt.IRON);
      s.disc(v(-7, 65.2, -12.5), v(0, 1, .2), 2, 1, 4, Sculpt.OLDBRASS);
      s.limb(v(7.4, 51.6, -15), v(7.4, 63, -12), .9, Sculpt.BRASS);
      s.limb(v(7.4, 61.6, -12.3), v(7.4, 64.4, -11.8), 1.8, Sculpt.BRASS);
      s.tube(v(-15, 47, 14), v(-15, 47, -14), 3, .9, COPPER);
      // plates that fall off when the hide cracks
      s.bone("plate", "body", v(0, 46, 14));
      s.box(-9, 45.4, 13.8, 9, 50.2, 15.2, VERD);
      s.box(-7.6, 46.2, 15, 7.6, 49.4, 15.8, Sculpt.OLDBRASS);
      for (int i = 0; i < 4; i++) {
         s.disc(v(-6.4 + i * 4.27, 47.8, 16), v(0, 0, 1), .8, .8, 3, Sculpt.BRASS);
      }
      s.bone("red", "body", v(-13.4, 55.4, 12));
      s.disc(v(-14, 55.4, 12.4), v(0, 0, 1), 1.9, 1.4, 5, REDLAMP);
      s.bone("white", "body", v(13.4, 55.4, 12));
      s.disc(v(14, 55.4, 12.4), v(0, 0, 1), 1.9, 1.4, 5, Sculpt.LAMP);
      s.bone("body", "", null);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 14, 51, 11.4), v(side * 14, 54, 11.4), 1.4, Sculpt.IRON);
         s.disc(v(side * 14, 55.4, 11.2), v(0, 0, 1), 2.7, 1.6, 5, Sculpt.OLDBRASS);
         s.bar(v(side * 14, 58.3, 10.6), v(side * 14, 57.6, 14.2), v(1, 0, 0), 4.6, .5, Sculpt.IRON);
      }
      s.bone("wheel", "body", v(21.4, 53, 0));
      s.at(0, 0, 0, 0, 1);
      s.gear(v(21.4, 53, 0), v(1, 0, 0), 9.4, Sculpt.OLDBRASS);
      s.limb(v(20.8, 53, 6), v(22.8, 53, 6), 1.6, Sculpt.BRASS);
      s.bone("body", "", null);
      s.limb(v(11, 53, 0), v(22.8, 53, 0), 2.4, Sculpt.STEEL);
      s.bar(v(19, 45, -4), v(19, 53, 0), v(0, 0, 1), 2, 1.4, Sculpt.IRON);
      s.bar(v(19.1, 45, 4), v(19.1, 53, 0), v(0, 0, 1), 2, 1.4, Sculpt.IRON);
      // the ram and its tup, with the X in its face
      s.bone("ram", "body", v(0, 40, 0));
      s.limb(v(0, 30, 0), v(0, 58, 0), 9, Sculpt.STEEL);
      s.box(-5.2, 38.4, -5.2, 5.2, 40, 5.2, Sculpt.BRASS);
      s.box(-9.5, 28, -8.5, 9.5, 33, 8.5, Sculpt.IRON);
      s.box(-11, 21, -10, 11, 28.4, 10, Sculpt.BLACK);
      s.box(-11.6, 24, -10.6, 11.6, 25.6, 10.6, VERD);
      s.box(-10.2, 19.4, -9.2, 10.2, 21.4, 9.2, Sculpt.STEEL);
      s.bar(v(-8.4, 18.9, -7.4), v(8.4, 18.9, 7.4), v(1, 0, -1), 2.2, 1.4, Sculpt.IRON);
      s.bar(v(-8.4, 18.8, 7.4), v(8.4, 18.8, -7.4), v(1, 0, 1), 2.2, 1.4, Sculpt.IRON);
      s.bar(v(-4.6, 22.2, 10.3), v(4.6, 27.2, 10.3), v(0, 1, 0), 1.4, .8, Sculpt.BRASS);
      s.bar(v(4.6, 22.2, 10.4), v(-4.6, 27.2, 10.4), v(0, 1, 0), 1.4, .8, Sculpt.BRASS);
      for (int q = 0; q < 4; q++) {
         double x = q < 2 ? -8 : 8, z = q % 2 == 0 ? -7 : 7;
         s.limb(v(x, 32.6, z), v(x, 41, z), 1.5, Sculpt.STEEL);
         s.disc(v(x, 33.4, z), v(0, 1, 0), 1.4, 1, 3, Sculpt.BRASS);
      }
      for (int q = 0; q < 4; q++) {
         double sx = q < 2 ? -1 : 1, sz = q % 2 == 0 ? 1 : -1;
         double[] hip = v(sx * 16.6, 42, sz * 13.4), knee = v(sx * 19, 23, sz * 16.4), foot = v(sx * 18, 4, sz * 15);
         s.bone("leg" + q, "body", hip);
         s.disc(hip, v(0, 0, 1), 4, 5, 5, Sculpt.OLDBRASS);
         s.limb(hip, knee, 6, Sculpt.IRON);
         s.bar(mix(hip, knee, .12), mix(hip, knee, .86), v(0, 0, 1), 5, 7.4, VERD);
         s.limb(v(hip[0] - sx * 4, 40, hip[2]), v(knee[0] - sx * 3.6, 26, knee[2]), 1.4, Sculpt.STEEL);
         s.bone("shin" + q, "leg" + q, knee);
         s.disc(knee, v(0, 0, 1), 4.2, 6.6, 6, Sculpt.IRON);
         s.disc(knee, v(0, 0, 1), 2.2, 8, 4, Sculpt.BRASS);
         s.limb(knee, foot, 5, Sculpt.IRON);
         s.bar(mix(knee, foot, .24), mix(knee, foot, .8), v(1, 0, 0), 6.4, 5.8, VERD);
         s.limb(mix(knee, foot, .8), mix(knee, foot, .92), 6.8, Sculpt.OLDBRASS);
         s.box(foot[0] - 4.6, 1.4, foot[2] - 4.6, foot[0] + 4.6, 4.6, foot[2] + 4.6, Sculpt.IRON);
         s.box(foot[0] - 5.6, 0, foot[2] - 5.6, foot[0] + 5.6, 1.8, foot[2] + 5.6, Sculpt.BLACK);
         for (int i = 0; i < 4; i++) {
            s.disc(v(foot[0] + (i < 2 ? -4.6 : 4.6), 2, foot[2] + (i % 2 == 0 ? -4.6 : 4.6)), v(0, 1, 0), .8, .8, 3, Sculpt.BRASS);
         }
      }
   }

   // ================================================================ the Surgeon's arms

   private static final double[][][] ARM = {{v(-3.5, 44, -6), v(-15, 61, -9), v(-25.5, 57, 3)}, {v(3.5, 44, -6), v(14, 63, -9), v(27, 56, 2)},
      {v(-3.5, 34, -6), v(-19, 41, -11), v(-28, 30, 2)}, {v(3.5, 34, -6), v(19, 43, -11), v(28, 32, 3)}};

   /** One of the four arms of {@link SculptBodies#surgeon}, joint for joint, with its tool; {@code from} is taken off every place. */
   private static void arm(SculptProps s, String name, String parent, int n, double[] from) {
      double[][] a = {Sculpt.sub(ARM[n][0], from), Sculpt.sub(ARM[n][1], from), Sculpt.sub(ARM[n][2], from)};
      s.bone(name, parent, a[0]);
      s.bone(name + "b", name, a[1]);
      s.bone(name + "c", name + "b", a[2]);
      s.bone(name, "", null);
      s.limb(a[0], a[1], 2.1, Sculpt.OLDBRASS);
      s.limb(v(a[0][0], a[0][1] - 1.9, a[0][2]), v(a[1][0], a[1][1] - 2.3, a[1][2]), .8, Sculpt.STEEL);
      for (int j = 1; j < 4; j++) {
         s.limb(mix(a[0], a[1], j / 4.0 - .03), mix(a[0], a[1], j / 4.0 + .03), 2.8, Sculpt.BRASS);
      }
      s.tube(a[0], mix(a[0], a[1], .96), 3, .6, Sculpt.TUBE);
      s.bone(name + "b", "", null);
      s.limb(a[1], a[2], 1.7, Sculpt.BRASS);
      s.limb(v(a[1][0], a[1][1] + 1.6, a[1][2]), v(a[2][0], a[2][1] + 1.4, a[2][2]), .7, Sculpt.STEEL);
      s.tube(mix(a[1], a[2], .04), a[2], 2.4, .6, Sculpt.TUBE);
      for (int j = 0; j < 3; j++) {
         s.bone(name + (j == 0 ? "" : j == 1 ? "b" : "c"), "", null);
         s.disc(a[j], v(.3, 0, 1), j == 2 ? 1.7 : 2.3, 3, 4, Sculpt.IRON);
         s.disc(a[j], v(.3, 0, 1), j == 2 ? .9 : 1.2, 3.8, 3, Sculpt.BRASS);
      }
      double x = -from[0], y = -from[1], z = -from[2];
      switch (n) {
         case 0 -> {
            s.limb(v(x - 25.5, y + 57, z + 3), v(x - 25.5, y + 52, z + 5), .7, Sculpt.IRON);
            s.box(x - 28.3, y + 51, z + 2.2, x - 22.7, y + 52.2, z + 7.8, Sculpt.BRASS);
            s.box(x - 27.4, y + 52, z + 3.1, x - 23.6, y + 53.4, z + 6.9, Sculpt.OLDBRASS);
            s.box(x - 27, y + 45.4, z + 3.5, x - 24, y + 51, z + 6.5, Sculpt.AMBER);
            s.box(x - 28.3, y + 44.2, z + 2.2, x - 22.7, y + 45.4, z + 7.8, Sculpt.BRASS);
            for (int i = 0; i < 4; i++) {
               double px = x + (i < 2 ? -28 : -23.6), pz = z + (i % 2 == 0 ? 2.5 : 6.9);
               s.box(px, y + 45, pz, px + .6, y + 51.4, pz + .6, Sculpt.OLDBRASS);
            }
         }
         case 1 -> {
            double[] c = v(x + 29.5, y + 50, z + 9.6);
            s.limb(v(x + 27, y + 56, z + 2), v(x + 29.5, y + 50, z + 8), 1.7, Sculpt.IRON);
            s.bone(name + "blade", name + "c", c);
            s.disc(c, v(-.25, 0, 1), 7.2, .5, 9, Sculpt.STEEL);
            s.disc(v(c[0], c[1], c[2] + .2), v(-.25, 0, 1), 2.2, 1.4, 5, Sculpt.BRASS);
            for (int i = 0; i < 18; i++) {
               double q = Math.PI * 2 * i / 18, cx = Math.cos(q), cy = Math.sin(q);
               s.limb(v(c[0] + cx * 6.9, c[1] + cy * 6.9, c[2] + cx * 1.7), v(c[0] + cx * 8.3 - cy * .7, c[1] + cy * 8.3 + cx * .7, c[2] + cx * 2), .8, Sculpt.STEEL);
            }
         }
         case 2 -> {
            double[] last = a[2];
            double[][] hook = {v(-29.5, 23, 6), v(-30, 17, 8), v(-28.5, 12.5, 10), v(-25, 10.5, 11.5), v(-21.8, 12.6, 12.2), v(-21, 17, 12.4)};
            for (int i = 0; i < hook.length; i++) {
               double[] to = v(x + hook[i][0], y + hook[i][1], z + hook[i][2]);
               s.limb(last, to, i == 0 ? 1.4 : 1.7 - i * .24, i == 0 ? Sculpt.IRON : Sculpt.STEEL);
               last = to;
            }
         }
         default -> {
            s.limb(a[2], v(x + 26.8, y + 27, z + 7), 1.6, Sculpt.IRON);
            s.limb(v(x + 26.8, y + 27, z + 7), v(x + 25.4, y + 20.5, z + 11.5), 3, Sculpt.VIAL);
            s.limb(v(x + 26.9, y + 27.4, z + 6.8), v(x + 26.5, y + 25.8, z + 7.9), 3.8, Sculpt.BRASS);
            s.limb(v(x + 25.7, y + 21.6, z + 10.8), v(x + 25.3, y + 20, z + 11.9), 3.8, Sculpt.BRASS);
            s.limb(v(x + 25.3, y + 20, z + 11.9), v(x + 22.9, y + 9, z + 19.6), .55, Sculpt.STEEL);
         }
      }
   }

   /** The fifth arm, laid straight along -x from its shoulder, ending in an empty chuck. Tenths of a block. */
   private static void fifth(SculptProps s, String n, String parent) {
      double y = SHOULDER * 10, e = -UPPER * 10, w = e - FORE * 10;
      s.bone(n + "a", parent, v(0, y, 0));
      s.disc(v(0, y, 0), v(0, 0, 1), 2.3, 3, 4, Sculpt.IRON);
      s.disc(v(0, y, 0), v(0, 0, 1), 1.2, 3.8, 3, Sculpt.BRASS);
      s.limb(v(0, y, 0), v(e, y, 0), 2.1, Sculpt.OLDBRASS);
      s.limb(v(-1, y + 1.9, 0), v(e + 1, y + 2.1, 0), .8, Sculpt.STEEL);
      for (int j = 1; j < 4; j++) {
         s.limb(v(e * (j / 4.0 - .03), y, 0), v(e * (j / 4.0 + .03), y, 0), 2.8, Sculpt.BRASS);
      }
      s.tube(v(0, y, 1.8), v(e, y, 1.8), 1.6, .6, DEAD);
      s.bone(n + "u", n + "a", v(e, y, 0));
      s.disc(v(e, y, 0), v(0, 0, 1), 2.3, 3, 4, Sculpt.IRON);
      s.disc(v(e, y, 0), v(0, 0, 1), 1.2, 3.8, 3, Sculpt.BRASS);
      s.limb(v(e, y, 0), v(w, y, 0), 1.7, Sculpt.BRASS);
      s.limb(v(e - 1, y + 1.6, 0), v(w + 1, y + 1.4, 0), .7, Sculpt.STEEL);
      s.limb(v(e - 9, y, 0), v(e - 10.4, y, 0), 2.4, Sculpt.OLDBRASS);
      s.tube(v(e - 1, y, -1.6), v(w, y, -1.4), 1.4, .6, DEAD);
      s.bone(n + "h", n + "u", v(w, y, 0));
      s.disc(v(w, y, 0), v(0, 0, 1), 1.7, 3, 4, Sculpt.IRON);
      s.limb(v(w, y, 0), v(w - 3.4, y, 0), 2.6, Sculpt.OLDBRASS);
      s.disc(v(w - 3.2, y, 0), v(1, 0, 0), 2.3, 1.1, 5, Sculpt.BRASS);
      s.disc(v(w - 3.9, y, 0), v(1, 0, 0), 1.3, .5, 4, Sculpt.HOOD);
      double k = w - 3.6;
      for (int f = 0; f < 4; f++) {
         double dy = f == 0 ? 1 : f == 1 ? -1 : 0, dz = f == 2 ? 1 : f == 3 ? -1 : 0;
         double[] root = v(k, y + dy * 1.9, dz * 1.9), mid = v(k - 3.2, y + dy * 2.5, dz * 2.5), tip = v(k - 6, y + dy * .9, dz * .9);
         s.bone(n + "f" + f, n + "h", root);
         s.limb(v(k + .6, y + dy * 1.9, dz * 1.9), root, 1.4, Sculpt.IRON);
         s.limb(root, mid, 1.05, Sculpt.BRASS);
         s.limb(mid, tip, .85, Sculpt.BRASS);
         s.limb(mix(mid, tip, .7), v(k - 6.4, y + dy * .5, dz * .5), .6, Sculpt.STEEL);
      }
   }

   // ================================================================ the hall

   /** Where the piece in this slot lies at a blow. */
   static int home(int belt, int k) {
      return (k * 8 - 56) * Floor03Belts.WAY[belt];
   }

   private static void hall(SculptProps s) {
      for (int b = 0; b < 3; b++) {
         slats(s, b);
         for (int k = 0; k < LOADS[b]; k++) {
            load(s, b, k);
         }
         for (int i = 0; i < Floor03Belts.PRESSES[b].length; i++) {
            press(s, b, i);
         }
         shaft(s, b);
      }
      form(s);
      for (int i = 0; i < 5; i++) {
         station(s, i);
      }
      heap(s);
      benches(s);
      toolWalls(s);
      lamps(s);
      crates(s);
      racks(s);
      ends(s);
   }

   private static void slats(SculptProps s, int b) {
      int z = Floor03Belts.Z[b], east = b == 2 ? 39 : 46, way = Floor03Belts.WAY[b];
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 6; i++) {
         s.bone("s" + b + "_" + i, "root", v(-46 + i * 16, 0, z));
         for (int x = -47 + i * 16; x < -47 + (i + 1) * 16; x++) {
            // one more at the end it leaves, so none is missing while they slide
            if (x > east || x < (way > 0 ? -47 : -46) || way > 0 && x >= east) {
               continue;
            }
            s.box(x + .04, -.1, z - 2.42, x + .94, .035, z + 2.42, Sculpt.IRON);
            s.box(x + .4, -.05, z - 2.1, x + .56, .06, z + 2.1, Sculpt.OLDBRASS);
            for (int side = -1; side <= 1; side += 2) {
               s.box(x + .16, -.05, z + side * 2.28 - .1, x + .8, .075, z + side * 2.28 + .1, Sculpt.STEEL);
            }
         }
      }
      // comb plates where the belt lets go
      s.bone("comb" + b, "root", v(0, 0, z));
      for (int side = -1; side <= 1; side += 2) {
         double edge = side < 0 ? -46 : east;
         double x0 = side < 0 ? edge - 1.5 : edge, x1 = side < 0 ? edge : edge + 1.5;
         s.box(x0, -.06, z - 2.5, x1, .1, z + 2.5, Sculpt.OLDBRASS);
         for (int i = 0; i < 12; i++) {
            double q = z - 2.3 + i * .42;
            s.box(edge - .3 - (side > 0 ? .3 : 0), -.02, q - .07, edge + .3 + (side < 0 ? .3 : 0), .125, q + .07, Sculpt.BRASS);
         }
      }
   }

   private static void load(SculptProps s, int b, int k) {
      int x = home(b, k), z = Floor03Belts.Z[b];
      String n = "l" + b + "_" + k;
      s.at(x, 0, z, 0, 1.6);
      s.bone(n, "root", v(0, 3, 0));
      if (b == 2) {
         // a carriage, and on it the fifth arm, once more
         s.box(-46, 1.2, -5, 6, 2.4, -3.4, Sculpt.OAK);
         s.box(-46, 1.2, 3.4, 6, 2.4, 5, Sculpt.OAK);
         for (double q : new double[] {-44, -30, -13, 3}) {
            s.box(q - 1.2, 1, -6, q + 1.2, 2.9, 6, Sculpt.SPRUCE);
            for (int side = -1; side <= 1; side += 2) {
               s.disc(v(q, 1.3, side * 6.6), v(0, 0, 1), 1.1, .8, 4, Sculpt.IRON);
            }
         }
         for (double q : new double[] {-13, -34}) {
            for (int side = -1; side <= 1; side += 2) {
               s.bar(v(q, 2.6, side * 1.2), v(q, 6.4, side * 2.8), v(1, 0, 0), 1.6, .8, Sculpt.OLDBRASS);
            }
         }
         s.box(-2.2, 2.6, -2.6, 2.2, 4.8, 2.6, Sculpt.IRON);
         s.box(-1.4, 4.6, -3.1, 1.4, 8.6, -2.1, Sculpt.IRON);
         s.box(-1.4, 4.6, 2.1, 1.4, 8.6, 3.1, Sculpt.IRON);
         // a paper tag on each: tried, and not right
         s.bar(v(4.6, 2.8, 3.6), v(4.6, 2.8, 7.4), v(1, 0, 0), 2.4, .2, PAPER);
         fifth(s, n, n);
         return;
      }
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 8 - 1, .8, -5.6, side * 8 + 1, 2, 5.6, Sculpt.IRON);
         s.box(side * 8 - .8, 1.8, -5.4, side * 8 + .8, 3.4, -4.4, Sculpt.OLDBRASS);
         s.box(side * 8 - .8, 1.8, 4.4, side * 8 + .8, 3.4, 5.4, Sculpt.OLDBRASS);
      }
      // struck once more at every press: the shape changes under the head, never in between
      int stage = 0;
      for (int at : Floor03Belts.PRESSES[b]) {
         stage += (x - at) * Floor03Belts.WAY[b] >= 0 ? 1 : 0;
      }
      if (b == 0) {
         switch (stage) {
            case 0 -> {
               s.box(-13, 2, -3, 13, 8, 3, HOT);
               s.box(-9.6, 1.9, -3.2, 9.6, 8.2, 3.2, SCALE);
               s.box(-6, 2.4, -3.35, 6, 7.6, 3.35, HOT);
               s.box(-12, 7.2, -1.6, 12, 8.35, 1.6, HOTTER);
            }
            case 1 -> {
               s.box(-14, 2, -4, 14, 5, 4, HOT);
               s.box(-10, 2.4, -4.2, -3, 5.2, 4.2, SCALE);
               s.box(3, 2.4, -4.2, 10, 5.2, 4.2, SCALE);
               s.box(-13, 3, -2, 13, 5.3, 2, HOTTER);
            }
            case 2 -> {
               s.box(-15, 2, -4.4, 9, 3.8, 4.4, HOT);
               s.bar(v(9, 2.9, 0), v(16, 2.9, 0), v(0, 0, 1), 4.6, 1.7, HOT);
               s.box(-13, 2.6, -3, 7, 4, 3, HOTTER);
               s.box(-14.6, 2.2, -4.7, -11, 3.6, 4.7, SCALE);
            }
            case 3 -> {
               s.box(-15, 2, -4.6, 7, 3.4, 3.2, HOT);
               s.bar(v(6, 2.7, 0), v(17, 2.7, -.6), v(0, 0, 1), 3, 1.5, HOT);
               s.box(-13, 2.5, -3.4, 5, 3.55, 1.8, HOTTER);
            }
            default -> {
               s.box(-15, 2, -4.6, 7, 3.2, 2.6, HOT);
               s.bar(v(6, 2.6, -.6), v(17, 2.6, -.6), v(0, 0, 1), 3, 1.3, HOT);
               s.ring(v(18, 2.7, -.6), v(0, 1, 0), 2.2, .9, 1.2, 8, HOT, 0);
               for (int i = 0; i < 11; i++) {
                  s.bar(v(-14 + i * 2, 2.6, 2.4), v(-14 + i * 2, 2.6, 4), v(1, 0, 0), 1.1, 1, HOTTER);
               }
            }
         }
      } else {
         // straw-coloured: two shells of an arm, drawn, bent and joined
         for (int side = -1; side <= 1; side += 2) {
            if (stage < 3) {
               s.bar(v(-13, 3 - stage * .1, side * 2.6), v(13, 3 - stage * .1, side * 2.6), v(0, 0, 1), 4 - stage * .4, 1.4 + stage * .4, STRAW);
               s.bar(v(-11, 3.2, side * (2.6 + stage * .1)), v(11, 3.2, side * (2.6 + stage * .1)), v(0, 0, 1), 2 - stage * .3, 1.7 + stage * .4, Sculpt.BRASS);
            }
            if (stage >= 1) {
               s.disc(v(side * 12.6, 3.6, 0), v(0, 0, 1), 2.4, 3.2 + stage * .4, 4, stage > 3 ? Sculpt.IRON : STRAW);
            }
         }
         if (stage >= 3) {
            s.limb(v(-12, 3.8, 0), v(12, 3.8, 0), 3, stage == 3 ? STRAW : Sculpt.BRASS);
            for (int i = -1; i <= 1; i++) {
               s.limb(v(i * 6 - .8, 3.8, 0), v(i * 6 + .8, 3.8, 0), 3.7, Sculpt.OLDBRASS);
            }
         }
         if (stage >= 4) {
            s.disc(v(-12.6, 3.6, 0), v(0, 0, 1), 1.2, 5.4, 3, Sculpt.BRASS);
            s.disc(v(12.6, 3.6, 0), v(0, 0, 1), 1.2, 5.4, 3, Sculpt.BRASS);
            s.limb(v(-11, 5.9, 0), v(11, 5.9, 0), .8, Sculpt.STEEL);
         }
      }
   }

   private static void press(SculptProps s, int b, int i) {
      int x = Floor03Belts.PRESSES[b][i], z = Floor03Belts.Z[b];
      String n = "p" + b + i;
      s.blocksAt(x, 0, z, 0);
      // the head: at rest its face hangs six blocks up
      s.bone(n, "root", v(0, 6, 0));
      s.box(-2.3, 6.55, -2.3, 2.3, 7.5, 2.3, Sculpt.BLACK);
      s.box(-2.4, 6.85, -2.4, 2.4, 7.1, 2.4, VERD);
      s.box(-2.2, 6.2, -2.2, 2.2, 6.6, 2.2, Sculpt.STEEL);
      s.box(-1.7, 7.4, -1.7, 1.7, 8.1, 1.7, Sculpt.IRON);
      s.box(-1.3, 8, -1.3, 1.3, 8.5, 1.3, Sculpt.OLDBRASS);
      s.limb(v(0, 8.3, 0), v(0, 16.2, 0), 1.7, Sculpt.STEEL);
      s.limb(v(0, 11.9, 0), v(0, 12.4, 0), 2.1, Sculpt.BRASS);
      s.disc(v(0, 16.3, 0), v(0, 1, 0), 1.5, .5, 5, Sculpt.OLDBRASS);
      // the face: what it strikes into the steel, a saw or an arm
      if (b == 0) {
         s.box(-1.6, 6.02, -.7, 1, 6.24, .6, Sculpt.IRON);
         s.box(.9, 6.04, -.3, 1.8, 6.24, .3, Sculpt.IRON);
         for (int q = 0; q < 6; q++) {
            s.box(-1.5 + q * .42, 6.05, .55, -1.3 + q * .42, 6.23, .9, Sculpt.IRON);
         }
      } else {
         s.box(-1.4, 6.02, -.28, 1.4, 6.24, .28, Sculpt.IRON);
         s.disc(v(-1.4, 6.13, 0), v(0, 1, 0), .5, .2, 5, Sculpt.IRON);
         s.disc(v(1.4, 6.13, 0), v(0, 1, 0), .5, .2, 5, Sculpt.IRON);
      }
      for (int side = -1; side <= 1; side += 2) {
         // an X on each cheek, and shoes that run on the legs
         s.bar(v(-.8, 6.75, side * 2.42), v(.8, 7.35, side * 2.42), v(0, 1, 0), .2, .12, Sculpt.BRASS);
         s.bar(v(.8, 6.75, side * 2.45), v(-.8, 7.35, side * 2.45), v(0, 1, 0), .2, .12, Sculpt.BRASS);
         for (int q = -1; q <= 1; q += 2) {
            s.box(side * 2.35 - .13, 6.5, q * 2.1 - .3, side * 2.35 + .13, 7.9, q * 2.1 + .3, Sculpt.BRASS);
            s.limb(v(side * 1.2, 7.9, q * 1.2), v(side * .7, 9.2, q * .7), .26, Sculpt.IRON);
         }
      }
      s.bone(n + "k", "root", v(0, 11, 0));
      // what stands on the crown: a gland round the ram, bearings, bolts
      s.ring(v(0, 11.75, 0), v(0, 1, 0), 1.75, .4, .6, 10, Sculpt.BRASS, 0);
      for (int side = -1; side <= 1; side += 2) {
         s.box(2.6, 11.4, side * 1.6 - .35, 3.3, 13.4, side * 1.6 + .35, Sculpt.IRON);
         s.box(2.5, 13.1, side * 1.6 - .45, 3.4, 13.7, side * 1.6 + .45, Sculpt.OLDBRASS);
         s.tube(v(-2.9, 11.2, side * 2.6), v(-2.9, 8.6, side * 4.7), .4, .22, COPPER);
         s.limb(v(-3, 8.7, side * 4.72), v(-3, 1.6, side * 4.72), .24, COPPER);
         for (int q = 0; q < 4; q++) {
            s.disc(v(-2.4 + q * 1.6, 9, side * 4.55), v(0, 0, 1), .2, .2, 3, Sculpt.BRASS);
         }
         // the two lamps' housings on the lintel
         for (int q = -1; q <= 1; q += 2) {
            s.box(q * .8 - .5, 8.1, side * 4.3 - .2, q * .8 + .5, 8.62, side * 4.3 + .3, Sculpt.IRON);
            s.ring(v(q * .8, 8.1, side * 4.66), v(0, 0, 1), .44, .12, .3, 8, Sculpt.BRASS, 0);
            s.bar(v(q * .8, 8.62, side * 4.5), v(q * .8, 8.52, side * 5.1), v(1, 0, 0), .9, .08, Sculpt.OLDBRASS);
         }
      }
      s.limb(v(2.4, 13.3, -2.4), v(2.4, 13.3, 2.4), .3, Sculpt.STEEL);
      for (int q = 0; q < 2; q++) {
         s.bone(n + (q == 0 ? "r" : "w"), n + "k", v(0, 8.1, 0));
         for (int side = -1; side <= 1; side += 2) {
            s.disc(v(q == 0 ? -.8 : .8, 8.1, side * 4.68), v(0, 0, 1), .37, .22, 5, q == 0 ? REDLAMP : Sculpt.LAMP);
         }
      }
      s.at(x + 2.4, 13.3, z, 0, 3.4);
      s.bone(n + "f", "root", v(0, 0, 0));
      s.gear(v(1.6, 0, 0), v(1, 0, 0), 7.4, b == 0 ? Sculpt.OLDBRASS : VERD);
      s.disc(v(-1.6, 0, 0), v(1, 0, 0), 3.4, 1.4, 6, Sculpt.OAK);
   }

   private static void shaft(SculptProps s, int b) {
      int z = Floor03Belts.Z[b];
      s.blocksAt(0, 0, z, 0);
      for (int part = 0; part < 3; part++) {
         s.bone("sh" + b + part, "root", v(-30 + part * 30, 26, 0));
         double x0 = -45 + part * 30;
         for (int i = 0; i < 2; i++) {
            s.limb(v(x0 + i * 15, 26, 0), v(x0 + i * 15 + 15, 26, 0), .42, Sculpt.STEEL);
            s.bar(v(x0 + i * 15, 26, 0), v(x0 + i * 15 + 15, 26, 0), v(0, 1, 1), .43, .43, Sculpt.STEEL);
            s.disc(v(x0 + i * 15 + 7.5, 26, 0), v(1, 0, 0), .5, .7, 5, Sculpt.BRASS);
         }
         for (int i = 0; i < Floor03Belts.PRESSES[b].length + 1; i++) {
            double x = i == Floor03Belts.PRESSES[b].length ? b == 0 ? 43 : -43 : Floor03Belts.PRESSES[b][i] + 2.06;
            if (x < x0 || x >= x0 + 30) {
               continue;
            }
            s.disc(v(x, 26, 0), v(1, 0, 0), 1.05, .5, 8, Sculpt.OAK);
            s.disc(v(x, 26, 0), v(1, 0, 0), .4, .8, 5, Sculpt.IRON);
            s.ring(v(x, 26, 0), v(1, 0, 0), 1.02, .12, .62, 12, Sculpt.OLDBRASS, 0);
         }
      }
      s.bone("hang" + b, "root", v(0, 27, 0));
      for (int x = -39; x <= 39; x += 13) {
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(x, 26.2, side * .3), v(x, 31, side * 1.6), v(1, 0, 0), .5, .2, Sculpt.IRON);
         }
         s.box(x - .35, 25.5, -.5, x + .35, 26.5, .5, Sculpt.OLDBRASS);
      }
      for (int at : Floor03Belts.PRESSES[b]) {
         s.bone("strap" + b + at, "root", v(at + 2, 20, 0));
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(at + 2.06, 26, side * 1.12), v(at + 2.06, 13.3, side * .78), v(1, 0, 0), .4, .07, Sculpt.LEATHER);
         }
      }
      if (b != 1) {
         // from shaft to shaft: one engine somewhere turns it all
         double x = b == 0 ? 43 : -43, to = b == 0 ? -20 : 20;
         s.bone("strap" + b, "root", v(x, 26, to / 2));
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(x, 26 + side * 1.12, 0), v(x, 26 + side * 1.12, to), v(1, 0, 0), .4, .07, Sculpt.LEATHER);
         }
         if (b == 0) {
            s.disc(v(x, 26, to), v(1, 0, 0), 1.05, .5, 8, Sculpt.OAK);
         }
      }
   }

   /** A tailor's dummy for the Surgeon's harness, thirty blocks tall. It is furniture: slats with gaps, hoops, a knob. */
   private static void form(SculptProps s) {
      s.at(0, Floor03.FORM_Y, Floor03.FORM_Z, 0, 7);
      s.bone("form", "root", v(0, 20, 0));
      // the turned post on four feet
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + Math.PI / 2 * i, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 1.4, 4.6, d * 1.4), v(c * 7, 1.2, d * 7), v(-d, 0, c), 1.6, 1.4, Sculpt.OAK);
         s.bar(v(c * 6.4, 1.5, d * 6.4), v(c * 9.4, .8, d * 9.4), v(-d, 0, c), 2.2, 1.6, Sculpt.OAK);
         s.disc(v(c * 9.4, .9, d * 9.4), v(-d, 0, c), 1.3, 1.9, 5, Sculpt.OLDBRASS);
      }
      double[][] turned = {{1.4, 3, 2.6}, {4.4, 1.8, 3.2}, {7.4, 2.6, 1}, {8.6, 1.5, 2.4}, {11.4, 1.1, 5}, {14.6, 1.9, 1.2}, {16.4, 1.4, 2.8}, {18.8, 2.4, 1.6}};
      for (double[] t : turned) {
         s.disc(v(0, t[0], 0), v(0, 1, 0), t[1], t[2], 6, t[2] < 1.7 ? Sculpt.BRASS : Sculpt.SPRUCE);
      }
      // the trunk: heights and how wide it is there
      double[] ys = {20, 24, 28, 32, 37, 42, 45.6}, rs = {5.4, 6.2, 5.2, 4.7, 6.3, 7.4, 6};
      s.disc(v(0, 20, 0), v(0, 1, 0), 4.4, 1, 8, Sculpt.OAK);
      s.limb(v(0, 19, 0), v(0, 46, 0), 1.6, Sculpt.OAK);
      for (int k = 0; k < ys.length; k++) {
         for (int i = 0; i < 18; i++) {
            double a = Math.PI * 2 * i / 18, b = Math.PI * 2 * (i + 1) / 18;
            s.bar(v(Math.cos(a) * rs[k], ys[k], Math.sin(a) * rs[k] * .66), v(Math.cos(b) * rs[k], ys[k], Math.sin(b) * rs[k] * .66), v(0, 1, 0), .6, .34, k % 2 == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
            if (k + 1 < ys.length) {
               double m = (a + b) / 2, c = Math.cos(m), d = Math.sin(m), r0 = rs[k] - .32, r1 = rs[k + 1] - .32;
               s.bar(v(c * r0, ys[k], d * r0 * .66), v(c * r1, ys[k + 1], d * r1 * .66), v(-d, 0, c * .66), (r0 + r1) * .098, .4, (i + k) % 5 == 0 ? Sculpt.SPRUCE : ASH);
            }
         }
      }
      s.disc(v(0, 46.2, 0), v(0, 1, 0), 4, .8, 7, Sculpt.OAK);
      s.disc(v(0, 47.4, 0), v(0, 1, 0), 2, 1.9, 6, Sculpt.SPRUCE);
      s.disc(v(0, 49, 0), v(0, 1, 0), 2.5, .7, 6, Sculpt.BRASS);
      // a knob for a head
      s.disc(v(0, 50, 0), v(0, 1, 0), 1.2, 1.6, 5, Sculpt.OLDBRASS);
      s.disc(v(0, 51.6, 0), v(0, 1, 0), 2.2, 1.4, 7, Sculpt.BRASS);
      s.disc(v(0, 53, 0), v(0, 1, 0), 2.7, 1.6, 7, Sculpt.BRASS);
      s.disc(v(0, 54.4, 0), v(0, 1, 0), 2.2, 1.4, 7, Sculpt.BRASS);
      s.disc(v(0, 55.4, 0), v(0, 1, 0), 1.2, .8, 5, Sculpt.OLDBRASS);
      // the harness, as he wears it
      s.box(-4.4, 31, -7.4, 4.4, 45.6, -4.6, Sculpt.OLDBRASS);
      s.disc(v(0, 41, -7.6), v(0, 0, 1), 3, 1.2, 5, Sculpt.BRASS);
      s.disc(v(0, 35, -7.6), v(0, 0, 1), 2.2, 1.4, 5, Sculpt.IRON);
      s.bar(v(-5.4, 45, 3), v(3.8, 30, 4), v(1, .6, 0), 1.3, .5, Sculpt.LEATHER);
      s.bar(v(5.4, 45, 3), v(-3.8, 30, 4.2), v(1, -.6, 0), 1.3, .5, Sculpt.LEATHER);
      s.disc(v(0, 36.4, 4.6), v(0, 0, 1), 1.4, .7, 5, Sculpt.BRASS);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 5.2, 45.4, 3), v(side * 4, 45.6, -5), v(1, 0, 0), 1.4, .5, Sculpt.LEATHER);
      }
      // a measure hung round its neck
      s.bar(v(-2.6, 47, 1), v(-3.3, 27, 4.7), v(1, 0, 0), .9, .16, PAPER);
      s.bar(v(2.6, 47, 1), v(2.9, 33, 4.5), v(1, 0, 0), .9, .16, PAPER);
      s.ring(v(0, 47, 0), v(0, 1, 0), 2.7, .2, .9, 10, PAPER, 0);
      for (int i = 0; i < 12; i++) {
         double[] p = mix(v(-2.6, 47, 1.12), v(-3.3, 27, 4.82), (i + .5) / 12);
         s.limb(v(p[0] - .4, p[1], p[2]), v(p[0] + (i % 3 == 0 ? .3 : 0), p[1], p[2]), .16, Sculpt.HOOD);
      }
      // the shoulder that is finished, and the one that waits: an empty socket with a tag
      s.disc(v(7.6, 43.6, 0), v(1, .2, 0), 1.9, 1, 6, Sculpt.OAK);
      s.disc(v(8.2, 43.7, 0), v(1, .2, 0), 1.1, .9, 5, Sculpt.BRASS);
      s.disc(v(-7.6, 43.6, 0), v(-1, .2, .2), 2.6, 1.2, 7, Sculpt.IRON);
      s.ring(v(-8.3, 43.8, .1), v(-1, .2, .2), 2.2, .6, 1.4, 12, Sculpt.BRASS, 0);
      s.disc(v(-8.3, 43.8, .1), v(-1, .2, .2), 1.6, .5, 6, Sculpt.HOOD);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i + .4;
         s.limb(v(-8.2, 43.8 + Math.cos(a) * 2.4, Math.sin(a) * 2.4), v(-10, 44.1 + Math.cos(a) * 2.1, .3 + Math.sin(a) * 2.1), .5, Sculpt.STEEL);
      }
      s.limb(v(-8.6, 41.6, 1), v(-8.8, 39, 1.4), .12, Sculpt.LEATHER);
      s.bone("tag", "form", v(-8.8, 39, 1.4));
      s.box(-9.9, 35.8, 1.3, -7.7, 39, 1.46, PAPER);
      s.bar(v(-9.4, 36.4, 1.52), v(-8.2, 38, 1.52), v(1, 0, 0), .26, .06, Sculpt.RED);
      s.bar(v(-8.2, 36.4, 1.54), v(-9.4, 38, 1.54), v(1, 0, 0), .26, .06, Sculpt.RED);
      for (int n = 0; n < 4; n++) {
         arm(s, "f" + n, "form", n, v(0, 0, 0));
      }
   }

   private static void station(SculptProps s, int i) {
      int x = STATIONS[i];
      s.blocksAt(x, 0, -24, 0);
      String n = "st" + i;
      s.bone(n + "p", "root", v(0, 2, 0));
      s.disc(v(0, .14, 0), v(0, 1, 0), .95, .28, 7, Sculpt.BLACK);
      s.disc(v(0, .4, 0), v(0, 1, 0), .7, .3, 7, Sculpt.OLDBRASS);
      s.limb(v(0, .5, 0), v(0, 3.7, 0), .42, Sculpt.OLDBRASS);
      s.bar(v(0, .5, 0), v(0, 3.7, 0), v(1, 0, 1), .43, .43, Sculpt.OLDBRASS);
      for (double y : new double[] {1.1, 2.2, 3.2}) {
         s.disc(v(0, y, 0), v(0, 1, 0), .42, .2, 6, Sculpt.BRASS);
      }
      s.disc(v(0, 3.75, 0), v(0, 1, 0), .5, .3, 6, Sculpt.IRON);
      s.limb(v(.36, .6, .2), v(.36, 3.4, .2), .12, COPPER);
      s.disc(v(0, 2.7, .3), v(0, 0, 1), .26, .16, 5, Sculpt.BRASS);
      s.disc(v(0, 2.7, .36), v(0, 0, 1), .19, .12, 5, PAPER);
      if (i < 4) {
         s.at(x, 4, -24, i % 2 == 0 ? 90 : -90, 1.6);
         arm(s, n, n + "p", i, ARM[i][0]);
         return;
      }
      // the fifth: a chuck that waits, and twenty scalpels laid out for it
      s.disc(v(0, 4, 0), v(0, 1, 0), .32, .5, 6, Sculpt.BRASS);
      for (int f = 0; f < 4; f++) {
         double a = Math.PI / 2 * f + .5, c = Math.cos(a), d = Math.sin(a);
         s.limb(v(c * .24, 4.2, d * .24), v(c * .42, 4.6, d * .42), .11, Sculpt.BRASS);
         s.limb(v(c * .42, 4.6, d * .42), v(c * .2, 5, d * .2), .09, Sculpt.STEEL);
      }
      s.bone(n + "t", "root", v(1.6, 1, 0));
      s.box(.5, 1.02, -.62, 3.1, 1.14, .62, Sculpt.OAK);
      s.box(.42, 1.1, -.7, 3.18, 1.2, -.6, Sculpt.BRASS);
      s.box(.42, 1.1, .6, 3.18, 1.2, .7, Sculpt.BRASS);
      s.box(.56, 1.13, -.58, 3.04, 1.165, .58, Sculpt.RED);
      s.limb(v(2.7, 0, -.4), v(2.7, 1.04, -.4), .14, Sculpt.IRON);
      s.limb(v(2.7, 0, .4), v(2.7, 1.04, .4), .14, Sculpt.IRON);
      for (int q = 0; q < 20; q++) {
         double px = .72 + (q % 10) * .24, z = q < 10 ? -.52 : .06;
         s.box(px - .025, 1.16, z, px + .025, 1.21, z + .28, Sculpt.BRASS);
         s.bar(v(px, 1.19, z + .27), v(px + .02, 1.19, z + .46), v(1, 0, 0), .06, .02, Sculpt.STEEL);
      }
   }

   /** All the fifth arms that were not right. */
   private static void heap(SculptProps s) {
      for (int i = 0; i < 92; i++) {
         double u = hash(i, 11, 2), w = hash(i, 12, 2), x = 40 + 10.4 * u, z = -24.4 + 8.8 * w;
         double high = Math.max(.25, 5.1 - Math.hypot((x - 45) / 1.4, z + 20) * .95);
         double y = high * (i < 24 ? .45 + .4 * hash(i, 3, 3) : 1);
         String bone = "heap" + (int)((x - 40) / 3.6);
         s.blocksAt(0, 0, 0, 0);
         s.bone(bone, "root", v(45, 2, -20));
         if (i < 24) {
            // what lies under them: scrap, so nothing shows through
            double h = Math.max(.4, high - .5);
            s.at(x, 0, z, 360 * hash(i, 4, 4), 16);
            s.box(-1.5, 0, -1.2, 1.5, h, 1.2, i % 3 == 0 ? Sculpt.IRON : Sculpt.HOOD);
         }
         s.at(x, y, z, 360 * hash(i, 5, 5), 1.6);
         double tilt = (hash(i, 6, 6) - .5) * .5, bend = (hash(i, 7, 7) - .3) * 1.7, side = (hash(i, 8, 8) - .5) * .8;
         double[] sh = v(-15 * Math.cos(tilt), -15 * Math.sin(tilt), 0), el = v(6 * Math.cos(tilt), 6 * Math.sin(tilt) + 1.4, 0);
         double[] wr = v(el[0] + 22 * Math.cos(bend) * Math.cos(side), el[1] - 5 + 3 * hash(i, 9, 9), 22 * Math.sin(bend));
         boolean rusty = hash(i, 10, 1) < .35;
         s.limb(sh, el, 2.1, rusty ? COPPER : Sculpt.OLDBRASS);
         s.limb(mix(sh, el, .3), mix(sh, el, .4), 2.9, Sculpt.BRASS);
         s.limb(mix(sh, el, .7), mix(sh, el, .8), 2.9, Sculpt.BRASS);
         s.limb(v(sh[0], sh[1] + 1.8, 0), v(el[0], el[1] + 1.8, 0), .8, Sculpt.STEEL);
         s.disc(sh, v(0, 0, 1), 2.4, 3, 4, Sculpt.IRON);
         s.disc(el, v(0, 0, 1), 2.3, 3.2, 4, Sculpt.IRON);
         s.limb(el, wr, 1.7, rusty ? Sculpt.OLDBRASS : Sculpt.BRASS);
         double[] d = Sculpt.norm(Sculpt.sub(wr, el)), p = Sculpt.norm(Sculpt.cross(d, v(0, 1, 0))), q = Sculpt.cross(p, d);
         s.disc(wr, d, 2.2, 1.8, 4, Sculpt.OLDBRASS);
         for (int f = 0; f < 4; f++) {
            // some hands lost a finger
            if (hash(i, f, 21) < .12) {
               continue;
            }
            double a = Math.PI / 2 * f, open = 1.6 + 2.4 * hash(i, 2, 22), c = Math.cos(a), e = Math.sin(a);
            double[] r = v(p[0] * c + q[0] * e, p[1] * c + q[1] * e, p[2] * c + q[2] * e);
            s.limb(v(wr[0] + r[0] * 1.8 + d[0], wr[1] + r[1] * 1.8 + d[1], wr[2] + r[2] * 1.8 + d[2]), v(wr[0] + r[0] * open + d[0] * 7, wr[1] + r[1] * open + d[1] * 7, wr[2] + r[2] * open + d[2] * 7), .95, Sculpt.BRASS);
         }
      }
   }

   private static void benches(SculptProps s) {
      for (int i = 0; i < Floor03.BENCHES.length; i++) {
         int[] at = Floor03.BENCHES[i];
         s.blocksAt(at[0], 0, at[1], at[2] > 0 ? 0 : 180);
         s.bone("bench" + i, "root", v(0, .8, 0));
         s.box(-1.62, .84, -.62, 1.62, 1.02, .62, Sculpt.OAK);
         s.box(-1.66, .8, .5, 1.66, .98, .68, Sculpt.OLDBRASS);
         for (int q = 0; q < 4; q++) {
            double x = q < 2 ? -1.42 : 1.42, z = q % 2 == 0 ? -.44 : .44;
            s.box(x - .12, 0, z - .12, x + .12, .86, z + .12, Sculpt.SPRUCE);
         }
         s.box(-1.4, .2, -.4, 1.4, .3, .4, Sculpt.SPRUCE);
         // boxes of parts under it
         s.box(-1.1, .3, -.3, -.3, .66, .3, Sculpt.IRON);
         s.box(.1, .3, -.26, .9, .56, .3, Sculpt.OLDBRASS);
         // the back board, with drawers
         s.box(-1.6, 1.02, -.6, 1.6, 1.62, -.4, Sculpt.SPRUCE);
         for (int q = 0; q < 5; q++) {
            s.box(-1.5 + q * .62, 1.1, -.42, -.96 + q * .62, 1.52, -.35, Sculpt.OAK);
            s.disc(v(-1.23 + q * .62, 1.3, -.33), v(0, 0, 1), .05, .06, 3, Sculpt.BRASS);
         }
         // an anvil block where the blow falls, and what is being made: never the same tool twice in a row
         s.box(.35, 1.02, -.2, .95, 1.2, .3, Sculpt.IRON);
         s.box(.25, 1.18, -.26, 1.05, 1.3, .36, Sculpt.STEEL);
         if (i % 3 == 0) {
            s.bar(v(.3, 1.33, .04), v(1.35, 1.33, .12), v(0, 0, 1), .26, .05, HOT);
         } else if (i % 3 == 1) {
            s.limb(v(.3, 1.34, .02), v(.8, 1.34, .1), .08, HOT);
            s.limb(v(.8, 1.34, .1), v(1.05, 1.36, .36), .08, HOT);
         } else {
            s.disc(v(.68, 1.33, .06), v(0, 1, 0), .32, .05, 7, HOT);
         }
         // the vice
         s.box(-1.35, 1.02, .1, -.85, 1.16, .5, Sculpt.IRON);
         s.box(-1.32, 1.14, .14, -.88, 1.44, .26, Sculpt.IRON);
         s.box(-1.32, 1.14, .38, -.88, 1.44, .5, Sculpt.STEEL);
         s.limb(v(-1.1, 1.24, .46), v(-1.1, 1.24, .92), .08, Sculpt.STEEL);
         s.limb(v(-1.32, 1.24, .88), v(-.88, 1.24, .88), .05, Sculpt.BRASS);
         s.limb(v(-.55, 1.05, .3), v(-.1, 1.05, .42), .06, ASH);
         s.box(-.66, 1.02, .16, -.5, 1.14, .42, Sculpt.IRON);
      }
   }

   private static void toolWalls(SculptProps s) {
      // x, z, which way it looks, how many columns, what hangs there
      double[][] walls = {{-53.4, 27.5, 90, 10, 0}, {-53.4, 38.5, 90, 10, 1}, {-53.4, 10, 90, 7, 2}, {-53.4, -34, 90, 7, 0}, {53.4, 27.5, -90, 10, 2}, {53.4, 38.5, -90, 10, 0}, {53.4, -38.5, -90, 10, 1},
         {-27.5, -53.4, 0, 10, 2}, {27.5, -53.4, 0, 10, 1}};
      for (int i = 0; i < walls.length; i++) {
         double[] w = walls[i];
         int cols = (int)w[3];
         double half = cols * .42;
         s.blocksAt(w[0], 0, w[1], w[2]);
         s.bone("wall" + i, "root", v(0, 4, .2));
         s.box(-half - .1, 1, -.1, half + .1, 6.4, .1, Sculpt.SPRUCE);
         s.box(-half - .2, 6.3, -.1, half + .2, 6.55, .3, Sculpt.OLDBRASS);
         s.box(-half - .2, .8, -.1, half + .2, 1.05, .4, Sculpt.OLDBRASS);
         for (int row = 0; row < 5; row++) {
            double y = 6 - row * 1.04;
            s.box(-half, y - .04, .08, half, y + .06, .17, Sculpt.IRON);
            for (int c = 0; c < cols; c++) {
               double x = (c - (cols - 1) / 2.0) * .84;
               // one peg in twenty is empty
               if (hash(i, row, c) < .05) {
                  continue;
               }
               switch ((int)w[4]) {
                  case 0 -> {
                     s.box(x - .16, y - .88, .2, x + .16, y - .3, .24, Sculpt.STEEL);
                     s.box(x - .07, y - .32, .18, x + .07, y + .04, .27, Sculpt.BRASS);
                     s.box(x + .15, y - .86, .205, x + .2, y - .34, .235, Sculpt.IRON);
                  }
                  case 1 -> {
                     s.box(x - .05, y - .6, .19, x + .05, y + .04, .27, Sculpt.BRASS);
                     s.limb(v(x, y - .58, .23), v(x + .02, y - .82, .23), .07, Sculpt.STEEL);
                     s.limb(v(x + .02, y - .82, .23), v(x + .18, y - .88, .24), .06, Sculpt.STEEL);
                     s.limb(v(x + .18, y - .88, .24), v(x + .24, y - .7, .25), .05, Sculpt.STEEL);
                  }
                  default -> {
                     s.box(x - .1, y - .42, .18, x + .1, y - .02, .3, Sculpt.OLDBRASS);
                     s.box(x - .06, y - .36, .28, x + .06, y - .1, .32, Sculpt.STEEL);
                     s.limb(v(x, y - .4, .24), v(x, y - .92, .24), .04, Sculpt.STEEL);
                  }
               }
            }
         }
      }
   }

   private static void lamps(SculptProps s) {
      for (int i = 0; i < Floor03.LAMPS.length; i++) {
         s.blocksAt(Floor03.LAMPS[i][0], 0, Floor03.LAMPS[i][1], 0);
         s.bone("lamp" + i, "root", v(0, 31, 0));
         for (int q = 0; q < 14; q++) {
            s.bar(v(0, 15.6 + q * 1.1, 0), v(0, 16.6 + q * 1.1, 0), (q & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .3, .1, Sculpt.IRON);
         }
         s.disc(v(0, 15.4, 0), v(0, 1, 0), .4, .5, 5, Sculpt.OLDBRASS);
         s.disc(v(0, 14.9, 0), v(0, 1, 0), .62, .6, 6, VERD);
         s.disc(v(0, 14.45, 0), v(0, 1, 0), 1.05, .35, 7, VERD);
         s.ring(v(0, 14.2, 0), v(0, 1, 0), 1.25, .1, .3, 12, Sculpt.OLDBRASS, 0);
         s.disc(v(0, 14.2, 0), v(0, 1, 0), .72, .3, 6, Sculpt.LAMP);
         s.limb(v(-.95, 14.3, 0), v(-.3, 13.5, 0), .08, Sculpt.IRON);
         s.limb(v(.95, 14.3, 0), v(.3, 13.5, 0), .08, Sculpt.IRON);
         s.limb(v(-.34, 13.5, 0), v(.34, 13.5, 0), .1, Sculpt.IRON);
      }
   }

   private static void crate(SculptProps s, double w, double h, double d, boolean open) {
      double x = w / 2, z = d / 2;
      if (open) {
         s.box(-x + .06, 0, -z + .06, x - .06, h * .6, z - .06, HAY);
      } else {
         s.box(-x + .06, .02, -z + .06, x - .06, h - .05, z - .06, Sculpt.SPRUCE);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int q = 0; q < 3; q++) {
            double y = h * (q + .5) / 3;
            s.box(-x + .02, y - h * .145, side * z - .05, x - .02, y + h * .145, side * z + .05, ASH);
            s.box(side * x - .05, y - h * .145, -z + .06, side * x + .05, y + h * .145, z - .06, ASH);
         }
         for (int q = -1; q <= 1; q += 2) {
            s.box(side * x - .1, 0, q * z - .1, side * x + .1, h, q * z + .1, Sculpt.OAK);
            s.box(side * x - .13, h - .16, q * z - .13, side * x + .13, h + .02, q * z + .13, Sculpt.OLDBRASS);
         }
         // X: for the tenth floor
         s.bar(v(-x * .5, h * .22, side * (z + .07)), v(x * .5, h * .78, side * (z + .07)), v(0, 1, 0), .13, .03, Sculpt.RED);
         s.bar(v(x * .5, h * .22, side * (z + .075)), v(-x * .5, h * .78, side * (z + .075)), v(0, 1, 0), .13, .03, Sculpt.RED);
      }
      if (open) {
         for (int q = 0; q < 14; q++) {
            double a = q * 2.1, r = x * .7 * hash(q, 2, 9);
            s.bar(v(Math.cos(a) * r, h * .56, Math.sin(a) * r), v(Math.cos(a) * r * 1.5, h * (.78 + .3 * hash(q, 3, 9)), Math.sin(a) * r * 1.4), v(1, 0, .3), .14, .03, HAY);
         }
      }
   }

   private static void crates(SculptProps s) {
      for (int i = 0; i < CRATES.length; i++) {
         int[] at = CRATES[i];
         s.bone("crates" + i, "root", null);
         s.at(at[0] - .05, at[1], at[2], (hash(i, 1, 40) - .5) * 9, 16);
         crate(s, 2.7, 1.6, 2.6, false);
         if (at[3] > 2) {
            s.at(at[0] - .3, at[1] + 1.62, at[2] + .2, 8 - 16 * hash(i, 2, 40), 16);
            crate(s, 2, 1.3, 2, i == 0 || i == 2);
            if (i == 0 || i == 2) {
               // one of the four, finished, in its straw
               s.at(at[0] + 1.2 - .3, at[1] + 1.1, at[2] - .2, 12, 1.1);
               arm(s, "packed" + i, "crates" + i, 2, v(-3.5, 24, -6));
            }
         } else {
            s.at(at[0] + .5, at[1] + 1.62, at[2] - .4, 24 * hash(i, 3, 40), 16);
            crate(s, 1.3, .9, 1.3, false);
         }
         // a trolley's worth beside it
         s.bone("crates" + i, "", null);
      }
   }

   private static void racks(SculptProps s) {
      for (int i = 0; i < RACKS.length; i++) {
         s.blocksAt(RACKS[i][0], 0, RACKS[i][1], 0);
         s.bone("rack" + i, "root", v(0, 1.5, 0));
         for (int side = -1; side <= 1; side += 2) {
            s.box(side * 2.35 - .1, 0, -.12, side * 2.35 + .1, 3.1, .12, Sculpt.OAK);
            s.box(side * 2.35 - .16, 0, -.55, side * 2.35 + .16, .18, .55, Sculpt.OAK);
            s.bar(v(side * 2.35, .1, .5), v(side * 2.35, 1.2, .08), v(1, 0, 0), .12, .12, Sculpt.SPRUCE);
         }
         s.box(-2.5, 2.95, -.14, 2.5, 3.15, .14, Sculpt.OLDBRASS);
         s.box(-2.3, .3, -.08, 2.3, .42, .08, Sculpt.SPRUCE);
         for (int q = 0; q < 6; q++) {
            // dividers: the same letter A, and these have no light
            double x = -1.9 + q * .76, spread = .1 + .13 * hash(i, q, 41);
            s.disc(v(x, 2.7, .02), v(0, 0, 1), .22, .24, 5, Sculpt.BRASS);
            s.disc(v(x, 2.7, .16), v(0, 0, 1), .15, .06, 4, Sculpt.HOOD);
            s.limb(v(x, 2.84, 0), v(x, 2.98, 0), .07, Sculpt.IRON);
            for (int side = -1; side <= 1; side += 2) {
               s.bar(v(x + side * .05, 2.65, .02 * side), v(x + side * spread, 1.5, .02 * side), v(1, 0, 0), .13, .07, Sculpt.STEEL);
               s.bar(v(x + side * spread, 1.5, 0), v(x + side * spread * 1.6, .5, 0), v(1, 0, 0), .07, .06, Sculpt.STEEL);
               s.disc(v(x + side * spread, 1.5, 0), v(0, 0, 1), .1, .12, 3, Sculpt.OLDBRASS);
            }
            s.bar(v(x - spread * .8, 1.85, .05), v(x + spread * .8, 1.85, .05), v(0, 1, 0), .06, .04, Sculpt.BRASS);
         }
      }
   }

   /** Where the belts go in and out: curtains of chain, the furnace, gears behind grates. */
   private static void ends(SculptProps s) {
      double[][] mouths = {{-47.4, 20}, {47.4, 20}, {47.4, 0}, {-47.4, 0}, {-47.4, -20}};
      for (int i = 0; i < mouths.length; i++) {
         s.blocksAt(mouths[i][0], 0, mouths[i][1], 0);
         s.bone("curtain" + i, "root", v(0, 3.4, 0));
         s.limb(v(0, 3.4, -2.6), v(0, 3.4, 2.6), .2, Sculpt.IRON);
         for (int q = 0; q < 13; q++) {
            double z = -2.4 + q * .4;
            for (int k = 0; k < 5; k++) {
               s.bar(v(0, 3.3 - k * .64, z), v(0, 2.72 - k * .64, z), ((q + k) & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .2, .07, (q & 1) == 0 ? Sculpt.IRON : Sculpt.OLDBRASS);
            }
         }
      }
      s.blocksAt(-47.3, 0, 20, 0);
      s.bone("furnace", "root", v(0, 3, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * i / 9, b = Math.PI * (i + 1) / 9;
         s.bar(v(0, 3 + Math.sin(a) * 2.2, Math.cos(a) * 3.2), v(0, 3 + Math.sin(b) * 2.2, Math.cos(b) * 3.2), v(1, 0, 0), .8, .5, i % 2 == 0 ? Sculpt.OLDBRASS : Sculpt.IRON);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.box(-.4, 0, side * 3.2 - .3, .4, 3.1, side * 3.2 + .3, Sculpt.IRON);
         s.box(-.2, 6.2, side * 1.4 - .1, 0, 9, side * 1.4 + .1, Sculpt.IRON);
      }
      // its door, drawn up; a fan of dials
      s.box(-.24, 4.9, -2.2, .1, 7, 2.2, Sculpt.BLACK);
      s.box(.05, 5.2, -1.9, .2, 5.5, 1.9, Sculpt.OLDBRASS);
      s.box(.05, 6.4, -1.9, .2, 6.7, 1.9, Sculpt.OLDBRASS);
      for (int i = -1; i <= 1; i++) {
         s.disc(v(.2, 5.95, i * 1.2), v(1, 0, 0), .34, .16, 5, Sculpt.BRASS);
         s.disc(v(.28, 5.95, i * 1.2), v(1, 0, 0), .24, .12, 5, i == 0 ? HOT : PAPER);
      }
      for (int i = 0; i < 6; i++) {
         int side = i < 3 ? 1 : -1;
         double z = (i % 3) * 4.9 + (side > 0 ? 5 : -15);
         s.at(side * 49.7, 2.2 + (i % 2) * .5, z, 0, 5);
         s.bone("gear" + i, "root", v(0, 0, 0));
         s.gear(v(0, 0, 0), v(1, 0, 0), i % 2 == 0 ? 7 : 6, i % 2 == 0 ? Sculpt.OLDBRASS : COPPER);
      }
      // steam pipes along the housings' north sides
      s.blocksAt(0, 0, 0, 0);
      s.bone("pipes", "root", v(0, 12, 0));
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 2; k++) {
            for (int z = -44; z < 44; z += 22) {
               s.limb(v(side * (52.6 - k * .5), 24 + k * .8, z), v(side * (52.6 - k * .5), 24 + k * .8, z + 22), .36, k == 0 ? COPPER : Sculpt.OLDBRASS);
               s.disc(v(side * (52.6 - k * .5), 24 + k * .8, z), v(0, 0, 1), .34, .4, 5, Sculpt.BRASS);
            }
         }
      }
   }
}
