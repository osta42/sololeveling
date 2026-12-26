package com.sololeveling;

import static com.sololeveling.GateB2Shapes.CREAM;
import static com.sololeveling.GateB2Shapes.DARKW;
import static com.sololeveling.GateB2Shapes.GOLDCLOTH;
import static com.sololeveling.GateB2Shapes.GOLDM;
import static com.sololeveling.GateB2Shapes.INK;
import static com.sololeveling.GateB2Shapes.LACQ;
import static com.sololeveling.GateB2Shapes.ORANGEL;
import static com.sololeveling.GateB2Shapes.PORC;
import static com.sololeveling.GateB2Shapes.REDEYE;
import static com.sololeveling.GateB2Shapes.REDL;
import static com.sololeveling.GateB2Shapes.SILKB;
import static com.sololeveling.GateB2Shapes.SILKR;
import static com.sololeveling.GateB2Shapes.STEAM;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The bodies of the Lantern Night: customers, sellers, acrobats, the doorkeeper, and Madam Nine. Sixteenths of a block, feet at 0, facing south; what is at +x is called R. */
public final class GateB2Bodies {
   /** What is behind every mask here. */
   private static final Mat NOBODY = mat(Sculpt.CLOTH, 0, 0, 0x0c0a10, 0x08070b), BLUSH = mat(Sculpt.CLOTH, 0, 0, 0xe0a8a0);
   private static final Mat[] ROBES = {mat(Sculpt.CLOTH, 0, .05, 0x3a4458, 0x323b4d, 0x434e63), mat(Sculpt.CLOTH, 0, .05, 0x5a4a5e, 0x4f4153, 0x66546a), mat(Sculpt.CLOTH, 0, .05, 0x4c5a4c, 0x424f42, 0x576657), mat(Sculpt.CLOTH, 0, .05, 0x6a5440, 0x5c4937, 0x78604a),
      mat(Sculpt.CLOTH, 0, .05, 0x6b6670, 0x5e5963, 0x78737e)};
   private static final Mat[] LININGS = {mat(Sculpt.CLOTH, 0, .05, 0x8a6a48, 0x7c5e3f), mat(Sculpt.CLOTH, 0, .05, 0xc0a878, 0xb09a6c), mat(Sculpt.CLOTH, 0, .05, 0xb87848, 0xa86c40), mat(Sculpt.CLOTH, 0, .05, 0x34404e, 0x2c3743), mat(Sculpt.CLOTH, 0, .05, 0x7a2a30, 0x6c242a)};
   private static final Mat STRAW = mat(Sculpt.PLANK, 0, .05, 0xb89a5c, 0xa88c52, 0xc8a968), WORK = mat(Sculpt.CLOTH, 0, .05, 0x54453a, 0x493c32, 0x5f4f43), CHEEKS = mat(Sculpt.CLOTH, 0, .2, 0x8a5430, 0x7c4a2a, 0x98603a),
      CHALK = mat(Sculpt.CLOTH, 0, .05, 0xd6d0cc, 0xc6c0bc, 0xe4dfdb), CRIMSON = mat(Sculpt.CLOTH, .1, .15, 0xc01a28, 0xa81622, 0xd42432), INDIGO = mat(Sculpt.CLOTH, 0, .05, 0x252f5a, 0x1f284e, 0x2d3868), MOONW = mat(Sculpt.CLOTH, .1, .2, 0xe8e2d2, 0xdcd5c4),
      SCREEN = mat(Sculpt.CLOTH, 0, .1, 0xd9c48a, 0xccb67c, 0xe4d29c), TIGER = mat(Sculpt.CLOTH, 0, .1, 0xd08030, 0xc07428), WATER = mat(Sculpt.CLOTH, 0, .1, 0x3a6a88, 0x325e7a), REED = mat(Sculpt.CLOTH, 0, .1, 0x4e6a44, 0x445e3c), GREYM = mat(Sculpt.CLOTH, .1, .1, 0x8a868e, 0x78747c),
      HAIR = mat(Sculpt.CLOTH, 0, .5, 0x121016, 0x0d0b10, 0x1a1720);
   static final int PANELS = 18, RIBS = 16, LINKS = 6;

   private GateB2Bodies() {
   }

   static void make(String name, SculptProps s) {
      if (name.startsWith("reveller")) {
         reveller(s, name.charAt(8) - '0');
      } else if (name.equals("seller")) {
         seller(s);
      } else if (name.equals("tumbler")) {
         tumbler(s);
      } else if (name.equals("doorkeeper")) {
         doorkeeper(s);
      } else if (name.equals("nine")) {
         nine(s);
      }
   }

   // ---------------------------------------------------------------- the Reveller

   /** A long robe, wide sleeves, a fan; a calm white mask before and an angry red one behind. */
   private static void reveller(SculptProps s, int n) {
      Mat robe = ROBES[n % 5], lining = LININGS[n % 5];
      s.bone("body", "root", v(0, 17, 0));
      s.box(-4.4, 16, -2.8, 4.4, 26, 2.8, robe);
      s.box(-5.2, 22, -2.6, 5.2, 26.6, 2.6, robe);
      s.box(-4.8, 15, -3.2, 4.8, 18.8, 3.2, lining);
      s.box(-2.4, 14.6, -4.6, 2.4, 19.6, -3, lining);
      s.bar(v(-4, 26.4, 2.9), v(1.8, 18.6, 3.2), v(0, 0, 1), .6, 1.9, lining);
      s.bar(v(4, 26.4, 2.8), v(-1.8, 18.6, 3.1), v(0, 0, 1), .6, 1.9, lining);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), q = Math.sin(a), r = 6.4 + .8 * hash(i, n, 1);
         s.bone("hem" + (c >= 0 ? 0 : 1) + (q >= 0 ? 0 : 1), "body", v(0, 17, 0));
         s.bar(v(c * 3.4, 17, q * 2.6), v(c * r, 1, q * (r - 1)), v(-q, 0, c), 3.8, .8, i % 4 == 1 ? lining : robe);
         s.bar(v(c * (r - .5), 2.6, q * (r - 1.5)), v(c * (r + .1), .5, q * (r - .9)), v(-q, 0, c), 3.9, 1, lining);
         if (i % 3 == 0) {
            // a small pattern in the cloth
            s.box(c * (r - 1.4) - .7, 6.4, q * (r - 2.2) - .7, c * (r - 1.4) + .7, 7.8, q * (r - 2.2) + .7, lining);
         }
      }
      s.bone("head", "body", v(0, 27, 0));
      s.box(-1.4, 25.6, -1.4, 1.4, 28, 1.4, NOBODY);
      s.box(-3, 27, -2.6, 3, 33, 2.6, NOBODY);
      s.box(-3.5, 30, -2.4, 3.5, 34, 2.4, robe);
      s.box(-3.6, 27.4, -1.6, -2.8, 32, 1.6, robe);
      s.box(2.8, 27.4, -1.6, 3.6, 32, 1.6, robe);
      s.bone("white", "head", v(0, 30, 2.6));
      s.box(-2.8, 29.2, 2.5, 2.8, 33.6, 3.5, PORC);
      s.box(-2.2, 27, 2.5, 2.2, 29.4, 3.7, PORC);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * .7, 30.9, 3.65), v(e * 2.1, 30.8, 3.6), v(0, 1, 0), .36, .3, INK);
         s.box(e * 1.8 - .4, 29.2, 3.5, e * 1.8 + .4, 29.9, 3.75, BLUSH);
      }
      s.box(-.6, 28.1, 3.6, .6, 28.6, 3.9, SILKR);
      s.bone("tears", "white", v(0, 30, 3.6));
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 1.4 - .22, 27.6, 3.6, e * 1.4 + .22, 30.7, 4, INK);
      }
      // the other one, in two halves
      for (int e = -1; e <= 1; e += 2) {
         s.bone(e < 0 ? "redL" : "redR", "head", v(e * 1, 30, -2.6));
         s.box(Math.min(0, e * 3.1), 29, -3.6, Math.max(0, e * 3.1), 33.8, -2.5, SILKR);
         s.box(Math.min(0, e * 2.5), 26.6, -3.9, Math.max(0, e * 2.5), 29.2, -2.5, SILKR);
         s.bar(v(e * .5, 30.3, -3.8), v(e * 2.5, 31.7, -3.7), v(0, 1, 0), .8, .3, REDEYE);
         s.bar(v(e * .4, 31.4, -3.9), v(e * 2.9, 33.2, -3.8), v(0, 1, 0), .8, .6, INK);
         s.bar(v(e * 1.9, 33.6, -3), v(e * 3.2, 36.6, -3.4), v(1, 0, 0), 1, 1, GOLDM);
         s.box(Math.min(0, e * 1.9), 27.2, -4.2, Math.max(0, e * 1.9), 28.4, -3.8, INK);
         s.box(e * 1.1 - .3, 27.6, -4.4, e * 1.1 + .3, 28.6, -4, PORC);
      }
      for (int e = -1; e <= 1; e += 2) {
         String q = e < 0 ? "L" : "R";
         double[] sh = v(e * 5, 25, 0), el = v(e * 7, 19.4, .8), wr = v(e * 6.4, 15.4, 4);
         s.bone("arm" + q, "body", sh);
         s.limb(sh, el, 3.6, robe);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(mix(sh, el, .9), wr, 3.4, robe);
         s.bar(mix(el, wr, .45), v(wr[0] + e * .4, wr[1] - 6, wr[2] - 1.4), v(0, .4, 1), 5.4, 1.4, robe);
         s.bar(v(wr[0] + e * .4, wr[1] - 5.4, wr[2] - 1.3), v(wr[0] + e * .4, wr[1] - 6.6, wr[2] - 1.6), v(0, .4, 1), 5.6, 1.6, lining);
         s.limb(wr, v(wr[0], wr[1] - .4, wr[2] + 1.8), 1.6, NOBODY);
      }
      // the fan: five leaves that open like a hand
      for (int k = 0; k < 7; k++) {
         s.bone("fan" + k, "foreR", v(6.4, 15, 5.6));
         s.bar(v(6.4 + k * .04, 15, 5.8), v(6.4 + k * .04, 15.2, 13.4), v(0, 1, 0), 1.9, .16, k % 2 == 0 ? CREAM : SILKR);
         s.limb(v(6.4 + k * .04, 15, 5.4), v(6.4 + k * .04, 15.2, 13.6), .28, DARKW);
      }
   }

   // ---------------------------------------------------------------- the Yoke Seller

   private static void seller(SculptProps s) {
      s.bone("body", "root", v(0, 15, 0));
      s.box(-4.6, 13.6, -3, 4.6, 19, 3.4, WORK);
      s.bone("chest", "body", v(0, 18, 0));
      s.bar(v(0, 17.4, -.6), v(0, 28, 3.6), v(1, 0, 0), 10, 6.6, WORK);
      s.bar(v(0, 18, 2.8), v(0, 27, 6.7), v(1, 0, 0), 4.4, .6, CREAM);
      s.box(-5, 15.4, -3.4, 5, 17.6, 3.8, SILKR);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, c = Math.cos(a), q = Math.sin(a);
         s.bone("coat" + i % 3, "body", v(0, 15, 0));
         s.bar(v(c * 3.6, 15.6, q * 2.8), v(c * 5.8, 6.6 + hash(i, 1, 2), q * 5), v(-q, 0, c), 3.6, .8, i % 3 == 0 ? CREAM : WORK);
      }
      for (int e = -1; e <= 1; e += 2) {
         String q = e < 0 ? "L" : "R";
         s.bone("leg" + q, "body", v(e * 2.4, 14, 0));
         s.limb(v(e * 2.4, 14, 0), v(e * 3, 7.4, 1.6), 3.2, WORK);
         s.bone("shin" + q, "leg" + q, v(e * 3, 7.4, 1.6));
         s.limb(v(e * 3, 7.8, 1.6), v(e * 3, 1.6, -.4), 2.4, CREAM);
         s.box(e * 3 - 1.5, 0, -2, e * 3 + 1.5, 1.8, 3, DARKW);
         double[] sh = v(e * 5.2, 26, 3), el = v(e * 8.6, 23.4, 5.4), wr = v(e * 10.6, 29, 4.4);
         s.bone("arm" + q, "chest", sh);
         s.limb(sh, el, 3.2, WORK);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, wr, 2.4, CREAM);
         s.box(wr[0] - 1.1, wr[1] - .6, wr[2] - 1.1, wr[0] + 1.1, wr[1] + 1.2, wr[2] + 1.1, NOBODY);
      }
      // the mask with full cheeks under a flat hat
      s.bone("head", "chest", v(0, 28, 4));
      s.box(-3, 27.4, 1.6, 3, 33.4, 6.6, NOBODY);
      s.box(-3, 28, 6.4, 3, 33.6, 7.6, CHEEKS);
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(e * 2, 29.4, 7.6), v(e * .3, 0, 1), 1.7, 1.2, 4, CHEEKS);
         s.bar(v(e * .7, 31.6, 7.8), v(e * 2.3, 31.2, 7.7), v(0, 1, 0), .5, .3, INK);
         s.bar(v(e * .8, 32.8, 7.8), v(e * 2.6, 32.6, 7.6), v(0, 1, 0), .5, .4, INK);
      }
      s.disc(v(0, 28.4, 8.2), v(0, 0, 1), .7, .7, 3, INK);
      for (int k = 0; k < 4; k++) {
         s.disc(v(0, 33.6 + k * .9, 3.8), v(0, 1, 0), 8.6 - k * 2.3, .9, 7, STRAW);
      }
      s.disc(v(0, 37.2, 3.8), v(0, 1, 0), .9, .8, 3, SILKR);
      // the pole and what hangs from it
      s.bone("yoke", "chest", v(0, 29.6, 3));
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(0, 29.8, 2.4), v(e * 15, 30.4, 2.4), 1.5, DARKW);
         s.limb(v(e * 14.4, 30.4, 2.4), v(e * 27.4, 28.6, 2.4), 1.3, DARKW);
         s.limb(v(e * 26, 28.8, 2.4), v(e * 27, 28.7, 2.4), 1.8, GOLDM);
         String q = e < 0 ? "L" : "R";
         s.bone("lamp" + q, "yoke", v(e * 26.4, 28.4, 2.4));
         s.limb(v(e * 26.4, 28.4, 2.4), v(e * 26.4, 24, 2.4), .4, INK);
         s.disc(v(e * 26.4, 23.6, 2.4), v(0, 1, 0), 2.6, .9, 4, INK);
         s.disc(v(e * 26.4, 9.4, 2.4), v(0, 1, 0), 2.6, .9, 4, INK);
         s.box(e * 26.4 - .4, 4.8, 2, e * 26.4 + .4, 9, 2.8, GOLDM);
         s.bone("fire" + q, "lamp" + q, v(e * 26.4, 16.4, 2.4));
         s.disc(v(e * 26.4, 16.5, 2.4), v(0, 1, 0), 6, 7.6, 4, e < 0 ? REDL : ORANGEL);
         s.disc(v(e * 26.4, 16.5, 2.4), v(0, 1, 0), 4.5, 13.2, 4, e < 0 ? REDL : ORANGEL);
         for (int k = 0; k < 3; k++) {
            s.ring(v(e * 26.4, 13 + k * 3.5, 2.4), v(0, 1, 0), k == 1 ? 6.3 : 6.1, .4, .4, 8, DARKW, 0);
         }
      }
   }

   // ---------------------------------------------------------------- the Sash Tumbler

   private static void tumbler(SculptProps s) {
      s.bone("body", "root", v(0, 15, 0));
      s.box(-2.7, 14, -1.8, 2.7, 17, 1.8, CHALK);
      s.box(-3, 15.6, -2.1, 3, 17.6, 2.1, CRIMSON);
      s.bone("chest", "body", v(0, 17, 0));
      s.box(-2.4, 17, -1.6, 2.4, 20.6, 1.6, CHALK);
      s.box(-3.6, 20, -1.9, 3.6, 25, 1.9, CHALK);
      s.bar(v(-3.2, 25, 2), v(1.6, 17.6, 1.9), v(0, 0, 1), .5, 1, CRIMSON);
      s.bar(v(3.2, 25, 2), v(-1.6, 17.6, 1.9), v(0, 0, 1), .5, .98, CRIMSON);
      for (int e = -1; e <= 1; e += 2) {
         String q = e < 0 ? "L" : "R";
         s.bone("leg" + q, "body", v(e * 1.6, 14.6, 0));
         s.limb(v(e * 1.6, 14.8, 0), v(e * 1.9, 8, .5), 2.7, CHALK);
         s.bone("shin" + q, "leg" + q, v(e * 1.9, 8, .5));
         s.limb(v(e * 1.9, 8.4, .5), v(e * 1.9, 1.4, -.4), 2, CHALK);
         for (int k = 0; k < 3; k++) {
            s.box(e * 1.9 - 1.15, 2.2 + k * 1.5, -1.3, e * 1.9 + 1.15, 2.8 + k * 1.5, 1.1, CRIMSON);
         }
         s.box(e * 1.9 - 1, 0, -1.2, e * 1.9 + 1, 1.5, 2.4, INK);
         if (e > 0) {
            s.disc(v(e * 1.9 + 1.4, 2, 0), v(1, 0, 0), .6, .6, 4, GOLDM);
         }
         double[] sh = v(e * 3.6, 24.2, 0), el = v(e * 5.4, 19.4, .4), wr = v(e * 5.8, 14.8, 2);
         s.bone("arm" + q, "chest", sh);
         s.limb(sh, el, 2.2, CHALK);
         s.disc(sh, v(e, 0, 0), 1.7, 1.2, 4, CRIMSON);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, wr, 1.9, CHALK);
         s.limb(mix(el, wr, .66), mix(el, wr, .92), 2.5, CRIMSON);
         s.limb(wr, v(wr[0], wr[1] - .9, wr[2] + .5), 1.4, NOBODY);
         // five blocks of sash from each wrist
         String parent = "fore" + q;
         double y = wr[1];
         for (int k = 0; k < LINKS; k++) {
            String name = "sash" + q + k;
            s.bone(name, parent, v(wr[0] + e * .4, y, wr[2]));
            double y1 = y - 13.4;
            s.bar(v(wr[0] + e * .4, y + .5, wr[2]), v(wr[0] + e * .4, y1, wr[2]), v(0, 0, 1), 3.2 - k * .16, .34, k % 2 == 0 ? CRIMSON : SILKR);
            if (k == LINKS - 1) {
               s.box(wr[0] + e * .4 - .3, y1 - 1.6, wr[2] - 1.2, wr[0] + e * .4 + .3, y1 + .3, wr[2] + 1.2, GOLDM);
            }
            y = y1;
            parent = name;
         }
      }
      s.bone("head", "chest", v(0, 25.4, 0));
      s.box(-1.1, 24.6, -1, 1.1, 26.4, 1, NOBODY);
      s.box(-2.4, 26, -2.4, 2.4, 31, 2.2, NOBODY);
      s.box(-2.7, 28.6, -2.7, 2.7, 31.6, 2.4, CHALK);
      s.box(-2.6, 28.4, 2, 2.6, 31, 3, CREAM);
      s.bar(v(0, 29.2, 2.8), v(0, 28.2, 7.8), v(1, 0, 0), 1.1, 1.1, CREAM);
      s.box(-.7, 27.7, 7, .7, 28.9, 8.1, SILKR);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * .8, 29.6, 3.1), v(e * 2.1, 30.2, 3), v(0, 1, 0), .5, .3, INK);
      }
      // a topknot with a ribbon
      s.disc(v(0, 32.4, -.8), v(0, 1, 0), 1.2, 1.8, 4, INK);
      s.bone("tail", "head", v(0, 32.6, -1.4));
      s.bar(v(0, 32.8, -1.4), v(0, 24.6, -5.4), v(1, 0, 0), 1.5, .4, CRIMSON);
      s.bar(v(.8, 32.6, -1.4), v(1.6, 26.4, -5), v(1, 0, 0), 1, .3, SILKR);
   }

   // ---------------------------------------------------------------- the Doorkeeper

   private static void doorkeeper(SculptProps s) {
      s.bone("body", "root", v(0, 26, 0));
      for (int e = -1; e <= 1; e += 2) {
         String q = e < 0 ? "L" : "R";
         s.bone("leg" + q, "body", v(e * 6, 24, 0));
         s.limb(v(e * 6, 25, 0), v(e * 7.4, 13, 2), 9, INDIGO);
         s.bone("shin" + q, "leg" + q, v(e * 7.4, 13, 2));
         s.limb(v(e * 7.4, 14, 2), v(e * 7.4, 3, 0), 6.4, NOBODY);
         s.limb(v(e * 7.4, 9, 1.2), v(e * 7.4, 4.6, .4), 7.2, CREAM);
         // clogs on two teeth
         s.box(e * 7.4 - 4.2, 2, -5, e * 7.4 + 4.2, 4, 7, DARKW);
         s.box(e * 7.4 - 3.8, 0, -3, e * 7.4 + 3.8, 2.2, -1, DARKW);
         s.box(e * 7.4 - 3.8, 0, 3, e * 7.4 + 3.8, 2.2, 5, DARKW);
      }
      s.box(-13, 24, -9, 13, 36, 10, INDIGO);
      s.box(-14, 32, -9.6, 14, 38, 10.6, SILKR);
      s.disc(v(0, 35, 11), v(0, 0, 1), 3.4, 1.4, 6, GOLDM);
      s.bone("chest", "body", v(0, 37, 0));
      s.box(-14.5, 36, -9, 14.5, 52, 9, INDIGO);
      s.box(-16, 47, -8, 16, 56, 7, INDIGO);
      s.box(-9, 54, -6, 9, 58, 5, INDIGO);
      s.bar(v(-8, 57, 8), v(3.4, 37, 9.8), v(0, 0, 1), .9, 4, CREAM);
      s.bar(v(8, 57, 8), v(-3.4, 37, 9.7), v(0, 0, 1), .9, 4, CREAM);
      for (int e = -1; e <= 1; e += 2) {
         // the house's mark on both shoulders
         s.disc(v(e * 13, 51, 7.4), v(0, 0, 1), 2.6, .7, 5, MOONW);
         s.disc(v(e * 13, 51, 7.7), v(0, 0, 1), 1.5, .7, 5, INDIGO);
      }
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, c = Math.cos(a), q = Math.sin(a);
         s.bone("coat" + i % 3, "body", v(0, 26, 0));
         s.bar(v(c * 11, 27, q * 8), v(c * 15.4, 9 + 2 * hash(i, 1, 3), q * 12.4), v(-q, 0, c), 8.6, 1.4, i % 3 == 1 ? CREAM : INDIGO);
      }
      // a round bald mask
      s.bone("head", "chest", v(0, 57, 1));
      s.box(-5, 56, -5, 5, 68, 5, NOBODY);
      s.disc(v(0, 63.4, 4.6), v(0, 0, 1), 6.8, 3.4, 7, MOONW);
      s.disc(v(0, 63.6, 6), v(0, 0, 1), 5.2, 2.6, 6, MOONW);
      s.disc(v(0, 64, -1), v(0, 1, 0), 6.2, 11, 6, MOONW);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 1.6, 64.4, 7.6), v(e * 4.2, 63.8, 7), v(0, 1, 0), .8, .5, INK);
         s.bar(v(e * 1.4, 66.4, 7.5), v(e * 4.4, 66.8, 6.8), v(0, 1, 0), 1, .5, INK);
         s.disc(v(e * 4, 61.2, 6.9), v(e * .2, 0, 1), 1.4, .6, 4, SILKR);
      }
      s.box(-1.6, 59.4, 6.9, 1.6, 60.2, 7.8, INK);
      for (int e = -1; e <= 1; e += 2) {
         String q = e < 0 ? "L" : "R";
         double[] sh = v(e * 16, 52, 0), el = v(e * 21, 40, 5), wr = v(e * 19, 33, 17);
         s.bone("arm" + q, "chest", sh);
         s.limb(sh, el, 9.6, INDIGO);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(mix(sh, el, .92), mix(el, wr, .6), 9, INDIGO);
         s.limb(mix(el, wr, .5), mix(el, wr, .66), 9.8, CREAM);
         s.limb(mix(el, wr, .6), wr, 6, NOBODY);
         // hands like shovels
         s.box(wr[0] - 4.4, wr[1] - 4, wr[2] - 1, wr[0] + 4.4, wr[1] + 4, wr[2] + 3, NOBODY);
         for (int k = 0; k < 4; k++) {
            s.limb(v(wr[0] - 3.3 + k * 2.2, wr[1] + 3, wr[2] + 2), v(wr[0] - 3.3 + k * 2.2, wr[1] + 7, wr[2] + 5), 1.9, NOBODY);
         }
      }
      // the pole on his back
      s.bone("pole", "chest", v(0, 44, -11));
      s.limb(v(-24, 26, -11), v(24, 62, -11), 2.4, DARKW);
      for (int k = 0; k < 3; k++) {
         s.limb(mix(v(-24, 26, -11), v(24, 62, -11), .03 + k * .46), mix(v(-24, 26, -11), v(24, 62, -11), .08 + k * .46), 3.2, GOLDM);
      }
      s.bone("held", "foreR", v(19, 33, 19));
      s.limb(v(19, 33, -14), v(19, 33, 52), 2.4, DARKW);
      s.limb(v(19, 33, 46), v(19, 33, 53), 3.4, GOLDM);
      // the screen: two leaves to each side of the middle, each on its hinge
      s.bone("screen", "body", v(0, 4, 24));
      s.box(-.7, 2, 23, .7, 60, 25, LACQ);
      for (int e = -1; e <= 1; e += 2) {
         int near = e < 0 ? 1 : 2, outer = e < 0 ? 0 : 3;
         s.bone("p" + near, "screen", v(e * .6, 30, 24));
         panel(s, e < 0 ? -19.6 : .6, near);
         s.bone("p" + outer, "p" + near, v(e * 19.6, 30, 24));
         panel(s, e < 0 ? -38.8 : 19.8, outer);
      }
   }

   private static void panel(SculptProps s, double x, int n) {
      s.box(x, 3, 23.4, x + 19, 59, 24.6, SCREEN);
      s.box(x, 2, 23, x + 1.2, 60, 25, LACQ);
      s.box(x + 17.8, 2, 23, x + 19, 60, 25, LACQ);
      s.box(x, 2, 22.9, x + 19, 4, 25.1, LACQ);
      s.box(x, 58, 22.9, x + 19, 60, 25.1, LACQ);
      s.box(x, 30, 23, x + 19, 31, 24, LACQ);
      double f = 24.9, m = x + 9.5;
      for (int k = -1; k <= 1; k += 2) {
         s.box(m + k * 9 - 1.4, 2, 22.8, m + k * 9 + 1.4, 5, 25.3, GOLDM);
         s.box(m + k * 9 - 1.4, 57, 22.8, m + k * 9 + 1.4, 60, 25.3, GOLDM);
      }
      switch (n) {
         case 0 -> {
            // a heron in the reeds
            s.limb(v(m - 1, 6, f), v(m, 24, f), .7, INK);
            s.limb(v(m + 1.6, 8, f), v(m + 1, 24, f), .7, INK);
            s.bar(v(m - 5, 22, f), v(m + 4, 32, f), v(0, 0, 1), .8, 6, PORC);
            s.bar(v(m - 6, 20, f + .1), v(m - 1, 27, f + .1), v(0, 0, 1), .8, 3, INK);
            s.bar(v(m + 2.6, 30, f), v(m + 1.4, 42, f), v(0, 0, 1), .8, 1.8, PORC);
            s.bar(v(m + 1.4, 41, f), v(m + 3.6, 46, f), v(0, 0, 1), .8, 2, PORC);
            s.bar(v(m + 3.4, 45.6, f + .1), v(m + 7.6, 44, f + .1), v(0, 0, 1), .7, .9, GOLDM);
            for (int k = 0; k < 5; k++) {
               s.limb(v(m - 7 + k * 3.4, 4, f), v(m - 7.6 + k * 3.6, 14 + 9 * hash(k, 1, 7), f), .6, REED);
            }
         }
         case 1 -> {
            // a carp leaping
            for (int k = 0; k < 6; k++) {
               double a = .5 + k * .36, y = 14 + k * 6, r = 5.6 - Math.abs(k - 2.4) * 1.2;
               s.bar(v(m + 3 * Math.cos(a * 2), y, f), v(m + 3 * Math.cos((a + .36) * 2), y + 6.4, f), v(0, 0, 1), .8, r, k % 2 == 0 ? SILKR : ORANGE_PAINT);
            }
            s.bar(v(m + 1, 13, f), v(m - 6, 7, f), v(0, 0, 1), .7, 2.4, SILKR);
            s.bar(v(m + 1, 13, f), v(m + 7, 8, f), v(0, 0, 1), .7, 2.4, SILKR);
            s.box(m - 1.4, 47, f, m - .4, 48, f + .6, INK);
            for (int k = 0; k < 4; k++) {
               s.bar(v(x + 2 + k * 4, 5 + (k & 1) * 2, f), v(x + 6 + k * 4, 6.4 + (k & 1) * 2, f), v(0, 0, 1), .7, 1.4, WATER);
            }
         }
         case 2 -> {
            // a tiger that looks at you
            s.box(m - 5.6, 30, f - .1, m + 5.6, 42, f + .4, TIGER);
            s.box(m - 6.4, 8, f - .1, m + 6.4, 31, f + .3, TIGER);
            for (int e = -1; e <= 1; e += 2) {
               s.box(m + e * 4.6 - 1.6, 41, f, m + e * 4.6 + 1.6, 45, f + .5, TIGER);
               s.box(m + e * 2.6 - 1.1, 36.4, f + .3, m + e * 2.6 + 1.1, 37.8, f + .7, REDEYE);
               for (int k = 0; k < 4; k++) {
                  s.bar(v(m + e * 6.2, 12 + k * 4.6, f + .3), v(m + e * 2.2, 10.6 + k * 4.6, f + .3), v(0, 0, 1), .5, 1.2, INK);
               }
               s.box(m + e * 4 - 2.2, 5, f, m + e * 4 + 2.2, 10, f + .5, TIGER);
               s.bar(v(m + e * 1.4, 40, f + .4), v(m + e * 4, 39.2, f + .4), v(0, 0, 1), .4, .9, INK);
            }
            s.box(m - 2.4, 31, f + .3, m + 2.4, 34.4, f + .7, PORC);
            s.box(m - .9, 34, f + .5, m + .9, 35.2, f + .9, INK);
         }
         default -> {
            // a moon over a pine
            s.disc(v(m + 1.4, 45, f), v(0, 0, 1), 5.6, .8, 7, MOONW);
            s.limb(v(m - 6, 5, f), v(m - 2, 26, f), 1.8, DARKW);
            s.limb(v(m - 2, 25, f), v(m + 4, 33, f), 1.2, DARKW);
            for (int k = 0; k < 4; k++) {
               double px = m - 5 + k * 3.4, y = 20 + k * 4.4;
               s.bar(v(px - 4, y, f + .2), v(px + 4, y + .6, f + .2), v(0, 0, 1), .7, 2.6, REED);
            }
         }
      }
      // the back is plain, with two handles
      s.box(m - 1, 34, 21.8, m + 1, 42, 23.2, DARKW);
   }

   private static final Mat ORANGE_PAINT = mat(Sculpt.CLOTH, 0, .1, 0xd86a30, 0xc85e28);

   // ---------------------------------------------------------------- Madam Nine

   /** Where each mask hangs on its frame. 0 to 3 are on her left (Hostess, Drunkard, Landlord, Thief, from the hip up), 4 to 7 on her right. */
   public static double[] hook(int i) {
      double a = Math.PI * (-.12 + 1.24 * (i % 4) / 7), r = 38, x = Math.cos(a) * r, y = 62 + Math.sin(a) * 35;
      return v(i < 4 ? -x : x, y, -6);
   }

   /** Sixteen ribs of a parasol, all drawn toward the south: the pose turns each to its place. */
   static void canopy(SculptProps s, double x, double y, double z, double r) {
      for (int i = 0; i < RIBS; i++) {
         s.bone("rib" + i, "top", v(x, y, z));
         s.bar(v(x, y, z), v(x, y - r * .2, z + r * .56), v(1, 0, 0), r * .23, .7, i % 2 == 0 ? SILKR : CREAM);
         s.bar(v(x, y - r * .19, z + r * .54), v(x, y - r * .37, z + r), v(1, 0, 0), r * .41, .7, i % 2 == 0 ? SILKR : CREAM);
         s.limb(v(x, y - .8, z), v(x, y - r * .39, z + r * 1.03), .5, DARKW);
         s.box(x - .7, y - r * .39 - 2.2, z + r - .5, x + .7, y - r * .37, z + r + .7, GOLDM);
      }
      s.bone("top", "", null);
      s.disc(v(x, y + .8, z), v(0, 1, 0), 2.4, 1.6, 5, GOLDM);
      s.limb(v(x, y, z), v(x, y + 4.4, z), 1, GOLDM);
   }

   /** One of her faces, twelve wide: its middle here, looking south. {@code smoke}: a grey memory of it. */
   private static void face(SculptProps s, double x, double y, double z, int kind, boolean smoke) {
      Mat m = smoke ? GREYM : new Mat[] {PORC, SILKR, GOLDM, INK}[kind], line = smoke ? STEAM : kind == 3 ? REDEYE : INK, lip = smoke ? INK : SILKR;
      switch (kind) {
         case 0 -> {
            // the Hostess: calm, painted lips
            s.box(x - 4.4, y - 1, z, x + 4.4, y + 7, z + 1.6, m);
            s.box(x - 3.5, y - 7.4, z, x + 3.5, y - .6, z + 1.9, m);
            for (int e = -1; e <= 1; e += 2) {
               s.bar(v(x + e * 1, y + 1.4, z + 1.9), v(x + e * 3.4, y + 1.2, z + 1.8), v(0, 1, 0), .6, .4, line);
               s.disc(v(x + e * 1.9, y + 4.6, z + 1.7), v(0, 0, 1), .8, .5, 4, line);
               s.disc(v(x + e * 2.7, y - 2.2, z + 1.9), v(0, 0, 1), 1, .4, 4, lip);
            }
            s.box(x - 1.1, y - 4.9, z + 1.7, x + 1.1, y - 3.7, z + 2.3, lip);
         }
         case 1 -> {
            // the Drunkard: puffed cheeks, two horns
            s.box(x - 4.7, y - 1, z, x + 4.7, y + 6, z + 1.7, m);
            s.box(x - 4.2, y - 6.6, z, x + 4.2, y - .6, z + 2.1, m);
            for (int e = -1; e <= 1; e += 2) {
               s.disc(v(x + e * 3, y - 2, z + 2.1), v(e * .3, 0, 1), 2.4, 1.8, 4, m);
               s.bar(v(x + e * 1, y + 1, z + 2), v(x + e * 3.8, y + 2.6, z + 1.8), v(0, 1, 0), 1.1, .5, line);
               s.shard(v(x + e * 3, y + 5, z + .8), v(x + e * 6.4, y + 12.6, z), 2, smoke ? STEAM : GOLDM);
            }
            s.disc(v(x, y - 4.4, z + 2.6), v(0, 0, 1), 1.5, .8, 4, line);
         }
         case 2 -> {
            // the Landlord: heavy jaw, square brow
            s.box(x - 4.6, y - .6, z, x + 4.6, y + 6.4, z + 1.8, m);
            s.box(x - 5.3, y - 7.4, z, x + 5.3, y - .2, z + 2.2, m);
            s.box(x - 5.2, y + 1.8, z + 1.2, x + 5.2, y + 3.8, z + 3, smoke ? STEAM : Sculpt.OLDBRASS);
            for (int e = -1; e <= 1; e += 2) {
               s.box(x + e * 2.6 - 1.3, y + .3, z + 1.7, x + e * 2.6 + 1.3, y + 1.4, z + 2.2, line);
               s.box(x + e * 2.4 - .4, y - 5.2, z + 2.1, x + e * 2.4 + .4, y - 2.8, z + 2.9, smoke ? STEAM : PORC);
            }
            s.box(x - 3.2, y - 4.4, z + 2, x + 3.2, y - 3.4, z + 2.5, line);
         }
         default -> {
            // the Thief: two narrow red eyes and nothing more
            s.box(x - 4, y - 1.6, z, x + 4, y + 7, z + 1.4, m);
            s.bar(v(x, y - 1, z + .8), v(x, y - 8.4, z + .9), v(1, 0, 0), 4.4, 1.4, m);
            for (int e = -1; e <= 1; e += 2) {
               s.bar(v(x + e * .8, y + .6, z + 1.6), v(x + e * 3.6, y + 2.3, z + 1.5), v(0, 1, 0), .7, .5, line);
               s.shard(v(x + e * 2.6, y + 6, z + .6), v(x + e * 5, y + 11.4, z), 1.5, smoke ? STEAM : SILKR);
            }
         }
      }
   }

   private static void tassel(SculptProps s, double x, double y) {
      s.disc(v(x, y, .6), v(0, 1, 0), .9, 1.2, 4, GOLDM);
      s.box(x - .9, y - 8, -.3, x + .9, y - .6, 1.5, GOLDCLOTH);
      s.box(x - 1.1, y - 9, -.5, x + 1.1, y - 7.6, 1.7, GOLDM);
   }

   /** The Thief alone in the air, as the two are that are not her: no gold on it. */
   static void falsemask(SculptProps s) {
      s.bone("mask", "root", v(0, 42, 0));
      face(s, 0, 42.2, 0, 3, false);
   }

   private static void nine(SculptProps s) {
      s.bone("body", "root", v(0, 44, 0));
      // eighteen panels, each with its hem of gold: a bell that brushes the ground
      for (int i = 0; i < PANELS; i++) {
         double a = Math.PI * 2 * i / PANELS, c = Math.cos(a), q = Math.sin(a), r = 15 + 2 * hash(i, 1, 1);
         Mat m = i % 3 == 0 ? SILKB : SILKR;
         double[] side = v(-q, 0, c), top = v(c * 5, 44, q * 4), knee = v(c * (r * .72), 21, q * (r * .7)), foot = v(c * r, .4, q * r);
         s.bone("p" + i, "body", top);
         s.bar(top, knee, side, 4.8, 1.1, m);
         s.bone("k" + i, "p" + i, knee);
         s.bar(mix(top, knee, .97), foot, side, 6, 1, m);
         s.bar(v(c * (r - 1.3), 5, q * (r - 1.3)), v(c * (r + .3), .3, q * (r + .3)), side, 6.2, 1.3, GOLDM);
         if (i % 3 == 1) {
            // masks woven into the silk, in gold thread
            double[] w = mix(knee, foot, .4);
            s.box(w[0] + c * .6 - 1.1, w[1] - 1.5, w[2] + q * .6 - 1.1, w[0] + c * .6 + 1.1, w[1] + 1.5, w[2] + q * .6 + 1.1, GOLDCLOTH);
            s.box(w[0] + c * .9 - 1, w[1] + .1, w[2] + q * .9 - 1, w[0] + c * .9 + 1, w[1] + .7, w[2] + q * .9 + 1, INK);
         }
      }
      s.bone("apron", "body", v(0, 44, 5));
      s.bar(v(0, 44, 5), v(0, 1.2, 16.4), v(1, 0, 0), 8, 1, SILKB);
      s.bar(v(0, 38, 7.4), v(0, 14, 13.8), v(1, 0, 0), 3.4, 1, GOLDM);
      s.bar(v(0, 6, 15.6), v(0, .8, 17), v(1, 0, 0), 8.2, 1.2, GOLDM);
      s.bone("trunk", "body", v(0, 45, 0));
      s.box(-7, 42, -5, 7, 50, 5.6, INK);
      s.box(-6, 43, 5, 6, 49, 6.6, GOLDM);
      s.box(-1, 42.4, 6.2, 1, 49.6, 7.6, SILKR);
      s.box(-6.4, 49, -4.6, 6.4, 56, 4.4, SILKR);
      s.box(-7.4, 55, -5, 7.4, 64, 5, SILKR);
      s.bar(v(-7, 63, 4.6), v(3, 49, 6), v(0, 0, 1), 1, 4, SILKB);
      s.bar(v(7, 63, 4.6), v(-3, 49, 6.4), v(0, 0, 1), 1, 4, PORC);
      // the bow of the sash, and the frame it carries
      s.box(-4, 40, -10, 4, 56, -4.6, GOLDM);
      s.box(-10, 46, -9, 10, 54, -6, SILKB);
      s.bar(v(-3, 42, -8.6), v(-6, 20, -14), v(1, 0, 0), 5, .8, GOLDCLOTH);
      s.bar(v(3, 42, -8.6), v(6, 23, -14.6), v(1, 0, 0), 5, .8, GOLDCLOTH);
      s.bone("frame", "trunk", v(0, 58, -8));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * (-.14 + 1.28 * i / 10), b = Math.PI * (-.14 + 1.28 * (i + 1) / 10);
         s.limb(v(Math.cos(a) * 31, 63 + Math.sin(a) * 29, -9), v(Math.cos(b) * 31, 63 + Math.sin(b) * 29, -9), 1, GOLDM);
      }
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * (.06 + .88 * i / 4);
         s.limb(v(Math.cos(a) * 5, 58, -8), v(Math.cos(a) * 31, 63 + Math.sin(a) * 29, -9), .7, GOLDM);
      }
      for (int i = 0; i < 8; i++) {
         double[] h = hook(i);
         s.bone("m" + i, "frame", v(h[0], h[1] + 7, h[2] - 1));
         s.limb(v(h[0], h[1] + 6, h[2] - .4), v(h[0] * .9, h[1] + 8.4, h[2] - 3), .5, SILKR);
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(h[0] + e * 4.4, h[1], h[2] - .2), v(h[0] + e * 5.2, h[1] - 12, h[2] - 1), .6, SILKR);
            s.box(h[0] + e * 5.2 - .6, h[1] - 14.4, h[2] - 1.6, h[0] + e * 5.2 + .6, h[1] - 11.8, h[2] - .4, GOLDM);
         }
         face(s, h[0], h[1], h[2], i % 4, false);
         // four cracks, seen one by one
         Mat dark = i % 4 == 3 ? REDL : INK;
         for (int k = 0; k < 4; k++) {
            s.bone("c" + i + "_" + k, "m" + i, v(h[0], h[1], h[2]));
            double a = -.6 + k * 1.5 + hash(i, k, 9), x0 = h[0] + (k - 1.5) * .8, y0 = h[1] + (k % 2 == 0 ? 1.6 : -1.4), z0 = h[2] + 2.35;
            double[] p = v(x0, y0, z0), q = v(x0 + Math.cos(a) * 2.6, y0 + Math.sin(a) * 3, z0), t = v(q[0] + Math.cos(a + .8) * 2, q[1] + Math.sin(a + .8) * 2.6, z0 - .3);
            s.limb(p, q, .5, dark);
            s.limb(q, t, .42, dark);
         }
         // its eyes are shut until it is awake
         s.bone("lid" + i, "m" + i, v(h[0], h[1], h[2]));
         Mat skin = new Mat[] {PORC, SILKR, GOLDM, INK}[i % 4];
         for (int e = -1; e <= 1; e += 2) {
            s.box(h[0] + e * 2.4 - 1.7, h[1] + .1, h[2] + 1.8, h[0] + e * 2.4 + 1.7, h[1] + 2.7, h[2] + 2.6, skin);
            s.box(h[0] + e * 2.4 - 1.5, h[1] + .3, h[2] + 2.5, h[0] + e * 2.4 + 1.5, h[1] + .7, h[2] + 2.8, i % 4 == 3 ? SILKR : INK);
         }
      }
      // the arms: hanging sleeves, long white fingers
      for (int e = -1; e <= 1; e += 2) {
         String n = e < 0 ? "L" : "R";
         double[] sh = v(e * 7, 61, 0), el = v(e * 13, 50, 3), wr = v(e * 11, 45, 13);
         s.bone("arm" + n, "trunk", sh);
         s.disc(sh, v(e, .2, 0), 3.8, 3.6, 5, SILKR);
         s.limb(sh, el, 6, SILKR);
         s.bone("fore" + n, "arm" + n, el);
         s.limb(mix(sh, el, .94), wr, 5, SILKR);
         s.bone("sleeve" + n, "fore" + n, mix(el, wr, .3));
         for (int i = 0; i < 5; i++) {
            double[] t = mix(el, wr, i / 4.0);
            s.bar(t, v(t[0] + e * 1.2, t[1] - 15 - 7 * i / 4.0, t[2] - .6), v(.3, 0, 1), 4, 1.3, i % 2 == 0 ? SILKR : SILKB);
            s.box(t[0] + e * 1.2 - .9, t[1] - 16.6 - 7 * i / 4.0, t[2] - 2.6, t[0] + e * 1.2 + .9, t[1] - 14.6 - 7 * i / 4.0, t[2] + 1.6, GOLDM);
         }
         s.bone("hand" + n, "fore" + n, wr);
         s.limb(mix(el, wr, .9), v(wr[0], wr[1] - .2, wr[2] + 2.6), 2.1, PORC);
         for (int i = 0; i < 4; i++) {
            s.limb(v(wr[0] - 1 + i * .7, wr[1] - .2, wr[2] + 2.4), v(wr[0] - 1.5 + i, wr[1] - .8 - .3 * i, wr[2] + 6.4 - .4 * Math.abs(i - 1.5)), .62, PORC);
            s.box(wr[0] - 1.7 + i, wr[1] - 1.1 - .3 * i, wr[2] + 5.8 - .4 * Math.abs(i - 1.5), wr[0] - 1.2 + i, wr[1] - .6 - .3 * i, wr[2] + 7.4 - .4 * Math.abs(i - 1.5), SILKR);
         }
      }
      // what she may hold in her left hand
      s.bone("gourd", "handL", v(-11, 45, 16));
      s.disc(v(-11, 42, 17), v(0, 1, 0), 3, 4.4, 5, GOLDCLOTH);
      s.disc(v(-11, 46.6, 17), v(0, 1, 0), 1.9, 3.4, 5, GOLDCLOTH);
      s.limb(v(-11, 48, 17), v(-11, 50, 17), 1, DARKW);
      s.box(-13.2, 44, 15.8, -8.8, 44.8, 18.2, SILKR);
      s.bone("plates", "handL", v(-11, 45, 16));
      for (int i = 0; i < 5; i++) {
         double a = (i - 2) * .42;
         double[] c = v(-11 + Math.sin(a) * 9, 47 + Math.cos(a) * 7, 18 + i * .4);
         s.disc(c, v(0, .1, 1), 4.2, .6, 6, PORC);
         s.disc(v(c[0], c[1], c[2] + .3), v(0, .1, 1), 2.7, .5, 5, SILKR);
      }
      s.bone("blank", "handL", v(-11, 45, 16));
      s.box(-15, 45, 18, -7, 53, 19.6, PORC);
      s.box(-14.2, 40, 18, -7.8, 45.4, 19.9, PORC);
      s.box(-13.4, 47.4, 19.5, -11.8, 48, 20, INK);
      s.box(-10.2, 47.4, 19.5, -8.6, 48, 20, INK);
      // a price tag, for as long as she is only a robe on a stand
      s.bone("tag", "sleeveL", v(-12, 36, 9));
      s.limb(v(-12, 36, 9), v(-12.4, 31, 9.6), .3, CREAM);
      s.box(-14.4, 24.6, 9, -10.6, 31, 9.7, CREAM);
      s.box(-13.6, 28.4, 9.5, -11.4, 29, 10, SILKR);
      s.box(-13.6, 26.6, 9.5, -11.4, 27.2, 10, INK);
      // the head: black hair in two wings, eight pins, her own face with one crack
      s.bone("head", "trunk", v(0, 64, 0));
      s.bone("neck", "head", v(0, 64, 0));
      s.box(-2.4, 62, -2, 2.4, 68, 2, PORC);
      s.bone("hair", "head", v(0, 68, 0));
      s.box(-5, 67, -5, 5, 80, 3.6, HAIR);
      s.box(-7, 78, -7, 7, 84, 2, HAIR);
      s.disc(v(0, 86, -3), v(0, 1, 0), 5, 4, 7, HAIR);
      s.bar(v(0, 76, -5), v(0, 52, -8), v(1, 0, 0), 7, 2.4, HAIR);
      s.disc(v(0, 81, 2.6), v(0, 0, 1), 2, 1, 6, GOLDM);
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 7 - 3, 76, -5, e * 7 + 3, 86, 1, HAIR);
         s.bar(v(e * 9, 85, -2), v(e * 12.6, 77, -2), v(0, 0, 1), 5, 2.4, HAIR);
         for (int i = 0; i < 4; i++) {
            double[] t = v(e * (12 + i * 3), 95 - i * 5.4, 2);
            s.limb(v(e * 4, 82, 0), t, .8, GOLDM);
            s.disc(t, v(0, 0, 1), 1.2, .6, 4, GOLDM);
            s.bone("drop" + (e < 0 ? i : 4 + i), "hair", t);
            s.limb(t, v(t[0], t[1] - 5, t[2] + .6), .34, GOLDM);
            s.box(t[0] - .7, t[1] - 7.4, t[2] - .1, t[0] + .7, t[1] - 5, t[2] + 1.3, REDL);
            s.bone("hair", "head", null);
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         s.bone(e < 0 ? "faceL" : "faceR", "head", v(0, 72, 5));
         double in = e < 0 ? 0 : 0;
         s.box(Math.min(in, e * 4.5), 67.6, 3.4, Math.max(in, e * 4.5), 79.6, 5.4, PORC);
         s.box(Math.min(in, e * 3.6), 65.8, 3.6, Math.max(in, e * 3.6), 78, 6.1, PORC);
         s.bar(v(e * 1, 72.8, 6.3), v(e * 3.6, 73.8, 6), v(0, 1, 0), .8, .5, INK);
         s.disc(v(e * 2.2, 76.6, 6.2), v(0, 0, 1), .8, .4, 4, INK);
         s.disc(v(e * 2.7, 70.4, 6.2), v(0, 0, 1), .9, .4, 4, SILKR);
         s.box(Math.min(0, e * .9), 67.9, 6, Math.max(0, e * .9), 68.8, 6.7, SILKR);
      }
      s.bone("faceR", "head", null);
      s.limb(v(1, 79.2, 5.7), v(2.4, 75.4, 6.3), .36, REDL);
      s.limb(v(2.4, 75.4, 6.3), v(1.7, 71.6, 6.5), .32, REDL);
      s.limb(v(1.7, 71.6, 6.5), v(3, 69.2, 6.2), .28, REDL);
      // the masks as she wears them, in colour and as smoke
      for (int k = 0; k < 4; k++) {
         s.bone("w" + k, "head", v(0, 72.6, 6.4));
         face(s, 0, 72.8, 6.4, k, false);
         s.bone("g" + k, "head", v(0, 72.6, 6.4));
         face(s, 0, 72.8, 6.4, k, true);
      }
      // all that is seen of her when she is nobody: only the true mask has gold on it
      s.bone("lone", "root", v(0, 42, 0));
      face(s, 0, 42.2, 0, 3, false);
      for (int e = -1; e <= 1; e += 2) {
         tassel(s, e * 4.8, 42);
      }
      // what is left when the face has gone
      s.bone("hood", "head", v(0, 72, 0));
      s.box(-3.6, 66, 2, 3.6, 78, 4, NOBODY);
      s.bone("flame", "head", v(0, 71, 4.6));
      s.shard(v(0, 69.4, 4.6), v(0, 75.6, 4.8), 1.6, ORANGEL);
      s.box(-.5, 69.6, 4.6, .5, 71.4, 5.8, GateB2Shapes.DAWN);
      // the parasol, in her right hand
      s.bone("parasol", "handR", v(11, 45, 15));
      s.limb(v(11, 26, 15), v(11, 96, 15), 1.1, LACQ);
      s.limb(v(11, 24.6, 15), v(11, 27, 15), 1.8, GOLDM);
      s.limb(v(11, 41, 15), v(11, 48, 15), 1.7, INK);
      s.box(9.8, 34, 14.4, 12.2, 37, 15.6, SILKR);
      s.bone("top", "parasol", v(11, 96, 15));
      canopy(s, 11, 96, 15, 27);
   }
}
