package com.sololeveling;

import java.util.List;

/** What is carved on floor 16: the hall's fittings, the machines, the crowns and the four that are made of them. */
public final class Floor16Shapes extends Sculpt {
   /** Molten gold, from the bank to the middle; full bright, and streaked along its flow. */
   static final Mat EDGE = mat(CLOTH, 1.1, 0, 0xc8761c, 0xb96616, 0xd98a24), MID = mat(CLOTH, 1.6, 0, 0xf2a52e, 0xe8982a, 0xffb63c), HEART = mat(CLOTH, 2.6, 0, 0xffd97c, 0xffcd62, 0xffe6a0),
      GLEAM = mat(GLOW, 2.2, 0, 0xffbe4c), HOT = mat(GLOW, 4, 0, 0xfff2d4), WHITE = mat(GLOW, 6, 0, 0xf2f8ff);
   /** The same gold when it has set. */
   static final Mat SETG = mat(METAL, 0, .5, 0xa98434, 0x97752c, 0xb8923e), SETD = mat(METAL, 0, .4, 0x80632a, 0x735824, 0x8d6f31), SEAM = mat(CLOTH, 0, .1, 0x54401f, 0x49371a);
   static final Mat BRIGHT = mat(METAL, .3, .9, 0xf2b93e, 0xe3a835, 0xffca58), CRUST = mat(ROCK, 0, .1, 0x2b221d, 0x352920, 0x211a16), CLAY = mat(ROCK, 0, .05, 0x8c4d37, 0x7e4431, 0x9a5841), CLAYIN = mat(ROCK, 0, .05, 0x5c3022, 0x50291d),
      PLASTER = mat(CLOTH, 0, .1, 0xd6d0c2, 0xcac3b4, 0xe0dbce), WAX = mat(CLOTH, .05, .3, 0xd9b45c, 0xcaa44c, 0xe4c372), SHADE = mat(CLOTH, 0, 0, 0x6e675c), VOIDB = mat(CLOTH, 0, 0, 0x07060a), HOOPG = mat(METAL, 0, .9, 0xc99a35, 0xb98b2d, 0xdcae4c);

   static final List<String> ALL = List.of("hall", "hammer", "wheel", "crane", "crown", "pillar", "last", "rod", "arm", "hoop", "puddle", "remains", "spill", "flock", "dross", "dross_set", "sprue", "sprue_set", "mould", "refused");

   /** The hammer: its axle's place, the arm to its head, how far it is lowered and raised, in degrees. */
   public static final double AXLE_Y = 18, AXLE_Z = -36, ARM = 36, DOWN = 15.7;
   public static final double WHEEL_Y = 15, WHEEL_Z = -53, CAM = 9;
   /** The crane: its post, and how far out its tongs hang; the anvil, the king's head and the chute are all that far. */
   public static final double POST_X = 8, POST_Z = 4.5, REACH = 9.18, BROW = 3.62;
   /** The pillar of the moment: crowns in it, and how much higher each sits. */
   public static final int STACK = 30;
   public static final double PITCH = .3;
   /** Ticks a Sprue's thrown arm is in the air. */
   public static final int ARM_FLIES = 20;

   private Floor16Shapes() {
   }

   /** The tick of the moment at which crown {@code i} settles on the pillar: slowly, then as quick as a ratchet. */
   public static float settles(int i) {
      return i == 0 ? 62 : i == 1 ? 86 : 86 + 74 * (float)Math.pow((i - 1) / 28.0, .62);
   }

   static void shape(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "hammer" -> hammer(s);
         case "wheel" -> wheel(s);
         case "crane" -> crane(s);
         case "crown" -> {
            for (int k = 1; k <= Floor16Crown.KINDS; k++) {
               s.bone("c", "root", v(0, 0, 0));
               for (int m = 0; m < 3; m++) {
                  s.bone("k" + k + "m" + m, "c", v(0, 0, 0));
                  Floor16Crown.draw(s, v(0, 0, 0), Floor16Crown.RADIUS, k, true, m == 0 ? HOT : m == 1 ? MID : GOLD, m == 0 ? HOT : m == 1 ? EDGE : OLDBRASS);
               }
            }
         }
         case "last" -> {
            s.bone("c", "root", v(0, 0, 0));
            Floor16Crown.draw(s, v(0, 0, 0), Floor16Crown.RADIUS, Floor16Crown.PLAIN, false);
         }
         case "pillar" -> pillar(s);
         case "rod" -> {
            s.bone("rod", "root", v(0, 22, 0));
            rod(s, v(0, 22, -11), v(0, 22.4, 13), BRIGHT, HEART);
            s.bone("trail", "rod", v(0, 22, -11));
            s.limb(v(0, 22, -11), v(0, 22, -26), .5, GLEAM);
            s.limb(v(.7, 22.5, -13), v(.7, 22.5, -20), .3, HEART);
         }
         case "arm" -> {
            s.bone("arm", "root", v(0, 0, 0));
            torn(s, v(0, 0, 0), BRIGHT, HOOPG, HEART);
         }
         case "hoop" -> {
            s.bone("hoop", "root", v(0, 8.4, 0));
            Floor16Crown.stamp(s, crown(Floor16Crown.PLAIN, true, GOLD), v(-.2, 8.4 / 16, 0), v(1, 0, 0), 0, 1);
         }
         case "puddle" -> puddle(s);
         case "remains" -> {
            s.bone("pool", "root", v(0, 0, 0));
            splat(s, 9.5, SETD, SETG, 31);
            s.bone("glow", "pool", v(0, 0, 0));
            for (int i = 0; i < 5; i++) {
               double a = i * 1.26 + .4;
               s.bar(v(Math.cos(a) * 2, .85, Math.sin(a) * 2), v(Math.cos(a + .3) * 7, .8, Math.sin(a + .3) * 7), v(-Math.sin(a), 0, Math.cos(a)), .7, .3, GLEAM);
            }
            s.bone("crown", "root", v(0, 1, 0));
            Floor16Crown.draw(s, v(0, .6, 0), Floor16Crown.RADIUS, Floor16Crown.THORNED, true);
         }
         case "spill", "flock" -> {
            for (int i = 0; i < 18; i++) {
               s.bone("q" + i, "root", v(0, 0, 0));
               Floor16Crown.drawFar(s, v(0, -3, 0), Floor16Crown.RADIUS, 1 + i % 6);
            }
         }
         case "dross", "dross_set" -> dross(s, name.length() > 5);
         case "sprue", "sprue_set" -> sprue(s, name.length() > 5);
         case "mould" -> mould(s);
         case "refused" -> refused(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- small pieces

   private static SculptProps crown(int kind, boolean near, Mat metal) {
      SculptProps c = new SculptProps();
      if (near) {
         Floor16Crown.draw(c, v(0, 0, 0), Floor16Crown.RADIUS, kind, true, metal, metal == GOLD ? OLDBRASS : SETD);
      } else {
         Floor16Crown.drawFar(c, v(0, 0, 0), Floor16Crown.RADIUS, kind, metal);
      }
      return c;
   }

   /** A chain hanging down from a place, its links turned in turn. In the units of the moment. */
   private static void links(SculptProps s, double[] from, int n, double each, double thick) {
      for (int i = 0; i < n; i++) {
         double y = from[1] - i * each;
         double[] side = (i & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1);
         for (int j = -1; j <= 1; j += 2) {
            s.bar(v(from[0] + side[0] * j * thick * .7, y, from[2] + side[2] * j * thick * .7), v(from[0] + side[0] * j * thick * .7, y - each * 1.2, from[2] + side[2] * j * thick * .7), side, thick * .5, thick * .42, IRON);
         }
      }
   }

   /** Three thin bars crossing: the white glint that says a blow is coming. */
   private static void flash(SculptProps s, String name, String parent, double[] at, double size) {
      s.bone(name, parent, at);
      s.limb(v(at[0] - size, at[1], at[2]), v(at[0] + size, at[1], at[2]), size * .09, WHITE);
      s.limb(v(at[0], at[1] - size * 1.4, at[2]), v(at[0], at[1] + size * 1.4, at[2]), size * .1, WHITE);
      s.limb(v(at[0], at[1], at[2] - size), v(at[0], at[1], at[2] + size), size * .09, WHITE);
      s.limb(v(at[0] - size * .4, at[1] - size * .4, at[2]), v(at[0] + size * .4, at[1] + size * .4, at[2]), size * .16, WHITE);
   }

   /** A rod of the pouring channel: a collar where it left the body, thinner to its broken end. */
   private static void rod(SculptProps s, double[] a, double[] b, Mat m, Mat hot) {
      double[] d = norm(sub(b, a));
      s.disc(mix(a, b, .04), d, 1.25, 1.1, 3, m);
      s.limb(a, mix(a, b, .56), 1.36, m);
      s.limb(mix(a, b, .5), mix(a, b, .93), 1.02, m);
      s.disc(mix(a, b, .53), d, .86, .7, 3, m);
      s.shard(mix(a, b, .9), v(b[0] + d[0], b[1] + d[1] + .3, b[2] + d[2]), .74, hot);
   }

   /** An arm off its shoulder, lying along z with its hand to the front: the stump still glows. */
   private static void torn(SculptProps s, double[] at, Mat m, Mat d, Mat hot) {
      double[] sh = v(at[0], at[1], at[2] - 7), el = v(at[0] + 2.4, at[1] + 1.6, at[2]), hd = v(at[0], at[1], at[2] + 7);
      s.disc(sh, v(.3, .2, 1), 1.7, 2, 4, d);
      s.shard(sh, v(sh[0] - .8, sh[1] + .6, sh[2] - 4), 1.8, hot);
      s.shard(sh, v(sh[0] + 1.2, sh[1] - .8, sh[2] - 2.6), 1.2, hot);
      s.limb(sh, el, 1.8, m);
      s.limb(mix(sh, el, .2), mix(sh, el, .7), 2.1, m);
      s.disc(el, v(1, 0, 0), 1.2, 1.7, 3, d);
      s.limb(el, hd, 1.4, m);
      s.disc(hd, v(0, 0, 1), 1.2, 1.5, 3, m);
      for (int f = -1; f <= 1; f++) {
         s.shard(hd, v(hd[0] + f * 1.8, hd[1] + .4 * f, hd[2] + 4), .8, m);
      }
      // the rod that stood out at its elbow
      rod(s, el, v(el[0] + 5.6, el[1] + 3.4, el[2] - 5), m, hot);
   }

   /** A flat run of metal with a ragged edge, about its middle. */
   private static void splat(SculptProps s, double r, Mat rim, Mat in, int seed) {
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9 + hash(i, seed, 1) * .5, l = r * (.78 + .34 * hash(i, seed, 2)), w = r * (.42 + .2 * hash(i, seed, 3));
         s.bar(v(0, .22 + i * .012, 0), v(Math.cos(a) * l, .2 + i * .012, Math.sin(a) * l), v(-Math.sin(a), 0, Math.cos(a)), w, .44, rim);
         s.bar(v(0, .44 + i * .012, 0), v(Math.cos(a) * l * .8, .4 + i * .012, Math.sin(a) * l * .8), v(-Math.sin(a), 0, Math.cos(a)), w * .7, .4, in);
      }
   }

   private static void puddle(SculptProps s) {
      s.bone("pool", "root", v(0, 0, 0));
      splat(s, 21, EDGE, MID, 5);
      for (int i = 0; i < 6; i++) {
         double a = i * 1.05 + .2, r = 4 + 9 * hash(i, 2, 8);
         s.bar(v(Math.cos(a) * r * .3, .95, Math.sin(a) * r * .3), v(Math.cos(a) * r * 1.2, .9, Math.sin(a) * r * 1.2), v(-Math.sin(a), 0, Math.cos(a)), 2.2, .3, HEART);
         s.bar(v(Math.cos(a + .6) * r, 1, Math.sin(a + .6) * r), v(Math.cos(a + .8) * (r + 3.4), 1, Math.sin(a + .8) * (r + 3.4)), v(0, 0, 1), 2.4, .4, CRUST);
      }
      s.bone("skin", "root", v(0, 0, 0));
      splat(s, 21.4, SETD, SETG, 5);
      s.bone("gob", "root", v(0, 8, 0));
      s.disc(v(0, 8, 0), v(0, 1, 0), 4.6, 5.4, 4, MID);
      s.disc(v(0, 8, 0), v(1, 0, .3), 4.2, 5, 3, HEART);
      for (int i = 0; i < 6; i++) {
         double a = i * 1.05;
         s.shard(v(Math.cos(a) * 2, 9, Math.sin(a) * 2), v(Math.cos(a) * 5.6, 15 + 5 * hash(i, 1, 1), Math.sin(a) * 5.6), 2.2, i % 2 == 0 ? MID : EDGE);
      }
   }

   /** A plaster head without hair, eyes shut, 16 units high: how wide it is, and how much wax has been built on it. */
   private static void head(SculptProps s, double wide, int wax, double low) {
      Mat top = wax == 2 ? WAX : PLASTER;
      double w = wide, f = wax == 2 ? 4.4 : w;
      s.disc(v(0, .7, 0), v(0, 1, 0), 4.6, 1.4, 4, OLDBRASS);
      s.disc(v(0, 2.9, -.3), v(0, 1, 0), f * .56, 3.8, 4, PLASTER);
      s.disc(v(0, 5.7 - low, .9), v(0, 1, 0), f * .7, 2.8, 4, PLASTER);
      s.disc(v(0, 8, .3), v(0, 1, 0), wax == 2 ? w * .86 : w * .93, 3, 4, top);
      s.disc(v(0, 10.7, 0), v(0, 1, 0), w, 3, 4, top);
      s.disc(v(0, 12.9, -.2), v(0, 1, 0), w * .88, 1.9, 4, top);
      s.disc(v(0, 14.3, -.3), v(0, 1, 0), w * .64, 1.3, 4, top);
      s.disc(v(0, 15.1, -.3), v(0, 1, 0), w * .36, .8, 3, top);
      // the face
      double z = wax == 2 ? w * .9 : w * .92, y = -low * 1.6;
      s.bar(v(0, 10.4 + y, z + .1), v(0, 7.3 + y, z + 1.4), v(1, 0, 0), 1.3, 1.1, PLASTER);
      s.bar(v(-2.7, 10.7 + y, z), v(2.7, 10.7 + y, z), v(0, 1, 0), .9, .9, PLASTER);
      for (int i = -1; i <= 1; i += 2) {
         s.bar(v(i * .9, 9.3 + y, z + .5), v(i * 2.9, 9.2 + y, z - .1), v(0, 1, 0), 1.3, .7, PLASTER);
         s.bar(v(i * .9, 8.75 + y, z + .75), v(i * 2.9, 8.7 + y, z + .15), v(0, 1, 0), .22, .4, SHADE);
         s.bar(v(i * f * .95, 10 + y, -.2), v(i * f * 1.04, 7 + y, -.5), v(0, 0, 1), 1.8, .8, PLASTER);
      }
      s.bar(v(-1.5, 6 + y, z + .5), v(1.5, 6 + y, z + .5), v(0, 1, 0), .24, .5, SHADE);
      s.bar(v(-1.2, 5.5 + y, z + .45), v(1.2, 5.5 + y, z + .45), v(0, 1, 0), .7, .7, PLASTER);
   }

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      rivers(s);
      fall(s);
      fires(s);
      heaps(s);
      beds(s);
      niches(s);
      // the king's head on its brass post, the lamp over it, the chute's rim, and the crane's floor plate
      s.bone("cast", "root", v(0, 3, 9));
      s.disc(v(0, .12, 9), v(0, 1, 0), .8, .24, 6, OLDBRASS);
      s.disc(v(0, .34, 9), v(0, 1, 0), .52, .24, 5, BRASS);
      s.limb(v(0, .3, 9), v(0, 2.9, 9), .26, BRASS);
      for (int i = 0; i < 3; i++) {
         s.disc(v(0, .9 + i * .8, 9), v(0, 1, 0), .22, .12, 4, OLDBRASS);
      }
      s.disc(v(0, 2.96, 9), v(0, 1, 0), .5, .14, 6, BRASS);
      s.at(0, 3.02, 9, 0, 1.0);
      head(s, 6.1, 0, 0);
      s.blocksAt(0, 0, 0, 0);
      s.bone("lampframe", "root", v(-2, 8, 9.8));
      s.disc(v(-2, 6.9, 9.8), v(0, 1, 0), .8, .2, 6, IRON);
      s.disc(v(-2, 7.15, 9.8), v(0, 1, 0), .5, .4, 5, OLDBRASS);
      links(s, v(-2, 11.9, 9.8), 12, .4, .16);
      s.limb(v(-2, 11.8, 9.8), v(-2, 47, 9.8), .07, IRON);
      s.bone("lamp", "lampframe", v(-2, 6.7, 9.8));
      s.disc(v(-2, 6.72, 9.8), v(0, 1, 0), .56, .18, 6, mat(GLOW, 6, 0, 0xf4f2ea));
      s.bone("chute", "root", v(8, 1, -4.7));
      s.ring(v(8, .45, -4.7), v(0, 1, 0), 1.24, .3, .9, 10, IRON, 0);
      s.ring(v(8, .95, -4.7), v(0, 1, 0), 1.3, .46, .16, 10, OLDBRASS, 0);
      s.disc(v(8, .82, -4.7), v(0, 1, 0), 1.1, .06, 5, VOIDB);
      for (int i = 0; i < 5; i++) {
         double a = i * 1.257;
         s.bar(v(8 + Math.cos(a) * 1.5, 0, -4.7 + Math.sin(a) * 1.5), v(8 + Math.cos(a) * 1.3, 1, -4.7 + Math.sin(a) * 1.3), v(-Math.sin(a), 0, Math.cos(a)), .3, .2, IRON);
      }
      // the grates the gold runs out by
      s.bone("grates", "root", v(0, 0, 33));
      for (int i = -4; i <= 4; i++) {
         s.limb(v(i * .76, -.7, 32.7), v(i * .76, .55 + .1 * (i & 1), 34), .16, IRON);
      }
      s.limb(v(-3.6, .1, 33.55), v(3.6, .1, 33.55), .24, OLDBRASS);
      speck(s, "grates", v(0, 1.5, 33));
      s.bone("grateE", "root", v(63, 1, 13));
      for (int i = -4; i <= 4; i++) {
         s.limb(v(62.6, -.8, 13 + i * .8), v(63, 3, 13 + i * .8), .18, IRON);
      }
      for (double y : new double[] {.4, 1.7, 2.9}) {
         s.limb(v(62.5, y, 9.4), v(62.5, y, 16.6), .24, OLDBRASS);
      }
      speck(s, "grateE", v(60, 1.5, 13));
      // nine heads, and a tenth place left bare
      double[][] at = {{17, 60}, {-17, 60}, {17, 56}, {-17, 56}, {17, 52}, {-17, 52}, {17, 48}, {-17, 48}, {-11, 48}};
      for (int i = 0; i < 9; i++) {
         s.bone("head" + i, "root", v(at[i][0], 6, at[i][1]));
         s.at(at[i][0], 6, at[i][1], at[i][0] > 0 ? -90 : i == 8 ? 60 : 90, 1);
         int wax = i / 3;
         head(s, wax == 2 ? 6 : 4.6 + (i % 3) * .15, wax, wax == 2 ? .5 + (i - 6) * .5 : 0);
         // the same line round every brow
         s.ring(v(0, 10.9, 0), v(0, 1, 0), 6.35, .3, .5, 12, GOLD, 0);
         for (int k = 0; k < 8 && wax < 2; k++) {
            double a = Math.PI / 4 * k + .3, c = Math.cos(a), q = Math.sin(a);
            if (wax == 1) {
               s.bar(v(c * 4.2, 10.9 + hash(k, i, 1) * .6, q * 4.2), v(c * 6.1, 10.7, q * 6.1), v(-q, 0, c), 3.4, 2.4 + hash(k, i, 2) * 1.6, WAX);
               if (k % 2 == 0) {
                  s.shard(v(c * 5.6, 10, q * 5.6), v(c * 5.4, 6.5 - 2 * hash(k, i, 3), q * 5.4), 1, WAX);
               }
            } else if (k % 2 == 0) {
               s.limb(v(c * 6.3, 11, q * 6.3), v(0, 17.4, 0), .16, IRON);
            }
         }
         if (wax == 2) {
            for (int k = 0; k < 6; k++) {
               double a = k * 1.05;
               s.shard(v(Math.cos(a) * 5.6, 10, Math.sin(a) * 5.4), v(Math.cos(a) * 5, 4.5 - 2 * hash(k, i, 5), Math.sin(a) * 5), 1.7, WAX);
            }
         }
         s.blocksAt(0, 0, 0, 0);
      }
      // ladles on long chains, near and far
      double[][] ladle = {{-24, 15, 20}, {27, 19, 16}, {-30, 22, -30}, {18, 24, -48}, {-9, 27, 33}};
      for (int i = 0; i < ladle.length; i++) {
         double x = ladle[i][0], y = ladle[i][1], z = ladle[i][2];
         s.bone("ladle" + i, "root", v(x, Floor16Room.vault(x, z), z));
         s.disc(v(x, y, z), v(0, 1, 0), 1.2, .5, 6, BLACK);
         s.disc(v(x, y + .9, z), v(0, 1, 0), 1.5, 1.4, 6, IRON);
         s.disc(v(x, y + 1.62, z), v(0, 1, 0), 1.66, .24, 6, OLDBRASS);
         s.disc(v(x, y + 1.76, z), v(0, 1, 0), 1.2, .06, 5, i % 2 == 0 ? MID : VOIDB);
         for (int k = -1; k <= 1; k += 2) {
            s.limb(v(x + k * 1.6, y + .9, z), v(x + k * 1.5, y + 3, z), .16, IRON);
            s.limb(v(x + k * 1.5, y + 3, z), v(x, y + 3.7, z), .16, IRON);
         }
         links(s, v(x, y + 5, z), 4, .5, .22);
         s.limb(v(x, y + 5, z), v(x, Floor16Room.vault(x, z), z), .1, IRON);
      }
   }

   /** Each piece: molten in five lanes (g), what drifts on it (a, b), its skin when set (s), and the skin's cracks (c, d). */
   private static void rivers(SculptProps s) {
      for (int i = 0; i < Floor16Gold.PIECES.size(); i++) {
         Floor16Gold.Piece p = Floor16Gold.PIECES.get(i);
         double[] side = v(p.dz(), 0, -p.dx());
         double y = Floor16Gold.TOP + p.lift(), half = p.length() / 2 + (p.far() == Floor16Gold.RING ? .5 : .9);
         double mid = Math.sin(i * 1.3) * .7, e0 = -2.2 - .5 * hash(i, 1, 1) + mid * .4, c0 = mid - .8 - .5 * hash(i, 2, 1), c1 = mid + .8 + .5 * hash(i, 3, 1), e1 = 2.2 + .5 * hash(i, 4, 1) + mid * .4;
         double[] cut = {-3.8, e0, c0, c1, e1, 3.8};
         double[] pivot = v(p.x(), y, p.z());
         s.bone("g" + i, "root", pivot);
         for (int k = 0; k < 5; k++) {
            lie(s, p, 0, (cut[k] + cut[k + 1]) / 2, y - .04, half * 2, cut[k + 1] - cut[k], .08, k == 2 ? HEART : k == 1 || k == 3 ? MID : EDGE, 0, 0);
         }
         for (int k = 0; k < 2; k++) {
            s.bone((k == 0 ? "a" : "b") + i, "root", pivot);
            for (int j = 0; j < 4; j++) {
               double q = (hash(i, j, k + 4) - .5) * 5.6, l = (hash(i, j, k + 8) - .5) * 1.6;
               lie(s, p, l, q, y + .012 + j * .003, .7 + 1.3 * hash(i, j, k + 12), .14 + .3 * hash(i, j, k + 14), .03, j == 0 ? CRUST : j == 1 ? EDGE : HEART, (hash(i, j, 21) - .5) * .5, 0);
            }
         }
         s.bone("s" + i, "root", pivot);
         lie(s, p, 0, 0, y + .01, half * 2, 7.6, .06, SETD, 0, 0);
         for (int j = 0; j < 8; j++) {
            double l = ((j % 4 + .5) / 4 - .5) * half * 1.8 + (hash(i, j, 31) - .5) * .5, q = (j < 4 ? -1.75 : 1.75) + (hash(i, j, 32) - .5) * 1.1;
            lie(s, p, l, q, y + .045 + j * .004, 1.2 + .9 * hash(i, j, 33), 2.4 + 1.3 * hash(i, j, 34), .05, hash(i, j, 35) < .6 ? SETG : SETD, (hash(i, j, 36) - .5) * .9, (hash(i, j, 37) - .5) * .035);
         }
         for (int k = 0; k < 2; k++) {
            s.bone((k == 0 ? "c" : "d") + i, "root", pivot);
            for (int j = 0; j < 3; j++) {
               double l = -half, q = (j - 1) * 2.3 + (hash(i, j, 41 + k) - .5) * 1.6;
               for (int n = 0; n < 2; n++) {
                  double l1 = l + half * (.7 + .6 * hash(i, j * 3 + n, 43 + k)), q1 = q + (hash(i, j * 3 + n, 45 + k) - .5) * 2.4;
                  l1 = Math.min(half, l1);
                  s.bar(on(p, l, q, y + .115 + k * .006), on(p, l1, q1, y + .115 + k * .006), side, k == 0 ? .1 : .26, .03, k == 0 ? MID : GLEAM);
                  l = l1;
                  q = q1;
               }
            }
         }
      }
   }

   /** A place on a river's piece: along it, across it. */
   private static double[] on(Floor16Gold.Piece p, double along, double over, double y) {
      return v(p.x() + p.dx() * along + p.dz() * over, y, p.z() + p.dz() * along - p.dx() * over);
   }

   private static void lie(SculptProps s, Floor16Gold.Piece p, double along, double over, double y, double length, double wide, double thick, Mat m, double turn, double tilt) {
      double c = Math.cos(turn), q = Math.sin(turn);
      double dx = p.dx() * c + p.dz() * q, dz = p.dz() * c - p.dx() * q;
      double[] at = on(p, along, over, y);
      s.bar(v(at[0] - dx * length / 2, y - tilt * length / 2, at[2] - dz * length / 2), v(at[0] + dx * length / 2, y + tilt * length / 2, at[2] + dz * length / 2), v(dz, 0, -dx), wide, thick, m);
   }

   private static void fall(SculptProps s) {
      double x = -45, z = -53, top = Floor16Room.TAP;
      s.bone("tap", "root", v(x, top, z));
      for (int i = -1; i <= 1; i += 2) {
         s.bar(v(x + i * 1.5, top + .5, z - 3.6), v(x + i * 1.36, top + .1, z + .5), v(1, 0, 0), .34, 1.3, OLDBRASS);
      }
      s.bar(v(x, top - .1, z - 3.6), v(x, top - .45, z + .6), v(1, 0, 0), 3, .36, BRASS);
      s.bar(v(x, top + .3, z - 3.6), v(x, top - .1, z + .3), v(1, 0, 0), 2.5, .4, HEART);
      s.disc(v(x, top + .4, z - 1.7), v(0, 0, 1), 2.3, .4, 6, IRON);
      for (int i = 0; i < 6; i++) {
         double a = i * 1.047;
         s.limb(v(x + Math.cos(a) * 1.9, top + .4 + Math.sin(a) * 1.9, z - 1.5), v(x + Math.cos(a) * 1.9, top + .4 + Math.sin(a) * 1.9, z - 1.2), .4, BRASS);
      }
      s.bone("stream", "root", v(x, top, z));
      for (int i = 0; i < 4; i++) {
         double y1 = top - .1 - i * top / 4, y0 = y1 - top / 4 - .4, w = 2.3 - i * .22;
         s.bar(v(x, y1, z + .4), v(x, y0, z + .42), v(1, 0, 0), w, .5, EDGE);
         s.bar(v(x + .1, y1, z + .5), v(x - .1, y0, z + .52), v(1, 0, 0), w * .66, .5, MID);
         s.bar(v(x - .15, y1, z + .58), v(x + .1, y0, z + .6), v(1, 0, 0), w * .26, .5, HEART);
      }
      for (int i = 0; i < 8; i++) {
         s.bone("drop" + i, "root", v(x, top, z + .6));
         double q = (hash(i, 1, 51) - .5) * 1.9;
         s.bar(v(x + q, top + 1.6, z + .74), v(x + q, top - 1.4, z + .76), v(1, 0, 0), .2 + .3 * hash(i, 2, 51), .4, i % 3 == 0 ? MID : HEART);
         s.shard(v(x + q * 1.15, top + .3, z + .9), v(x + q * 1.2, top - 1.6, z + .95), .24, GLEAM);
      }
      for (int i = 0; i < 6; i++) {
         double a = i * 1.047 + .3;
         s.bone("splash" + i, "root", v(x, -.4, z + .5));
         s.shard(v(x + Math.cos(a) * .7, -.4, z + .5 + Math.sin(a) * .7), v(x + Math.cos(a) * 1.7, 1 + .5 * hash(i, 1, 5), z + .5 + Math.sin(a) * 1.7), .34, i % 2 == 0 ? HEART : MID);
      }
   }

   private static void fires(SculptProps s) {
      for (int i = 0; i < Floor16Room.FIRES.length; i++) {
         double[] f = Floor16Room.FIRES[i];
         double x = f[0] + f[2] * .6, z = f[1] + f[3] * .6, y = 7;
         s.bone("fire" + i, "root", v(x, y, z));
         s.limb(v(f[0] - f[2] * .6, y - 1.4, f[1] - f[3] * .6), v(x, y - .3, z), .18, IRON);
         s.limb(v(f[0] - f[2] * .6, y + .3, f[1] - f[3] * .6), v(x, y, z), .14, IRON);
         s.disc(v(x, y - .1, z), v(0, 1, 0), .5, .16, 4, IRON);
         for (int k = 0; k < 7; k++) {
            double a = k * .898;
            s.limb(v(x + Math.cos(a) * .46, y - .1, z + Math.sin(a) * .46), v(x + Math.cos(a) * .82, y + 1, z + Math.sin(a) * .82), .1, IRON);
         }
         s.ring(v(x, y + .55, z), v(0, 1, 0), .7, .08, .12, 8, OLDBRASS, 0);
         s.disc(v(x, y + .2, z), v(0, 1, 0), .52, .4, 4, CRUST);
         s.bone("flame" + i, "fire" + i, v(x, y + .3, z));
         for (int k = 0; k < 4; k++) {
            double a = k * 1.6 + i;
            s.shard(v(x + Math.cos(a) * .25, y + .3, z + Math.sin(a) * .25), v(x + Math.cos(a) * .1, y + 1.2 + .5 * hash(k, i, 6), z + Math.sin(a) * .1), .36, k % 2 == 0 ? GLEAM : HEART);
         }
      }
   }

   private static void heaps(SculptProps s) {
      for (Object[] part : Floor16Heap.draw(s)) {
         speck(s, (String)part[0], (double[])part[1]);
      }
      s.bone("root", "", null);
   }

   /** A hall's part is lit by the air at its middle: a grain of iron far out moves that middle to {@code to}, out of the stone. */
   private static void speck(SculptProps s, String bone, double[] to) {
      double[] low = {1e9, 1e9, 1e9}, high = {-1e9, -1e9, -1e9};
      for (Box b : s.bones.get(s.index(bone)).boxes) {
         double[] c = {b.cx, b.cy, b.cz};
         for (int i = 0; i < 3; i++) {
            double r = Math.abs(b.r[i]) * b.hx + Math.abs(b.r[3 + i]) * b.hy + Math.abs(b.r[6 + i]) * b.hz;
            low[i] = Math.min(low[i], c[i] - r);
            high[i] = Math.max(high[i], c[i] + r);
         }
      }
      double[] at = new double[3];
      for (int i = 0; i < 3; i++) {
         at[i] = to[i] > (low[i] + high[i]) / 2 ? 2 * to[i] - low[i] : 2 * to[i] - high[i];
      }
      s.bone(bone, "", null);
      s.part(at[0] - .004, at[1] - .004, at[2] - .004, at[0] + .004, at[1] + .004, at[2] + .004, IRON);
      s.bone("root", "", null);
   }

   private static void beds(SculptProps s) {
      int n = 0;
      for (int[] b : Floor16Room.BEDS) {
         s.bone("bed" + b[0] + "_" + b[1], "root", v(b[0] + 4, 1, b[1] + 4));
         for (int k = 0; k < 4; k++, n++) {
            double x = b[0] + 2.3 + (k % 2) * 3.4, z = b[1] + 2.3 + (k / 2) * 3.4, r = .95;
            boolean full = n % 5 == 1;
            s.ring(v(x, .02, z), v(0, 1, 0), r, .34, .3, 8, CLAY, 0);
            s.ring(v(x, .16, z), v(0, 1, 0), r + .12, .14, .1, 8, IRON, 0);
            s.disc(v(x, .02, z), v(0, 1, 0), r - .12, .1, 4, full ? MID : CLAYIN);
            s.disc(v(x, .06, z), v(0, 1, 0), .42, .16, 4, CLAY);
            if (full) {
               s.ring(v(x, .09, z), v(0, 1, 0), .62, .22, .05, 8, HEART, 0);
            }
            s.limb(v(x + r, .2, z), v(x + r + .9, .34, z + .2), .1, IRON);
         }
      }
      // the two open moulds the first Sprues stand in
      for (int i = 0; i < 2; i++) {
         double x = i == 0 ? -17 : -13;
         for (int side = -1; side <= 1; side += 2) {
            SculptProps half = new SculptProps();
            half(half, side, "root");
            s.bone("open" + i, "root", v(x, 1, 28));
            Floor16Crown.stamp(s, half, v(x + side * .08, 0, 27.9), v(0, 1, 0), Math.PI / 2 + side * 1.05, .78);
         }
         speck(s, "open" + i, v(x, 1.5, 29));
      }
   }

   /** Unused moulds, leaning and stacked in the niches. */
   private static void niches(SculptProps s) {
      for (int wall = 0; wall < 4; wall++) {
         for (int k = -4; k < 4; k++) {
            double a = k * 13 + 6.5;
            boolean far = Math.abs(a) > 47, tower = wall == 0 && a < -30, room = wall == 1 && Math.abs(a) < 20;
            if (far || tower || room || wall == 2 && a < -40) {
               continue;
            }
            for (int j = 0; j < 3; j++) {
               double o = a + (j - 1) * 1.7, lean = (hash(k, j, wall + 70) - .5) * .5, high = 3.4 + 1.6 * hash(k, j, wall + 74);
               double x = wall == 0 || wall == 1 ? o : wall == 2 ? -63 : 63, z = wall == 0 ? -63 : wall == 1 ? 63 : o;
               double[] along = wall < 2 ? v(1, 0, 0) : v(0, 0, 1), in = wall == 0 ? v(0, 0, 1) : wall == 1 ? v(0, 0, -1) : wall == 2 ? v(1, 0, 0) : v(-1, 0, 0);
               s.bone("niche" + wall + "_" + k, "root", v(x, 4, z));
               double[] foot = v(x + in[0] * .3, 4, z + in[2] * .3), head = v(x + along[0] * lean - in[0] * .2, 4 + high, z + along[2] * lean - in[2] * .2);
               s.bar(foot, head, along, 1.5, .5, CLAY);
               s.bar(v(foot[0] + in[0] * .22, 4.1, foot[2] + in[2] * .22), v(head[0] + in[0] * .22, 3.8 + high, head[2] + in[2] * .22), along, .9, .5, j == 1 ? CLAYIN : CLAY);
               for (int q = 0; q < 2; q++) {
                  double[] m = mix(foot, head, .25 + q * .45);
                  s.bar(v(m[0] - along[0] * .84, m[1], m[2] - along[2] * .84), v(m[0] + along[0] * .84, m[1] + .05, m[2] + along[2] * .84), v(0, 1, 0), .16, 1, IRON);
               }
            }
            double mx = wall < 2 ? a : wall == 2 ? -61 : 61, mz = wall == 0 ? -61 : wall == 1 ? 61 : a;
            speck(s, "niche" + wall + "_" + k, v(mx, 7, mz));
         }
      }
   }

   // ---------------------------------------------------------------- machines

   /** Its axle at the origin, its beam level along +z. The head hangs so that it lands flat. */
   private static void hammer(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = -1; k <= 1; k += 2) {
         s.disc(v(k * 5.1, 0, 0), v(1, 0, 0), 1.5, .5, 8, OLDBRASS);
         s.disc(v(k * 4.7, 0, 0), v(1, 0, 0), 1, .5, 6, BRASS);
      }
      s.bone("beam", "root", v(0, 0, 0));
      s.disc(v(0, 0, 0), v(1, 0, 0), .62, 12.6, 6, IRON);
      s.disc(v(0, 0, 0), v(1, 0, 0), 1.7, 3, 8, IRON);
      s.disc(v(0, 0, 0), v(1, 0, 0), 1.2, 3.4, 6, BRASS);
      // the beam: three baulks, shorter outward, bound with iron
      s.bar(v(0, 0, -15), v(0, 0, 35), v(1, 0, 0), 1.5, 1.7, OAK);
      s.bar(v(0, -.1, -8), v(0, -.1, 27), v(1, 0, 0), 2, 1.3, SPRUCE);
      s.bar(v(0, .95, -11), v(0, .85, 24), v(1, 0, 0), 1.2, .5, OAK);
      s.bar(v(0, -.95, -5), v(0, -.95, 19), v(1, 0, 0), 1.3, .5, OAK);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * .9, .5, 3), v(k * .8, .1, 31), v(0, 1, 0), .5, .24, IRON);
      }
      for (int i = 0; i < 9; i++) {
         double z = -12.5 + i * 5.1, w = z > -8 && z < 27 ? 1.18 : .92, h = z > -5 && z < 24 ? 1.36 : 1.02;
         for (int k = -1; k <= 1; k += 2) {
            s.box(k * w - .1, -h, z - .32, k * w + .1, h, z + .32, IRON);
            s.box(-w - .16, k * h - .1, z - .26, w + .16, k * h + .1, z + .26, i % 2 == 0 ? OLDBRASS : IRON);
            s.disc(v(k * (w + .14), 0, z), v(1, 0, 0), .22, .12, 3, BRASS);
         }
      }
      // where the cam presses
      s.box(-1, .7, -15.4, 1, 1.04, -6.6, IRON);
      s.shard(v(0, 0, -14.6), v(0, -.4, -17), 1.4, IRON);
      s.bone("head", "beam", v(0, 0, ARM));
      double z = ARM;
      s.disc(v(0, 1.7, z), v(0, 1, 0), 2.7, 6.4, 4, IRON);
      s.disc(v(0, 5.2, z), v(0, 1, 0), 2.1, 1, 4, BLACK);
      s.disc(v(0, 4.4, z), v(0, 1, 0), 3, .8, 4, OLDBRASS);
      s.disc(v(0, -1.6, z), v(0, 1, 0), 3.7, 4.2, 4, IRON);
      s.disc(v(0, 1.1, z), v(0, 1, 0), 3.4, 1.3, 4, BLACK);
      s.disc(v(0, .3, z), v(0, 1, 0), 3.86, .5, 4, GOLD);
      s.disc(v(0, -3.2, z), v(0, 1, 0), 3.9, .5, 4, GOLD);
      s.disc(v(0, -4.4, z), v(0, 1, 0), 3.4, 1.8, 4, IRON);
      s.disc(v(0, -5.45, z), v(0, 1, 0), 3, .6, 4, STEEL);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI / 4 * i + Math.PI / 8;
         s.bar(v(Math.cos(a) * 3.76, -2.9, z + Math.sin(a) * 3.76), v(Math.cos(a) * 3.62, .2, z + Math.sin(a) * 3.62), v(-Math.sin(a), 0, Math.cos(a)), .5, .4, BLACK);
         s.disc(v(Math.cos(a) * 3.96, .3, z + Math.sin(a) * 3.96), v(Math.cos(a), 0, Math.sin(a)), .24, .2, 3, BRASS);
      }
      s.box(-1.7, -1.5, z - 4.5, 1.7, 1.6, z - 3, OLDBRASS);
      s.box(-.4, -.5, z + 2.6, .4, .9, z + 4.4, IRON);
      // cracks of old heat in its face
      s.bone("ember", "head", v(0, -5.6, z));
      for (int i = 0; i < 5; i++) {
         double a = i * 1.25;
         s.bar(v(Math.cos(a) * .4, -5.76, z + Math.sin(a) * .4), v(Math.cos(a + .3) * 2.5, -5.76, z + Math.sin(a + .3) * 2.5), v(-Math.sin(a), 0, Math.cos(a)), .16, .06, GLEAM);
      }
      for (int i = 0; i < 4; i++) {
         double cz = 12 + i * 6;
         s.bone("chain" + i, "beam", v(i % 2 == 0 ? .9 : -.9, -1.2, cz));
         links(s, v(i % 2 == 0 ? .9 : -.9, -1.2, cz), 6 + i % 3, .52, .24);
         s.disc(v(i % 2 == 0 ? .9 : -.9, -4.6 - (i % 3) * .5, cz), v(1, 0, 0), .4, .16, 5, IRON);
      }
   }

   private static void wheel(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, 0, 0), v(1, 0, 0), .5, 9.4, 5, IRON);
      for (int k = -1; k <= 1; k += 2) {
         s.disc(v(k * 4, 0, 0), v(1, 0, 0), 1.3, .5, 7, OLDBRASS);
      }
      s.bone("wheel", "root", v(0, 0, 0));
      for (int k = -1; k <= 1; k += 2) {
         double x = k * 2.2;
         s.disc(v(x, 0, 0), v(1, 0, 0), 1.6, .9, 6, BRASS);
         s.ring(v(x, 0, 0), v(1, 0, 0), 9, .7, .6, 24, OAK, 0);
         s.ring(v(x + k * .1, 0, 0), v(1, 0, 0), 9.42, .16, .8, 24, OLDBRASS, 0);
         s.ring(v(x, 0, 0), v(1, 0, 0), 5, .3, .3, 16, IRON, 0);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i + Math.PI / 6, c = Math.cos(a), q = Math.sin(a);
            s.bar(v(x, c * 1.2, q * 1.2), v(x, c * 8.8, q * 8.8), v(1, 0, 0), .5, .7, SPRUCE);
            s.bar(v(x, c * 7.4, q * 7.4), v(x, c * 9, q * 9), v(1, 0, 0), .64, .9, IRON);
         }
         // buckets that catch the thin stream from above
         for (int i = 0; i < 12; i++) {
            double a = Math.PI / 6 * i + .26, c = Math.cos(a), q = Math.sin(a), xo = x + k * .8;
            s.bar(v(xo, c * 8.7, q * 8.7), v(xo, c * 9.7 - q * .9, q * 9.7 + c * .9), v(1, 0, 0), 1, .14, OLDBRASS);
            s.bar(v(xo, c * 8.7, q * 8.7), v(xo, c * 8.8 - q * 1.2, q * 8.8 + c * 1.2), v(1, 0, 0), 1, .14, IRON);
         }
      }
      // six cams between the rims; each folds away under the beam's tail when it has let go
      for (int i = 0; i < 6; i++) {
         double a = Math.PI / 3 * i, c = Math.cos(a), q = Math.sin(a);
         s.bone("cam" + i, "wheel", v(0, c * 6.4, q * 6.4));
         s.limb(v(-2.2, c * 6.4, q * 6.4), v(2.2, c * 6.4, q * 6.4), .4, IRON);
         s.bar(v(0, c * 6.2, q * 6.2), v(0, c * 8.9, q * 8.9), v(1, 0, 0), 1.5, .8, IRON);
         s.disc(v(0, c * CAM, q * CAM), v(1, 0, 0), .5, 1.9, 5, STEEL);
      }
   }

   /** Its post at the origin, its arm along +z, its tongs open at the end of a short chain. */
   private static void crane(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, .14, 0), v(0, 1, 0), 1.3, .28, 7, OLDBRASS);
      s.disc(v(0, .4, 0), v(0, 1, 0), .9, .4, 6, IRON);
      s.disc(v(0, 3.6, 0), v(0, 1, 0), .46, 6.4, 5, IRON);
      for (int i = 0; i < 4; i++) {
         s.disc(v(0, 1.2 + i * 1.7, 0), v(0, 1, 0), .6, .24, 5, i % 2 == 0 ? BRASS : OLDBRASS);
         double a = Math.PI / 2 * i + .78;
         s.bar(v(Math.cos(a) * 1.15, .2, Math.sin(a) * 1.15), v(Math.cos(a) * .4, 2.4, Math.sin(a) * .4), v(-Math.sin(a), 0, Math.cos(a)), .26, .2, IRON);
      }
      s.bone("arm", "root", v(0, 7.2, 0));
      s.disc(v(0, 7.1, 0), v(0, 1, 0), .84, .7, 6, BRASS);
      s.gear(v(0, 7.6, 0), v(0, 1, 0), 1.1, OLDBRASS);
      s.bar(v(0, 8.1, -2.6), v(0, 8.3, REACH + .5), v(1, 0, 0), .5, .6, IRON);
      s.limb(v(0, 7.3, 0), v(0, 10.6, 0), .4, IRON);
      s.limb(v(0, 10.4, 0), v(0, 8.5, REACH), .16, STEEL);
      s.limb(v(0, 10.4, 0), v(0, 8.3, -2.5), .16, STEEL);
      s.bar(v(0, 7.3, .5), v(0, 8.1, 3.6), v(1, 0, 0), .3, .3, OLDBRASS);
      for (int i = 0; i < 4; i++) {
         s.bar(v(0, 8.15 + i * .04, 1.6 + i * 2), v(0, 8.18 + i * .04, 2 + i * 2), v(1, 0, 0), .72, .8, BRASS);
      }
      s.disc(v(0, 7.8, -2.5), v(0, 0, 1), .9, 1.2, 5, BLACK);
      s.disc(v(0, 7.8, -2.5), v(0, 0, 1), 1, .4, 5, OLDBRASS);
      s.disc(v(0, 8.3, REACH), v(1, 0, 0), .55, .4, 5, BRASS);
      // the chain is as long as it is let down
      s.bone("rope", "arm", v(0, 8, REACH));
      links(s, v(0, 8, REACH), 8, .125, .12);
      s.bone("tong", "arm", v(0, 8, REACH));
      s.disc(v(0, 7.9, REACH), v(0, 1, 0), .3, .3, 4, OLDBRASS);
      s.disc(v(0, 7.68, REACH), v(0, 1, 0), .2, .3, 4, IRON);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 / 3 * i, c = Math.cos(a), q = Math.sin(a);
         s.bone("claw" + i, "tong", v(c * .16, 7.72, REACH + q * .16));
         s.limb(v(c * .16, 7.72, REACH + q * .16), v(c * .62, 7.4, REACH + q * .62), .12, STEEL);
         s.limb(v(c * .62, 7.42, REACH + q * .62), v(c * .6, 6.86, REACH + q * .6), .1, STEEL);
         s.limb(v(c * .62, 6.9, REACH + q * .62), v(c * .4, 6.76, REACH + q * .4), .08, STEEL);
      }
   }

   private static void pillar(SculptProps s) {
      int[] kinds = {Floor16Crown.PLAIN, Floor16Crown.THORNED, Floor16Crown.BLIND, Floor16Crown.PLAIN, Floor16Crown.SLUMPED, Floor16Crown.THORNED};
      for (int i = 0; i < STACK; i++) {
         s.bone("p" + i, "root", v(0, 0, 0));
         if (i == STACK - 1) {
            Floor16Crown.draw(s, v(0, 0, 0), Floor16Crown.RADIUS, Floor16Crown.PLAIN, true);
            continue;
         }
         // nested bands touch: each a hair smaller
         Floor16Crown.drawFar(s, v(0, 0, 0), Floor16Crown.RADIUS - (i & 1) * .14, i == 0 ? Floor16Crown.CLOSED : kinds[i % 6], i % 3 == 1 ? HOOPG : GOLD);
         s.disc(v(0, 3.6, 0), v(0, 1, 0), 6.1, 3, 3, OLDBRASS);
      }
   }

   // ---------------------------------------------------------------- the four

   /** The skin of molten metal, got up: plates of crust sliding on gold, two long arms, a crown stuck in its back. */
   private static void dross(SculptProps s, boolean dull) {
      Mat edge = dull ? SETD : EDGE, mid = dull ? SETG : MID, heart = dull ? SETD : HEART;
      s.bone("body", "root", v(0, 5, 0));
      s.disc(v(0, 3.6, 7), v(0, 1, 0), 8.2, 5.2, 4, edge);
      s.disc(v(0, 4, -3), v(0, 1, 0), 8.8, 6, 4, edge);
      s.disc(v(0, 6.6, 4), v(0, 1, 0), 6.4, 3, 4, mid);
      s.disc(v(0, 7.2, -4), v(0, 1, 0), 6.6, 2.8, 4, mid);
      s.disc(v(0, 8.6, 1), v(0, 1, 0), 4, 2, 3, heart);
      s.disc(v(0, 5, 14), v(0, .4, 1), 4.6, 3, 4, mid);
      s.disc(v(0, 5, 15.4), v(0, .3, 1), 2.6, 1.6, 3, heart);
      for (int i = 0; i < 7; i++) {
         double a = i * .9 + .3;
         s.shard(v(Math.cos(a) * 7, 3.4, Math.sin(a) * 8 + 1), v(Math.cos(a) * 10.4, .2, Math.sin(a) * 12 + 1), 2.6, i % 2 == 0 ? edge : CRUST);
      }
      s.bone("tail", "body", v(0, 4, -10));
      s.disc(v(0, 3, -12), v(0, 1, 0), 5.2, 3.6, 4, edge);
      s.shard(v(1, 3.6, -13), v(-1.5, 1, -22), 5, edge);
      s.bar(v(.4, 5.4, -9), v(-.6, 3.2, -17), v(1, 0, 0), 5, 1.2, CRUST);
      s.bar(v(-.4, 3.8, -15), v(-1.2, 1.8, -20.5), v(1, 0, 0), 2.8, 1, CRUST);
      // plates: along the back in pairs, over one another like a beetle's
      double[][] plate = {{-3.6, 9.4, 9, -.5}, {3.8, 9.2, 7.6, .5}, {-4.4, 9.9, 3, -.45}, {4.6, 9.8, 1.4, .5}, {-4, 9.5, -3.4, -.55}, {3.8, 9.7, -5.4, .42}, {-2.6, 8, -9.4, -.4}, {2.8, 7.8, -11, .45}, {0, 8.4, 13, 0}};
      for (int i = 0; i < plate.length; i++) {
         double[] q = plate[i];
         s.bone("p" + i, "body", v(q[0], q[1], q[2]));
         double w = 7.4 - .5 * hash(i, 1, 81), l = 3.9 + hash(i, 2, 81);
         double[] side = v(Math.cos(q[3]), -Math.sin(q[3]), .12 * (i % 3 - 1));
         s.bar(v(q[0], q[1] - .5, q[2] - l), v(q[0] * .96, q[1] + (i == 8 ? -2.6 : .3), q[2] + l), side, w, 1.1, CRUST);
         s.bar(v(q[0] * 1.1, q[1] + .3, q[2] - l * .7), v(q[0], q[1] + (i == 8 ? -1.4 : 1), q[2] + l * .5), side, w * .6, 1, CRUST);
         s.shard(v(q[0] * 1.3, q[1] - .2, q[2]), v(q[0] * 1.9 + (i == 8 ? 2 : 0), q[1] - 2 + i % 2, q[2] + 2.4), 1.8, CRUST);
      }
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "L" : "R";
         double[] sh = v(k * 6.6, 6, 11), el = v(k * 13.4, 11.4, 15.6), hd = v(k * 9.6, 1.4, 26);
         s.bone("arm" + n, "body", sh);
         s.disc(sh, v(k, .4, .6), 2.9, 3, 4, CRUST);
         s.limb(sh, el, 2, mid);
         s.bar(mix(sh, el, .1), mix(sh, el, .85), v(0, 0, 1), 2.7, 1.5, CRUST);
         s.bone("fore" + n, "arm" + n, el);
         s.disc(el, v(1, 0, 0), 1.7, 2.2, 3, CRUST);
         s.shard(el, v(el[0] + k * 2.6, el[1] + 4.6, el[2] - 2), 1.8, CRUST);
         s.limb(el, hd, 1.5, mid);
         s.bar(mix(el, hd, .12), mix(el, hd, .7), v(1, 0, 0), 2.1, 1.7, CRUST);
         s.bone("hand" + n, "fore" + n, hd);
         for (int f = -1; f <= 1; f++) {
            double[] a = v(hd[0] + f * 1.4, 1.8, hd[2] + 1.8);
            s.limb(hd, a, 1.1, CRUST);
            s.shard(a, v(hd[0] + f * 2.6, .1, hd[2] + 5.4), 1.1, heart);
         }
      }
      flash(s, "flash", "handR", v(9.6, 3, 28), 6);
      s.bone("crown", "body", v(1.4, 9, -2.4));
      Floor16Crown.stamp(s, crown(Floor16Crown.SLUMPED, true, dull ? SETG : GOLD), v(1.4 / 16, 8.2 / 16, -2.6 / 16), v(.42, 1, -.3), .5, 1);
   }

   /** The metal that stays in the channel: a thin bright man full of rods, the crown fallen round his neck. */
   private static void sprue(SculptProps s, boolean dull) {
      Mat m = dull ? SETG : BRIGHT, g = dull ? SEAM : HEART, d = dull ? SETD : HOOPG;
      s.bone("body", "root", v(0, 19, 0));
      s.disc(v(0, 19, 0), v(0, 1, 0), 2.8, 3, 3, m);
      s.bar(v(0, 16.8, 0), v(0, 20.6, 0), v(1, 0, 0), 5.4, 2.8, d);
      s.disc(v(0, 22.4, .1), v(0, 1, 0), 1.9, 4.2, 3, m);
      s.bone("chest", "body", v(0, 23.5, 0));
      s.disc(v(0, 25.4, .3), v(0, 1, 0), 2.7, 2.6, 4, m);
      s.disc(v(0, 28.2, .3), v(0, 1, 0), 3.5, 3.4, 4, m);
      s.disc(v(0, 30.6, 0), v(0, 1, 0), 3, 1.8, 4, d);
      s.limb(v(-5.9, 30.9, -.1), v(5.9, 30.9, -.1), 2.2, m);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 3; i++) {
            s.bar(v(k * .6, 29.4 - i * 1.7, 3.5 - i * .2), v(k * 3.3, 28.6 - i * 1.7, 1.8 - i * .2), v(0, 1, 0), .62, .8, d);
         }
      }
      s.limb(v(0, 31, 0), v(0, 35, .3), 1.8, m);
      // the seam where the mould's halves met, with ragged flash along it
      for (int i = 0; i < 5; i++) {
         double y = 17 + i * 3, out = 3 + (i == 3 ? 1 : i == 1 ? -.5 : .3);
         s.bone(i < 2 ? "body" : "chest", "", null);
         s.box(-.22, y, out - .8, .22, y + 2.9, out + .3 + .7 * hash(i, 1, 85), g);
         s.box(-.22, y + .2, -out + .4 - .7 * hash(i, 2, 85), .22, y + 2.8, -out + 1, g);
      }
      s.bone("head", "chest", v(0, 34.4, .2));
      s.disc(v(0, 35.4, .5), v(0, 1, 0), 1.7, 1.6, 3, m);
      s.disc(v(0, 37.2, .3), v(0, 1, 0), 2.4, 2.4, 4, m);
      s.disc(v(0, 39.2, .1), v(0, 1, 0), 2.25, 1.9, 4, m);
      s.disc(v(0, 40.5, 0), v(0, 1, 0), 1.4, 1, 3, m);
      s.box(-.2, 35, 1.9, .2, 39.6, 2.9, g);
      s.bar(v(0, 39.4, 2.5), v(0, 41.4, .4), v(1, 0, 0), .4, .8, g);
      s.bar(v(0, 41.3, .7), v(0, 39, -2.4), v(1, 0, 0), .4, .8, g);
      s.bone("crown", "chest", v(0, 30.5, 0));
      Floor16Crown.stamp(s, crown(Floor16Crown.PLAIN, true, dull ? SETG : GOLD), v(.02, 30.7 / 16, .04), v(.14, 1, .2), .2, 1);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "L" : "R";
         double[] sh = v(k * 6.2, 30.6, -.1), el = v(k * 8.4, 23.6, -.8), hd = v(k * 7.6, 17, 2.4);
         s.bone("arm" + n, "chest", sh);
         s.disc(sh, v(1, 0, 0), 1.6, 2, 4, d);
         s.limb(sh, el, 1.7, m);
         s.limb(mix(sh, el, .2), mix(sh, el, .7), 2.05, m);
         s.bone("fore" + n, "arm" + n, el);
         s.disc(el, v(1, 0, 0), 1.2, 1.7, 3, d);
         s.limb(el, hd, 1.35, m);
         s.limb(mix(el, hd, .15), mix(el, hd, .5), 1.7, m);
         s.disc(hd, v(1, .2, 0), 1.2, 1.5, 3, m);
         for (int f = 0; f < 3; f++) {
            s.shard(v(hd[0] + (f - 1) * .7, hd[1] - .4, hd[2] + .5), v(hd[0] + (f - 1) * 1.1, hd[1] - 3 - f % 2, hd[2] + (k > 0 ? 1.4 : .8)), .7, m);
         }
         // hips and legs
         double[] hip = v(k * 2.1, 18.4, 0), kn = v(k * 2.8, 10, 1), ft = v(k * 2.9, 1.2, -.4);
         s.bone("leg" + n, "root", hip);
         s.limb(hip, kn, 1.9, m);
         s.limb(mix(hip, kn, .1), mix(hip, kn, .6), 2.4, m);
         s.bone("shin" + n, "leg" + n, kn);
         s.disc(kn, v(1, 0, 0), 1.35, 1.9, 3, d);
         s.shard(kn, v(kn[0], kn[1] + 1.4, kn[2] + 2.8), .9, g);
         s.limb(kn, ft, 1.5, m);
         s.limb(mix(kn, ft, .1), mix(kn, ft, .5), 1.95, m);
         s.bar(v(ft[0], .7, -1.6), v(ft[0] + k * .5, .5, 3.6), v(1, 0, 0), 2.1, 1.1, m);
         s.shard(v(ft[0], .9, -1), v(ft[0] + k * .6, .3, -3.6), 1, d);
         s.box(ft[0] - .18, 3, .2, ft[0] + .18, 8, 1.5, g);
      }
      // the rods still standing out of him: three he can break off, three he cannot
      double[][][] rods = {{v(-5.6, 31.6, -.6), v(-12.6, 40, -3.8)}, {v(5.4, 31.8, -.8), v(11.4, 41.6, -5.4)}, {v(-.6, 28.6, -2.6), v(-3, 36.6, -12)}};
      for (int i = 0; i < 3; i++) {
         s.bone("chest", "", null);
         s.disc(rods[i][0], norm(sub(rods[i][1], rods[i][0])), .9, 1.2, 3, g);
         s.bone("rod" + i, "chest", rods[i][0]);
         rod(s, rods[i][0], rods[i][1], m, g);
      }
      s.bone("body", "", null);
      rod(s, v(1.4, 21.6, -1.6), v(5, 20, -10.4), m, g);
      s.bone("foreL", "", null);
      rod(s, v(-8.4, 23.6, -.8), v(-14.6, 25.4, -5.4), m, g);
      s.bone("armR", "", null);
      rod(s, v(7.4, 27, -.6), v(14, 26.6, -5), m, g);
      s.bone("spear", "foreR", v(7.6, 16.6, 2.6));
      rod(s, v(7.6, 16.8, -9), v(7.6, 16.2, 22), m, g);
      s.disc(v(7.6, 16.5, 8), v(0, 0, 1), .95, .8, 3, d);
      s.shard(v(7.6, 16.6, 4), v(8.8, 19.8, 6.8), .8, m);
      s.shard(v(7.6, 16.4, 12), v(6.4, 13.8, 14.4), .7, m);
      flash(s, "flash", "spear", v(7.6, 16.3, 22), 5);
      s.bone("torn", "spear", v(7.6, 16.3, 21));
      torn(s, v(7.6, 16.3, 21), m, d, g);
      // one cast round a hunter: a square head and coat in place of the oval, two blind slits, no mouth
      s.bone("twin", "head", v(0, 34.4, .2));
      s.box(-4, 33.8, -3.7, 4, 41.8, 4.3, m);
      s.box(-4.3, 39.4, -4, 4.3, 42.2, 2.6, d);
      s.box(-4.3, 36.6, -4, 4.3, 39.4, -1, d);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2 - .9, 37.2, 4.1, k * 2 + .9, 38, 4.5, g);
      }
      s.box(-.2, 33.6, 4.1, .2, 36.4, 4.7, g);
      s.bone("twinbody", "chest", v(0, 23.5, 0));
      s.box(-4.1, 23.4, -3.5, 4.1, 32.4, 4.1, m);
      s.box(-4.4, 30.2, -3.8, 4.4, 32.8, 4.4, d);
      s.box(-4.4, 23, -3.8, 4.4, 24.6, 4.4, d);
      s.box(-.22, 24.8, 3.9, .22, 30, 4.6, g);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 6.4 - 2.4, 28.8, -2.4, k * 6.4 + 2.4, 33, 2.4, d);
      }
      s.bone("held", "foreL", v(-7.6, 16.6, 2.6));
      rod(s, v(-7.6, 16.6, -9), v(-7.6, 16.6, 14), m, g);
      s.bone("pool", "root", v(0, 0, 0));
      splat(s, 13, EDGE, MID, 9);
   }

   /** One half of a fireclay mould, its open face at x 0, hinged at the back: 3.8 blocks high. */
   private static void half(SculptProps s, int side, String bone) {
      s.bone(bone, "body", v(0, 0, -9.5));
      for (int j = 0; j < 6; j++) {
         double y = 1 + j * 9.7, out = 13.6 - Math.abs(j - 2.4) * .55 - .8 * hash(j, side, 91), q = .4 * hash(j, side, 92);
         slab(s, side, .8, y, -8.4 - q, out, y + 10, 8.6 + q, CLAY);
         slab(s, side, .8, y + .4, -10 + q, out - 4.2, y + 9.6, 10 - q, CLAY);
         slab(s, side, 4, y + .7, -5.4, out + 1.9, y + 9.2, 5.4 + q, CLAY);
         // chipped corners
         s.shard(v(side * (out - 1.2), y + 6 * hash(j, side, 93), 7.4), v(side * (out + .4), y + 4 + 4 * hash(j, side, 94), 9.6), 2.6, CLAY);
      }
      // the shoulders lean in to a pouring cup
      s.bar(v(side * 12.4, 58, 0), v(side * 5.6, 62.4, 0), v(0, 0, 1), 15, 2.6, CLAY);
      s.bar(v(side * 1, 59.6, -5.6), v(side * 1.4, 64.4, -6.6), v(1, 0, 0), 5, 2, CLAY);
      s.bar(v(side * 1, 59.6, 5.6), v(side * 1.4, 64.4, 6.6), v(1, 0, 0), 5, 2, CLAY);
      s.bar(v(side * 4.4, 59.6, 0), v(side * 5.6, 64.2, 0), v(0, 0, 1), 11, 2, CLAY);
      slab(s, side, .6, -.1, -9.6, 13.8, 2.6, 9.6, IRON);
      for (int j = 0; j < 4; j++) {
         double y = 9 + j * 14.6;
         slab(s, side, 1.2, y, 10, 11, y + 2.4, 11.1, IRON);
         slab(s, side, .4, y + .1, -11, 11, y + 2.3, -9.8, IRON);
         slab(s, side, 14.8, y + .2, -6, 16, y + 2.2, 6, IRON);
         s.bar(v(side * 10.6, y + 1.2, 10.6), v(side * 15.5, y + 1.2, 5.4), v(0, 1, 0), 2.2, 1.1, IRON);
         s.bar(v(side * 10.6, y + 1.2, -10.4), v(side * 15.5, y + 1.2, -5.4), v(0, 1, 0), 2.2, 1.1, IRON);
         s.disc(v(side * 3, y + 1.2, 11.3), v(0, 0, 1), .8, .8, 3, OLDBRASS);
         s.disc(v(side * 8.6, y + 1.2, 11.3), v(0, 0, 1), .8, .8, 3, OLDBRASS);
         s.disc(v(0, y + (side < 0 ? 2.6 : -.2), -10.6), v(0, 1, 0), 1.5, 2.6, 4, OLDBRASS);
      }
      // a handle to lift it by
      s.limb(v(side * 15.4, 36, -3), v(side * 18.6, 34, -3), 1.2, IRON);
      s.limb(v(side * 15.4, 36, 3), v(side * 18.6, 34, 3), 1.2, IRON);
      s.limb(v(side * 18.4, 34, -3.4), v(side * 18.4, 34, 3.4), 1.3, OLDBRASS);
      // inside: the hollow shape of a crowned man
      slab(s, side, .5, 2.6, -9.2, .86, 59.4, 9.4, CLAYIN);
      double[][] man = {{4, 24, -4.6, -1}, {4, 24, 1, 4.6}, {22, 33, -4, 4}, {32, 42, -5.4, 5.4}, {23, 41, -8.2, -6}, {23, 41, 6, 8.2}, {41, 44, -1.8, 1.8}, {43.4, 50.6, -3.2, 3.2}, {50.4, 52.8, -5.8, 5.8}};
      for (int i = 0; i < man.length; i++) {
         double[] q = man[i];
         slab(s, side, .16 + i * .012, q[0], q[2], .6, q[1], q[3], MID);
         if (i < 4 || i == 7) {
            double w = (q[3] - q[2]) * .28;
            slab(s, side, .08, q[0] + 1.4, q[2] + w, .4, q[1] - 1.4, q[3] - w, HEART);
         }
      }
      for (int i = 0; i < 4; i++) {
         s.bar(v(side * .4, 52.4, -4.8 + i * 3.2), v(side * .4, 56.6 + (i % 2) * 1.6, -5.6 + i * 3.7), v(0, 0, 1), 1.5, .5, MID);
      }
   }

   private static void slab(SculptProps s, int side, double x0, double y0, double z0, double x1, double y1, double z1, Mat m) {
      s.box(Math.min(side * x0, side * x1), y0, z0, Math.max(side * x0, side * x1), y1, z1, m);
   }

   private static void mould(SculptProps s) {
      s.bone("body", "root", v(0, 0, 0));
      half(s, -1, "halfL");
      half(s, 1, "halfR");
      // the line of light, by which its casting is read from foot to top
      for (int i = 0; i < 10; i++) {
         s.bone("line" + i, "body", v(0, 3 + i * 5.7, 10));
         s.box(-.42, 3 + i * 5.7, 8.4, .42, 8.75 + i * 5.7, 10.3, i % 2 == 0 ? HEART : HOT);
      }
      s.bone("cup", "body", v(0, 62, 0));
      s.disc(v(0, 62.6, 0), v(0, 1, 0), 3.6, .8, 4, HEART);
      flash(s, "flashL", "halfL", v(-11, 34, 12.6), 7);
      flash(s, "flashR", "halfR", v(11, 34, 12.6), 7);
      s.bone("pool", "root", v(0, 0, 6));
      s.at(0, 0, .4, 0, 1);
      splat(s, 24, EDGE, MID, 13);
      s.at(0, 0, 0, 0, 1);
      // what it pours, out over the ground before it: its art lengthens it
      s.bone("pour", "root", v(0, 54, 28));
      s.bar(v(0, 55, 26), v(0, 46, 34), v(1, 0, 0), 4.4, 2, MID);
      s.bar(v(0, 46.6, 33.6), v(0, 26, 39), v(1, 0, 0), 3.6, 1.8, HEART);
      s.bar(v(0, 27, 38.8), v(0, 0, 41), v(1, 0, 0), 3, 1.6, MID);
   }

   /** One crown of the giant, seen as a cup in a pile: band, lining, and the points that stand off it like scales. */
   private static void band(SculptProps s, double x, double y, double z, int n) {
      Mat m = n % 3 == 0 ? HOOPG : GOLD;
      s.disc(v(x, y, z), v(0, 1, 0), Floor16Crown.RADIUS - (n & 1) * .2, 3, 4, m);
      s.disc(v(x, y + 1.9, z), v(0, 1, 0), 6.3, 1.6, 3, OLDBRASS);
      for (int i = 0; i < 3; i++) {
         double a = (i * 120 + n * 47) * Math.PI / 180, c = Math.cos(a), q = Math.sin(a), r = Floor16Crown.RADIUS;
         s.bar(v(x + c * r * .98, y + .6, z + q * r * .98), v(x + c * r * (1.12 + .1 * hash(n, i, 95)), y + 5 + 2.4 * hash(n, i, 96), z + q * r * 1.14), v(-q, 0, c), 2 - .6 * hash(n, i, 97), .9, m);
      }
   }

   /** A giant of nothing but refused crowns, one in the other. */
   private static void refused(SculptProps s) {
      int n = 0;
      s.bone("body", "root", v(0, 33, 0));
      band(s, 0, 33.4, 0, n++);
      for (int i = 0; i < 3; i++) {
         band(s, 0, 37.8 + i * 4.4, -.4, n++);
      }
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "L" : "R";
         double x = k * 8.6;
         s.bone("leg" + w, "root", v(x, 33, 0));
         for (int i = 0; i < 3; i++) {
            band(s, x + k * i * .3, 28.6 - i * 4.4, i * .4, n++);
         }
         s.bone("shin" + w, "leg" + w, v(x + k, 17.6, 1));
         for (int i = 0; i < 4; i++) {
            band(s, x + k * 1.1, 15.4 - i * 4.4 + (i == 3 ? .4 : 0), .8 - i * .3, n++);
         }
      }
      s.bone("chest", "body", v(0, 47, 0));
      for (int i = 0; i < 4; i++) {
         band(s, 0, 51 + i * 4.4, -.4 + i * .3, n++);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone(k < 0 ? "colL" : "colR", "chest", v(k * 11.4, 47, 0));
         for (int i = 0; i < 4; i++) {
            band(s, k * (11.4 + i * .8), 45.6 + i * 4.4, i * .2 - .4, n++);
         }
      }
      s.bone("neck", "chest", v(0, 66, .6));
      band(s, 0, 68.4, 1, n++);
      s.bone("head", "neck", v(0, 71, 1.4));
      Floor16Crown.draw(s, v(0, 72.2, 1.6), Floor16Crown.RADIUS, Floor16Crown.PLAIN, true);
      for (int i = 0; i < 3; i++) {
         s.bone("air" + i, "head", v((i - 1) * 2.4, 74, 1.6 + i % 2));
         s.shard(v((i - 1) * 2.4, 73, 1.6 + i % 2 * 2), v((i - 1) * 1.6, 84 + i % 2 * 4, 1.6), .5, GLEAM);
      }
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "L" : "R";
         double x = k * 23.4;
         s.bone("arm" + w, "chest", v(x, 60, 0));
         band(s, x - k * 1.4, 60.4, 0, n++);
         s.bone("fore" + w, "arm" + w, v(x, 38, 0));
         for (int i = 0; i < 10; i++) {
            s.bone("a" + w + i, (i < 5 ? "arm" : "fore") + w, v(x, 56 - i * 4.4, 0));
            band(s, x + k * Math.sin(i * .7) * .8, 56 - i * 4.4, 0, n++);
            if (i == 9) {
               // the open end: points like claws
               Floor16Crown.stamp(s, crown(Floor16Crown.THORNED, false, GOLD), v(x / 16, 15 / 16.0, 0), v(0, -1, .1), 0, 1);
            }
         }
         flash(s, "flash" + w, "a" + w + "9", v(x, 9, 0), 8);
      }
      // the anvil it draws out from between its columns
      s.bone("anvil", "chest", v(0, 52, 6));
      s.box(-9, 40, -3, 9, 45, 15, IRON);
      s.box(-7.4, 45, -1.4, 7.4, 47, 13.4, IRON);
      s.box(-3.4, 47, 0, 3.4, 55, 12, IRON);
      s.box(-7.5, 55, -5, 7.5, 64, 17, IRON);
      s.box(-5.4, 57, -8.4, 5.4, 63.4, -5, IRON);
      s.shard(v(0, 60.4, 17), v(0, 62.6, 25), 5.4, IRON);
      s.box(-7.8, 56.6, -4, 7.8, 57.8, 16, OLDBRASS);
      s.box(-4.6, 63.9, 0, 4.2, 64.3, 9, SETG);
      s.box(-2, 64.1, 3, 5.4, 64.5, 6, GOLD);
      for (int i = 0; i < 3; i++) {
         double x = (i - 1) * 8.4;
         s.bone("hip" + i, "body", v(x, 36, 8));
         Floor16Crown.stamp(s, crown(1 + i, false, HOOPG), v(x / 16, 30.5 / 16, 9.6 / 16), v((i - 1) * .3, .35, 1), i, 1);
      }
   }
}
