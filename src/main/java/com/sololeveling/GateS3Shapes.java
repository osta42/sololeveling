package com.sololeveling;

import static com.sololeveling.Sculpt.v;

import java.util.List;

/** The Parted Sea's shapes: the sea itself in five parts, what stands on its bed, what swims in it, and the things of the fight. The creatures are in {@link GateS3Bodies}. */
final class GateS3Shapes {
   static final Sculpt.Mat SEA = Sculpt.mat(Sculpt.CRYSTAL, .2, .9, 0x0e6a70, 0x0c5c66, 0x148088, 0x0a4e5c), SEA2 = Sculpt.mat(Sculpt.CRYSTAL, .18, .9, 0x0c5a64, 0x0a4c58, 0x116c76, 0x08404e),
      SEA3 = Sculpt.mat(Sculpt.CRYSTAL, .16, .9, 0x0a4a56, 0x083e4a, 0x0e5a66, 0x063440), SEAL = Sculpt.mat(Sculpt.CRYSTAL, .5, 1, 0x3cc0b8, 0x54d4c8, 0x2ea8a4),
      SEAR = Sculpt.mat(Sculpt.CRYSTAL, .5, 1, 0xe0603c, 0xf07c50, 0xc04a2c), FOAM = Sculpt.mat(Sculpt.CLOTH, .3, .3, 0xd0f4ec, 0xb4e8de), FOAMS = Sculpt.mat(Sculpt.GLOW, 1, 0, 0xd8f6f0),
      CORALP = Sculpt.mat(Sculpt.ROCK, .06, .1, 0xd05a6a, 0xb84a60, 0xe07880), CORALO = Sculpt.mat(Sculpt.ROCK, .06, .1, 0xe08a40, 0xcc7834, 0xf0a058),
      BIOL = Sculpt.mat(Sculpt.GLOW, 4, 0, 0x60ffe0), BIOR = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xff7a50), LUREL = Sculpt.mat(Sculpt.GLOW, 3.4, 0, 0xffe6a0), SHADOW = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x06282e, 0x052228),
      COPPERG = Sculpt.mat(Sculpt.METAL, 0, .6, 0x5c8a78, 0x4e7a6a, 0x9a6a44, 0x6c9a88), HULL = Sculpt.mat(Sculpt.PLANK, 0, .1, 0x4c3a2c, 0x403024, 0x5a4636), SAIL = Sculpt.mat(Sculpt.STAINED, 0, .03, 0xa9b4bc, 0x98a4ad, 0xbac4cb),
      KELP = Sculpt.mat(Sculpt.CLOTH, .03, .05, 0x5a7430, 0x4a6428, 0x6e8a3c), WARN = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xff7a1e), WARNL = Sculpt.mat(Sculpt.GLOW, 1, 0, 0xa8480e), FOOT = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x4a4434, 0x403a2c),
      THREAD = Sculpt.mat(Sculpt.GLOW, 2, 0, 0x80ffe8), TUFFM = Sculpt.mat(Sculpt.BRICK, 0, .05, 0x5c6d67, 0x536460, 0x667670), MIST = Sculpt.mat(Sculpt.GLOW, .6, 0, 0x5c8c94), FAR = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xffe0a8);
   /** The rows of tiles the static surface lies in, 12 blocks each, from z 96 north. */
   static final int ROWS = 25;
   static final int FISH = 46;

   private GateS3Shapes() {
   }

   static List<String> all() {
      return List.of("sea1", "sea2", "sea3", "sea4", "sea5", "seatop", "hall", "deep", "lamp", "weir", "pump", "shot", "small", "lane", "needle", "thread", "wave", "foamline", "veil", "net", "stitchfish", "hawser", "bell", "keelback", "figurehead", "mantle",
         "fathom");
   }

   static void shape(String name, SculptProps s) {
      switch (name) {
         case "sea1", "sea2", "sea3", "sea4", "sea5" -> sea(s, name.charAt(3) - '1');
         case "seatop" -> top(s);
         case "hall" -> hall(s);
         case "deep" -> deep(s);
         case "lamp" -> lamp(s);
         case "weir" -> weir(s);
         case "pump" -> pump(s);
         case "shot" -> shot(s);
         case "small" -> small(s);
         case "lane" -> lane(s);
         case "needle" -> needle(s);
         case "thread" -> {
            s.blocksAt(0, 0, 0, 0);
            s.bone("line", "root", v(0, 0, 0));
            for (int i = 0; i < 8; i++) {
               s.box(-.035, .88 + .02 * (i & 1), i / 8.0, .035, .95 + .02 * (i & 1), (i + 1) / 8.0, THREAD);
            }
         }
         case "wave" -> wave(s);
         case "foamline" -> {
            s.blocksAt(0, 0, 0, 0);
            for (int i = 0; i < 32; i++) {
               s.bone("f" + i, "root", v(0, 0, 0));
               for (int k = 0; k < 3; k++) {
                  double z = -2.3 + k * 1.55, w = .16 + .2 * Sculpt.hash(i, k, 3);
                  s.box(-w, 0, z, w, .1 + .14 * Sculpt.hash(i, k, 4), z + 1.5, k == 1 ? FOAMS : FOAM);
               }
            }
         }
         case "veil" -> veil(s);
         case "net" -> net(s);
         default -> GateS3Bodies.shape(name, s);
      }
   }

   // ---------------------------------------------------------------- the sea

   private static Sculpt.Mat tone(double y) {
      return y < 15 ? SEA3 : y < 40 ? SEA2 : SEA;
   }

   /**
    * One part of both walls. Every slice is made straight, its skin on x 0 at the middle of its own length; the art puts it
    * where {@link GateS3Sea} says. Bones: {@code w0} and {@code e0} the walls, {@code lw0} their light places, {@code rw0} the same in red.
    */
   private static void sea(SculptProps s, int part) {
      int from = GateS3Sea.first(part), to = GateS3Sea.first(part + 1);
      double oy = GateS3Sea.UP[part], oz = GateS3Sea.AT[part];
      s.blocksAt(0, 0, 0, 0);
      for (int k = from; k < to; k++) {
         double north = GateS3Sea.end(k + 1), mid = north + GateS3Sea.LONG / 2;
         for (int side = -1; side <= 1; side += 2) {
            String name = (side < 0 ? "w" : "e") + k;
            double[] pivot = v(0, 0, mid - oz);
            s.bone(name, "root", pivot);
            s.bone("l" + name, name, pivot);
            s.bone("r" + name, name, pivot);
            // tiles: small ones where hunters stand before them, larger ones over that
            for (int c = 0; c < 2; c++) {
               double z0 = north + c * 2.25, bed = Math.min(GateS3Sea.bed(z0), GateS3Sea.bed(z0 + 2.25)), high = GateS3Sea.TOP - bed;
               for (double h = -1; h < Math.min(34, high - 1.4); h += 2) {
                  tile(s, name, side, z0 - oz, z0 + 2.25 - oz, bed + h - oy, Math.min(2, high - 1.4 - h), z0 + 1.1, bed + h + 1, h + 1);
               }
            }
            double bed = GateS3Sea.bed(mid), high = GateS3Sea.TOP - bed;
            for (double h = 33; h < high - 1.4; h += 2.8) {
               tile(s, name, side, north - oz, north + 4.5 - oz, bed + h - oy, Math.min(2.8, high - 1.4 - h), mid, bed + h + 1.4, h + 1.4);
            }
            s.bone(name, "root", pivot);
            if (high > 3) {
               crest(s, side, k, north, bed, high, oy, oz);
            }
            // foam along the foot
            for (int c = 0; c < 3; c++) {
               double z0 = north + c * 1.5, b = GateS3Sea.bed(z0 + .75), in = .25 + .5 * Sculpt.hash(k, c, 21 + side);
               s.box(side > 0 ? -in : -.6, b - oy - .1, z0 - oz, side > 0 ? .6 : in, b - oy + .22 + .3 * Sculpt.hash(k, c, 23 + side), z0 + 1.52 - oz, FOAM);
            }
            // the surface that goes with the wall: over the still one, which begins a little way out
            double y = 63.9 + (k % 3) * .07 + (side > 0 ? .035 : 0) - oy;
            for (int i = 0; i < 5; i++) {
               double a = Math.max(2, GateS3Sea.lean(mid, high)) + i * 10, b = a + 10.02;
               s.box(side > 0 ? a : -b, y - 1.2, north - .4 - oz, side > 0 ? b : -a, y, north + 4.9 - oz, Sculpt.hash(k, i, 29) > .8 ? SEAL : SEA);
            }
            // the end a part shows when it shuts and the next does not
            if (k == to - 1 && part < 4) {
               double e = GateS3Sea.end(k + 1), eb = GateS3Sea.bed(e);
               for (double h = 0; h < GateS3Sea.TOP - eb; h += 4) {
                  for (int i = 0; i < 4; i++) {
                     double a = GateS3Sea.lean(e, h + 2) + .8 + i * 5, w = 1.1 * GateS3Sea.noise(i * 5 + 300, h, 6, 61 + side);
                     s.box(side > 0 ? a : -a - 5, eb + h - oy, e - .2 - w - oz, side > 0 ? a + 5 : -a, Math.min(eb + h + 4, 63) - oy, e + 1.4 - oz, GateS3Sea.noise(i * 5 + h + 300, h, 8, 63) > .74 ? SEAL : tone(eb + h));
                  }
               }
            }
         }
      }
   }

   private static void tile(SculptProps s, String name, int side, double z0, double z1, double y0, double tall, double z, double y, double h) {
      double x = GateS3Sea.lean(z, h) + GateS3Sea.swell(side, z, h);
      boolean light = GateS3Sea.noise(z + y * .4 + 300, y, 7, 14 + side) > .73;
      double[] a = v(side > 0 ? x : -x - 8, y0, z0), b = v(side > 0 ? x + 8 : -x, y0 + tall, z1);
      if (light) {
         s.bone("l" + name, name, null);
         s.box(a[0], a[1], a[2], b[0], b[1], b[2], SEAL);
         s.bone("r" + name, name, null);
         s.box(a[0], a[1], a[2], b[0], b[1], b[2], SEAR);
         return;
      }
      s.bone(name, "root", null);
      s.box(a[0], a[1], a[2], b[0], b[1], b[2], tone(y));
   }

   private static void crest(SculptProps s, int side, int k, double north, double bed, double high, double oy, double oz) {
      for (int c = 0; c < 2; c++) {
         double z0 = north + c * 2.25, x = GateS3Sea.lean(north, high) + GateS3Sea.swell(side, z0, high), much = Math.min(1, high / 14);
         double out = (1 + 4.5 * Sculpt.hash(k, c, 5 + side)) * much, up = (1.2 + 2.4 * Sculpt.hash(k, c, 6 + side)) * much;
         s.box(side > 0 ? x - out * .3 : -x - 6, 62.4 - oy, z0 - oz, side > 0 ? x + 6 : -x + out * .3, 64.6 + up * .4 - oy, z0 + 2.27 - oz, FOAM);
         s.box(side > 0 ? x - out : -x - 1.4, 63.6 - oy, z0 + .15 - oz, side > 0 ? x + 1.4 : -x + out, 64.8 + up - oy, z0 + 2.05 - oz, FOAM);
         if (Sculpt.hash(k, c, 9 + side) > .5 && high > 20) {
            // it hangs over, and drips
            double drop = 3 + 8 * Sculpt.hash(k, c, 7 + side);
            s.box(side > 0 ? x - out - .9 : -x + out - .1, 64 - drop - oy, z0 + .5 - oz, side > 0 ? x - out + .1 : -x + out + .9, 64.6 - oy, z0 + 1.6 - oz, FOAM);
            s.box(side > 0 ? x - out - .6 : -x + out + .1, 63 - drop - 2 * Sculpt.hash(k, c, 8) - oy, z0 + .8 - oz, side > 0 ? x - out - .1 : -x + out + .6, 64.1 - drop - oy, z0 + 1.3 - oz, FOAM);
         }
      }
   }

   /** Stands at (0, 13, -28), so that it is lit and seen from both ends. The sea from above: it lies still, and the walls bring their own edges with them. Beyond the gate the road goes on into mist. */
   private static void top(SculptProps s) {
      s.blocksAt(0, -13, 28, 0);
      for (int r = 0; r < ROWS; r++) {
         double z1 = 96 - r * 12, z0 = z1 - 12;
         for (int side = -1; side <= 1; side += 2) {
            s.bone((side < 0 ? "tw" : "te") + r, "root", v(0, 63, z0 + 6));
            for (int i = 0; i < 8; i++) {
               double a = i * 14, b = a + 14.02, y = 63.45 + .3 * Sculpt.hash(r, i, 80 + side);
               s.box(side > 0 ? a : -b, y - 1.5, z0, side > 0 ? b : -a, y, z1 + .02, Sculpt.hash(r, i, 83 + side) > .84 ? SEAL : SEA);
               if (Sculpt.hash(r, i, 87 + side) > .45) {
                  double x = a + 9 * Sculpt.hash(r, i, 88), w = 2 + 5 * Sculpt.hash(r, i, 89), z = z0 + 10 * Sculpt.hash(r, i, 90);
                  s.box(side > 0 ? x : -x - w, y - .1, z, side > 0 ? x + w : -x, y + .16, z + .5, FOAM);
               }
            }
         }
      }
      // the wave that comes in at the end, and the seam that closes
      s.bone("seam", "root", v(0, 64, 96));
      for (int i = 0; i < 24; i++) {
         double x = -48 + i * 4, d = 1.6 * Math.sin(i * .9) + 1.2 * Sculpt.hash(i, 1, 91);
         s.box(x, 63.6, 94.6 + d, x + 4.04, 65.1 + .5 * Sculpt.hash(i, 2, 91), 96.2 + d, FOAM);
         s.box(x, 63.4, 91 + d, x + 4.04, 64.7, 94.8 + d, SEAL);
      }
      s.bone("wash", "root", v(0, 66, 98));
      for (int i = 0; i < 24; i++) {
         double x = -46 + i * 3.84, d = 1.1 * Math.sin(i * .8) + Sculpt.hash(i, 3, 91);
         s.box(x, 66.02, 90, x + 3.86, 66.16 + .02 * (i & 1), 97.2 + d, SEAL);
         s.box(x, 66.0, 97 + d, x + 3.86, 66.34, 97.9 + d, FOAMS);
      }
      // his lamp, or two, going north over the water when all is over
      for (int i = 0; i < 2; i++) {
         double w = i == 0 ? .75 : .4, x = i * 3.4;
         s.bone("far" + i, "root", v(x, 65, 0));
         s.disc(v(x, 65.4, 0), v(0, 1, 0), w, w * 1.7, 6, LUREL);
         s.disc(v(x, 65.4 + w * 1.1, 0), v(0, 1, 0), w * 1.2, w * .4, 6, COPPERG);
         for (int k = 0; k < 4; k++) {
            // what it throws on the water
            s.box(x - w * (.9 - k * .16), 64.02, 1 + k * 1.5, x + w * (.9 - k * .16), 64.1, 1.7 + k * 1.5, LUREL);
         }
      }
      // beyond
      s.bone("beyond", "root", v(0, 0, -118));
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
               double z = -118 - i * 9, h = j * 7.2, x = 14.4 + GateS3Sea.lean(-110, h + 3) + 2 * GateS3Sea.noise(z + 400, h, 13, 6 + side);
               s.box(side > 0 ? x : -x - 8, h - 1, z - 9, side > 0 ? x + 8 : -x, h + 6.2, z, GateS3Sea.noise(z + 400, h, 12, 15 + side) > .7 ? SEAL : tone(h));
            }
         }
      }
      for (int i = 0; i < 10; i++) {
         s.box(-14, -1.2, -127 - i * 9, 14, -.03 - .02 * (i & 1), -118 - i * 9, TUFFM);
      }
      for (int i = 0; i < 9; i++) {
         double x = -10 + 20 * Sculpt.hash(i, 1, 93), z = -170 - 30 * Sculpt.hash(i, 2, 93);
         s.box(x, 1.2, z, x + .4, 1.7, z + .4, FAR);
      }
      for (int j = 0; j < 9; j++) {
         s.box(-26, j * 7.4 - 1, -201, 26, j * 7.4 + 6.4, -200, MIST);
      }
   }

   /** What swims in the walls. Every piece is made at the origin and laid on the skin by the art, so it follows the sea wherever that goes. */
   private static void deep(SculptProps s) {
      for (int i = 0; i < 26; i++) {
         double t = i / 25.0, r = Math.pow(Math.sin(Math.PI * Math.min(1, .12 + t * .9)), .7) * 8.6;
         for (int n = 0; n < 2; n++) {
            double k = n == 0 ? .61 : .39;
            s.blocksAt(0, 0, 0, 0);
            s.bone("whale" + n + "_" + i, "root", v(0, 0, 0));
            s.box(-.45, -r * .7 * k, -1.35 * k, .45, r * .6 * k, 1.35 * k, SHADOW);
            if (i == 0) {
               s.bar(v(0, 1 * k, 0), v(0, 10 * k, -8 * k), v(0, 0, 1), 5 * k, .9, SHADOW);
               s.bar(v(0, 0, 0), v(0, -8 * k, -7 * k), v(0, 0, 1), 4 * k, .8, SHADOW);
            }
            if (i == 17) {
               s.bar(v(0, -2 * k, 0), v(0, -13 * k, -8 * k), v(0, 0, 1), 5 * k, 1, SHADOW);
            }
            if (i == 22) {
               s.box(-.8, 1.5 * k, -.5 * k, .8, 2.9 * k, .6 * k, BIOL);
            }
         }
      }
      for (int i = 0; i < FISH; i++) {
         double l = 1 + 1.5 * Sculpt.hash(i, 3, 60);
         s.blocksAt(0, 0, 0, 0);
         s.bone("fish" + i, "root", v(0, 0, 0));
         s.box(-.3, -.28 * l, -.8 * l, .3, .26 * l, .8 * l, SHADOW);
         s.box(-.26, -.12 * l, .7 * l, .26, .14 * l, 1.15 * l, SHADOW);
         s.bone("tail" + i, "fish" + i, v(0, 0, -.8 * l));
         s.bar(v(0, 0, -.7 * l), v(0, .5 * l, -1.35 * l), v(1, 0, 0), .4, .28 * l, SHADOW);
         s.bar(v(0, 0, -.7 * l), v(0, -.45 * l, -1.3 * l), v(1, 0, 0), .4, .28 * l, SHADOW);
      }
      for (int i = 0; i < 2; i++) {
         s.blocksAt(0, 0, 0, 0);
         s.bone("ray" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 5; k++) {
            double w = 3.4 - k * .62;
            s.box(-.35 - k * .02, -w + 1.2 * k * .3, -1.8 + k * .7, .35 + k * .02, w - k * .1, -1 + k * .7, SHADOW);
         }
         s.box(-.2, -.15, -7, .2, .15, -1.6, SHADOW);
      }
      for (int i = 0; i < 40; i++) {
         s.blocksAt(0, 0, 0, 0);
         s.bone("glint" + i, "root", v(0, 0, 0));
         double w = .16 + .3 * Sculpt.hash(i, 6, 60);
         s.box(-w, -w, -w, w, w, w, BIOL);
         s.bone("glintr" + i, "root", v(0, 0, 0));
         s.box(-w, -w, -w, w, w, w, BIOR);
      }
   }

   // ---------------------------------------------------------------- what stands on the bed

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int a = 0; a < 2; a++) {
         String all = "a" + a;
         s.bone(all, "root", v(0, 0, 0));
         corals(s, all, a);
         kelp(s, all, a);
         stakes(s, a);
         hose(s, a);
         feet(s, a);
         if (a == 0) {
            rigging(s);
         } else {
            masts(s, GateS3Place.SHE);
         }
      }
      s.bone("still", "root", v(0, 0, 0));
      gateLamp(s);
      stones(s);
   }

   private static void corals(SculptProps s, String all, int a) {
      s.bone("coral" + a, all, v(0, 0, 0));
      for (double[] p : GateS3Place.corals(a)) {
         int i = (int)p[3];
         double x = p[0], z = p[1], g = p[2], y = GateS3Place.ground(a, (int)Math.round(x), (int)Math.round(z));
         Sculpt.Mat m = i % 3 == 0 ? CORALO : i % 3 == 1 ? CORALP : COPPERG;
         for (int k = 0; k < 7; k++) {
            double q = k * .9 + i, wide = .5 + .06 * g;
            double[] e = v(x + Math.cos(q) * g * .55, y + g * (.6 + .5 * Sculpt.hash(i, k, 71)), z + Math.sin(q) * g * .55), t = v(e[0] + Math.cos(q + 1) * g * .2, e[1] + g * .4, e[2] + Math.sin(q + 1) * g * .2);
            s.limb(v(x + Math.cos(q) * .2, y - .3, z + Math.sin(q) * .2), e, wide, m);
            s.limb(e, t, wide * .72, m);
            if (k % 3 == 0 && g > 2.6) {
               s.limb(Sculpt.mix(e, t, .3), v(e[0] - Math.sin(q) * g * .3, e[1] + g * .3, e[2] + Math.cos(q) * g * .3), wide * .5, m);
            }
         }
         if (i % 6 == 0) {
            s.box(x - .4, y + g, z - .4, x + .4, y + g + .7, z + .4, BIOL);
            s.disc(v(x, y + g + .1, z), v(0, 1, 0), .8, .2, 4, COPPERG);
         }
      }
   }

   private static void kelp(SculptProps s, String all, int a) {
      for (double[] p : GateS3Place.kelp(a)) {
         int i = (int)p[3];
         double x = p[0], z = p[1], tall = p[2], y = GateS3Place.ground(a, (int)Math.round(x), (int)Math.round(z));
         s.bone("kelp" + a + "_" + i, all, v(x, y, z));
         double[] last = v(x, y - .2, z);
         for (int k = 1; k <= 5; k++) {
            // all of it leans north, as in a current that is no longer there
            double t = k / 5.0;
            double[] next = v(x + .5 * Math.sin(k * 1.7 + i), y + tall * t * (1 - .12 * t), z - tall * .34 * t * t);
            s.limb(last, next, .26 - .03 * k, KELP);
            for (int q = 0; q < 2; q++) {
               double w = (k + q + i) % 2 == 0 ? 1 : -1;
               double[] at = Sculpt.mix(last, next, .3 + .4 * q);
               s.bar(at, v(at[0] + w * (1.1 - .1 * k), at[1] + .5, at[2] - .9), v(0, 1, 0), .5, .08, KELP);
            }
            last = next;
         }
      }
   }

   private static void stakes(SculptProps s, int a) {
      s.bone("stakes" + a, "a" + a, v(0, 0, 0));
      // the posts are blocks: these are the bands and the rope ends on them
      List<int[]> posts = GateS3Place.stakes(a);
      for (int i = 0; i < posts.size(); i++) {
         int[] p = posts.get(i);
         double x = p[0], z = p[1], y = 52 + Math.max(1, p[2] - 1.6);
         s.box(x - .55, y, z - .55, x + .55, y + .26, z + .55, i % 3 == 0 ? COPPERG : Sculpt.LEATHER);
         s.box(x - .58, y - .5, z - .58, x + .58, y - .34, z + .58, Sculpt.LEATHER);
         if (i % 3 == 0) {
            s.tube(v(x, y + .1, z + .5), v(x + 3 - 6 * Sculpt.hash(i, 6, 41), 52.05, z + 2.4), -.4, .13, Sculpt.LEATHER);
         }
      }
      for (int n = 0; n < 2; n++) {
         // two boats on their sides
         double side = n == 0 ? 1 : -1, x = GateS3Sea.middle(a, 74) + side * 13, z = 76 - side * 3;
         s.blocksAt(x, 52, z, n == 0 ? 25 : -40);
         for (int i = -6; i <= 6; i++) {
            double t = i / 6.0, w = 1.35 * Math.sqrt(Math.max(.03, 1 - t * t * .94)), up = .5 * t * t;
            s.bar(v(-.9 - up, .1, i * .55), v(-1 + w * .8, .15 + w * .5, i * .55), v(0, 0, 1), .58, .12, HULL);
            s.bar(v(-.9 - up, .1, i * .55), v(-1.1 + w * .3, 1.2 + w * .9, i * .55), v(0, 0, 1), .58, .12, i % 3 == 0 ? Sculpt.OAK : HULL);
         }
         for (int i = -1; i <= 1; i++) {
            s.limb(v(-.5, .5, i * 1.3), v(-.5, 1.9, i * 1.3), .22, Sculpt.SPRUCE);
         }
         s.limb(v(1.2, .12, -2), v(1.9, .12, 1.8), .14, Sculpt.SPRUCE);
         s.blocksAt(0, 0, 0, 0);
      }
   }

   private static void hose(SculptProps s, int a) {
      s.bone("hose" + a, "a" + a, v(0, 0, 0));
      double[] last = v(-6.6, 66.5, 106);
      for (int i = 1; i <= 76; i++) {
         double z = 106 - i * 2.24;
         double wander = 1.4 * Math.sin(i * .37) + .7 * Math.sin(i * .83 + 1), x = i < 4 ? -6.6 + i * 1.2 : GateS3Sea.middle(a, z) + wander * Math.min(1, (76 - i) / 6.0);
         double bed = GateS3Sea.bed(z), y = bed + (z < 98 && GateS3Sea.terrace(z) < 0 && z > -52 ? .95 : .12);
         double[] next = v(x, y, z);
         s.limb(last, next, .26, i % 9 == 0 ? COPPERG : KELP);
         last = next;
      }
   }

   /** Every pair of footprints goes north. One very small pair turns off. */
   private static void feet(SculptProps s, int a) {
      s.bone("feet" + a, "a" + a, v(0, 0, 0));
      for (int i = 0; i < 60; i++) {
         int t = i % 4;
         int[] at = GateS3Sea.TERRACES[t];
         double z = at[1] - 1 - (at[1] - at[0] - 2) * ((i / 4) / 15.0), side = i / 4 % 2 == 0 ? .28 : -.28, x = GateS3Sea.middle(a, z) + side + 3.4 * Math.sin(t * 2 + 1);
         print(s, x, at[2], z, 0, 1);
      }
      double[][] way = a == 0 ? new double[][]{{6, 48}, {0, 43}, {-8, 38}, {-15, 33.5}, {-20, 31}} : new double[][]{{-6, 48}, {-9, 43}, {-14, 39}, {-19, 36}, {-21, 34.4}};
      for (int i = 0; i < 22; i++) {
         double t = i / 21.0 * 4, u = t - Math.min(3, Math.floor(t));
         int k = (int)Math.min(3, Math.floor(t));
         double dx = way[k + 1][0] - way[k][0], dz = way[k + 1][1] - way[k][1], l = Math.hypot(dx, dz), w = i % 2 == 0 ? .16 : -.16;
         print(s, way[k][0] + dx * u + dz / l * w, 39, way[k][1] + dz * u - dx / l * w, Math.toDegrees(Math.atan2(-dx, -dz)), .5);
      }
   }

   private static void print(SculptProps s, double x, double y, double z, double turn, double size) {
      s.at(x, y, z, turn, 16 * size);
      s.box(-.13, 0, -.32, .13, .035, .12, FOOT);
      s.box(-.1, 0, .17, .1, .03, .34, FOOT);
      s.blocksAt(0, 0, 0, 0);
   }

   /** The masts of the ship that lies down the slope, over the road, with what is left of her sails. */
   private static void rigging(SculptProps s) {
      s.bone("rig", "a0", v(0, 0, 0));
      for (int m = 0; m < 3; m++) {
         double z = 20 - m * 14, y = GateS3Place.deck((int)z), h = m == 1 ? 25 : 20;
         double[] foot = v(-27.5, y - 3, z), top = v(-27.5 + h * .62, y + h * .74, z - h * .3), way = Sculpt.norm(Sculpt.sub(top, foot)), across = Sculpt.norm(Sculpt.cross(way, v(1, 0, 0)));
         s.limb(foot, Sculpt.mix(foot, top, .6), 1.1, HULL);
         s.limb(Sculpt.mix(foot, top, .55), top, .8, HULL);
         for (int k = 0; k < 3; k++) {
            double[] at = Sculpt.mix(foot, top, .42 + k * .23);
            double w = 7.4 - k * 1.7;
            double[] l = add(at, across, -w), r = add(at, across, w);
            s.limb(l, r, .46, HULL);
            if (k == 0) {
               continue;
            }
            double drop = h * .23;
            for (int q = 0; q < 9; q++) {
               if (Sculpt.hash(q, k, m + 3) < .24) {
                  continue;
               }
               double u = -w + (q + .5) * 2 * w / 9, bow = 1.3 * Math.sin((q + .5) / 9 * Math.PI), cut = Sculpt.hash(q, k, m + 7);
               double[] a = add(add(at, across, u), way, -.2), b = add(add(add(at, across, u * 1.02), way, -drop * .55), v(-.7, .7, 0), bow), c = add(add(at, across, u * 1.05), way, -drop * (1 - .4 * cut));
               s.bar(a, b, across, w * 2 / 9 + .05, .16, SAIL);
               if (cut > .2) {
                  s.bar(b, c, across, w * 2 / 9 + .05, .16, SAIL);
               }
            }
         }
         for (int k = -1; k <= 1; k += 2) {
            for (int q = 0; q < 3; q++) {
               s.limb(v(k < 0 ? -33.4 : -21.6, y + 1, z - 2 + q * 2), Sculpt.mix(foot, top, .86), .13, Sculpt.LEATHER);
            }
         }
      }
      // rails along the deck, the wheel, a bowsprit that is gone but for its stump
      for (int z = 32; z >= -20; z -= 3) {
         for (int k = -1; k <= 1; k += 2) {
            double x = GateS3Place.SHIP + k * (GateS3Place.beam(z) + .5), y = GateS3Place.deck(z) + 1.9;
            s.limb(v(x, y, z), v(x, y + 1.1, z - .2), .26, HULL);
            if (Sculpt.hash(z, k, 45) > .2) {
               s.limb(v(x, y + 1.1, z), v(x, y - .35, z - 3), .3, Sculpt.OAK);
            }
         }
      }
      s.ring(v(-27.5, 54.6, 29), v(0, .45, -1), 1.1, .16, .16, 10, Sculpt.OAK, 0);
      for (int i = 0; i < 4; i++) {
         double q = Math.PI * i / 4;
         s.limb(v(-27.5 - Math.cos(q) * 1.6, 54.6 - Math.sin(q) * 1.5, 29 - Math.sin(q) * .6), v(-27.5 + Math.cos(q) * 1.6, 54.6 + Math.sin(q) * 1.5, 29 + Math.sin(q) * .6), .13, Sculpt.OAK);
      }
      s.limb(v(-27.5, 52.4, 29.4), v(-27.5, 54.6, 29.1), .5, HULL);
      s.limb(v(-27.5, 25, -21), v(-27.2, 26.4, -26), .9, HULL);
      // where the Figurehead stood, her place is pale
      s.box(-28.2, 19.6, -24.1, -26.8, 24.4, -23.7, Sculpt.LINEN);
   }

   private static double[] add(double[] a, double[] d, double by) {
      return v(a[0] + d[0] * by, a[1] + d[1] * by, a[2] + d[2] * by);
   }

   /** The masts of the ship that stands on her bow, made with her bow along +z, then rolled, pitched and turned as her hull is, which is of blocks. */
   private static void masts(SculptProps s, double[] she) {
      double x = she[0], y = she[1], z = she[2], turn = she[3], roll = she[4], pitch = she[5], size = she[6];
      s.bone("ship", "a1", v(0, 0, 0));
      Sculpt.Bone bone = s.bones.get(s.index("ship"));
      int from = bone.boxes.size();
      s.blocksAt(0, 0, 0, 0);
      for (int m = 0; m < 2; m++) {
         double mz = m == 0 ? 7 : -7, h = m == 0 ? 30 : 25;
         s.limb(v(0, 0, mz), v(0, h, mz), 1.1, HULL);
         for (int k = 0; k < 3; k++) {
            double yy = 12 + k * 7, w = 9 - k * 2.2;
            if (yy > h) {
               break;
            }
            s.limb(v(-w, yy, mz + .7), v(w, yy, mz + .7), .6, HULL);
            for (int q = 0; q < 8 && k > 0; q++) {
               double u = -w + (q + .5) * w / 4, bow = 2.4 * Math.sin((q + .5) / 8 * Math.PI);
               if (Sculpt.hash(q, k, m + 3) < .26) {
                  continue;
               }
               s.bar(v(u, yy - .3, mz + 1), v(u * 1.05, yy - 3.5, mz + 1.4 + bow), v(1, 0, 0), w / 4 + .06, .2, SAIL);
               s.bar(v(u * 1.05, yy - 3.5, mz + 1.4 + bow), v(u * 1.1, yy - 6.4 + 3 * Sculpt.hash(q, k, 5), mz + 1), v(1, 0, 0), w / 4 + .06, .2, SAIL);
            }
         }
      }
      double a = Math.toRadians(roll), b = Math.toRadians(pitch), c = Math.toRadians(turn);
      for (int i = from; i < bone.boxes.size(); i++) {
         Sculpt.Box o = bone.boxes.get(i);
         double[] p = place(v(o.cx, o.cy, o.cz), a, b, c);
         o.cx = p[0] * size + x;
         o.cy = p[1] * size + y;
         o.cz = p[2] * size + z;
         o.hx *= size;
         o.hy *= size;
         o.hz *= size;
         for (int r = 0; r < 3; r++) {
            double[] q = place(v(o.r[r * 3], o.r[r * 3 + 1], o.r[r * 3 + 2]), a, b, c);
            System.arraycopy(q, 0, o.r, r * 3, 3);
         }
      }
   }

   private static double[] place(double[] p, double roll, double pitch, double turn) {
      double x = p[0] * Math.cos(roll) - p[1] * Math.sin(roll), y = p[0] * Math.sin(roll) + p[1] * Math.cos(roll), z = p[2];
      double y2 = y * Math.cos(pitch) - z * Math.sin(pitch), z2 = y * Math.sin(pitch) + z * Math.cos(pitch);
      return v(x * Math.cos(turn) + z2 * Math.sin(turn), y2, -x * Math.sin(turn) + z2 * Math.cos(turn));
   }

   private static void gateLamp(SculptProps s) {
      s.disc(v(0, 38, -104.7), v(0, 0, 1), 3.9, .9, 10, COPPERG);
      s.ring(v(0, 38, -104.2), v(0, 0, 1), 3.4, .5, .9, 16, Sculpt.OLDBRASS, 0);
      s.bone("gatelamp", "still", v(0, 38, -104));
      s.disc(v(0, 38, -104.1), v(0, 0, 1), 3, .8, 9, BIOL);
      s.bone("still", "root", null);
      for (int side = -1; side <= 1; side += 2) {
         // weed and coral that have grown on the pillars, chains that held a door
         for (int i = 0; i < 9; i++) {
            double x = side * (8.8 + 8 * Sculpt.hash(i, 1, 95)), y = 5 + 28 * Sculpt.hash(i, 2, 95);
            s.bar(v(x, y, -105.3), v(x + .4, y - 3 - 4 * Sculpt.hash(i, 3, 95), -104.9), v(1, 0, 0), .8, .14, KELP);
         }
         for (int i = 0; i < 12; i++) {
            s.ring(v(side * (8.2 - .1 * i), 33 - i * .95, -108.5), i % 2 == 0 ? v(1, 0, 0) : v(0, 0, 1), .42, .16, .16, 6, COPPERG, 0);
         }
      }
   }

   private static void stones(SculptProps s) {
      for (int[] p : GateS3Place.STONES) {
         s.ring(v(p[0], 2.1, p[1] + 1.95), v(.3, 0, 1), .75, .2, .2, 10, Sculpt.BRASS, 0);
         s.disc(v(p[0], 2.75, p[1] + 1.62), v(0, 0, 1), .3, .3, 4, Sculpt.OLDBRASS);
         s.box(p[0] - 1.25, 3, p[1] - 1.25, p[0] + 1.25, 3.22, p[1] + 1.25, COPPERG);
         s.disc(v(p[0], 3.4, p[1]), v(0, 1, 0), .7, .4, 6, TUFFM);
      }
   }

   // ---------------------------------------------------------------- things

   /** The lamp that goes along in the wall. A dark shape behind it is never clear; a second, very small one hangs beside it if it was found. */
   private static void lamp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("lamp", "root", v(0, 0, 0));
      s.disc(v(0, 0, 0), v(0, 1, 0), .5, .9, 6, LUREL);
      s.disc(v(0, .56, 0), v(0, 1, 0), .6, .2, 6, COPPERG);
      s.disc(v(0, -.52, 0), v(0, 1, 0), .5, .16, 6, COPPERG);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(Math.cos(a) * .54, -.5, Math.sin(a) * .54), v(Math.cos(a) * .54, .5, Math.sin(a) * .54), .07, Sculpt.OLDBRASS);
      }
      s.limb(v(0, .6, 0), v(0, 1.3, -.4), .12, CORALP);
      s.limb(v(0, 1.3, -.4), v(0, 1.2, -1.4), .12, CORALP);
      s.bone("shade", "root", v(0, 0, 0));
      s.disc(v(0, .1, -2), v(1, 0, 0), 1.1, .5, 6, SHADOW);
      s.box(-.4, -3.4, -2.9, .1, -.7, -1.1, SHADOW);
      s.box(-.35, -4.6, -2.6, .05, -3.2, -2, SHADOW);
      s.box(-.35, -4.6, -1.8, .05, -3.2, -1.2, SHADOW);
      s.bone("child", "root", v(0, -.9, 1.4));
      s.disc(v(0, -.9, 1.4), v(0, 1, 0), .22, .36, 5, LUREL);
      s.disc(v(0, -.66, 1.4), v(0, 1, 0), .27, .1, 5, COPPERG);
      s.box(-.3, -1.9, 1.1, 0, -1.2, 1.7, SHADOW);
   }

   /** Standing water across the last stair, in two halves. */
   private static void weir(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int side = -1; side <= 1; side += 2) {
         String name = side < 0 ? "west" : "east";
         s.bone(name, "root", v(side * 16, 0, 0));
         for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 9; j++) {
               double x = i * 2, y = j * 2 - 1.5, w = .5 * GateS3Sea.noise(side * x + 300, y, 4, 97), z = .5 + w;
               s.box(side > 0 ? x : -x - 2, y, -z, side > 0 ? x + 2 : -x, y + 2, z, GateS3Sea.noise(side * x + y + 300, y, 5, 99) > .66 ? SEAL : j < 4 ? SEA3 : SEA2);
            }
            double up = .5 + 1.2 * Sculpt.hash(i, side, 98), x = i * 2;
            s.box(side > 0 ? x : -x - 2, 16.2, -.8, side > 0 ? x + 2.02 : -x + .02, 16.6 + up, .9, FOAM);
         }
      }
   }

   private static void pump(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-1.5, 0, -1, 1.5, .28, 1, Sculpt.OAK);
      s.box(-1.36, .28, -.86, 1.36, .4, .86, Sculpt.OLDBRASS);
      for (int side = -1; side <= 1; side += 2) {
         s.disc(v(side * .72, .95, 0), v(0, 1, 0), .5, 1.1, 8, Sculpt.BRASS);
         for (int k = 0; k < 3; k++) {
            s.ring(v(side * .72, .5 + k * .46, 0), v(0, 1, 0), .52, .1, .1, 10, Sculpt.OLDBRASS, 0);
         }
         s.disc(v(side * .72, 1.56, 0), v(0, 1, 0), .34, .14, 6, COPPERG);
         s.limb(v(side * 1.34, .4, .7), v(side * .2, 2.4, 0), .16, Sculpt.IRON);
         s.limb(v(side * 1.34, .4, -.7), v(side * .2, 2.4, 0), .16, Sculpt.IRON);
         s.bone(side < 0 ? "rodL" : "rodR", "root", v(side * .72, 1.6, 0));
         s.limb(v(side * .72, 1.3, 0), v(side * .72, 2.35, 0), .13, Sculpt.STEEL);
         s.bone("root", "root", null);
      }
      s.box(-.3, 2.3, -.16, .3, 2.62, .16, Sculpt.OLDBRASS);
      s.bone("beam", "root", v(0, 2.45, 0));
      s.box(-2.1, 2.36, -.1, 2.1, 2.56, .1, Sculpt.BRASS);
      s.disc(v(0, 2.46, 0), v(0, 0, 1), .22, .44, 6, Sculpt.GOLD);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 2.05, 2.46, -.75), v(side * 2.05, 2.46, .75), .16, Sculpt.SPRUCE);
      }
      s.bone("wheel", "root", v(0, 1.2, -1.1));
      s.ring(v(0, 1.2, -1.1), v(0, 0, 1), .85, .14, .16, 14, Sculpt.IRON, 0);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(Math.cos(a) * -.85, 1.2 - Math.sin(a) * .85, -1.1), v(Math.cos(a) * .85, 1.2 + Math.sin(a) * .85, -1.1), .1, Sculpt.IRON);
      }
      s.bone("root", "root", null);
      s.tube(v(.1, .6, .8), v(1.4, .5, .4), .1, .24, KELP);
      s.disc(v(0, .72, .72), v(0, 0, 1), .24, .3, 6, COPPERG);
      s.disc(v(0, 1.4, .3), v(0, 0, 1), .28, .1, 8, Sculpt.BRASS);
      s.disc(v(0, 1.4, .37), v(0, 0, 1), .22, .04, 8, Sculpt.LINEN);
      s.bone("needle", "root", v(0, 1.4, .41));
      s.box(-.02, 1.4, .39, .02, 1.58, .42, Sculpt.IRON);
   }

   /** The iron weight the hose ends at, with the valve that shuts his air. */
   private static void shot(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, .3, 0), v(0, 1, 0), 1.3, .6, 10, Sculpt.IRON);
      s.disc(v(0, .82, 0), v(0, 1, 0), 1.05, .5, 10, COPPERG);
      s.ring(v(0, .62, 0), v(0, 1, 0), 1.24, .16, .16, 16, Sculpt.OLDBRASS, 0);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * i / 4 + .2;
         s.disc(v(Math.cos(a) * 1.02, 1.08, Math.sin(a) * 1.02), v(0, 1, 0), .11, .14, 4, Sculpt.BRASS);
      }
      s.disc(v(0, 1.35, 0), v(0, 1, 0), .42, .8, 7, Sculpt.OLDBRASS);
      s.limb(v(0, 1.5, 0), v(0, 1.9, 0), .2, Sculpt.STEEL);
      s.bone("wheel", "root", v(0, 1.98, 0));
      s.ring(v(0, 1.98, 0), v(0, 1, 0), .95, .15, .15, 16, Sculpt.BRASS, 0);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(-Math.cos(a) * .95, 1.98, -Math.sin(a) * .95), v(Math.cos(a) * .95, 1.98, Math.sin(a) * .95), .12, Sculpt.BRASS);
      }
      s.disc(v(0, 1.98, 0), v(0, 1, 0), .24, .26, 6, Sculpt.GOLD);
      s.bone("root", "root", null);
      s.limb(v(0, 1.25, .4), v(0, 1.25, 1), .3, COPPERG);
      s.disc(v(0, 1.25, 1.02), v(0, 0, 1), .27, .14, 6, Sculpt.BRASS);
      s.limb(v(0, 1.25, -.4), v(0, 1.25, -1), .3, COPPERG);
      s.disc(v(0, 1.25, -1.02), v(0, 0, 1), .27, .14, 6, Sculpt.BRASS);
      s.disc(v(.62, 1.3, .3), v(1, 0, .4), .26, .12, 8, Sculpt.BRASS);
      s.disc(v(.7, 1.3, .33), v(1, 0, .4), .2, .04, 6, LUREL);
   }

   /** A second helmet, small enough for a child. */
   private static void small(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("helm", "root", v(0, 0, 0));
      GateS3Bodies.lathe(s, new double[][]{{4.6, 0}, {5.6, 3}, {5.6, 6}, {4.6, 9}, {2.6, 11}, {.3, 11.8}}, 10, .8, COPPERG);
      s.disc(v(0, .8, 0), v(0, 1, 0), 6, 1.4, 8, Sculpt.OLDBRASS);
      s.disc(v(0, 5.8, 5), v(0, 0, 1), 3.4, 1.4, 8, Sculpt.BRASS);
      s.box(-.25, 3, 6.6, .25, 8.8, 7.1, Sculpt.OLDBRASS);
      s.box(-2.8, 5.6, 6.6, 2.8, 6.1, 7.1, Sculpt.OLDBRASS);
      s.bone("light", "helm", v(0, 5.8, 5));
      s.disc(v(0, 5.8, 5.9), v(0, 0, 1), 2.6, .5, 8, LUREL);
      s.bone("soul", "root", v(0, 6, 0));
      s.box(-1, 5, -1, 1, 7, 1, LUREL);
      s.at(0, 0, 0, 0, 1);
      s.bone("coral", "helm", v(0, 0, 0));
      s.limb(v(-4, 7, -3), v(-6, 13, -4), 1, CORALP);
      s.limb(v(-6, 13, -4), v(-4.6, 15, -5), .7, CORALP);
      s.limb(v(-3, 9, -3.4), v(-2.6, 14, -5.4), .8, CORALO);
   }

   /** A warning on the ground, one block by one block, drawn out by the art; it fills from its near end. */
   private static void lane(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("fill", "root", v(0, 0, 0));
      s.box(-.46, 0, 0, .46, .035, 1, WARNL);
      s.bone("left", "root", v(-.5, 0, 0));
      s.box(-.54, 0, 0, -.46, .07, 1, WARN);
      s.bone("right", "root", v(.5, 0, 0));
      s.box(.46, 0, 0, .54, .07, 1, WARN);
      s.bone("end", "root", v(0, 0, 1));
      s.box(-.5, 0, .9, .5, .08, 1, WARN);
      for (int i = 0; i < 4; i++) {
         s.bone("dart" + i, "root", v(0, 0, 0));
         s.bar(v(-.32, .06, -.3), v(0, .06, .1), v(0, 1, 0), .06, .14, WARN);
         s.bar(v(.32, .06, -.3), v(0, .06, .1), v(0, 1, 0), .06, .14, WARN);
      }
   }

   /** A called fish, or what a gunport throws: it waits in the wall, then goes along its lane. */
   private static void needle(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("fish", "root", v(0, 16, 0));
      s.at(0, 8 / 16.0, 0, 0, 1);
      GateS3Bodies.stitch(s, "fish", "n");
      s.at(0, 0, 0, 0, 1);
      s.bone("ball", "root", v(0, 16, 0));
      s.disc(v(0, 16, 0), v(0, 1, 0), 7, 8, 7, Sculpt.IRON);
      s.disc(v(0, 16, 0), v(0, 1, 0), 5, 13, 6, Sculpt.IRON);
      s.box(-2, 13, -28, 2, 17, -6, FOAM);
      s.box(-1, 17, -40, 3, 20, -14, FOAM);
   }

   private static void wave(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("wave", "root", v(0, 0, 0));
      for (int i = 0; i < 17; i++) {
         double x = -34 + i * 4, d = 1.1 * Math.sin(i * 1.1);
         for (int j = 0; j < 4; j++) {
            double out = d - 3.4 + j * j * .42;
            s.box(x, j * 1.2 - .2, out - 3.4 + j * .5, x + 4.03, j * 1.2 + 1.03, out + .7, j == 3 || Sculpt.hash(i, j, 45) > .72 ? SEAL : j == 0 ? SEA3 : SEA2);
         }
         s.box(x, 4.4, d - .4, x + 4.03, 5.3 + .5 * Sculpt.hash(i, 5, 45), d + 1.5, FOAM);
         s.box(x + .4, 3.5 - .7 * Sculpt.hash(i, 6, 45), d + 1, x + 3.4, 4.7, d + 1.9, FOAMS);
         s.box(x, -.1, d - 2.6, x + 4.03, .5, d + .4 + Sculpt.hash(i, 7, 45), FOAM);
      }
   }

   /** The sea round one hunter while it lifts them: a tube of clear water, 66 high, with what swims past. */
   private static void veil(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("tube", "root", v(0, 0, 0));
      int sides = 10;
      for (int j = 0; j < 24; j++) {
         for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2 * (i + (j & 1) * .5) / sides, y = j * 2.75, r = 2.6 + .5 * Sculpt.hash(i, j, 47), c = Math.cos(a), q = Math.sin(a);
            s.bar(v(c * r, y, q * r), v(c * r, y + 2.76, q * r), v(-q, 0, c), 1.95, .5, Sculpt.hash(i, j, 48) > .8 - j * .02 ? SEAL : j < 7 ? SEA3 : j < 15 ? SEA2 : SEA);
         }
      }
      for (int i = 0; i < 5; i++) {
         s.bone("swarm" + i, "root", v(0, 8 + i * 12, 0));
         for (int k = 0; k < 7; k++) {
            double a = k * .5 + i * 2, r = 1.7 + .3 * Sculpt.hash(i, k, 49), y = 8 + i * 12 + 2 * Sculpt.hash(k, i, 49);
            s.bar(v(Math.cos(a) * r, y, Math.sin(a) * r), v(Math.cos(a + .28) * r, y + .06, Math.sin(a + .28) * r), v(0, 1, 0), .22, .1, k % 3 == 0 ? BIOL : SHADOW);
         }
      }
      // the whale, close by: its flank goes past in the clear water, and its eye
      s.bone("whale", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = -1.1 + i * .27, high = 2.6 * Math.sin(Math.PI * (i + 1.2) / 11);
         s.bar(v(Math.cos(a) * 2.25, -high, Math.sin(a) * 2.25), v(Math.cos(a) * 2.25, high * .8, Math.sin(a) * 2.25), v(-Math.sin(a), 0, Math.cos(a)), .66, .3, SHADOW);
      }
      s.disc(v(Math.cos(.62) * 2.04, .5, Math.sin(.62) * 2.04), v(Math.cos(.62), 0, Math.sin(.62)), .17, .12, 6, BIOL);
      s.bone("gold", "root", v(0, 0, 0));
      s.disc(v(1.9, 0, -.6), v(0, 1, 0), .32, .5, 6, LUREL);
      s.disc(v(1.9, .32, -.6), v(0, 1, 0), .38, .12, 6, COPPERG);
      s.bone("gold2", "root", v(0, 0, 0));
      s.disc(v(1.5, -.7, -1.1), v(0, 1, 0), .16, .26, 5, LUREL);
      s.bone("foam", "root", v(0, 66, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6;
         s.bar(v(Math.cos(a) * 2.4, 64.6, Math.sin(a) * 2.4), v(Math.cos(a) * 2.2, 66.4 + Sculpt.hash(i, 1, 50), Math.sin(a) * 2.2), v(-Math.sin(a), 0, Math.cos(a)), 1.4, .7, FOAM);
      }
   }

   /** His net, thrown: spread, falling, lying. */
   private static void net(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("net", "root", v(0, 0, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, b = Math.PI * 2 * (i + 1) / 12;
         double[] mid = v(Math.cos(a) * 1.7, .5, Math.sin(a) * 1.7), out = v(Math.cos(a) * 3.4, .1, Math.sin(a) * 3.4);
         s.limb(v(0, .8, 0), mid, .11, KELP);
         s.limb(mid, out, .11, KELP);
         for (int k = 1; k <= 4; k++) {
            double r = k * .84, y = .8 - .2 * k + (k == 4 ? .1 : 0);
            s.limb(v(Math.cos(a) * r, y, Math.sin(a) * r), v(Math.cos(b) * r, y, Math.sin(b) * r), .1, KELP);
         }
         s.disc(out, v(0, 1, 0), .17, .22, 4, Sculpt.IRON);
      }
   }
}
