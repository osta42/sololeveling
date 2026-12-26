package com.sololeveling;

import static com.sololeveling.GateS2Shapes.FOAM;
import static com.sololeveling.GateS2Shapes.HULL;
import static com.sololeveling.GateS2Shapes.HULLDARK;
import static com.sololeveling.GateS2Shapes.ICE;
import static com.sololeveling.GateS2Shapes.INK;
import static com.sololeveling.GateS2Shapes.OLDIRON;
import static com.sololeveling.GateS2Shapes.PALEICE;
import static com.sololeveling.GateS2Shapes.ROPE;
import static com.sololeveling.GateS2Shapes.RUST;
import static com.sololeveling.GateS2Shapes.SAIL;
import static com.sololeveling.GateS2Shapes.SNOW;
import static com.sololeveling.GateS2Shapes.chain;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The bodies of the Stilled Storm, in sixteenths of a block, feet at 0, facing +z, so +x is their left. Plain Java. */
final class GateS2Bodies {
   static final Mat COAT = mat(Sculpt.CLOTH, 0, 0, 0x23303f, 0x1c2733, 0x2c3c4e);
   private static final Mat COATEDGE = mat(Sculpt.CLOTH, 0, 0, 0x3d5268, 0x35485c, 0x485f77), SHIRT = mat(Sculpt.CLOTH, 0, 0, 0xb9b7ab, 0xa9a79c, 0xc8c6ba), OILSKIN = mat(Sculpt.CLOTH, 0, 0, 0xd8a62a, 0xc49322, 0xe6b83e),
      OILDARK = mat(Sculpt.CLOTH, 0, 0, 0x9c7418, 0x8a6613, 0xae8422), BOOT = mat(Sculpt.CLOTH, 0, 0, 0x2a2523, 0x231f1d, 0x332d2a), SHADOW = mat(Sculpt.CLOTH, 0, 0, 0x10151c, 0x0c1016), SEAGREEN = mat(Sculpt.CLOTH, 0, 0, 0x2f6058, 0x28534c, 0x386e65),
      SEADARK = mat(Sculpt.CLOTH, 0, 0, 0x1f423d, 0x1a3834, 0x264d47), GLASSDARK = mat(Sculpt.TILE, .1, 0, 0x12262e, 0x0f2027), GLASSLIT = mat(Sculpt.GLOW, 1, 0, 0x4aa8e0), GREENWATER = mat(Sculpt.CRYSTAL, .3, 0, 0x2f8478, 0x277368, 0x3b9c8e, 0x4cb4a4),
      LEAD = mat(Sculpt.METAL, 0, 0, 0x6a6e78, 0x5d616b, 0x787c86), GILT = mat(Sculpt.METAL, .1, 0, 0xd8a83a, 0xc4942e, 0xecc05a), DARKOAK = mat(Sculpt.PLANK, 0, 0, 0x3c2818, 0x322113, 0x472f1d), NET = mat(Sculpt.CLOTH, 0, 0, 0x4a6b4c, 0x3e5b41, 0x587b59),
      FLOAT = mat(Sculpt.GLOW, 2, 0, 0x7cf0c8), FLOATRIM = mat(Sculpt.CRYSTAL, .3, 0, 0x2f8a74, 0x277664), SKIN = mat(Sculpt.CLOTH, 0, 0, 0xa8b4bc, 0x99a6af, 0xb6c2ca), YOUNG = mat(Sculpt.CLOTH, 0, 0, 0xc9b2a2, 0xbca494, 0xd6c0b0), EYES = mat(Sculpt.GLOW, 6, 0, 0xe2f6ff),
      HAIRWET = mat(Sculpt.CLOTH, 0, 0, 0x2b2320, 0x231c1a, 0x352b27), PALEWOOD = mat(Sculpt.PLANK, 0, 0, 0x7c654a, 0x6e593f, 0x8a7155);

   private GateS2Bodies() {
   }

   // ---------------------------------------------------------------- the crew

   static void stillhand(SculptProps s) {
      s.bone("body", "root", v(0, 15, 0));
      s.box(-5, 15, -3, 5, 28, 3.4, OILSKIN);
      s.box(-5.4, 25, -3.4, 5.4, 28.6, 3.8, OILSKIN);
      for (int i = 0; i < 4; i++) {
         s.box(-.7, 17 + i * 3, 3.2, .7, 18.2 + i * 3, 4, OILDARK);
      }
      s.box(-.5, 15, 3.1, .5, 28, 3.7, OILDARK);
      s.box(-5.2, 19.6, -3.2, 5.2, 21, 3.7, ROPE);
      s.limb(v(3.6, 20, 3.6), v(4.4, 13, 4.4), 1, ROPE);
      // the coat's skirts, stiff as boards, blown to one side
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, l = 7 + hash(i, 1, 1) * 2;
         double[] p = v(Math.cos(a) * 4.6, 17, Math.sin(a) * 3.2), q = v(Math.cos(a) * 6.6 + 1.8, l, Math.sin(a) * 5.2 - 1);
         s.bar(p, q, v(-Math.sin(a), 0, Math.cos(a)), 3.3, .8, i % 3 == 0 ? OILDARK : OILSKIN);
         s.shard(q, v(q[0] + .6, q[1] - 2 - 2 * hash(i, 2, 1), q[2]), .8, PALEICE);
      }
      s.bone("head", "body", v(0, 28, 0));
      s.box(-3.2, 28, -3, 3.2, 34, 3, SHADOW);
      s.box(-2, 31, 2.6, -.8, 32, 3.3, GLASSLIT);
      s.box(.8, 31, 2.6, 2, 32, 3.3, GLASSLIT);
      for (int i = 0; i < 8; i++) {
         s.shard(v(-2.8 + i * .8, 30.6, 2.9), v(-3.2 + i * .92, 24.4 - 3 * hash(i, 3, 1) + Math.abs(i - 3.5) * .8, 4.8), 1, i % 3 == 0 ? SNOW : PALEICE);
      }
      // the sou'wester
      s.disc(v(0, 34, 0), v(0, 1, 0), 3.9, 1.6, 6, OILSKIN);
      s.disc(v(0, 35.6, -.1), v(0, 1, 0), 3, 2, 5, OILSKIN);
      s.bar(v(0, 34, 2.6), v(0, 33, 5.8), v(1, 0, 0), 7, .8, OILSKIN);
      s.bar(v(0, 34, -2.6), v(0, 30.6, -7), v(1, 0, 0), 8, .8, OILDARK);
      s.shard(v(-2, 33, 5.4), v(-2.1, 30.8, 5.6), .6, PALEICE);
      s.shard(v(1.4, 33, 5.4), v(1.4, 31.4, 5.7), .5, PALEICE);
      s.box(-2.4, 36.4, -2.4, 2.2, 37, 1.6, SNOW);
      for (int k = -1; k <= 1; k += 2) {
         String at = k < 0 ? "R" : "L";
         s.bone("leg" + at, "root", v(k * 2.5, 15, 0));
         s.limb(v(k * 2.5, 16, 0), v(k * 2.8, 8, .4), 4, OILDARK);
         s.bone("shin" + at, "leg" + at, v(k * 2.8, 8, .4));
         s.limb(v(k * 2.8, 9, .4), v(k * 3, 1, 0), 4.2, BOOT);
         s.box(k * 3 - 2.3, 0, -2.4, k * 3 + 2.3, 2.6, 4, BOOT);
         s.box(k * 3 - 2.5, 6.6, -2.4, k * 3 + 2.5, 7.8, 2.6, OILDARK);
         s.bone("arm" + at, "body", v(k * 6, 26.6, 0));
         s.limb(v(k * 5.6, 27.4, 0), v(k * 7.4, 20, .6), 3.8, OILSKIN);
         s.bone("fore" + at, "arm" + at, v(k * 7.4, 20, .6));
         s.limb(v(k * 7.4, 20.6, .6), v(k * 7.2, 14.4, 4), 3.4, OILSKIN);
         s.limb(v(k * 7.2, 15, 3.6), v(k * 7.2, 13, 4.8), 3.8, OILDARK);
         s.limb(v(k * 7.2, 13.4, 4.4), v(k * 7.2, 11.6, 5.6), 2.4, SKIN);
         s.shard(v(k * 7.6, 17, 2), v(k * 8.6, 12.6, .6), .9, PALEICE);
      }
      s.bone("hook", "foreR", v(-7.2, 12.4, 5));
      s.limb(v(-7.2, 3, -9), v(-7.2, 21, 18), 1.2, PALEWOOD);
      s.limb(v(-7.2, 20.6, 17.4), v(-7.2, 24.6, 23.4), 1.8, OLDIRON);
      s.limb(v(-7.2, 24.4, 23), v(-7.2, 28.4, 25.6), 1.2, OLDIRON);
      s.limb(v(-7.2, 22.8, 21), v(-7.2, 20.4, 25.6), 1.2, OLDIRON);
      s.shard(v(-7.2, 20.8, 25.4), v(-7.2, 16.8, 23.4), 1.2, LEAD);
      s.shard(v(-7.2, 16, 10), v(-7.2, 12, 10.4), .7, PALEICE);
   }

   static void spindrift(SculptProps s) {
      s.bone("body", "root", v(0, 7, 0));
      s.shard(v(0, 7, -5), v(0, 7.4, 8), 4.4, SNOW);
      s.shard(v(0, 7, 3), v(0, 6.6, -9), 3.8, PALEICE);
      for (int i = 0; i < 6; i++) {
         s.shard(v(0, 6, 3 - i * 2), v((i % 2 * 2 - 1) * 2, 3 - hash(i, 1, 2), 1 - i * 2.4), .9, i % 2 == 0 ? FOAM : PALEICE);
      }
      for (int i = -2; i <= 2; i++) {
         s.shard(v(i * .7, 7, -7), v(i * 2.6, 7.6 + Math.abs(i), -17 + Math.abs(i) * 2), 1.1, i % 2 == 0 ? SNOW : ICE);
      }
      s.bone("head", "body", v(0, 8, 7));
      s.box(-1.8, 7, 6, 1.8, 10.4, 10, SNOW);
      s.shard(v(0, 8.6, 9.4), v(0, 7.4, 15), 1.5, OLDIRON);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.9 - .5, 8.6, 7.6, k * 1.9 + .5, 9.8, 8.8, EYES);
         String at = k < 0 ? "R" : "L";
         s.bone("wing" + at, "body", v(k * 2, 8, 1));
         s.limb(v(k * 1.6, 8, 2), v(k * 13, 9.6, 3.4), 1.8, SNOW);
         for (int i = 0; i < 7; i++) {
            s.shard(v(k * (2.4 + i * 1.6), 8.4, 2.4), v(k * (3 + i * 2), 7.6, -7 - i * .5 - hash(i, k + 1, 3)), 1.1, i % 3 == 1 ? ICE : i % 3 == 0 ? SNOW : PALEICE);
         }
         s.bone("tip" + at, "wing" + at, v(k * 13, 9.6, 3.4));
         s.limb(v(k * 12.6, 9.6, 3.4), v(k * 20, 9, 1), 1.2, SNOW);
         for (int i = 0; i < 6; i++) {
            s.shard(v(k * (13.4 + i * 1.3), 9.2, 2.6), v(k * (15.6 + i * 2.2), 8.2, -8.4 + i * 1.7), 1, i % 2 == 0 ? PALEICE : ICE);
         }
      }
      s.bone("heap", "root", v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         // a drift, blown up from one side
         double a = i * 2.4, r = 1.7 * Math.sqrt(i), h = Math.max(1.4, 6.6 - r * .8 + 1.6 * hash(i, 3, 4)), w = 2.2 + hash(i, 4, 4);
         s.bar(v(Math.cos(a) * r, 0, Math.sin(a) * r), v(Math.cos(a) * r * .8 + .8, h, Math.sin(a) * r * .8), v(Math.cos(a), 0, Math.sin(a)), w * 1.5, w, i % 5 == 0 ? PALEICE : SNOW);
      }
      for (int i = 0; i < 11; i++) {
         double a = i * 2.4, r = 2 + 6 * hash(i, 1, 4);
         s.shard(v(Math.cos(a) * r, 0, Math.sin(a) * r), v(Math.cos(a) * (r + 3), 2 + 3 * hash(i, 2, 4), Math.sin(a) * (r + 3)), 1.2, i % 3 == 0 ? ICE : PALEICE);
      }
   }

   static void leadsman(SculptProps s) {
      s.bone("body", "root", v(0, 23, 0));
      s.box(-4.4, 23, -2.8, 4.4, 38, 3, SEAGREEN);
      s.box(-5, 34, -3.4, 5, 38.6, 3.6, SEADARK);
      s.disc(v(0, 39, 0), v(0, 1, 0), 5, 1.6, 6, Sculpt.OLDBRASS);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.box(Math.cos(a) * 4.2 - .5, 39.6, Math.sin(a) * 4.2 - .5, Math.cos(a) * 4.2 + .5, 40.6, Math.sin(a) * 4.2 + .5, Sculpt.BRASS);
      }
      s.box(-4.7, 25.6, -3, 4.7, 27.2, 3.4, BOOT);
      s.box(-1.3, 25.2, 3.1, 1.3, 27.6, 4, Sculpt.BRASS);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 3.2 - 1.4, 23.2, 2.8, k * 3.2 + 1.4, 25.8, 4.6, LEAD);
      }
      // a long coat, straight down, heavy with water
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, l = 5 + 4 * hash(i, 1, 5);
         s.bar(v(Math.cos(a) * 4.2, 25, Math.sin(a) * 3), v(Math.cos(a) * 5.8, l, Math.sin(a) * 4.6), v(-Math.sin(a), 0, Math.cos(a)), 3, .8, i % 3 == 0 ? SEADARK : SEAGREEN);
         if (i % 2 == 0) {
            s.shard(v(Math.cos(a) * 5.7, l + 1, Math.sin(a) * 4.5), v(Math.cos(a) * 5.9, l - 3, Math.sin(a) * 4.7), .8, PALEICE);
         }
      }
      // the bell
      s.bone("head", "body", v(0, 40, 0));
      s.disc(v(0, 41.4, 0), v(0, 1, 0), 5.4, 1.8, 7, Sculpt.OLDBRASS);
      s.disc(v(0, 44.4, 0), v(0, 1, 0), 4.9, 4.6, 7, Sculpt.BRASS);
      s.disc(v(0, 47.4, 0), v(0, 1, 0), 3.9, 1.8, 6, Sculpt.BRASS);
      s.disc(v(0, 48.8, 0), v(0, 1, 0), 2.2, 1.4, 5, Sculpt.OLDBRASS);
      s.ring(v(0, 50.6, 0), v(1, 0, 0), 1.3, .5, .5, 7, OLDIRON, 0);
      s.disc(v(0, 44.4, 4.7), v(0, 0, 1), 3, 1, 6, Sculpt.OLDBRASS);
      s.disc(v(0, 44.4, 5.3), v(0, 0, 1), 2.3, .8, 6, GLASSDARK);
      for (int i = -1; i <= 1; i++) {
         s.box(i * 1.4 - .2, 42.2, 5.7, i * 1.4 + .2, 46.6, 6.1, Sculpt.OLDBRASS);
      }
      for (int i = 0; i < 5; i++) {
         s.shard(v(-4 + i * 2, 41, 4.4 - Math.abs(i - 2)), v(-4 + i * 2, 37.6 - 2 * hash(i, 1, 6), 5 - Math.abs(i - 2)), .8, PALEICE);
      }
      s.bone("full", "head", v(0, 44.4, 5));
      s.disc(v(0, 44.4, 5.6), v(0, 0, 1), 2.2, .5, 6, GLASSLIT);
      for (int k = -1; k <= 1; k += 2) {
         String at = k < 0 ? "R" : "L";
         s.bone("leg" + at, "root", v(k * 2.2, 23, 0));
         s.limb(v(k * 2.2, 24, 0), v(k * 2.4, 12, .8), 3.4, SEADARK);
         s.bone("shin" + at, "leg" + at, v(k * 2.4, 12, .8));
         s.limb(v(k * 2.4, 12.8, .8), v(k * 2.6, 1.4, 0), 3, SEADARK);
         s.box(k * 2.6 - 2.3, 0, -2.6, k * 2.6 + 2.3, 2.8, 4, LEAD);
         s.bone("arm" + at, "body", v(k * 5.4, 36.4, 0));
         s.limb(v(k * 5, 37, 0), v(k * 7.4, 27, 0), 3, SEAGREEN);
         s.bone("fore" + at, "arm" + at, v(k * 7.4, 27, 0));
         s.limb(v(k * 7.4, 27.6, 0), v(k * 7.6, 18, 2.4), 2.6, SEAGREEN);
         s.limb(v(k * 7.6, 19.6, 2), v(k * 7.6, 17.4, 2.6), 3.2, Sculpt.OLDBRASS);
         s.limb(v(k * 7.6, 17.6, 2.6), v(k * 7.6, 15.4, 3.4), 2.4, SKIN);
      }
      // a coil at his side
      for (int i = 0; i < 3; i++) {
         s.bone("foreL", "", null);
         s.ring(v(7.6, 12.6, 3.4), v(1, .1 * i, .2 * i - .2), 3 - i * .3, .7, .7, 9, ROPE, 0);
      }
      s.bone("line", "foreR", v(-7.6, 16, 3.4));
      s.limb(v(-7.6, 16, 3.4), v(-7.6, 5, 3.4), .7, ROPE);
      s.bone("lead", "line", v(-7.6, 5, 3.4));
      s.disc(v(-7.6, 2.2, 3.4), v(0, 1, 0), 2.6, 4.6, 5, LEAD);
      s.disc(v(-7.6, 4.8, 3.4), v(0, 1, 0), 1.7, 1.2, 5, LEAD);
      s.ring(v(-7.6, 5.8, 3.4), v(1, 0, 0), .8, .4, .4, 6, OLDIRON, 0);
      s.disc(v(-7.6, 1.4, 3.4), v(0, 1, 0), 2.75, .8, 5, OLDIRON);
   }

   /** The lead alone, as it comes down. */
   static void lead(SculptProps s) {
      s.bone("lead", "root", v(0, 0, 0));
      s.disc(v(0, 5, 0), v(0, 1, 0), 6, 10, 6, LEAD);
      s.disc(v(0, 11, 0), v(0, 1, 0), 4, 3, 5, LEAD);
      s.disc(v(0, 3, 0), v(0, 1, 0), 6.3, 1.6, 6, OLDIRON);
      s.ring(v(0, 14, 0), v(1, 0, 0), 2, .9, .9, 7, OLDIRON, 0);
      s.limb(v(0, 15, 0), v(0, 160, 0), .9, ROPE);
   }

   /** One of the Trawl's glass floats, thrown. */
   static void floats(SculptProps s) {
      s.bone("float", "root", v(0, 0, 0));
      s.disc(v(0, 0, 0), v(0, 1, 0), 4.6, 6, 7, FLOAT);
      s.disc(v(0, 0, 0), v(0, 1, 0), 3, 9, 6, FLOAT);
      s.ring(v(0, 0, 0), v(1, 0, 0), 5, .8, .8, 9, ROPE, 0);
      s.ring(v(0, 0, 0), v(0, 0, 1), 5, .8, .8, 9, ROPE, 0);
   }

   static void bulkhead(SculptProps s) {
      s.bone("body", "root", v(0, 20, 0));
      // the sea it keeps, upright behind the door
      s.bone("water", "body", v(0, 20, -2));
      for (int i = 0; i < 6; i++) {
         double w = 9.4 - Math.abs(i - 2) * .9;
         s.box(-w, 14 + i * 6.6, -8 + hash(i, 1, 7) * 1.6, w, 20.9 + i * 6.6, 4, GREENWATER);
      }
      for (int i = 0; i < 9; i++) {
         double x = -7 + 14 * hash(i, 1, 8), y = 18 + 32 * hash(i, 2, 8);
         s.shard(v(x, y, -7), v(x + 1, y + 2, -10.4 - hash(i, 3, 8) * 2), 1.6, i % 3 == 0 ? FOAM : GREENWATER);
      }
      s.box(-1.4, 40, -9.6, 1.8, 43, -7.8, Sculpt.OLDBRASS);
      s.limb(v(-5, 26, -8.6), v(-2, 24, -9.4), 1, SNOW);
      s.bone("body", "", null);
      // the frame of ship's timber round it
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 12, 12, 1), v(k * 13.4, 36, -1), 4, HULLDARK);
         s.limb(v(k * 13.4, 35, -1), v(k * 9, 56, 0), 4, HULLDARK);
         for (int i = 0; i < 3; i++) {
            s.limb(v(k * 13, 20 + i * 12, 0), v(k * (5 + i), 19 + i * 12, -10.6), 2.2, HULL);
         }
         s.shard(v(k * 13.6, 36, -1), v(k * 18, 44 + 3 * hash(k + 1, 1, 9), -5), 3, HULLDARK);
         s.shard(v(k * 13.6, 30, -1), v(k * 17, 24, -3), 1.8, PALEICE);
      }
      s.box(-11, 54, -4, 11, 58, 3, HULLDARK);
      s.box(-10, 57.8, -3.4, 10, 59, 2.4, SNOW);
      for (int i = 0; i < 5; i++) {
         s.shard(v(-8 + i * 4, 54, -4), v(-8 + i * 4, 48 - 3 * hash(i, 1, 10), -4.4), 1.2, PALEICE);
      }
      // the door, hung on its left side
      s.bone("door", "body", v(12, 32, 5));
      for (int i = 0; i < 6; i++) {
         s.box(-12 + i * 4, 9, 5, -8.1 + i * 4, 56, 8.4, i % 2 == 0 ? HULL : HULLDARK);
      }
      for (int i = 0; i < 4; i++) {
         s.box(-12.4, 13 + i * 12, 4.6, 12.4, 16 + i * 12, 9.2, i == 1 ? RUST : OLDIRON);
         for (int q = 0; q < 6; q++) {
            s.box(-10.6 + q * 4, 13.9 + i * 12, 9, -9.4 + q * 4, 15.1 + i * 12, 9.9, OLDIRON);
         }
      }
      s.box(-13, 8, 4.4, -10.8, 57, 9, OLDIRON);
      s.box(10.8, 8, 4.4, 13, 57, 9, OLDIRON);
      s.box(-13, 55, 4.4, 13, 57.6, 9, OLDIRON);
      s.box(-13, 7.4, 4.4, 13, 10, 9, OLDIRON);
      // its port and its wheel
      s.ring(v(0, 44, 9), v(0, 0, 1), 5, 1.8, 1.8, 12, Sculpt.OLDBRASS, 0);
      s.disc(v(0, 44, 8.8), v(0, 0, 1), 4.4, .9, 6, GREENWATER);
      s.ring(v(0, 27, 11.4), v(0, 0, 1), 5.4, 1.1, 1.1, 12, RUST, 0);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(Math.cos(a) * 5.2, 27 + Math.sin(a) * 5.2, 11.4), v(-Math.cos(a) * 5.2, 27 - Math.sin(a) * 5.2, 11.4), .9, RUST);
      }
      s.limb(v(0, 27, 8), v(0, 27, 12), 1.8, OLDIRON);
      for (int i = 0; i < 6; i++) {
         s.shard(v(-10 + i * 4, 10, 8.6), v(-10 + i * 4, 4.5 - 2 * hash(i, 1, 11), 8.8), 1.3, i % 2 == 0 ? PALEICE : ICE);
      }
      for (int k = -1; k <= 1; k += 2) {
         String at = k < 0 ? "R" : "L";
         s.bone("leg" + at, "root", v(k * 9, 21, -1));
         s.limb(v(k * 9, 22, -1), v(k * 13, 12, -4), 4.4, HULL);
         s.bone("shin" + at, "leg" + at, v(k * 13, 12, -4));
         s.limb(v(k * 13, 13, -4), v(k * 10, 1, 1), 3.8, HULLDARK);
         s.shard(v(k * 10, 3, 0), v(k * 10, 0, 6), 3.4, HULLDARK);
      }
   }

   static void prow(SculptProps s) {
      s.bone("body", "root", v(0, 30, -10));
      // the bow: planks drawn in to the stem
      for (int i = 0; i < 9; i++) {
         double t = i / 8.0, z = 20 - i * 7, w = 3 + 17 * Math.sqrt(t), top = 62 - 9 * t + 2 * hash(i, 1, 12), low = 18 - 3 * t;
         for (int k = -1; k <= 1; k += 2) {
            for (int row = 0; row < 5; row++) {
               if (i > 5 && hash(i, row + k, 13) < (i - 5) * .2) {
                  continue;
               }
               double y0 = low + (top - low) * row / 5, y1 = low + (top - low) * (row + 1) / 5;
               double x0 = w * (.45 + .11 * row), x1 = w * (.45 + .11 * (row + 1)), nw = 3 + 17 * Math.sqrt(Math.min(1, t + .125));
               s.bar(v(k * x0, y0, z), v(k * x1, y1, z), v(k * (nw - w) * .7, 0, -7), 8, 1.6, row == 3 ? GILT : (row + i) % 3 == 0 ? HULLDARK : HULL);
            }
            if (i > 1) {
               s.limb(v(k * w * .4, low, z), v(k * w * .94, top + 3, z), 2.4, DARKOAK);
            }
            if (i % 2 == 1) {
               s.shard(v(k * w * .9, top - 6, z), v(k * (w * .95 + 1), top - 19 - 6 * hash(i, k + 1, 14), z), 2, PALEICE);
            }
         }
         if (i > 0 && i < 8) {
            s.box(-w * .86, top - 5, z - 3.6, w * .86, top - 3, z + 3.6, i % 3 == 0 ? SNOW : HULL);
         }
      }
      s.limb(v(0, 12, 14), v(0, 66, 25), 4.6, DARKOAK);
      s.limb(v(0, 14, 15), v(0, 13, -40), 4.6, DARKOAK);
      // a bowsprit snapped short, a shred of sail for a mane
      s.limb(v(0, 62, 16), v(0, 76, 38), 3.4, HULL);
      s.shard(v(0, 75, 37), v(1, 80, 45), 2.6, HULLDARK);
      for (int i = 0; i < 7; i++) {
         double z = 30 - i * 8;
         s.bar(v(0, 70 - i * 1.6, z), v((i % 2 * 2 - 1) * 5, 56 - i - 6 * hash(i, 1, 15), z - 8), v(0, 0, 1), 7.6, .8, SAIL);
      }
      for (int i = 0; i < 6; i++) {
         s.shard(v(-10 + i * 4, 50, -40), v(-12 + i * 5, 46 + 14 * hash(i, 1, 16), -52 - 6 * hash(i, 2, 16)), 3, i % 2 == 0 ? HULLDARK : HULL);
      }
      // the figurehead
      s.bone("neck", "body", v(0, 42, 18));
      s.limb(v(0, 42, 16), v(0, 50, 32), 12, DARKOAK);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.shard(v(Math.cos(a) * 5, 45 + Math.sin(a) * 5, 22), v(Math.cos(a) * 8.4, 43 + Math.sin(a) * 7, 15), 3, i % 2 == 0 ? DARKOAK : HULLDARK);
      }
      s.bone("head", "neck", v(0, 50, 32));
      s.box(-5.6, 46, 28, 5.6, 57, 39, DARKOAK);
      s.bar(v(0, 52, 37), v(0, 45, 48), v(1, 0, 0), 8, 7.4, DARKOAK);
      s.box(-3.4, 41.6, 45, 3.4, 47, 50, HULLDARK);
      s.box(-2.4, 43.6, 49.6, -1, 45, 50.6, SHADOW);
      s.box(1, 43.6, 49.6, 2.4, 45, 50.6, SHADOW);
      s.box(4.8, 51, 34, 6, 53.6, 37, EYES);
      s.box(-6, 50.6, 34, -5, 53.8, 37.4, SHADOW);
      s.limb(v(-6, 55, 34), v(-5, 48, 41), 1, HULLDARK);
      s.box(-4.6, 56.6, 30, 4.6, 58, 38, GILT);
      s.bone("jaw", "head", v(0, 45, 38));
      s.bar(v(0, 45, 38), v(0, 41, 46.6), v(1, 0, 0), 5.6, 2.6, DARKOAK);
      s.shard(v(0, 42, 45), v(0, 36, 45), 2.4, PALEICE);
      s.bone("head", "", null);
      for (int k = -1; k <= 1; k += 2) {
         s.bone("head", "", null);
         double[] last = v(k * 5, 55, 33);
         for (int i = 1; i <= 9; i++) {
            double a = i * .56, r = 9.4 - i * .5;
            double[] p = v(k * (6 + i * 1.5), 53 + Math.cos(a) * r - 2, 31 - Math.sin(a) * r);
            s.limb(last, p, 5.2 - i * .4, GILT);
            if (i < 8) {
               s.limb(mix(last, p, .4), mix(last, p, .6), 5.9 - i * .4, Sculpt.OLDBRASS);
            }
            last = p;
         }
         s.shard(v(k * 5.4, 52, 31), v(k * 12, 50, 30), 2.8, DARKOAK);
         // broken ribs to walk on
         for (int q = 0; q < 3; q++) {
            String at = (k < 0 ? "R" : "L") + q;
            double z = 2 - q * 16, x = k * (11 + q * 2.4);
            s.bone("leg" + at, "root", v(x, 26, z));
            s.limb(v(x, 27, z), v(x + k * 6, 14, z - 2), 5, HULLDARK);
            s.bone("shin" + at, "leg" + at, v(x + k * 6, 14, z - 2));
            s.limb(v(x + k * 6, 15, z - 2), v(x + k * 3, 3, z + 1), 4, HULL);
            s.shard(v(x + k * 3, 5, z), v(x + k * 2.4, 0, z + 5), 4, DARKOAK);
         }
      }
   }

   static void trawl(SculptProps s) {
      s.bone("net", "root", v(0, 12, 0));
      // a sack of net: cords crossing over a rounded back
      int turns = 12, rows = 6;
      double[][][] p = new double[rows + 1][turns][];
      for (int j = 0; j <= rows; j++) {
         for (int i = 0; i < turns; i++) {
            double a = Math.PI * 2 * (i + (j & 1) * .5) / turns, e = Math.PI * .5 * j / rows, r = 26 * Math.cos(e * .94) * (1 + .1 * hash(i, j, 21));
            p[j][i] = v(Math.cos(a) * r, 5 + 29 * Math.sin(e) + 2 * hash(i, j, 22), Math.sin(a) * r * .92 - 4 * Math.sin(e));
         }
      }
      for (int j = 0; j < rows; j++) {
         for (int i = 0; i < turns; i++) {
            int k = (j & 1) == 0 ? (i + turns - 1) % turns : (i + 1) % turns;
            s.limb(p[j][i], p[j + 1][i], 1.4, (i + j) % 4 == 0 ? ROPE : NET);
            s.limb(p[j][i], p[j + 1][k], 1.4, NET);
            s.box(p[j][i][0] - 1.2, p[j][i][1] - 1.2, p[j][i][2] - 1.2, p[j][i][0] + 1.2, p[j][i][1] + 1.2, p[j][i][2] + 1.2, ROPE);
         }
      }
      for (int i = 0; i < turns; i++) {
         s.limb(p[0][i], p[0][(i + 1) % turns], 2.6, ROPE);
         s.disc(v(p[0][i][0] * 1.04, 3, p[0][i][2] * 1.04), v(0, 1, 0), 2, 2.4, 4, LEAD);
         s.shard(v(p[1][i][0], p[1][i][1], p[1][i][2]), v(p[1][i][0] * 1.05, p[1][i][1] - 6 - 3 * hash(i, 1, 23), p[1][i][2] * 1.05), 1, i % 3 == 0 ? ICE : PALEICE);
      }
      // weed and cloth dark behind the meshes
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, r = 15 + 4 * hash(i, 1, 24);
         s.bar(v(Math.cos(a) * 5, 28, Math.sin(a) * 5), v(Math.cos(a) * r, 5, Math.sin(a) * r), v(-Math.sin(a), 0, Math.cos(a)), 7, 1, i % 3 == 0 ? SEADARK : SHADOW);
      }
      // what it has caught: boots, a spoon, a bell without a tongue
      s.box(10, 13, 16, 14, 20, 20, BOOT);
      s.box(10, 12, 16, 14, 15, 24, BOOT);
      s.box(-19, 11, 8, -15, 17, 12, BOOT);
      s.limb(v(-8, 18, 20), v(-3, 24, 18), 1, Sculpt.STEEL);
      s.disc(v(-9, 17, 20.4), v(0, 0, 1), 2, .8, 4, Sculpt.STEEL);
      s.disc(v(2, 15, 23), v(0, 1, .2), 3.8, 2, 5, Sculpt.OLDBRASS);
      s.disc(v(2, 18, 22), v(0, 1, .2), 2.8, 4, 5, Sculpt.OLDBRASS);
      s.limb(v(16, 22, 2), v(21, 14, 8), 2, SAIL);
      double[][] eyes = {{0, 30, 14}, {-13, 24, 13}, {13, 24, 13}, {-21, 15, 4}, {21, 15, 4}};
      for (int i = 0; i < 5; i++) {
         s.bone("float" + i, "net", v(eyes[i][0], eyes[i][1], eyes[i][2]));
         s.disc(v(eyes[i][0], eyes[i][1], eyes[i][2]), v(0, 1, 0), 3.4, 5.4, 6, FLOATRIM);
         s.disc(v(eyes[i][0], eyes[i][1], eyes[i][2] + 1.4), v(0, .2, 1), 2.7, 4.6, 6, FLOAT);
         s.ring(v(eyes[i][0], eyes[i][1], eyes[i][2] + .6), v(0, 0, 1), 4.1, .8, .8, 9, ROPE, 0);
      }
      // it goes on two leads, like a bat on its elbows
      for (int k = -1; k <= 1; k += 2) {
         String at = k < 0 ? "R" : "L";
         s.bone("arm" + at, "root", v(k * 18, 18, 8));
         s.limb(v(k * 18, 18, 8), v(k * 31, 26, 14), 3.2, ROPE);
         s.limb(v(k * 18, 15, 8), v(k * 30, 22, 13), 2, NET);
         s.bone("fore" + at, "arm" + at, v(k * 31, 26, 14));
         s.limb(v(k * 31, 27, 14), v(k * 35, 4, 24), 2.8, ROPE);
         for (int i = 0; i < 4; i++) {
            s.limb(v(k * (31 + i), 24 - i * 5, 15 + i * 2), v(k * (22 + i), 12 - i * 3, 10 + i), 1, NET);
         }
         s.disc(v(k * 35, 3.4, 24), v(0, 1, 0), 4, 6.6, 5, LEAD);
         s.disc(v(k * 35, 7.4, 24), v(0, 1, 0), 2.6, 2, 5, OLDIRON);
      }
      // under the ice: a shadow with five lights
      s.bone("shade", "root", v(0, 0, 0));
      s.disc(v(0, .7, 0), v(0, 1, 0), 28, .5, 9, SHADOW);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         s.limb(v(Math.cos(a) * 24, .9, Math.sin(a) * 24), v(Math.cos(a + .15) * 40, .9, Math.sin(a + .15) * 40), 2.4, SHADOW);
      }
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5 + .3;
         s.bone("deep" + i, "shade", v(0, 0, 0));
         s.disc(v(Math.cos(a) * 14, 1.3, Math.sin(a) * 14), v(0, 1, 0), 3.4, .6, 5, FLOAT);
      }
   }

   // ---------------------------------------------------------------- Ysveld

   static void ysveld(SculptProps s) {
      s.bone("hips", "root", v(0, 31, 0));
      s.box(-7, 30, -5, 7, 36, 5, Sculpt.LEATHER);
      s.box(-2.2, 30.4, 4.6, 2.2, 36, 6, Sculpt.GOLD);
      s.box(-1.2, 31.6, 5.8, 1.2, 34.8, 6.4, INK);
      // the coat, frozen as the wind gave it: every tail streams to his right and back
      for (int i = 0; i < 17; i++) {
         double a = Math.PI * 2 * i / 17 + .3;
         if (Math.sin(a) > .86) {
            continue;
         }
         double low = 4 + 7 * hash(i, 1, 1), out = 1 + .5 * hash(i, 2, 1), blow = -4 - 3 * hash(i, 3, 1);
         double[] p = v(Math.cos(a) * 7, 34.6, Math.sin(a) * 5), k = v(Math.cos(a) * 10 + blow * .3, 20 + low * .3, Math.sin(a) * 8 - 1), q = v(Math.cos(a) * 12 * out + blow, low, Math.sin(a) * 10 * out - 4);
         double[] w = v(-Math.sin(a), 0, Math.cos(a));
         s.bone("tail" + i % 5, "hips", v(0, 34, 0));
         s.bar(p, k, w, 5, 1.1, COAT);
         s.bar(k, q, w, 5.6, 1, COAT);
         s.bar(mix(k, q, .84), mix(k, q, 1.06), w, 5.8, 1.3, COATEDGE);
         for (int j = 0; j < 2; j++) {
            double[] at = mix(k, q, .5 + .45 * j);
            s.shard(at, v(at[0] - 1.4, at[1] - 4 - 4 * hash(i, j, 2), at[2] - .6), 1.4, i % 3 == 0 ? ICE : PALEICE);
         }
      }
      for (int k = -1; k <= 1; k += 2) {
         String at = k < 0 ? "R" : "L";
         s.bone("leg" + at, "root", v(k * 4, 31, 0));
         s.limb(v(k * 4, 32, 0), v(k * 5.4, 16, k * 1.6), 6.4, INK);
         s.bone("shin" + at, "leg" + at, v(k * 5.4, 16, k * 1.6));
         s.limb(v(k * 5.4, 17.4, k * 1.6), v(k * 6, 2, k * 1.4 - 1), 6.4, Sculpt.LEATHER);
         s.box(k * 5.5 - 4, 14.6, k * 1.5 - 4, k * 5.5 + 4, 18, k * 1.5 + 4.2, BOOT);
         s.box(k * 6 - 3.6, 0, k * 1.4 - 5, k * 6 + 3.6, 4.4, k * 1.4 + 6, BOOT);
         s.box(k * 6 - 3.8, 0, k * 1.4 - 5.2, k * 6 + 3.8, 1, k * 1.4 + 6.2, OLDIRON);
         s.box(k * 6 - 1.4, 3, k * 1.4 + 5.6, k * 6 + 1.4, 5, k * 1.4 + 6.6, Sculpt.OLDBRASS);
         s.shard(v(k * 7.4, 6, 2), v(k * 11, 14, 4), 2.6, PALEICE);
      }
      s.bone("chest", "hips", v(0, 36, 0));
      s.box(-8, 35, -5.2, 8, 46, 5.2, COAT);
      s.box(-9, 45, -5.8, 9, 57, 5.8, COAT);
      s.bar(v(0, 56, 6), v(0, 36, 5.8), v(1, 0, 0), 4.6, 1, SHIRT);
      for (int k = -1; k <= 1; k += 2) {
         // lapels, eight buttons, epaulettes with ice grown over them
         s.bar(v(k * 3.4, 56.4, 6.2), v(k * 2.6, 36, 6), v(1, 0, 0), 2.4, 1.2, COATEDGE);
         s.bar(v(k * 5.2, 57, 5.6), v(k * 6.2, 48, 6.4), v(1, 0, 0), 3.6, 1, COATEDGE);
         for (int i = 0; i < 5; i++) {
            s.box(k * 4.6 - .8, 38 + i * 3.5, 5.9, k * 4.6 + .8, 39.6 + i * 3.5, 6.9, Sculpt.GOLD);
         }
         s.box(k * 11.6 - 4, 52, -5, k * 11.6 + 4, 58, 5, COAT);
         s.box(k * 12 - 4.4, 57.4, -4.4, k * 12 + 4.4, 59, 4.4, Sculpt.OLDBRASS);
         for (int i = 0; i < 6; i++) {
            s.limb(v(k * 16, 58, -3.6 + i * 1.45), v(k * 16.8, 54.4, -3.8 + i * 1.5), .8, Sculpt.OLDBRASS);
            s.shard(v(k * 12, 58, -3 + i * 1.4), v(k * (14 + i % 2 * 4), 65 + 5 * hash(i, k + 1, 2), -8 + i * 3.2), 2.6, i % 2 == 0 ? ICE : PALEICE);
         }
         s.bar(v(k * 5, 58.5, -4), v(k * 5.6, 63.5, -3.4), v(0, 0, 1), 8, 1.4, COATEDGE);
      }
      s.box(-6, 57, -6, 6, 62, -4, COATEDGE);
      // the chain across him
      chain(s, v(9, 55, 5.6), v(-8, 38, 7), 3.2, .8, OLDIRON);
      s.bone("snow", "chest", v(0, 58, 0));
      s.box(-15.6, 58.8, -4, -8, 60.4, 4, SNOW);
      s.box(8, 58.8, -4, 15.6, 60.4, 4, SNOW);
      s.box(-5, 73, -4.6, 5, 74.4, 3.6, SNOW);

      s.bone("head", "chest", v(0, 57.4, 0));
      s.box(-3, 56, -2.6, 3, 59, 2.6, SKIN);
      s.bone("oldface", "head", v(0, 60, 0));
      s.box(-4, 58, -4, 4, 67.4, 4, SKIN);
      s.box(-.9, 60.6, 3.8, .9, 63.4, 5.4, SKIN);
      s.bar(v(-3.6, 64.2, 4.2), v(-.6, 63.6, 4.6), v(0, 0, 1), 1, 1, SNOW);
      s.bar(v(3.6, 64.2, 4.2), v(.6, 63.6, 4.6), v(0, 0, 1), 1, 1, SNOW);
      s.bone("youngface", "head", v(0, 60, 0));
      s.box(-4, 58, -4, 4, 67.4, 4, YOUNG);
      s.box(-.8, 60.8, 3.8, .8, 63, 5.2, YOUNG);
      s.bar(v(-3.4, 64.4, 4.2), v(-.8, 64.2, 4.4), v(0, 0, 1), .7, .7, HAIRWET);
      s.bar(v(3.4, 64.4, 4.2), v(.8, 64.2, 4.4), v(0, 0, 1), .7, .7, HAIRWET);
      s.box(-1.4, 59.2, 3.9, 1.4, 59.8, 4.3, HAIRWET);
      for (int i = 0; i < 9; i++) {
         double x = -4.4 + i * 1.1;
         s.limb(v(x, 67, -3.6), v(x * 1.1, 57 - 2 * hash(i, 1, 3), -4.8), 1.3, HAIRWET);
      }
      s.limb(v(-4.4, 67, 1), v(-4.8, 59, 2), 1.2, HAIRWET);
      s.limb(v(4.4, 67, 1), v(4.7, 60, 2.4), 1.2, HAIRWET);
      s.bone("eyes", "head", v(0, 62, 4));
      s.box(-3, 61.8, 3.8, -1.2, 63, 4.6, EYES);
      s.box(1.2, 61.8, 3.8, 3, 63, 4.6, EYES);
      s.bone("beard", "head", v(0, 60, 4));
      for (int i = 0; i < 11; i++) {
         double x = -4 + i * .8;
         s.shard(v(x, 60.4 - (i % 2), 3.8), v(x * 1.35, 43 - 6 * hash(i, 5, 5) + Math.abs(i - 5) * 2, 8 + i % 2), 1.7, i % 3 == 0 ? SNOW : i % 3 == 1 ? PALEICE : ICE);
      }
      s.limb(v(-3.2, 60.6, 4.6), v(0, 61, 5.4), 1.4, SNOW);
      s.limb(v(3.2, 60.6, 4.6), v(0, 61, 5.4), 1.4, SNOW);

      s.bone("hat", "head", v(0, 67, 0));
      s.bar(v(-10, 67.4, 1), v(10, 67.4, 1), v(0, 0, 1), 11, 1.6, INK);
      s.box(-5, 67.4, -5, 5, 73.2, 4, INK);
      s.bar(v(-10.4, 67.6, 5), v(0, 73.6, 7), v(0, 1, 0), 5, 1.2, INK);
      s.bar(v(10.4, 67.6, 5), v(0, 73.6, 7), v(0, 1, 0), 5, 1.2, INK);
      s.bar(v(-10.4, 67.6, -3), v(0, 73, -5.4), v(0, 1, 0), 5, 1.2, INK);
      s.bar(v(10.4, 67.6, -3), v(0, 73, -5.4), v(0, 1, 0), 5, 1.2, INK);
      s.limb(v(-10.4, 69.6, 5.6), v(0, 75.8, 7.6), .8, Sculpt.OLDBRASS);
      s.limb(v(10.4, 69.6, 5.6), v(0, 75.8, 7.6), .8, Sculpt.OLDBRASS);
      s.box(-1.2, 69.6, 7, 1.2, 73, 8.4, Sculpt.GOLD);
      for (int i = 0; i < 5; i++) {
         s.shard(v(-8 + i * 4, 67, 5), v(-8 + i * 4, 64.4 - 2 * hash(i, 1, 6), 5.4), .9, PALEICE);
      }

      s.bone("wheel", "chest", v(0, 56, -10));
      wheel(s, 0, 56, -10);
      s.bone("chest", "", null);
      s.limb(v(0, 56, -5), v(0, 56, -9), 3, OLDIRON);

      // the left arm and the anchor in its hand
      s.bone("armL", "chest", v(12, 54, 0));
      s.limb(v(12, 55, 0), v(18, 41, 5), 5.6, COAT);
      s.bone("foreL", "armL", v(18, 41, 5));
      s.limb(v(18, 41.6, 4.6), v(20, 40, 15), 5, COAT);
      s.limb(v(19.8, 40.2, 13), v(20.2, 39.8, 16), 6.2, COATEDGE);
      s.limb(v(20, 40, 15), v(20.4, 39, 19.4), 4.2, SKIN);
      for (int i = 0; i < 3; i++) {
         s.shard(v(18.6 + i * .6, 39, 7 + i * 3), v(18.6 + i * .6, 33 - 2 * hash(i, 1, 7), 7 + i * 3), 1.2, PALEICE);
      }
      s.bone("anchor", "foreL", v(20.4, 39, 18));
      anchor(s, 20.4, 0, 18);
      // the chain runs out of his hand when he throws
      s.bone("cast", "foreL", v(20.4, 39, 18));
      chain(s, v(20.4, 39, 18), v(20.4, 39, 34), 3.2, .9, OLDIRON);

      s.bone("armR", "chest", v(-12, 54, 0));
      s.limb(v(-12, 55, 0), v(-17, 42, 3), 5.6, COAT);
      s.bone("foreR", "armR", v(-17, 42, 3));
      s.limb(v(-17, 42.6, 2.6), v(-15.4, 32, 11), 5, COAT);
      s.limb(v(-15.8, 34, 9.4), v(-15.4, 31.6, 11.4), 6.2, COATEDGE);
      s.limb(v(-15.4, 32, 11), v(-15, 29, 13.6), 4.2, SKIN);
      chain(s, v(-15, 30, 13), v(-14, 15, 14), 3, .7, OLDIRON);
      for (int i = 0; i < 3; i++) {
         s.shard(v(-17 + i * .5, 38 - i * 3, 5 + i * 2), v(-17.4 + i * .5, 32 - i * 3, 5 + i * 2), 1.2, PALEICE);
      }
      // his breath, white, when he gives the cold order
      s.bone("breath", "head", v(0, 60, 6));
      for (int i = 0; i < 16; i++) {
         double z = 10 + i * 5, r = z * .5;
         s.shard(v((hash(i, 1, 8) - .5) * r * 2, 60 - i * 3 + (hash(i, 2, 8) - .5) * r * .5, z), v((hash(i, 3, 8) - .5) * r * 2.4, 58 - i * 3.2, z + 7), 1 + i % 3, i % 2 == 0 ? SNOW : PALEICE);
      }
   }

   /** The ship's wheel, its middle here, facing along z; in sixteenths. */
   private static void wheel(SculptProps s, double x, double y, double z) {
      s.ring(v(x, y, z), v(0, 0, 1), 21, 2.4, 2.6, 20, HULL, 0);
      s.ring(v(x, y, z + 1.5), v(0, 0, 1), 21, .9, .7, 20, Sculpt.OLDBRASS, 0);
      s.ring(v(x, y, z), v(0, 0, 1), 12, 1.2, 1.4, 14, HULLDARK, 0);
      s.disc(v(x, y, z), v(0, 0, 1), 5, 4, 6, Sculpt.OLDBRASS);
      s.disc(v(x, y, z + 2.2), v(0, 0, 1), 2.4, 1.4, 5, Sculpt.GOLD);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8 + .2, c = Math.cos(a), n = Math.sin(a);
         s.limb(v(x, y, z), v(x + c * 27, y + n * 27, z), 1.7, HULL);
         s.limb(v(x + c * 15, y + n * 15, z), v(x + c * 18.4, y + n * 18.4, z), 2.5, HULLDARK);
         s.limb(v(x + c * 23.6, y + n * 23.6, z), v(x + c * 29.6, y + n * 29.6, z), 2.7, HULL);
         s.limb(v(x + c * 29.4, y + n * 29.4, z), v(x + c * 30.6, y + n * 30.6, z), 1.8, Sculpt.OLDBRASS);
         s.shard(v(x + c * 19, y + n * 19 - 1, z), v(x + c * 19, y + n * 19 - 6 - 3 * hash(i, 1, 9), z), 1.1, PALEICE);
      }
   }

   static void loose(SculptProps s) {
      s.at(0, 0, 0, 0, 2);
      s.bone("way", "root", v(0, 0, 0));
      s.bone("wheel", "way", v(0, 30, 0));
      wheel(s, 0, 30, 0);
   }

   /** The anchor, standing on its flukes at y 0, its shaft at this place; in sixteenths. */
   private static void anchor(SculptProps s, double x, double y, double z) {
      s.limb(v(x, y + 7, z), v(x, y + 60, z), 3.6, OLDIRON);
      s.limb(v(x, y + 8, z), v(x, y + 22, z), 4.6, RUST);
      s.bar(v(x - 9.5, y + 55, z), v(x + 9.5, y + 55.6, z), v(0, 0, 1), 3, 3, HULL);
      s.box(x - 10.6, y + 53, z - 2, x - 8.4, y + 57.4, z + 2, OLDIRON);
      s.box(x + 8.4, y + 53.4, z - 2, x + 10.6, y + 58, z + 2, OLDIRON);
      s.box(x - 2.6, y + 52.8, z - 2.6, x + 2.6, y + 57.8, z + 2.6, RUST);
      s.shard(v(x, y + 9, z), v(x, y, z), 5, OLDIRON);
      for (int k = -1; k <= 1; k += 2) {
         double[] a = v(x, y + 6, z), b = v(x + k * 9.6, y + 8, z), c = v(x + k * 16, y + 17, z);
         s.limb(a, b, 4, OLDIRON);
         s.limb(b, c, 3.4, OLDIRON);
         s.bar(v(x + k * 18, y + 13.6, z), v(x + k * 13.4, y + 25, z), v(0, 0, 1), 7, 2, OLDIRON);
         s.shard(v(x + k * 14.4, y + 22, z), v(x + k * 12.4, y + 29, z), 3.4, LEAD);
         s.shard(b, v(x + k * 10.4, y + 1, z + 1), 1.6, PALEICE);
         s.shard(v(x + k * 7, y + 54, z), v(x + k * 7.2, y + 47, z), 1.3, PALEICE);
      }
      s.ring(v(x, y + 63.6, z), v(.3, 0, 1), 3.6, 1.2, 1.2, 10, OLDIRON, 0);
      chain(s, v(x, y + 60.4, z + 1.4), v(x + 1.4, y + 34, z + 4), 3.2, .9, OLDIRON);
   }

   static void anchor(SculptProps s) {
      s.at(0, 0, 0, 0, 2);
      s.bone("anchor", "root", v(0, 0, 0));
      anchor(s, 0, 0, 0);
      s.bone("run", "anchor", v(0, 64, 0));
      chain(s, v(0, 64, 0), v(0, 400, 0), 5, 1.2, OLDIRON);
      s.bone("cracks", "root", v(0, 0, 0));
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, r = 10 + 12 * hash(i, 1, 10);
         double[] p = v(Math.cos(a) * r * .5, .4, Math.sin(a) * r * .5);
         s.limb(v(0, .4, 0), p, 1, FOAM);
         s.limb(p, v(Math.cos(a + .25) * r, .4, Math.sin(a + .25) * r), .6, FOAM);
      }
   }

}
