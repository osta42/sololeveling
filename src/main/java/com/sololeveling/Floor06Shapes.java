package com.sololeveling;

import static com.sololeveling.Sculpt.*;

/** Floor 6 as cuboids: its four machines, the valve wheel, and the hall's machinery (docs/floors/06-pump-house.md). */
final class Floor06Shapes {
   /** Copper gone green, as painted ironwork; its dark; red paint; worn oilskin; and what glows. */
   static final Mat VERDI = mat(METAL, 0, .5, 0x3f7f70, 0x35705f, 0x4a8d7c), VERDID = mat(METAL, 0, .4, 0x27544a, 0x204840, 0x2e6055), REDP = mat(METAL, 0, .4, 0xa8322c, 0x932a26, 0xb93d34),
      DARKIN = mat(CLOTH, 0, 0, 0x120f1c, 0x17131f), PALEFLUID = mat(GLOW, .8, 0, 0xa974f0), SEAM = mat(GLOW, 2, 0, 0xdcc2ff), HOT = mat(GLOW, 3, 0, 0xff9a3c), CHALK = mat(CLOTH, 0, 0, 0xb7b2a4, 0xa5a093),
      RUBBER = mat(CLOTH, 0, .1, 0x2a2024, 0x33272b);
   private static final double[] UP = {0, 1, 0};

   private Floor06Shapes() {
   }

   private static double[] round(double a, double r, double y) {
      return v(Math.sin(a) * r, y, Math.cos(a) * r);
   }

   private static void ball(Sculpt s, double[] c, double r, Mat m) {
      s.disc(c, UP, r, r * 1.02, 5, m);
      s.disc(c, UP, r * .8, r * 1.52, 5, m);
      s.disc(c, UP, r * .5, r * 1.84, 4, m);
   }

   /** A small red valve wheel: its middle, the way its axle points, and one way across it. */
   private static void valve(Sculpt s, double[] c, double[] axle, double[] a, double r) {
      double[] b = v(axle[1] * a[2] - axle[2] * a[1], axle[2] * a[0] - axle[0] * a[2], axle[0] * a[1] - axle[1] * a[0]);
      s.ring(c, axle, r, 1.2, 1.3, 12, REDP, 0);
      for (int k = -1; k <= 1; k += 2) {
         double q = k * r * .95;
         s.limb(c, v(c[0] + a[0] * q, c[1] + a[1] * q, c[2] + a[2] * q), 1, REDP);
         s.limb(c, v(c[0] + b[0] * q, c[1] + b[1] * q, c[2] + b[2] * q), .9, REDP);
      }
      s.disc(c, axle, 1.7, 2, 5, BRASS);
   }

   /** The wheel a Turncock has thrown, lying flat round its own middle. */
   static void disc(SculptProps s) {
      s.bone("disc", "root", v(0, 0, 0));
      valve(s, v(0, 0, 0), UP, v(1, 0, 0), 7);
   }

   // ---------------------------------------------------------------- the Spigot: a hopping jar, 1.4 high

   static void spigot(SculptProps s) {
      s.bone("body", "root", v(0, 8, 0));
      // the jar: glass, what is in it, the brass that holds it
      s.disc(v(0, 12.2, 0), UP, 5.5, 6.4, 6, Floor06Pipe.FLUID);
      s.disc(v(0, 12.2, 0), UP, 4.4, 8.8, 6, Floor06Pipe.FLUID);
      s.disc(v(0, 7.5, 0), UP, 4.9, 1.6, 6, OLDBRASS);
      s.disc(v(0, 6.5, 0), UP, 3.2, 1.6, 5, BRASS);
      s.ring(v(0, 12.2, 0), UP, 5.9, .7, 1, 12, BRASS, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * (i + .5) / 6;
         s.limb(round(a, 4.9, 7.8), round(a, 6.1, 12.2), .6, OLDBRASS);
         s.limb(round(a, 6.1, 12.2), round(a, 4.2, 17), .6, OLDBRASS);
         s.limb(round(a, 5.9, 12.2), round(a, 6.9, 12.2), .9, BRASS);
      }
      s.bar(v(-3.6, 9.6, 4.35), v(-3.3, 14.6, 4.3), v(1, 0, 0), .55, .3, Floor06Pipe.SHINE);
      s.disc(v(0, 17.2, 0), UP, 4.5, 1.1, 6, BRASS);
      s.disc(v(0, 18.2, 0), UP, 3, 1.4, 5, OLDBRASS);
      s.limb(v(0, 18, 0), v(0, 21.2, 0), 1.3, BRASS);
      // valves on the shoulder: they lift and glow
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + 2.1;
         s.bone("lid" + i, "body", round(a, 3.4, 17.6));
         s.disc(round(a, 3.4, 18.5), UP, 1, .8, 4, OLDBRASS);
         s.bone("seam" + i, "body", round(a, 3.4, 17.6));
         s.disc(round(a, 3.4, 18.1), UP, .8, 1, 4, SEAM);
      }
      // a red wheel for a hat
      s.bone("wheel", "body", v(0, 21, 0));
      s.ring(v(0, 21.6, 0), UP, 5, 1, 1, 14, REDP, 0);
      for (int i = 0; i < 4; i++) {
         s.limb(v(0, 21.4, 0), round(Math.PI / 2 * i + .3, 4.8, 21.6), .8, REDP);
      }
      s.disc(v(0, 21.6, 0), UP, 1.4, 1.6, 4, BRASS);
      // the tap: nose and mouth
      s.bone("tap", "body", v(0, 11.4, 5));
      s.limb(v(0, 11.4, 4.6), v(0, 11.8, 9.6), 2.1, BRASS);
      s.disc(v(0, 11.5, 6), v(0, 0, 1), 2, .8, 5, OLDBRASS);
      s.limb(v(0, 12.3, 9.2), v(0, 9.2, 10.6), 1.9, BRASS);
      s.disc(v(0, 9, 10.7), v(0, -1, .35), 1.5, .7, 5, OLDBRASS);
      s.disc(v(0, 8.7, 10.8), v(0, -1, .35), .9, .5, 4, SEAM);
      s.limb(v(0, 12.6, 8), v(0, 14.6, 8), .8, OLDBRASS);
      s.limb(v(-2.1, 14.7, 8), v(2.1, 14.7, 8), .9, REDP);
      // three bent legs, two in front
      for (int i = 0; i < 3; i++) {
         double a = i == 0 ? Math.PI : i == 1 ? .85 : -.85;
         s.bone("leg" + i, "body", round(a, 3, 7));
         s.limb(round(a, 2.6, 7), round(a, 7.2, 8.8), 1.3, BRASS);
         s.disc(round(a, 7.2, 8.8), v(Math.cos(a), 0, -Math.sin(a)), 1.2, 1.7, 4, IRON);
         s.bone("shin" + i, "leg" + i, round(a, 7.2, 8.8));
         s.limb(round(a, 7.2, 8.8), round(a, 6.1, 1), 1, OLDBRASS);
         s.disc(round(a, 6.3, .5), UP, 1.7, .9, 4, IRON);
         s.limb(round(a, 6, .6), round(a, 8.6, .5), .8, IRON);
      }
   }

   // ---------------------------------------------------------------- the Turncock: a stooped keeper with a long key, 2.7 high

   static void turncock(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         String side = k < 0 ? "R" : "L";
         s.bone("leg" + side, "root", v(k * 2.6, 15, -.4));
         s.limb(v(k * 2.6, 15, -.4), v(k * 3, 7.6, .7), 3.1, RUBBER);
         s.bone("shin" + side, "leg" + side, v(k * 3, 7.6, .7));
         s.disc(v(k * 3, 7.6, 1.1), v(1, 0, 0), 1.6, 3, 4, OLDBRASS);
         s.limb(v(k * 3, 7.6, .7), v(k * 3.1, 1.6, -.2), 2.6, IRON);
         s.box(k * 3.1 - 1.9, 0, -2.2, k * 3.1 + 1.9, 1.4, 4, IRON);
         s.box(k * 3.1 - 1.5, 1.3, -1.6, k * 3.1 + 1.5, 2.7, 2.6, RUBBER);
         s.box(k * 3.1 - 2, .3, 3, k * 3.1 + 2, 1.9, 4.5, OLDBRASS);
      }
      s.bone("body", "root", v(0, 16, 0));
      s.box(-3.4, 15, -2.4, 3.4, 27, 2.6, RUBBER);
      s.bar(v(0, 25, .2), v(0, 33.5, 2), v(1, 0, 0), 8.6, 6, RUBBER);
      // the coat: rows of copper scales, each row over the one below, open in front below the belt
      for (int row = 0; row < 7; row++) {
         double y = 5.4 + row * 3.5, wide = 8 - row * .62, deep = 6.6 - row * .5;
         int n = 11;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + (row & 1) * .5) / n, x = Math.sin(a), z = Math.cos(a);
            if (row < 3 && z > .82) {
               continue;
            }
            double wear = hash(row, i, 3), drop = wear > .86 ? 1.6 : 0;
            s.bar(v(x * wide, y - .8 - drop * .5, z * deep + (row > 4 ? (row - 4) * .5 : 0)), v(x * (wide - 1.1), y + 4, z * (deep - .9) + (row > 4 ? (row - 4) * .55 : 0)), v(z, 0, -x), 4.5 - row * .18,
               .55 + wear * .3, (row + i) % 3 == 0 ? VERDID : VERDI);
         }
      }
      // belt with little keys
      s.ring(v(0, 17.6, 0), UP, 6.7, .8, 1.6, 14, LEATHER, 0);
      s.box(-1.5, 16.6, 6, 1.5, 19, 7.2, BRASS);
      for (int i = 0; i < 3; i++) {
         s.limb(v(4 + i * .9, 17, 5.3 - i), v(4.3 + i, 12.6 + i * .7, 5.9 - i), .5, i == 1 ? BRASS : STEEL);
         s.limb(v(3.3 + i, 12.9 + i * .7, 5.9 - i), v(5.3 + i, 12.9 + i * .7, 5.9 - i), .6, i == 1 ? BRASS : STEEL);
      }
      // shoulders, and the tank on its back
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 2.4, 34.6, 1.2), v(k * 7.6, 31.8, 1), v(0, 0, 1), 6, 1.3, VERDI);
         s.bar(v(k * 3, 35.4, 1.2), v(k * 6.2, 33.8, 1), v(0, 0, 1), 4.6, 1, BRASS);
      }
      s.disc(v(0, 27.4, -5.8), UP, 3.3, 9, 5, Floor06Pipe.FLUID);
      s.bar(v(-1.7, 23.6, -8.95), v(-1.7, 31, -8.95), v(1, 0, 0), .5, .3, Floor06Pipe.SHINE);
      for (double y : new double[] {22.6, 27.2, 32.2}) {
         s.ring(v(0, y, -5.8), UP, 3.5, .6, 1.1, 10, y == 27.2 ? OLDBRASS : BRASS, 0);
      }
      s.disc(v(0, 22.4, -5.8), UP, 3.2, 1.2, 5, OLDBRASS);
      s.disc(v(0, 32.6, -5.8), UP, 2.7, 1.4, 5, BRASS);
      s.bone("lid0", "body", v(0, 33, -5.8));
      s.disc(v(0, 34, -5.8), UP, 1.4, 1, 4, OLDBRASS);
      s.bone("seam0", "body", v(0, 33, -5.8));
      s.disc(v(0, 33.5, -5.8), UP, 1.1, 1.6, 4, SEAM);
      // the wheel of that tank, which it tears off to throw, and the bare axle it leaves
      s.limb(v(0, 27.2, -8.8), v(0, 27.2, -11.4), 1, STEEL);
      s.bone("spare", "body", v(0, 27.2, -10.8));
      valve(s, v(0, 27.2, -10.8), v(0, 0, 1), v(1, 0, 0), 6);
      s.bone("body", "root", v(0, 16, 0));
      s.limb(v(-5.2, 21, 5.4), v(-3.2, 29.6, 5.2), .4, SEAM);
      s.limb(v(5.2, 21, 5.4), v(3.2, 29.6, 5.2), .4, SEAM);
      // a round helmet with one lit port
      s.bone("head", "body", v(0, 34, 2.6));
      s.ring(v(0, 34.4, 2.8), UP, 4.4, 1.2, 1.5, 12, BRASS, 0);
      ball(s, v(0, 38.4, 3.2), 5, VERDI);
      s.ring(v(0, 38.4, 3.2), v(1, 0, 0), 4.9, .8, 1.1, 14, OLDBRASS, 0);
      s.limb(v(0, 42.6, 3), v(0, 44.4, 3), 1.6, BRASS);
      s.limb(v(-1.6, 44.2, 3), v(1.6, 44.2, 3), .8, REDP);
      s.disc(v(0, 38.2, 7.4), v(0, -.12, 1), 3.5, 1.6, 6, BRASS);
      s.disc(v(0, 38.1, 8.1), v(0, -.12, 1), 2.7, .9, 6, OLDBRASS);
      s.bone("port", "head", v(0, 38.1, 8));
      s.disc(v(0, 38.1, 8.35), v(0, -.12, 1), 2.2, .8, 6, VIAL);
      s.disc(v(-.6, 38.7, 8.6), v(0, -.12, 1), .8, .7, 4, SEAM);
      s.bone("head", "body", v(0, 34, 2.6));
      s.limb(v(-2.6, 38.1, 9), v(2.6, 38.1, 9), .45, OLDBRASS);
      s.limb(v(0, 35.6, 8.8), v(0, 40.6, 9.2), .45, OLDBRASS);
      for (int k = -1; k <= 1; k += 2) {
         s.disc(v(k * 5, 38.4, 3), v(1, 0, 0), 1.9, 1.2, 5, BRASS);
         s.disc(v(k * 5.6, 38.4, 3), v(1, 0, 0), 1, .8, 4, FLUIDP);
      }
      Floor06Pipe.pipe(s, v(0, 41, -.9), v(0, 32.6, -8.4), 1.5, -2.2, true);
      // arms: sleeves of the same scales, brass cuffs, thick gloves
      for (int k = -1; k <= 1; k += 2) {
         String side = k < 0 ? "R" : "L";
         double[] sh = v(k * 7, 32, 1), el = v(k * 9.6, 23.4, 1), ha = v(k * 8.6, 17, 7.6);
         s.bone("arm" + side, "body", sh);
         s.limb(sh, el, 3, RUBBER);
         for (int i = 0; i < 3; i++) {
            double[] a = mix(sh, el, i * .27), b = mix(sh, el, i * .27 + .38);
            s.bar(v(a[0] + k * 1.6, a[1], a[2]), v(b[0] + k * 2.1, b[1], b[2]), v(0, 0, 1), 4.6 - i * .5, .7, i == 1 ? VERDID : VERDI);
         }
         s.bone("fore" + side, "arm" + side, el);
         s.disc(el, v(1, 0, 0), 1.9, 3.4, 4, OLDBRASS);
         s.limb(el, ha, 2.7, RUBBER);
         s.limb(mix(el, ha, .6), mix(el, ha, .88), 3.7, BRASS);
         s.limb(mix(el, ha, .92), v(ha[0], ha[1] - .4, ha[2] + 1.8), 3, LEATHER);
         for (int i = 0; i < 3; i++) {
            s.limb(v(ha[0] - k * 1.4, ha[1] + 1 - i * 1.2, ha[2] + 1.2), v(ha[0] + k * 1.3, ha[1] + 1 - i * 1.2, ha[2] + 3), 1, LEATHER);
         }
      }
      s.bone("held", "foreL", v(8.8, 16, 8.6));
      valve(s, v(9, 12.4, 12), v(1, 0, 0), v(0, 1, 0), 6);
      // the key: three blocks of iron, a T above, a socket below
      s.bone("key", "foreR", v(-8.6, 17, 9));
      s.limb(v(-8.6, 3, 9), v(-8.6, 45, 9), 1.5, STEEL);
      s.limb(v(-8.6, 14, 9), v(-8.6, 21, 9), 2, LEATHER);
      s.limb(v(-15.6, 45, 9), v(-1.6, 45, 9), 1.9, STEEL);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(-8.6 + k * 4.6, 45, 9), v(-8.6 + k * 7.8, 45, 9), 2.6, OLDBRASS);
         s.bar(v(-8.6 + k * .4, 38.6, 9), v(-8.6 + k * 4, 44.4, 9), v(0, 0, 1), 1, .8, IRON);
      }
      s.disc(v(-8.6, 45, 9), v(0, 0, 1), 2, 2.4, 5, BRASS);
      s.limb(v(-8.6, 4, 9), v(-8.6, 0, 9), 3.2, OLDBRASS);
      s.limb(v(-8.6, 5.4, 9), v(-8.6, 3.8, 9), 4, BRASS);
      for (int i = 0; i < 4; i++) {
         double x = i < 2 ? -10.3 : -6.9, z = i % 2 == 0 ? 7.3 : 10.7;
         s.limb(v(x, 2.4, z), v(x, -.8, z), .9, STEEL);
      }
   }

   // ---------------------------------------------------------------- the Bellows: a chest without a body, 3.6 high

   static void bellows(SculptProps s) {
      s.bone("body", "root", v(0, 31, 0));
      s.disc(v(0, 31, 0), v(1, 0, 0), 14, 26, 8, DARKIN);
      s.limb(v(-20, 46, -9), v(20, 46, -9), 1.4, IRON);
      s.limb(v(-20, 46, 9), v(20, 46, 9), 1.4, IRON);
      s.limb(v(-20, 14.4, 0), v(20, 14.4, 0), 2.4, IRON);
      // folded leather, each fold a bone, so that it breathes
      for (int i = 0; i < 9; i++) {
         double x = (i - 4) * 3.6;
         s.bone("fold" + i, "body", v(x, 31, 0));
         boolean out = (i & 1) == 0;
         Mat hide = i % 4 == 0 ? HOOD : LEATHER;
         s.ring(v(x, 31, 0), v(1, 0, 0), out ? 18.6 : 15.8, out ? 1.8 : 2.4, out ? 2.2 : 2.6, 14, hide, 0);
         if (out) {
            s.ring(v(x, 31, 0), v(1, 0, 0), 19.6, .6, .7, 14, OLDBRASS, 0);
         }
         s.ring(v(x, 31, 0), v(1, 0, 0), 14.4, 1.4, 3, 12, HOOD, 0);
      }
      for (int i = 0; i < 4; i++) {
         s.bone("seam" + i, "body", v((i * 2 - 3) * 3.6, 31, 0));
         s.ring(v((i * 2 - 3) * 3.6, 31, 0), v(1, 0, 0), 17.3, .5, .8, 14, SEAM, 0);
      }
      // the two great plates
      for (int k = -1; k <= 1; k += 2) {
         String side = k < 0 ? "R" : "L";
         double[] c = v(k * 18.5, 31, 0), n = v(1, 0, 0);
         s.bone("plate" + side, "body", c);
         s.disc(c, n, 21, 2.2, 8, VERDI);
         s.disc(v(k * 20, 31, 0), n, 13, 1.6, 7, VERDID);
         s.ring(v(k * 18.7, 31, 0), n, 21, 1.8, 3.4, 20, BRASS, 0);
         s.ring(v(k * 20.4, 31, 0), n, 12.6, 1.2, 1.8, 16, OLDBRASS, 0);
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * (i + .5) / 8;
            s.limb(v(k * 20.4, 31 + Math.sin(a) * 6, Math.cos(a) * 6), v(k * 20.1, 31 + Math.sin(a) * 19.6, Math.cos(a) * 19.6), 1.6, BRASS);
            s.limb(v(k * 19.4, 31 + Math.sin(a + .39) * 17, Math.cos(a + .39) * 17), v(k * 21.2, 31 + Math.sin(a + .39) * 17, Math.cos(a + .39) * 17), 2, OLDBRASS);
         }
         s.disc(v(k * 21.4, 31, 0), n, 6, 2, 6, BRASS);
         s.disc(v(k * 22.6, 31, 0), n, 3.4, 1.6, 5, IRON);
         s.limb(v(k * 22, 31, 0), v(k * 25.6, 31, 0), 2.4, OLDBRASS);
         // legs under the plate: before and behind
         for (int f = -1; f <= 1; f += 2) {
            String leg = "leg" + side + (f < 0 ? "B" : "F");
            s.bone(leg, "plate" + side, v(k * 17, 15, f * 9));
            s.limb(v(k * 17, 18, f * 8), v(k * 19.6, 9, f * 12.6), 5, IRON);
            s.disc(v(k * 19.6, 9, f * 12.6), n, 3.2, 5.6, 5, OLDBRASS);
            s.bone(leg + "s", leg, v(k * 19.6, 9, f * 12.6));
            s.limb(v(k * 19.6, 9, f * 12.6), v(k * 19, 2, f * 11.6), 3.8, IRON);
            s.disc(v(k * 19, 1.1, f * 12), UP, 4.4, 2, 5, IRON);
            for (int t = -1; t <= 1; t++) {
               s.limb(v(k * 19 + t * 2.4, 1, f * 14), v(k * 19 + t * 3.2, .6, f * 18), 1.9, OLDBRASS);
            }
         }
      }
      // the throat
      s.bone("throat", "body", v(0, 28, 15));
      double[][] horn = {{14, 6.4}, {17.4, 5.4}, {20.4, 6.2}, {23, 7.8}, {25, 9.6}};
      for (int i = 0; i < horn.length; i++) {
         s.ring(v(0, 28 - i * .3, horn[i][0]), v(0, -.1, 1), horn[i][1], 1.7, 3.4, 14, i % 2 == 0 ? IRON : OLDBRASS, 0);
      }
      s.ring(v(0, 26.7, 26.4), v(0, -.1, 1), 10.6, 1.4, 1.6, 16, BRASS, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * (i + .5) / 6;
         s.limb(v(Math.cos(a) * 10.6, 26.7 + Math.sin(a) * 10.6, 26.2), v(Math.cos(a) * 8.4, 26.7 + Math.sin(a) * 8.4, 28.6), 1.4, BRASS);
      }
      s.disc(v(0, 28, 17), v(0, 0, 1), 6, 1, 6, DARKIN);
      s.bone("glow", "throat", v(0, 28, 17.8));
      s.disc(v(0, 28, 17.9), v(0, 0, 1), 3.6, .8, 6, VIAL);
      s.disc(v(0, 28, 18.3), v(0, 0, 1), 1.9, .8, 5, SEAM);
      // two jars on its back, and the hoses down into it
      for (int k = -1; k <= 1; k += 2) {
         s.bone("jar" + (k < 0 ? "R" : "L"), "body", v(k * 6.6, 48, -4));
         s.disc(v(k * 6.6, 49.6, -4), UP, 4.2, 1.8, 6, OLDBRASS);
         s.disc(v(k * 6.6, 53.6, -4), UP, 3.5, 7, 6, Floor06Pipe.FLUID);
         s.disc(v(k * 6.6, 57.4, -4), UP, 4, 1.4, 6, BRASS);
         s.disc(v(k * 6.6, 58.6, -4), UP, 1.8, 1.6, 4, OLDBRASS);
         s.bar(v(k * 6.6 - 1.8, 51, -.75), v(k * 6.6 - 1.8, 56, -.75), v(1, 0, 0), .5, .3, Floor06Pipe.SHINE);
         for (int i = 0; i < 4; i++) {
            double a = Math.PI / 2 * (i + .5);
            s.limb(v(k * 6.6 + Math.cos(a) * 3.9, 49.6, -4 + Math.sin(a) * 3.9), v(k * 6.6 + Math.cos(a) * 3.9, 57.4, -4 + Math.sin(a) * 3.9), .6, BRASS);
         }
         Floor06Pipe.pipe(s, v(k * 6.6, 58.6, -5.4), v(k * 13, 43, -15.6), 1.7, -4.5, true);
      }
   }

   // ---------------------------------------------------------------- the Governor: a mast with three moons, 4.6 high

   static void governor(SculptProps s) {
      s.bone("body", "root", v(0, 0, 0));
      // three clawed feet and the gearbox over them
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + Math.PI / 3;
         double[] side = v(Math.cos(a), 0, -Math.sin(a));
         s.limb(round(a, 2.6, 15), round(a, 9, 9.4), 3, IRON);
         s.limb(round(a, 9, 9.8), round(a, 12.4, 2), 2.5, IRON);
         s.disc(round(a, 9, 9.6), side, 2.2, 3.4, 5, OLDBRASS);
         s.bar(round(a, 10.4, 1), round(a, 17.4, .7), side, 4.2, 1.5, IRON);
         for (int k = -1; k <= 1; k++) {
            double[] f = round(a, 16.4, .9);
            s.limb(v(f[0] + side[0] * k * 1.7, 1, f[2] + side[2] * k * 1.7), v(f[0] * 1.17 + side[0] * k * 2.5, .5, f[2] * 1.17 + side[2] * k * 2.5), 1.2, BRASS);
         }
         s.limb(round(a + 1.05, 6, 13), round(a + 1.05, 7.4, 13), 1.8, BRASS);
      }
      s.disc(v(0, 13.4, 0), UP, 6.4, 5.4, 7, VERDID);
      s.disc(v(0, 16.6, 0), UP, 5.2, 1.6, 7, BRASS);
      s.disc(v(0, 10.4, 0), UP, 4.4, 1.6, 6, OLDBRASS);
      s.bone("gearA", "body", v(0, 18.6, 0));
      s.gear(v(0, 18.6, 0), UP, 5.2, OLDBRASS);
      s.bone("gearB", "body", v(7.6, 14.4, 0));
      s.gear(v(7.6, 14.4, 0), v(1, 0, 0), 3.4, BRASS);
      // the spindle: tapered, ringed
      s.bone("spindle", "body", v(0, 0, 0));
      Floor06Pipe.round(s, v(0, 17, 0), v(0, 40, 0), 3.2, IRON);
      Floor06Pipe.round(s, v(0, 39, 0), v(0, 63, 0), 2.6, IRON);
      for (int i = 0; i < 6; i++) {
         s.disc(v(0, 24 + i * 7.2, 0), UP, 2.5 - i * .08, 1.1, 5, i % 2 == 0 ? OLDBRASS : VERDI);
      }
      // the crown slides on the spindle and carries everything that flies
      s.bone("crown", "spindle", v(0, 62, 0));
      s.disc(v(0, 61.6, 0), UP, 5.4, 2.6, 7, VERDI);
      s.disc(v(0, 63.4, 0), UP, 4.4, 1.4, 7, BRASS);
      s.disc(v(0, 59.8, 0), UP, 3.8, 1.6, 6, OLDBRASS);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .26;
         s.limb(round(a, 3.9, 63.6), round(a, 4.5, 68.4), .8, BRASS);
         s.limb(round(a, 4.5, 68.4), round(a, 1.4, 73), .8, BRASS);
      }
      s.disc(v(0, 73, 0), UP, 1.9, 1.4, 5, BRASS);
      s.shard(v(0, 73, 0), v(0, 77, 0), 1.2, STEEL);
      s.bone("heart", "crown", v(0, 68, 0));
      ball(s, v(0, 68, 0), 3.3, Floor06Pipe.FLUID);
      s.disc(v(0, 68, 0), UP, 3.45, 1.2, 6, SEAM);
      s.bone("sleeve", "spindle", v(0, 34, 0));
      s.disc(v(0, 34, 0), UP, 3.8, 3.4, 6, BRASS);
      s.disc(v(0, 36, 0), UP, 4.4, 1, 6, OLDBRASS);
      for (int i = 0; i < 3; i++) {
         s.bone("spin" + i, "crown", v(0, 61, 0));
         s.box(-2.2, 59.4, 3, 2.2, 63, 6.2, OLDBRASS);
         s.disc(v(0, 61, 5.4), v(1, 0, 0), 1.6, 5.4, 5, BRASS);
         s.bone("arm" + i, "spin" + i, v(0, 61, 5.4));
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * 1.5, 61, 5.4), v(k * .9, 33, 5.4), v(0, 0, 1), 1.9, .9, STEEL);
         }
         s.disc(v(0, 47, 5.4), v(1, 0, 0), 1.7, 4, 5, BRASS);
         s.limb(v(0, 47, 5.4), v(0, 14, 5.4), 1.8, STEEL);
         s.limb(v(0, 33.6, 5.4), v(0, 31.6, 5.4), 3, OLDBRASS);
         s.limb(v(0, 22, 5.4), v(0, 19, 5.4), 3.4, OLDBRASS);
         s.bone("ball" + i, "arm" + i, v(0, 13, 5.4));
         ball(s, v(0, 13, 5.4), 7.2, BRASS);
         s.ring(v(0, 13, 5.4), UP, 7.3, .7, 1.8, 14, OLDBRASS, 0);
         s.disc(v(0, 5.6, 5.4), UP, 1.8, 1.2, 5, IRON);
         for (int k = 0; k < 4; k++) {
            double a = Math.PI / 2 * (k + .5);
            s.limb(v(Math.sin(a) * 7, 13, 5.4 + Math.cos(a) * 7), v(Math.sin(a) * 8.2, 13, 5.4 + Math.cos(a) * 8.2), 1.1, IRON);
         }
         // the stay from the arm's joint down to the sleeve
         s.bone("stay" + i, "arm" + i, v(0, 47, 5.4));
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * 2.4, 47, 5.4), v(k * 2.1, 34.5, 5.4), v(0, 0, 1), 1.1, .6, OLDBRASS);
         }
      }
   }

   // ---------------------------------------------------------------- a valve wheel on its pedestal

   static void wheel(SculptProps s) {
      s.bone("foot", "root", v(0, 0, 0));
      s.disc(v(0, 1, 0), UP, 9, 2, 6, IRON);
      s.disc(v(0, 2.8, 0), UP, 6.6, 1.8, 6, OLDBRASS);
      Floor06Pipe.pipe(s, v(0, 3, 0), v(0, 17, 0), 6.4);
      s.disc(v(0, 20, 0), UP, 5.6, 7, 6, VERDI);
      s.ring(v(0, 17, 0), UP, 6, 1, 1.4, 12, BRASS, 0);
      s.ring(v(0, 23, 0), UP, 6, 1, 1.4, 12, BRASS, 0);
      s.disc(v(0, 25, 0), UP, 3.4, 3.4, 5, OLDBRASS);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 5, 20, 0), v(k * 11, 20, 0), 5, VERDID);
         s.disc(v(k * 9.4, 20, 0), v(1, 0, 0), 4.2, 1.6, 6, BRASS);
         s.limb(v(k * 11, 20, 0), v(k * 13.6, 1, -4), 4, VERDID);
      }
      s.disc(v(0, 20, 5.8), v(0, 0, 1), 3, 1.2, 6, BRASS);
      s.disc(v(0, 20, 6.4), v(0, 0, 1), 2.3, .8, 6, CHALK);
      s.bone("dial", "foot", v(0, 20, 7));
      s.limb(v(0, 19.6, 7), v(0, 22, 7), .5, REDP);
      s.bone("wheel", "foot", v(0, 27, 0));
      s.limb(v(0, 25, 0), v(0, 30.4, 0), 2, STEEL);
      s.ring(v(0, 29, 0), UP, 14.6, 2, 2, 22, REDP, 0);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5;
         s.limb(round(a, 1.6, 28.4), round(a + .3, 8, 28), 1.5, REDP);
         s.limb(round(a + .3, 8, 28), round(a + .22, 14.2, 29), 1.5, REDP);
      }
      s.disc(v(0, 29, 0), UP, 3, 2.4, 6, BRASS);
      s.limb(v(0, 29, 14.6), v(0, 34, 14.6), 1.8, OLDBRASS);
   }

   // ---------------------------------------------------------------- the hall's machinery, in blocks

   /** Vents: x, height underfoot, z; the first seven in the west. */
   static final double[][] VENTS = {{-5, 0, 16}, {-40, 0, 2}, {-24, 0, -14}, {-50, 3, -36}, {-38, 3, -36}, {-20, 3, -34}, {-8, 3, -27},
      {5, 0, 9}, {40, 5, 2}, {24, 5, -14}, {50, 3, -36}, {38, 3, -36}, {20, 3, -34}, {8, 3, -27}};
   /** Lamps on chains: x, the lamp's height, z, how long the chain is. */
   static final double[][] LAMPS = {{-6, 9, 23, 29}, {6, 9, 23, 29}, {-30, 12, -33, 23}, {30, 12, -33, 23}, {-12, 11, -28, 27}, {12, 11, -28, 27}, {-54, 10, 20, 28}, {54, 10, 20, 28}};

   static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      piston(s, -1);
      piston(s, 1);
      beam(s);
      tower(s);
      main(s);
      header(s);
      gate(s);
      for (int i = 0; i < VENTS.length; i++) {
         vent(s, i);
      }
      for (int i = 0; i < LAMPS.length; i++) {
         lamp(s, i);
      }
      walls(s);
      watcher(s);
      for (int k = -1; k <= 1; k += 2) {
         lake(s, k);
         for (int i = 0; i < 3; i++) {
            s.bone("rip" + (k < 0 ? "W" : "E") + i, "root", v(k * 32, -5.9, -6));
            s.ring(v(k * 32, -5.92 + i * .02, -6), UP, 10, .34, .1, 40, i == 0 ? Floor06Pipe.SHINE : Floor06Pipe.SLUG, 0);
         }
      }
   }

   /** The fluid in a tank, just under its clear skin; the blocks below only give light. Its paler streaks turn round the piston. */
   private static void lake(SculptProps s, int k) {
      String side = k < 0 ? "W" : "E";
      s.bone("lake" + side, "root", v(k * 32, -7, -6));
      for (int i = -4; i < 4; i++) {
         for (int j = -4; j < 4; j++) {
            if (Math.hypot(i + .5, j + .5) < 4.6) {
               double x = k * 32 + i * 6, z = -6 + j * 6;
               s.box(x, -7.4, z, x + 6, -6.75, z + 6, Floor06Pipe.FLUID);
            }
         }
      }
      for (int layer = 0; layer < 2; layer++) {
         s.bone("swirl" + side + layer, "root", v(k * 32, -6.7, -6));
         for (int i = 0; i < 26; i++) {
            double r = 8.4 + 14.2 * hash(i, layer, 51), a = Math.PI * 2 * hash(i, layer, 52), wide = .1 + .3 * hash(i, layer, 53), long_ = (3 + 6 * hash(i, layer, 54)) / r;
            Mat m = i % 5 == 0 ? Floor06Pipe.SLUG : i % 3 == 0 ? Floor06Pipe.FOOT : PALEFLUID;
            for (int part = 0; part < 5; part++) {
               // thin at both ends, thick in the middle, drawn in towards the piston
               double p = a + long_ * part / 5, q = a + long_ * (part + 1.06) / 5, thick = wide * (part == 2 ? 1 : part % 4 == 0 ? .35 : .75);
               double y = -6.72 + layer * .16 + i * .003;
               s.bar(v(k * 32 + Math.cos(p) * (r - part * .12), y, -6 + Math.sin(p) * (r - part * .12)), v(k * 32 + Math.cos(q) * (r - (part + 1) * .12), y, -6 + Math.sin(q) * (r - (part + 1) * .12)), UP, .05, thick, m);
            }
         }
      }
   }

   private static void piston(SculptProps s, int k) {
      String side = k < 0 ? "W" : "E";
      double x = k * 32, z = -6, foot = k < 0 ? 0 : 5;
      // the fluid under the plunger: stretched as it moves
      s.bone("flu" + side, "root", v(x, -7, z));
      s.disc(v(x, -.3, z), UP, 6.1, 13.4, 8, Floor06Pipe.FLUID);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i + hash(i, 4, 4) * .5) / 10, y = -6 + 5 * hash(i, 1, 4);
         s.limb(v(x + Math.cos(a) * 6.12, y, z + Math.sin(a) * 6.12), v(x + Math.cos(a) * 6.12, y + 3 + 5 * hash(i, 2, 4), z + Math.sin(a) * 6.12), .16, i % 3 == 0 ? Floor06Pipe.SLUG : PALEFLUID);
      }
      for (int i = 0; i < 4; i++) {
         s.bone("bub" + side + i, "root", v(x, -6, z));
         for (int j = 0; j < 5; j++) {
            double a = 6.28 * hash(i, j, 21), r = 6.25;
            s.disc(v(x + Math.cos(a) * r, -6 + 2.4 * hash(j, i, 22), z + Math.sin(a) * r), v(Math.cos(a), 0, Math.sin(a)), .1 + .16 * hash(i, j, 23), .12, 3, Floor06Pipe.SHINE);
         }
      }
      s.bone("plu" + side, "root", v(x, 7.6, z));
      s.disc(v(x, 7, z), UP, 6.25, 1.2, 8, OLDBRASS);
      s.disc(v(x, 7.9, z), UP, 6.3, .7, 8, LEATHER);
      s.disc(v(x, 8.5, z), UP, 6.2, .6, 8, BRASS);
      s.disc(v(x, 9.1, z), UP, 4.4, .8, 7, OLDBRASS);
      s.disc(v(x, 9.8, z), UP, 2.2, 1, 6, BRASS);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.limb(v(x + Math.cos(a) * 5.2, 8.6, z + Math.sin(a) * 5.2), v(x + Math.cos(a) * 1.6, 10.4, z + Math.sin(a) * 1.6), .42, BRASS);
      }
      Floor06Pipe.round(s, v(x, 9, z), v(x, 28.4, z), 1.15, STEEL);
      s.disc(v(x, 28.6, z), UP, 1.1, 1, 5, BRASS);
      for (int j = -1; j <= 1; j += 2) {
         s.bar(v(x, 28.4, z + j * 1.9), v(x, 31, z + j * 1.9), v(1, 0, 0), 1.5, .5, OLDBRASS);
      }
      s.limb(v(x, 28.7, z - 2.1), v(x, 28.7, z + 2.1), .8, OLDBRASS);
      // what binds the glass
      s.bone("cage" + side, "root", v(x, 8, z));
      for (double y : new double[] {foot + .45, foot + .45 + (18.6 - foot) / 3, foot + .45 + (18.6 - foot) * 2 / 3, 19.2}) {
         s.ring(v(x, y, z), UP, 7.95, .5, .8, 28, BRASS, 0);
         s.ring(v(x, y + .58, z), UP, 7.85, .4, .22, 28, OLDBRASS, 0);
         for (int i = 0; i < 14; i++) {
            double a = Math.PI * 2 * (i + .5) / 14;
            s.limb(v(x + Math.cos(a) * 8.1, y, z + Math.sin(a) * 8.1), v(x + Math.cos(a) * 8.4, y, z + Math.sin(a) * 8.4), .26, OLDBRASS);
         }
      }
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(x + c * 7.85, foot, z + q * 7.85), v(x + c * 7.85, 20, z + q * 7.85), v(-q, 0, c), .4, .34, i % 2 == 0 ? VERDI : OLDBRASS);
      }
      s.bone("lid" + side, "root", v(x, 21, z));
      s.ring(v(x, 20.6, z), UP, 8.6, 1, 1.3, 28, BRASS, 0);
      s.disc(v(x, 21.3, z), UP, 7.6, .5, 9, VERDI);
      s.disc(v(x, 21.8, z), UP, 4.8, .7, 8, OLDBRASS);
      s.ring(v(x, 22.3, z), UP, 1.6, 1.1, 1.6, 12, BRASS, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         s.disc(v(x + Math.cos(a) * 6.4, 21.8, z + Math.sin(a) * 6.4), UP, .34, .7, 3, BRASS);
         s.bar(v(x + Math.cos(a) * 7.4, 21.5, z + Math.sin(a) * 7.4), v(x + Math.cos(a) * 2.6, 22.4, z + Math.sin(a) * 2.6), v(-Math.sin(a), 0, Math.cos(a)), .32, .5, VERDID);
      }
      // up and over to the header: here alone the violet climbs
      double[] a = v(x - k * 4.4, 21.4, z - 2.8), b = v(x - k * 4.4, 26.6, z - 6), c = v(x - k * 4.4, 27, -37.2);
      s.bone("riser" + side, "root", v(a[0], 26, -20));
      Floor06Pipe.pipe(s, a, b, 2);
      Floor06Pipe.pipe(s, b, c, 2);
      s.disc(b, v(1, 0, 0), 1.5, 2.5, 6, BRASS);
      s.disc(b, v(1, 0, 0), .8, 3, 5, OLDBRASS);
      Floor06Pipe.slug(s, "up" + side, "root", b, c, 2);
   }

   private static void beam(SculptProps s) {
      double z = -6;
      s.bone("beam", "root", v(0, 30, z));
      for (int f = -1; f <= 1; f += 2) {
         double q = z + f * 1.25;
         for (int k = -1; k <= 1; k += 2) {
            // chords bowed like a fish's back, lattice between
            double[] top = v(0, 33.4, q), low = v(0, 26.8, q);
            for (int i = 1; i <= 6; i++) {
               double t = i / 6.0, h = 3.4 * (1 - t * t) + .9;
               double[] nt = v(k * 36 * t, 30 + h, q), nl = v(k * 36 * t, 30 - h, q);
               s.bar(top, nt, v(0, 0, 1), .8, .7, VERDI);
               s.bar(low, nl, v(0, 0, 1), .8, .7, VERDI);
               s.bar(v(top[0], top[1] + .45, q), v(nt[0], nt[1] + .45, q), v(0, 0, 1), 1.1, .22, BRASS);
               s.bar(v(low[0], low[1] - .45, q), v(nl[0], nl[1] - .45, q), v(0, 0, 1), 1.1, .22, OLDBRASS);
               if (i < 6) {
                  s.limb(nt, nl, .5, VERDID);
               }
               if (i > 1) {
                  s.bar(top, nl, v(0, 0, 1), .3, .4, VERDID);
                  s.bar(low, nt, v(0, 0, 1), .3, .3, VERDID);
                  if (i < 6) {
                     s.ring(v(k * 36 * (t - 1 / 12.0), 30, q + f * .25), v(0, 0, 1), h * .5, .24, .3, 12, i % 2 == 0 ? OLDBRASS : BRASS, 0);
                  }
               }
               top = nt;
               low = nl;
            }
            s.disc(v(k * 32, 30, q), v(0, 0, 1), 1.7, .9, 7, BRASS);
            s.disc(v(k * 36, 30, q), v(0, 0, 1), 1.2, .8, 6, OLDBRASS);
         }
         s.disc(v(0, 30, q + f * .5), v(0, 0, 1), 3.4, .8, 9, OLDBRASS);
         s.ring(v(0, 30, q + f * .8), v(0, 0, 1), 3.2, .6, .7, 22, BRASS, 0);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3;
            s.bar(v(Math.cos(a), 30 + Math.sin(a), q + f * 1.05), v(Math.cos(a) * 2.9, 30 + Math.sin(a) * 2.9, q + f * .95), v(0, 0, 1), .3, .6, BRASS);
         }
      }
      for (int i = -5; i <= 5; i++) {
         if (i != 0) {
            s.limb(v(i * 6, 30.4, z - 1.3), v(i * 6, 30.4, z + 1.3), .5, OLDBRASS);
         }
      }
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 32, 30, z - 2.4), v(k * 32, 30, z + 2.4), 1.1, STEEL);
      }
      s.disc(v(0, 30, z), v(0, 0, 1), 1.5, 8.4, 7, STEEL);
      for (int f = -1; f <= 1; f += 2) {
         s.disc(v(0, 30, z + f * 4.3), v(0, 0, 1), 2, .8, 7, BRASS);
      }
   }

   private static void tower(SculptProps s) {
      s.bone("tower", "root", v(0, 20, -6));
      for (int f = -1; f <= 1; f += 2) {
         double zl = -6 + f * 6, zh = -6 + f * 3.2;
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * 5.6, 15.4, zl), v(-k * 3.4, 23, -6 + f * 4.5), v(0, 0, 1), .5, .5, VERDID);
            s.bar(v(k * 4.2, 21.6, -6 + f * 4.7), v(-k * 2.4, 28, zh), v(0, 0, 1), .45, .45, VERDID);
            s.bar(v(k * 6, 15.4, zl), v(k * 3.4, 23, -6 - f * 4.5), v(1, 0, 0), .45, .45, VERDID);
            // brackets that make an arch between the legs
            for (int i = 0; i < 5; i++) {
               double a = Math.PI / 2 * i / 5, b = Math.PI / 2 * (i + 1) / 5, r = 4.2;
               s.bar(v(k * (4.6 - r + r * Math.cos(a)), 9.6 + r * Math.sin(a), zl), v(k * (4.6 - r + r * Math.cos(b)), 9.6 + r * Math.sin(b), zl), v(0, 0, 1), .7, .45, BRASS);
               s.bar(v(k * 6, 9.6 + r * Math.sin(a), zl - f * (1.7 + r - r * Math.cos(a) - .3)), v(k * 6, 9.6 + r * Math.sin(b), zl - f * (1.7 + r - r * Math.cos(b) - .3)), v(1, 0, 0), .7, .45, BRASS);
            }
            s.ring(v(k * 3.4, 12.6, zl + f * .3), v(0, 0, 1), .8, .22, .3, 12, OLDBRASS, 0);
            // feet
            for (int i = 0; i < 4; i++) {
               double bx = k * 6 + (i < 2 ? -1.2 : 1.2), bz = zl + (i % 2 == 0 ? -1.2 : 1.2);
               s.disc(v(bx, 1.15, bz), UP, .28, .4, 3, BRASS);
            }
         }
         s.disc(v(0, 14.7, zl + f * 1.75), v(0, 0, 1), 1.7, .5, 7, BRASS);
         s.ring(v(0, 14.7, zl + f * 1.95), v(0, 0, 1), 1.6, .3, .4, 16, OLDBRASS, 0);
         s.disc(v(0, 14.7, zl + f * 2), v(0, 0, 1), 1.1, .3, 6, Floor06Pipe.SLUG);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone("dial" + (k < 0 ? "W" : "E"), "root", v(k * 6, 4, 1.8));
         s.disc(v(k * 6, 4, 1.7), v(0, 0, 1), .8, .3, 7, BRASS);
         s.disc(v(k * 6, 4, 1.8), v(0, 0, 1), .62, .3, 7, CHALK);
         s.bone("needle" + (k < 0 ? "W" : "E"), "root", v(k * 6, 4, 2));
         s.limb(v(k * 6, 3.85, 2), v(k * 6, 4.5, 2), .08, REDP);
      }
   }

   private static void main(SculptProps s) {
      double z = -42;
      s.bone("main", "root", v(0, -8, z));
      s.disc(v(0, 7.6, z), UP, 3.25, 31, 8, Floor06Pipe.FLUID);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (.05 + .9 * (i + hash(i, 7, 7) * .5) / 9), y = -6 + 20 * hash(i, 8, 7);
         s.limb(v(Math.cos(a) * 3.3, y, z + Math.sin(a) * 3.3), v(Math.cos(a) * 3.3, y + 5 + 6 * hash(i, 9, 7), z + Math.sin(a) * 3.3), .13, i % 3 == 0 ? Floor06Pipe.SHINE : PALEFLUID);
      }
      for (int i = 0; i < 4; i++) {
         s.bone("fall" + i, "root", v(0, 22, z));
         s.disc(v(0, 22, z), UP, 3.38, 1, 8, Floor06Pipe.SLUG);
         s.disc(v(0, 22.4, z), UP, 3.33, 2.6, 8, PALEFLUID);
      }
      s.bone("mainb", "root", v(0, 10, z));
      s.ring(v(0, 3.5, z), UP, 5.5, 1.6, 1, 28, BRASS, 0);
      s.ring(v(0, 4.2, z), UP, 5, .9, .7, 28, OLDBRASS, 0);
      for (int i = 0; i < 3; i++) {
         double y = 9 + i * 5.6;
         s.ring(v(0, y, z), UP, 4.95, .5, .9, 24, BRASS, 0);
         s.ring(v(0, y + .7, z), UP, 4.8, .4, .3, 24, OLDBRASS, 0);
      }
      s.ring(v(0, 23.4, z), UP, 5.2, 1, 1.4, 28, BRASS, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 4.9, 4, z + q * 4.9), v(c * 4.9, 23, z + q * 4.9), v(-q, 0, c), .34, .3, i % 2 == 0 ? VERDI : OLDBRASS);
         s.disc(v(c * 5.6, 4.15, z + q * 5.6), UP, .3, .5, 3, OLDBRASS);
      }
      // a wheel on the collar that only one hand here can turn
      s.bone("great", "root", v(0, 5.6, -35.8));
      s.ring(v(0, 5.6, -35.8), v(0, 0, 1), 1.5, .26, .26, 18, REDP, 0);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5;
         s.limb(v(0, 5.6, -35.8), v(Math.sin(a) * 1.5, 5.6 + Math.cos(a) * 1.5, -35.8), .2, REDP);
      }
      s.disc(v(0, 5.6, -36.2), v(0, 0, 1), .4, 1.3, 5, BRASS);
   }

   private static void header(SculptProps s) {
      s.bone("head", "root", v(0, 26.4, -40));
      for (int i = 0; i < 6; i++) {
         double x = -35.2 + i * 11.75;
         s.box(x, 25.05, -41.4, x + 11.74, 28.4, -38.7, Floor06Pipe.FLUID);
      }
      s.box(-35.2, 28.4, -41.4, 35.2, 28.55, -38.7, Floor06Pipe.SLUG);
      for (int i = -4; i <= 3; i++) {
         double x = i * 9 + 4.5;
         s.bone("strap" + i, "root", v(x, 27, -38));
         s.box(x - .45, 23.7, -37.55, x + .45, 30.5, -37.2, BRASS);
         s.box(x - .7, 23.4, -37.7, x + .7, 24.3, -37, OLDBRASS);
         s.box(x - .7, 29.8, -37.7, x + .7, 30.7, -37, OLDBRASS);
         s.bar(v(x, 23.6, -37.6), v(x, 18.6, -41.8), v(1, 0, 0), .7, .6, VERDI);
         s.ring(v(x, 21.9, -39.6), v(1, 0, 0), .9, .22, .3, 12, OLDBRASS, 0);
      }
      s.bone("rails", "root", v(0, 27, -37.4));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k < 0 ? -36.4 : 4, 30.1, -37.45, k < 0 ? -4 : 36.4, 30.5, -37.05, BRASS);
         s.box(k < 0 ? -36.4 : 4, 23.6, -37.45, k < 0 ? -4 : 36.4, 24, -37.05, BRASS);
      }
      // the pulse gauge
      double z = -36.7;
      s.bone("pulse", "root", v(0, 27, z));
      s.disc(v(0, 27, z - .3), v(0, 0, 1), 3.9, .4, 10, OLDBRASS);
      s.disc(v(0, 27, z), v(0, 0, 1), 3.4, .3, 10, CHALK);
      s.ring(v(0, 27, z + .15), v(0, 0, 1), 3.75, .5, .6, 32, BRASS, 0);
      for (int i = 0; i <= 12; i++) {
         double a = Math.toRadians(-120 + i * 20), r = i % 3 == 0 ? 2.3 : 2.7;
         s.limb(v(Math.sin(a) * r, 27 + Math.cos(a) * r, z + .2), v(Math.sin(a) * 3.15, 27 + Math.cos(a) * 3.15, z + .2), i % 3 == 0 ? .22 : .12, i == 2 ? REDP : IRON);
      }
      s.disc(v(0, 25, z + .15), v(0, 0, 1), .8, .3, 6, VIAL);
      s.bone("hand", "root", v(0, 27, z + .35));
      s.shard(v(0, 26.2, z + .4), v(0, 30, z + .4), .3, IRON);
      s.disc(v(0, 27, z + .5), v(0, 0, 1), .42, .3, 6, BRASS);
   }

   private static void gate(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         String side = k < 0 ? "W" : "E";
         double x = k * 12.4, y = 4.4, z = 35;
         s.bone("fly" + side, "root", v(x, y, z));
         s.ring(v(x, y, z), v(1, 0, 0), 4.2, .7, .9, 30, OLDBRASS, 0);
         s.ring(v(x, y, z), v(1, 0, 0), 3.7, .3, 1.1, 30, BRASS, 0);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3;
            s.bar(v(x, y, z), v(x, y + Math.sin(a) * 3.8, z + Math.cos(a) * 3.8), v(1, 0, 0), .4, .55, VERDI);
            s.disc(v(x, y + Math.sin(a + .52) * 4.2, z + Math.cos(a + .52) * 4.2), v(1, 0, 0), .32, 1.2, 4, BRASS);
         }
         s.disc(v(x, y, z), v(1, 0, 0), .95, 1.3, 7, BRASS);
         s.bone("stand" + side, "root", v(x, 2, z));
         for (int f = -1; f <= 1; f += 2) {
            s.bar(v(x - k * .8, y, z), v(x - k * .8, 0, z + f * 2.6), v(1, 0, 0), .35, .5, VERDID);
         }
         s.disc(v(x - k * .85, y, z), v(1, 0, 0), .7, .5, 6, OLDBRASS);
         s.bar(v(x - k * .8, 1.6, z - 1.7), v(x - k * .8, 1.6, z + 1.7), v(1, 0, 0), .3, .35, VERDID);
         // gears over the gate, and the gate's arch
         s.bone("cog" + side, "root", v(k * 9.6, 11.4, 27.2));
         s.at(k * 9.6, 11.4, 27.2, 0, 2.6);
         s.gear(v(0, 0, 0), v(0, 0, 1), 10, k < 0 ? OLDBRASS : BRASS);
         s.blocksAt(0, 0, 0, 0);
         s.bone("arch", "root", v(0, 11, 27.4));
         s.bar(v(k * 13.2, 0, 27.4), v(k * 13.2, 8, 27.4), v(1, 0, 0), .9, .6, BRASS);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI / 2 * i / 6, b = Math.PI / 2 * (i + 1) / 6;
            s.bar(v(k * 13.2 * Math.cos(a), 8 + 5 * Math.sin(a), 27.4), v(k * 13.2 * Math.cos(b), 8 + 5 * Math.sin(b), 27.4), v(0, 0, 1), .6, .8, BRASS);
            s.bar(v(k * 12.6 * Math.cos(a), 7.8 + 4.6 * Math.sin(a), 27.4), v(k * 12.6 * Math.cos(b), 7.8 + 4.6 * Math.sin(b), 27.4), v(0, 0, 1), .8, .3, VERDI);
         }
      }
      s.disc(v(0, 13, 27.3), v(0, 0, 1), 1.3, .7, 7, OLDBRASS);
      s.disc(v(0, 13, 27.4), v(0, 0, 1), .85, .8, 6, VIAL);
   }

   private static void vent(SculptProps s, int i) {
      double x = VENTS[i][0], y = VENTS[i][1], z = VENTS[i][2];
      s.bone("vent" + i, "root", v(x, y, z));
      for (int k = -1; k <= 1; k += 2) {
         s.box(x + k * 1.38 - .14, y, z - 1.5, x + k * 1.38 + .14, y + .13, z + 1.5, OLDBRASS);
         s.box(x - 1.26, y, z + k * 1.38 - .14, x + 1.26, y + .12, z + k * 1.38 + .14, OLDBRASS);
         for (int j = -1; j <= 1; j += 2) {
            s.disc(v(x + k * 1.38, y + .14, z + j * 1.38), UP, .16, .1, 3, BRASS);
         }
      }
      s.box(x - 1.24, y, z - 1.24, x + 1.24, y + .02, z + 1.24, DARKIN);
      for (int j = 0; j < 3; j++) {
         double q = z - .8 + j * .8;
         s.bone("slot" + i, "vent" + i, v(x, y, z));
         s.box(x - 1.1, y, q - .12, x + 1.1, y + .05, q + .12, PALEFLUID);
         s.bone("hot" + i, "vent" + i, v(x, y, z));
         s.box(x - 1.15, y, q - .17, x + 1.15, y + .07, q + .17, HOT);
      }
      for (int j = 0; j < 4; j++) {
         s.bone("flap" + i + "_" + j, "vent" + i, v(x, y + .08, z - 1.2 + j * .8));
         s.box(x - 1.2, y + .06, z - 1.2 + j * .8 - .2, x + 1.2, y + .12, z - 1.2 + j * .8 + .2, j % 2 == 0 ? BRASS : OLDBRASS);
      }
   }

   private static void lamp(SculptProps s, int i) {
      double x = LAMPS[i][0], y = LAMPS[i][1], z = LAMPS[i][2], up = LAMPS[i][3];
      s.bone("lamp" + i, "root", v(x, y + up, z));
      for (int j = 0; j * 1.1 < up - 1.6; j++) {
         s.bar(v(x, y + 1.6 + j * 1.1, z), v(x, y + 2.5 + j * 1.1, z), (j & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .34, .12, IRON);
      }
      s.disc(v(x, y + 1.3, z), UP, .5, .5, 5, BRASS);
      s.disc(v(x, y + .8, z), UP, 1.1, .3, 7, VERDI);
      s.disc(v(x, y + .55, z), UP, 1.5, .22, 7, VERDID);
      s.disc(v(x, y, z), UP, .6, .9, 5, LAMP);
      s.ring(v(x, y - .5, z), UP, .85, .2, .2, 12, BRASS, 0);
      for (int j = 0; j < 4; j++) {
         double a = Math.PI / 2 * (j + .5);
         s.limb(v(x + Math.cos(a) * .85, y - .5, z + Math.sin(a) * .85), v(x + Math.cos(a) * 1.1, y + .6, z + Math.sin(a) * 1.1), .13, BRASS);
      }
      s.shard(v(x, y - .5, z), v(x, y - 1.3, z), .22, BRASS);
   }

   private static void walls(SculptProps s) {
      // drops down the side walls, and one long run at the south: all going down
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 2; i++) {
            double z = i == 0 ? -15 : 15, x = k * 61.4;
            s.bone("drop" + k + i, "root", v(x, 14, z));
            Floor06Pipe.pipe(s, v(x, 31, z), v(x, .1, z), .8);
            Floor06Pipe.pipe(s, v(x + k * 1.6, 31.2, z), v(x - k * .3, 31.2, z), .8);
            s.disc(v(x, 31.2, z), v(0, 0, 1), .7, 1.1, 6, BRASS);
            s.disc(v(x + k * 1.45, 31.2, z), v(1, 0, 0), .85, .3, 7, OLDBRASS);
            Floor06Pipe.slug(s, "run" + (k + 1 + i), "root", v(x, 31, z), v(x, .1, z), .8);
         }
         s.bone("south" + k, "root", v(k * 36, 14, 26));
         Floor06Pipe.pipe(s, v(k * 16, 22, 26.2), v(k * 34, 18, 26.2), .8, 1.4, true);
         Floor06Pipe.pipe(s, v(k * 34, 18, 26.2), v(k * 58, 12, 26.2), .8, 1.8, true);
         s.disc(v(k * 34, 18, 26.2), v(0, 0, 1), .8, 1.1, 5, BRASS);
         // out of the wall at the top, and into it at the end
         for (double[] end : new double[][] {{16, 22}, {58, 12}}) {
            Floor06Pipe.pipe(s, v(k * end[0], end[1], end[0] < 20 ? 27.8 : 25.9), v(k * end[0], end[1], end[0] < 20 ? 25.9 : 27.8), .8);
            s.disc(v(k * end[0], end[1], 26.2), v(1, 0, 0), .7, 1.1, 6, BRASS);
            s.disc(v(k * end[0], end[1], 27.4), v(0, 0, 1), .85, .3, 7, OLDBRASS);
         }
         // the gallery's ladder, broken off
         s.bone("ladder" + k, "root", v(k * 58.6, 12, -4));
         for (int f = -1; f <= 1; f += 2) {
            s.limb(v(k * 58.7, 13.4, -4 + f * .5), v(k * 58.3, f < 0 ? 8.6 : 9.7, -4 + f * .6), .16, IRON);
         }
         for (int i = 0; i < 4; i++) {
            s.limb(v(k * (58.65 - i * .1), 13 - i, -4.5), v(k * (58.65 - i * .1), 13 - i - (i == 3 ? .7 : 0), -3.5), .13, IRON);
         }
      }
   }

   /** Someone sat here and counted. */
   private static void watcher(SculptProps s) {
      s.bone("chair", "root", v(12, 4, -40));
      s.at(12, 3, -39.6, 205, 1);
      for (int i = 0; i < 4; i++) {
         double x = i < 2 ? -6 : 6, z = i % 2 == 0 ? -6 : 6;
         s.limb(v(x, 9, z * .9), v(x * 1.12, 0, z * 1.1), 1.7, OAK);
         if (z < 0) {
            s.limb(v(x, 9, z * .9), v(x * 1.05, 24, z * 1.3), 1.6, OAK);
         } else {
            s.limb(v(x, 9, z * .9), v(x, 15, z * .8), 1.4, OAK);
            s.bar(v(x, 15.4, 6), v(x * 1.02, 15.6, -7), v(1, 0, 0), 2, 1, OAK);
         }
      }
      s.bar(v(0, 9.4, -6.6), v(0, 9, 7), v(1, 0, 0), 13.6, 1.4, SPRUCE);
      s.bar(v(0, 10.4, -5), v(0, 10.1, 5.4), v(1, 0, 0), 10.6, 1, LEATHER);
      for (int i = 0; i < 4; i++) {
         s.limb(v(-4.4 + i * 2.9, 10, -6.4), v(-4.7 + i * 3.1, 22, -7.7), 1, i == 2 ? OAK : SPRUCE);
      }
      s.bar(v(-7, 23, -7.9), v(7, 23.4, -7.9), v(0, 1, 0), 3, 1.2, OAK);
      s.at(14.4, 3, -40.6, 12, 1);
      s.disc(v(0, 9, 0), UP, 6, 1, 6, OAK);
      s.limb(v(0, 0, 0), v(0, 9, 0), 1.7, OAK);
      s.disc(v(0, .6, 0), UP, 3.6, 1.2, 5, OAK);
      s.disc(v(-1.8, 10.2, -1), UP, 1.8, 1.4, 5, BRASS);
      s.disc(v(-1.8, 12.4, -1), UP, 1.3, 3.2, 4, LAMP);
      s.disc(v(-1.8, 14.6, -1), UP, 1.7, .8, 5, BRASS);
      s.ring(v(-1.8, 15.8, -1), v(0, 0, 1), 1.1, .3, .3, 8, BRASS, 0);
      s.disc(v(2.8, 10.6, 1.4), UP, 1.1, 2, 5, CHALK);
      s.ring(v(4.2, 10.7, 1.4), v(0, 0, 1), .6, .3, .3, 6, CHALK, 0);
      // strokes in fives, as high as a seated arm can reach
      s.blocksAt(0, 0, 0, 0);
      s.bone("tally", "root", v(14, 5, -42.4));
      for (int row = 0; row < 7; row++) {
         for (int i = 0; i < 16; i++) {
            if (hash(row, i, 31) < .1) {
               continue;
            }
            double x = 8.4 + i * .74, y = 3.5 + row * .52;
            for (int j = 0; j < 4; j++) {
               double lean = .05 * (hash(i, j, row) - .5);
               s.bar(v(x + j * .12, y, -42.46), v(x + j * .12 + lean, y + .36, -42.46), v(1, 0, 0), .035, .03, CHALK);
            }
            s.bar(v(x - .07, y + .06, -42.455), v(x + .44, y + .3, -42.455), v(0, 1, 0), .035, .03, CHALK);
         }
      }
   }
}
