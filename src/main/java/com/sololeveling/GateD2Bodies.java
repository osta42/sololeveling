package com.sololeveling;

import static com.sololeveling.GateD2Shapes.BRASS;
import static com.sololeveling.GateD2Shapes.DARK;
import static com.sololeveling.GateD2Shapes.FOAM;
import static com.sololeveling.GateD2Shapes.IRON;
import static com.sololeveling.GateD2Shapes.IRONL;
import static com.sololeveling.GateD2Shapes.MOSS;
import static com.sololeveling.GateD2Shapes.MOSSL;
import static com.sololeveling.GateD2Shapes.OAKD;
import static com.sololeveling.GateD2Shapes.OAKG;
import static com.sololeveling.GateD2Shapes.OAKW;
import static com.sololeveling.GateD2Shapes.PALEF;
import static com.sololeveling.GateD2Shapes.RIVER;
import static com.sololeveling.GateD2Shapes.RIVERL;
import static com.sololeveling.GateD2Shapes.RUST;
import static com.sololeveling.GateD2Shapes.RUSTD;
import static com.sololeveling.GateD2Shapes.RUSTL;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Who lives in The Chained Falls (docs/gates/d2-chained-falls.md, sections 4 and 5), carved in blocks, feet at y 0, looking to +z. Each carries its own warnings, flat on the ground, in bones whose names begin with w. */
final class GateD2Bodies {
   private static final Mat EYES = mat(Sculpt.GLOW, 3, 0, 0x9cf0b4), OIL = mat(Sculpt.CLOTH, 0, .25, 0xa67f34, 0x96722c, 0xb48c3e), OILD = mat(Sculpt.CLOTH, 0, .2, 0x6e5424, 0x624a1e), ROPE = mat(Sculpt.CLOTH, 0, .05, 0xb8a078, 0xa89068, 0xc6b088), WEED = mat(Sculpt.CLOTH, 0, .15, 0x38582c, 0x2f4c26, 0x446834),
      BLUE = mat(Sculpt.CLOTH, .2, .4, 0x2284b4, 0x2c98c8), BLUEL = mat(Sculpt.CLOTH, .3, .5, 0x64d0e4), ORANGE = mat(Sculpt.CLOTH, .1, .1, 0xe0803a, 0xd07030), PETAL = mat(Sculpt.CLOTH, .1, 0, 0xf4f2e8), BARK = mat(Sculpt.PLANK, 0, .1, 0x5a4a38, 0x4e4030, 0x665542), CARVED = mat(Sculpt.PLANK, 0, .1, 0x8a7452, 0x7c6848);
   /** Links of Marl's chain; pieces of the jet; links of a Fetter. */
   static final int LINKS = 38, JETS = 12, SHORT = 5;

   private GateD2Bodies() {
   }

   static void carve(String name, SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      switch (name) {
         case "marl" -> marl(s);
         case "fetter" -> fetter(s);
         case "gatehand" -> gatehand(s);
         default -> throw new IllegalArgumentException(name);
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   /** Bones bird, birdhead, wingL, wingR. Its feet are at x, y, z. */
   static void kingfisher(SculptProps s, String on, double x, double y, double z, double k) {
      s.bone("bird", on, v(x, y, z));
      s.shard(v(x, y + .2 * k, z + .1 * k), v(x, y + .1 * k, z - .3 * k), .2 * k, BLUE);
      s.box(x - .1 * k, y + .05 * k, z - .06 * k, x + .1 * k, y + .27 * k, z + .13 * k, ORANGE);
      s.box(x - .11 * k, y + .14 * k, z - .16 * k, x + .11 * k, y + .3 * k, z + .05 * k, BLUE);
      s.bar(v(x, y + .3 * k, z), v(x, y + .15 * k, z - .3 * k), v(1, 0, 0), .07 * k, .05 * k, BLUEL);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(x + d * .05 * k, y, z + .04 * k), v(x + d * .05 * k, y + .08 * k, z + .02 * k), .03 * k, ORANGE);
      }
      s.bone("birdhead", "bird", v(x, y + .28 * k, z + .06 * k));
      s.box(x - .1 * k, y + .26 * k, z - .04 * k, x + .1 * k, y + .44 * k, z + .18 * k, BLUE);
      s.box(x - .07 * k, y + .24 * k, z + .08 * k, x + .07 * k, y + .32 * k, z + .195 * k, PETAL);
      s.bar(v(x, y + .34 * k, z + .16 * k), v(x, y + .32 * k, z + .46 * k), v(1, 0, 0), .05 * k, .055 * k, DARK);
      s.bar(v(x, y + .46 * k, z + .1 * k), v(x, y + .46 * k, z - .12 * k), v(1, 0, 0), .08 * k, .05 * k, BLUEL);
      for (int d = -1; d <= 1; d += 2) {
         s.box(x + d * .1 * k - .012 * k, y + .33 * k, z + .08 * k, x + d * .1 * k + .012 * k, y + .38 * k, z + .13 * k, DARK);
         s.box(x + d * .1 * k - .01 * k, y + .3 * k, z - .02 * k, x + d * .1 * k + .01 * k, y + .35 * k, z + .06 * k, ORANGE);
         s.bone("wing" + side(d), "bird", v(x + d * .11 * k, y + .26 * k, z + .02 * k));
         s.bar(v(x + d * .12 * k, y + .25 * k, z + .06 * k), v(x + d * .12 * k, y + .13 * k, z - .3 * k), v(0, 1, 0), .17 * k, .03 * k, BLUE);
         s.bar(v(x + d * .135 * k, y + .22 * k, z + .04 * k), v(x + d * .135 * k, y + .16 * k, z - .16 * k), v(0, 1, 0), .07 * k, .02 * k, BLUEL);
      }
   }

   /**
    * Bones: hips; legL, legR; body (the barrel) with drum, pinL, pinR, coat0 to coat4 with their hems tail0..; head with paddle, hat, bird; armL, foreL, anchor;
    * armR, foreR, key. On the ground: thrown (the anchor when it is out), l0.. its chain, j0.. the water out of its mouth.
    */
   private static void marl(SculptProps s) {
      s.bone("hips", "root", v(0, 1.2, 0));
      s.disc(v(0, 1.18, 0), v(0, 1, 0), .62, .3, 8, RUSTD);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * .5, 1.2, 0));
         s.limb(v(d * .46, 1.25, 0), v(d * .66, .68, .1), .42, IRON);
         s.disc(v(d * .68, .68, .12), v(1, 0, 0), .27, .5, 6, RUST);
         s.limb(v(d * .66, .7, .1), v(d * .6, .14, -.02), .36, OAKD);
         s.ring(v(d * .62, .4, .03), v(0, 1, 0), .24, .07, .1, 8, RUSTL, 0);
         // a clog of iron-shod wood
         s.box(d * .6 - .3, 0, -.34, d * .6 + .3, .2, .56, OAKD);
         s.box(d * .6 - .33, .02, .3, d * .6 + .33, .25, .6, RUST);
         s.box(d * .6 - .32, 0, -.36, d * .6 + .32, .09, -.2, RUSTD);
      }
      // the barrel
      s.bone("body", "hips", v(0, 1.25, 0));
      double[][] out = {{.74, 1.16}, {.93, 1.55}, {1.03, 2.05}, {1.0, 2.5}, {.82, 3.0}};
      GateD2Shapes.lathe(s, v(0, 0, 0), out, 16, .14, OAKW, OAKG, OAKW, OAKD);
      s.disc(v(0, 1.2, 0), v(0, 1, 0), .74, .12, 8, OAKD);
      s.disc(v(0, 2.98, 0), v(0, 1, 0), .84, .14, 8, OAKD);
      for (double[] hoop : new double[][] {{1.32, .87}, {1.68, 1.02}, {2.62, 1.0}, {2.92, .91}}) {
         s.ring(v(0, hoop[0], 0), v(0, 1, 0), hoop[1], .07, .15, 18, hoop[0] > 2 ? RUST : RUSTD, 0);
         for (int i = 0; i < 9; i++) {
            double a = Math.PI * 2 * i / 9 + hoop[0];
            s.box(Math.sin(a) * (hoop[1] + .05) - .04, hoop[0] - .04, Math.cos(a) * (hoop[1] + .05) - .04, Math.sin(a) * (hoop[1] + .05) + .04, hoop[0] + .04, Math.cos(a) * (hoop[1] + .05) + .04, RUSTL);
         }
      }
      for (int i = 0; i < 11; i++) {
         // the river stood in it once: weed, low down
         double a = 1.2 + i * .42, y = 1.3 + .3 * hash(i, 1, 5);
         s.bar(v(Math.sin(a) * .95, y + .3, Math.cos(a) * .95), v(Math.sin(a) * .88, y - .3 * hash(i, 2, 5), Math.cos(a) * .88), v(Math.cos(a), 0, -Math.sin(a)), .24, .06, i % 3 == 0 ? MOSSL : WEED);
      }
      // the drum in its chest, in a frame
      s.box(-.56, 1.62, .78, .56, 2.5, .98, DARK);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .6 - .09, 1.5, .74, d * .6 + .09, 2.62, 1.2, RUST);
         s.disc(v(d * .69, 2.06, 1.08), v(1, 0, 0), .17, .1, 6, BRASS);
      }
      s.box(-.66, 2.5, .8, .66, 2.66, 1.18, RUSTD);
      s.box(-.66, 1.46, .8, .66, 1.6, 1.18, RUSTD);
      s.bone("drum", "body", v(0, 2.06, 1.06));
      s.disc(v(0, 2.06, 1.06), v(1, 0, 0), .25, .94, 7, IRON);
      for (int i = 0; i < 6; i++) {
         s.ring(v(-.36 + i * .145, 2.06, 1.06), v(1, 0, 0), .33, .11, .11, 9, i % 2 == 0 ? IRONL : RUSTL, 0);
      }
      // racks on its shoulders, a pinion in each
      for (int d = -1; d <= 1; d += 2) {
         s.bone("body", "hips", null);
         s.box(d * .96 - .1, 2.6, -.42, d * .96 + .1, 4.25, -.24, RUSTD);
         for (int i = 0; i < 11; i++) {
            s.box(d * .96 - .1, 2.78 + i * .13, -.24, d * .96 + .1, 2.84 + i * .13, -.15, RUST);
         }
         s.disc(v(d * .92, 2.86, 0), v(1, 0, 0), .38, .46, 7, RUSTD);
         s.disc(v(d * 1.02, 2.86, 0), v(1, 0, 0), .26, .5, 6, RUST);
         s.bone("pin" + side(d), "body", v(d * .98, 3.3, .02));
         GateD2Shapes.cog(s, v(d * .98, 3.3, .02), v(1, 0, 0), .2, .14, 8, BRASS, IRON);
      }
      // the oilskin: five strips from the shoulders, each in two
      for (int i = 0; i < 5; i++) {
         double a = Math.toRadians(180 + (i - 2) * 33), sx = Math.sin(a), cz = Math.cos(a), w = .72;
         s.bone("coat" + i, "body", v(sx * .92, 3.02, cz * .92));
         s.bar(v(sx * .86, 3.1, cz * .86), v(sx * 1.2, 1.9, cz * 1.2), v(cz, 0, -sx), w * .92, .08, i % 2 == 0 ? OIL : OILD);
         s.bar(v(sx * .8, 3.12, cz * .8), v(sx * 1.14, 2.72, cz * 1.14), v(cz, 0, -sx), w * 1.02, .12, OIL);
         s.bone("tail" + i, "coat" + i, v(sx * 1.2, 1.92, cz * 1.2));
         s.bar(v(sx * 1.2, 1.96, cz * 1.2), v(sx * 1.36, .62 + .24 * hash(i, 1, 6), cz * 1.36), v(cz, 0, -sx), w * 1.12, .07, i % 2 == 0 ? OIL : OILD);
         for (int k = 0; k < 2; k++) {
            double off = (k - .5) * .42;
            s.bar(v(sx * 1.34 + cz * off, .9, cz * 1.34 - sx * off), v(sx * 1.4 + cz * off, .4 + .3 * hash(i, k, 7), cz * 1.4 - sx * off), v(cz, 0, -sx), .22, .06, k == 0 ? OILD : OIL);
         }
      }
      // the head: a sluice, posts and lintel; what looks out of it
      s.bone("head", "body", v(0, 3.02, 0));
      s.box(-.5, 3.02, -.34, .5, 4.08, .3, DARK);
      s.box(-.56, 3.0, -.42, .56, 4.1, -.32, OAKD);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .58 - .12, 2.98, -.36, d * .58 + .12, 4.14, .5, OAKW);
         s.box(d * .58 - .14, 3.1, .42, d * .58 + .14, 3.2, .54, RUST);
         s.box(d * .58 - .14, 3.92, .42, d * .58 + .14, 4.02, .54, RUST);
         s.disc(v(d * .23, 3.83, .31), v(0, 0, 1), .13, .08, 6, EYES);
         s.disc(v(d * .23, 3.83, .29), v(0, 0, 1), .17, .06, 6, RUSTD);
      }
      s.box(-.76, 4.06, -.42, .76, 4.24, .56, OAKG);
      s.box(-.6, 2.98, .1, .6, 3.1, .58, OAKD);
      s.bone("paddle", "head", v(0, 3.1, .4));
      for (int i = 0; i < 4; i++) {
         s.box(-.45 + i * .225, 3.1, .36, -.235 + i * .225, 3.66 + .03 * (i % 2), .46, i % 2 == 0 ? OAKG : OAKW);
      }
      s.box(-.45, 3.2, .45, .45, 3.28, .5, RUST);
      s.box(-.45, 3.5, .45, .45, 3.58, .5, RUST);
      s.box(-.05, 3.56, .43, .05, 4.36, .49, IRONL);
      // drips: a moustache of weed under the sill
      s.bone("head", "body", null);
      for (int i = 0; i < 9; i++) {
         s.bar(v(-.44 + i * .11, 3.08, .56), v(-.46 + i * .115, 2.84 - .3 * hash(i, 1, 8) - (i == 0 || i == 8 ? .16 : 0), .64), v(1, 0, 0), .11, .06, i % 3 == 1 ? MOSSL : WEED);
      }
      s.bone("hat", "head", v(0, 4.22, 0));
      GateD2Shapes.lathe(s, v(0, 0, .04), new double[][] {{1.12, 4.18}, {.98, 4.3}, {.62, 4.38}, {.56, 4.62}, {.38, 4.8}, {.06, 4.86}}, 12, .13, MOSS, MOSSL, MOSS);
      s.disc(v(0, 4.27, .04), v(0, 1, 0), .98, .12, 8, MOSS);
      s.ring(v(0, 4.44, .04), v(0, 1, 0), .62, .05, .1, 12, ROPE, 0);
      for (int i = 0; i < 16; i++) {
         double a = i * 2.4, r = 1.0 + .1 * hash(i, 1, 9);
         s.bar(v(Math.sin(a) * r, 4.2, .04 + Math.cos(a) * r), v(Math.sin(a) * (r + .06), 4.2 - .1 - .3 * hash(i, 2, 9), .04 + Math.cos(a) * (r + .06)), v(Math.cos(a), 0, -Math.sin(a)), .13, .05, i % 3 == 0 ? MOSSL : WEED);
      }
      for (int i = 0; i < 4; i++) {
         double x = -.62 + .2 * i, z = .5 - .22 * i;
         s.limb(v(x, 4.3, z), v(x - .05, 4.56 + .06 * i, z + .05), .03, WEED);
         s.disc(v(x - .05, 4.57 + .06 * i, z + .06), v(0, .7, .7), .08, .03, 4, PETAL);
         s.disc(v(x - .05, 4.585 + .06 * i, z + .075), v(0, .7, .7), .03, .03, 4, BRASS);
      }
      kingfisher(s, "hat", .62, 4.34, .34, 1.15);
      // arms: iron, sleeves of oilskin
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "body", v(d * 1.02, 2.84, 0));
         s.limb(v(d * 1.0, 2.86, 0), v(d * 1.5, 2.08, .08), .36, OIL);
         s.disc(v(d * 1.5, 2.06, .08), v(1, 0, 0), .25, .4, 6, RUST);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 1.5, 2.06, .08));
         s.limb(v(d * 1.5, 2.04, .1), v(d * 1.56, 1.46, .62), .3, IRON);
         s.limb(v(d * 1.52, 1.9, .24), v(d * 1.55, 1.62, .48), .42, OILD);
         s.box(d * 1.56 - .2, 1.18, .52, d * 1.56 + .2, 1.56, .88, RUSTD);
         for (int f = 0; f < 3; f++) {
            s.box(d * 1.56 - .24, 1.22 + f * .11, .74, d * 1.56 + .24, 1.31 + f * .11, .98, RUST);
         }
      }
      // the windlass key, as long as a man is high and half as much again
      double kx = -1.56, kz = .88;
      s.bone("key", "foreR", v(kx, 1.36, kz));
      s.limb(v(kx, .2, kz), v(kx, 3.35, kz), .13, IRONL);
      s.ring(v(kx, 1.0, kz), v(0, 1, 0), .1, .06, .12, 6, RUST, 0);
      s.ring(v(kx, 2.6, kz), v(0, 1, 0), .1, .06, .12, 6, RUST, 0);
      s.limb(v(kx, 3.3, kz - .5), v(kx, 3.3, kz + .5), .16, IRONL);
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(kx, 3.3, kz + d * .5), v(0, 0, 1), .13, .22, 5, OAKW);
      }
      s.box(kx - .2, 0, kz - .2, kx + .2, .42, kz + .2, RUSTD);
      s.ring(v(kx, .38, kz), v(0, 1, 0), .24, .08, .12, 8, RUST, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * i / 2;
         s.limb(v(kx + Math.cos(a) * .18, .16, kz + Math.sin(a) * .18), v(kx + Math.cos(a) * .4, .16, kz + Math.sin(a) * .4), .16, RUST);
      }
      s.bone("anchor", "foreL", v(1.56, 1.3, .9));
      anchor(s, 1.56, 1.26, .9, 1.0);
      s.bone("thrown", "root", v(0, 0, 0));
      anchor(s, 0, 0, 0, 1.25);
      for (int i = 0; i < LINKS; i++) {
         s.bone("l" + i, "root", v(0, 0, 0));
         GateD2Shapes.link(s, v(0, 0, 0), v(0, 0, 1), i % 2 == 0 ? v(1, 0, 0) : v(0, 1, 0), .62, .3, .1, i % 4 == 1 ? RUSTL : i % 2 == 0 ? RUST : IRONL);
      }
      for (int i = 0; i < JETS; i++) {
         s.bone("j" + i, "root", v(0, 0, 0));
         double r = .3 + .045 * i;
         s.disc(v(0, 0, 0), v(0, 0, 1), r, 1.3, 6, i % 3 == 1 ? RIVERL : RIVER);
         for (int k = 0; k < 6; k++) {
            double a = k * 1.05 + i * .7, q = r * 1.02;
            s.bar(v(Math.cos(a) * q, Math.sin(a) * q, -.55), v(Math.cos(a + .5) * q * 1.08, Math.sin(a + .5) * q * 1.08, .7), v(-Math.sin(a), Math.cos(a), 0), .12 + .1 * hash(i, k, 10), .06, FOAM);
         }
      }
      GateD2Shapes.lane(s, "wlane", GateD2Marl.WIDE, 4);
      GateD2Shapes.sector(s, "wkey", 1.2, GateD2Marl.KEY, GateD2Marl.ARC);
      GateD2Shapes.sector(s, "wjet", 1.4, GateD2Marl.JET, GateD2Marl.NARROW * 2 + 4);
      GateD2Shapes.sector(s, "wwhirl", GateD2Marl.NEAR, GateD2Marl.ROUND, 360);
   }

   /** It hangs from its ring at x, y, z. */
   private static void anchor(SculptProps s, double x, double y, double z, double k) {
      s.ring(v(x, y - .06 * k, z), v(0, 0, 1), .13 * k, .06 * k, .07 * k, 8, IRONL, 0);
      s.limb(v(x, y - .16 * k, z), v(x, y - 1.12 * k, z), .14 * k, IRON);
      s.limb(v(x, y - .3 * k, z - .4 * k), v(x, y - .3 * k, z + .4 * k), .11 * k, OAKD);
      double[] last = v(x, y - 1.12 * k, z);
      for (int d = -1; d <= 1; d += 2) {
         double[] a = last, b = v(x + d * .34 * k, y - 1.02 * k, z), c = v(x + d * .58 * k, y - .74 * k, z);
         s.limb(a, b, .16 * k, IRON);
         s.limb(b, c, .13 * k, IRON);
         s.bar(v(c[0] - d * .16 * k, c[1] - .06 * k, z), v(c[0] + d * .05 * k, c[1] + .16 * k, z), v(0, 0, 1), .32 * k, .07 * k, RUST);
      }
      s.shard(v(x, y - 1.1 * k, z), v(x, y - 1.32 * k, z), .16 * k, RUST);
   }

   /**
    * Two open cuffs and five links between. Bones: front with its jaws frontL, frontR and lock (the face); back with backL, backR; k0 to k4.
    */
   private static void fetter(SculptProps s) {
      for (int e = 0; e < 2; e++) {
         String name = e == 0 ? "front" : "back";
         double z = e == 0 ? .52 : -.52;
         s.bone(name, "root", v(0, .16, z));
         // the hinge, which it stands on
         s.disc(v(0, .12, z), v(0, 0, 1), .12, .3, 6, BRASS);
         for (int d = -1; d <= 1; d += 2) {
            s.bone(name + side(d), name, v(0, .12, z));
            double[] last = v(0, .1, z);
            for (int i = 1; i <= 6; i++) {
               double a = -Math.PI / 2 + d * i * Math.PI / 6.6;
               double[] p = v(Math.cos(a) * .42, .52 + Math.sin(a) * .42, z);
               s.bar(last, p, v(0, 0, 1), .24, .13, i % 2 == 0 ? RUST : RUSTL);
               s.bar(last, p, v(0, 0, 1), .09, .19, IRON);
               if (i == 3 || i == 5) {
                  s.box(p[0] - .05, p[1] - .05, z + .1, p[0] + .05, p[1] + .05, z + .16, BRASS);
               }
               last = p;
            }
            // teeth where it shuts
            s.shard(last, v(last[0] * .3, last[1] + .02, z), .13, IRONL);
         }
      }
      // a padlock for a face
      s.bone("lock", "front", v(0, .3, .66));
      s.box(-.17, .13, .6, .17, .47, .78, BRASS);
      s.box(-.19, .4, .59, .19, .46, .8, RUSTD);
      s.disc(v(0, .3, .79), v(0, 0, 1), .045, .02, 5, DARK);
      s.box(-.02, .18, .78, .02, .3, .795, DARK);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .1 - .035, .33, .775, d * .1 + .035, .38, .8, EYES);
         s.limb(v(d * .1, .46, .69), v(d * .06, .62, .69), .05, IRONL);
      }
      s.limb(v(-.07, .62, .69), v(.07, .62, .69), .05, IRONL);
      for (int i = 0; i < SHORT; i++) {
         double z = .34 - i * .17;
         s.bone("k" + i, "root", v(0, .3, z));
         GateD2Shapes.link(s, v(0, .3, z), v(0, 0, 1), i % 2 == 0 ? v(1, 0, 0) : v(0, 1, 0), .3, .2, .065, i % 2 == 0 ? RUST : IRONL);
      }
      GateD2Shapes.lane(s, "wlane", GateD2Fetter.HALF, 2);
      GateD2Shapes.sector(s, "wring", 0, GateD2Fetter.ROUND, 360);
   }

   /** Bones: legL, legR; body with jaw and brow; armL; armR; door; pole with tip. */
   private static void gatehand(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * .2, .55, 0));
         s.limb(v(d * .18, .62, 0), v(d * .3, .26, .06), .24, BARK);
         s.limb(v(d * .3, .3, .06), v(d * .32, .06, 0), .28, OAKD);
         for (int f = -1; f <= 1; f++) {
            s.shard(v(d * .32, .1, .06), v(d * .32 + f * .16, .04, .36), .15, BARK);
         }
      }
      s.bone("body", "root", v(0, .55, 0));
      GateD2Shapes.lathe(s, v(0, 0, 0), new double[][] {{.3, .42}, {.38, .8}, {.37, 1.5}, {.4, 2.05}}, 9, .14, BARK, OAKD, BARK, OAKG);
      s.disc(v(0, 1.2, 0), v(0, 1, 0), .3, 1.5, 5, OAKD);
      s.disc(v(0, 2.08, 0), v(0, 1, 0), .47, .16, 7, RUST);
      s.disc(v(0, 2.2, 0), v(0, 1, 0), .34, .14, 6, RUSTD);
      s.shard(v(0, 2.2, 0), v(0, 2.44, 0), .22, RUST);
      for (int i = 0; i < 3; i++) {
         s.ring(v(0, .78 + i * .1, 0), v(.05 * (i - 1), 1, .04), .44, .1, .1, 12, ROPE, 0);
      }
      s.limb(v(.3, .82, .34), v(.36, .42, .42), .09, ROPE);
      // the face somebody carved when it was new
      s.bar(v(0, 1.88, .4), v(0, 1.2, .43), v(1, 0, 0), .56, .1, CARVED);
      s.bar(v(0, 1.72, .46), v(0, 1.46, .56), v(1, 0, 0), .13, .14, CARVED);
      s.box(-.09, 1.41, .44, .09, 1.5, .62, CARVED);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .16 - .085, 1.6, .44, d * .16 + .085, 1.71, .475, DARK);
         s.box(d * .16 - .035, 1.625, .46, d * .16 + .035, 1.685, .49, EYES);
         s.bar(v(d * .08, 1.4, .48), v(d * .24, 1.3, .46), v(0, 1, 0), .07, .07, OAKG);
      }
      s.bone("brow", "body", v(0, 1.76, .46));
      s.bar(v(-.29, 1.8, .47), v(0, 1.74, .52), v(0, 1, 0), .1, .12, BARK);
      s.bar(v(.29, 1.8, .47), v(0, 1.74, .52), v(0, 1, 0), .1, .12, BARK);
      s.bone("jaw", "body", v(0, 1.28, .42));
      for (int i = 0; i < 9; i++) {
         double x = -.24 + i * .06;
         s.bar(v(x, 1.27, .47), v(x * 1.15, .92 - .16 * hash(i, 1, 12) + Math.abs(x) * .7, .56), v(1, 0, 0), .075, .06, i % 3 == 0 ? MOSSL : WEED);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "body", v(d * .38, 1.42, 0));
         s.disc(v(d * .42, 1.42, 0), v(1, 0, 0), .17, .2, 6, RUSTD);
         s.limb(v(d * .42, 1.42, 0), v(d * .66, 1.1, .2), .18, BARK);
         s.limb(v(d * .66, 1.12, .2), v(d * .5, 1.02, .62), .16, OAKG);
         s.box(d * .5 - .11, .92, .56, d * .5 + .11, 1.12, .78, OAKD);
      }
      // a door off a lock-house
      s.bone("door", "body", v(0, 1.1, .8));
      for (int i = 0; i < 6; i++) {
         double x = -.75 + i * .25, h = hash(i, 3, 13);
         s.box(x + .008, .16 + .12 * h, .8, x + .242, 1.98 - .1 * hash(i, 4, 13), .92, h > .6 ? OAKG : h > .3 ? OAKW : OAKD);
      }
      for (double y : new double[] {.46, 1.62}) {
         s.box(-.72, y - .07, .9, .56, y + .07, .96, RUST);
         s.shard(v(.5, y, .93), v(.78, y, .93), .13, RUST);
         for (int i = 0; i < 4; i++) {
            s.disc(v(-.6 + i * .32, y, .97), v(0, 0, 1), .045, .04, 4, RUSTL);
         }
      }
      s.bar(v(-.6, .5, .78), v(.6, 1.6, .78), v(0, 0, 1), .06, .16, OAKD);
      s.ring(v(.42, 1.04, .99), v(0, 0, 1), .13, .05, .05, 8, IRONL, 0);
      s.box(.36, 1.12, .92, .48, 1.24, 1.0, IRON);
      // a boat number, nearly gone
      s.ring(v(-.2, 1.08, .925), v(0, 0, 1), .15, .05, .02, 10, PALEF, .2);
      s.bar(v(.06, .9, .925), v(.06, 1.26, .925), v(0, 0, 1), .02, .05, PALEF);
      // the boathook
      s.bone("pole", "armR", v(-.56, 1.02, .66));
      s.limb(v(-.62, .1, .62), v(-.62, 3.1, .62), .08, OAKG);
      s.ring(v(-.62, 1.5, .62), v(0, 1, 0), .06, .04, .16, 6, ROPE, 0);
      s.bone("tip", "pole", v(-.62, 3.08, .62));
      s.limb(v(-.62, 2.98, .62), v(-.62, 3.24, .62), .13, RUSTD);
      s.shard(v(-.62, 3.2, .62), v(-.62, 3.62, .62), .12, IRONL);
      s.limb(v(-.62, 3.24, .62), v(-.62, 3.36, .84), .08, IRONL);
      s.limb(v(-.62, 3.36, .84), v(-.62, 3.18, .98), .08, IRONL);
      s.shard(v(-.62, 3.2, .97), v(-.62, 2.98, .92), .08, IRONL);
      GateD2Shapes.lane(s, "wshove", GateD2Gatehand.HALF, 2);
      GateD2Shapes.lane(s, "whook", GateD2Gatehand.THIN, 2);
   }
}
