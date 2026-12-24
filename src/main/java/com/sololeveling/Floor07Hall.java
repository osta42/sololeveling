package com.sololeveling;

import static com.sololeveling.Sculpt.v;

/** The fittings of the drowned stables, drawn as one ({@link Floor07Shapes}): coaches, slings, stalls, lamps. In blocks, from the floor's middle. */
final class Floor07Hall {
   private static final Sculpt.Mat TAR = Sculpt.mat(Sculpt.PLANK, 0, .3, 0x26211f, 0x1f1b19, 0x2e2826), TARUP = Sculpt.mat(Sculpt.PLANK, 0, .3, 0x3a322c, 0x322b26, 0x433a33), GILT = Sculpt.mat(Sculpt.METAL, 0, .8, 0xa9a58a, 0x97947a, 0xbbb89d),
      GREENED = Sculpt.mat(Sculpt.METAL, 0, .5, 0x66785a, 0x596a4e, 0x748668), STRAP = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0x3a2a20, 0x312319, 0x453327), STRAPUP = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0x5a4433, 0x4f3b2c, 0x664e3b),
      HAY = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x8d7a3f, 0x7c6b36, 0x9d8948), CARVED = Sculpt.mat(Sculpt.ROCK, 0, .1, 0x6b6e6b, 0x5f625f, 0x777a77), COAL = Sculpt.mat(Sculpt.ROCK, 0, .1, 0x1c1b1e, 0x161518, 0x242327),
      PANE = Sculpt.mat(Sculpt.CRYSTAL, .2, .9, 0x3c4a4a, 0x344141, 0x465656), WELL = Sculpt.mat(Sculpt.CRYSTAL, .1, .9, 0x101a1b, 0x0d1516, 0x152122);
   private static final Sculpt.Mat[] PAINT = {Sculpt.mat(Sculpt.PLANK, 0, .4, 0x2a1a1e, 0x231518, 0x332025), Sculpt.mat(Sculpt.PLANK, 0, .4, 0x1b2527, 0x161f21, 0x222e30), Sculpt.mat(Sculpt.PLANK, 0, .4, 0x2a271c, 0x232017, 0x343023), TAR};

   private Floor07Hall() {
   }

   static void make(SculptProps s) {
      cages(s);
      sconces(s);
      stalls(s);
      pile(s);
      wrecks(s);
      loose(s);
      slings(s);
      poles(s);
      harness(s);
      farrier(s);
      yard(s);
      circle(s);
      drive(s);
   }

   private static void part(Sculpt s, String name, double x, double y, double z, double turn) {
      s.at(x, y, z, turn, 16);
      s.bone(name, "root", v(0, 0, 0));
   }

   // ---------------------------------------------------------------- lamps

   private static void cages(Sculpt s) {
      int n = 0;
      for (int[] l : Floor07Water.LAMPS) {
         if (Floor07Water.kind(l[0], l[1]) != Floor07Water.LAMP) {
            continue;
         }
         part(s, "cage" + n, l[0], -1, l[1], Sculpt.hash(l[0], 3, l[1]) * 90);
         n++;
         s.disc(v(0, .04, 0), v(0, 1, 0), .4, .08, 6, GREENED);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3, x = Math.cos(a), z = Math.sin(a);
            s.limb(v(x * .34, .05, z * .34), v(x * .3, .5, z * .3), .045, GREENED);
            s.limb(v(x * .3, .5, z * .3), v(x * .1, .7, z * .1), .045, GREENED);
         }
         s.ring(v(0, .3, 0), v(0, 1, 0), .33, .035, .05, 8, GILT, 0);
         s.disc(v(0, .72, 0), v(0, 1, 0), .14, .06, 5, GILT);
         s.disc(v(0, .16, 0), v(0, 1, 0), .15, .2, 5, Floor07Shapes.PALE);
         s.shard(v(0, .1, 0), v(0, .56, 0), .16, Floor07Shapes.PALE);
      }
   }

   private static void sconces(Sculpt s) {
      int n = 0;
      for (int[] l : Floor07.LAMPLIGHT) {
         // made with the wall behind it to the north
         double turn = new double[] {180, 90, 0, 270}[l[2]];
         part(s, "sconce" + n++, l[0], 3.2, l[1], turn);
         double wall = -1.45;
         s.bar(v(0, .1, wall), v(0, 1.5, wall), v(1, 0, 0), .34, .1, TARUP);
         s.disc(v(0, 1, wall + .1), v(0, 0, 1), .16, .12, 5, GILT);
         s.limb(v(0, .9, wall), v(0, 1.35, wall + .7), .09, Sculpt.IRON);
         s.limb(v(0, 1.35, wall + .7), v(0, 1.2, -.35), .08, Sculpt.IRON);
         s.limb(v(0, 1.2, -.35), v(0, .98, -.35), .05, Sculpt.IRON);
         s.at(l[0], 3.2, l[1], turn, 16);
         s.disc(v(0, .95, -.35), v(0, 1, 0), .13, .12, 5, GILT);
         s.disc(v(0, .84, -.35), v(0, 1, 0), .26, .09, 6, GREENED);
         s.disc(v(0, .12, -.35), v(0, 1, 0), .24, .09, 6, GREENED);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3;
            s.limb(v(Math.cos(a) * .22, .12, -.35 + Math.sin(a) * .22), v(Math.cos(a) * .24, .84, -.35 + Math.sin(a) * .24), .035, GILT);
         }
         s.disc(v(0, .25, -.35), v(0, 1, 0), .1, .2, 4, Sculpt.CANDLE);
         s.shard(v(0, .25, -.35), v(0, .68, -.35), .13, Floor07Shapes.HOTTER);
      }
   }

   // ---------------------------------------------------------------- stalls

   private static void stalls(Sculpt s) {
      for (int i = 0; i < 7; i++) {
         int bay = 34 - 7 * i;
         if (bay == 13) {
            continue;
         }
         double z = bay + 3.5;
         for (int row = 0; row < 4; row++) {
            double front = new double[] {18.5, 25.5, -18.5, -25.5}[row];
            // made facing south: the front lies along x, the aisle before it
            double turn = front == 18.5 || front == -25.5 ? 90 : 270;
            part(s, "stall" + i + "_" + row, front, 0, z, turn);
            // a flat arch of three curved braces under the lintel
            for (int side = -1; side <= 1; side += 2) {
               double[] last = v(side * 2.95, 4.6, -.1);
               for (int k = 1; k <= 5; k++) {
                  double a = k / 5.0 * Math.PI / 2;
                  double[] next = v(side * (2.95 - 2.2 * (1 - Math.cos(a))), 4.6 + 2.1 * Math.sin(a), -.1);
                  s.bar(last, next, v(0, 0, 1), .34, .24, k % 2 == 0 ? TAR : TARUP);
                  last = next;
               }
               s.box(side * 2.98 - .16, -.4, -.2, side * 2.98 + .16, 4.7, .16, TAR);
               s.disc(v(side * 2.98, 3.4, .2), v(0, 0, 1), .12, .1, 5, GILT);
               s.ring(v(side * 2.98, 2, .26), v(0, 0, 1), .16, .04, .05, 8, Sculpt.IRON, 0);
            }
            s.disc(v(0, 6.55, .06), v(0, 0, 1), .42, .14, 8, GREENED);
            s.ring(v(0, 6.55, .14), v(0, 0, 1), .42, .06, .08, 12, GILT, 0);
            int mark = i * 4 + row;
            for (int k = 0; k <= mark % 4; k++) {
               s.box(-.2 + k * .13, 6.38, .12, -.14 + k * .13, 6.72, .18, GILT);
            }
            // a half door, some open, one gone from its hinges
            double p = Sculpt.hash(i, row, 21), c = Math.cos(p * 1.6), q = Math.sin(p * 1.6);
            if (p < .8) {
               for (int k = 0; k < 6; k++) {
                  double d = .2 + k * .44, x = -2.8 + d * c, y = 1.5 - .06 * (k % 2);
                  s.bar(v(x, -.35, .1 + d * q), v(x, y, .1 + d * q), v(c, 0, q), .4, .09, k % 2 == 0 ? TARUP : TAR);
               }
               for (int k = 0; k < 2; k++) {
                  s.bar(v(-2.8, .1 + k * 1.1, .18), v(-2.8 + 2.6 * c, .1 + k * 1.1, .18 + 2.6 * q), v(0, 1, 0), .14, .06, Sculpt.IRON);
               }
            }
            // the rack at the back, with a last mouthful of hay
            s.at(front, 0, z, turn, 16);
            double back = -6.1;
            for (int k = 0; k < 9; k++) {
               double x = -1.9 + k * .48;
               s.limb(v(x, 1.9, back - .3), v(x, 3.3, back + .45), .045, Sculpt.IRON);
            }
            s.limb(v(-2.1, 3.3, back + .45), v(2.1, 3.3, back + .45), .08, Sculpt.IRON);
            s.limb(v(-2.1, 1.9, back - .28), v(2.1, 1.9, back - .28), .08, Sculpt.IRON);
            if (p > .3) {
               for (int k = 0; k < 9; k++) {
                  double x = -1.7 + k * .42, h = Sculpt.hash(k, i, row);
                  s.bar(v(x, 2.2 + h * .3, back - .1), v(x + .3 - h * .5, 3.1 + h * .7, back + .5 * h), v(0, 0, 1), .3, .16, HAY);
               }
            }
            // a halter rope or a rug over the partition
            if (row % 2 == i % 2) {
               for (int k = 0; k < 3; k++) {
                  s.bar(v(2.86, 3.1, -2.4 - k * .55), v(2.6 - .05 * k, 1.5 - .25 * k, -2.45 - k * .55), v(0, 0, 1), .58, .07, k == 1 ? Sculpt.RED : Sculpt.ROYAL);
               }
            } else {
               s.tube(v(2.5, 2.8, -1.2), v(2.4, 2.6, -3), 1.1, .07, STRAPUP);
            }
         }
      }
   }

   // ---------------------------------------------------------------- coaches

   /** A coach body from its keel up, about its own middle; {@code loss} is how much of it is gone. */
   private static void coach(Sculpt s, double len, double wide, double high, int seed, double loss, boolean glass) {
      Sculpt.Mat paint = PAINT[seed % PAINT.length], up = PAINT[(seed + 3) % PAINT.length];
      int n = 9;
      for (int i = 0; i < n; i++) {
         double z0 = -len / 2 + len * i / n, z1 = -len / 2 + len * (i + 1) / n, m = Math.abs((z0 + z1) / len), k0 = .9 * Math.pow(Math.abs(z0 * 2 / len), 2.5) * high * .3, k1 = .9 * Math.pow(Math.abs(z1 * 2 / len), 2.5) * high * .3;
         s.bar(v(0, k0, z0), v(0, k1, z1), v(1, 0, 0), wide * (.8 - .2 * m), .12, TAR);
         for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 4; k++) {
               if (Sculpt.hash(i * 5 + k, side + 2, seed) < loss) {
                  continue;
               }
               double b = wide / 2 * (.78 + .22 * Math.sin(Math.PI * (k + 1) / 5)) * (1 - .16 * m * m);
               s.bar(v(side * b, k0 + (k + .5) * high * .135, z0 - .02), v(side * b, k1 + (k + .5) * high * .135, z1 + .02), v(0, 1, 0), high * .15, .1 + .03 * (k % 2), k == 3 ? up : paint);
            }
            if (i % 2 == 0 && Sculpt.hash(i, side + 5, seed) > loss * .7) {
               s.limb(v(side * wide * .47, high * .52, z0 + .1), v(side * wide * .45, high * .93, z0 + .1), .12, i % 4 == 0 ? GILT : TARUP);
            }
            if (glass && i % 3 == 1) {
               s.box(side * wide * .455 - .02, high * .56, z0, side * wide * .455 + .02, high * .88, z1, PANE);
            }
            s.bar(v(side * wide * .5, high * .53, z0), v(side * wide * .5, high * .53, z1), v(0, 1, 0), .08, .12, GREENED);
         }
      }
      for (int i = 0; i < 7; i++) {
         if (Sculpt.hash(i, 9, seed) < loss) {
            continue;
         }
         double t = (i - 3) / 3.5, tilt = (Sculpt.hash(i, 8, seed) - .5) * loss;
         s.bar(v(t * wide * .5, high * (1 - .09 * t * t) + tilt * .4, -len * .46), v(t * wide * .5, high * (1 - .09 * t * t), len * .46), v(1, 0, 0), wide * .155, .1, i % 2 == 0 ? paint : TAR);
      }
      // seats with split leather, and the door's step
      s.box(-wide * .4, high * .3, -len * .4, wide * .4, high * .42, -len * .2, STRAPUP);
      s.bar(v(0, high * .42, -len * .4), v(0, high * .72, -len * .43), v(1, 0, 0), wide * .78, .16, STRAP);
      s.box(-wide * .4, high * .3, len * .22, wide * .4, high * .4, len * .4, STRAPUP);
      s.limb(v(-wide * .62, -.35, -len * .33), v(wide * .62, -.35, -len * .33), .16, Sculpt.IRON);
      s.limb(v(-wide * .6, -.4, len * .36), v(wide * .6, -.4, len * .36), .16, Sculpt.IRON);
      for (int side = -1; side <= 1; side += 2) {
         double[] last = v(side * wide * .3, -.3, -len * .45);
         for (int i = 1; i <= 5; i++) {
            double a = i * .5;
            double[] next = v(side * wide * .3, -.3 + .8 * Math.sin(a * .7), -len * .45 - .5 * Math.sin(a));
            s.bar(last, next, v(1, 0, 0), .2, .07, Sculpt.IRON);
            last = next;
         }
         s.shard(v(side * wide * .3, -.3, len * .45), v(side * wide * .34, -.1, len * .5 + 2.2), .16, TARUP);
      }
   }

   /** Four coaches crushed into one heap across the Drive. Their tilt is in the art. */
   private static void pile(Sculpt s) {
      double[][] at = {{-5.6, .9, -2.4, 68, 6.4}, {4.8, .7, .8, 112, 7}, {-.4, .5, .4, 24, 6}, {7, 2, -3.4, 200, 5.4}, {-7.2, 1.9, 2, 300, 5}};
      for (int i = 0; i < at.length; i++) {
         double[] a = at[i];
         s.at(a[0], a[1], a[2], a[3], 16);
         s.bone("pile" + i, "root", v(0, 0, 0));
         coach(s, a[4], 2.6, 2.7, i + 1, .22 + .1 * (i % 3), i % 2 == 0);
         if (i < 3) {
            Floor07Shapes.wheel(s, v(1.75, -.1, -a[4] * .33), v(1, .1 * i, 0), 1.35, 10, i * .12, TARUP);
            Floor07Shapes.wheel(s, v(-1.75, -.3, a[4] * .36), v(1, -.15, .1), 1.05, 9, .25, TARUP);
         }
      }
      s.at(0, 0, 0, 0, 16);
      s.bone("splinters", "root", v(0, 0, 0));
      for (int i = 0; i < 46; i++) {
         double x = -10 + 20 * Sculpt.hash(i, 1, 31), z = -5.6 + 9.6 * Sculpt.hash(i, 2, 31), h = (1.4 + 2.6 * Sculpt.hash(i, 3, 31)) * (.62 + .038 * Math.abs(x)), a = 7 * Sculpt.hash(i, 4, 31), r = .4 + 1.4 * Sculpt.hash(i, 5, 31);
         s.bar(v(x, -.6, z), v(x + Math.cos(a) * r, h, z + Math.sin(a) * r), v(Math.sin(a), 0, -Math.cos(a)), .14 + .3 * Sculpt.hash(i, 6, 31), .08, i % 5 == 0 ? GILT : i % 2 == 0 ? TAR : TARUP);
      }
      for (int i = 0; i < 7; i++) {
         double x = -9 + i * 3, z = i % 2 == 0 ? 4.2 : -5.4;
         Floor07Shapes.wheel(s, v(x, .55 + .2 * (i % 3), z), v(.4 * (i % 3 - 1), .5, i % 2 == 0 ? 1 : -1), 1.1 + .2 * (i % 3), 10, .1 + .1 * (i % 4), TARUP);
      }
      // torn curtains and one trunk, burst
      for (int i = 0; i < 6; i++) {
         s.bar(v(-4 + i * 1.5, 2.9 - i % 3 * .3, 3 - i % 2), v(-3.8 + i * 1.5, 1.1, 4.1 - i % 2 * .6), v(1, 0, 0), .8, .07, i % 2 == 0 ? Sculpt.ROYAL : Sculpt.RED);
      }
      s.box(1.2, 2.3, 2.2, 2.9, 3.1, 3.3, STRAPUP);
      s.bar(v(1.2, 3.1, 2.2), v(1.3, 3.9, 1.9), v(0, 0, 1), 1.1, .12, STRAPUP);
      for (int i = 0; i < 3; i++) {
         s.box(1.4 + i * .55, 2.26, 2.16, 1.5 + i * .55, 3.14, 3.34, GILT);
      }
   }

   private static void wrecks(Sculpt s) {
      // the mail coach on its side; one wheel goes on turning
      s.at(0, 1.35, 16.5, 90, 16);
      s.bone("mail", "root", v(0, 0, 0));
      coach(s, 6.6, 2.7, 2.7, 0, .06, true);
      Floor07Shapes.wheel(s, v(-1.6, -.4, -2.2), v(1, 0, 0), 1.2, 12, 0, TARUP);
      Floor07Shapes.wheel(s, v(-1.6, -.4, 2.4), v(1, 0, 0), 1, 10, .15, TARUP);
      s.bone("mailwheel", "mail", v(1.6, -.4, -2.2));
      Floor07Shapes.wheel(s, v(1.6, -.4, -2.2), v(1, 0, 0), 1.2, 12, 0, TARUP);
      s.at(0, 0, 16.5, 0, 16);
      s.bone("mailbags", "root", v(0, 0, 0));
      for (int i = 0; i < 5; i++) {
         double x = -4.2 + (i % 2) * 1 + (i > 2 ? 7.6 : 0), z = .9 - i % 3 * .7;
         s.disc(v(x, .3, z), v(.2, 1, .1), .42, .5, 5, Sculpt.BANDAGE);
         s.disc(v(x + .1, .66, z), v(.4, 1, .2), .2, .3, 4, Sculpt.BANDAGE);
         s.ring(v(x + .06, .56, z), v(.3, 1, .1), .22, .05, .08, 6, STRAP, 0);
      }
      s.at(-47.5, .9, 31.5, 82, 16);
      s.bone("landau", "root", v(0, 0, 0));
      coach(s, 7, 2.9, 2.8, 2, .34, false);
      Floor07Shapes.wheel(s, v(1.8, -.05, -2.4), v(1, .1, 0), 1.4, 12, .1, TARUP);
      Floor07Shapes.wheel(s, v(-1.8, -.05, -2.4), v(1, -.05, 0), 1.4, 12, 0, TARUP);
      Floor07Shapes.wheel(s, v(1.9, -.2, 2.6), v(1, .3, 0), 1.1, 10, .3, TARUP);
      s.at(-44.5, .95, 4.5, 98, 16);
      s.bone("hearse", "root", v(0, 0, 0));
      coach(s, 6.4, 2.4, 3, 3, .12, false);
      for (int i = 0; i < 4; i++) {
         double x = i % 2 == 0 ? -1.15 : 1.15, z = i < 2 ? -2.9 : 2.9;
         s.disc(v(x, 3.1, z), v(0, 1, 0), .16, .3, 5, GILT);
         for (int k = 0; k < 5; k++) {
            s.bar(v(x, 3.2, z), v(x + Math.cos(k * 1.3) * .35, 3.9 + .1 * k, z + Math.sin(k * 1.3) * .35), v(1, 0, 0), .16, .06, COAL);
         }
      }
      s.box(-.55, .95, -1.9, .55, 1.5, 1.7, TARUP);
      s.box(-.45, 1.5, -1.8, .45, 1.66, 1.6, TAR);
      for (int k = 0; k < 4; k++) {
         int side = k % 2 == 0 ? -1 : 1;
         Floor07Shapes.wheel(s, v(side * 1.55, k < 2 ? -.05 : -.2, k < 2 ? -2.2 : 2.4), v(1, 0, 0), k < 2 ? 1.3 : 1, 12, k == 3 ? .4 : 0, TAR);
      }
   }

   /** Wheels and shafts leaning about. */
   private static void loose(Sculpt s) {
      double[][] at = {{-56.6, 1, 38, 90}, {-56.6, 1.2, 21, 90}, {-56.5, .9, 9, 90}, {-36.6, 1, 24, 270}, {-36.7, 1.1, 10, 270}, {-10.4, .9, 23, 90}, {10.4, 1, 37, 270}, {-50, .8, -8.7, 0}, {46, .8, -8.8, 0}, {-33, .9, 49.2, 180}, {36.6, .9, 25, 90}, {-37.4, .5, 36.5, 300}};
      for (int i = 0; i < at.length; i++) {
         s.at(at[i][0], at[i][1] - .5, at[i][2], at[i][3], 16);
         s.bone("wheel" + i, "root", v(0, 0, 0));
         double r = 1.1 + .35 * (i % 3);
         Floor07Shapes.wheel(s, v(0, r * .9, .1), v(0, .22, 1), r, 10 + i % 3 * 2, i % 4 * .08, i % 2 == 0 ? TARUP : TAR);
         if (i % 2 == 0) {
            s.limb(v(1.8, 0, .7), v(1.5, 4.2, -.1), .14, TARUP);
            s.limb(v(2.2, 0, .6), v(2.4, 3.6, -.1), .12, TAR);
            s.ring(v(1.55, 3.6, 0), v(0, 1, 0), .13, .04, .16, 6, Sculpt.IRON, 0);
         }
      }
   }

   // ---------------------------------------------------------------- side halls

   /** Belly bands on brass rails, for horses too ill to stand. */
   private static void slings(Sculpt s) {
      for (int r = 0; r < 4; r++) {
         double x = 40 + r % 2 * 5.5, z = r < 2 ? 31 : 5;
         s.at(x, 0, z, 0, 16);
         s.bone("rail" + r, "root", v(0, 0, 0));
         s.limb(v(0, 6, -7), v(0, 6, 7), .16, Sculpt.OLDBRASS);
         s.limb(v(0, 6.22, -7), v(0, 6.22, 7), .07, GILT);
         for (int k = -1; k <= 1; k++) {
            s.limb(v(0, 6, k * 6.4), v(0, 9.2, k * 6.4), .12, Sculpt.IRON);
            s.bar(v(-.7, 9, k * 6.4), v(.7, 9, k * 6.4), v(0, 0, 1), .3, .16, Sculpt.IRON);
            s.limb(v(0, 6.9, k * 6.4), v(.6, 9, k * 6.4), .08, Sculpt.IRON);
            s.limb(v(0, 6.9, k * 6.4), v(-.6, 9, k * 6.4), .08, Sculpt.IRON);
         }
         for (int i = 0; i < 3; i++) {
            double c = -4.4 + i * 4.4;
            s.bone("sling" + (r * 3 + i), "root", v(0, 6, c));
            s.ring(v(0, 5.8, c), v(0, 0, 1), .24, .07, .1, 8, GILT, 0);
            s.limb(v(-.95, 5, c), v(.95, 5, c), .12, TARUP);
            s.limb(v(0, 5.6, c), v(0, 5, c), .07, Sculpt.IRON);
            for (int side = -1; side <= 1; side += 2) {
               for (int k = -1; k <= 1; k += 2) {
                  s.bar(v(side * .9, 5, c), v(side * .82, 3.6, c + k * .5), v(0, 0, 1), .16, .05, STRAP);
                  s.box(side * .86 - .06, 4.1, c + k * .32 - .1, side * .86 + .06, 4.34, c + k * .32 + .1, GILT);
               }
            }
            double[] last = v(-.82, 3.65, c);
            for (int k = 1; k <= 7; k++) {
               double a = Math.PI * k / 7;
               double[] next = v(-.82 * Math.cos(a), 3.65 - 1.25 * Math.sin(a), c);
               s.bar(last, next, v(0, 0, 1), 1.35, .09, k % 2 == 0 ? STRAP : STRAPUP);
               s.bar(v(last[0] * 1.03, last[1] - .04, c + .55), v(next[0] * 1.03, next[1] - .04, c + .55), v(0, 0, 1), .1, .1, GREENED);
               s.bar(v(last[0] * 1.03, last[1] - .04, c - .55), v(next[0] * 1.03, next[1] - .04, c - .55), v(0, 0, 1), .1, .1, GREENED);
               last = next;
            }
         }
      }
   }

   /** Whip poles with small lamps, in stands. The Stilt stands among them. */
   private static void poles(Sculpt s) {
      double[][] at = {{-24.2, -.5, -4}, {-19.4, -.5, -7.2}, {-24.4, -.5, -7.4}, {-19.6, -.5, -1.6}, {43.6, -.5, -10}, {40.4, -.5, -13}};
      for (int i = 0; i < at.length; i++) {
         s.at(at[i][0], at[i][1], at[i][2], i * 70, 16);
         s.bone("whip" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 3; k++) {
            double a = k * Math.PI * 2 / 3;
            s.limb(v(Math.cos(a) * .55, 0, Math.sin(a) * .55), v(0, .7, 0), .09, Sculpt.IRON);
         }
         s.disc(v(0, .7, 0), v(0, 1, 0), .12, .2, 5, GILT);
         Floor07Shapes.taper(s, v(0, .1, 0), v(.05, 4, .1), .16, .08, 5, TARUP);
         s.limb(v(.05, 4, .1), v(.2, 4.35, .6), .06, TAR);
         s.limb(v(.2, 4.35, .6), v(.26, 4.1, 1.1), .045, TAR);
         s.limb(v(.26, 4.1, 1.1), v(.26, 3.8, 1.1), .03, Sculpt.IRON);
         s.disc(v(.26, 3.76, 1.1), v(0, 1, 0), .17, .07, 6, GILT);
         s.disc(v(.26, 3.32, 1.1), v(0, 1, 0), .16, .07, 6, GILT);
         for (int k = 0; k < 5; k++) {
            double a = k * Math.PI * .4;
            s.limb(v(.26 + Math.cos(a) * .14, 3.32, 1.1 + Math.sin(a) * .14), v(.26 + Math.cos(a) * .15, 3.76, 1.1 + Math.sin(a) * .15), .025, GILT);
         }
         s.shard(v(.26, 3.36, 1.1), v(.26, 3.68, 1.1), .1, Floor07Shapes.HOTTER);
         s.tube(v(.06, 3.7, .1), v(.1, 1.4, .3), -.3, .035, STRAP);
      }
   }

   /** Twenty-four collars on their pegs, and six pegs with none. */
   private static void harness(Sculpt s) {
      for (int i = 0; i < 30; i++) {
         double z = -52.5 + (i % 15) * 2.05, y = i < 15 ? 2.2 : 5;
         boolean empty = i >= 5 && i <= 7 || i >= 20 && i <= 22;
         s.at(-57.4, y, z, 90, 16);
         s.bone("peg" + i, "root", v(0, 0, 0));
         s.box(-.3, .9, 0, .3, 1.5, .14, TARUP);
         s.limb(v(0, 1.2, .1), v(0, 1.4, .8), .12, TARUP);
         s.disc(v(0, 1.42, .84), v(0, .3, 1), .1, .08, 5, GILT);
         s.box(-.18, 1.66, .02, .18, 1.86, .08, empty ? GILT : GREENED);
         if (empty) {
            continue;
         }
         double sway = (Sculpt.hash(i, 2, 40) - .5) * .2;
         double[] last = null;
         for (int k = 0; k <= 10; k++) {
            double a = Math.PI * 2 * k / 10;
            double[] next = v(sway + Math.sin(a) * .46 * (1 - .18 * Math.cos(a)), .75 + Math.cos(a) * .68, .5 + .06 * Math.cos(a));
            if (last != null) {
               s.bar(last, next, v(0, 0, 1), .3, .2, STRAP);
               s.bar(v(last[0], last[1], .62), v(next[0], next[1], .62), v(0, 0, 1), .1, .24, i % 3 == 0 ? GILT : GREENED);
            }
            last = next;
         }
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(sway + side * .4, .9, .6), v(sway + side * .55, -1.1 - .5 * Sculpt.hash(i, side, 41), .5), v(1, 0, 0), .1, .04, STRAPUP);
         }
         s.limb(v(sway - .16, 1.42, .55), v(sway - .3, 1.8, .5), .06, GILT);
         s.limb(v(sway + .16, 1.42, .55), v(sway + .3, 1.8, .5), .06, GILT);
      }
      butts(s, "cask", -53, -23, 3);
      // the long bench where leather was mended
      for (int i = 0; i < 2; i++) {
         s.at(-42, 0, -46 + i * 16, 0, 16);
         s.bone("bench" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 3; k++) {
            s.box(-3, 1, -.75 + k * .5, 3 - .1 * (k % 2), 1.14, -.27 + k * .5, k % 2 == 0 ? TARUP : TAR);
         }
         for (int k = -1; k <= 1; k++) {
            s.limb(v(k * 2.6, 0, -.7), v(k * 2.4, 1, -.4), .15, TAR);
            s.limb(v(k * 2.6, 0, .7), v(k * 2.4, 1, .4), .15, TAR);
         }
         s.bar(v(-1.6, 1.2, 0), v(1.2, 1.2, .3), v(0, 0, 1), .8, .05, STRAPUP);
         s.bar(v(1.2, 1.2, .3), v(1.8, .5, .9), v(0, 0, 1), .7, .05, STRAPUP);
         for (int k = 0; k < 6; k++) {
            s.limb(v(-2.6 + k * .3, 1.18, -.5), v(-2.5 + k * .3, 1.2, -.1 + .05 * k), .04, k % 2 == 0 ? Sculpt.STEEL : Sculpt.IRON);
         }
      }
      double[][] seats = {{-35, -28, 40}, {-38, -48, 70}, {-49, -26, 100}, {-50, -51, 10}, {-34, -52, 130}, {-51, -38, 85}};
      for (int i = 0; i < seats.length; i++) {
         // a trestle with a saddle
         s.at(seats[i][0], 0, seats[i][1], seats[i][2], 16);
         s.bone("saddle" + i, "root", v(0, 0, 0));
         s.limb(v(0, 1.2, -.9), v(0, 1.2, .9), .2, TARUP);
         for (int k = 0; k < 4; k++) {
            s.limb(v(k % 2 == 0 ? -.5 : .5, 0, k < 2 ? -.8 : .8), v(0, 1.2, k < 2 ? -.6 : .6), .11, TAR);
         }
         Floor07Shapes.loft(s, new double[][] {{0, 1.6, -.8, .6, .3}, {0, 1.42, -.3, .8, .26}, {0, 1.42, .3, .7, .26}, {0, 1.62, .7, .4, .34}}, STRAP, STRAPUP);
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * .34, 1.45, 0), v(side * .56, .7, .1), v(0, 0, 1), .7, .06, STRAPUP);
            s.bar(v(side * .5, .9, .1), v(side * .6, .35, .1), v(0, 0, 1), .1, .04, STRAP);
            s.ring(v(side * .62, .22, .1), v(1, 0, 0), .16, .04, .1, 7, GILT, 0);
         }
      }
   }

   /** Water butts, some with their hoops sprung. */
   private static void butts(Sculpt s, String name, double x, double z, int n) {
      for (int i = 0; i < n; i++) {
         double a = i * 2.2, r = i == 0 ? 0 : 1.35, h = 1.5 - .15 * (i % 3);
         s.at(x + Math.cos(a) * r, 0, z + Math.sin(a) * r, i * 37, 16);
         s.bone(name + i, "root", v(0, 0, 0));
         for (int k = 0; k < 12; k++) {
            double b = Math.PI * k / 6, c = Math.cos(b), d = Math.sin(b), t = h - .1 * Sculpt.hash(k, i, 90);
            s.bar(v(c * .46, 0, d * .46), v(c * .58, t * .5, d * .58), v(-d, 0, c), .3, .07, k % 2 == 0 ? TARUP : TAR);
            s.bar(v(c * .58, t * .48, d * .58), v(c * .48, t, d * .48), v(-d, 0, c), .3, .07, k % 2 == 0 ? TARUP : TAR);
         }
         for (int k = 0; k < 3; k++) {
            s.ring(v(0, h * (.16 + .34 * k), 0), v(0, 1, 0), k == 1 ? .62 : .57, .04, .09, 12, Sculpt.IRON, i == 1 && k == 2 ? .4 : 0);
         }
         s.disc(v(0, h * .8, 0), v(0, 1, 0), .46, .05, 7, WELL);
      }
   }

   /** The cold forge, the anvil, and a row of shoes that grow long and split toward its end. */
   private static void farrier(Sculpt s) {
      s.at(55.4, 0, -38, 270, 16);
      s.bone("forge", "root", v(0, 0, 0));
      for (int k = 0; k < 3; k++) {
         s.box(-2.4 + k * .1, k * .42, -1.6, 2.4 - k * .1, .4 + k * .42, 1.2 - k * .08, k % 2 == 0 ? Sculpt.TUFF : Sculpt.DEEP);
      }
      s.disc(v(0, 1.3, 0), v(0, 1, 0), 1, .12, 8, COAL);
      for (int i = 0; i < 16; i++) {
         double a = i * 2.4, r = .85 * Math.sqrt(i / 16.0);
         s.limb(v(Math.cos(a) * r, 1.32, Math.sin(a) * r), v(Math.cos(a) * r + .16, 1.5 + .1 * (i % 2), Math.sin(a) * r + .1), .22, COAL);
      }
      for (int i = 0; i < 8; i++) {
         double w = 2.2 - i * .16;
         s.box(-w, 3.4 + i * .5, -1.7, w + (i == 0 ? .1 : 0), 3.9 + i * .5, 1.2 - i * .24, i == 0 ? GREENED : i % 3 == 1 ? Sculpt.IRON : COAL);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 2.1, 1.2, 1), v(side * 2.1, 3.5, 1), .16, Sculpt.IRON);
      }
      butts(s, "butt", 51, -26, 4);
      butts(s, "tub", 33, -30, 3);
      // bars of iron on a rack, and wheels sent in for new tyres
      s.at(38, 0, -24, 0, 16);
      s.bone("bars", "root", v(0, 0, 0));
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 1.8, 0, -.6), v(k * 1.8, 2, 0), .14, TAR);
         s.limb(v(k * 1.8, 0, .6), v(k * 1.8, 2, 0), .14, TAR);
         s.limb(v(k * 1.8, .8, -.7), v(k * 1.8, .8, .7), .12, TARUP);
      }
      for (int k = 0; k < 9; k++) {
         s.limb(v(-2.6 - .3 * Sculpt.hash(k, 1, 92), .92 + .1 * (k % 3), -.4 + k / 3 * .32), v(2.4 + .4 * Sculpt.hash(k, 2, 92), .94 + .1 * (k % 3), -.36 + k / 3 * .32), .09, k % 4 == 0 ? Sculpt.STEEL : Sculpt.IRON);
      }
      for (int k = 0; k < 4; k++) {
         s.at(43 + k * .5, 0, -47 - k * .55, 25, 16);
         s.bone("tyre" + k, "root", v(0, 0, 0));
         if (k == 0) {
            s.limb(v(-1.5, 0, -2), v(-1.5, 1.6, -2), .16, TAR);
         }
         Floor07Shapes.wheel(s, v(0, 1.2, 0), v(0, .3, 1), 1.25, 12, k * .1, k % 2 == 0 ? TARUP : TAR);
      }
      // the bellows
      s.at(55, 0, -33, 270, 16);
      s.bone("bellows", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         double w = 1 - i * .02;
         s.bar(v(0, 1 + i * .13, -1.2), v(0, 1 + i * .2, 1.1), v(1, 0, 0), w * (i % 2 == 0 ? 1.6 : 1.4), .12, i % 5 == 0 ? TARUP : STRAPUP);
      }
      s.limb(v(0, 1.2, 1), v(0, 1.2, 2.2), .22, Sculpt.IRON);
      s.limb(v(0, 2.1, -1), v(0, 3.4, .4), .12, TARUP);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * .7, 0, -.8), v(side * .6, 1.1, -.6), .14, TAR);
         s.limb(v(side * .7, 0, .8), v(side * .6, 1.1, .6), .14, TAR);
      }
      s.at(47, 0, -38, 20, 16);
      s.bone("anvil", "root", v(0, 0, 0));
      s.disc(v(0, .4, 0), v(0, 1, 0), .62, .8, 7, TARUP);
      s.ring(v(0, .6, 0), v(0, 1, 0), .62, .05, .12, 10, Sculpt.IRON, 0);
      s.box(-.45, .8, -.3, .45, .95, .3, Sculpt.IRON);
      s.box(-.26, .95, -.18, .26, 1.2, .18, Sculpt.IRON);
      s.box(-.7, 1.2, -.24, .55, 1.46, .24, Sculpt.STEEL);
      s.shard(v(.5, 1.34, 0), v(1.25, 1.42, 0), .26, Sculpt.STEEL);
      s.limb(v(-.5, 1.52, .1), v(.3, 1.52, -.1), .06, TARUP);
      s.box(-.72, 1.46, 0, -.42, 1.64, .22, Sculpt.IRON);
      for (int i = 0; i < 22; i++) {
         double x = 32 + i * .98, t = i / 21.0;
         s.at(x, 2.4 + (i % 2) * .9, -55.9, 0, 16);
         s.bone("shoe" + i, "root", v(0, 0, 0));
         s.limb(v(0, .5, -.5), v(0, .55, .06), .05, Sculpt.IRON);
         double[] last = null;
         for (int k = 0; k <= 8; k++) {
            double a = Math.PI * (k / 8.0) * 1.5 - Math.PI * .25;
            double[] next = v(Math.cos(a) * .27 * (1 - t * .25), .2 + Math.sin(a) * .3 * (1 + t * 1.3) - t * .3, 0);
            if (last != null && !(t > .6 && k == 4)) {
               s.bar(last, next, v(0, 0, 1), .07, .1, i % 3 == 0 ? Sculpt.STEEL : Sculpt.IRON);
            }
            last = next;
         }
         if (t > .6) {
            for (int side = -1; side <= 1; side += 2) {
               s.shard(v(side * .06, .4 + t * .2, 0), v(side * .22, .8 + t * .5, .02), .08, Sculpt.IRON);
            }
         }
      }
      s.at(42, 2, -55.95, 0, 16);
      s.bone("shoeboard", "root", v(0, 0, 0));
      s.box(-10.6, .6, -.3, 11, .95, -.12, TARUP);
      s.box(-10.6, 1.5, -.3, 11, 1.85, -.12, TAR);
   }

   // ---------------------------------------------------------------- yard, circle, drive

   private static void yard(Sculpt s) {
      for (int side = -1; side <= 1; side += 2) {
         s.at(side * 11, 0, 53.5, side * 4, 16);
         s.bone("trough" + (side + 1), "root", v(0, 0, 0));
         s.box(-2, .1, -.8, 2, .3, .8, CARVED);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(-2, .75, k * .75), v(2, .75, k * .75), v(0, 1, 0), 1, .22, CARVED);
            s.bar(v(k * 1.95, .75, -.8), v(k * 1.95, .75, .8), v(0, 1, 0), 1, .22, CARVED);
            s.bar(v(-2.15, 1.27, k * .78), v(2.15, 1.27, k * .78), v(0, 1, 0), .14, .32, CARVED);
            s.box(k * 1.4 - .25, 0, -.9, k * 1.4 + .25, .3, .9, CARVED);
         }
         s.box(-1.9, .9, -.7, 1.9, 1.02, .7, WELL);
         s.disc(v(0, .8, .9), v(0, 0, 1), .32, .1, 7, CARVED);
         s.ring(v(0, .78, .98), v(0, 0, 1), .22, .05, .06, 9, Sculpt.IRON, 0);
         // the pump at its end
         s.limb(v(side * 2.7, 0, 0), v(side * 2.7, 2.6, 0), .26, Sculpt.IRON);
         s.disc(v(side * 2.7, 2.6, 0), v(0, 1, 0), .22, .2, 6, GILT);
         s.limb(v(side * 2.7, 1.9, 0), v(side * 1.9, 1.75, 0), .14, Sculpt.IRON);
         s.limb(v(side * 1.9, 1.75, 0), v(side * 1.85, 1.5, 0), .14, Sculpt.IRON);
         s.limb(v(side * 2.7, 2.3, 0), v(side * 3.4, 2.7, .1), .08, Sculpt.IRON);
         s.limb(v(side * 3.4, 2.7, .1), v(side * 3.6, 1.6, .1), .08, Sculpt.IRON);
      }
      // carved over the arch: two horses' heads and a wreath
      for (int side = -1; side <= 1; side += 2) {
         bust(s, "arch" + (side + 1), side * 9.6, 6, 50.9, side * -16, 1.5);
         bust(s, "south" + (side + 1), side * 9.6, 9, 41.8, side * -20, 1.7);
      }
      s.at(0, 11, 50.7, 0, 16);
      s.bone("wreath", "root", v(0, 0, 0));
      s.ring(v(0, 0, 0), v(0, 0, 1), .9, .24, .3, 14, CARVED, 0);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14;
         s.shard(v(Math.cos(a) * .9, Math.sin(a) * .9, .1), v(Math.cos(a + .5) * 1.25, Math.sin(a + .5) * 1.25, .24), .2, i % 3 == 0 ? GREENED : CARVED);
      }
   }

   /** A horse's head and neck in stone, looking the way it is turned; its own blinkers are of bronze. */
   private static void bust(Sculpt s, String name, double x, double y, double z, double turn, double size) {
      s.at(x, y, z, turn, 16 * size / 2.4);
      s.bone(name, "root", v(0, 0, 0));
      s.disc(v(0, .1, 0), v(0, 1, 0), .7, .2, 7, CARVED);
      s.disc(v(0, .28, 0), v(0, 1, 0), .56, .18, 7, CARVED);
      Floor07Shapes.loft(s, new double[][] {{0, .3, -.1, .9, 1}, {0, .9, -.02, .66, .84}, {0, 1.5, .16, .52, .64}, {0, 1.95, .4, .46, .54}}, CARVED, CARVED);
      Floor07Shapes.loft(s, new double[][] {{0, 2.06, .34, .46, .5}, {0, 1.84, .66, .48, .52}, {0, 1.5, 1, .34, .36}, {0, 1.24, 1.26, .34, .3}}, CARVED, CARVED);
      for (int side = -1; side <= 1; side += 2) {
         s.shard(v(side * .15, 2.24, .3), v(side * .24, 2.62, .16), .13, CARVED);
         s.bar(v(side * .3, 2.02, .56), v(side * .4, 1.74, .98), v(0, 1, 0), .44, .06, GREENED);
         s.bar(v(side * .27, 1.9, .5), v(side * .22, 1.36, 1.2), v(0, 1, 0), .09, .05, GREENED);
      }
      for (int i = 0; i < 7; i++) {
         s.bar(v(0, .7 + i * .24, -.42 + i * .1), v((i % 2 - .5) * .3, 1.05 + i * .25, -.72 + i * .1), v(1, 0, 0), .24, .12, CARVED);
      }
      s.ring(v(0, .75, .02), v(0, .8, .55), .56, .12, .2, 9, GREENED, 0);
   }

   private static void circle(Sculpt s) {
      int i = 0;
      for (double[] n : Floor07.nicheList()) {
         double turn = Math.toDegrees(Math.atan2(-n[0], -n[1]));
         bust(s, "niche" + i, n[0] * 25.1, 2, Floor07Water.CIRCLE + n[1] * 25.1, turn, 3);
         s.at(n[0] * 23.7, 0, Floor07Water.CIRCLE + n[1] * 23.7, turn, 16);
         s.bone("frame" + i++, "root", v(0, 0, 0));
         for (int side = -1; side <= 1; side += 2) {
            Floor07Shapes.taper(s, v(side * 2.1, 1.6, .1), v(side * 2.1, 6.4, .1), .42, .34, 4, CARVED);
            s.disc(v(side * 2.1, 1.5, .1), v(0, 1, 0), .34, .3, 6, CARVED);
            s.disc(v(side * 2.1, 6.5, .1), v(0, 1, 0), .34, .3, 6, GREENED);
            double[] last = v(side * 2.1, 6.6, .1);
            for (int k = 1; k <= 5; k++) {
               double a = k / 5.0 * Math.PI / 2;
               double[] next = v(side * 2.1 * Math.cos(a), 6.6 + 2 * Math.sin(a), .1);
               s.bar(last, next, v(0, 0, 1), .4, .3, k % 2 == 0 ? CARVED : GREENED);
               last = next;
            }
         }
         s.box(-1.7, 1.72, -.1, 1.7, 1.94, .5, CARVED);
         // a tide line of weed under the sill
         for (int k = 0; k < 6; k++) {
            double x = -1.6 + k * .64, h = Sculpt.hash(k, i, 61);
            s.bar(v(x, 1.7, .5), v(x + .1, 1.1 - h * .8, .42), v(1, 0, 0), .26, .05, GREENED);
         }
      }
      // four mounting stones, with their rings
      for (int k = 0; k < Floor07Water.STONES.length; k++) {
         int[] at = Floor07Water.STONES[k];
         s.at(at[0], 0, at[1], k * 40, 16);
         s.bone("stone" + k, "root", v(0, 0, 0));
         s.ring(v(0, -.14, 0), v(0, 1, 0), 2.9, .5, .3, 14, CARVED, 0);
         s.ring(v(0, .02, 0), v(0, 1, 0), 2.25, .08, .04, 18, GREENED, .1);
         for (int q = 0; q < 3; q++) {
            double a = q * Math.PI * 2 / 3;
            s.disc(v(Math.cos(a) * 2.95, .1, Math.sin(a) * 2.95), v(0, 1, 0), .2, .3, 5, Sculpt.IRON);
            s.ring(v(Math.cos(a) * 3.12, -.02, Math.sin(a) * 3.12), v(Math.sin(a), .2, -Math.cos(a)), .2, .05, .06, 8, Sculpt.IRON, 0);
         }
      }
      // iron rings and a dead lamp on the walled gate
      s.at(0, 0, -60.6, 0, 16);
      s.bone("walled", "root", v(0, 0, 0));
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 3; k++) {
            s.bar(v(side * 7.4, 2.5 + k * 3.4, -.6), v(side * 4.8, 2.4 + k * 3.4, -.35), v(0, 1, 0), .5, .16, Sculpt.IRON);
            s.shard(v(side * 5, 2.4 + k * 3.4, -.35), v(side * 3.6, 2.4 + k * 3.4, -.3), .4, Sculpt.IRON);
         }
      }
      // ropes that hung lamps from the dome once
      for (int k = 0; k < 6; k++) {
         double a = k * Math.PI / 3 + .3, x = Math.sin(a) * 13, z = Floor07Water.CIRCLE + Math.cos(a) * 13;
         s.at(x, 0, z, k * 60, 16);
         s.bone("rope" + k, "root", v(0, 29, 0));
         s.limb(v(0, 29, 0), v(0, 15 + k % 3 * 2, 0), .07, STRAPUP);
         s.ring(v(0, 14.6 + k % 3 * 2, 0), v(0, 1, 0), 1, .1, .16, 12, GREENED, 0);
         for (int q = 0; q < 3; q++) {
            double b = q * Math.PI * 2 / 3;
            s.limb(v(0, 15.6 + k % 3 * 2, 0), v(Math.cos(b), 14.6 + k % 3 * 2, Math.sin(b)), .05, Sculpt.IRON);
            s.disc(v(Math.cos(b), 14.8 + k % 3 * 2, Math.sin(b)), v(0, 1, 0), .16, .3, 5, GILT);
         }
      }
   }

   /** Lamps that went out, three great wheels of them, over the avenue; brackets under the lofts. */
   private static void drive(Sculpt s) {
      for (int i = 0; i < 3; i++) {
         double z = 37.5 - i * 14;
         s.at(0, 0, z, i * 13, 16);
         s.bone("great" + i, "root", v(0, 23, 0));
         s.limb(v(0, 24, 0), v(0, 17.6, 0), .12, Sculpt.IRON);
         s.ring(v(0, 14.8, 0), v(0, 1, 0), 2.5, .16, .3, 18, GILT, 0);
         s.ring(v(0, 15, 0), v(0, 1, 0), 2.3, .1, .14, 18, GREENED, 0);
         s.disc(v(0, 14.8, 0), v(0, 1, 0), .4, .6, 6, GILT);
         for (int k = 0; k < 8; k++) {
            double a = Math.PI * k / 4, x = Math.cos(a), y = Math.sin(a);
            s.limb(v(x * .3, 14.8, y * .3), v(x * 2.4, 14.8, y * 2.4), .11, TARUP);
            s.disc(v(x * 2.5, 15.15, y * 2.5), v(0, 1, 0), .2, .12, 6, GILT);
            s.limb(v(x * 2.5, 15.1, y * 2.5), v(x * 2.5, 15.6 + .2 * Sculpt.hash(k, i, 70), y * 2.5), .15, Sculpt.BONE);
            if (k % 2 == 0) {
               s.limb(v(0, 17.6, 0), v(x * 2.4, 14.95, y * 2.4), .05, Sculpt.IRON);
            }
            // weed, where water once stood that high
            s.bar(v(x * 2.4, 14.7, y * 2.4), v(x * 2.44, 13.4 + .7 * Sculpt.hash(k, i, 71), y * 2.44), v(-y, 0, x), .2, .04, GREENED);
         }
      }
      int n = 0;
      for (int bay : new int[] {34, 27, 20, 6, -1, -8}) {
         for (int side = -1; side <= 1; side += 2) {
            s.at(side * 10.5, 8, bay + 3.5, side < 0 ? 90 : 270, 16);
            s.bone("loft" + n++, "root", v(0, 0, 0));
            for (int k = -1; k <= 1; k += 2) {
               s.limb(v(k * 1.9, -1.6, 0), v(k * 1.9, .2, .8), .18, TARUP);
               double[] last = v(k * 2.05, 4.4, .1);
               for (int q = 1; q <= 4; q++) {
                  double a = q / 4.0 * Math.PI / 2;
                  double[] next = v(k * 2.05 * Math.cos(a), 4.4 + 1.5 * Math.sin(a), .1);
                  s.bar(last, next, v(0, 0, 1), .3, .22, TARUP);
                  last = next;
               }
            }
            s.box(-2.4, .1, 0, 2.4, .3, .95, TAR);
            for (int q = 0; q < 10; q++) {
               double x = -2.1 + q * .46, h = Sculpt.hash(q, n, 72);
               s.bar(v(x, .35, .5), v(x + h * .3 - .15, -.3 - h * .9, 1), v(1, 0, 0), .1 + h * .1, .05, HAY);
            }
         }
      }
   }
}
