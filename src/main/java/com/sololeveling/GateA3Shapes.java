package com.sololeveling;

import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

/** The carved things of gate a3, after the approved concept (tools/GateConcept.java, scene 7). Creatures in sixteenths, facing south; the hall in blocks. */
final class GateA3Shapes {
   static final Sculpt.Mat DUNE = Sculpt.mat(Sculpt.ROCK, .1, .05, 0xe2cb98, 0xdac28c, 0xead6a8), SUNSTONE = Sculpt.mat(Sculpt.BRICK, 0, .1, 0xd9bd8c, 0xcbae7c, 0xe6cc9e),
      STONE = Sculpt.mat(Sculpt.ROCK, 0, .1, 0xd9bd8c, 0xcfb482, 0xe2c898), BRONZE = Sculpt.mat(Sculpt.METAL, 0, .9, 0xb07a38, 0x9c6a2e, 0xc48c46), OLD = Sculpt.mat(Sculpt.METAL, 0, .5, 0x86602e, 0x775427, 0x946c38),
      GOLDM = Sculpt.mat(Sculpt.METAL, .1, 1, 0xf0c050, 0xe0ae40, 0xffd46a), STEELP = Sculpt.mat(Sculpt.METAL, .1, 1, 0xd8dce2, 0xc6ccd4, 0xe8ecf0), INK = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x1d1a1c, 0x181517, 0x242022),
      SAIL = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x7488a0, 0x687b92, 0x8094ac), LINENG = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0xc9bda4, 0xbcb097, 0xd6cab2),
      GLASSW = Sculpt.mat(Sculpt.GLOW, .75, 0, 0xcfe4ea), GLASSR = Sculpt.mat(Sculpt.GLOW, .75, 0, 0xe06a50), FALLS = Sculpt.mat(Sculpt.GLOW, 1.5, 0, 0xffdc98), FALLP = Sculpt.mat(Sculpt.GLOW, 1.5, 0, 0xfff0c0),
      FALLR = Sculpt.mat(Sculpt.GLOW, 1.5, 0, 0xff9a60), SHADE = Sculpt.mat(Sculpt.GLOW, .6, 0, 0x26304a), RIM = Sculpt.mat(Sculpt.GLOW, .8, 0, 0x8fa0c8), EMBER = Sculpt.mat(Sculpt.GLOW, 1.5, 0, 0xff7a1e), DARKR = Sculpt.mat(Sculpt.GLOW, .6, 0, 0x6a4a20),
      VEIL = Sculpt.mat(Sculpt.ROCK, .3, 0, 0xdcc08a, 0xcfb27a, 0xe8d09c, 0xc4a66e), WOOD = Sculpt.mat(Sculpt.PLANK, 0, .1, 0x9a6b3c, 0x8a5e33, 0xa87846), EVEN = Sculpt.mat(Sculpt.GLOW, 1.5, 0, 0xffd890);
   private static final double[] UP = {0, 1, 0};

   private GateA3Shapes() {
   }

   static void shape(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "cover" -> cover(s);
         case "chute" -> chute(s);
         case "fall" -> fall(s);
         case "slip" -> slip(s);
         case "noon" -> {
            // the shadow of the neck, that goes once round when there is a time limit
            s.blocksAt(0, 0, 0, 0);
            s.bone("noon", "root", v(0, 0, 0));
            s.disc(v(0, .05, 0), UP, 5.2, .08, 12, SHADE);
            s.ring(v(0, .1, 0), UP, 5.4, .22, .08, 24, RIM, 0);
         }
         case "timer" -> timer(s);
         case "anchor" -> anchor(s);
         case "minutehand" -> flying(s);
         case "pillar" -> pillar(s);
         case "wedge" -> wedge(s);
         case "mask" -> mask(s);
         case "stick" -> stick(s);
         case "minute" -> minute(s);
         case "drift" -> drift(s);
         case "gnomon" -> gnomon(s);
         case "pendulum" -> pendulum(s);
         case "unwinder" -> unwinder(s);
         case "meridian" -> meridian(s);
         default -> {
         }
      }
   }

   /** A turned thing: its outline as {radius, height}, in so many panels. */
   private static void lathe(Sculpt s, double x, double z, double[][] p, int parts, double thick, Sculpt.Mat m) {
      for (int i = 0; i + 1 < p.length; i++) {
         for (int k = 0; k < parts; k++) {
            double a = Math.PI * 2 * k / parts, c = Math.cos(a), q = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]);
            s.bar(v(x + c * p[i][0], p[i][1], z + q * p[i][0]), v(x + c * p[i + 1][0], p[i + 1][1], z + q * p[i + 1][0]), v(-q, 0, c), 2 * Math.PI * r / parts * 1.04, thick, m);
         }
      }
   }

   // ================================================================ the hall

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      ribs(s);
      lines(s, "gl", GLASSW);
      lines(s, "gr", GLASSR);
      crack(s);
      desert(s);
      s.bone("clock", "root", v(34, 12, 2));
      clock(s, "", 34, 12, 2);
      s.bone("clocktwo", "root", v(34, 172, 2));
      clock(s, "two", 34, 172, 2);
      s.bone("struts", "root", v(0, 0, 0));
      for (int[] at : GateA3Glass.STRUTS) {
         double[] foot = v(at[0], 0, at[1]), head = v(at[0] - 7.5, 15 + (at[0] - 42) * .4, at[1] + 4);
         s.limb(foot, head, 1.1, BRONZE);
         s.limb(mix(foot, head, .4), mix(foot, head, .6), 1.6, OLD);
         s.disc(mix(foot, head, .72), v(.3, .8, .4), 1.3, .5, 6, GOLDM);
      }
      s.disc(v(41.5, 9.5, -5.6), v(.62, -.3, -.8), 3.4, 2.2, 8, OLD);
      s.disc(v(42.4, 9, -6.8), v(.62, -.3, -.8), 1.6, 3.4, 6, BRONZE);
      numerals(s);
      // the sand that is always falling and never less
      for (String red : new String[]{"", "r"}) {
         Sculpt.Mat m = red.isEmpty() ? FALLS : FALLR;
         s.bone("thread" + red, "root", v(0, 92, 0));
         lathe(s, 0, 0, new double[][]{{2.1, 22}, {1.5, 50}, {1.7, 92}}, 8, 1.2, m);
         s.bone("spread" + red, "root", v(0, 22.4, 0));
         lathe(s, 0, 0, new double[][]{{4.6, 22.4}, {2.0, 28}}, 10, .6, m);
         for (int k = 0; k < 3; k++) {
            // single grains running down it, a little apart from the stream
            s.bone("grain" + red + k, "root", v(0, 0, 0));
            for (int i = 0; i < 9; i++) {
               double a = i * 2.4 + k * 2.1, r = 2.1 + .8 * Sculpt.hash(i, k, 3), y = 27 + i * 7 + 3 * Sculpt.hash(i, k, 4);
               s.box(Math.cos(a) * r - .12, y, Math.sin(a) * r - .12, Math.cos(a) * r + .12, y + 1.6 + Sculpt.hash(i, k, 5), Math.sin(a) * r + .12, m == FALLS ? FALLP : FALLR);
            }
         }
      }
      // the sand in the upper bulb, against the glass: what hunters see from below
      for (int i = 0; i < 12; i++) {
         double y0 = 95 + i * 2.25, y1 = y0 + 2.35;
         s.bone("up" + i, "root", v(0, y0, 0));
         lathe(s, 0, 0, new double[][]{{Math.max(6, GateA3Glass.bulb(y0) - .5), y0}, {Math.max(6, GateA3Glass.bulb(y1) - .5), y1}}, 26, .9, DUNE);
         s.disc(v(0, y1 - .3, 0), UP, GateA3Glass.bulb(y1) - .8, .2, 10, DUNE);
      }
      s.bone("funnel", "root", v(0, 96, 0));
      lathe(s, 0, 0, new double[][]{{5.4, 94}, {6.4, 106}}, 14, .5, DUNE);
      lathe(s, 0, 0, new double[][]{{6.4, 105.6}, {6.7, 113}}, 14, .4, DUNE);
      shroud(s);
      // the gears of the Movement, let into its floor
      gear(s, "gear0", -6.4, -4.8, 6.4, BRONZE);
      gear(s, "gear1", 7.4, -1, 5.6, OLD);
      gear(s, "gear2", -.6, 9.2, 4.8, BRONZE);
      s.bone("wheel0", "root", v(16.6, -9.5, 0));
      s.gear(v(16.6, -9.5, 0), v(1, 0, 0), 3, OLD);
      s.bone("wheel1", "root", v(0, -9, -16.7));
      s.gear(v(0, -9, -16.7), v(0, 0, 1), 3.6, BRONZE);
      s.bone("last", "root", v(0, 0, 0));
      s.disc(v(0, .32, 0), UP, .3, .5, 4, FALLP);
      s.disc(v(0, .32, 0), v(1, 0, 0), .3, .44, 4, FALLS);
      s.bone("root", "", null);
      caps(s);
   }

   /** Bronze: every fifth rib and three hoops, and the fittings of the neck. */
   private static void ribs(Sculpt s) {
      s.bone("ribs", "root", v(0, 0, 0));
      for (int k = 0; k < 20; k += 5) {
         rib(s, k, 0, 30, 1.7, BRONZE, 1.0);
         double a = Math.PI * 2 * k / 20;
         for (int i = 0; i < 2; i++) {
            double y = i == 0 ? 1.2 : 182.8, r = GateA3Glass.bulb(y);
            if (k != 5 || i == 1) {
               s.disc(v(Math.cos(a) * r, y, Math.sin(a) * r), UP, 2.2, 2.4, 6, OLD);
            }
         }
      }
      for (double y : new double[]{33, 60, 124, 151}) {
         s.ring(v(0, y, 0), UP, GateA3Glass.bulb(y), 1.3, 1.3, 48, BRONZE, 0);
      }
      s.ring(v(0, 92, 0), UP, 10.4, 1.2, 1.6, 16, GOLDM, 0);
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * (k + .5) / 4;
         s.limb(v(Math.cos(a) * 9.4, 87.4, Math.sin(a) * 9.4), v(Math.cos(a) * 9.4, 96.6, Math.sin(a) * 9.4), .9, GOLDM);
      }
      // the crown and the foot
      s.ring(v(0, 184.4, 0), UP, 72, 2.4, 2.4, 40, BRONZE, 0);
   }

   private static void rib(Sculpt s, int k, int from, int to, double wide, Sculpt.Mat m, double out) {
      double a = Math.PI * 2 * k / 20;
      double[] last = null;
      for (int i = from; i <= to; i++) {
         double y = i * 184 / 30.0, r = GateA3Glass.bulb(y) + (wide > 1 ? out : 0);
         double[] p = v(Math.cos(a) * r, y, Math.sin(a) * r);
         if (last != null && !(p[2] > 40 && Math.abs(p[0]) < 9 && y < 22)) {
            s.limb(last, p, wide, m);
         }
         last = p;
      }
   }

   /** The glass itself: bright lines, in ten bands from the ground up so that they can go out one after the other. */
   private static void lines(Sculpt s, String name, Sculpt.Mat m) {
      for (int band = 0; band < 10; band++) {
         s.bone(name + band, "root", v(0, 92, 0));
         for (int k = 0; k < 20; k++) {
            if (k % 5 != 0) {
               rib(s, k, band * 3, band * 3 + 3, .22, m, 0);
            }
         }
         double y = 9 + band * 18.4, r = GateA3Glass.bulb(y);
         int parts = 48;
         for (int i = 0; i < parts; i++) {
            double a = Math.PI * 2 * i / parts, b = Math.PI * 2 * (i + 1) / parts;
            if (y < 22 && Math.sin((a + b) / 2) > 0 && Math.min(Math.abs(Math.cos(a) * r), Math.abs(Math.cos(b) * r)) < 8.5) {
               continue;
            }
            s.limb(v(Math.cos(a) * r, y, Math.sin(a) * r), v(Math.cos(b) * r, y, Math.sin(b) * r), .2, m);
         }
         // scratches of light on the panes, a few to each band
         for (int i = 0; i < 7; i++) {
            double a = 6.283 * Sculpt.hash(band, i, 1), y0 = band * 18.4 + 14 * Sculpt.hash(band, i, 2), y1 = y0 + 3 + 5 * Sculpt.hash(band, i, 3);
            if (Math.sin(a) > .85 && y0 < 24) {
               continue;
            }
            double b = a + .02, r0 = GateA3Glass.bulb(y0), r1 = GateA3Glass.bulb(y1);
            s.limb(v(Math.cos(a) * r0, y0, Math.sin(a) * r0), v(Math.cos(b) * r1, y1, Math.sin(b) * r1), .09, m);
         }
      }
   }

   /** The hole the hunters come in by: broken glass as thick as an arm. */
   private static void crack(Sculpt s) {
      s.bone("crack", "root", v(0, 0, 0));
      double[][] edge = {{-7.6, 6}, {-8.2, 9}, {-6.9, 11.4}, {-7.8, 14.2}, {-5.6, 16.4}, {-6.1, 18.8}, {-3.2, 18.4}, {-1.4, 21.2}, {.8, 19}, {3.4, 21.6}, {4.2, 18.6}, {6.6, 18.2}, {6.2, 15}, {8, 12.6}, {7, 10}, {8.1, 6}};
      for (int i = 0; i < edge.length; i++) {
         double[] p = edge[i];
         double z = Math.sqrt(72.0 * 72 - p[0] * p[0]);
         if (i + 1 < edge.length) {
            double[] q = edge[i + 1];
            s.limb(v(p[0], p[1], z), v(q[0], q[1], Math.sqrt(72.0 * 72 - q[0] * q[0])), .5, GLASSW);
         }
         // cracks that run on into the pane
         double a = Math.atan2(p[1] - 11, p[0]), l = 3 + 7 * Sculpt.hash(i, 3, 8);
         double[] far = v(p[0] + Math.cos(a) * l, Math.max(4, p[1] + Math.sin(a) * l), 0);
         far[2] = Math.sqrt(72.0 * 72 - far[0] * far[0]);
         double[] mid = mix(v(p[0], p[1], z), far, .55);
         mid[1] += 1.2 * (Sculpt.hash(i, 4, 8) - .5);
         s.limb(v(p[0], p[1], z), mid, .16, GLASSW);
         s.limb(mid, far, .09, GLASSW);
      }
   }

   private static double dunes(double x, double z) {
      double r = Math.hypot(x, z), far = Math.clamp((r - 84) / 60, 0.0, 1.0);
      return -10 + far * (11 + 13 * GateA3Glass.noise(x, z, 60, 8) + 5 * GateA3Glass.noise(x, z, 22, 9));
   }

   private static void tile(Sculpt s, double x, double z, double wide) {
      double mx = x + wide / 2, mz = z + wide / 2, r = Math.hypot(mx, mz);
      if (r - wide * .72 > 330 || r + wide * .72 < 82) {
         return;
      }
      double step = r < 130 ? 8 : 16;
      if (wide > step) {
         for (int i = 0; i < 4; i++) {
            tile(s, x + i % 2 * wide / 2, z + i / 2 * wide / 2, wide / 2);
         }
         return;
      }
      double y = dunes(mx, mz);
      s.part(x, y - 12, z, x + wide, y, z + wide, DUNE);
   }

   /** The world outside: dunes to every side, stepped pyramids to the north. It rolls over as one. */
   private static void desert(Sculpt s) {
      s.bone("desert", "root", v(0, 92, 0));
      for (int x = -352; x < 352; x += 64) {
         for (int z = -352; z < 352; z += 64) {
            tile(s, x, z, 64);
         }
      }
      double[][] all = {{-190, -238, 1}, {-104, -272, .8}, {-14, -250, 1.15}, {78, -282, .85}, {160, -230, 1.05}, {268, 60, .8}, {-262, 90, .9}, {90, 276, .7}};
      for (double[] at : all) {
         for (int k = 0; k < 12; k++) {
            double half = (26 - k * 2.1) * at[2], y = k * 4.4 * at[2] - 6;
            s.part(at[0] - half, y, at[1] - half, at[0] + half, y + 4.9 * at[2], at[1] + half, STONE);
         }
         s.part(at[0] - 2, 52 * at[2] - 6, at[1] - 2, at[0] + 2, 56 * at[2] - 6, at[1] + 2, GOLDM);
      }
   }

   /** A clock face 34 across, upright and looking south; the art leans it. Its hands are bones of their own. */
   private static void clock(Sculpt s, String mark, double x, double y, double z) {
      double[] n = v(0, 0, 1);
      s.disc(v(x, y, z), n, 17, 2.6, 16, SUNSTONE);
      s.disc(v(x, y, z + .8), n, 11.4, 1.6, 12, STONE);
      s.ring(v(x, y, z + 1), n, 16.2, 1.5, 1.8, 36, BRONZE, 0);
      s.ring(v(x, y, z + 1.4), n, 11.6, .4, .8, 30, GOLDM, 0);
      s.ring(v(x, y, z + 1.6), n, 4, .4, .7, 16, BRONZE, 0);
      s.ring(v(x, y, z - 1), n, 16.4, 1.2, 1.4, 30, OLD, 0);
      for (int k = 0; k < 6; k++) {
         double a = Math.PI * k / 6;
         s.bar(v(x - Math.cos(a) * 15.6, y - Math.sin(a) * 15.6, z - 1.6), v(x + Math.cos(a) * 15.6, y + Math.sin(a) * 15.6, z - 1.6), n, .9, .7, OLD);
      }
      for (int i = 0; i < 60; i++) {
         double a = Math.PI * i / 30, r = 15;
         if (i % 5 != 0) {
            s.box(x + Math.sin(a) * r - .13, y + Math.cos(a) * r - .13, z + 1.2, x + Math.sin(a) * r + .13, y + Math.cos(a) * r + .13, z + 1.55, OLD);
         }
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6;
         roman(s, i == 0 ? 12 : i, v(x + Math.sin(a) * 13.3, y + Math.cos(a) * 13.3, z + 1.5), v(Math.cos(a), -Math.sin(a), 0), v(Math.sin(a), Math.cos(a), 0), n, 2.5, .34, GOLDM);
      }
      s.bone("minh" + mark, "clock" + mark, v(x, y, z + 2.2));
      s.bar(v(x, y - 3, z + 2.3), v(x, y + 9, z + 2.3), n, .8, .35, BRONZE);
      s.disc(v(x, y + 8.6, z + 2.3), n, 1.1, .4, 6, BRONZE);
      s.bar(v(x, y + 9, z + 2.3), v(x, y + 13.4, z + 2.3), n, .5, .35, GOLDM);
      s.bone("hourh" + mark, "clock" + mark, v(x, y, z + 1.8));
      s.bar(v(x, y - 2.4, z + 1.9), v(x, y + 5.6, z + 1.9), n, 1.3, .35, BRONZE);
      s.disc(v(x, y + 5.6, z + 1.9), n, 1.5, .4, 6, OLD);
      s.bar(v(x, y + 5.6, z + 1.9), v(x, y + 8.4, z + 1.9), n, .9, .35, GOLDM);
      s.disc(v(x, y, z + 2.2), n, 1.2, 1.1, 8, GOLDM);
   }

   /** One numeral, its middle at a place, written along {@code right} and {@code up} on a face that looks to {@code n}. */
   /** A stroke that lies on a face looking {@code n}: broad along the face, thin away from it. */
   private static void flat(Sculpt s, double[] a, double[] b, double[] n, double wide, double thick, Sculpt.Mat m) {
      s.bar(a, b, Sculpt.cross(n, Sculpt.sub(b, a)), wide, thick, m);
   }

   private static void roman(Sculpt s, int number, double[] at, double[] right, double[] up, double[] n, double high, double thick, Sculpt.Mat m) {
      String text = new String[]{"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"}[number];
      double wide = 0;
      for (char c : text.toCharArray()) {
         wide += c == 'I' ? .3 : .62;
      }
      double x = -wide / 2;
      for (char c : text.toCharArray()) {
         double w = c == 'I' ? .3 : .62, mid = x + w / 2, k = c == 'I' ? 0 : .2;
         double[] a = on(at, right, up, mid * high, -.5 * high), b = on(at, right, up, mid * high, .5 * high);
         if (c == 'I') {
            flat(s, a, b, n, thick, .12, m);
         } else if (c == 'V') {
            flat(s, a, on(at, right, up, (mid - k) * high, .5 * high), n, thick, .12, m);
            flat(s, a, on(at, right, up, (mid + k) * high, .5 * high), n, thick * .7, .12, m);
         } else {
            flat(s, on(at, right, up, (mid + k) * high, -.5 * high), on(at, right, up, (mid - k) * high, .5 * high), n, thick, .12, m);
            flat(s, on(at, right, up, (mid - k) * high, -.5 * high), on(at, right, up, (mid + k) * high, .5 * high), n, thick * .7, .14, m);
         }
         x += w;
      }
      for (int side = -1; side <= 1; side += 2) {
         flat(s, on(at, right, up, -wide * .5 * high, side * .52 * high), on(at, right, up, wide * .5 * high, side * .52 * high), n, thick * .55, .12, m);
      }
   }

   private static double[] on(double[] at, double[] right, double[] up, double u, double w) {
      return v(at[0] + right[0] * u + up[0] * w, at[1] + right[1] * u + up[1] * w, at[2] + right[2] * u + up[2] * w);
   }

   /** The twelve hours of the Great Dial, let into its floor; each a bone, so that they can light up one by one at the end. */
   private static void numerals(Sculpt s) {
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * (i % 12) / 6;
         double[] out = v(Math.sin(a), 0, -Math.cos(a)), right = v(Math.cos(a), 0, Math.sin(a));
         s.bone((i < 12 ? "num" : "lit") + i % 12, "root", v(0, 0, 0));
         roman(s, i % 12 == 0 ? 12 : i % 12, v(out[0] * 32, .03, out[2] * 32), right, out, UP, 5.4, .8, i < 12 ? GOLDM : EVEN);
      }
   }

   private static void gear(Sculpt s, String name, double x, double z, double r, Sculpt.Mat m) {
      s.bone(name, "root", v(x, -14, z));
      s.disc(v(x, -13.93, z), UP, r, .24, 12, m);
      s.ring(v(x, -13.86, z), UP, r * .74, .5, .3, 20, GOLDM, 0);
      s.disc(v(x, -13.8, z), UP, r * .2, .5, 6, GOLDM);
      int teeth = (int)(r * 3);
      for (int i = 0; i < teeth; i++) {
         double a = Math.PI * 2 * i / teeth, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(x + c * r * .96, -13.93, z + q * r * .96), v(x + c * (r + .8), -13.93, z + q * (r + .8)), UP, .8, .22, m);
      }
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5;
         s.bar(v(x, -13.8, z), v(x + Math.cos(a) * r * .72, -13.8, z + Math.sin(a) * r * .72), UP, .5, .24, OLD);
      }
   }

   /** Two walls of sand that turn round the hunter's own eyes while the glass goes over: nothing can be seen through them. */
   private static void shroud(Sculpt s) {
      for (int i = 0; i < 10; i++) {
         s.bone("sh" + i, "root", v(0, 0, 0));
         double y = -5 + i;
         for (int ring = 0; ring < 2; ring++) {
            double r = ring == 0 ? 2.6 : 3.3;
            int parts = 12;
            for (int k = 0; k < parts; k++) {
               double a = Math.PI * 2 * (k + ring * .5 + i * .27) / parts, w = 2 * r * Math.tan(Math.PI / parts) * 1.12;
               double[] c = v(Math.cos(a) * r, 0, Math.sin(a) * r);
               s.bar(v(c[0], y - .06, c[2]), v(c[0], y + 1.08, c[2]), v(-Math.sin(a), 0, Math.cos(a)), w, .3 + .1 * Sculpt.hash(i, k, ring), VEIL);
               if ((k + i) % 3 == 0 && ring == 0) {
                  s.box(c[0] * .93 - .1, y + .2, c[2] * .93 - .1, c[0] * .93 + .1, y + .9, c[2] * .93 + .1, FALLS);
               }
            }
         }
      }
      s.bone("shlid", "root", v(0, 5, 0));
      s.disc(v(0, 5, 0), UP, 3.7, .3, 7, VEIL);
      s.bone("shfloor", "root", v(0, -5, 0));
      s.disc(v(0, -5, 0), UP, 3.7, .3, 7, VEIL);
   }

   /** Rings of gold round the Colonnade's bronze caps, and dust of the ages on the court's posts. */
   private static void caps(Sculpt s) {
      s.bone("caps", "root", v(0, 0, 0));
      for (int[] at : GateA3Glass.HANGING) {
         s.ring(v(at[0] + .5, 184 - at[2] + 1.1, at[1] + .5), UP, 1.75, .3, .3, 8, GOLDM, 0);
      }
   }

   // ================================================================ things

   private static void cover(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("cover", "root", v(0, 0, 0));
      s.disc(v(0, .2, 0), UP, 22.2, .5, 18, DUNE);
      for (int i = 0; i < 60; i++) {
         double a = i * 2.4, r = 2 + 19 * Math.sqrt((i + .5) / 60);
         double[] p = v(Math.cos(a) * r, .47, Math.sin(a) * r);
         s.bar(v(p[0] - Math.sin(a + .5) * 1.6, .47, p[2] + Math.cos(a + .5) * 1.6), v(p[0] + Math.sin(a + .5) * 1.6, .47, p[2] - Math.cos(a + .5) * 1.6), UP, .5, .14, DUNE);
      }
   }

   /** Sand running down a chute: two sheets of streaks that follow one another southward. */
   private static void chute(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      double[] top = v(0, 3.4, -8), foot = v(0, -3.2, 9);
      s.bone("bed", "root", v(0, 0, 0));
      s.bar(top, foot, v(1, 0, 0), 6, .5, DUNE);
      for (int k = 0; k < 2; k++) {
         s.bone("run" + k, "root", v(0, 0, 0));
         for (int i = 0; i < 28; i++) {
            double t = (i + Sculpt.hash(i, k, 1)) / 28, x = -2.8 + 5.6 * Sculpt.hash(i, k, 2);
            double[] a = mix(top, foot, t), b = mix(top, foot, Math.min(1, t + .09 + .06 * Sculpt.hash(i, k, 3)));
            a[0] = b[0] = x;
            a[1] += .32;
            b[1] += .32;
            s.bar(a, b, v(1, 0, 0), .22, .14, i % 3 == 0 ? FALLP : DUNE);
         }
      }
   }

   /** A stream of sand from the glass above to the ground: 90 high, its foot at the origin. */
   private static void fall(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("stream", "root", v(0, 90, 0));
      for (int i = 0; i < 9; i++) {
         lathe(s, 0, 0, new double[][]{{.42 + .1 * Sculpt.hash(i, 1, 1), i * 10}, {.42 + .1 * Sculpt.hash(i + 1, 1, 1), i * 10 + 10}}, 5, .42, i % 2 == 0 ? FALLS : DUNE);
      }
      s.bone("splash", "root", v(0, 0, 0));
      for (int k = 0; k < 10; k++) {
         double a = Math.PI * 2 * k / 10, r = 1.2 + .7 * Sculpt.hash(k, 1, 2);
         s.bar(v(Math.cos(a) * .4, .2, Math.sin(a) * .4), v(Math.cos(a) * r, .9 + Sculpt.hash(k, 2, 2), Math.sin(a) * r), v(-Math.sin(a), 0, Math.cos(a)), .3, .16, k % 2 == 0 ? FALLS : DUNE);
      }
   }

   /** A tongue of sand coming down the Steps: 6 wide, 14 long, running to the south from the origin. */
   private static void slip(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("slip", "root", v(0, 0, 0));
      for (int i = 0; i < 7; i++) {
         double w = 3.2 - Math.abs(i - 4) * .22, h = i < 6 ? 1.1 : .6;
         s.box(-w, -.4, i * 2, w, h - .3 * Sculpt.hash(i, 1, 1), i * 2 + 2.2, DUNE);
      }
      for (int i = 0; i < 30; i++) {
         double z = 14 * Sculpt.hash(i, 2, 1), x = -3 + 6 * Sculpt.hash(i, 3, 1);
         s.box(x - .3, .7, z, x + .3, 1.2 + .5 * Sculpt.hash(i, 4, 1), z + 1.4, i % 4 == 0 ? FALLP : DUNE);
      }
      s.disc(v(0, .3, 14), v(0, 0, 1), 1.4, 1.6, 6, DUNE);
   }

   private static void timer(Sculpt s) {
      // an egg-timer half a block high, standing; the art lays it on its side
      s.bone("timer", "root", v(0, 4, 0));
      s.disc(v(0, .6, 0), UP, 2.6, 1, 6, WOOD);
      s.disc(v(0, 7.6, 0), UP, 2.6, 1, 6, WOOD);
      for (int k = 0; k < 3; k++) {
         double a = Math.PI * 2 * k / 3;
         s.limb(v(Math.cos(a) * 2.1, 1, Math.sin(a) * 2.1), v(Math.cos(a) * 2.1, 7.2, Math.sin(a) * 2.1), .4, WOOD);
         s.limb(v(Math.cos(a) * 1.5, 1.2, Math.sin(a) * 1.5), v(Math.cos(a) * .3, 4.1, Math.sin(a) * .3), .22, GLASSW);
         s.limb(v(Math.cos(a) * 1.5, 7, Math.sin(a) * 1.5), v(Math.cos(a) * .3, 4.1, Math.sin(a) * .3), .22, GLASSW);
      }
      s.bone("sandup", "timer", v(0, 4.2, 0));
      s.disc(v(0, 5.6, 0), UP, .9, 1.8, 5, FALLS);
      s.bone("sandlow", "timer", v(0, 1.1, 0));
      s.disc(v(0, 1.8, 0), UP, 1.2, 1.4, 5, FALLS);
      s.bone("sandrun", "timer", v(0, 4, 0));
      s.box(-.12, 1.4, -.12, .12, 4.8, .12, FALLP);
      for (int i = 0; i < 6; i++) {
         s.bone("hang" + i, "root", v(0, 0, 0));
         double x = -5 + 10 * Sculpt.hash(i, 1, 4), z = -4 + 8 * Sculpt.hash(i, 2, 4), y = 8 + 8 * Sculpt.hash(i, 3, 4);
         s.box(x - .2, y, z - .2, x + .2, y + .4, z + .2, FALLP);
      }
   }

   /** What a hold is about: an hourglass twice a hunter's height. Its sand sinks as it is worn down. */
   private static void anchor(Sculpt s) {
      for (int e = 0; e < 2; e++) {
         double y = e == 0 ? 2 : 52, d = e == 0 ? 1 : -1;
         s.disc(v(0, y, 0), UP, 15, 4, 8, BRONZE);
         s.disc(v(0, y + d * 3, 0), UP, 13, 3, 8, SUNSTONE);
         s.ring(v(0, y, 0), UP, 15.4, 1.2, 2, 16, GOLDM, 0);
      }
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * (k + .5) / 2;
         s.limb(v(Math.cos(a) * 12.6, 4, Math.sin(a) * 12.6), v(Math.cos(a) * 12.6, 50, Math.sin(a) * 12.6), 2, BRONZE);
         for (double y : new double[]{12, 27, 42}) {
            s.disc(v(Math.cos(a) * 12.6, y, Math.sin(a) * 12.6), UP, 1.9, 1.6, 5, GOLDM);
         }
      }
      for (int k = 0; k < 10; k++) {
         double a = Math.PI * k / 5, c = Math.cos(a), q = Math.sin(a);
         double[][] p = {{9, 6}, {10, 14}, {7, 22}, {1.4, 27}, {7, 32}, {10, 40}, {9, 48}};
         for (int i = 0; i + 1 < p.length; i++) {
            s.limb(v(c * p[i][0], p[i][1], q * p[i][0]), v(c * p[i + 1][0], p[i + 1][1], q * p[i + 1][0]), .5, GLASSW);
         }
      }
      s.bone("sandup", "root", v(0, 28, 0));
      lathe(s, 0, 0, new double[][]{{.8, 28}, {6.2, 32}, {8.6, 38}}, 10, 1, FALLS);
      s.disc(v(0, 38, 0), UP, 8.4, 1, 6, FALLS);
      s.bone("sandlow", "root", v(0, 6, 0));
      lathe(s, 0, 0, new double[][]{{8.4, 6}, {5.4, 11}, {1, 15}}, 10, 1, FALLS);
      s.bone("sandrun", "root", v(0, 27, 0));
      s.limb(v(0, 8, 0), v(0, 30, 0), 1, FALLP);
   }

   /** The minute hand by itself, flying or standing in the ground: it points south, its middle at the origin. */
   private static void flying(Sculpt s) {
      s.bone("hand", "root", v(0, 0, 0));
      s.limb(v(0, 0, -44), v(0, 0, 4), 2.4, INK);
      s.disc(v(0, 0, 0), UP, 5.2, 1.6, 7, GOLDM);
      s.ring(v(0, 0, 0), UP, 7, 1, 1.2, 14, BRONZE, 0);
      s.shard(v(0, 0, 4), v(0, 0, 48), 7.8, GOLDM);
      s.disc(v(0, 0, -44), v(0, 0, 1), 2, 3, 6, BRONZE);
      s.bar(v(0, 1.2, 8), v(0, .6, 34), v(1, 0, 0), 1, .8, FALLS);
      for (int side = -1; side <= 1; side += 2) {
         s.shard(v(side * 3, 0, 8), v(side * 8, 0, 18), 2, GOLDM);
      }
   }

   /** One of the pillars overhead, falling: its broken end down. */
   private static void pillar(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("pillar", "root", v(0, 5, 0));
      for (int i = 0; i < 5; i++) {
         s.box(-1, i * 2, -1, 1, i * 2 + 1.94, 1, i % 2 == 0 ? SUNSTONE : STONE);
      }
      s.box(-1.7, -.6, -1.7, 1.7, .6, 1.7, BRONZE);
      s.ring(v(0, -.1, 0), UP, 1.9, .4, .5, 8, GOLDM, 0);
      s.shard(v(.3, 9.4, .2), v(.8, 12, .5), 1.2, STONE);
      s.shard(v(-.5, 9.4, -.4), v(-.9, 11, -.2), .9, STONE);
   }

   /** One of the Last Hour's twelve wedges, north of the origin: its edges first, its light when it is struck. */
   private static void wedge(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      double w = Math.toRadians(15);
      s.bone("edge", "root", v(0, 0, 0));
      for (int side = -1; side <= 1; side += 2) {
         double x = Math.sin(w) * side, z = -Math.cos(w);
         s.bar(v(x * 4, .06, z * 4), v(x * 34, .06, z * 34), UP, .34, .1, FALLP);
         s.bar(v(x * 4 - side * .3, .04, z * 4), v(x * 34 - side * .5, .04, z * 34), UP, .7, .07, DARKR);
      }
      arc(s, 34, w, FALLP, .4);
      arc(s, 4, w, FALLP, .3);
      s.bone("creep", "root", v(0, 0, -4));
      arc(s, 5, w, EMBER, .5);
      for (int i = 0; i < 26; i++) {
         double a = (Sculpt.hash(i, 1, 9) * 2 - 1) * w * .9, r = 6 + 27 * Sculpt.hash(i, 2, 9);
         s.box(Math.sin(a) * r - .22, .03, -Math.cos(a) * r - .22, Math.sin(a) * r + .22, .12, -Math.cos(a) * r + .22, FALLP);
      }
      s.bone("blaze", "root", v(0, 0, 0));
      for (int i = 0; i < 15; i++) {
         double r = 5 + i * 2;
         for (int k = -1; k <= 1; k++) {
            double a = k * w * .62;
            double h = 1.4 + 2.6 * Sculpt.hash(i, k, 4);
            double x = Math.sin(a) * r, z = -Math.cos(a) * r;
            s.shard(v(x, 0, z), v(x + .5 * (Sculpt.hash(i, k, 5) - .5), h, z), .5 + r * .025, i % 3 == 0 ? FALLP : FALLS);
         }
      }
   }

   private static void arc(Sculpt s, double r, double w, Sculpt.Mat m, double wide) {
      int parts = Math.max(3, (int)(r / 4));
      for (int i = 0; i < parts; i++) {
         double a = -w + 2 * w * i / parts, b = -w + 2 * w * (i + 1) / parts;
         s.bar(v(Math.sin(a) * r, .06, -Math.cos(a) * r), v(Math.sin(b) * r, .06, -Math.cos(b) * r), UP, wide, .1, m);
      }
   }

   /** Meridian's mask alone, lying on its back and looking up. */
   private static void mask(SculptProps s) {
      s.at(0, 0, 0, 0, 1.3);
      s.bone("mask", "root", v(0, 3, 0));
      s.box(-5.6, 0, -6.5, 5.6, 5, 6.5, GOLDM);
      s.bar(v(0, 5.4, -6.5), v(0, 6.6, 7.5), v(1, 0, 0), 8, 1.4, GOLDM);
      s.box(-3.6, 5.6, -1.4, -1, 7.2, -.4, INK);
      s.box(1, 5.6, -1.4, 3.6, 7.2, -.4, INK);
      s.bar(v(0, 6.4, -2.5), v(0, 7.8, 3), v(1, 0, 0), 1.2, 1, GOLDM);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 5.6, .8, -6.5), v(k * 9.4, 2.6, 12), v(0, 1, 0), 5, 1.6, BRONZE);
      }
      s.disc(v(0, -.2, 1), UP, 15, .8, 9, DUNE);
   }

   /** Both hands of the clock standing in the floor, side by side at last. */
   private static void stick(SculptProps s) {
      s.at(0, 0, 0, 0, 1.3);
      for (int k = 0; k < 2; k++) {
         double x = k == 0 ? -10 : 10, l = k == 0 ? 62 : 44;
         s.bone(k == 0 ? "long" : "short", "root", v(x, 0, 0));
         s.shard(v(x, 26, 0), v(x, -10, 0), k == 0 ? 6 : 7.4, GOLDM);
         s.limb(v(x, 24, 0), v(x, l, 0), 1.8, INK);
         s.disc(v(x, 26, 0), v(0, 0, 1), 4, 1.2, 7, GOLDM);
         s.disc(v(x, l, 0), UP, 1.6, 2, 5, BRONZE);
      }
   }

   // ================================================================ creatures

   /** A pair of dividers walking on its points. */
   private static void minute(Sculpt s) {
      s.bone("body", "root", v(0, 22, 0));
      s.disc(v(0, 22, 0), v(0, 0, 1), 2.6, 3.4, 7, GOLDM);
      s.disc(v(0, 22, 0), v(0, 0, 1), 1.2, 4.4, 5, STEELP);
      s.limb(v(0, 23, 0), v(0, 25.4, 0), 1.4, BRONZE);
      s.bone("head", "body", v(0, 25, 0));
      s.ring(v(0, 28.4, 0), v(0, 0, 1), 3.2, 1, 1.4, 14, GOLDM, 0);
      s.disc(v(0, 25.4, 0), UP, 1.5, .9, 5, BRONZE);
      for (int side = -1; side <= 1; side += 2) {
         boolean steel = side > 0;
         s.bone(steel ? "legR" : "legL", "body", v(0, 22, 0));
         double[] hip = v(side * .8, 21.4, 0), knee = v(side * 4.4, 11, .3), point = v(side * 7, 0, 0);
         s.limb(hip, knee, 2.6, BRONZE);
         s.bar(v(side * 1.2, 19.4, 1.4), v(side * 3.8, 12.4, 1.6), v(1, 0, 0), .8, .5, GOLDM);
         s.disc(knee, v(0, 0, 1), 1.9, 2.8, 6, GOLDM);
         s.limb(knee, mix(knee, point, .5), 1.9, steel ? STEELP : BRONZE);
         s.shard(mix(knee, point, .42), point, 1.8, steel ? STEELP : OLD);
         for (int i = 0; i < 4; i++) {
            double[] at = mix(hip, knee, .2 + i * .2);
            s.box(at[0] - 1.6, at[1] - .15, -.4, at[0] + 1.6, at[1] + .15, 1.5, OLD);
         }
         if (steel) {
            s.bone("glint", "legR", point);
            s.shard(v(7, 2.2, 0), v(7, -.4, 0), 1, FALLP);
         }
      }
      // the bow it is opened with
      s.bone("bow", "body", v(0, 16, 0));
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * (1.2 + .6 * i / 7), b = Math.PI * (1.2 + .6 * (i + 1) / 7);
         s.limb(v(Math.cos(a) * 4.4, 19 + Math.sin(a) * 4.4, -.9), v(Math.cos(b) * 4.4, 19 + Math.sin(b) * 4.4, -.9), .6, OLD);
      }
   }

   /** A torn sail filled out by running sand, worn by nobody. */
   private static void drift(Sculpt s) {
      s.bone("body", "root", v(0, 20, 0));
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * k / 9, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 4.6, 30, q * 3.8), v(c * 6.8, 18, q * 6), v(-q, 0, c), 4.9, .8, k % 3 == 0 ? LINENG : SAIL);
      }
      s.disc(v(0, 30, 0), UP, 5.4, 2.4, 7, SAIL);
      s.disc(v(0, 20, 0), UP, 5.4, 12, 6, DUNE);
      s.limb(v(-5.6, 24, 4.6), v(5, 20.4, 6.2), .8, OLD);
      s.limb(v(5.8, 23.6, -4), v(-5.4, 19.8, -6), .8, OLD);
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * (k + .3) / 9, c = Math.cos(a), q = Math.sin(a), low = 3 + 7 * Sculpt.hash(k, 1, 6);
         s.bone("hem" + k, "body", v(c * 6.6, 19, q * 5.8));
         double[] mid = v(c * 7.6, 12, q * 6.8), end = v(c * (8.4 + Sculpt.hash(k, 2, 6)), low, q * 7.8);
         s.bar(v(c * 6.6, 19, q * 5.8), mid, v(-q, 0, c), 4.6, .7, k % 3 == 1 ? LINENG : SAIL);
         s.bar(mid, end, v(-q, 0, c), 3.4, .6, k % 3 == 1 ? LINENG : SAIL);
         s.bar(end, v(end[0] * 1.03, low - 2.4, end[2] * 1.03), v(-q, 0, c), 1.2, .5, SAIL);
      }
      s.bone("sand", "root", v(0, 0, 0));
      for (int k = 0; k < 12; k++) {
         double a = k * 2.4, r = 2 + 4 * Sculpt.hash(k, 3, 6);
         s.limb(v(Math.cos(a) * r * .8, 15, Math.sin(a) * r * .8), v(Math.cos(a) * r, .4, Math.sin(a) * r), 1 + Sculpt.hash(k, 4, 6), k % 4 == 0 ? FALLS : DUNE);
      }
      s.bone("heap", "root", v(0, 0, 0));
      s.disc(v(0, .7, 0), UP, 10, 1.4, 7, DUNE);
      s.disc(v(0, 1.8, 0), UP, 6.4, 1.6, 6, DUNE);
      s.bone("hood", "body", v(0, 30, 0));
      for (int k = 0; k < 7; k++) {
         double a = Math.PI * (-.28 - 1.44 * k / 6), c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 4.4, 29.6, q * 4.4 + .6), v(c * 3, 37, q * 3 - .4), v(-q, 0, c), 4, .8, k % 3 == 0 ? LINENG : SAIL);
      }
      s.bar(v(0, 38.2, -3.4), v(0, 36.8, 4), v(1, 0, 0), 5.6, 1, SAIL);
      s.bar(v(0, 38.6, -1), v(0, 41, -5), v(1, 0, 0), 2.4, 1, SAIL);
      s.box(-3, 30.4, -1.6, 3, 36.4, 1, INK);
      for (int side = -1; side <= 1; side += 2) {
         String arm = side < 0 ? "armL" : "armR";
         s.bone(arm, "body", v(side * 5, 28.4, 0));
         double[] sh = v(side * 5, 28.4, 0), el = v(side * 10, 21, 1.4), end = v(side * 11.6, 13, 5);
         s.limb(sh, el, 4, SAIL);
         s.limb(el, end, 4.8, SAIL);
         s.limb(mix(el, end, .5), mix(el, end, 1.04), 5.4, LINENG);
         s.limb(mix(el, end, .8), v(end[0], end[1] - 1.6, end[2] + .8), 3.4, DUNE);
         for (int i = 0; i < 3; i++) {
            s.bar(v(end[0] - side * (i - 1) * 1.8, end[1] + 1, end[2]), v(end[0] - side * (i - 1) * 2.2, end[1] - 4 - i, end[2] - 1), v(1, 0, 0), 1.5, .5, SAIL);
         }
         s.bone(arm + "run", arm, end);
         s.limb(end, v(end[0], .6, end[2] + 1), 1, FALLS);
      }
   }

   /** A sundial that gets up; its shadow is part of it. */
   private static void gnomon(Sculpt s) {
      s.bone("foot", "root", v(0, 0, 0));
      s.disc(v(0, 1.6, 0), UP, 8.4, 3.2, 8, STONE);
      s.disc(v(0, 4, 0), UP, 6.4, 2, 8, SUNSTONE);
      s.ring(v(0, 3.4, 0), UP, 7.8, .8, .9, 16, BRONZE, 0);
      s.bone("stem", "foot", v(0, 5, 0));
      s.disc(v(0, 13, 0), UP, 2.6, 17, 6, STONE);
      s.disc(v(0, 9, 0), UP, 3.6, 2, 7, BRONZE);
      s.disc(v(0, 21, 0), UP, 3.8, 1.8, 7, BRONZE);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * (k + .5) / 2;
         s.bar(v(Math.cos(a) * 3.4, 22, Math.sin(a) * 3.4), v(Math.cos(a) * 7.6, 27.6, Math.sin(a) * 7.6), v(-Math.sin(a), 0, Math.cos(a)), 1.6, .9, BRONZE);
      }
      s.bone("plate", "stem", v(0, 28, 0));
      s.disc(v(0, 28.4, 0), UP, 11.6, 2.2, 12, SUNSTONE);
      s.ring(v(0, 28.6, 0), UP, 11.8, 1.2, 3, 24, BRONZE, 0);
      s.ring(v(0, 29.8, 0), UP, 7.6, .5, .4, 18, GOLDM, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 8.4, 29.7, q * 8.4), v(c * 10.6, 29.7, q * 10.6), UP, i % 3 == 0 ? 1.1 : .5, .5, i % 3 == 0 ? GOLDM : OLD);
      }
      s.bone("fin", "plate", v(0, 29.4, -7));
      double[] base = v(0, 29.4, -7);
      for (int i = 0; i < 7; i++) {
         double z0 = -7 + i * 2.1, top = 53 - i * 3.5;
         s.box(-.6, 29.4, z0, .6, top, z0 + 2.2, GOLDM);
      }
      s.bar(v(0, 54.4, -7.6), v(0, 30, 8.4), v(1, 0, 0), 1.9, 1, GOLDM);
      s.bar(v(0, 29.6, -7.6), v(0, 54.6, -7.6), v(1, 0, 0), 1.9, 1.2, BRONZE);
      s.disc(v(0, 37, -3.4), v(1, 0, 0), 2.4, 1.8, 6, OLD);
      s.bone("lamp", "fin", base);
      s.disc(v(0, 37, -3.4), v(1, 0, 0), 1.4, 2.4, 5, FALLP);
      for (int k = 0; k < 3; k++) {
         String name = "shade" + k;
         s.bone(name, "root", v(0, 0, 0));
         double w = k == 0 ? 12.8 : 11.2, l = k == 0 ? 288 : 192;
         for (int i = 0; i < 6; i++) {
            s.box(-w * (1 - i * .03), .5, 14 + (l - 14) * i / 6, w * (1 - i * .03), 1.3, 14 + (l - 14) * (i + 1) / 6, SHADE);
         }
         s.bone(name + "rim", name, v(0, 0, 0));
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * w, 1, 14), v(side * w * .85, 1, l), UP, .9, 1, RIM);
         }
         s.bone(name + "blaze", name, v(0, 0, 0));
         for (int i = 0; i < 10; i++) {
            double z = 22 + (l - 30) * i / 10;
            s.shard(v((i % 2 == 0 ? 1 : -1) * w * .3, 0, z), v((i % 2 == 0 ? 1 : -1) * w * .3, 26 + 16 * Sculpt.hash(i, k, 8), z + 6), 5, FALLP);
         }
      }
      s.bone("spot", "root", v(0, 0, 0));
      s.disc(v(0, .7, 0), UP, 10, .7, 8, SHADE);
   }

   /** Four legs, a stone box with a window, and the great bob that never rests. */
   private static void pendulum(Sculpt s) {
      s.bone("body", "root", v(0, 84, 0));
      s.box(-13, 80, -11, 13, 97, 11, SUNSTONE);
      s.box(-14.6, 78, -12.6, 14.6, 81.4, 12.6, BRONZE);
      s.box(-14.6, 95.6, -12.6, 14.6, 98.6, 12.6, BRONZE);
      s.box(-10, 98, -8.4, 10, 101, 8.4, STONE);
      s.disc(v(0, 101.6, 0), UP, 6, 2, 7, GOLDM);
      s.shard(v(0, 102, 0), v(0, 110, 0), 3, GOLDM);
      for (int face = -1; face <= 1; face += 2) {
         s.disc(v(0, 88.6, face * 11), v(0, 0, 1), 6.6, 1.6, 9, INK);
         s.ring(v(0, 88.6, face * 11.8), v(0, 0, 1), 6.8, 1.3, 1.4, 20, GOLDM, 0);
         s.disc(v(0, 88.6, face * 11.6), v(0, 0, 1), 3, 1, 6, LAMPW);
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * i / 6;
            s.box(Math.cos(a) * 5.2 - .3, 88.6 + Math.sin(a) * 5.2 - .3, face * 12 - .3, Math.cos(a) * 5.2 + .3, 88.6 + Math.sin(a) * 5.2 + .3, face * 12 + .3, GOLDM);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         s.disc(v(side * 13.4, 88, 0), v(1, 0, 0), 4.6, 1.4, 7, BRONZE);
         s.disc(v(side * 14.2, 88, 0), v(1, 0, 0), 2, 2, 5, GOLDM);
         for (int c = -1; c <= 1; c += 2) {
            s.limb(v(side * 13.8, 79, c * 11.8), v(side * 13.8, 97, c * 11.8), 2.6, OLD);
         }
      }
      String[] names = {"legA", "legB", "legC", "legD"};
      for (int k = 0; k < 4; k++) {
         int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
         s.bone(names[k], "body", v(sx * 11, 79, sz * 9));
         double[] hip = v(sx * 11, 80, sz * 9), knee = v(sx * 21, 43, sz * 16), ankle = v(sx * 24, 7, sz * 20);
         s.disc(hip, v(0, 0, 1), 4.6, 5, 7, BRONZE);
         s.limb(hip, mix(hip, knee, .55), 5, BRONZE);
         s.limb(mix(hip, knee, .5), knee, 4, OLD);
         s.bone(names[k] + "low", names[k], knee);
         s.disc(knee, v(0, 0, 1), 4.2, 5.4, 7, GOLDM);
         s.limb(knee, ankle, 3.8, BRONZE);
         for (int i = 1; i < 4; i++) {
            s.disc(mix(knee, ankle, i * .25), UP, 2.9, 1.4, 5, OLD);
         }
         s.disc(v(ankle[0], 3, ankle[2]), UP, 6.4, 3, 7, STONE);
         s.disc(v(ankle[0], 5.6, ankle[2]), UP, 4.4, 3, 6, BRONZE);
         s.disc(v(ankle[0], .8, ankle[2]), UP, 7, 1.6, 7, BRONZE);
      }
      s.bone("rod", "body", v(0, 80, 0));
      s.limb(v(0, 80, 0), v(0, 24, 0), 1.6, STEELP);
      for (double y : new double[]{72, 50, 38}) {
         s.disc(v(0, y, 0), UP, 1.9, 1.6, 5, GOLDM);
      }
      s.bone("bob", "rod", v(0, 22, 0));
      s.disc(v(0, 19, 0), v(0, 0, 1), 11, 5, 12, GOLDM);
      s.disc(v(0, 19, 0), v(0, 0, 1), 8.6, 7, 10, GOLDM);
      s.ring(v(0, 19, 0), v(0, 0, 1), 11.2, 1.4, 6, 24, BRONZE, 0);
      s.disc(v(0, 19, 0), v(0, 0, 1), 3, 8.4, 6, BRONZE);
      s.shard(v(0, 9, 0), v(0, 3, 0), 3, BRONZE);
      s.bone("hot", "bob", v(0, 19, 0));
      s.ring(v(0, 19, 0), v(0, 0, 1), 12.2, .7, 2, 24, EMBER, 0);
   }

   private static final Sculpt.Mat LAMPW = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xffe0a0);

   /** A skirt, a mainspring for a body, a key in the back. */
   private static void unwinder(Sculpt s) {
      s.bone("skirt", "root", v(0, 30, 0));
      for (int k = 0; k < 11; k++) {
         double a = Math.PI * 2 * k / 11, c = Math.cos(a), q = Math.sin(a);
         double[] top = v(c * 4.4, 31, q * 4.4), mid = v(c * 7, 16, q * 7), end = v(c * 11, 1 + Sculpt.hash(k, 1, 3), q * 11);
         s.bone("fold" + k, "skirt", top);
         s.bar(top, mid, v(-q, 0, c), 4.4, 1, k % 4 == 0 ? LINENG : SAIL);
         s.bar(mid, end, v(-q, 0, c), 6.4, .9, k % 4 == 0 ? LINENG : SAIL);
         s.bar(v(end[0] * .97, 3, end[2] * .97), v(end[0] * 1.04, .5, end[2] * 1.04), v(-q, 0, c), 5.6, .6, OLD);
      }
      s.bone("waist", "skirt", v(0, 30, 0));
      s.disc(v(0, 31, 0), UP, 5.8, 3, 8, BRONZE);
      s.ring(v(0, 32.6, 0), UP, 5.6, .8, 1, 14, GOLDM, 0);
      s.bone("spring", "waist", v(0, 32, 0));
      int turns = 6, parts = 14;
      for (int t = 0; t < turns; t++) {
         s.bone("coil" + t, t == 0 ? "spring" : "coil" + (t - 1), v(0, 33 + t * 4, 0));
         double r = 6.4 - Math.abs(t - 2.4) * .5;
         for (int i = 0; i < parts; i++) {
            double a = Math.PI * 2 * i / parts, b = Math.PI * 2 * (i + 1) / parts, y0 = 33 + t * 4 + 4.0 * i / parts, y1 = 33 + t * 4 + 4.0 * (i + 1) / parts;
            s.bar(v(Math.cos(a) * r, y0, Math.sin(a) * r), v(Math.cos(b) * r, y1, Math.sin(b) * r), UP, 2, .8, i % 7 == 0 ? BRONZE : GOLDM);
         }
         s.limb(v(0, 33 + t * 4, 0), v(0, 37 + t * 4, 0), 1.4, OLD);
      }
      s.bone("chest", "coil5", v(0, 57, 0));
      s.disc(v(0, 58, 0), UP, 6.4, 2.4, 8, BRONZE);
      s.ring(v(0, 59.2, 0), UP, 6, .8, 1, 14, GOLDM, 0);
      s.bone("head", "chest", v(0, 59, 0));
      s.limb(v(0, 59, 0), v(0, 62, 0), 2, OLD);
      s.box(-2.2, 61, -2.4, 2.2, 71, 2.4, STONE);
      s.bar(v(0, 71, 2.2), v(0, 61.4, 3.4), v(1, 0, 0), 3, 1, STONE);
      s.box(-1.7, 66.6, 2.4, -.4, 67.2, 3.6, INK);
      s.box(.4, 66.6, 2.4, 1.7, 67.2, 3.6, INK);
      s.disc(v(0, 71.6, 0), UP, 3.2, 1.2, 6, BRONZE);
      s.bar(v(0, 72, -1), v(0, 60, -5.4), v(1, 0, 0), 4.6, .8, SAIL);
      s.bone("arm", "chest", v(5, 58, 0));
      s.limb(v(5, 58, 0), v(12, 48, 2), 2, BRONZE);
      s.disc(v(12, 48, 2), v(0, 0, 1), 1.8, 2.6, 6, GOLDM);
      s.bone("fore", "arm", v(12, 48, 2));
      s.limb(v(12, 48, 2), v(12.6, 40, 12), 1.7, OLD);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * 2 * i / 4;
         s.shard(v(12.6, 40, 12), v(12.6 + Math.cos(a) * 1.8, 38.4 + Math.sin(a) * 1.2, 17), .9, GOLDM);
      }
      s.bone("whip", "waist", v(-5, 34, 0));
      double[] last = v(-5, 34, 0);
      for (int i = 1; i <= 10; i++) {
         double a = i * .55;
         double[] p = v(-5 - i * 1.1 + Math.cos(a) * 1.6, 34 - i * 1.6, Math.sin(a) * 2.4 + i * .4);
         s.bar(last, p, UP, 1.5, .6, GOLDM);
         last = p;
      }
      s.bone("key", "chest", v(0, 50, -6));
      s.limb(v(0, 50, -5), v(0, 50, -13), 2.2, BRONZE);
      s.disc(v(0, 50, -8), v(0, 0, 1), 3, 1.6, 6, GOLDM);
      for (int side = -1; side <= 1; side += 2) {
         s.ring(v(side * 5.6, 50, -14), v(0, 0, 1), 4.6, 2, 2, 14, GOLDM, 0);
         s.limb(v(0, 50, -14), v(side * 3, 50, -14), 2.6, BRONZE);
      }
      s.bone("threadgold", "fore", v(12.6, 40, 12));
      s.limb(v(12.6, 39, 16), v(12.6, 34, 92), .6, FALLP);
   }

   /** Meridian, the Hourkeeper, as drawn. The art makes him 1.3 times this size. */
   private static void meridian(Sculpt s) {
      // no legs: a stream of sand
      for (int g = 0; g < 3; g++) {
         s.bone("stream" + g, "root", v(0, 38, 0));
         for (int i = g; i < 26; i += 3) {
            double a = i * 2.4, r = 4 + 9 * Sculpt.hash(i, 1, 1);
            double[] top = v(Math.cos(a) * 4, 38, Math.sin(a) * 3), end = v(Math.cos(a) * r, 6 * Sculpt.hash(i, 2, 1), Math.sin(a) * r), mid = mix(top, end, .5);
            mid[0] *= .82;
            mid[2] *= .82;
            double w = 1.5 + Sculpt.hash(i, 3, 1);
            s.limb(top, mid, w * 1.15, i % 3 == 0 ? FALLS : DUNE);
            s.limb(mid, end, w, i % 3 == 0 ? FALLS : DUNE);
         }
      }
      s.bone("heap", "root", v(0, 0, 0));
      s.disc(v(0, 1, 0), UP, 15, 2, 9, DUNE);
      s.disc(v(0, 3, 0), UP, 10, 2.4, 8, DUNE);
      s.disc(v(0, 5, 0), UP, 5.6, 2, 7, FALLS);
      s.bone("body", "root", v(0, 40, 0));
      s.disc(v(0, 40, 0), UP, 9, 4, 8, BRONZE);
      s.ring(v(0, 41.4, 0), UP, 9, 1, 1.4, 18, GOLDM, 0);
      for (int i = 0; i < 5; i++) {
         s.bar(v(-6 + i * 3, 39, 8), v(-7 + i * 3.4, 29 - 3 * Sculpt.hash(i, 1, 8), 8.6), v(1, 0, 0), 2.6, .9, i % 2 == 0 ? SAIL : LINENG);
      }
      s.box(-7, 41, -5, 7, 48, 5, STONE);
      s.box(-10, 47, -6.6, 10, 66, 6.6, STONE);
      s.box(-8.6, 48, -7.4, 8.6, 64, -6.2, SUNSTONE);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 10, 64, 7), v(0, 50, 8.4), UP, 3, 1.4, GOLDM);
         s.bar(v(side * 9, 58, 6.8), v(side * 2, 47, 7.4), UP, 1, .8, BRONZE);
      }
      // an hourglass where a heart would be
      s.box(-3.6, 51.6, 6.6, 3.6, 53, 10.6, BRONZE);
      s.box(-3.6, 62, 6.6, 3.6, 63.4, 10.6, BRONZE);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 3.2, 52.6, 9.8), v(side * 3.2, 62.4, 9.8), .7, GOLDM);
      }
      s.bone("heartlow", "body", v(0, 53, 8.6));
      s.limb(v(0, 53, 8.6), v(0, 57.4, 8.6), 4, FALLS);
      s.bone("heartup", "body", v(0, 62, 8.6));
      s.limb(v(0, 58, 8.6), v(0, 62, 8.6), 4, FALLS);
      s.bone("heartglass", "body", v(0, 57.5, 8.6));
      s.limb(v(0, 57, 8.6), v(0, 58, 8.6), 1.4, FALLP);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 2.2, 53, 10.7), v(side * .6, 57.5, 9.6), .4, GLASSW);
         s.limb(v(side * .6, 57.5, 9.6), v(side * 2.2, 62, 10.7), .4, GLASSW);
      }
      s.bone("heartrun", "body", v(0, 57.5, 8.6));
      for (int i = 0; i < 4; i++) {
         s.box(-.3, 53.4 + i * 2.2, 10.7, .3, 54.2 + i * 2.2, 11.2, FALLP);
      }
      for (int side = -1; side <= 1; side += 2) {
         String mark = side > 0 ? "M" : "H";
         s.bone("plates" + mark, "body", v(side * 9, 66, 0));
         for (int i = 0; i < 4; i++) {
            s.bar(v(side * 9, 67 - i * 1.4, 0), v(side * (20 - i * 1.6), 62 - i * 3.4, 0), v(0, 0, 1), 13 - i * 1.6, 2, i % 2 == 0 ? BRONZE : STONE);
            s.bar(v(side * (19 - i * 1.6), 62.6 - i * 3.4, 0), v(side * (20.6 - i * 1.6), 61.6 - i * 3.4, 0), v(0, 0, 1), 13.4 - i * 1.6, 2.4, GOLDM);
         }
         for (int i = 0; i < 5; i++) {
            s.bone("cloth" + mark + i, "body", v(side * (10 + i * 2), 62, -6));
            double[] top = v(side * (10 + i * 2), 62, -6), end = v(side * (14 + i * 4), 20 + 7 * Sculpt.hash(i, side, 6), -15 - i * 2), mid = mix(top, end, .5);
            mid[2] -= 2.4;
            s.bar(top, mid, v(1, 0, .4), 4.4, .8, i % 2 == 0 ? SAIL : LINENG);
            s.bar(mid, end, v(1, 0, .4), 4.2, .7, i % 2 == 0 ? SAIL : LINENG);
            s.bar(end, v(end[0] + side * .6, end[1] - 5 * Sculpt.hash(i, side, 7), end[2] - 1), v(1, 0, .4), 1.8, .6, i % 2 == 0 ? SAIL : LINENG);
         }
      }
      s.bone("head", "body", v(0, 67, 0));
      s.box(-3, 65, -3, 3, 70, 3, INK);
      s.box(-5.6, 69, -5, 5.6, 82, 4, GOLDM);
      s.bar(v(0, 82, 4.6), v(0, 68, 6), v(1, 0, 0), 8, 1.4, GOLDM);
      s.bar(v(0, 69.6, 5.4), v(0, 66, 7), v(1, 0, 0), 4.6, 1.6, GOLDM);
      s.box(-3.6, 75.4, 5.4, -1, 76.4, 6.8, INK);
      s.box(1, 75.4, 5.4, 3.6, 76.4, 6.8, INK);
      s.bar(v(0, 78, 6), v(0, 72.6, 7.6), v(1, 0, 0), 1.2, 1, GOLDM);
      s.box(-1.8, 71, 6, 1.8, 71.5, 7.1, INK);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 5.6, 82, 0), v(side * 9.4, 62, 3), v(0, 0, 1), 6, 1.6, BRONZE);
         for (int i = 0; i < 5; i++) {
            double[] at = mix(v(side * 5.6, 82, 0), v(side * 9.4, 62, 3), .15 + i * .18);
            s.box(at[0] - .9, at[1] - .4, at[2] - 3.3, at[0] + .9, at[1] + .4, at[2] + 3.3, GOLDM);
         }
      }
      s.box(-6.4, 81, -5.6, 6.4, 83.4, 4.8, BRONZE);
      s.shard(v(0, 83, 3), v(0, 89, 3.6), 2, GOLDM);
      s.bone("eyes", "head", v(0, 76, 6.4));
      s.box(-3.3, 75.6, 6.4, -1.3, 76.2, 6.95, FALLP);
      s.box(1.3, 75.6, 6.4, 3.3, 76.2, 6.95, FALLP);
      // the dial behind his head
      s.bone("dial", "body", v(0, 78, -9));
      s.ring(v(0, 78, -9), v(0, 0, 1), 25, 2, 2, 30, GOLDM, 0);
      s.ring(v(0, 78, -9), v(0, 0, 1), 20, .8, 1, 30, BRONZE, 0);
      s.ring(v(0, 78, -9), v(0, 0, 1), 22.6, .5, .6, 30, OLD, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6, c = Math.cos(a), q = Math.sin(a), l = i % 3 == 0 ? 33 : 28;
         s.limb(v(c * 20, 78 + q * 20, -9), v(c * l, 78 + q * l, -9), i % 3 == 0 ? 2.6 : 1.5, GOLDM);
         if (i % 3 == 0) {
            s.shard(v(c * 32, 78 + q * 32, -9), v(c * 36.4, 78 + q * 36.4, -9), 2, GOLDM);
         }
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.PI / 2 - Math.PI * i / 6, c = Math.cos(a), q = Math.sin(a);
         s.bone("ray" + i, "dial", v(0, 78, -9));
         s.limb(v(c * 20.4, 78 + q * 20.4, -8), v(c * 27.6, 78 + q * 27.6, -8), 1.2, FALLP);
      }
      // the two hands of the clock, for blades
      for (int side = -1; side <= 1; side += 2) {
         String mark = side > 0 ? "M" : "H";
         double[] sh = v(side * 16, 61, 0), el = v(side * 25, 50, 3), wr = v(side * 27, 45, 16), tip = side > 0 ? v(47, 92, 30) : v(-36, 6, 40);
         s.bone("arm" + mark, "body", sh);
         s.limb(sh, el, 5, STONE);
         s.disc(mix(sh, el, .45), Sculpt.sub(el, sh), 3.4, 2, 6, GOLDM);
         s.bone("fore" + mark, "arm" + mark, el);
         s.disc(el, v(0, 0, 1), 3.4, 5.4, 6, GOLDM);
         s.limb(el, wr, 4.4, BRONZE);
         s.limb(mix(el, wr, .55), mix(el, wr, .85), 5.4, GOLDM);
         s.bone("blade" + mark, "fore" + mark, wr);
         s.box(wr[0] - 2.2, wr[1] - 2.2, wr[2] - 2.2, wr[0] + 2.2, wr[1] + 2.2, wr[2] + 2.2, STONE);
         double[] back = mix(wr, tip, -.2);
         s.limb(back, mix(wr, tip, .5), 1.8, INK);
         s.disc(back, Sculpt.sub(tip, wr), 1.8, 2.4, 6, BRONZE);
         s.disc(mix(wr, tip, .42), v(.2, .3, 1), 4, 1.2, 7, GOLDM);
         s.ring(mix(wr, tip, .42), v(.2, .3, 1), 5.4, .8, 1, 12, BRONZE, 0);
         s.shard(mix(wr, tip, .5), tip, side > 0 ? 6 : 7.4, GOLDM);
         s.bone("edge" + mark, "blade" + mark, wr);
         s.limb(mix(wr, tip, .52), mix(wr, tip, .97), 1.3, EMBER);
      }
   }
}
