package com.sololeveling;

import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * What Vael is made of ({@link AshLordVael}): a wide flat ray of old bone and dry skin, its face to the south, in units of
 * 1/16 block and drawn at twice that size. The black cloth hangs from one corner of its mouth. Beside it the cloth when it
 * is thrown, a cloud of ash, and the outlines that warn.
 */
final class AshLordVaelShapes {
   private static final Mat HIDE = Sculpt.mat(Sculpt.CLOTH, 0, .06, 0xa39c8d, 0x968f81, 0xb0a999), DARK = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x7a7469, 0x6e685e, 0x867f73),
      BELLY = Sculpt.mat(Sculpt.CLOTH, 0, .08, 0xcfc6b2, 0xc3baa6, 0xdbd3c0), RIB = Sculpt.mat(Sculpt.CLOTH, 0, .15, 0xe0d7c2, 0xd2c8b2, 0xebe3d1),
      SLIT = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x2c2826, 0x252120, 0x342f2c), BLACK = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x1a181d, 0x151318, 0x232027),
      FOLD = Sculpt.mat(Sculpt.CLOTH, 0, .06, 0x2b2730, 0x242129, 0x343039), THREAD = Sculpt.mat(Sculpt.METAL, 0, .5, 0x7d7050, 0x6b5f43, 0x8d7f5c),
      WATER = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xa8e4ec), EYE = Sculpt.mat(Sculpt.GLOW, 1.6, 0, 0xd4e6dc),
      ASH = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xa3a29b, 0x999891, 0xadaca5), ASHLIT = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xb9b7af, 0xafada5, 0xc4c2ba),
      WARN = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xff8a3c), HIGH = Sculpt.mat(Sculpt.GLOW, 3, 0, 0x8fd8ff), PALL = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xb48cff);
   /** Joints of each wing, of the tail, of the cloth. */
   static final int WING = 4, TAIL = 9, CLOTH = 9;
   /** Where each wing's joints lie, from the middle. */
   private static final double[] JOINT = {11, 19.5, 28, 36.5, 45};

   private AshLordVaelShapes() {
   }

   static void shape(String name, SculptProps s) {
      switch (name) {
         case "ray" -> ray(s);
         case "pall" -> pall(s);
         case "cloud" -> cloud(s);
         case "lane" -> lane(s, WARN, 0);
         case "high" -> lane(s, HIGH, 1);
         case "ring" -> ring(s, WARN);
         case "veil" -> ring(s, PALL);
         case "fan" -> fan(s);
         default -> throw new IllegalArgumentException(name);
      }
   }

   private static double rnd(int a, int b, int c) {
      return Sculpt.hash(a, b, c);
   }

   /** The front and the back edge of a wing this far out. */
   private static double front(double x) {
      double u = Math.clamp((x - 11) / 34, 0, 1);
      return 19 - 6 * u - 25 * u * u * u;
   }

   private static double back(double x) {
      double u = Math.clamp((x - 11) / 34, 0, 1);
      return -19 + 8.5 * Math.sin(Math.PI * Math.min(1, u * 1.08)) - 1.5 * u;
   }

   private static double thick(double x) {
      double u = Math.clamp((x - 11) / 34, 0, 1);
      return 6.0 * Math.pow(1 - u, 1.25) + 0.9;
   }

   private static void ray(SculptProps s) {
      s.bone("body", "root", v(0, 7, 0));
      body(s);
      head(s);
      for (int side = -1; side <= 1; side += 2) {
         wing(s, side);
      }
      fin(s);
      tail(s);
      cloth(s);
      mound(s);
   }

   private static void body(SculptProps s) {
      for (int i = 0; i < 17; i++) {
         double z = -24 + i * 3, q = Math.abs(z + 1.5 - 1) / 27, w = 12.6 * Math.pow(1 - q * q, .42), h = 1 - q * q;
         s.box(-w, 4.2, z, w, 7.2 + 1.8 * h, z + 3, rnd(i, 1, 4) < .3 ? DARK : HIDE);
         s.box(-w * .74, 6.8 + 1.6 * h, z + .1, w * .74, 7.4 + 3.4 * h, z + 2.9, rnd(i, 2, 4) < .22 ? DARK : HIDE);
         s.box(-w * .42, 7 + 3 * h, z + .2, w * .42, 7.6 + 4.9 * h, z + 2.8, HIDE);
         s.box(-w * .9, 2.6 + (1 - h) * 1.2, z + .05, w * .9, 4.3, z + 2.95, BELLY);
         // its back shows every bone it has
         double top = 7.6 + 4.9 * h;
         s.box(-1.5, top - .3, z + .4, 1.5, top + 1.1, z + 2.4, RIB);
         if (i > 1 && i < 15) {
            for (int side = -1; side <= 1; side += 2) {
               s.bar(v(side * 1.2, top + .2, z + 1.6), v(side * w * .47, 7.8 + 4.2 * h, z + .4), v(0, 1, 0), 1.0, 1.1, RIB);
               s.bar(v(side * w * .47, 7.8 + 4.2 * h, z + .4), v(side * w * .82, 7.4 + 2.2 * h, z - 1.6), v(0, 1, 0), .9, 1.0, RIB);
            }
         }
      }
      // gills, and between them the small light under its throat
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 5; i++) {
            double z = 12 - i * 3.4;
            s.bar(v(side * (4.2 + i * .3), 2.5, z), v(side * (9.4 - i * .4), 3.0, z + 1.6), v(0, 1, 0), 1.0, .5, SLIT);
         }
      }
      s.bone("light", "body", v(0, 2.6, 15));
      s.box(-1.7, 1.7, 13, 1.7, 3, 17, WATER);
      s.box(-1.0, 1.3, 13.8, 1.0, 2, 16.2, WATER);
      s.bone("body", "root", null);
      for (int i = -1; i <= 1; i++) {
         s.bar(v(-2.9, 2.0, 15 + i * 1.6), v(2.9, 2.0, 15 + i * 1.6), v(0, 1, 0), .45, .9, RIB);
      }
      // two small fins at the root of its tail
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 4; i++) {
            s.box(Math.min(side * (3 + i * 2.2), side * (5.3 + i * 2.2)), 5.4 + i * .15, -29 - i * 1.6, Math.max(side * (3 + i * 2.2), side * (5.3 + i * 2.2)), 7 - i * .2, -20 - i * .6, i == 1 ? DARK : HIDE);
         }
      }
   }

   private static void head(SculptProps s) {
      s.bone("head", "body", v(0, 7, 20));
      s.box(-10, 5.2, 19, 10, 10, 25, HIDE);
      s.box(-8.8, 5.4, 25, 8.8, 9.4, 29, HIDE);
      s.box(-7.6, 5.8, 29, 7.6, 8.6, 31.6, DARK);
      s.box(-6, 9.4, 19.5, 6, 11.2, 25.5, HIDE);
      s.box(-1.3, 10.6, 19, 1.3, 11.9, 24, RIB);
      s.box(-6.6, 4.7, 27, 6.6, 5.9, 31, SLIT);
      for (int side = -1; side <= 1; side += 2) {
         // brow, eye, the ridge from the eye back
         s.box(Math.min(side * 8.6, side * 11), 8.4, 22.4, Math.max(side * 8.6, side * 11), 10.6, 27.2, DARK);
         s.box(Math.min(side * 10.2, side * 11.25), 7.4, 23.6, Math.max(side * 10.2, side * 11.25), 9.2, 26, SLIT);
         s.box(Math.min(side * 10.9, side * 11.45), 7.9, 24.2, Math.max(side * 10.9, side * 11.45), 8.9, 25.4, EYE);
         s.bar(v(side * 8, 10.4, 26.5), v(side * 5, 11.6, 19.5), v(0, 1, 0), 1.3, 1.1, RIB);
         String lobe = side < 0 ? "lobeL" : "lobeR";
         s.bone(lobe, "head", v(side * 7.6, 7.2, 29));
         s.bar(v(side * 7.8, 7.2, 27.5), v(side * 8.6, 6.9, 34), v(0, 1, 0), 4.2, 2.6, HIDE);
         s.bar(v(side * 8.6, 6.9, 33.4), v(side * 7.4, 6.2, 39), v(0, 1, 0), 3.2, 2.0, DARK);
         s.bar(v(side * 7.5, 6.3, 38.4), v(side * 5.4, 5.2, 42), v(0, 1, 0), 2.0, 1.4, RIB);
         s.bar(v(side * 8.4, 8.5, 28), v(side * 8.4, 8.0, 36), v(0, 1, 0), .8, .8, RIB);
         s.bone("head", "body", null);
      }
      s.bone("jaw", "head", v(0, 4.6, 22));
      s.box(-8, 2.9, 20, 8, 4.8, 27, BELLY);
      s.box(-6.4, 3.3, 27, 6.4, 4.8, 31, BELLY);
      s.box(-5.4, 4.6, 27.4, 5.4, 5.0, 30.6, SLIT);
      for (int i = -4; i <= 4; i++) {
         s.box(i * 1.3 - .35, 4.6, 30, i * 1.3 + .35, 5.7, 30.7, RIB);
      }
   }

   private static void wing(SculptProps s, int side) {
      String half = side < 0 ? "wingL" : "wingR", under = "body";
      for (int k = 0; k < WING; k++) {
         double x0 = JOINT[k], x1 = JOINT[k + 1], w = (x1 - x0) / 4;
         s.bone(half + k, under, v(side * x0, 7, 0));
         under = half + k;
         for (int i = 0; i < 4; i++) {
            int n = k * 4 + i;
            double a = x0 + i * w, b = a + w + .12, m = (a + b) / 2, f = front(m), r = back(m), t = thick(m), c = f - r;
            // the edge is old and torn: here a tooth, there a gap
            double tear = rnd(n, side + 3, 11);
            double end = r + (tear < .25 ? 5.5 : tear < .55 ? 2 : -1.5) * (n > 1 ? 1 : .3);
            double lo = Math.min(side * a, side * b), hi = Math.max(side * a, side * b);
            s.box(lo, 7 - t * .32, f - c * .16, hi, 7 + t * .34, f, DARK);
            s.box(lo, 7 - t * .5, f - c * .56, hi, 7 + t * .56, f - c * .14, rnd(n, 5, side + 2) < .2 ? DARK : HIDE);
            s.box(lo, 7 - t * .36, f - c * .84, hi, 7 + t * .36, f - c * .54, rnd(n, 6, side + 2) < .3 ? DARK : HIDE);
            s.box(lo, 7 - .32, end, hi, 7 + .4, f - c * .82, rnd(n, 7, side + 2) < .5 ? DARK : HIDE);
            s.box(lo, 7 - t * .5 - .45, f - c * .78, hi, 7 - t * .4, f - c * .1, BELLY);
            if (rnd(n, 9, side + 5) < .4 && n > 2) {
               double z = end - 2.6 - 2 * rnd(n, 10, 3);
               s.bar(v(side * m, 6.9, end + .4), v(side * (m + .8), 6.2, z), v(0, 1, 0), w * .5, .35, DARK);
            }
         }
         // the rays of the fin: long thin bones, fanned out
         double[] at = {.1, .3, .5, .7, .88};
         for (int j = 0; j < at.length; j++) {
            double u0 = f(x0, at[j]), u1 = f(x1, at[j]);
            double lift = j == 0 ? .34 : j == at.length - 1 ? .2 : .56;
            s.bar(v(side * x0, 7 + Math.max(.3, thick(x0) * lift) + .25, u0), v(side * (x1 + .3), 7 + Math.max(.3, thick(x1) * lift) + .25, u1), v(0, 1, 0), 1.0 - k * .12, .7, RIB);
         }
         if (k == WING - 1) {
            s.bar(v(side * 44, 7, -13.5), v(side * 47.6, 7.2, -21), v(0, 1, 0), 2.2, 1.1, DARK);
            s.bar(v(side * 47.4, 7.2, -20.4), v(side * 48, 7.6, -26), v(0, 1, 0), 1.2, .8, RIB);
         }
      }
      s.bone("body", "root", null);
   }

   private static double f(double x, double share) {
      return front(x) - (front(x) - back(x)) * share;
   }

   private static void fin(SculptProps s) {
      for (int i = 0; i < 15; i++) {
         if (i == 0) {
            s.bone("fin", "body", v(0, 11, -3));
         } else if (i == 8) {
            s.bone("tip", "fin", v(0, 27, -12));
         }
         double y = 11 + i * 2.0, u = i / 14.0, lead = 13 - 25 * Math.pow(u, 1.35), trail = -15 - 4.5 * u + 5.5 * Math.sin(u * 3.1), t = 1.5 * (1 - u) + .42;
         double notch = rnd(i, 3, 21) < .34 && i > 2 ? 3.4 : rnd(i, 4, 21) * 1.4;
         s.box(-t, y, lead - 2.6, t, y + 2.1, lead, i % 5 == 2 ? DARK : RIB);
         s.box(-t * .72, y, trail + 3 + notch, t * .72, y + 2.1, lead - 2.4, rnd(i, 5, 9) < .25 ? DARK : HIDE);
         s.box(-t * .36, y, trail + notch, t * .36, y + 2.05, trail + 3.4 + notch, DARK);
      }
      s.bone("fin", "body", null);
      for (int side = -1; side <= 1; side += 2) {
         for (int j = 0; j < 3; j++) {
            s.limb(v(side * 1.25, 12, 6 - j * 6.2), v(side * .95, 26.5, -1.4 - j * 4.4), .75, RIB);
         }
      }
      s.bone("tip", "fin", null);
      for (int side = -1; side <= 1; side += 2) {
         for (int j = 0; j < 2; j++) {
            s.limb(v(side * .95, 26.5, -1.4 - j * 4.4), v(side * .5, 38, -11 - j * 2.8), .6, RIB);
         }
      }
   }

   private static void tail(SculptProps s) {
      String under = "body";
      for (int i = 0; i < TAIL; i++) {
         double z = -23 - 6.8 * i, w = 3.0 * Math.pow(1 - i / 10.5, 1.1) + .55;
         s.bone("tail" + i, under, v(0, 7, z));
         under = "tail" + i;
         // a vertebra, its spurs, and what is left of the skin between
         s.box(-w, 7 - w * .8, z - 4.6, w, 7 + w * .9, z + .3, i % 2 == 0 ? RIB : BELLY);
         s.box(-w * .6, 7 - w * .5, z - 6.9, w * .6, 7 + w * .5, z - 4.4, DARK);
         s.bar(v(0, 7 + w * .7, z - 1.2), v(0, 7 + w * 1.5 + 1.6, z - 4.6), v(1, 0, 0), w * .55 + .3, 1.1, RIB);
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * w * .8, 7, z - 1.4), v(side * (w * 1.4 + 1.3), 6.8, z - 4.4), v(0, 1, 0), 1.0, w * .3 + .4, RIB);
         }
         if (i == TAIL - 1) {
            s.bar(v(0, 7, z - 6), v(0, 7.6, z - 17), v(0, 1, 0), 1.5, 1.1, RIB);
            s.bar(v(0, 7.6, z - 16.6), v(0, 8.8, z - 23), v(0, 1, 0), .8, .7, RIB);
            for (int side = -1; side <= 1; side += 2) {
               s.bar(v(side * .5, 7.4, z - 13), v(side * 2.8, 7.4, z - 8.5), v(0, 1, 0), .8, .7, RIB);
            }
            s.box(-.25, 7.4, z - 12, .25, 10.6, z - 7, DARK);
         }
      }
   }

   /** One corner between its teeth, then over its shoulder and back past the tail. */
   private static void cloth(SculptProps s) {
      s.bone("pall", "head", v(6.4, 5.4, 29.6));
      s.box(5.2, 4.6, 27.6, 7.8, 6.4, 31.6, BLACK);
      s.bar(v(6.6, 5.6, 30.6), v(11.4, 7.2, 28.6), v(0, 1, 0), 2.6, 1.9, BLACK);
      s.bar(v(11, 7.2, 29.4), v(13.6, 9.8, 22), v(0, 1, 0), 4.6, 1.3, BLACK);
      s.bar(v(10.6, 8, 27.6), v(11.4, 10.7, 21), v(0, 1, 0), 2.2, 1.0, FOLD);
      String under = "pall";
      for (int i = 0; i < CLOTH; i++) {
         double z = 22.4 - i * 7.4, w = 4.4 + Math.min(i, 3) * 1.7, x = 14, y = 10.6;
         s.bone("cloth" + i, under, v(x, y, z));
         under = "cloth" + i;
         boolean end = i == CLOTH - 1;
         for (int j = 0; j < 6; j++) {
            double a = x - w + j * w / 3, b = a + w / 3 + .06, fold = (j & 1) == 0 ? 0 : .55, cut = end ? 4.5 * rnd(j, 8, 2) : 0;
            if (i > 3 && rnd(i, j, 40) < .1) {
               continue; // a hole
            }
            s.box(a, y - .4 + fold, z - 7.7 + cut, b, y + .4 + fold, z + .15, (j & 1) == 0 ? BLACK : FOLD);
            if (end && rnd(j, 9, 2) < .7) {
               s.box(a + .3, y - .2, z - 10.5 - 3 * rnd(j, 10, 2), a + w / 6, y + .2, z - 7.6 + cut, BLACK);
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            double e = x + side * (w - .1);
            s.box(e - .28, y - .5, z - 7.7 + (end ? 2 : 0), e + .28, y + .75, z + .1, THREAD);
         }
         if (i % 3 == 1) {
            // a sign worked into it, long worn off to a few threads
            s.box(x - 1.6, y + .7, z - 4.3, x + 1.6, y + 1.05, z - 3.7, THREAD);
            s.box(x - .3, y + .7, z - 6, x + .3, y + 1.05, z - 2, THREAD);
         }
      }
   }

   /** The ash it heaves up while only its fin is out. */
   private static void mound(SculptProps s) {
      s.bone("mound", "root", v(0, 0, 0));
      // clods along its back, high beside the fin and running out behind
      for (int i = 0; i < 90; i++) {
         double u = i / 90.0, z = 20 - 66 * u, wide = 3 + 13 * Math.sin(Math.min(1, u * 1.7 + .1) * Math.PI * .55), x = (rnd(i, 1, 61) * 2 - 1) * wide;
         double h = (3.6 * Math.sin(Math.min(1, u * 1.25 + .1) * Math.PI) + .3) * (1 - .75 * Math.pow(Math.abs(x) / wide, 1.6)) + .2, q = 2 + 2.6 * rnd(i, 2, 62);
         s.box(x - q, -3, z - q * 1.2, x + q, h, z + q * 1.2, rnd(i, 3, 63) < .45 ? ASHLIT : ASH);
      }
      // and the wave it draws after it to either side
      for (int side = -1; side <= 1; side += 2) {
         for (int j = 0; j < 22; j++) {
            double u = j / 21.0, x = side * (7 + 21 * u), z = 12 - 52 * u, q = 2.4 - 1.1 * u + rnd(j, side + 1, 64) * .8;
            s.box(x - q, -3, z - q * 1.5, x + q, 1.9 * (1 - u) * (.6 + .5 * rnd(j, side + 1, 65)) + .25, z + q * 1.5, rnd(j, side + 1, 66) < .5 ? ASHLIT : ASH);
         }
      }
   }

   // ---------------------------------------------------------------- things

   /** The cloth over whoever it fell on: two peaks, folds down to the ground, a hem of old thread. In blocks/16, drawn at its own size. */
   private static void pall(SculptProps s) {
      s.bone("cloak", "root", v(0, 0, 0));
      int n = 19;
      double q = 5.6;
      for (int i = 0; i < n; i++) {
         double x = (i - (n - 1) / 2.0) * q;
         for (int j = 0; j < n; j++) {
            double z = (j - n / 2.0) * q, far = Math.hypot(x, z * 1.1), edge = 49 - 5 * rnd(i / 2, j / 2, 70);
            if (far > edge) {
               continue;
            }
            double a = drape(x, z), b = drape(x, z + q), c = Math.max(drape(x - q * .5, z + q / 2), drape(x + q * .5, z + q / 2)) - drape(x, z + q / 2);
            s.bar(v(x, a, z), v(x, b, z + q), v(1, 0, 0), q + .15, 1.3 + Math.max(0, c), (i * 2 + j) % 5 < 2 ? FOLD : BLACK);
            // where it hangs steep to the side, a fold closes the step
            double next = drape(x + q, z + q / 2), here = drape(x, z + q / 2);
            if (Math.abs(next - here) > 1.6) {
               s.box(x + q / 2 - .7, Math.min(next, here) - .4, z, x + q / 2 + .7, Math.max(next, here) + .5, z + q, (i + j & 1) == 0 ? BLACK : FOLD);
            }
            if (far > edge - q) {
               s.bar(v(x, a + .6, z), v(x, b + .6, z + q), v(1, 0, 0), 1.1, .7, THREAD);
            }
         }
      }
      // the sign, large, where it covered a breast
      for (int i = -4; i < 4; i++) {
         s.bar(v(i * 3, drape(i * 3, 9) + 1.6, 9), v(i * 3 + 3, drape(i * 3 + 3, 9) + 1.6, 9), v(0, 0, 1), 2, .8, THREAD);
         s.bar(v(0, drape(0, 9 + i * 3) + 1.6, 9 + i * 3), v(0, drape(0, 12 + i * 3) + 1.6, 12 + i * 3), v(1, 0, 0), 2, .8, THREAD);
      }
   }

   private static double drape(double x, double z) {
      double a = Math.hypot(x + 9, z), b = Math.hypot(x - 9, z + 2), r = Math.hypot(x, z);
      double h = Math.max(33 * Math.exp(-a * a / 330), 31 * Math.exp(-b * b / 330));
      double skirt = 9 * Math.exp(-r * r / 1300) * (1 + .3 * Math.sin(Math.atan2(z, x) * 7));
      return Math.max(1.2, Math.max(h, skirt) + 1);
   }

   private static void cloud(SculptProps s) {
      for (int ring = 0; ring < 3; ring++) {
         s.bone("puff" + ring, "root", v(0, 16, 0));
         int n = ring == 0 ? 7 : 10;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + ring, up = Math.sin(i * 2.4 + ring) * .8, d = 4 + ring * 5.4, half = 4.8 - ring * 1.15 + 1.4 * rnd(i, ring, 80);
            double x = Math.cos(a) * d * Math.cos(up), y = 16 + Math.sin(up) * d, z = Math.sin(a) * d * Math.cos(up);
            s.box(x - half, y - half, z - half, x + half, y + half, z + half, rnd(i, ring, 81) < .5 ? ASH : rnd(i, ring, 82) < .5 ? ASHLIT : DARK);
         }
      }
   }

   /** A lane one block long and as wide as told: its art stretches it. `high` hangs at head height on thin legs. */
   private static void lane(SculptProps s, Mat m, int high) {
      double y = high == 0 ? .5 : 38;
      s.bone("lane", "root", v(0, 0, 0));
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 16 - .7, y, 0, side * 16 + .7, y + .7, 16, m);
      }
      for (int i = 0; i < 4; i++) {
         s.box(-13 + (i & 1) * 2, y, i * 4 + .8, 13 - (i & 1) * 2, y + .4, i * 4 + 1.0, m);
      }
   }

   /** One block round, stretched by its size. */
   private static void ring(SculptProps s, Mat m) {
      s.bone("ring", "root", v(0, 0, 0));
      s.ring(v(0, .35, 0), v(0, 1, 0), 15.6, .45, .3, 40, m, 0);
      s.bone("inner", "root", v(0, 0, 0));
      s.ring(v(0, .35, 0), v(0, 1, 0), 15.6, .3, .3, 28, m, .45);
   }

   /** The half circle behind it, from three blocks to nine, its opening to the north. */
   private static void fan(SculptProps s) {
      s.bone("fan", "root", v(0, 0, 0));
      double near = AshLordVael.NEAR * 16, far = AshLordVael.FAR * 16;
      for (int i = 0; i < 32; i++) {
         double a = Math.PI * i / 32, b = Math.PI * (i + 1) / 32;
         s.limb(v(Math.cos(a) * far, .5, -Math.sin(a) * far), v(Math.cos(b) * far, .5, -Math.sin(b) * far), 1.3, WARN);
         if ((i & 1) == 0) {
            s.limb(v(Math.cos(a) * near, .5, -Math.sin(a) * near), v(Math.cos(b) * near, .5, -Math.sin(b) * near), 1.1, WARN);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * near, .5, 0), v(side * far, .5, 0), 1.3, WARN);
      }
      for (int i = 1; i < 6; i++) {
         double a = Math.PI * i / 6;
         s.limb(v(Math.cos(a) * (near + 20), .5, -Math.sin(a) * (near + 20)), v(Math.cos(a) * (far - 20), .5, -Math.sin(a) * (far - 20)), .6, WARN);
      }
   }
}
