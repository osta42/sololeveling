package com.sololeveling;

import static com.sololeveling.Sculpt.v;

/**
 * Floor 2's ward, thing by thing, copied so that both floors look the same (Floor02Ward), then changed in one way: every
 * cubicle is built with its head due north and turned by its own bone, so all its cloth can be pulled north together.
 *
 * <p>Bones of cubicle n: {@code kN} all of it, {@code fN} what is too fine for afar, {@code vN}, {@code xN}, {@code wN} three
 * that together slant whatever hangs, {@code lN} and {@code rN} the front halves, {@code pN} his shadow with its trunk
 * {@code pNt}, head {@code pNh} and arm {@code pNa}, {@code qN} the same man standing.
 */
final class Floor19Ward {
   static final int CROWN = 27;
   static final Sculpt.Mat LIT = Sculpt.mat(Sculpt.CLOTH, 0.6, 0, 0xB98648, 0xAD7B40, 0xC49254), FAR = Sculpt.mat(Sculpt.CLOTH, 0.6, 0, 0x7C5830, 0x73512B, 0x866036),
      HEM = Sculpt.mat(Sculpt.CLOTH, 0.6, 0, 0x74301F, 0x68291A, 0x7F3825), KING = Sculpt.mat(Sculpt.CLOTH, 0.6, 0, 0x7A1C28, 0x6C1722, 0x882330),
      SHADE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x120B07, 0x0E0805, 0x160E09), INK = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x1B120A, 0x150E08),
      ENAMEL = Sculpt.mat(Sculpt.METAL, 0, 0, 0x2C5A48, 0x265040, 0x336652), CHINA = Sculpt.mat(Sculpt.METAL, 0, 0, 0xB9BDB8, 0xACB1AC, 0xC7CBC6),
      WHITE = Sculpt.mat(Sculpt.CLOTH, 0.1, 0, 0xEDE9E0, 0xE0DBD0, 0xF7F4EC), PAPER = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xC9BD9C, 0xBCAF8C, 0xD5CAAB);

   private Floor19Ward() {
   }

   static void cubicle(SculptProps s, int n) {
      double[] b = Floor19Map.BEDS[n];
      s.at(b[0], b[1], b[2] + 3, 0, 1);
      String k = "k" + n, f = "f" + n;
      s.bone(k, "root", v(0, 0, -48));
      rail(s, 32, 96);
      nightLight(s, n % 2 == 0 ? -14 : 14, -40);
      // locker: body, top, door, knob, feet
      s.box(16, 1.5, -95, 27, 13.2, -84, Sculpt.SPRUCE);
      s.box(15.3, 13.2, -95.4, 27.7, 14.5, -83.2, Sculpt.OAK);
      double[] bed = s.w(v(0, 0, -64));
      s.bed(bed[0], bed[1], bed[2], 0, true);
      s.at(b[0], b[1], b[2] + 3, 0, 1);
      s.bone(f, k, v(0, 0, -48));
      for (int i = 0; i < 9; i++) {
         s.limb(v(-28 + i * 7, 45.6, 0), v(-28 + i * 7, 49.4, 0), .7, Sculpt.OLDBRASS);
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 11; i++) {
            s.limb(v(e * 32, 45.6, -10 - i * 8), v(e * 32, 49.4, -10 - i * 8), .7, Sculpt.OLDBRASS);
         }
      }
      s.box(17, 3, -84, 26, 12, -83.4, Sculpt.OAK);
      s.box(21, 7, -83.4, 22, 8, -82.6, Sculpt.BRASS);
      for (int i = 0; i < 4; i++) {
         s.box(16.4 + (i & 1) * 8.6, 0, -94.4 + (i >> 1) * 8.6, 18 + (i & 1) * 8.6, 1.5, -92.8 + (i >> 1) * 8.6, Sculpt.OAK);
      }
      kept(s, n);
      // the plate: on every bed the same number
      if (n >= 8) {
         // no wall is left to carry it
         s.limb(v(0, 14, -95.6), v(0, 38, -95.6), 1, Sculpt.OLDBRASS);
      }
      s.box(-4, 32, -96, 4, 37, -95.2, Sculpt.OLDBRASS);
      s.box(-3.4, 32.6, -95.2, 3.4, 36.4, -94.8, Sculpt.BRASS);
      s.box(-.3, 33.2, -94.8, .3, 35.8, -94.5, INK);
      // all that hangs
      double[] top = v(0, 46.8, -48);
      s.bone("v" + n, k, top);
      s.bone("x" + n, "v" + n, top);
      s.bone("w" + n, "x" + n, top);
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 11; i++) {
            double at = -10 - i * 8, out = (i & 1) * 1.7 - .8;
            s.bar(v(e * (32 + out * .5), 46.6, at), v(e * (32 + out), 5.8 + 1.2 * Sculpt.hash(i, n, e + 5), at + .7), v(0, 0, 1), 8.8, 1.1 + (i & 1) * .3, LIT);
         }
         s.box(e * 32 - 1.7, 5.2, -95, e * 32 + 1.7, 7.4, -5, HEM);
         double x = e * 34.4;
         s.box(x - .2, 8, -81, x + .2, 12.6, -46, SHADE);
         s.box(x - .24, 12, -80, x + .24, 15.4, -71, SHADE);
      }
      for (int e = -1; e <= 1; e += 2) {
         s.bone((e < 0 ? "l" : "r") + n, "w" + n, v(e * 31, 47, 0));
         for (int i = 0; i < 4; i++) {
            double x = e * (4.3 + i * 8), out = (i & 1) * 1.8 - .9;
            s.bar(v(x, 46.8, out * .5), v(x + .8 * (Sculpt.hash(i, n, 3) - .5), 5.7 + 1.1 * Sculpt.hash(i, n, 9), out), v(1, 0, 0), 9, 1.1 + (i & 1) * .3, LIT);
         }
         s.box(Math.min(e * .4, e * 32), 5.1, -1.8, Math.max(e * .4, e * 32), 7.3, 1.8, HEM);
      }
      lying(s, "p" + n, "w" + n);
      standing(s, "q" + n, "w" + n);
   }

   /** What is kept beside him tells how long he has lain there: first he meant to ride out in the morning. */
   private static void kept(SculptProps s, int n) {
      double lx = 21, ly = 14.5, lz = -89;
      if (n < 8) {
         flowers(s, lx, ly, lz, 6, WHITE, Sculpt.GREEN);
         if (n % 2 == 0) {
            boots(s, -21, -38);
         }
         if (n < 4) {
            sword(s, -27, -70);
         } else {
            stick(s, -26, -80);
         }
      } else if (n < 16) {
         flowers(s, lx, ly, lz, 4, Sculpt.BONE, Sculpt.LEATHER);
         if (n % 4 < 2) {
            stick(s, -26, -80);
         }
         feed(s, -22, -78, 1);
      } else {
         flowers(s, lx, ly, lz, 1, PAPER, Sculpt.IRON);
         feed(s, -22, -78, 3);
         feed(s, 24, -58, 2);
         for (int i = 0; i < 3; i++) {
            // from under the sheet, over the floor, to the main in the border
            s.tube(v(-7 + i * 5, 11, -58), v(-13 + i * 6, .8, -34), 1.2, .9, Sculpt.TUBE);
            s.tube(v(-13 + i * 6, .8, -34), v(-10 + i * 5 + 5 * Sculpt.hash(i, n, 1), .8, 8), 0, .9, Sculpt.TUBE);
         }
      }
   }

   private static void flowers(SculptProps s, double x, double y, double z, int many, Sculpt.Mat bloom, Sculpt.Mat stem) {
      s.disc(v(x, y + 2.5, z), v(0, 1, 0), 2, 5, 4, CHINA);
      s.disc(v(x, y + 5.2, z), v(0, 1, 0), 1.3, 1, 4, CHINA);
      Sculpt.Mat green = stem == Sculpt.GREEN ? LEAF : stem;
      for (int i = 0; i < many; i++) {
         double a = i * 1.9 + .4, r = many == 1 ? 1 : 1.6 + (i % 3), h = y + 9.4 + (i % 2) * 2.2;
         s.limb(v(x, y + 5, z), v(x + Math.cos(a) * r, h, z + Math.sin(a) * r), .35, green);
         s.disc(v(x + Math.cos(a) * r, h + .5, z + Math.sin(a) * r), v(Math.cos(a), 1.4, Math.sin(a)), 1.5, .7, 3, bloom);
         s.disc(v(x + Math.cos(a) * r, h + 1, z + Math.sin(a) * r), v(Math.cos(a), 1.4, Math.sin(a)), .8, .7, 3, bloom);
      }
   }

   static final Sculpt.Mat LEAF = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x3E5A3A, 0x344D31, 0x486744);

   private static void boots(SculptProps s, double x, double z) {
      for (int e = 0; e < 2; e++) {
         double bx = x + e * 4.6;
         s.limb(v(bx, 1, z), v(bx + (e == 0 ? -.6 : .3), 12.5, z - .4), 2.9, Sculpt.LEATHER);
         s.limb(v(bx + (e == 0 ? -.6 : .3), 11.8, z - .4), v(bx + (e == 0 ? -.7 : .4), 13.6, z - .5), 3.5, Sculpt.HOOD);
         s.bar(v(bx, 1.2, z - 1), v(bx, 1.4, z + 4.2), v(1, 0, 0), 2.7, 2.2, Sculpt.LEATHER);
         s.bar(v(bx, .3, z - 1.4), v(bx, .3, z + 4.4), v(1, 0, 0), 2.9, .5, INK);
         s.disc(v(bx, 2.6, z - 2.2), v(0, 0, 1), .9, .5, 4, Sculpt.STEEL);
      }
   }

   private static void sword(SculptProps s, double x, double z) {
      double[] low = v(x, .6, z + 9), high = v(x - 3, 22, z);
      s.bar(low, Sculpt.mix(low, high, .72), v(1, 0, 0), 1.9, 1, Sculpt.LEATHER);
      s.bar(low, Sculpt.mix(low, high, .06), v(1, 0, 0), 2.2, 1.3, Sculpt.BRASS);
      s.bar(Sculpt.mix(low, high, .68), Sculpt.mix(low, high, .74), v(1, 0, 0), 2.3, 1.4, Sculpt.BRASS);
      double[] g = Sculpt.mix(low, high, .78);
      s.limb(v(g[0] - 3.6, g[1] + .8, g[2]), v(g[0] + 3.6, g[1] - .6, g[2]), 1, Sculpt.GOLD);
      s.limb(g, high, 1.1, Sculpt.HOOD);
      s.disc(high, v(0, 0, 1), 1.2, 1.2, 4, Sculpt.GOLD);
      s.tube(v(g[0] - 1, g[1] - 4, g[2] + 1.2), v(x + 4, 2, z + 6), 2, .7, Sculpt.ROYAL);
   }

   private static void stick(SculptProps s, double x, double z) {
      s.limb(v(x + 1, .4, z + 6), v(x - 2, 17, z), 1, Sculpt.SPRUCE);
      s.limb(v(x + 1, .2, z + 6), v(x + .8, 1.6, z + 5.6), 1.3, Sculpt.IRON);
      s.tube(v(x - 2, 17, z), v(x + 3, 16.6, z), -1.4, 1.1, Sculpt.SPRUCE);
      s.limb(v(x - 1.4, 13.6, z + 1), v(x - 1.6, 14.6, z + .8), 1.4, Sculpt.BRASS);
   }

   /** A stand with bottles, and what runs from them into the bed. */
   private static void feed(SculptProps s, double x, double z, int bottles) {
      s.disc(v(x, .6, z), v(0, 1, 0), 4, 1, 5, Sculpt.OLDBRASS);
      s.limb(v(x, .6, z), v(x, 36, z), 1, Sculpt.BRASS);
      s.limb(v(x - 5, 36, z), v(x + 5, 36, z), .9, Sculpt.BRASS);
      for (int i = 0; i < bottles; i++) {
         double bx = x + (i - (bottles - 1) / 2.0) * 4;
         s.disc(v(bx, 31, z), v(0, 1, 0), 1.6, 5, 5, Sculpt.FLUIDP);
         s.disc(v(bx, 34, z), v(0, 1, 0), 1.9, 1, 5, Sculpt.BRASS);
         s.disc(v(bx, 28.2, z), v(0, 1, 0), .9, 1, 4, Sculpt.BRASS);
         s.tube(v(bx, 28, z), v(x * .28 + i, 12, -62 - i * 3), 5 + i, .5, Sculpt.TUBE);
      }
   }

   static void rail(SculptProps s, double half, double deep) {
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * half, 48, -deep), v(e * half, 48, -7), 1.6, Sculpt.BRASS);
         s.limb(v(e * half, 48.05, -8), v(e * (half - 2.4), 48.05, -2.2), 1.55, Sculpt.BRASS);
         s.limb(v(e * (half - 2.2), 48.1, -2.4), v(e * (half - 8), 48.1, 0), 1.5, Sculpt.BRASS);
         s.limb(v(e * half, 48.4, -deep + 1), v(e * half, 0, -deep + 1), 1, Sculpt.OLDBRASS);
         s.box(e * half - 1.7, 46.2, -deep, e * half + 1.7, 49.8, -deep + 1.2, Sculpt.BRASS);
      }
      s.limb(v(-half + 7, 48, 0), v(half - 7, 48, 0), 1.6, Sculpt.BRASS);
      s.limb(v(-half, 48.2, -deep + 1), v(half, 48.2, -deep + 1), 1.3, Sculpt.OLDBRASS);
   }

   static void nightLight(SculptProps s, double x, double z) {
      s.disc(v(x, .7, z), v(0, 1, 0), 2.4, 1.2, 5, Sculpt.BRASS);
      s.disc(v(x, 2.3, z), v(0, 1, 0), 1.5, 2.4, 4, Sculpt.AMBER);
      s.ring(v(x, 3.6, z), v(0, 1, 0), 1.7, .4, .5, 8, Sculpt.OLDBRASS, 0);
   }

   /** A night light at a place in blocks. */
   static void nightLightAt(SculptProps s, double x, double y, double z) {
      s.at(x, y, z, 0, 1);
      s.bone("lights", "root", null);
      nightLight(s, 0, 0);
   }

   /** The ward lamp. Its bone turns about the lamp itself, so that a chain with nothing to hang from can slant, or about the crown. */
   static void wardLamp(SculptProps s, String bone, double x, double y, double z, double chain, boolean crown) {
      s.at(x, y, z, 0, 1);
      s.bone(bone, "root", v(0, crown ? CROWN * 16 : 134, 0));
      for (double h = 152; h < 152 + chain * 16; h += 8.6) {
         boolean odd = (int)((h - 152) / 8.6 + .5) % 2 == 1;
         double w = 1.7;
         for (int e = -1; e <= 1; e += 2) {
            s.box(odd ? -.35 : e * w - .4, h, odd ? e * w - .4 : -.35, odd ? .35 : e * w + .4, h + 9.4, odd ? e * w + .4 : .35, Sculpt.OLDBRASS);
         }
      }
      if (!crown) {
         // the hook it tore out of the vault
         double h = 154 + chain * 16;
         s.disc(v(0, h + 7, 0), v(0, 1, 0), 3.4, 1.6, 5, Sculpt.IRON);
         s.ring(v(0, h + 3, 0), v(1, 0, 0), 2.4, .9, 1, 8, Sculpt.IRON, 0);
         s.box(-5, h + 8, -4, 4, h + 14, 5, Sculpt.PALE);
         s.box(-2, h + 13, -5, 6, h + 19, 3, Sculpt.ROCKM);
      }
      s.disc(v(0, 150, 0), v(0, 1, 0), 3.4, 5, 6, Sculpt.BRASS);
      s.ring(v(0, 147, 0), v(0, 1, 0), 5.4, 1.2, 1.4, 10, Sculpt.BRASS, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (i + .5) / 2;
         s.limb(v(Math.cos(a) * 3, 151, Math.sin(a) * 3), v(Math.cos(a) * 13, 139.4, Math.sin(a) * 13), .8, Sculpt.BRASS);
      }
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, c = Math.cos(a), q = Math.sin(a);
         double[] across = v(-q, 0, c);
         s.bar(v(c * 5, 146, q * 5), v(c * 13, 141.6, q * 13), across, 5.3, 1, (i & 1) == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
         s.bar(v(c * 12.4, 142, q * 12.4), v(c * 20.6, 134.6, q * 20.6), across, 8.3, 1, (i & 1) == 0 ? Sculpt.OLDBRASS : Sculpt.BRASS);
         s.bar(v(c * 11.6, 140.8, q * 11.6), v(c * 19.7, 133.9, q * 19.7), across, 8, .5, ENAMEL);
      }
      s.ring(v(0, 134.4, 0), v(0, 1, 0), 20.8, 1.1, 1.3, 24, Sculpt.BRASS, 0);
      s.disc(v(0, 139.6, 0), v(0, 1, 0), 4.2, 3, 6, Sculpt.OLDBRASS);
      s.disc(v(0, 136, 0), v(0, 1, 0), 6.4, 5, 7, Sculpt.LAMP);
      s.disc(v(0, 131.5, 0), v(0, 1, 0), 8.8, 5.6, 8, Sculpt.LAMP);
      s.disc(v(0, 127, 0), v(0, 1, 0), 6, 4, 7, Sculpt.LAMP);
      s.disc(v(0, 123.8, 0), v(0, 1, 0), 1.6, 2.6, 5, Sculpt.BRASS);
   }

   /** The man in the bed as the cloth shows him; {@code nameB} is the bed's own line, which stays when he goes. */
   private static void lying(SculptProps s, String name, String parent) {
      double z = 2.9;
      s.bone(name + "b", parent, v(0, 6, z));
      s.box(-24, 9.4, z - .2, 24, 12.2, z + .2, SHADE);
      s.box(-24.6, 5.8, z - .18, -22.6, 19, z + .18, SHADE);
      s.box(23, 5.8, z - .18, 24.6, 16, z + .18, SHADE);
      s.bone(name, parent, v(0, 12, z));
      s.bar(v(3, 14.5, z), v(12.5, 17.8, z), v(0, 0, 1), .46, 5.4, SHADE);
      s.bar(v(11.5, 17.6, z), v(20, 13.4, z), v(0, 0, 1), .5, 4.2, SHADE);
      s.bar(v(19.5, 13, z), v(21.6, 17.6, z), v(0, 0, 1), .44, 2.4, SHADE);
      s.bone(name + "t", name, v(4, 14.6, z));
      s.bar(v(5, 14.6, z), v(-5, 15.6, z), v(0, 0, 1), .54, 6, SHADE);
      s.bar(v(-4, 15.6, z), v(-11.5, 15.8, z), v(0, 0, 1), .58, 7.4, SHADE);
      s.bar(v(-10.5, 15.4, z), v(-14.5, 15.6, z), v(0, 0, 1), .5, 3, SHADE);
      s.bone(name + "a", name + "t", v(-10, 17, z));
      s.bar(v(-10.4, 17.4, z), v(-2.6, 19, z), v(0, 0, 1), .62, 2.2, SHADE);
      s.bar(v(-3, 19, z), v(4.6, 17.2, z), v(0, 0, 1), .66, 1.8, SHADE);
      for (int i = 0; i < 4; i++) {
         s.bar(v(4.2, 17.8 - i * .5, z), v(8 - (i & 1), 18.6 - i * 1.3, z), v(0, 0, 1), .6 + i * .02, .7, SHADE);
      }
      s.bone(name + "h", name + "t", v(-14, 15.6, z));
      s.bar(v(-13.6, 15.8, z), v(-20.4, 16.2, z), v(0, 0, 1), .7, 6.6, SHADE);
      s.bar(v(-15, 17.8, z), v(-19, 18.6, z), v(0, 0, 1), .64, 4.6, SHADE);
      // three points over the brow: whose bed it is
      for (int i = 0; i < 3; i++) {
         s.bar(v(-19.6, 13.8 + i * 2.2, z), v(-23 - (i & 1), 13.2 + i * 2.8, z), v(0, 0, 1), .72 + i * .02, 1, SHADE);
      }
   }

   private static void standing(SculptProps s, String name, String parent) {
      double z = 2.9;
      s.bone(name, parent, v(0, 6, z));
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 1.8, 20, z), v(e * 2.4, 6, z), v(0, 0, 1), .4 + e * .03, 2.6, SHADE);
         s.bar(v(e * 4.6, 32, z), v(e * 7, 21, z), v(0, 0, 1), .5 + e * .03, 1.9, SHADE);
         s.bar(v(e * 7, 21.6, z), v(e * 5.4, 12, z), v(0, 0, 1), .56 + e * .03, 1.6, SHADE);
         for (int i = 0; i < 3; i++) {
            s.bar(v(e * 5.4, 12.6, z), v(e * (4.4 + i * 1.1), 8.6 - (i & 1), z), v(0, 0, 1), .5 + i * .04, .6, SHADE);
         }
      }
      s.bar(v(0, 18.6, z), v(.4, 33.6, z), v(1, 0, 0), 7.4, .62, SHADE);
      s.bar(v(.3, 28, z), v(.3, 33.8, z), v(1, 0, 0), 10.6, .54, SHADE);
      s.bar(v(.3, 33, z), v(.4, 36.4, z), v(1, 0, 0), 2.6, .5, SHADE);
      s.bar(v(.4, 35.6, z), v(.5, 42, z), v(1, 0, 0), 6, .7, SHADE);
      for (int i = -1; i <= 1; i++) {
         s.bar(v(i * 2, 41, z), v(i * 2.8, 45 - Math.abs(i), z), v(0, 0, 1), .72 + i * .02, 1, SHADE);
      }
   }

   /** A plain chair; whoever sits on it looks south. */
   static void chair(SculptProps s, double x, double y, double z, double yaw) {
      s.at(x, y, z, -yaw, 1);
      for (int i = 0; i < 4; i++) {
         double cx = (i & 1) * 9 - 4.5, cz = (i >> 1) * 9 - 6;
         s.limb(v(cx, 0, cz), v(cx, i < 2 ? 25 : 9, i < 2 ? cz - 1.4 : cz), 1.2, Sculpt.OAK);
      }
      s.limb(v(-4.5, 4, -6), v(4.5, 4, -6), .8, Sculpt.OAK);
      s.limb(v(-4.5, 4, 3), v(4.5, 4, 3), .8, Sculpt.OAK);
      s.box(-5.4, 8.6, -6.6, 5.4, 10, 4, Sculpt.ROYAL);
      for (int i = 0; i < 3; i++) {
         s.box(-3.4 + i * 2.8, 12, -7.4, -2.2 + i * 2.8, 24, -6.6, Sculpt.OAK);
      }
      s.box(-5.2, 23, -8, 5.2, 25.6, -6.6, Sculpt.OAK);
   }
}
