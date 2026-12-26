package com.sololeveling;

import static com.sololeveling.Sculpt.*;

/**
 * What floor 19 is carved of (docs/floors/19-last-corridor.md, sections 5 and 6): those who hold it and the things that
 * come and go. What stands or drifts there all the time is in {@link Floor19Hall}; how all of it moves, in {@code client.Floor19Art}.
 */
final class Floor19Shapes {
   /** The sky, where a neck or a wrist should be. It shines so little that it reads as depth. */
   static final Mat SKY = mat(GLOW, .6, 0, 0x1C1038), STAR = mat(GLOW, 3, 0, 0xE9DEFF);
   static final Mat MILK = mat(GLOW, 3, 0, 0xfff0c4), PAPER = mat(CLOTH, 0, 0, 0xe9dfc4, 0xddd2b4, 0xf2ead4), OLDPAPER = mat(CLOTH, 0, 0, 0xc4b48e, 0xb5a57f, 0xd0c29f), INK = mat(CLOTH, 0, 0, 0x16141c, 0x100f16),
      FIGURE = mat(GLOW, 1.2, 0, 0xffdf9c), BRIGHT = mat(METAL, .2, .9, 0xffd268, 0xf2bf4c, 0xffe08c), GREENSHADE = mat(METAL, .2, .6, 0x1f5a44, 0x1a4c3a, 0x276a50), HOLLOW = mat(CLOTH, 0, 0, 0x07070a);
   /** Warnings: amber can be parried, white cannot. */
   static final int AMBER_LINE = 0, WHITE_LINE = 1;
   static final Mat[] LINES = {mat(GLOW, 4, 0, 0xffd080), mat(GLOW, 4, 0, 0xffffff)};
   private static final String[] COLOURS = {"a", "w"};
   private static final Mat TRAVEL = mat(CLOTH, 0, 0, 0x1B1A22, 0x16151C, 0x22212B), TRAVEL2 = mat(CLOTH, 0, 0, 0x2B2935, 0x25232E, 0x33303F), VEIL = mat(CLOTH, .1, 0, 0x34313F, 0x2C2936, 0x3C3949), GLOVE = mat(CLOTH, 0, 0, 0x3A3036, 0x31282D),
      RIBBON = mat(CLOTH, 0, 0, 0x6A5E80, 0x5C5170), PETAL = mat(CLOTH, .1, 0, 0xF3EFE6, 0xE6E0D4, 0xFFFCF4), STEM = mat(CLOTH, 0, 0, 0x47633F, 0x3A5434);
   private static final Mat BOTTLE = mat(METAL, .1, .9, 0x9FA8B8, 0x8E97A8, 0xB2BBCA), DRIP = mat(GLOW, 1.6, 0, 0xA66BF2), NIGHTSHIRT = mat(CLOTH, 0, 0, 0xBDB6AA, 0xAEA79B, 0xCBC4B8);
   private static final Mat BACK = mat(CLOTH, 0, 0, 0x2E2A30, 0x262329, 0x38333A), HIDE = mat(CLOTH, 0, 0, 0x544A48, 0x493F3E, 0x5F5553), VELVET = mat(CLOTH, .1, 0, 0x7A1C28, 0x6C1722, 0x8A2431);
   static final Mat PITCH = mat(CLOTH, 0, 0, 0x050407, 0x070609, 0x030305), RIM = mat(GLOW, 2, 0, 0xC4ADF2);

   private Floor19Shapes() {
   }

   static void make(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "hall" -> Floor19Hall.hall(s);
         case "bell" -> bell(s);
         case "board" -> board(s);
         case "visitor" -> visitor(s);
         case "feeder" -> feeder(s);
         case "bearer" -> bearer(s);
         case "shade", "twin" -> shade(s);
         case "hose" -> tether(s);
         case "runners" -> runners(s);
         case "home" -> home(s);
         case "arc" -> arc(s);
         case "line" -> line(s, 1.3);
         case "beam" -> line(s, 2.16);
         case "ring" -> round(s);
         case "petals" -> petals(s);
         case "drop" -> drop(s);
         case "wet" -> wet(s);
         case "bunch" -> {
            s.bone("bunch", "root", v(0, 0, 0));
            bunch(s, 0, 2.6, -3, true);
         }
         default -> {
         }
      }
   }

   /** A gap in somebody: the sky with a few stars, about a middle, this wide, high and deep. */
   private static void gap(SculptProps s, double x, double y, double z, double wide, double high, double deep, int seed) {
      s.box(x - wide / 2, y - high / 2, z - deep / 2, x + wide / 2, y + high / 2, z + deep / 2, SKY);
      for (int i = 0; i < 5; i++) {
         double a = hash(i, seed, 1) - .5, b = (hash(i, seed, 2) - .5) * .7, d = .16 + .16 * hash(i, seed, 3);
         boolean side = i > 2;
         double e = i % 2 == 0 ? 1 : -1, px = side ? x + e * wide / 2 : x + a * wide * .85, pz = side ? z + a * deep * .85 : z + e * deep / 2, py = y + b * high;
         s.box(px - d, py - d, pz - d, px + d, py + d, pz + d, STAR);
      }
   }

   // ================================================================ the Visitor: 35 high

   private static void visitor(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("hips", "all", v(0, 16, 0));
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] hip = v(e * 2, 15.6, 0), knee = v(e * 2.1, 8.4, .5), foot = v(e * 2.1, 1.4, -.2);
         s.bone("leg" + side, "hips", hip);
         s.limb(hip, knee, 2.7, TRAVEL);
         s.bone("shin" + side, "leg" + side, knee);
         s.limb(knee, foot, 2.2, TRAVEL);
         s.bar(v(e * 2.1, 7, .2), v(e * 2.1, 1.2, -.2), v(1, 0, 0), 2.7, 2.7, INK);
         s.bar(v(e * 2.1, .9, -1.6), v(e * 2.1, .7, 3.4), v(1, 0, 0), 2.2, 1.6, INK);
         s.box(e * 2.1 - .9, 0, -1.8, e * 2.1 + .9, 1, -.4, TRAVEL2);
         s.box(e * 2.1 - 1.4, 6.6, -1.3, e * 2.1 + 1.4, 7.2, 1.7, OLDBRASS);
      }
      // the coat's skirts, in overlapping strips that swing by themselves
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i + .5) / 10, c = Math.cos(a), q = Math.sin(a);
         s.bone("tail" + i, "hips", v(c * 3.2, 16.6, q * 2.4));
         double low = 3 + 1.8 * hash(i, 3, 5);
         s.bar(v(c * 3.2, 17, q * 2.4), v(c * 4.5, 10, q * 3.7), v(-q, 0, c), 2.9, .8 + (i & 1) * .2, (i & 1) == 0 ? TRAVEL : TRAVEL2);
         s.bar(v(c * 4.4, 10.4, q * 3.6), v(c * 5.7, low, q * 5), v(-q, 0, c), 3.6, .7 + (i & 1) * .2, (i & 1) == 0 ? TRAVEL : TRAVEL2);
         s.bar(v(c * 5.7, low + .5, q * 5), v(c * 5.8, low - .5, q * 5.1), v(-q, 0, c), 3.7, 1.1, VEIL);
      }
      // the waist is not there
      s.bone("waist", "hips", v(0, 18, 0));
      gap(s, 0, 18, 0, 4.4, 3, 3.2, 3);
      s.bone("body", "hips", v(0, 19, 0));
      s.bar(v(0, 19, 0), v(0, 24, .1), v(1, 0, 0), 6, 4.4, TRAVEL);
      s.bar(v(0, 22.6, 0), v(0, 28, .2), v(1, 0, 0), 7.8, 5, TRAVEL);
      s.box(-3.4, 18.6, -2.5, 3.4, 19.8, 2.6, TRAVEL2);
      // lapels, a row of buttons, a cape over the shoulders
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * .7, 20, 2.5), v(e * 2.5, 27.6, 2.9), v(1, 0, 0), 1.9, .6, TRAVEL2);
         s.bar(v(e * 1.6, 28.4, 0), v(e * 5.8, 25.2, 0), v(0, 0, 1), 5.8, 1.4, TRAVEL2);
         s.bar(v(e * 5, 26.4, 0), v(e * 6.5, 21.4, 0), v(0, 0, 1), 5.6, 1, TRAVEL);
         s.bar(v(e * 1, 27.6, -2.4), v(e * 3, 20.6, -3.4), v(1, 0, 0), 3.8, .8, TRAVEL2);
         s.box(e * 1.5 - .4, 27, 2.4, e * 1.5 + .4, 30, 3.2, TRAVEL2);
      }
      for (int i = 0; i < 4; i++) {
         s.disc(v(.9, 20.4 + i * 1.7, 3), v(0, 0, 1), .38, .5, 3, OLDBRASS);
      }
      // the neck is not there either
      s.bone("head", "body", v(0, 28, 0));
      gap(s, 0, 29, 0, 2.4, 2.6, 2.4, 7);
      s.box(-1.9, 30, -1.9, 1.9, 33.2, 1.8, SKY);
      for (int i = 0; i < 6; i++) {
         double x = (hash(i, 9, 1) - .5) * 3.2, y = 30.4 + 2.4 * hash(i, 9, 2);
         s.box(x - .16, y - .16, 1.7, x + .16, y + .16, 2, STAR);
      }
      s.bone("hat", "head", v(0, 32.8, 0));
      s.disc(v(0, 33, 0), v(.06, 1, -.1), 6.4, .7, 9, TRAVEL2);
      s.disc(v(0, 33.3, 0), v(.06, 1, -.1), 5.7, .7, 8, TRAVEL);
      s.disc(v(0, 34.6, -.1), v(0, 1, 0), 2.9, 2.6, 7, TRAVEL);
      s.disc(v(0, 33.9, -.1), v(0, 1, 0), 3.1, .9, 7, RIBBON);
      s.bar(v(2.7, 34, 0), v(4.4, 34.6, -2.6), v(0, 1, 0), 1.6, .4, RIBBON);
      s.bar(v(2.7, 34, 0), v(3.8, 33.6, 2.2), v(0, 1, 0), 1.4, .4, RIBBON);
      // the veil: strips from the brim to the chest, open enough to see that there is nobody
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (i - .5) / 7.0, c = Math.cos(a), q = Math.sin(a);
         String bone = i < 3 ? "veil0" : i < 6 ? "veil1" : "veil2";
         s.bone(bone, "hat", v(0, 32.8, 0));
         s.bar(v(c * 4.1, 32.8, q * 4.1), v(c * 4, 26.2 - 1.2 * hash(i, 2, 2), q * 4.5), v(-q, 0, c), .95, .24, VEIL);
         s.bar(v(c * 4, 27.4, q * 4.4), v(c * 4.1, 26.4, q * 4.5), v(-q, 0, c), 1.5, .3, VEIL);
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 5, 26, 0), el = v(e * 6.4, 20.4, .6), wr = e < 0 ? v(-3, 19.4, 5) : v(6.4, 15.4, 3);
         s.bone("arm" + side, "body", sh);
         s.limb(sh, el, 2.8, TRAVEL);
         s.bone("fore" + side, "arm" + side, el);
         s.limb(el, mix(el, wr, .72), 2.5, TRAVEL);
         s.limb(mix(el, wr, .5), mix(el, wr, .74), 3.2, TRAVEL2);
         // the wrist: a hand's breadth of sky
         double[] m = mix(el, wr, .86);
         gap(s, m[0], m[1], m[2], 1.5, 1.5, 1.5, 11 + e);
         s.bone("hand" + side, "fore" + side, wr);
         s.disc(wr, v(1, 0, .2), 1.3, 1.9, 5, GLOVE);
         for (int i = 0; i < 4; i++) {
            double k = (i - 1.5) * .62;
            s.limb(v(wr[0] + k, wr[1] - .5, wr[2] + .7), v(wr[0] + k * 1.1, wr[1] - 1.6, wr[2] + 1.5), .6, GLOVE);
         }
      }
      s.bone("bunch", "handL", v(-1.6, 19, 6));
      bunch(s, -1.4, 18.4, 6, false);
      s.bone("cane", "handR", v(6.4, 15, 4));
      s.limb(v(6.4, 16.6, 4), v(6.7, .6, 4.4), .7, OAK);
      s.limb(v(6.7, 1.6, 4.4), v(6.7, .2, 4.4), .9, STEEL);
      s.disc(v(6.4, 14.4, 4), v(0, 1, 0), .8, .6, 4, OLDBRASS);
      s.disc(v(6.4, 17.4, 4), v(0, 1, 0), 1.1, 1.7, 5, BRASS);
      s.bone("knob", "cane", v(6.4, 17.4, 4));
      s.disc(v(6.4, 17.4, 4), v(0, 0, 1), 1.5, 1.5, 5, LINES[0]);
   }

   /** White flowers in paper. Standing up before somebody, or lying on the floor. */
   private static void bunch(SculptProps s, double x, double y, double z, boolean down) {
      double[] up = down ? v(0, .22, 1) : norm(v(.1, 1, .3)), side = v(1, 0, 0), out = norm(cross(side, up));
      double[] foot = v(x - up[0] * 3.4, y - up[1] * 3.4, z - up[2] * 3.4);
      for (int i = 0; i < 5; i++) {
         double k = (i - 2) * .5;
         s.limb(v(foot[0] + k, foot[1], foot[2]), v(x - k, y, z), .4, STEM);
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .3, c = Math.cos(a), q = Math.sin(a);
         double[] lo = v(x - up[0] * 2.4 + side[0] * c * .7, y - up[1] * 2.4 + out[1] * q * .7, z - up[2] * 2.4 + out[2] * q * .7);
         double[] hi = v(x + up[0] * 2.8 + side[0] * c * 2.9, y + up[1] * 2.8 + out[1] * q * 2.4, z + up[2] * 2.8 + out[2] * q * 2.4);
         s.bar(lo, hi, v(-q, out[1] * c, out[2] * c), 2.6, .3, i % 2 == 0 ? PAPER : OLDPAPER);
      }
      s.disc(v(x - up[0] * 1.6, y - up[1] * 1.6, z - up[2] * 1.6), up, 1.1, .9, 5, RIBBON);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = i == 0 ? 0 : 1.1 + (i % 3) * .7, c = Math.cos(a) * r, q = Math.sin(a) * r, h = 3.4 + (i % 2) * .7 - r * .15;
         double[] at = v(x + up[0] * h + side[0] * c, y + up[1] * h + out[1] * q, z + up[2] * h + out[2] * q);
         double[] n = norm(v(up[0] + side[0] * c * .3, up[1] + out[1] * q * .3, up[2] + out[2] * q * .3));
         s.disc(at, n, 1.15, .4, 3, PETAL);
         s.disc(v(at[0] + n[0] * .35, at[1] + n[1] * .35, at[2] + n[2] * .35), n, .65, .4, 3, i % 3 == 0 ? PAPER : PETAL);
         s.disc(v(at[0] + n[0] * .6, at[1] + n[1] * .6, at[2] + n[2] * .6), n, .26, .3, 2, BRASS);
      }
   }

   // ================================================================ the Feeder: 48 high

   private static void feeder(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("foot", "all", v(0, 3, 0));
      s.disc(v(0, 4.4, 0), v(0, 1, 0), 2.2, 2.6, 6, OLDBRASS);
      s.disc(v(0, 5.9, 0), v(0, 1, 0), 1.5, 1, 6, BRASS);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5 + Math.PI / 2, c = Math.cos(a), q = Math.sin(a);
         s.bone("foot", "all", null);
         s.limb(v(c * 1.4, 4.6, q * 1.4), v(c * 5, 4, q * 5), 1.1, BRASS);
         s.limb(v(c * 5, 4.1, q * 5), v(c * 6.6, 2.8, q * 6.6), 1, OLDBRASS);
         s.bone("wheel" + i, "foot", v(c * 6.6, 1.4, q * 6.6));
         s.disc(v(c * 6.6, 1.4, q * 6.6), v(-q, 0, c), 1.4, .8, 5, IRON);
         s.disc(v(c * 6.6, 1.4, q * 6.6), v(-q, 0, c), .6, 1.2, 3, GOLD);
      }
      s.bone("pole", "all", v(0, 5, 0));
      s.limb(v(0, 5, 0), v(0, 23, 0), 1.3, BRASS);
      s.disc(v(0, 12, 0), v(0, 1, 0), 1.3, 1.2, 5, OLDBRASS);
      s.disc(v(0, 21.6, 0), v(0, 1, 0), 1.5, 1.6, 6, OLDBRASS);
      s.limb(v(1.2, 21.6, 0), v(3.2, 21.6, 0), .7, GOLD);
      s.disc(v(3.2, 21.6, 0), v(1, 0, 0), .9, .5, 4, GOLD);
      // it is cut through here, and goes on above the gap
      gap(s, 0, 24.4, 0, 1.8, 2.8, 1.8, 21);
      s.bone("top", "pole", v(0, 25.6, 0));
      s.limb(v(0, 25.6, 0), v(0, 45, 0), 1.1, BRASS);
      s.disc(v(0, 26.2, 0), v(0, 1, 0), 1.3, 1, 5, OLDBRASS);
      s.disc(v(0, 45, 0), v(0, 1, 0), 1.6, 1.4, 6, OLDBRASS);
      s.limb(v(0, 45.4, 0), v(0, 48, 0), .7, GOLD);
      s.disc(v(0, 48, 0), v(0, 0, 1), .9, .5, 4, GOLD);
      s.bar(v(-10, 44, 0), v(10, 44, 0), v(0, 0, 1), 1.1, 1.1, BRASS);
      for (int e = -1; e <= 1; e += 2) {
         s.ring(v(e * 10.8, 45, 0), v(0, 0, 1), 1.3, .6, .7, 8, OLDBRASS, 0);
         // stays that hold the bar
         s.bar(v(e * 5, 43.6, 0), v(0, 38.6, 0), v(0, 0, 1), .6, .5, OLDBRASS);
      }
      // his nightshirt: one sleeve, still pinned up
      s.bone("sleeve", "top", v(1.6, 43.6, -.8));
      s.bar(v(1.6, 43.8, -.9), v(3, 35, -1.6), v(1, 0, 0), 3.8, 1.2, NIGHTSHIRT);
      s.bar(v(3, 35.6, -1.6), v(2.2, 28.6, -2.4), v(1, 0, 0), 3.4, 1.4, NIGHTSHIRT);
      s.bar(v(2.2, 29, -2.4), v(2.1, 27.4, -2.5), v(1, 0, 0), 4.2, 2, WHITECUFF);
      s.box(2.9, 27.8, -1.6, 3.5, 28.4, -1.2, GOLD);
      for (int i = 0; i < 3; i++) {
         s.bar(v(.4 + i * 1.2, 43.4, -.2), v(1.6 + i * 1.1, 34 - i, -.9), v(0, 0, 1), .5, .5, NIGHTSHIRT);
      }
      double[] xs = {-8.4, -3.6, 3.6, 8.4};
      for (int i = 0; i < 4; i++) {
         double x = xs[i];
         s.bone("bottle" + i, "top", v(x, 43.6, 0));
         s.limb(v(x, 43.8, 0), v(x, 42.4, 0), .5, STEEL);
         s.disc(v(x, 42.2, 0), v(0, 1, 0), 1.5, .8, 6, OLDBRASS);
         s.disc(v(x, 41, 0), v(0, 1, 0), 2, 1.6, 7, BOTTLE);
         for (int k = 0; k < 6; k++) {
            double a = Math.PI * 2 * (k + .5) / 6;
            s.limb(v(x + Math.cos(a) * 2.05, 41.4, Math.sin(a) * 2.05), v(x + Math.cos(a) * 2.05, 35.4, Math.sin(a) * 2.05), .4, BOTTLE);
         }
         s.disc(v(x, 35.2, 0), v(0, 1, 0), 2.05, .8, 7, BOTTLE);
         s.disc(v(x, 34.2, 0), v(0, 1, 0), 1.4, 1.4, 6, BOTTLE);
         s.disc(v(x, 33, 0), v(0, 1, 0), .9, 1.4, 5, BRASS);
         s.bone("juice" + i, "bottle" + i, v(x, 35.4, 0));
         s.disc(v(x, 38, 0), v(0, 1, 0), 1.75, 5.2, 6, DRIP);
         s.disc(v(x, 40.7, 0), v(0, 1, 0), 1.5, .4, 5, STAR);
         // and the tubes, that move like arms
         double out = x < 0 ? -1 : 1, z0 = i % 3 == 0 ? .8 : 1.6;
         double[] a = v(x, 32.6, 0), b = v(x + out * 2, 25, z0 + 1), c = v(x + out * 2.6, 17.6, z0 + 3.4), d = v(x + out * 1.4, 12, z0 + 7);
         String n = "tube" + i;
         s.bone(n, "bottle" + i, a);
         hose(s, a, b);
         s.bone(n + "b", n, b);
         hose(s, b, c);
         s.bone(n + "c", n + "b", c);
         hose(s, c, d);
         s.disc(d, v(d[0] - c[0], d[1] - c[1], d[2] - c[2]), 1, 1, 5, BRASS);
         double[] w = norm(sub(d, c));
         s.limb(d, v(d[0] + w[0] * 2.2, d[1] + w[1] * 2.2, d[2] + w[2] * 2.2), .9, BOTTLE);
         s.limb(v(d[0] + w[0] * 2, d[1] + w[1] * 2, d[2] + w[2] * 2), v(d[0] + w[0] * 6, d[1] + w[1] * 6, d[2] + w[2] * 6), .34, STEEL);
      }
      // the drops that rise before they fall
      for (int i = 0; i < 4; i++) {
         s.bone("bead" + i, "top", v(xs[i], 45.6, 0));
         s.disc(v(xs[i], 45.6, 0), v(0, 1, 0), 1, 1.7, 4, DRIP);
         s.shard(v(xs[i], 46, 0), v(xs[i], 48.4, 0), .9, DRIP);
      }
   }

   private static final Mat WHITECUFF = mat(CLOTH, 0, 0, 0xD8D2C6, 0xCAC4B8);

   private static void hose(SculptProps s, double[] a, double[] b) {
      double[] m = mix(a, b, .5);
      m[2] += .5;
      s.limb(a, m, .8, TUBE);
      s.limb(m, b, .76, TUBE);
      s.limb(mix(a, m, .3), mix(a, m, .55), .5, DRIP);
      s.disc(b, sub(b, a), .75, .7, 4, OLDBRASS);
   }

   // ================================================================ the Bearer: 54 high, his chair to 74

   private static void bearer(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("hips", "all", v(0, 22, -2));
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] hip = v(e * 4.8, 22, -2), knee = v(e * 6.4, 12.2, 2), foot = v(e * 6.2, 2.6, -1.8);
         s.bone("leg" + side, "hips", hip);
         s.limb(hip, knee, 6.6, BACK);
         s.bar(mix(hip, knee, .1), mix(hip, knee, .8), v(1, 0, 0), 7.4, 7, HOOD);
         s.bone("shin" + side, "leg" + side, knee);
         s.limb(knee, mix(knee, foot, .7), 5, BACK);
         s.disc(v(e * 6.4, 12.4, 4.4), v(0, .2, 1), 2.6, 1.4, 5, LEATHER);
         // the ankle is gone
         double[] m = mix(knee, foot, .8);
         gap(s, m[0], m[1], m[2], 3.2, 2.6, 3.2, 31 + e);
         for (int i = 0; i < 3; i++) {
            s.bar(v(e * 6.4 - 2.8, 10 - i * 1.9, 1.3 - i * .8), v(e * 6.4 + 2.8, 9.5 - i * 1.9, 1.3 - i * .8), v(0, 1, 0), 1.2, 6 - i * .3, i == 1 ? BANDAGE : LEATHER);
         }
         s.box(e * 6.2 - 3, 0, -5, e * 6.2 + 3, 3.6, 2.6, LEATHER);
         s.box(e * 6.2 - 2.8, 0, 1.6, e * 6.2 + 2.8, 2.6, 6, LEATHER);
         s.box(e * 6.2 - 3.3, .8, -5.4, e * 6.2 + 3.3, 1.7, 2, OLDBRASS);
      }
      s.bone("hips", "all", null);
      s.box(-7.2, 19, -6.2, 7.2, 25.4, 3.6, BACK);
      s.box(-8, 23, -6.8, 8, 25.6, 4.2, LEATHER);
      s.box(-1.8, 22.4, 4, 1.8, 26.2, 5.2, BRASS);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * (i + .5) / 9, c = Math.cos(a), q = Math.sin(a);
         s.bone(q > 0 ? "apron" : "skirt", "hips", v(0, 24, q > 0 ? 3 : -5));
         s.bar(v(c * 7.2, 24, q * 5 - 1), v(c * 9, 10 + 4 * hash(i, 1, 7), q * 7.4 - 1), v(-q, 0, c), 5.4, 1 + (i & 1) * .3, i % 3 == 0 ? HOOD : BACK);
      }
      // bent forward under the weight
      s.bone("body", "hips", v(0, 25, -1));
      s.limb(v(0, 24, -1), v(0, 32, 1.6), 12.4, BACK);
      s.bar(v(0, 30, 1), v(0, 42, 6.6), v(1, 0, 0), 21, 11.4, BACK);
      s.bar(v(0, 36, -1.4), v(0, 45, 3.4), v(1, 0, 0), 18, 8, HOOD);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 12, 40.4, 5.4), v(e * 2, 45.6, 5), v(0, 0, 1), 9.6, 5.8, BACK);
         // two straps cross over his chest and go round to the chair
         s.bar(v(e * 8.4, 45, 9.4), v(e * -6, 27.4, 7.4), v(1, 0, 0), 2.8, 1.1, LEATHER);
         s.box(e * 3.6 - 1.6, 37, 12, e * 3.6 + 1.6, 40.4, 13.4, BRASS);
         s.bar(v(e * 8.6, 45.4, 9), v(e * 8.4, 47.4, 0), v(1, 0, 0), 2.8, 1, LEATHER);
         s.bar(v(e * 8.4, 47.2, .4), v(e * 7.4, 39, -7), v(1, 0, 0), 2.8, 1, LEATHER);
         for (int i = 0; i < 3; i++) {
            s.box(e * (6.4 - i * 3.2) - .35, 42.4 - i * 4, 11 - i * .8, e * (6.4 - i * 3.2) + .35, 43.1 - i * 4, 11.6 - i * .8, GOLD);
         }
      }
      // ribs of cloth, drawn tight by the straps
      for (int i = 0; i < 4; i++) {
         s.bar(v(-8 + i, 30 + i * 2.8, 6.2 + i * 1.2), v(8 - i, 30.6 + i * 2.8, 6.2 + i * 1.2), v(0, 1, 0), 1.3, 1.5, HOOD);
      }
      s.bone("head", "body", v(0, 43, 9));
      gap(s, 0, 43.6, 9.6, 5, 3.4, 4, 41);
      // a small dark hood, and in it the sky
      s.bar(v(0, 44, 12), v(0, 51.6, 11), v(1, 0, 0), 6.6, 5, SKY);
      for (int i = 0; i < 7; i++) {
         double x = (hash(i, 51, 1) - .5) * 5, y = 44.8 + 5.6 * hash(i, 51, 2);
         s.box(x - .24, y - .24, 14, x + .24, y + .24, 14.7, STAR);
      }
      s.bar(v(0, 52.8, 14.8), v(0, 53.6, 8), v(1, 0, 0), 7.2, 1.8, HOOD);
      s.bar(v(0, 53.4, 9), v(0, 43.6, 6.6), v(1, 0, 0), 8.2, 2.4, HOOD);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 3.9, 53, 11.6), v(e * 4.4, 43.4, 11.2), v(0, 0, 1), 7, 1.6, HOOD);
         s.bar(v(e * 3.4, 53, 15), v(e * 4, 43.6, 15.2), v(1, 0, 0), 1.6, 1.5, BACK);
      }
      s.bar(v(-4.4, 43.2, 13.8), v(4.4, 43.2, 13.8), v(0, 0, 1), 4.4, 1.5, LEATHER);
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 12.4, 40.6, 5.4), el = v(e * 15.6, 27.6, 7.6), wr = v(e * 12.4, 16.6, 13.6);
         s.bone("arm" + side, "body", sh);
         s.limb(sh, el, 6, BACK);
         s.disc(v(e * 13.4, 41.4, 5.4), v(1, 0, 0), 4.4, 5, 6, HOOD);
         s.disc(v(e * 16.2, 41.4, 5.4), v(1, 0, 0), 1.6, .8, 4, BRASS);
         s.bone("fore" + side, "arm" + side, el);
         s.limb(el, mix(el, wr, .74), 5, HIDE);
         s.limb(mix(el, wr, -.06), mix(el, wr, .26), 6.4, BACK);
         for (int i = 0; i < 2; i++) {
            s.limb(mix(el, wr, .42 + i * .16), mix(el, wr, .5 + i * .16), 5.8, i == 1 ? OLDBRASS : LEATHER);
         }
         double[] m = mix(el, wr, .85);
         gap(s, m[0], m[1], m[2], 3.4, 3, 3.4, 61 + e);
         s.bone("hand" + side, "fore" + side, wr);
         s.box(e * 12.4 - 3.8, 11.6, 12, e * 12.4 + 3.8, 16.4, 16, HIDE);
         for (int i = 0; i < 4; i++) {
            double x = e * 12.4 + (i - 1.5) * 2;
            s.limb(v(x, 12.2, 14), v(x, 8.4, 15), 1.8, HIDE);
            s.limb(v(x, 8.8, 15), v(x, 6.6, 17.4), 1.5, HIDE);
         }
         s.limb(v(e * 9.2, 15, 14.4), v(e * 8, 11, 17), 1.8, HIDE);
      }
      // the strap he swings: coiled at his belt until then
      s.bone("strap", "handR", v(12.4, 13, 15));
      double[] last = v(12.4, 13, 15);
      for (int i = 0; i < 6; i++) {
         double[] to = v(12.4 + .6 * Math.sin(i), 13 - .4 * i, 19 + i * 6.2);
         s.bone("strap" + i, i == 0 ? "strap" : "strap" + (i - 1), last);
         s.bar(last, to, v(1, 0, 0), 2.6 - i * .12, .8, LEATHER);
         if (i == 5) {
            s.box(to[0] - 2, to[1] - 1, to[2] - .6, to[0] + 2, to[1] + 1.2, to[2] + 2.8, BRASS);
         }
         last = to;
      }
      // the chair: brass and red velvet, looking back the way they came
      s.bone("chair", "body", v(0, 40, -6));
      s.box(-7.6, 33, -18.6, 7.6, 35.4, -5.6, OLDBRASS);
      s.box(-7, 35.2, -18.2, 7, 38, -6.4, VELVET);
      s.box(-6.2, 37.8, -17.2, 6.2, 38.8, -7.4, VELVET);
      s.box(-6.6, 37, -7.4, 6.6, 66, -5.8, OAK);
      s.box(-5.6, 40, -8.6, 5.6, 64, -7.2, VELVET);
      for (int row = 0; row < 4; row++) {
         for (int i = 0; i < 3; i++) {
            s.disc(v((i - 1) * 3.4 + (row & 1) * 1.2 - .6, 43.6 + row * 5.6, -8.8), v(0, 0, 1), .5, .5, 3, GOLD);
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * 7.2, 35, -6.4), v(e * 7.2, 68, -6.2), 1.5, BRASS);
         s.disc(v(e * 7.2, 69.4, -6.2), v(0, 1, 0), 1.7, 2.6, 6, GOLD);
         s.limb(v(e * 7.2, 45.4, -7), v(e * 7.6, 45, -18), 1.6, BRASS);
         s.limb(v(e * 7.6, 45, -17.4), v(e * 7.4, 35, -18), 1.3, BRASS);
         s.disc(v(e * 7.6, 45, -18.2), v(1, 0, 0), 1.7, 1.8, 6, GOLD);
         s.box(e * 7.6 - 1, 45.6, -16, e * 7.6 + 1, 46.8, -8.6, VELVET);
         s.limb(v(e * 6.8, 33.4, -18), v(e * 7.6, 25, -19.6), 1.4, OLDBRASS);
         s.disc(v(e * 7.6, 24.6, -19.6), v(1, 0, 0), 1.7, 1, 5, IRON);
         s.limb(v(e * 6.8, 33.4, -7), v(e * 7, 26, -7.6), 1.4, OLDBRASS);
         // a scroll on either side of the top
         s.ring(v(e * 3.9, 68, -6.4), v(0, 0, 1), 2.2, .9, 1.2, 9, BRASS, 0);
         s.bar(v(e * 6.8, 66.4, -6.4), v(e * 1, 70.6, -6.4), v(0, 0, 1), 1.4, 1.1, BRASS);
      }
      // his crown is on its back, so that everyone knows whose it is
      for (int i = -1; i <= 1; i++) {
         s.shard(v(i * 1.7, 70, -6.4), v(i * 2.8, 74.4 - Math.abs(i) * 1.6, -6.4), 1.6, GOLD);
      }
      // a rest for feet, and a rug that slides
      s.box(-5.4, 26, -24, 5.4, 27.2, -19.4, OLDBRASS);
      s.bone("rug", "chair", v(0, 38.4, -17));
      s.bar(v(-1, 39.2, -9), v(-1.4, 38.8, -18.4), v(1, 0, 0), 9.4, .8, ROYAL);
      s.bar(v(-1.4, 39, -18.2), v(-2, 28.4, -20), v(1, 0, 0), 9.2, .8, ROYAL);
      for (int i = 0; i < 7; i++) {
         s.limb(v(-6 + i * 1.4, 28.6, -20), v(-6.2 + i * 1.4, 26.6 - (i & 1) * .7, -20.1), .4, GOLD);
      }
   }

   // ================================================================ the Shade: 90 high, no thicker than a finger

   /** A strip of him in the plane that faces south, with its pale edge behind it: seen all round, from before and behind. */
   private static void strip(SculptProps s, double x0, double y0, double x1, double y1, double wide, int layer) {
      double t = .48 + (layer % 5) * .02;
      s.bar(v(x0, y0, 0), v(x1, y1, 0), v(-(y1 - y0), x1 - x0, 0), wide, t * 2, PITCH);
      double dx = x1 - x0, dy = y1 - y0, l = Math.max(.01, Math.hypot(dx, dy)), ex = dx / l * .55, ey = dy / l * .55;
      s.bar(v(x0 - ex, y0 - ey, 0), v(x1 + ex, y1 + ey, 0), v(-dy, dx, 0), wide + 1.1, .5, RIM);
   }

   private static void shade(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("hips", "all", v(0, 36, 0));
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         s.bone("leg" + side, "hips", v(e * 3.6, 37, 0));
         strip(s, e * 3.4, 39, e * 5, 20, 6.4, 0);
         s.bone("shin" + side, "leg" + side, v(e * 5, 20, 0));
         strip(s, e * 5, 21, e * 5.6, 4, 4.4, 1);
         strip(s, e * 4.4, 1.6, e * 9.6, 1.2, 2.4, 2);
      }
      // rags of a coat
      for (int i = 0; i < 7; i++) {
         double x = (i - 3) * 2.8;
         s.bone("rag" + i, "hips", v(x, 38, 0));
         strip(s, x, 40, x * 1.7, 13 + 11 * hash(i, 71, 2), 4 - (i & 1), 3 + i % 2);
         strip(s, x * 1.7, 14 + 11 * hash(i, 71, 2), x * 1.8 + 1.2, 7 + 11 * hash(i, 71, 2), 1.4, 2);
      }
      s.bone("body", "hips", v(0, 38, 0));
      strip(s, 0, 36, .4, 52, 9.6, 0);
      strip(s, .4, 48, .2, 65, 13, 1);
      strip(s, -11.6, 62.4, 11.6, 62.4, 5.4, 2);
      strip(s, -10, 58.6, -3, 50, 4, 3);
      strip(s, 10, 58.6, 3, 50, 4, 4);
      s.bone("head", "body", v(0, 65, 0));
      strip(s, 0, 64, .2, 70, 4.2, 3);
      strip(s, .2, 68, .3, 78, 8.6, 0);
      strip(s, .3, 70, .3, 75.6, 10.4, 1);
      // a crown with one point gone
      s.bone("crown", "head", v(.3, 78, 0));
      strip(s, -6, 79, 6.6, 79, 2.6, 2);
      double[][] points = {{-5.6, 86.6}, {-2.8, 83}, {.3, 91.4}, {3.6, 82.4}, {6.4, 87.8}};
      for (int i = 0; i < 5; i++) {
         double x = -5 + i * 2.7;
         strip(s, x, 79.6, (x + points[i][0]) / 2, (80 + points[i][1]) / 2, 2.3, i % 2);
         strip(s, (x + points[i][0]) / 2, (80 + points[i][1]) / 2 - .4, points[i][0], points[i][1], 1, 3);
      }
      // two slits through him: what is behind him is the sky
      s.bone("eyes", "head", v(.3, 73.4, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(.3 + e * 1.1, 73, 0), v(.3 + e * 3.4, 74, 0), v(0, 1, 0), 1, 1.5, STAR);
      }
      s.bone("armL", "body", v(-10.6, 62, 0));
      strip(s, -10.8, 63, -15, 45, 4.2, 1);
      s.bone("foreL", "armL", v(-15, 45, 0));
      strip(s, -15, 46, -14, 27, 3.3, 0);
      for (int i = 0; i < 4; i++) {
         strip(s, -14 + (i - 1.5) * 1, 28, -14.4 + (i - 1.5) * 2.5, 17.6 - (i % 2) * 2.4 + (i == 0 ? 3 : 0), .9, i);
      }
      s.bone("armR", "body", v(10.6, 62, 0));
      strip(s, 10.8, 63, 15, 45, 4.4, 1);
      s.bone("foreR", "armR", v(15, 45, 0));
      strip(s, 15, 46, 14.6, 30, 3.5, 0);
      // the hand grows into the blade
      s.bone("blade", "foreR", v(14.6, 30, 0));
      strip(s, 14.6, 31, 14.4, 24, 5, 2);
      strip(s, 10.6, 25.4, 18.8, 25.8, 1.5, 3);
      strip(s, 14.4, 26, 14.8, -4, 4.2, 1);
      strip(s, 14.8, -3, 15.6, -13, 2.7, 0);
      strip(s, 15.6, -12, 16.6, -19, 1.2, 3);
      s.bone("edge", "blade", v(14.6, 30, 0));
      s.bar(v(12, 24, 0), v(12.6, -4, 0), v(1, 0, 0), .5, 1.4, LINES[0]);
      s.bar(v(12.6, -4, 0), v(16.4, -19, 0), v(1, 0, 0), .5, 1.4, LINES[0]);
      // what he is while he lies on the floor: drawn flat, his feet at the origin and his head to the south
      s.bone("flat", "root", v(0, 0, 0));
      flat(s, 1.55, "flat");
   }

   // ================================================================ shadows on the floor

   /** A patch strip on the floor: black, with a pale rim just below it. */
   private static void patch(SculptProps s, double x0, double z0, double x1, double z1, double wide, int layer) {
      double y = .5 + (layer % 4) * .03;
      s.bar(v(x0, y, z0), v(x1, y, z1), v(-(z1 - z0), 0, x1 - x0), wide, .12, PITCH);
      double dx = x1 - x0, dz = z1 - z0, l = Math.max(.01, Math.hypot(dx, dz)), ex = dx / l * .5, ez = dz / l * .5;
      s.bar(v(x0 - ex, .4, z0 - ez), v(x1 + ex, .4, z1 + ez), v(-dz, 0, dx), wide + 1, .1, RIM);
   }

   /** The man as the curtains show him, laid down: {@code k} times 1.9 blocks long, crown to the south. */
   private static void flat(SculptProps s, double k, String bone) {
      for (int e = -1; e <= 1; e += 2) {
         patch(s, e * 1.8 * k, 13 * k, e * 2.6 * k, 0, 2.6 * k, 0);
         patch(s, e * 4.4 * k, 22 * k, e * 6.2 * k, 11 * k, 1.8 * k, 1);
      }
      patch(s, 0, 11.6 * k, .3 * k, 23 * k, 6.6 * k, 2);
      patch(s, -4.4 * k, 21.6 * k, 4.6 * k, 21.6 * k, 3 * k, 3);
      patch(s, .3 * k, 22 * k, .3 * k, 28 * k, 4.6 * k, 0);
      for (int i = -1; i <= 1; i++) {
         patch(s, i * 1.6 * k, 27.4 * k, i * 2.4 * k, (31 - Math.abs(i)) * k, .9 * k, 1);
      }
   }

   /** All who run up the runner: long torn shapes, north end first, each a bone of its own at the origin. */
   private static void runners(SculptProps s) {
      for (int n = 0; n < Floor19Map.BEDS.length; n++) {
         s.bone("run" + n, "root", v(0, 0, 0));
         double lean = 2 + 2 * hash(n, 5, 5);
         patch(s, 0, 9, 0, -9, 6.6, n % 4);
         patch(s, .4, -7, lean * .3, -17, 4, n % 4 + 1);
         patch(s, -3, -6, -6 - lean, -13, 1.7, n % 4 + 2);
         patch(s, 3, -5, 7, -14 - lean, 1.7, n % 4 + 3);
         patch(s, -1.6, 8, -4 - lean, 24, 2.3, n % 4 + 1);
         patch(s, 1.8, 8, 3, 17 + lean * 2, 2.3, n % 4 + 2);
         patch(s, 0, 8, .8, 15, 4.4, n % 4 + 3);
      }
   }

   /** The end: he goes home, on his back. */
   private static void home(SculptProps s) {
      s.bone("man", "root", v(0, 0, 0));
      flat(s, 1, "man");
   }

   // ================================================================ warnings: flat, shining by themselves, a finger over the floor

   private static void colour(SculptProps s, int c, String bone) {
      s.bone(COLOURS[c], "root", v(0, 0, 0));
      s.bone(COLOURS[c] + bone, COLOURS[c], v(0, 0, 0));
   }

   /** Half a ring before whoever strikes, 1 block from its middle; the bone {@code f} fills it. */
   private static void arc(SculptProps s) {
      for (int c = 0; c < 2; c++) {
         colour(s, c, "e");
         for (int i = 0; i < 18; i++) {
            double a = Math.PI * i / 18, b = Math.PI * (i + 1) / 18;
            s.bar(v(Math.cos(a) * 16, .7, Math.sin(a) * 16), v(Math.cos(b) * 16, .7, Math.sin(b) * 16), v(0, 1, 0), .16, .36, LINES[c]);
         }
         for (int i = 0; i < 9; i++) {
            double a = Math.PI * (i + .5) / 9;
            s.bar(v(Math.cos(a) * 13.4, .7, Math.sin(a) * 13.4), v(Math.cos(a) * 15.4, .7, Math.sin(a) * 15.4), v(0, 1, 0), .16, .2, LINES[c]);
         }
         colour(s, c, "f");
         for (int i = 0; i < 18; i++) {
            double a = Math.PI * i / 18, b = Math.PI * (i + 1) / 18;
            s.bar(v(Math.cos(a) * 15, .5, Math.sin(a) * 15), v(Math.cos(b) * 15, .5, Math.sin(b) * 15), v(0, 1, 0), .12, .26, LINES[c]);
         }
      }
   }

   /** A straight blow: 1 block long from the origin, with a point; {@code w} sixteenths to either side. */
   private static void line(SculptProps s, double w) {
      for (int c = 0; c < 2; c++) {
         colour(s, c, "e");
         for (int e = -1; e <= 1; e += 2) {
            s.box(e * w - .1, .6, 1.4, e * w + .1, .74, 14.4, LINES[c]);
            s.bar(v(e * w, .68, 14.3), v(0, .68, 16), v(0, 1, 0), .13, .22, LINES[c]);
         }
         colour(s, c, "f");
         s.box(-.5, .5, 1.4, .5, .6, 14.6, LINES[c]);
      }
   }

   /** What will land in a round, 1 block from its middle to its edge. */
   private static void round(SculptProps s) {
      for (int c = 0; c < 2; c++) {
         colour(s, c, "e");
         s.ring(v(0, .7, 0), v(0, 1, 0), 16, .5, .16, 28, LINES[c], 0);
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            s.limb(v(Math.cos(a) * 12.6, .7, Math.sin(a) * 12.6), v(Math.cos(a) * 15.4, .7, Math.sin(a) * 15.4), .28, LINES[c]);
         }
         colour(s, c, "f");
         s.ring(v(0, .5, 0), v(0, 1, 0), 15, .4, .12, 24, LINES[c], 0);
      }
   }

   /** Petals that fall into the ring of the Flowers. */
   private static void petals(SculptProps s) {
      for (int i = 0; i < 14; i++) {
         double a = i * 2.4, r = 3 + 12 * hash(i, 81, 1), x = Math.cos(a) * r, z = Math.sin(a) * r;
         s.bone("petal" + i, "root", v(x, 1, z));
         s.bar(v(x - 1, 1, z), v(x + 1, 1.1, z + .3), v(0, 0, 1), 1.3, .22, PETAL);
         s.bar(v(x - .4, 1.1, z), v(x + 1.4, 1.5, z + .3), v(0, 0, 1), .8, .2, PETAL);
      }
   }

   /** One drop out of the king's bottles. */
   private static void drop(SculptProps s) {
      s.bone("drop", "root", v(0, 0, 0));
      s.disc(v(0, 4, 0), v(0, 1, 0), 3.4, 3, 6, DRIP);
      s.disc(v(0, 6, 0), v(0, 1, 0), 2.8, 2.6, 6, DRIP);
      s.disc(v(0, 2.2, 0), v(0, 1, 0), 2.4, 1.6, 5, DRIP);
      s.shard(v(0, 7, 0), v(.3, 14, 0), 3, DRIP);
      s.disc(v(-1.4, 5.6, 2.6), v(-.4, .3, 1), .7, .4, 3, STAR);
      s.bone("splash", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, c = Math.cos(a), q = Math.sin(a);
         s.shard(v(c * 5, .4, q * 5), v(c * 9, 6 + 3 * (i % 2), q * 9), 1.4, DRIP);
      }
   }

   /** The Feeder's tube in somebody: one block long towards them, from its bottles down to their chest; the art draws it out. */
   private static void tether(SculptProps s) {
      s.bone("hose", "root", v(0, 32, 0));
      double[] last = v(0, 32, 0);
      for (int i = 1; i <= 10; i++) {
         double k = i / 10.0, sag = 9 * k * (1 - k) * 4;
         double[] to = v(0, 32 - 14 * k - sag * .5, 16 * k);
         s.bar(last, to, v(1, 0, 0), 1.3, 1.1, i % 5 == 0 ? BRASS : DRIP);
         last = to;
      }
      // what it drinks, on its way back up
      for (int i = 0; i < 4; i++) {
         s.bone("gulp" + i, "root", v(0, 0, 0));
         s.disc(v(0, 0, 0), v(0, 0, 1), 1.5, 2.2, 6, DRIP);
         s.disc(v(0, .9, 0), v(0, 1, 0), .8, .6, 4, STAR);
      }
      s.bone("needle", "root", v(0, 0, 0));
      s.disc(v(0, 0, -.6), v(0, 0, 1), 1.4, 1.2, 6, BRASS);
      s.limb(v(0, 0, 0), v(0, 0, 3.4), .6, STEEL);
   }

   private static void wet(SculptProps s) {
      s.bone("wet", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = i == 0 ? 0 : 5 + 5 * hash(i, 83, 1);
         s.disc(v(Math.cos(a) * r, .3 + i * .02, Math.sin(a) * r), v(0, 1, 0), 3.6 + 3 * hash(i, 83, 2), .1, 5, i % 3 == 0 ? FLUIDP : WETDARK);
      }
   }

   private static final Mat WETDARK = mat(GLOW, .6, 0, 0x4A2880);

   // ================================================================ floor 1's bell and board, line for line

   /** In sixteenths, on whatever the shape's origin has been set to: floor 1's own, with the notch in its rim at the front left. */
   static void bell(SculptProps s) {
      s.bone("base", "root", v(0, 0, 0));
      s.box(-10, 0, -10, 10, 2.2, 10, OAK);
      s.box(-9.2, 2.2, -9.2, 9.2, 3, 9.2, SPRUCE);
      s.disc(v(0, 3.5, 0), v(0, 1, 0), 9, 1, 8, OLDBRASS);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + Math.PI / 2 * i;
         s.disc(v(Math.cos(a) * 11.6, 3.2, Math.sin(a) * 11.6), v(0, 1, 0), 0.8, 0.7, 4, GOLD);
      }
      s.bone("bell", "root", v(0, 4, 0));
      // the lowest ring is laid in pieces, so that one can be missing: front left
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 24, half = 8 * Math.tan(Math.PI / 24) + 0.12;
         if (i == 7) {
            continue;
         }
         double cx = Math.cos(a), cz = Math.sin(a);
         s.bar(v(cx * 7.1, 4, cz * 7.1), v(cx * 7.1, 6, cz * 7.1), v(-cz, 0, cx), half * 2, 1.8, BRASS);
      }
      // the dark inside shows through the gap
      s.disc(v(0, 5, 0), v(0, 1, 0), 6.15, 2, 12, HOLLOW);
      s.disc(v(0, 7, 0), v(0, 1, 0), 8, 2, 12, GOLD);
      s.disc(v(0, 6.95, 0), v(0, 1, 0), 8.25, 0.5, 12, OLDBRASS);
      s.disc(v(0, 9, 0), v(0, 1, 0), 7, 2, 12, BRASS);
      s.disc(v(0, 10.2, 0), v(0, 1, 0), 6.3, 0.8, 10, BRASS);
      s.disc(v(0, 11.2, 0), v(0, 1, 0), 5.5, 1.4, 10, BRASS);
      s.disc(v(0, 12.3, 0), v(0, 1, 0), 3.5, 1, 8, BRASS);
      s.disc(v(0, 13, 0), v(0, 1, 0), 1.9, 0.8, 6, OLDBRASS);
      s.bone("button", "bell", v(0, 13, 0));
      s.disc(v(0, 14, 0), v(0, 1, 0), 0.9, 2.2, 4, OLDBRASS);
      s.disc(v(0, 15.3, 0), v(0, 1, 0), 2, 0.7, 7, BRIGHT);
      s.disc(v(0, 15.8, 0), v(0, 1, 0), 1.4, 0.5, 6, BRIGHT);
      s.bone("wave", "root", v(0, 3.3, 0));
      s.ring(v(0, 3.3, 0), v(0, 1, 0), 9, 0.35, 0.35, 28, MILK, 0);
   }

   /** The numbers on the board as it hangs here: 00001 at rest, then 48113. */
   static final int[][] SHOWN = {{0, 0, 0, 0, 1}, {4, 8, 1, 1, 3}};

   private static void board(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-9, -3, -.6, 9, 3, -.2, OAK);
      for (int side = -1; side <= 1; side += 2) {
         s.box(-9.4, side * 3 - .35, -.6, 9.4, side * 3 + .35, .55, OLDBRASS);
         s.box(-9.2, side * 2.72 - .08, -.3, 9.2, side * 2.72 + .08, .66, GOLD);
         s.box(side * 9.05 - .35, -3.2, -.6, side * 9.05 + .35, 3.2, .6, OLDBRASS);
         s.disc(v(side * 9.05, 3.6, 0), v(0, 0, 1), .75, .7, 8, BRASS);
         s.disc(v(side * 9.05, 3.6, .3), v(0, 0, 1), .4, .4, 6, GOLD);
         s.disc(v(side * 9.05, -3.6, 0), v(0, 0, 1), .55, .6, 7, BRASS);
         s.ring(v(side * 7.4, -4.1, 0), v(0, 0, 1), .75, .22, .4, 12, OLDBRASS, 0);
         s.bar(v(side * 8.2, -4.1, 0), v(side * 9.3, -5.8, -.2), v(1, 0, 0), .5, .4, OLDBRASS);
      }
      s.bar(v(-3.4, 3.3, 0), v(0, 4.9, 0), v(0, 1, 0), .5, .5, OLDBRASS);
      s.bar(v(3.4, 3.3, 0), v(0, 4.9, 0), v(0, 1, 0), .5, .46, OLDBRASS);
      s.box(-.7, 5.6, -.3, .7, 5.8, .5, GOLD);
      s.box(-.7, 3.6, -.3, .7, 3.8, .5, GOLD);
      s.bar(v(-.5, 5.6, .1), v(.45, 3.8, .1), v(1, 0, 0), .3, .3, MILK);
      s.bar(v(.5, 5.6, .1), v(-.45, 3.8, .1), v(1, 0, 0), .3, .28, MILK);
      for (int i = 0; i < 4; i++) {
         double x = -5.1 + i * 3.4;
         s.box(x - .14, -2.7, -.2, x + .14, 2.7, .5, OLDBRASS);
         for (int k = -2; k <= 2; k++) {
            s.disc(v(x, k * 1.15, .5), v(0, 0, 1), .1, .14, 3, GOLD);
         }
      }
      for (int i = 0; i < 5; i++) {
         double x = -7.2 + i * 3.6;
         s.bar(v(x, 3.2, .4), v(x, 3.9, 1.5), v(1, 0, 0), .16, .16, OLDBRASS);
         s.bar(v(x, 4.05, 1.3), v(x, 3.35, 2), v(1, 0, 0), 1.5, .14, BRASS);
         s.bar(v(x - .6, 3.7, 1.5), v(x + .6, 3.7, 1.5), v(0, 1, 0), .18, .18, MILK);
      }
      for (int i = 0; i < 5; i++) {
         double x = -6.8 + i * 3.4;
         String leaf = "leaf" + i;
         s.bone(leaf, "root", v(x, 0, .22));
         s.box(x - 1.48, -2.5, .12, x + 1.48, 2.5, .3, HOLLOW);
         for (int side = -1; side <= 1; side += 2) {
            s.box(x - 1.52, side * 2.46 - .07, .08, x + 1.52, side * 2.46 + .07, .36, BRASS);
            s.box(x + side * 1.47 - .06, -2.5, .09, x + side * 1.47 + .06, 2.5, .35, BRASS);
            s.disc(v(x + side * 1.6, 0, .22), v(1, 0, 0), .2, .16, 5, GOLD);
         }
         s.box(x - 1.46, -.035, .28, x + 1.46, .035, .33, OLDBRASS);
         for (int[] shown : SHOWN) {
            s.bone(leaf + "n" + shown[i], leaf, v(x, 0, .22));
            figure(s, shown[i], x, 0, .36, 3.9, .16, FIGURE);
         }
      }
   }

   /** A figure drawn in the plane that faces south, its middle at x, y: serifs and swelling strokes, as cut in brass. */
   private static void figure(SculptProps s, int n, double x, double y, double z, double high, double deep, Mat m) {
      double w = high * 0.31, h = high / 2, fat = high * 0.15, thin = high * 0.075;
      switch (n) {
         case 0 -> oval(s, x, y, z, w, h - fat / 2, fat, thin, deep, m, 0, 14);
         case 1 -> {
            stroke(s, x, y - h, x, y + h, z, fat, deep, m);
            stroke(s, x - w * 0.8, y + h * 0.55, x - fat * 0.2, y + h * 0.94, z, thin, deep * 0.9, m);
            stroke(s, x - w * 0.8, y - h + thin / 2, x + w * 0.8, y - h + thin / 2, z, thin, deep * 0.9, m);
         }
         case 3 -> {
            oval(s, x, y + h * 0.48, z, w * 0.9, h * 0.45, fat, thin, deep, m, -3, 5);
            oval(s, x, y - h * 0.42, z, w, h * 0.5, fat, thin, deep, m, -5, 3);
         }
         case 4 -> {
            stroke(s, x + w * 0.42, y - h, x + w * 0.42, y + h, z, fat, deep, m);
            stroke(s, x + w * 0.3, y + h * 0.92, x - w, y - h * 0.3, z, thin, deep * 0.9, m);
            stroke(s, x - w * 1.1, y - h * 0.34, x + w * 1.15, y - h * 0.34, z, thin * 1.2, deep * 0.95, m);
            stroke(s, x, y - h + thin / 2, x + w * 0.85, y - h + thin / 2, z, thin, deep * 0.9, m);
         }
         default -> {
            oval(s, x, y + h * 0.48, z, w * 0.82, h * 0.44, fat, thin, deep, m, 0, 14);
            oval(s, x, y - h * 0.42, z, w, h * 0.5, fat, thin, deep, m, 0, 14);
         }
      }
   }

   private static void stroke(SculptProps s, double x0, double y0, double x1, double y1, double z, double wide, double deep, Mat m) {
      s.bar(v(x0, y0, z), v(x1, y1, z), v(-(y1 - y0), x1 - x0, 0), wide, deep, m);
   }

   private static void oval(SculptProps s, double x, double y, double z, double rx, double ry, double fat, double thin, double deep, Mat m, int from, int to) {
      for (int i = from; i < to; i++) {
         double a = Math.PI * 2 * i / 14, b = Math.PI * 2 * (i + 1.12) / 14, side = Math.abs(Math.cos((a + b) / 2));
         stroke(s, x + Math.cos(a) * rx, y + Math.sin(a) * ry, x + Math.cos(b) * rx, y + Math.sin(b) * ry, z, thin + (fat - thin) * side, deep * (1 + (i & 1) * 0.06), m);
      }
   }
}
