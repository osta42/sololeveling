package com.sololeveling;

import static com.sololeveling.Sculpt.v;

/**
 * The carved fittings of floor 12, drawn whole from its middle as "hall": the icicles, the lamps, the frozen fall's
 * strands and the gate over it, the Stair Head's bolted door, the barge and the hoist, and the ward under the ice.
 */
final class Floor12Hall {
   private static final Sculpt.Mat CLEAR = Floor12Shapes.CLEAR, DARK = Floor12Shapes.DARK, RIME = Floor12Shapes.RIME, SNOW = Floor12Shapes.SNOW;
   private static final Sculpt.Mat VERDIGRIS = Sculpt.mat(Sculpt.METAL, 0, 0, 0x4f8f7c, 0x457f6e, 0x5b9f8b), BLUE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xbfe0ff), COLD = Sculpt.mat(Sculpt.CRYSTAL, .2, 0, 0xa9cfe8, 0x93bcd8, 0xc2e0f3),
      WET = Sculpt.mat(Sculpt.PLANK, 0, 0, 0x33271c, 0x2a2017, 0x3d2f22);
   /** Where the great icicles hang that the Pendants hang among. */
   static final double[][] PERCHES = {{-15, 7}, {-22, 12}};

   private Floor12Hall() {
   }

   static void make(SculptProps s) {
      icicles(s);
      lanterns(s);
      poles(s);
      heaps(s);
      landing(s);
      sluice(s);
      stair(s);
      barge(s);
      hoist(s);
      ward(s);
      posts(s);
      s.blocksAt(0, 0, 0, 0);
   }

   /** The underside of the vault here, ribs or not. */
   static double under(double x, double z) {
      return Floor12Room.roof((int)Math.round(x), (int)Math.round(z)) + .4;
   }

   private static void icicle(SculptProps s, String bone, double x, double y, double z, double l, int seed) {
      s.blocksAt(x, y, z, seed * 40 % 360);
      s.bone(bone, "root", v(0, 0, 0));
      double w = .16 + l * .085;
      s.shard(v(0, 0, 0), v(.02 * l, -l, 0), w, seed % 3 == 0 ? COLD : CLEAR);
      s.shard(v(w * .7, 0, .1), v(w * .8, -l * .55, .1), w * .6, RIME);
      s.shard(v(-w * .7, 0, -.1), v(-w * .75, -l * .38, -.1), w * .55, CLEAR);
      s.box(-w * 1.1, -.18, -w, w * 1.1, .2, w, SNOW);
      if (l > 5) {
         for (int i = 0; i < 5; i++) {
            double a = i * 1.26, r = w * 1.2;
            s.shard(v(Math.cos(a) * r, 0, Math.sin(a) * r), v(Math.cos(a) * r, -l * (.2 + .2 * Sculpt.hash(i, seed, 3)), Math.sin(a) * r), w * .4, i % 2 == 0 ? CLEAR : RIME);
         }
      }
   }

   private static void icicles(SculptProps s) {
      for (int i = 0; i < 120; i++) {
         double a = Math.PI * 2 * ((i % 32) + .5 + .34 * (Sculpt.hash(i, 1, 31) - .5)) / 32, r = .16 + .78 * Math.sqrt(Sculpt.hash(i, 2, 31)), x = Math.cos(a) * r * 72, z = Math.sin(a) * r * 64 - 2;
         if (z < -46 && Math.abs(x) < 20 || Math.hypot(x - 40, z + 27) < 5) {
            continue;
         }
         double l = 1.2 + 6.5 * Math.pow(Sculpt.hash(i, 3, 31), 1.7);
         icicle(s, "i" + i, x, under(x, z), z, l, i);
      }
      for (int i = 0; i < PERCHES.length; i++) {
         double x = PERCHES[i][0] + 1.1, z = PERCHES[i][1] - .9;
         icicle(s, "perch" + i, x, under(x, z), z, 9, 200 + i);
         icicle(s, "perch" + i, x - 2.4, under(x - 2.4, z + 1.2), z + 1.2, 7, 210 + i);
      }
      // floor 11's drain comes out here: the longest of all, and it drips
      icicle(s, "drain", 40, under(40, -27), -27, 14, 220);
      icicle(s, "drain", 41, under(41, -26.2), -26.2, 8, 221);
      icicle(s, "drain", 39, under(39, -28), -28, 6, 223);
      s.blocksAt(40, under(40, -27), -27, 0);
      s.ring(v(0, -.3, 0), v(0, 1, 0), 1.6, .3, .5, 14, VERDIGRIS, 0);
   }

   private static void lanterns(SculptProps s) {
      for (int k = 0; k < 16; k++) {
         double[] p = Floor12Ice.pier(k);
         if (p == null) {
            continue;
         }
         double x = Math.round(p[0]), z = Math.round(p[1]), turn = Math.toDegrees(Math.atan2(-Math.cos(p[2]), -Math.sin(p[2])));
         s.blocksAt(x, 0, z, turn);
         s.bone("arm" + k, "root", v(0, 6.4, 1.5));
         s.limb(v(0, 6.6, 1.3), v(0, 6.6, 3), .14, Sculpt.IRON);
         s.limb(v(0, 5.4, 1.4), v(0, 6.5, 2.6), .1, Sculpt.IRON);
         s.box(-.3, 5.1, 1.48, .3, 6.9, 1.66, Sculpt.OLDBRASS);
         // rime has settled on it, and hangs from it
         s.box(-.12, 6.67, 1.5, .12, 6.78, 3.05, SNOW);
         for (int i = 0; i < 4; i++) {
            s.shard(v(0, 6.55, 1.7 + i * .35), v(0, 6.2 - .3 * Sculpt.hash(i, k, 5), 1.7 + i * .35), .07, CLEAR);
         }
         s.bone("lan" + k, "root", v(0, 6.5, 2.85));
         s.limb(v(0, 6.5, 2.85), v(0, 6, 2.85), .06, Sculpt.IRON);
         s.disc(v(0, 5.95, 2.85), v(0, 1, 0), .36, .14, 6, Sculpt.OLDBRASS);
         s.disc(v(0, 5.5, 2.85), v(0, 1, 0), .2, .62, 6, BLUE);
         s.disc(v(0, 5.08, 2.85), v(0, 1, 0), .32, .12, 6, Sculpt.OLDBRASS);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6;
            s.limb(v(Math.cos(a) * .29, 5.1, 2.85 + Math.sin(a) * .29), v(Math.cos(a) * .29, 5.9, 2.85 + Math.sin(a) * .29), .045, Sculpt.IRON);
         }
         s.disc(v(0, 6.05, 2.85), v(0, 1, 0), .33, .08, 6, SNOW);
         s.shard(v(.1, 5.04, 2.85), v(.1, 4.6, 2.85), .08, CLEAR);
         // frost climbs the pier's foot
         s.bone("arm" + k, "", null);
         for (int i = 0; i < 6; i++) {
            double o = -1.5 + i * .6;
            s.shard(v(o, .9, 1.62), v(o * .9, 2.2 + 1.8 * Sculpt.hash(i, k, 6), 1.55), .34, i % 2 == 0 ? RIME : CLEAR);
         }
      }
   }

   private static void poles(SculptProps s) {
      for (int i = 0; i < Floor12Ice.POLES.length; i++) {
         double[] p = Floor12Ice.POLES[i];
         s.blocksAt(p[0], 0, p[1], 37 * i);
         s.bone("pole" + i, "root", v(0, 0, 0));
         s.limb(v(0, 0, 0), v(.06, 3.5, 0), .11, Sculpt.IRON);
         s.limb(v(.06, 3.4, 0), v(.42, 3.62, 0), .08, Sculpt.IRON);
         for (int k = 0; k < 4; k++) {
            double a = k * Math.PI / 2;
            s.bar(v(Math.cos(a) * .4, .02, Math.sin(a) * .4), v(.02, .6, 0), v(-Math.sin(a), 0, Math.cos(a)), .07, .07, Sculpt.IRON);
         }
         s.disc(v(0, .08, 0), v(0, 1, 0), .5, .18, 5, SNOW);
         s.disc(v(.42, 3.5, 0), v(0, 1, 0), .17, .07, 5, Sculpt.OLDBRASS);
         s.disc(v(.42, 3.32, 0), v(0, 1, 0), .1, .26, 5, BLUE);
         s.disc(v(.42, 3.15, 0), v(0, 1, 0), .15, .06, 5, Sculpt.OLDBRASS);
         s.disc(v(.42, 3.57, 0), v(0, 1, 0), .16, .06, 5, SNOW);
         // a red rag, stiff, for those who came with saws
         s.bar(v(.06, 3.1, 0), v(-.5, 2.92, .06), v(0, 1, 0), .34, .04, Sculpt.RED);
      }
   }

   private static void heaps(SculptProps s) {
      int n = 0;
      for (double[] h : Floor12Ice.HEAPS) {
         s.blocksAt(h[0], 0, h[1], Math.toDegrees(Math.atan2(h[2], h[3])));
         s.bone("heap" + n, "root", v(0, 0, 0));
         s.box(-.7, 0, -1.6, .7, .16, 1.6, SNOW);
         for (int i = 0; i < 9; i++) {
            double z = -1.35 + i * .34, x = (Sculpt.hash(i, n, 1) - .5) * .7, tall = 1.1 - Math.abs(z) * .25 + .8 * Sculpt.hash(i, n, 2), lean = (Sculpt.hash(i, n, 3) - .5) * 1.1;
            s.bar(v(x, 0, z), v(x + lean, tall, z + (Sculpt.hash(i, n, 4) - .5) * .8), v(1, 0, .4 * lean), .75 + .3 * Sculpt.hash(i, n, 5), .24 + .1 * (i % 3), i % 3 == 0 ? RIME : i % 3 == 1 ? CLEAR : COLD);
         }
         n++;
      }
   }

   private static void landing(SculptProps s) {
      // two sledges by the wall, one still loaded
      for (int k = 0; k < 2; k++) {
         s.blocksAt(k == 0 ? -9.5 : 9.5, 1, k == 0 ? 72.5 : 68, k == 0 ? 0 : 180);
         s.bone("sledge" + k, "root", v(0, 0, 0));
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(e * .7, .1, -1.6), v(e * .7, .1, 1.3), .14, Sculpt.IRON);
            s.limb(v(e * .7, .1, 1.25), v(e * .7, .62, 1.75), .14, Sculpt.IRON);
            for (int i = 0; i < 3; i++) {
               s.limb(v(e * .7, .1, -1.2 + i * 1.1), v(e * .62, .55, -1.2 + i * 1.1), .12, WET);
            }
         }
         for (int i = 0; i < 6; i++) {
            s.box(-.85, .52, -1.55 + i * .5, .85, .62, -1.13 + i * .5, i % 2 == 0 ? WET : Sculpt.OAK);
         }
         if (k == 0) {
            s.box(-.72, .62, -1.3, .72, 1.75, .4, CLEAR);
            s.box(-.75, 1.7, -1.32, .75, 1.82, .42, SNOW);
            s.box(-.78, .9, -.6, .78, 1.0, -.45, Floor12Shapes.ROPE);
            s.limb(v(-.77, .6, -.52), v(-.77, 1.84, -.52), .09, Floor12Shapes.ROPE);
            s.limb(v(.77, .6, -.52), v(.77, 1.84, -.52), .09, Floor12Shapes.ROPE);
            s.limb(v(-.77, 1.84, -.52), v(.77, 1.84, -.52), .09, Floor12Shapes.ROPE);
         } else {
            // two long saws and a pair of tongs
            s.box(-.5, .64, -1.4, -.2, .68, 1.2, Sculpt.STEEL);
            s.box(.05, .66, -1.2, .33, .7, 1.3, Sculpt.STEEL);
            s.limb(v(-.6, .68, -1.4), v(-.1, .68, -1.4), .1, Sculpt.OAK);
            s.limb(v(-.05, .7, 1.3), v(.45, .7, 1.3), .1, Sculpt.OAK);
         }
      }
      s.blocksAt(9.5, 1, 75, 0);
      s.bone("coil", "root", v(0, 0, 0));
      for (int i = 0; i < 5; i++) {
         s.ring(v(.04 * (i & 1), .1 + i * .15, 0), v(0, 1, 0), .62 - .03 * (i % 3), .17, .17, 12, Floor12Shapes.ROPE, 0);
      }
      s.limb(v(.6, .1, .1), v(.2, .06, 1.3), .15, Floor12Shapes.ROPE);
      // cold breath comes in under the arch: icicles from it
      for (int i = 0; i < 9; i++) {
         double x = -6 + i * 1.5, y = 7 + 4 * Math.sqrt(1 - x * x / 64);
         s.blocksAt(x, y, 63.4, 0);
         s.bone("lintel", "root", v(0, 0, 0));
         s.shard(v(0, .9, 0), v(0, -.4 - 1.1 * Sculpt.hash(i, 3, 3), 0), .24, i % 2 == 0 ? CLEAR : RIME);
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int z = 67; z <= 76; z += 4) {
            s.blocksAt(e * 12.45, 0, z, e < 0 ? 90 : -90);
            s.bone("sconce" + e + z, "root", v(0, 0, 0));
            s.box(-.24, 4.1, 0, .24, 5.2, .1, Sculpt.OLDBRASS);
            s.limb(v(0, 4.3, .05), v(0, 4.45, .5), .09, Sculpt.BRASS);
            s.disc(v(0, 4.55, .5), v(0, 1, 0), .2, .08, 5, Sculpt.BRASS);
            s.disc(v(0, 4.8, .5), v(0, 1, 0), .13, .42, 5, BLUE);
            s.disc(v(0, 5.08, .5), v(0, 1, 0), .18, .07, 5, Sculpt.BRASS);
         }
      }
   }

   // ---------------------------------------------------------------- the Sluice

   private static void sluice(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      // strands of what poured, each stiff where it hung
      for (int i = 0; i < 34; i++) {
         double x = -15.4 + i * .93 + .4 * (Sculpt.hash(i, 1, 51) - .5), top = 30.3, w = .3 + .34 * Sculpt.hash(i, 2, 51);
         s.bone("strand" + i / 6, "root", v(-13 + i / 6 * 5.4, 15, -62));
         double[] last = null;
         for (int k = 0; k <= 8; k++) {
            double y = top * (1 - k / 8.0), sx = x * (1 + .18 * Math.pow(k / 8.0, 2)), z = Floor12Ice.front(sx, y) + .55;
            double[] p = v(sx, y, z);
            if (last != null) {
               s.bar(last, p, v(1, 0, 0), w * (.8 + .5 * k / 8), .5, i % 4 == 0 ? COLD : i % 4 == 2 ? RIME : CLEAR);
            }
            last = p;
         }
      }
      // shelves where it caught, and what hangs from them
      for (int i = 0; i < 26; i++) {
         double x = -14 + 28 * Sculpt.hash(i, 3, 51), y = 4 + 24 * Sculpt.hash(i, 4, 51), z = Floor12Ice.front(x, y);
         s.bone("shelf" + i % 5, "root", v(0, 5 + i % 5 * 5, -58));
         s.box(x - 1.1, y - .2, z - .2, x + 1.1, y + .25, z + 1.3, SNOW);
         for (int k = 0; k < 4; k++) {
            s.shard(v(x - .8 + k * .52, y, z + 1), v(x - .8 + k * .52, y - 1 - 1.8 * Sculpt.hash(i, k, 52), z + 1.05), .26, k % 2 == 0 ? CLEAR : COLD);
         }
      }
      // spray, thrown up from its foot and never come down
      for (int i = 0; i < 30; i++) {
         double x = -17.5 + 35 * i / 29.0, z = Floor12Ice.front(Math.clamp(x, -17, 17), 0) + .4, up = 1.4 + 3.4 * Sculpt.hash(i, 5, 51), out = .8 + 1.6 * Sculpt.hash(i, 6, 51);
         s.bone("spray" + i / 8, "root", v(-13 + i / 8 * 9, 1, -54));
         s.shard(v(x, .3, z), v(x + (Sculpt.hash(i, 7, 51) - .5) * 1.6, up, z + out), .42, i % 3 == 0 ? RIME : i % 3 == 1 ? CLEAR : COLD);
         s.shard(v(x + .4, .2, z + .2), v(x + .9, up * .55, z + out * 1.2), .28, CLEAR);
         for (int k = 0; k < 2; k++) {
            double[] c = v(x + (Sculpt.hash(i, k, 53) - .5) * 2, up + .3 + k * .7, z + out * (1 + k * .3));
            s.box(c[0] - .09, c[1] - .09, c[2] - .09, c[0] + .09, c[1] + .09, c[2] + .09, CLEAR);
         }
      }
      // the gate's face: bands, rivets, and teeth along its foot
      s.bone("gate", "root", v(0, 38, -65));
      for (int i = 0; i < 4; i++) {
         double y = 32.6 + i * 3.6;
         s.box(-16.4, y - .4, -65.55, 16.4, y + .4, -65.2, VERDIGRIS);
         for (int k = 0; k < 22; k++) {
            s.box(-15.9 + k * 1.5, y - .16, -65.3, -15.58 + k * 1.5, y + .16, -65.02, Sculpt.OLDBRASS);
         }
      }
      for (int k = 0; k < 17; k++) {
         double x = -15.6 + k * 1.95;
         s.bar(v(x, 32, -66), v(x, 30.1, -65.9), v(1, 0, 0), 1.3, .7, VERDIGRIS);
         s.shard(v(x, 30.8, -65.8), v(x, 29.1, -65.5), .7, VERDIGRIS);
         s.shard(v(x + .9, 31.6, -65.5), v(x + .9, 29.6 - 1.8 * Sculpt.hash(k, 8, 51), -65.4), .3, CLEAR);
      }
      for (int e = -1; e <= 1; e += 2) {
         s.bone("chain" + e, "root", v(e * 11, 40, -64));
         for (int i = 0; i < 16; i++) {
            double y = 32.8 + i * .82;
            s.box(e * 11 - (i % 2 == 0 ? .34 : .1), y, -64.4 - (i % 2 == 0 ? .1 : .34), e * 11 + (i % 2 == 0 ? .34 : .1), y + .95, -64.4 + (i % 2 == 0 ? .1 : .34), Sculpt.IRON);
         }
         s.box(e * 11 - .6, 32.1, -64.9, e * 11 + .6, 33.2, -63.9, Sculpt.OLDBRASS);
      }
      // the wheel it was let up with
      s.bone("wheel", "root", v(0, 39.5, -63.4));
      double[] c = v(0, 39.5, -63.4), n = v(0, 0, 1);
      s.ring(c, n, 3.4, .4, .5, 22, Sculpt.OLDBRASS, 0);
      s.ring(c, n, 2.3, .2, .3, 18, VERDIGRIS, 0);
      s.disc(v(0, 39.5, -63.4), n, .8, .8, 6, Sculpt.BRASS);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.limb(v(Math.cos(a) * .6, 39.5 + Math.sin(a) * .6, -63.4), v(Math.cos(a) * 3.3, 39.5 + Math.sin(a) * 3.3, -63.4), .24, Sculpt.OLDBRASS);
         s.limb(v(Math.cos(a) * 3.4, 39.5 + Math.sin(a) * 3.4, -63.4), v(Math.cos(a) * 4.1, 39.5 + Math.sin(a) * 4.1, -63.4), .2, WET);
         if (Math.sin(a) < .2) {
            s.shard(v(Math.cos(a) * 3.4, 39.4 + Math.sin(a) * 3.4, -63.3), v(Math.cos(a) * 3.4, 38.2 + Math.sin(a) * 3.4, -63.3), .2, CLEAR);
         }
      }
      s.limb(v(0, 39.5, -63.8), v(0, 39.5, -65.4), .6, Sculpt.IRON);
   }

   // ---------------------------------------------------------------- the Stair Head

   private static void stair(SculptProps s) {
      // its door is in the east wall: from here z is out of the door, x to the north of it is minus
      s.blocksAt(Floor12Ice.STAIR_X + 4.5, 0, Floor12Ice.STAIR_Z, 90);
      s.bone("door", "root", v(0, 2, 0));
      for (int i = 0; i < 6; i++) {
         s.box(-1.5 + i * .5, .05, .02, -1.03 + i * .5, 4.1, .2 + .03 * (i & 1), i % 2 == 0 ? WET : Sculpt.OAK);
      }
      for (int i = 0; i < 3; i++) {
         s.box(-1.5, .6 + i * 1.4, .18, 1.5, .84 + i * 1.4, .29, Sculpt.IRON);
         for (int k = 0; k < 5; k++) {
            s.box(-1.32 + k * .62, .67 + i * 1.4, .28, -1.2 + k * .62, .79 + i * 1.4, .34, Sculpt.STEEL);
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 1.78 - .26, 0, .0, e * 1.78 + .26, 4.4, .46, Sculpt.PALE);
         // the staples that hold the bolt, on this side
         s.box(e * 1.78 - .2, 1.55, .4, e * 1.78 + .2, 2.25, .92, Sculpt.IRON);
      }
      // the lintel, broken in the middle and slipped
      s.bar(v(-2.2, 4.62, .25), v(.2, 4.75, .25), v(0, 0, 1), .6, .5, Sculpt.PALE);
      s.bar(v(.3, 4.5, .28), v(2.2, 4.68, .25), v(0, 0, 1), .6, .5, Sculpt.PALE);
      s.box(-2.1, 4.95, .05, 2.1, 5.1, .55, SNOW);
      // the bolt, thick as an arm
      s.limb(v(-2.35, 1.9, .7), v(2.35, 1.9, .7), .34, Sculpt.IRON);
      s.disc(v(-2.4, 1.9, .7), v(1, 0, 0), .26, .12, 6, Sculpt.IRON);
      s.limb(v(.4, 1.9, .8), v(.4, 1.45, 1.05), .13, Sculpt.IRON);
      s.box(-1.9, 2.05, .56, 1.9, 2.13, .84, RIME);
      for (int i = 0; i < 6; i++) {
         s.shard(v(-1.5 + i * .55, 1.78, .72), v(-1.5 + i * .55, 1.4 - .4 * Sculpt.hash(i, 4, 7), .72), .08, CLEAR);
      }
      // the key on its hook
      s.bone("key", "root", v(2.7, 2.6, .2));
      s.limb(v(2.7, 2.6, 0), v(2.7, 2.6, .24), .06, Sculpt.IRON);
      s.ring(v(2.7, 2.42, .18), v(0, 0, 1), .13, .05, .05, 8, Sculpt.GOLD, 0);
      s.limb(v(2.7, 2.3, .18), v(2.7, 1.8, .18), .055, Sculpt.GOLD);
      s.box(2.7, 1.8, .15, 2.86, 1.87, .21, Sculpt.GOLD);
      s.box(2.7, 1.93, .15, 2.82, 2, .21, Sculpt.GOLD);
      // frost up its corners, icicles at its eaves
      int n = 0;
      for (int side = 0; side < 4; side++) {
         s.blocksAt(Floor12Ice.STAIR_X, 0, Floor12Ice.STAIR_Z, side * 90);
         s.bone("eaves" + side, "root", v(0, 4, 4));
         s.box(-4.8, 7.75, 4.3, 4.8, 8.05, 4.95, Sculpt.OLDBRASS);
         for (int i = 0; i < 9; i++) {
            double x = -4.4 + i * 1.1;
            s.shard(v(x, 7.8, 4.75), v(x, 6.9 - 1.6 * Sculpt.hash(i, side, 8), 4.75), .2, n++ % 2 == 0 ? CLEAR : RIME);
         }
         for (int i = 0; i < 7; i++) {
            double x = (i < 4 ? -4.5 : 2.2) + i % 4 * .7;
            if (side != 1 || Math.abs(x) > 3.2) {
               s.shard(v(x, -.02, 4.6), v(x, 1 + 2 * Sculpt.hash(i, side, 9), 4.52), .4, i % 2 == 0 ? RIME : SNOW);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the barge and the hoist

   private static void barge(SculptProps s) {
      // z runs to the bow, plus x is its north side
      s.blocksAt(Floor12Ice.BARGE_X, 0, Floor12Ice.BARGE_Z, 78);
      s.bone("barge", "root", v(0, 0, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 3.2 - .16, 1, -9.2, e * 3.2 + .16, 1.32, 5, WET);
         s.box(e * 3.5 - .1, .5, -9.2, e * 3.5 + .1, .75, 5, Sculpt.OLDBRASS);
         s.bar(v(e * 3.2, 1.16, 4.9), v(e * .15, 1.6, 9.7), v(0, 1, 0), .5, .34, WET);
         s.bar(v(e * 3.45, .5, 4.9), v(e * .2, .8, 9.9), v(0, 1, 0), 1.1, .3, WET);
         for (int i = 0; i < 6; i++) {
            if (e > 0 || i != 5) {
               s.box(e * 3.2 - .14, 1.3, -8.6 + i * 2.5, e * 3.2 + .14, 1.95, -8.3 + i * 2.5, WET);
            }
         }
      }
      s.limb(v(0, .2, 9.8), v(0, 2.5, 10.2), .36, WET);
      s.disc(v(0, 2.55, 10.2), v(0, 1, 0), .3, .12, 5, SNOW);
      s.bone("cargo", "root", v(0, 1, 0));
      // blocks they had cut and never took away, two saws, tongs on their hook
      for (int i = 0; i < 3; i++) {
         s.box(-3, 1.02, -7.6 + i * 1.9, -1.75, 2.1 - .2 * i, -6.1 + i * 1.9, i == 1 ? COLD : CLEAR);
         s.box(-3.02, 2.08 - .2 * i, -7.62 + i * 1.9, -1.73, 2.18 - .2 * i, -6.08 + i * 1.9, SNOW);
      }
      for (int i = 0; i < 2; i++) {
         double x = 2.3 + i * .45;
         s.box(x - .16, 1.03 + i * .06, -7, x + .16, 1.07 + i * .06, -3.6, Sculpt.STEEL);
         for (int k = 0; k < 10; k++) {
            s.box(x + .14, 1.03 + i * .06, -6.9 + k * .33, x + .24, 1.07 + i * .06, -6.72 + k * .33, Sculpt.STEEL);
         }
         s.limb(v(x - .3, 1.2 + i * .06, -3.5), v(x + .3, 1.2 + i * .06, -3.5), .12, Sculpt.OAK);
      }
      s.limb(v(2.6, 1, 0), v(2.6, 5.4, 0), .26, WET);
      s.limb(v(2.6, 5.2, 0), v(1.1, 5.3, 0), .2, WET);
      s.bone("tongs", "root", v(1.2, 5.2, 0));
      s.limb(v(1.2, 5.25, 0), v(1.2, 4.3, 0), .07, Floor12Shapes.ROPE);
      for (int j = -1; j <= 1; j += 2) {
         s.bar(v(1.2 - j * .12, 4.35, 0), v(1.2 + j * .45, 3.6, 0), v(0, 0, 1), .1, .1, Sculpt.IRON);
         s.bar(v(1.2 + j * .45, 3.65, 0), v(1.2 + j * .2, 3.05, 0), v(0, 0, 1), .09, .09, Sculpt.IRON);
      }
      s.bone("bargelamp", "root", v(2.6, 5.4, 0));
      s.disc(v(2.6, 5.5, 0), v(0, 1, 0), .22, .1, 5, Sculpt.OLDBRASS);
      s.disc(v(2.6, 5.75, 0), v(0, 1, 0), .15, .4, 5, BLUE);
      s.disc(v(2.6, 6, 0), v(0, 1, 0), .2, .08, 5, Sculpt.OLDBRASS);
   }

   private static void hoist(SculptProps s) {
      s.blocksAt(69, 0, -25, -90);
      s.bone("hoist", "root", v(0, 3, 0));
      s.limb(v(0, 1.9, 0), v(0, 8, 0), .5, WET);
      s.limb(v(0, 7.6, -1.2), v(0, 7.9, 6.4), .42, WET);
      s.limb(v(0, 5, .1), v(0, 7.6, 3), .26, WET);
      s.box(-.42, 1.8, -.42, .42, 2.3, .42, Sculpt.IRON);
      s.box(-.32, 7.2, -.35, .32, 8.1, .35, Sculpt.IRON);
      s.disc(v(0, 7.3, 6), v(1, 0, 0), .5, .24, 8, Sculpt.OLDBRASS);
      s.disc(v(.4, 3, 0), v(1, 0, 0), .6, .5, 8, Floor12Shapes.ROPE);
      s.limb(v(.4, 3.4, .4), v(0, 7.6, 5.6), .08, Floor12Shapes.ROPE);
      s.box(-.24, 8.08, -1.2, .24, 8.2, 6.3, SNOW);
      s.bone("sling", "root", v(0, 7, 6.4));
      s.limb(v(0, 7.1, 6.4), v(0, 4.6, 6.4), .09, Floor12Shapes.ROPE);
      s.disc(v(0, 4.55, 6.4), v(0, 1, 0), .16, .24, 5, Sculpt.IRON);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (i + .5) / 2, x = Math.cos(a) * .95, z = 6.4 + Math.sin(a) * .95;
         s.limb(v(0, 4.5, 6.4), v(x, 2.9, z), .07, Floor12Shapes.ROPE);
         s.limb(v(x, 2.9, z), v(0, 2.45, 6.4), .1, Floor12Shapes.ROPE);
      }
   }

   // ---------------------------------------------------------------- the ward under it

   private static void ward(SculptProps s) {
      double y = Floor12Room.WARD;
      for (int i = 0; i < 28; i++) {
         double[] b = Floor12Shapes.bed(i);
         double turn = b[0] < 0 ? 90 : -90;
         s.bone("bed" + i, "root", v(0, 0, 0));
         s.bed(b[0], y, b[1], turn, false);
         s.at(b[0], y, b[1], turn, 1.15);
         s.box(-8.2, 11, -4.6, 8.2, 12.3, 13.7, Floor12Shapes.SHEET);
         s.box(-8.3, 11.4, -7.4, 8.3, 13.1, -4.2, Floor12Shapes.LACE);
         s.box(-5.8, 11.4, -13.3, 5.8, 13.8, -8, Floor12Shapes.LACE);
         for (int k = 0; k < 5; k++) {
            s.box(-6 + k * 3 - .4, 14, -14.6, -6 + k * 3 + .4, 21, -13.8, Sculpt.IRON);
         }
         s.box(-7.8, 20.6, -14.9, 7.8, 22, -13.5, Sculpt.IRON);
         // locker, with a cup on it
         s.box(12, 0, -14, 21, 11.6, -5, Sculpt.SPRUCE);
         s.box(11.4, 11.6, -14.4, 21.6, 12.8, -4.6, Sculpt.OAK);
         s.disc(v(15 + i % 3, 14, -9), v(0, 1, 0), 1.2, 2.4, 5, Floor12Shapes.LACE);
         // the curtain's rail
         s.blocksAt(0, y, b[1], 0);
         double e = Math.signum(b[0]);
         s.limb(v(e * 7.5, 3, -2.2), v(e * 7.5, 3, 2.2), .1, Sculpt.BRASS);
         s.limb(v(e * 7.6, 3, 2.2), v(e * 13.4, 3, 2.2), .1, Sculpt.BRASS);
         s.limb(v(e * 13.4, 0, 2.2), v(e * 13.4, 3.1, 2.2), .1, Sculpt.OLDBRASS);
      }
      for (int i = 0; i < 7; i++) {
         double z = Floor12Room.bay(i);
         s.blocksAt(0, y, z, 0);
         s.bone("rib" + i, "root", v(0, 6, 0));
         // the roof is gone but for its iron
         double[] last = null;
         for (int k = 0; k <= 10; k++) {
            double a = Math.PI * k / 10, x = Math.cos(a) * 15.4, h = 3.2 + 6.6 * Math.pow(Math.sin(a), .8);
            double[] p = v(x, h, 0);
            if (last != null) {
               s.bar(last, p, v(0, 0, 1), .3, .34, Sculpt.IRON);
               s.bar(v(last[0], last[1] - .5, 0), v(p[0], p[1] - .5, 0), v(0, 0, 1), .14, .14, Sculpt.IRON);
               s.limb(v(p[0], p[1], 0), v(last[0], last[1] - .5, 0), .1, Sculpt.IRON);
            }
            last = p;
         }
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(e * 15.4, 0, 0), v(e * 15.4, 3.4, 0), .4, Sculpt.IRON);
            // purlins broken off short
            s.limb(v(e * 9, 8.4, 0), v(e * 9, 8.3, 2 + 2 * Sculpt.hash(i, e + 2, 7)), .16, Sculpt.IRON);
            s.limb(v(e * 9, 8.4, 0), v(e * 9.1, 8.2, -1.5 - 2 * Sculpt.hash(i, e + 2, 8)), .16, Sculpt.IRON);
         }
      }
      // a night table in the middle of the aisle's end, with the book of the ward
      s.blocksAt(0, y, -40, 0);
      s.bone("desk", "root", v(0, 0, 0));
      s.box(-1.4, .95, -.6, 1.4, 1.08, .6, Sculpt.OAK);
      s.box(-1.25, 0, -.5, -.6, .95, .5, Sculpt.SPRUCE);
      s.box(.6, 0, -.5, 1.25, .95, .5, Sculpt.SPRUCE);
      s.bar(v(0, 1.12, 0), v(-.45, 1.17, 0), v(0, 0, 1), .6, .06, Floor12Shapes.LACE);
      s.bar(v(0, 1.12, 0), v(.45, 1.17, 0), v(0, 0, 1), .6, .06, Floor12Shapes.LACE);
      s.disc(v(1, 1.35, -.2), v(0, 1, 0), .2, .5, 6, Floor12Shapes.GOLD);
   }

   private static void posts(SculptProps s) {
      double y = Floor12Room.WARD;
      for (int i = 0; i < Floor12Room.POSTS.length; i++) {
         int[] p = Floor12Room.POSTS[i];
         s.blocksAt(p[0], y, p[1], i * 50);
         s.bone("post" + i, "root", v(0, 0, 0));
         s.limb(v(0, .9, 0), v(0, 6, 0), .24, Sculpt.IRON);
         s.disc(v(0, 1.2, 0), v(0, 1, 0), .38, .5, 6, Sculpt.OLDBRASS);
         s.disc(v(0, 4, 0), v(0, 1, 0), .24, .16, 6, Sculpt.OLDBRASS);
         s.disc(v(0, 6.1, 0), v(0, 1, 0), .5, .16, 6, Sculpt.OLDBRASS);
         s.disc(v(0, 6.65, 0), v(0, 1, 0), .5, .8, 7, Floor12Shapes.GOLD);
         s.disc(v(0, 7.15, 0), v(0, 1, 0), .62, .16, 7, Sculpt.OLDBRASS);
         s.shard(v(0, 7.1, 0), v(0, 7.9, 0), .24, Sculpt.OLDBRASS);
      }
   }
}
