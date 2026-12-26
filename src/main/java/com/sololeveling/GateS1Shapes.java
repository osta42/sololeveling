package com.sololeveling;

import static com.sololeveling.Sculpt.BLACK;
import static com.sololeveling.Sculpt.BRASS;
import static com.sololeveling.Sculpt.CLOTH;
import static com.sololeveling.Sculpt.CRYSTAL;
import static com.sololeveling.Sculpt.GLOW;
import static com.sololeveling.Sculpt.IRON;
import static com.sololeveling.Sculpt.LEATHER;
import static com.sololeveling.Sculpt.METAL;
import static com.sololeveling.Sculpt.OAK;
import static com.sololeveling.Sculpt.OLDBRASS;
import static com.sololeveling.Sculpt.PLANK;
import static com.sololeveling.Sculpt.ROCK;
import static com.sololeveling.Sculpt.SPRUCE;
import static com.sololeveling.Sculpt.STEEL;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import java.util.List;

/**
 * Everything of the Giant's Anvil that is carved: the fittings of the hall, the lake, the great hammer and what hangs on
 * it, six creatures and the smith. The anvil, the hammer and he are those of the approved picture (tools/GateConcept.java).
 *
 * <p>Creatures face south: their left is east (+x). Bones called {@code hot0} and up are what glows while iron is soft.
 */
final class GateS1Shapes {
   static final List<String> ALL = List.of("hall", "lake", "hammer", "shadow", "chain", "plank0", "plank1", "blade", "horn", "cracks", "dent", "coldnail", "little", "lump", "rivet", "vicechain", "water", "brazhal", "whole",
      "clinker", "nipper", "riveter", "wheeze", "striker", "chainhand");

   private static final Sculpt.Mat FORGE = mat(METAL, 0, .7, 0x3c3a40, 0x323036, 0x4a474f), BASALT = mat(ROCK, 0, .15, 0x2c2a2e, 0x232126, 0x37343a), CRUST = mat(ROCK, 0, .1, 0x1c1719, 0x151113, 0x251e20),
      MOLTEN = mat(GLOW, 3.2, 0, 0xff7a1c, 0xff9a30, 0xff5a10), HOT = mat(GLOW, 6, 0, 0xffc060), EMBER = mat(GLOW, 1.6, 0, 0xe84a10, 0xff6a18), WHITE = mat(GLOW, 7, 0, 0xffecc4, 0xffdf9e), RED = mat(GLOW, 1.6, 0, 0xd01810, 0xf03018),
      PALE = mat(GLOW, 4, 0, 0xd8f0ff), SEAR = mat(GLOW, 5, 0, 0xfff4dc), OLDIRON = mat(METAL, 0, .5, 0x5a5250, 0x4c4543, 0x6a615e), RUST = mat(METAL, 0, .3, 0x6e4632, 0x5e3a2a, 0x80543c), INK = mat(CLOTH, 0, .1, 0x18141a, 0x120f14),
      HULL = mat(PLANK, 0, .1, 0x4c3a2c, 0x403024, 0x5a4636), BONEW = mat(CLOTH, 0, .2, 0xcfc3a8, 0xbdb196, 0xddd2b8), COAL = mat(CRYSTAL, 0, .9, 0x1b181d, 0x131115, 0x29242b), DARK = mat(CLOTH, 0, 0, 0x080607, 0x0b0809),
      SILVER = mat(METAL, 0, 1, 0xc4ccd4, 0xb2bac3, 0xd8dfe6), ASH = mat(PLANK, 0, .1, 0xb99a6c, 0xa88a5e, 0xc8aa7c), CLAY = mat(ROCK, 0, .2, 0x6a7a80, 0x5c6b72, 0x7a8a90), SHAVING = mat(PLANK, 0, .1, 0x9a7044, 0x8a633b, 0xac8052),
      WATERM = mat(CRYSTAL, .3, 1, 0x9fb8c6, 0x86a4b6, 0xc2d6e0), FOAM = mat(CLOTH, .5, .2, 0xdce8ee, 0xc8d8e0), SCAR = mat(METAL, 0, .4, 0x1a181c, 0x121014);
   static final double[] X = v(1, 0, 0), Y = v(0, 1, 0), Z = v(0, 0, 1);

   private GateS1Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "lake" -> lake(s);
         case "hammer" -> hammer(s);
         case "shadow" -> shadow(s);
         case "chain" -> bigChain(s);
         case "plank0" -> plank(s, 17);
         case "plank1" -> plank(s, 29.4);
         case "blade" -> blade(s);
         case "horn" -> horn(s);
         case "cracks" -> cracks(s);
         case "dent" -> dent(s);
         case "coldnail" -> nail(s);
         case "little" -> little(s);
         case "lump" -> lump(s);
         case "rivet" -> rivet(s);
         case "vicechain" -> viceChain(s);
         case "water" -> water(s);
         case "brazhal" -> smith(s, false);
         case "whole" -> smith(s, true);
         case "clinker" -> clinker(s);
         case "nipper" -> nipper(s);
         case "riveter" -> riveter(s);
         case "wheeze" -> wheeze(s);
         case "striker" -> striker(s);
         case "chainhand" -> chainhand(s);
         default -> {
         }
      }
   }

   /** Links from one place to another, every second one turned. */
   static void chain(SculptProps s, double[] a, double[] b, double link, double wd, Sculpt.Mat m) {
      double[] d = Sculpt.sub(b, a);
      int n = Math.max(1, (int)(Math.sqrt(Sculpt.dot(d, d)) / link));
      double[] f = Sculpt.norm(d), side = Sculpt.norm(Sculpt.cross(Math.abs(f[1]) > .9 ? X : Y, f)), up = Sculpt.cross(f, side);
      for (int i = 0; i < n; i++) {
         double[] p = mix(a, b, i / (double)n), q = mix(a, b, (i + 1.18) / n), w = (i & 1) == 0 ? side : up;
         double o = link * .3;
         for (int k = -1; k <= 1; k += 2) {
            s.limb(v(p[0] + w[0] * o * k, p[1] + w[1] * o * k, p[2] + w[2] * o * k), v(q[0] + w[0] * o * k, q[1] + w[1] * o * k, q[2] + w[2] * o * k), wd, m);
         }
         s.bar(v(p[0] - w[0] * o, p[1] - w[1] * o, p[2] - w[2] * o), v(p[0] + w[0] * o, p[1] + w[1] * o, p[2] + w[2] * o), f, wd, wd, m);
         s.bar(v(q[0] - w[0] * o, q[1] - w[1] * o, q[2] - w[2] * o), v(q[0] + w[0] * o, q[1] + w[1] * o, q[2] + w[2] * o), f, wd, wd, m);
      }
   }

   private static double noise(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u) * (1 - w) + (hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u) * w;
   }

   // ---------------------------------------------------------------- the hall's fittings, in blocks from its middle

   static final int[] PILLARS = {76, 40, 4, -32, -68};

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      furnace(s);
      for (int k = 0; k < PILLARS.length; k++) {
         int z = PILLARS[k];
         for (int side = -1; side <= 1; side += 2) {
            s.bone("root", null, null);
            // feet in the fire, and shafts that go on into the smoke
            s.part(side * 106 - 12, -60, z - 12, side * 106 + 12, -30, z + 12, BASALT);
            s.part(side * 106 - 14, -60, z - 14, side * 106 + 14, -44, z + 14, CRUST);
            s.part(side * 106 - 10, 76.5, z - 10, side * 106 + 10, 128, z + 10, BASALT);
            for (int y = 82; y < 126; y += 19) {
               s.part(side * 106 - 11, y, z - 11, side * 106 + 11, y + 3, z + 11, OLDBRASS);
            }
            for (int y = -23; y < 70; y += 19) {
               for (int j = -9; j <= 9; j += 6) {
                  s.disc(v(side * 94.9, y - 7.5, z + j), X, .7, .7, 3, OLDBRASS);
               }
            }
            // red over the fire in a red gate, black over it when all is over
            double x = side * 96.4;
            s.bone("red" + k, "root", v(x, 0, z));
            s.part(x - .15, -14, z - 1.5, x + .15, 66, z + 1.5, RED);
            s.bone("out" + k, "root", v(x, 0, z));
            s.part(x - .4, -14.5, z - 1.6, x + .4, 66.5, z + 1.6, INK);
         }
      }
      s.bone("root", null, null);
      door(s);
      bench(s);
      // the scuttle hangs by one chain from the hook over its south rim
      s.ring(v(70, 15, 80), X, 3, 1, 1.2, 10, OLDBRASS, 0);
      chain(s, v(70, 17, 80), v(70, 112, 84), 5, 1.1, OLDIRON);
      for (int i = 0; i < 34; i++) {
         // faces of coals that still burn, deep between the others
         double a = hash(i, 1, 41) * 4, t = hash(i, 2, 41) * 34 - 17, x = 70 + (a < 1 ? -16.4 : a < 2 ? 16.4 : t), z = 60 + (a < 2 ? t : a < 3 ? -16.4 : 16.6);
         if (Math.abs(x - 70) > 6 || z > 60) {
            s.bar(v(x, 12.2, z), v(x + .5 - hash(i, 3, 41), 13.4 + hash(i, 4, 41), z), Z, .3, .3, EMBER);
         }
      }
      // what holds the two ways to the north
      for (int side = -1; side <= 1; side += 2) {
         for (int k = -1; k <= 1; k += 2) {
            chain(s, v(side * 70 + k * 3.4, 12, 41), v(side * 74 + k * 3.4, 4, side > 0 ? 15 : 13), 3, .6, OLDIRON);
         }
      }
      bellows(s);
      // the trough: a ring in each end, and drops that never dry
      for (int z = -36; z <= 16; z += 52) {
         s.ring(v(78, 0, z + Math.signum(z) * .8), Z, 2.6, .7, .7, 10, OLDIRON, 0);
      }
      // the anvil: rings of brass in its shackles, rivets round the edge, the sword that has no edge yet
      for (int[] h : GateS1Place.SHACKLES) {
         s.ring(v(h[0] + 1.5, 6.5, h[1] + 1.5), v(1, 0, .3), 2.8, 1, 1.2, 12, OLDBRASS, 0);
      }
      s.bar(v(-25.6, 1.05, -47), v(-7, 1.05, -47), Z, 2.4, .2, STEEL);
      s.bar(v(-25.6, 1.12, -47), v(-9, 1.12, -47), Z, .5, .2, IRON);
      s.bar(v(-7, 1.05, -47), v(-3.4, 1.05, -47), Z, 2.2, .24, WHITE);
      s.shard(v(-25.4, .5, -47), v(-31.5, .5, -47), 1.2, OLDIRON);
   }

   private static void furnace(SculptProps s) {
      for (int x = -31; x <= 31; x += 3) {
         for (int y = -14; y <= 36; y += 3) {
            if (GateS1Place.mouth(x, y - 1) || GateS1Place.mouth(x, y + 2)) {
               double q = noise(x, y, 7, 4), low = (y + 14) / 50.0;
               int part = (int)(hash(x, y, 12) * 4);
               s.bone("fire" + part, "root", v(0, 0, -104));
               s.part(x - 1.5, y - 1.5, -106 + 1.4 * q, x + 1.5, y + 1.5, -104 + 1.4 * q, low + .4 * q < .35 ? WHITE : low + .5 * q < .75 ? HOT : low + .4 * q < 1.05 ? MOLTEN : EMBER);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         s.bone("eye" + (side < 0 ? "R" : "L"), "root", v(side * 24, 69, -104));
         for (int x = 12; x <= 36; x += 2) {
            for (int y = 57; y <= 82; y += 2) {
               if (GateS1Place.eye(x, y)) {
                  double q = noise(x, y, 4, 7);
                  s.part(side * x - 1, y - 1, -106 + q, side * x + 1, y + 1, -104.4 + q, q > .55 ? HOT : MOLTEN);
               }
            }
         }
         s.bone("lid" + (side < 0 ? "R" : "L"), "root", v(side * 24, 84, -103));
         s.bar(v(side * 11, 70, -103.4), v(side * 38, 84, -103.4), v(0, 0, 1), 1, 16, BASALT);
         s.bone("root", null, null);
         s.limb(v(side * 8, 74, -99), v(side * 42, 90, -95), 9, BASALT);
         s.limb(v(side * 38, 88, -98), v(side * 60, 124, -88), 9, BASALT);
         for (int k = 0; k < 4; k++) {
            s.limb(mix(v(side * 8, 74, -99), v(side * 42, 90, -95), .15 + k * .22), mix(v(side * 8, 74, -99), v(side * 42, 90, -95), .2 + k * .22), 10, OLDBRASS);
         }
         s.limb(v(side * 58, -40, -94), v(side * 62, 96, -94), 8, BASALT);
         for (int y = -20; y < 90; y += 22) {
            s.part(side * 60 - 5.4, y, -99, side * 60 + 5.4, y + 3, -89.4, OLDBRASS);
         }
      }
      s.part(-6, 40, -101, 6, 62, -92, BASALT);
      s.part(-7, 38, -101, 7, 41, -91, OLDBRASS);
      // bars before the fire, and the light on their edges
      for (int x = -30; x <= 30; x += 10) {
         double top = 8 + 28 * Math.sqrt(Math.max(0, 1 - x * x / 1024.0));
         s.bar(v(x - .5, -13, -99.2), v(x - .5, top, -99.2), X, 2.6, .8, BASALT);
         s.bar(v(x - 1.7, -13, -100.4), v(x - 1.7, top, -100.4), X, .3, .5, EMBER);
         s.bar(v(x + .7, -13, -100.4), v(x + .7, top, -100.4), X, .3, .5, EMBER);
      }
      s.part(-34, -17, -100, 34, -13, -92, OLDBRASS);
      // cinders on its sill
      for (int i = 0; i < 26; i++) {
         double x = -30 + i * 2.4, r = .6 + hash(i, 5, 5);
         s.part(x - r, -13, -96 - r, x + r, -13 + r * 1.6, -96 + r, hash(i, 6, 5) < .3 ? EMBER : CRUST);
      }
      s.bone("line", "root", v(0, 8, -103));
      s.part(-29, 2.2, -103.6, 29, 3.4, -103, EMBER);
      s.bone("shut", "root", v(0, 36, -103.8));
      s.part(-32, -15, -104, 32, 37, -103.7, INK);
      s.bone("root", null, null);
   }

   private static void door(SculptProps s) {
      // hinges, studs, a ring to pull it by, far too high
      for (int side = -1; side <= 1; side += 2) {
         for (int y = 34; y <= 80; y += 23) {
            s.part(side * 40 - 2, y - 2, 99.6, side * 40 + 2, y + 2, 101, OLDIRON);
            s.bar(v(side * 40, y, 100.2), v(side * 14, y, 100.6), Y, 2.4, .8, OLDIRON);
            s.shard(v(side * 14, y, 100.6), v(side * 7, y, 100.8), 2.6, OLDIRON);
         }
         for (int x = 6; x < 36; x += 6) {
            for (int y = 27; y <= 88; y += 29) {
               s.disc(v(side * x, y, 100.7), Z, .8, .8, 4, OLDBRASS);
            }
         }
      }
      s.ring(v(6, 50, 99.6), Z, 4, .9, .9, 14, OLDBRASS, 0);
      // eight pegs, seven of them bare. Under the eighth stand the clogs
      for (int i = 0; i < 8; i++) {
         double x = -31.5 + i * 9;
         s.limb(v(x, 40, 101), v(x, 41.4, 96.6), 1.3, HULL);
         s.disc(v(x, 41.5, 96.4), v(0, .3, -1), 1.2, .6, 4, HULL);
      }
      for (int side = -1; side <= 1; side += 2) {
         double x = side * 11;
         s.part(x - 1.7, 16, 91, x + 1.7, 16.7, 99.4, ASH);
         s.part(x - 1.8, 16.6, 91.4, x + 1.8, 17.8, 95, ASH);
         s.bar(v(x, 17, 91.6), v(x, 18.6, 89.6), X, 3, 1, ASH);
         s.part(x - 1.6, 17.6, 92, x + 1.6, 18.5, 95.4, ASH);
         s.part(x - 1.8, 16.6, 95, x - 1.2, 18.4, 99.2, ASH);
         s.part(x + 1.2, 16.6, 95, x + 1.8, 18.4, 99.2, ASH);
         s.part(x - 1.8, 16.6, 98.7, x + 1.8, 18.9, 99.4, ASH);
         s.part(x - 1.3, 16.8, 95.4, x + 1.3, 17, 98.8, DARK);
         s.part(x - 1.85, 17.9, 94.4, x + 1.85, 18.2, 94.9, LEATHER);
      }
      // light under the door, in rags
      for (int i = 0; i < 40; i++) {
         double x = -39 + i * 2 + hash(i, 1, 9);
         s.part(x, 23.9 + .4 * hash(i, 2, 9), 102, x + .4 + hash(i, 3, 9), 24.1 + .5 * hash(i, 2, 9), 102.3, EMBER);
      }
   }

   private static void bench(SculptProps s) {
      // the vice
      s.part(-87.5, 12, 57, -82.6, 14, 63, OLDIRON);
      s.part(-87.5, 14, 57, -85.6, 21, 63, FORGE);
      s.bone("jaw", "root", v(-84, 14, 60));
      s.part(-84.6, 13.4, 57, -82.8, 21, 63, FORGE);
      s.part(-84.8, 20, 56.8, -84.4, 21.2, 63.2, STEEL);
      s.limb(v(-85.6, 16.4, 60), v(-79.6, 16.4, 60), 1.2, STEEL);
      s.limb(v(-80, 16.4, 57), v(-80, 16.4, 63), .5, OLDIRON);
      s.bone("root", null, null);
      s.part(-85.8, 20, 56.8, -85.4, 21.2, 63.2, STEEL);
      for (int[] n : GateS1Place.NAILS) {
         double lean = hash(n[0], n[1], 3) - .5;
         s.bar(v(n[0], 11.6, n[1]), v(n[0] + lean, 18.4, n[1] + .3), Z, .8, .8, OLDIRON);
         s.disc(v(n[0] + lean, 18.6, n[1] + .3), v(lean * .15, 1, 0), 1.1, .5, 3, OLDIRON);
      }
      // the mug, half full of something long dry
      for (int k = 0; k < 12; k++) {
         double a = Math.PI * 2 * (k + .5) / 12, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(-80 + c * 2.6, 12, 75 + q * 2.6), v(-80 + c * 3, 20, 75 + q * 3), v(-q, 0, c), 1.6, .5, k % 5 == 2 ? OLDIRON : CLAY);
      }
      s.disc(v(-80, 17.4, 75), Y, 2.7, .2, 6, DARK);
      s.ring(v(-76.4, 16, 75), Z, 1.9, .6, .8, 9, CLAY, 0);
      // shavings, curled as high as a hunter
      int i = 0;
      for (double[] at : new double[][] {{-62, 67.6}, {-65.6, 58}, {-72, 73.4}, {-58, 55}, {-71, 47}}) {
         double r = .8 + .35 * hash(i, 4, 6), turn = hash(i++, 5, 6) * 3;
         for (int k = 0; k < 11; k++) {
            double a = k * .68, b = (k + 1) * .68, g = r * (1 - k * .05), h = r * (1 - (k + 1) * .05), cx = Math.cos(turn), cz = Math.sin(turn);
            s.bar(v(at[0] + Math.cos(a) * g * cx, 12 + r + Math.sin(a) * g, at[1] + Math.cos(a) * g * cz), v(at[0] + Math.cos(b) * h * cx, 12 + r + Math.sin(b) * h, at[1] + Math.cos(b) * h * cz), v(-cz, 0, cx), 1.5, .12, SHAVING);
         }
      }
   }

   private static void bellows(SculptProps s) {
      s.limb(v(-92, 6, -8), v(-103, 30, -14), 2.2, HULL);
      s.limb(v(-92.6, 7.6, -8.4), v(-93.4, 9.2, -8.8), 2.9, OLDBRASS);
      s.limb(v(-101, 25.6, -12.9), v(-102, 28, -13.5), 2.9, OLDBRASS);
      // its nozzle, to the furnace
      s.limb(v(-78, -4, -30), v(-66, -8, -58), 7, OLDBRASS);
      s.limb(v(-66, -8, -58), v(-48, -10, -92), 4.6, OLDBRASS);
      for (int k = 0; k < 4; k++) {
         double[] a = mix(v(-66, -8, -58), v(-48, -10, -92), k * .28);
         s.limb(a, mix(a, v(-48, -10, -92), .08), 5.6, OLDIRON);
      }
      // the valve: what can be shut from here
      s.bone("valve", "root", v(-70, 4, -26));
      s.ring(v(-70, 6.2, -26), Z, 1.5, .4, .4, 12, OLDBRASS, 0);
      s.bar(v(-71.4, 6.2, -26), v(-68.6, 6.2, -26), Z, .3, .3, OLDBRASS);
      s.bar(v(-70, 4.8, -26), v(-70, 7.6, -26), Z, .3, .3, OLDBRASS);
      s.bone("root", null, null);
      s.limb(v(-70, 4, -26.6), v(-70, 6.4, -26.6), .7, OLDIRON);
      s.part(-71.4, 4, -27.6, -68.6, 4.5, -25, OLDIRON);
   }

   // ---------------------------------------------------------------- the lake

   static final int ROWS = 26;

   private static void lake(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int j = 0; j < ROWS; j++) {
         double z = (j - ROWS / 2.0 + .5) * 8;
         s.bone("row" + j, "root", v(0, 0, z));
         for (int i = 0; i < ROWS; i++) {
            double x = (i - ROWS / 2.0 + .5) * 8, q = noise(x, z, 21, 2) + .45 * noise(x, z, 8, 3), h = .6 * q;
            s.part(x - 4, -.3, z - 4, x + 4, .1 + h, z + 4, q > .98 ? CRUST : q > .78 ? EMBER : q > .34 ? MOLTEN : HOT);
            // the same plate, cold
            s.part(x - 4, -.9 - h * .6, z - 4, x + 4, -.35, z + 4, hash(i, j, 4) < .3 ? BASALT : CRUST);
            if (q > .78 && q < .98 && hash(i, j, 5) < .7) {
               double a = hash(i, j, 6) * 4 - 2;
               s.part(x - 2.4 + a, .1, z - 1.6, x + 1.8 + a, .5 + h, z + 2, CRUST);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the hammer that never came down

   /** Standing on its face at 0, its haft away to the east. */
   private static void hammer(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("all", "root", v(0, 17, 0));
      s.bar(v(0, 3, 0), v(0, 31, 0), X, 17, 17, FORGE);
      for (int side = -1; side <= 1; side += 2) {
         // cheeks, set on
         s.part(side * 8.4 - .8, 7, -7, side * 8.4 + .8, 27, 7, BASALT);
         s.part(-7, 7, side * 8.4 - .8, 7, 27, side * 8.4 + .8, BASALT);
         for (int k = -1; k <= 1; k += 2) {
            s.part(side * 8.5 - .7, 4, k * 8.5 - .7, side * 8.5 + .7, 30, k * 8.5 + .7, IRON);
            for (int y = 10; y <= 24; y += 7) {
               s.disc(v(side * 9.3, y, k * 5), X, .7, .5, 4, OLDBRASS);
               s.disc(v(k * 5, y, side * 9.3), Z, .7, .5, 4, OLDBRASS);
            }
         }
      }
      s.part(-10, 1, -10, 10, 5, 10, OLDBRASS);
      s.part(-9.6, 5, -9.6, 9.6, 6, 9.6, FORGE);
      s.part(-10, 29, -10, 10, 33, 10, OLDBRASS);
      s.part(-8.4, 33, -8.4, 8.4, 34, 8.4, FORGE);
      // years on it: dust and drips
      for (int i = 0; i < 26; i++) {
         double a = hash(i, 1, 8) * 17 - 8.5, h = 2 + 6 * hash(i, 2, 8);
         int face = i % 4;
         double q = 9.35;
         s.part(face < 2 ? a - .3 : (face == 2 ? q - .1 : -q - .1), 29 - h, face < 2 ? (face == 0 ? q - .1 : -q - .1) : a - .3, face < 2 ? a + .3 : (face == 2 ? q + .1 : -q + .1), 29, face < 2 ? (face == 0 ? q + .1 : -q + .1) : a + .3, OLDIRON);
      }
      double[] from = v(9, 17, -2.5), to = v(66, 19, -18);
      s.limb(from, to, 5.6, HULL);
      for (int k = 0; k < 9; k++) {
         s.limb(mix(from, to, .02 + k * .115), mix(from, to, .05 + k * .115), 6.6, k == 0 ? OLDIRON : OLDBRASS);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(9, 17 + k * 2.9, -2.5), v(60, 18.8 + k * 2.9, -16.4), Y, .5, .5, OAK);
      }
      // a wedge through the eye of the head
      s.part(-11.4, 15, -1, -8.6, 19, 1, OLDIRON);
      s.bone("face", "all", v(0, 1, 0));
      s.part(-9, .2, -9, 9, 1.1, 9, MOLTEN);
      s.part(-6.5, .1, -6.5, 6.5, .5, 6.5, HOT);
      s.bone("cold", "all", v(0, 1, 0));
      s.part(-9.1, .05, -9.1, 9.1, 1.2, 9.1, STEEL);
   }

   private static void shadow(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("dark", "root", v(0, 0, 0));
      for (int k = 0; k < 10; k++) {
         s.bone("strip" + k, "root", v(0, 0, -9 + k * 2));
         s.part(-9.8, .02, -10 + k * 2, 9.8, .05, -8 + k * 2, DARK);
      }
      s.bone("edge", "root", v(0, 0, 0));
      for (int k = -1; k <= 1; k += 2) {
         s.part(-10, .03, k * 10 - .16, 10, .14, k * 10 + .16, PALE);
         s.part(k * 10 - .16, .03, -10, k * 10 + .16, .14, 10, PALE);
         for (int j = -1; j <= 1; j += 2) {
            // corners of a mason's mark
            s.part(k * 9.2 - 1, .03, j * 10 - .4, k * 9.2 + 1, .2, j * 10 + .4, PALE);
            s.part(k * 10 - .4, .03, j * 9.2 - 1, k * 10 + .4, .2, j * 9.2 + 1, PALE);
         }
      }
   }

   private static void dent(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int part = 0; part < 2; part++) {
         s.bone(part == 0 ? "glow" : "cold", "root", v(0, 0, 0));
         Sculpt.Mat m = part == 0 ? MOLTEN : SCAR;
         double y = part == 0 ? .1 : .05;
         for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 7; i++) {
               double a = -10 + i * 2.9, b = a + 2 + hash(i, k, 3), t = .2 + .3 * hash(i, k, 4);
               if (hash(i, k, 9) > .15) {
                  s.part(a, 0, k * 9.8 - t, b, y, k * 9.8 + t, m);
               }
               if (hash(i, k, 10) > .15) {
                  s.part(k * 9.8 - t, 0, a, k * 9.8 + t, y, b, m);
               }
            }
         }
         for (int i = 0; i < 9; i++) {
            double x = hash(i, 1, 14) * 14 - 7, z = hash(i, 2, 14) * 14 - 7, a = hash(i, 3, 14) * 6.28;
            s.bar(v(x, y * .5, z), v(x + Math.cos(a) * 2.4, y * .5, z + Math.sin(a) * 2.4), Y, y * .5, .22, m);
         }
      }
   }

   /** One of four, from its shackle up and outward: 0 is the shackle's top. */
   private static void bigChain(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("low", "root", v(0, 1, 0));
      chain(s, v(0, 1, 0), v(8, 36, 0), 8.6, 1.8, OLDIRON);
      s.bone("high", "root", v(24, 106, 0));
      chain(s, v(8, 36, 0), v(24, 106, 0), 8.6, 1.8, OLDIRON);
   }

   private static void plank(SculptProps s, double length) {
      s.blocksAt(0, 0, 0, 0);
      // it lies to the east from its foot at 0
      s.bone("board", "root", v(0, 0, 0));
      for (int k = -1; k <= 1; k++) {
         s.part(0, -1, k * 2.35 - 1.15, length, 0, k * 2.35 + 1.15, k == 0 ? SPRUCE : OAK);
      }
      for (double x = 1.4; x < length; x += length / 3.2) {
         s.part(x - .4, -1.2, -3.6, x + .4, .1, 3.6, OLDIRON);
         for (int k = -1; k <= 1; k += 2) {
            s.disc(v(x, .1, k * 2.8), Y, .3, .2, 3, OLDBRASS);
         }
      }
      s.ring(v(length - 1, .4, 0), X, .9, .3, .3, 8, OLDIRON, 0);
      s.bone("hold", "root", v(0, 0, 0));
      chain(s, v(0, length - 1, 0), v(-9, length + 34, 0), 2.2, .5, OLDIRON);
   }

   private static void blade(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      // from the swage to the north
      s.bone("blade", "root", v(0, 0, 0));
      s.part(-3.5, -1, -33, 3.5, 0, 0, STEEL);
      s.part(-.8, -.9, -32, .8, .08, 0, IRON);
      s.shard(v(0, -.5, -32), v(0, -.5, -37), 5, STEEL);
      s.part(-6, -1.4, 0, 6, .4, 1.6, OLDBRASS);
      s.limb(v(0, -.5, 1), v(0, -.5, 7), 1.6, LEATHER);
      s.bone("hold", "blade", v(0, 0, -16));
      for (int k = -1; k <= 1; k += 2) {
         chain(s, v(k * 3.2, 0, -26), v(k * 5, 60, -26), 3, .6, OLDIRON);
         chain(s, v(k * 3.2, 0, -5), v(k * 5, 60, -5), 3, .6, OLDIRON);
      }
   }

   private static void horn(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("horn", "root", v(0, -4, 0));
      for (int x = 34; x <= 52; x++) {
         double half = 17.5 - (x - 34) * 14 / 18.0, deep = 8 - (x - 34) * 5 / 18.0;
         Sculpt.Mat m = x % 4 == 2 ? OLDBRASS : BLACK;
         s.part(x - .5, -deep * .55, -half, x + .5, 0, half, m);
         s.part(x - .5, -deep, -half * .72, x + .5, -deep * .5, half * .72, m);
      }
      s.bone("joint", "horn", v(33.6, -4, 0));
      for (int i = 0; i < 12; i++) {
         double z = -16 + i * 2.8;
         s.bar(v(33.5, -.4 - 6 * hash(i, 1, 2), z), v(33.5, .06, z + 1 + 2 * hash(i, 2, 2)), Z, .3, .3, i % 3 == 0 ? WHITE : MOLTEN);
      }
   }

   private static void cracks(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int n = 0; n < GateS1Place.CRACKS.length; n++) {
         for (int warm = 0; warm < 3; warm++) {
            // dull, warned, burning
            s.bone((warm == 0 ? "dull" : warm == 1 ? "warn" : "burn") + n, "root", v(GateS1Place.CRACKS[n][0] + 5, 0, GateS1Place.CRACKS[n][1]));
            Sculpt.Mat m = warm == 0 ? MOLTEN : warm == 1 ? PALE : WHITE;
            double wide = warm == 0 ? .26 : warm == 1 ? .4 : .7, high = warm == 0 ? .05 : warm == 1 ? .09 : .2;
            for (int k = 0; k < 5; k++) {
               double[] a = GateS1Place.crack(n, k), b = GateS1Place.crack(n, k + 1);
               s.bar(v(a[0], .01, a[1]), v(b[0], .01, b[1]), Y, high * 2, wide * (.7 + .6 * hash(n, k, 2)), m);
               if (warm == 0 && k > 0) {
                  s.bar(v(a[0], .01, a[1]), v(a[0] + 1.3 * hash(n, k, 3), .01, a[1] + (k % 2 == 0 ? -1.4 : 1.4)), Y, .06, .14, EMBER);
               }
               if (warm == 1) {
                  // how far it will burn
                  for (int side = -1; side <= 1; side += 2) {
                     double dx = b[0] - a[0], dz = b[1] - a[1], l = Math.hypot(dx, dz), ox = -dz / l * 1.2 * side, oz = dx / l * 1.2 * side;
                     s.bar(v(a[0] + ox, .02, a[1] + oz), v(a[0] + ox + dx * .6, .02, a[1] + oz + dz * .6), Y, .1, .1, PALE);
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- smaller things

   private static void nail(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("nail", "root", v(0, 0, 0));
      s.bar(v(0, -.6, 0), v(0, 5.4, 0), X, .72, .72, SILVER);
      s.bar(v(0, -.6, 0), v(0, 5.2, 0), v(1, 0, 1), .7, .7, STEEL);
      s.part(-.7, 5.2, -.7, .7, 5.7, .7, SILVER);
      s.part(-.55, 5.7, -.55, .55, 6, .55, STEEL);
      s.bone("ring", "root", v(0, 0, 0));
      s.ring(v(0, .06, 0), Y, 2.9, .08, .16, 28, PALE, .3);
      // rime round its foot: it is cold
      for (int k = 0; k < 9; k++) {
         double a = k * .7;
         s.shard(v(Math.cos(a) * .5, 0, Math.sin(a) * .5), v(Math.cos(a) * 1.1, .2 + .35 * hash(k, 1, 1), Math.sin(a) * 1.1), .16, PALE);
      }
   }

   private static void little(SculptProps s) {
      s.bone("little", "root", v(0, 2, 0));
      s.limb(v(-6, 1.4, 0), v(5, 1.4, 0), 1, ASH);
      s.box(-6.6, .8, -.7, -5.4, 2, .7, SILVER);
      s.box(4, .2, -2.6, 6.6, 2.6, 2.2, SILVER);
      s.box(3.7, -.1, -3.6, 6.9, 2.9, -2.4, STEEL);
      s.shard(v(5.3, 1.4, 2), v(5.3, 1.4, 4.6), 1.9, SILVER);
      s.box(4.9, 2.6, -.4, 5.7, 2.9, .4, BRASS);
      // a glint far above it, on the water
      s.bone("glint", "root", v(0, 97, 0));
      s.box(-7, 96.8, -.4, 7, 97.2, .4, PALE);
      s.box(-.4, 96.8, -7, .4, 97.2, 7, PALE);
      s.box(-1.4, 96.7, -1.4, 1.4, 97.3, 1.4, WHITE);
   }

   private static void lump(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("lump", "root", v(0, 0, 0));
      for (int i = 0; i < 12; i++) {
         double a = hash(i, 1, 7) * 6.28, b = hash(i, 2, 7) * 3 - 1.5, r = .5;
         s.bar(v(0, 0, 0), v(Math.cos(a) * Math.cos(b) * r, Math.sin(b) * r, Math.sin(a) * Math.cos(b) * r), v(.3, 1, .2), .62, .62, i % 3 == 0 ? HOT : i % 3 == 1 ? MOLTEN : CRUST);
      }
   }

   private static void rivet(SculptProps s) {
      s.bone("rivet", "root", v(0, 0, 0));
      s.limb(v(0, 0, -5), v(0, 0, 3), 2.2, HOT);
      s.disc(v(0, 0, 3.6), Z, 2.6, 1.6, 4, WHITE);
      s.bone("tail", "rivet", v(0, 0, -5));
      s.shard(v(0, 0, -5), v(0, 0, -18), 1.6, EMBER);
      s.bone("ring", "root", v(0, 0, 0));
      s.ring(v(0, -3.6, 0), Y, 6, .5, .8, 14, EMBER, .3);
   }

   /** The chain the vice lets go: it runs up to the great hammer. */
   private static void viceChain(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("chain", "root", v(0, 0, 0));
      chain(s, v(0, 0, 0), v(50, 56, -64), 4, .7, OLDIRON);
   }

   private static void water(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int part = 0; part < 6; part++) {
         s.bone("fall" + part, "root", v(0, 110, 0));
         for (int i = 0; i < 16; i++) {
            int n = part * 16 + i;
            double x = -30 + hash(n, 1, 5) * 60, w = .8 + 2.4 * hash(n, 2, 5), top = 110 - hash(n, 3, 5) * 70, l = 18 + 34 * hash(n, 4, 5), z = hash(n, 5, 5) * 3 - 1.5;
            s.part(x - w, Math.max(-14, top - l), z - .2, x + w, top, z + .2, hash(n, 6, 5) < .3 ? FOAM : WATERM);
         }
      }
      s.bone("foam", "root", v(0, -14, 0));
      for (int i = 0; i < 30; i++) {
         double x = -31 + i * 2.1, r = 1.5 + 2 * hash(i, 7, 5);
         s.part(x - r, -16, -r, x + r, -16 + r * 1.4, r, FOAM);
      }
   }

   // ---------------------------------------------------------------- creatures

   private static void clinker(SculptProps s) {
      s.bone("body", "root", v(0, 5, 0));
      s.box(-3, 3, -7, 3, 7, 6, CRUST);
      s.bone("core", "body", v(0, 6, 0));
      s.box(-3.6, 4, -7.4, 3.6, 7.4, 6.4, EMBER);
      s.bone("hot0", "body", v(0, 6, 0));
      s.box(-4, 3.8, -7.8, 4, 8, 6.8, WHITE);
      for (int i = 0; i < 7; i++) {
         double z = 7 - i * 2.5, up = 1 - Math.abs(i - 2.8) / 7, w = 7.4 * Math.sqrt(up), top = 4.4 + 8 * up;
         s.bone("plate" + i, "body", v(0, 6, z));
         s.bar(v(0, top - 1.4, z + 1.2), v(0, top, z - 1.8), X, w * 1.3, 1.2, COAL);
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * w * .6, top - .7, z - .2), v(side * w, 4.2, z - .6), Z, 2.9, 1.1, COAL);
            s.shard(v(side * w * .95, 5, z - .6), v(side * (w + 1.6), 2.6, z - 1.6), 1.3, COAL);
         }
         s.box(-.5, top - .6, z - 1.4, .5, top + .7 + hash(i, 1, 3), z + .4, COAL);
      }
      // feelers of wire
      s.bone("head", "body", v(0, 5, 7));
      s.box(-2.6, 3.4, 6, 2.6, 7, 9, COAL);
      s.box(-1.6, 4.6, 8.8, -.6, 5.6, 9.3, HOT);
      s.box(.6, 4.6, 8.8, 1.6, 5.6, 9.3, HOT);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 1.6, 6.6, 8.6), v(side * 3.4, 9.4, 12), .4, OLDIRON);
         s.limb(v(side * .9, 3.8, 9), v(side * .4, 2.4, 11), .7, OLDIRON);
      }
      for (int i = 0; i < 7; i++) {
         for (int side = -1; side <= 1; side += 2) {
            double z = 6 - i * 2.1, sp = (i - 3) * .7;
            s.bone((i + (side < 0 ? 1 : 0)) % 2 == 0 ? "legsA" : "legsB", "body", v(0, 5, 0));
            s.limb(v(side * 3, 4.4, z), v(side * 7.6, 6.2, z - sp), .55, OLDIRON);
            s.limb(v(side * 7.6, 6.2, z - sp), v(side * 9.4, 0, z - sp * 1.6), .45, OLDIRON);
         }
      }
      s.bone("ball", "root", v(0, 6.4, 0));
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7;
         s.bar(v(-5, 6.4 + Math.cos(a) * 5.2, Math.sin(a) * 5.2), v(5, 6.4 + Math.cos(a) * 5.2, Math.sin(a) * 5.2), v(0, -Math.sin(a), Math.cos(a)), 5, 1.4, COAL);
         s.box(-.5, 6.4 + Math.cos(a) * 6 - .5, Math.sin(a) * 6 - .5, .5, 6.4 + Math.cos(a) * 6 + .9, Math.sin(a) * 6 + .5, COAL);
      }
      s.disc(v(-5, 6.4, 0), X, 4.6, 1, 4, COAL);
      s.disc(v(5, 6.4, 0), X, 4.6, 1, 4, COAL);
      s.bone("ember", "ball", v(0, 6.4, 0));
      s.disc(v(0, 6.4, 0), X, 5, 9, 4, EMBER);
      s.bone("white", "ball", v(0, 6.4, 0));
      s.disc(v(0, 6.4, 0), X, 5.6, 9.6, 5, SEAR);
   }

   private static void nipper(SculptProps s) {
      s.bone("body", "root", v(0, 25, 0));
      s.disc(v(0, 25, 0), Z, 3.6, 4.6, 5, FORGE);
      s.bone("rivet", "body", v(0, 25, 2.4));
      s.disc(v(0, 25, 2.6), Z, 1.8, 1.6, 4, BRASS);
      s.disc(v(0, 25, -2.6), Z, 1.8, 1.6, 4, BRASS);
      s.disc(v(0, 25, 3.5), Z, .9, .6, 3, HOT);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "R" : "L";
         double z = side * .9;
         s.bone("leg" + n, "body", v(0, 25, 0));
         s.limb(v(0, 25, z), v(side * 4.2, 19, z), 2.8, FORGE);
         s.limb(v(side * 4.2, 19, z), v(side * 5.4, 11, z), 2.4, RUST);
         s.bone("shin" + n, "leg" + n, v(side * 5.4, 11.4, z));
         s.limb(v(side * 5.4, 11.6, z), v(side * 4.6, 2, z), 2.1, RUST);
         s.limb(v(side * 4.6, 2, z), v(side * 5.4, .6, z + 3.4), 1.6, OLDIRON);
         s.limb(v(side * 5.4, 7, z), v(side * 5.2, 5, z), 2.8, OLDIRON);
         s.bone("jaw" + n, "body", v(0, 25, 0));
         s.limb(v(0, 25, z), v(side * 5, 31, z), 2.9, FORGE);
         s.limb(v(side * 5, 30.6, z), v(side * 5.4, 37, z), 2.7, RUST);
         s.limb(v(side * 5.4, 36.4, z), v(side * 2, 42, z), 2.6, FORGE);
         s.shard(v(side * 2.6, 41, z), v(side * .3, 45, z), 2.2, STEEL);
         for (int k = 0; k < 4; k++) {
            s.shard(v(side * 4.4, 32 + k * 2.2, z), v(side * 2.6, 32.6 + k * 2.2, z), 1.1, STEEL);
         }
         s.box(side * 5.2 - 1.7, 33, z - 1.6, side * 5.2 + 1.7, 34, z + 1.6, OLDIRON);
         s.bone("hot" + (side < 0 ? 0 : 1), "jaw" + n, v(0, 25, 0));
         s.limb(v(side * 5, 30, z), v(side * 5.4, 37.2, z), 3.1, MOLTEN);
         s.limb(v(side * 5.4, 36.6, z), v(side * 2, 42.2, z), 3, WHITE);
      }
   }

   private static void riveter(SculptProps s) {
      s.bone("body", "root", v(0, 12, 0));
      for (int k = 0; k < 5; k++) {
         double r = new double[] {5.4, 7.6, 8.4, 8, 6.8}[k];
         s.disc(v(0, 9 + k * 2.8, 0), Y, r, 2.9, 6, k % 2 == 0 ? FORGE : IRON);
      }
      s.ring(v(0, 22.4, 0), Y, 7.4, 1.6, 1.4, 14, OLDBRASS, 0);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * (i + .5) / 8;
         s.disc(v(Math.cos(a) * 8.4, 16, Math.sin(a) * 8.4), v(Math.cos(a), 0, Math.sin(a)), .9, .8, 3, OLDBRASS);
      }
      // the grate it sees through
      s.box(-3.4, 12, 7.6, 3.4, 17.6, 9, INK);
      for (int k = -1; k <= 1; k++) {
         s.box(k * 2 - .5, 12.4, 8.8, k * 2 + .5, 17.2, 9.3, EMBER);
      }
      s.bone("coals", "body", v(0, 22, 0));
      s.disc(v(0, 21.6, 0), Y, 6.4, 1.4, 6, MOLTEN);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = 1 + 4.4 * hash(i, 1, 6);
         s.disc(v(Math.cos(a) * r, 23 + .8 * hash(i, 2, 6), Math.sin(a) * r), v(hash(i, 3, 6) - .5, 1, hash(i, 4, 6) - .5), 1.2, .9, 3, i % 2 == 0 ? HOT : MOLTEN);
      }
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + Math.PI / 2, x = Math.cos(a), z = Math.sin(a);
         s.bone("leg" + i, "body", v(x * 5, 10, z * 5));
         s.limb(v(x * 5, 11, z * 5), v(x * 11, 9, z * 11), 2.2, OLDIRON);
         s.limb(v(x * 11, 9.4, z * 11), v(x * 9.6, 1, z * 9.6), 1.8, FORGE);
         s.box(x * 9.8 - 1.7, 0, z * 9.8 - 1.7, x * 9.8 + 1.7, 1.2, z * 9.8 + 1.7, OLDIRON);
      }
      s.bone("arm", "body", v(0, 20, -8));
      s.limb(v(0, 17, -8.6), v(0, 27, -9.4), 2.4, FORGE);
      s.limb(v(0, 26.6, -9.4), v(0, 31, -1), 2, FORGE);
      s.limb(v(0, 31, -1), v(0, 27.6, 5.4), 1.7, IRON);
      for (int k = 0; k < 6; k++) {
         s.ring(v(0, 28.4 + k * .5, -6.8 + k), v(0, .45, .9), 1.7, .4, .4, 7, BRASS, 0);
      }
      s.bone("thumb", "arm", v(0, 27.6, 5.4));
      s.limb(v(0, 27.8, 5), v(0, 24.6, 8.6), 1.7, OLDIRON);
      s.box(-1.5, 23.6, 8, 1.5, 25, 10, STEEL);
      s.bone("hot0", "body", v(0, 14, 0));
      for (int k = 0; k < 6; k++) {
         double a = k * 1.05 + .3;
         s.bar(v(Math.cos(a) * 8.3, 9, Math.sin(a) * 8.3), v(Math.cos(a + .2) * 8.8, 21, Math.sin(a + .2) * 8.8), v(-Math.sin(a), 0, Math.cos(a)), 2.4, .8, k % 2 == 0 ? WHITE : MOLTEN);
      }
   }

   private static void wheeze(SculptProps s) {
      s.bone("body", "root", v(0, 16, 0));
      s.bone("lung", "body", v(0, 16, 4));
      for (int i = 0; i < 9; i++) {
         double x = -7.2 + i * 1.8, in = i % 2 == 0 ? 0 : 1.7;
         s.box(x - 1, 3 + in, -11 + in, x + 1, 30 - in, 6 - in * .4, LEATHER);
         s.box(x - .8, 9, 5, x + .8, 23, 10 - in, LEATHER);
      }
      // where the leather is cracked, one sees what it breathes
      for (int i = 0; i < 6; i++) {
         double y = 6 + i * 4, z = -10.9 + .2 * i;
         s.bar(v(-5 + i, y, z), v(-3 + i * 1.3, y + 3, z), Z, .5, .5, EMBER);
      }
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "R" : "L";
         s.bone("board" + n, "body", v(side * 1.5, 16, 11));
         double x = side * 9;
         s.box(x - 1, 1, -12, x + 1, 31, 5, HULL);
         s.box(x - 1, 5, 5, x + 1, 27, 9, HULL);
         s.box(x - .9, 10, 9, x + .9, 22, 12, HULL);
         s.box(x - 1, 31, -9, x + 1, 34, 2, HULL);
         s.box(x - 1.4, 0, -11, x + 1.4, 1.6, 4, OLDIRON);
         for (int k = 0; k < 3; k++) {
            s.box(x - 1.2, 6 + k * 9, -11.6, x + 1.2, 7.4 + k * 9, 7, OLDBRASS);
            s.disc(v(side * 10.2, 6.7 + k * 9, -9), X, .9, .6, 3, BRASS);
         }
         s.limb(v(x, 33, -4), v(side * 11, 38, -7), 1.6, HULL);
      }
      s.bone("snout", "body", v(0, 16, 10));
      s.disc(v(0, 16, 10.6), Z, 4.4, 3, 5, OLDBRASS);
      s.limb(v(0, 16, 11), v(0, 15.4, 20), 3.6, BRASS);
      s.limb(v(0, 15.4, 19.4), v(0, 15.2, 22), 4.6, OLDBRASS);
      s.box(-1.2, 14, 21.8, 1.2, 16.4, 22.3, HOT);
      s.bone("hot0", "body", v(0, 16, 0));
      for (int i = 0; i < 5; i++) {
         s.box(-7 + i * 3.2, 4.4, -11.4, -6 + i * 3.2, 28, -10.8, MOLTEN);
      }
   }

   private static void striker(SculptProps s) {
      s.bone("body", "root", v(0, 26, 0));
      s.box(-8, 24, -5, 8, 31, 5.4, FORGE);
      s.box(-9, 29.4, -5.8, 9, 32, 6, OLDIRON);
      s.bone("chest", "body", v(0, 31, 0));
      s.box(-10, 31, -6, 10, 44, 6.6, FORGE);
      s.box(-13, 42, -7.6, 13, 58, 7.4, BASALT);
      s.box(-11, 57, -6.6, 11, 61, 6.6, FORGE);
      // the flat neck, where the hammer hit
      s.disc(v(0, 62, 0), Y, 5.4, 3, 6, OLDIRON);
      s.disc(v(0, 63.8, 0), Y, 6.4, 1, 6, STEEL);
      for (int i = 0; i < 6; i++) {
         double a = i * 1.05;
         s.shard(v(Math.cos(a) * 5, 63.4, Math.sin(a) * 5), v(Math.cos(a) * 8, 62 + hash(i, 1, 2), Math.sin(a) * 8), 1.4, OLDIRON);
      }
      s.box(-6, 46, 7, 6, 47, 7.8, EMBER);
      s.box(-.6, 34, 6.4, .6, 56, 7.7, EMBER);
      for (int i = 0; i < 4; i++) {
         s.disc(v(-8 + i * 5.4, 54.6, 7.4), Z, 1, .8, 3, OLDBRASS);
      }
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "R" : "L";
         s.bone("leg" + n, "body", v(side * 5.4, 25, 0));
         s.limb(v(side * 5.4, 25, 0), v(side * 6.6, 13, 1.4), 7, FORGE);
         s.limb(v(side * 6.4, 14.4, 1.4), v(side * 6.6, 12.8, 1.4), 7.8, EMBER);
         s.bone("shin" + n, "leg" + n, v(side * 6.6, 13, 1.4));
         s.limb(v(side * 6.6, 13, 1.4), v(side * 7, 3, 0), 6.4, BASALT);
         s.box(side * 7 - 4.4, 0, -4, side * 7 + 4.4, 4, 7, FORGE);
         s.bone("arm" + n, "chest", v(side * 15, 54, 0));
         s.box(side * 16 - 5, 49, -5.6, side * 16 + 5, 59, 5.6, FORGE);
         s.box(side * 16 - 5.4, 56.6, -6, side * 16 + 5.4, 59.6, 6, OLDIRON);
         s.limb(v(side * 17, 50, 0), v(side * 18, 38, 1), 6, BASALT);
         s.limb(v(side * 18, 39.4, 1), v(side * 18, 37.8, 1), 6.8, EMBER);
         s.bone("fore" + n, "arm" + n, v(side * 18, 38, 1));
         s.limb(v(side * 18, 38, 1), v(side * 17.6, 26, 6), 7, FORGE);
      }
      // the right ends in a sledge as long as he is
      s.bone("sledge", "foreR", v(-17.6, 26, 6));
      s.limb(v(-17.6, 28, 4), v(-17.6, 15, 36), 3, HULL);
      s.limb(v(-17.6, 26, 6), v(-17.6, 24.6, 9), 5.4, OLDIRON);
      s.bar(v(-17.6, 4, 32), v(-17.6, 26, 41), X, 10, 10, FORGE);
      s.bar(v(-17.6, 2, 31.2), v(-17.6, 5.6, 32.6), X, 11.4, 11.4, OLDBRASS);
      s.bar(v(-17.6, 24.6, 40.4), v(-17.6, 28, 41.8), X, 11.4, 11.4, OLDBRASS);
      // the left in a plate that was never cut to a shield
      s.bone("plate", "foreL", v(17.6, 27, 7));
      s.box(2, 14, 9, 37, 54, 11.4, OLDIRON);
      s.box(1.4, 13.4, 9.4, 4, 54.6, 12.2, FORGE);
      s.box(35, 13.4, 9.4, 37.6, 54.6, 12.2, FORGE);
      s.box(3, 52, 9.4, 36, 54.8, 12.2, FORGE);
      for (int i = 0; i < 12; i++) {
         double x = 6 + hash(i, 1, 4) * 26, y = 18 + hash(i, 2, 4) * 30;
         s.box(x, y, 11.2, x + 1 + 3 * hash(i, 3, 4), y + .7, 11.8, RUST);
      }
      s.limb(v(17.6, 27, 6), v(18, 34, 9.4), 4, OLDIRON);
      s.bone("hot0", "chest", v(0, 44, 0));
      s.box(-13.3, 44, -7.9, 13.3, 46, 7.8, WHITE);
      s.box(-13.2, 51, -7.9, 13.2, 52, 7.8, MOLTEN);
      s.box(-10.2, 36, -6.3, 10.2, 37.6, 7, MOLTEN);
      s.bone("hot1", "foreR", v(-18, 38, 1));
      s.limb(v(-18, 37, 1.4), v(-17.8, 30, 4.4), 7.4, MOLTEN);
      s.bone("hot2", "sledge", v(-17.6, 15, 36));
      s.bar(v(-17.6, 5.4, 32.6), v(-17.6, 12, 35.2), X, 10.6, 10.6, WHITE);
      s.bone("hot3", "foreL", v(18, 38, 1));
      s.limb(v(18, 37, 1.4), v(17.8, 30, 4.4), 7.4, MOLTEN);
   }

   private static void chainhand(SculptProps s) {
      s.bone("body", "root", v(0, 30, 0));
      // hips and spine: links, knotted
      chain(s, v(0, 24, 0), v(0, 46, 2), 4.4, 2, OLDIRON);
      chain(s, v(-4, 26, 0), v(3, 44, 1), 4.4, 1.6, IRON);
      chain(s, v(4, 26, 0), v(-3, 44, 1), 4.4, 1.6, OLDIRON);
      s.ring(v(0, 26, 0), Y, 5.4, 2, 2, 10, IRON, 0);
      s.ring(v(0, 34, 1), v(.2, 1, 0), 5, 1.8, 1.8, 10, OLDIRON, 0);
      // a pulley for shoulders
      s.bone("wheel", "body", v(0, 48, 2));
      s.disc(v(0, 48, 2), Z, 9, 1.4, 8, OLDBRASS);
      s.ring(v(0, 48, 3.4), Z, 9.4, 1.8, 1.4, 18, BRASS, 0);
      s.ring(v(0, 48, .6), Z, 9.4, 1.8, 1.4, 18, BRASS, 0);
      for (int k = 0; k < 3; k++) {
         double a = k * Math.PI / 3;
         s.bar(v(-Math.cos(a) * 8, 48 - Math.sin(a) * 8, 4), v(Math.cos(a) * 8, 48 + Math.sin(a) * 8, 4), Z, 1.6, .8, OLDIRON);
      }
      s.disc(v(0, 48, 4.4), Z, 2.4, 1.6, 4, FORGE);
      s.disc(v(0, 48, 5.4), Z, 1.2, .6, 3, HOT);
      s.bone("head", "body", v(0, 56, 2));
      chain(s, v(0, 55, 1), v(0, 63, 4), 3, 1.4, OLDIRON);
      s.ring(v(0, 60, 4), Z, 3, 1.4, 1.6, 9, FORGE, 0);
      s.disc(v(0, 60, 3.8), Z, 1.4, .7, 3, EMBER);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "R" : "L";
         s.bone("leg" + n, "body", v(side * 3, 26, 0));
         chain(s, v(side * 3, 26, 0), v(side * 7, 14, 4), 4, 1.7, OLDIRON);
         s.bone("shin" + n, "leg" + n, v(side * 7, 14, 4));
         chain(s, v(side * 7, 14, 4), v(side * 6, 2, -1), 4, 1.7, IRON);
         s.limb(v(side * 6, 2, -2), v(side * 6.6, .8, 5), 2.4, FORGE);
         s.bone("arm" + n, "body", v(side * 9, 48, 2));
         chain(s, v(side * 8.6, 49, 2), v(side * 14, 33, 5), 4.6, 2, OLDIRON);
         s.limb(v(side * 8, 49, 2), v(side * 10.4, 47, 2), 4.4, FORGE);
         s.bone("fore" + n, "arm" + n, v(side * 14, 33, 5));
         chain(s, v(side * 14, 33, 5), v(side * 15, 14, 10), 4.6, 2, OLDIRON);
         s.bone("hand" + n, "fore" + n, v(side * 15, 14, 10));
         s.disc(v(side * 15, 13, 10), X, 2.4, 2, 4, FORGE);
         if (side < 0) {
            // the great hook
            s.limb(v(-15, 13, 10), v(-15, 7, 11), 2.4, STEEL);
            s.limb(v(-15, 7.4, 11), v(-15, 3, 14), 2.4, STEEL);
            s.limb(v(-15, 3.2, 13.6), v(-15, 4, 19), 2.2, STEEL);
            s.shard(v(-15, 3.8, 18.4), v(-15, 11, 21), 2.1, STEEL);
         } else {
            for (int k = -1; k <= 1; k++) {
               s.limb(v(15 + k * 2, 12, 10), v(15 + k * 3, 6, 12), 1.1, STEEL);
               s.shard(v(15 + k * 3, 6.4, 11.8), v(15 + k * 3, 6.6, 17), 1.1, STEEL);
            }
         }
      }
      s.bone("hot0", "body", v(0, 40, 0));
      s.ring(v(0, 34, 1), v(.2, 1, 0), 5.2, 2, 2, 10, WHITE, .3);
      s.ring(v(0, 26, 0), Y, 5.6, 2.2, 2.2, 10, MOLTEN, .3);
      s.disc(v(0, 48, 2), Z, 8.4, 4, 5, MOLTEN);
      s.bone("hot1", "foreR", v(-14, 33, 5));
      s.limb(v(-14, 32, 5.2), v(-15, 15, 9.8), 2.2, MOLTEN);
      s.bone("hot2", "foreL", v(14, 33, 5));
      s.limb(v(14, 32, 5.2), v(15, 15, 9.8), 2.2, MOLTEN);
      // what it hangs from when it is up
      s.bone("line", "root", v(0, 58, 0));
      chain(s, v(0, 58, 0), v(0, 250, 0), 8, 2, OLDIRON);
      // and the hook's own chain when it is thrown
      s.bone("throw", "root", v(-6, 40, 6));
      chain(s, v(-6, 40, 6), v(-2, 24, 226), 7, 1.8, OLDIRON);
   }

   // ---------------------------------------------------------------- the smith

   /**
    * Brazhal, or what he is when the great hammer has come down on him at last. His hammer is in his right hand (west);
    * the left has three fingers, and five in the end.
    */
   private static void smith(SculptProps s, boolean whole) {
      Sculpt.Mat plate = whole ? IRON : FORGE;
      s.bone("body", "root", v(0, 25, 0));
      s.box(-12, 21, -8, 12, 29, 8, OLDBRASS);
      s.box(-3.6, 21.6, 7.6, 3.6, 28.4, 9.2, BRASS);
      for (int i = -2; i <= 2; i++) {
         s.bone("strip" + (i + 2), "body", v(i * 4.4, 28, 8.6));
         s.bar(v(i * 4.4, 28, 8.6), v(i * 5, 9 + Math.abs(i) * 2, 10.4), X, 4.2, 1, LEATHER);
         s.bar(v(i * 4.9, 12 + Math.abs(i) * 2, 10.7), v(i * 5, 10 + Math.abs(i) * 2, 10.9), X, 4.4, .6, OLDBRASS);
      }
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "R" : "L";
         s.bone("leg" + n, "body", v(side * 7, 24, 0));
         s.limb(v(side * 7, 24, 0), v(side * 10, 12, 3), 9, plate);
         s.bone("shin" + n, "leg" + n, v(side * 10, 13, 3));
         s.box(side * 10.6 - 4, 11, 5, side * 10.6 + 4, 17, 8.6, OLDBRASS);
         s.limb(v(side * 10, 13, 3), v(side * 10.6, 2, 0), 8, BASALT);
         s.box(side * 10.6 - 6, 0, -5, side * 10.6 + 6, 5, 9, FORGE);
         s.box(side * 10.6 - 6.3, 3.6, 5, side * 10.6 + 6.3, 5.4, 9.4, OLDIRON);
      }
      s.bone("chest", "body", v(0, 34, 0));
      s.box(-14, 28, -10, 14, 40, 9, BASALT);
      s.box(-19, 38, -12, 19, 60, 10, plate);
      s.box(-15, 58, -11, 15, 65, 8, plate);
      for (int k = 0; k < 5; k++) {
         s.box(-17 + k * 8, 58, 9.6, -15 + k * 8, 60, 10.8, OLDBRASS);
      }
      s.box(-19.4, 48, -12.6, 19.4, 50.4, -11, OLDBRASS);
      if (whole) {
         // one smooth plate
         s.box(-14, 36, 9, 14, 57, 12.4, STEEL);
         s.box(-11.6, 38, 11.4, 11.6, 55, 13.4, STEEL);
         s.box(-1, 38, 13, 1, 55, 14, SILVER);
         s.box(-13.8, 34.4, 9, 13.8, 36.6, 13.4, BRASS);
         s.box(-13.8, 56.4, 9, 13.8, 58.6, 13.4, BRASS);
      } else {
         s.bone("frame", "chest", v(0, 46, 9));
         s.box(-10, 36, 9, 10, 55, 11.4, OLDBRASS);
         s.box(-11.4, 54, 9, 11.4, 57, 13.6, OLDBRASS);
         s.box(-11.4, 34, 9, 11.4, 37, 13.6, OLDBRASS);
         s.bone("barsR", "chest", v(-10.6, 46, 12));
         for (int i = -3; i <= 0; i++) {
            s.box(i * 2.4 - .5, 37, 11.9, i * 2.4 + .5, 54, 13.2, INK);
         }
         s.box(-10.4, 44.6, 12, .4, 46.2, 13.6, OLDIRON);
         s.bone("barsL", "chest", v(10.6, 46, 12));
         for (int i = 1; i <= 3; i++) {
            s.box(i * 2.4 - .5, 37, 11.9, i * 2.4 + .5, 54, 13.2, INK);
         }
         s.box(1, 44.6, 12, 10.4, 46.2, 13.6, OLDIRON);
         // the fire comes on bar by bar
         for (int i = 0; i < 8; i++) {
            s.bone("fire" + i, "chest", v(-7 + i * 2, 45, 11));
            s.box(-8 + i * 2, 38, 11, -6 + i * 2, 53 - 1.5 * hash(i, 1, 8), 11.9, i % 3 == 1 ? WHITE : HOT);
         }
         s.bone("seams", "chest", v(0, 33, 9));
         for (int i = 0; i < 7; i++) {
            double x = -16 + i * 5.2;
            s.bar(v(x, 30, 9.4), v(x + 2 * (hash(i, 1, 1) - .5), 37, 9.6), X, .8, .8, MOLTEN);
         }
         // gone after he has torn the brass off: raw fire behind it
         s.bone("open", "chest", v(0, 46, 10));
         s.box(-11.6, 35, 9.4, 11.6, 56.6, 11.6, MOLTEN);
         s.box(-9, 37, 11, 9, 54, 12.2, WHITE);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.bone("chest", null, null);
         s.limb(v(side * 9, 62, -11), v(side * 12, 86, -17), 5, OLDBRASS);
         s.limb(v(side * 11.4, 82, -16), v(side * 12.4, 89, -18), 6.6, FORGE);
         s.limb(v(side * 9.6, 68, -12.2), v(side * 9.9, 70, -12.8), 6.2, OLDIRON);
         s.bone("pipes", "chest", v(0, 88, -18));
         s.disc(v(side * 12.5, 89.4, -18), v(.1 * side, 1, -.2), 2.6, .8, 5, whole ? INK : MOLTEN);
      }
      s.bone("head", "chest", v(0, 63, 1));
      s.box(-6, 63, -4, 6, 76, 8, whole ? IRON : BASALT);
      s.box(-6.6, 74, -4.6, 6.6, 77, 8.6, plate);
      s.box(-6.4, 71.6, 7.4, 6.4, 74.6, 10, plate);
      if (whole) {
         // a face
         s.box(-1.4, 67, 8, 1.4, 72, 10.4, IRON);
         s.box(-5, 69.6, 7.6, -2, 71.2, 9, SILVER);
         s.box(2, 69.6, 7.6, 5, 71.2, 9, SILVER);
         s.box(-3.4, 65, 8, 3.4, 66, 9, INK);
      } else {
         s.bone("eyes", "head", v(0, 70.5, 10));
         s.box(-4.6, 69.6, 9, -1.4, 71.4, 11.4, HOT);
         s.box(1.4, 69.6, 9, 4.6, 71.4, 11.4, HOT);
      }
      s.bone("jaw", "head", v(0, 69, 8));
      s.bar(v(0, 69, 9.4), v(0, 60, 11.6), X, 9.6, 2, whole ? BRASS : OLDBRASS);
      s.bar(v(0, 62, 11.4), v(0, 57, 12), X, 6, 1.6, whole ? BRASS : OLDBRASS);
      if (!whole) {
         s.bone("beard", "head", v(0, 64, 11));
         for (int i = -2; i <= 2; i++) {
            s.box(i * 1.6 - .4, 62.5, 11, i * 1.6 + .4, 67.5, 12.9, MOLTEN);
         }
      }
      s.bone("head", null, null);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 5.6, 74, 2), v(side * 14, 79, 5), 4, BONEW);
         s.limb(v(side * 5.4, 73.8, 2), v(side * 7.6, 75, 2.6), 5, OLDBRASS);
         s.limb(v(side * 14, 79, 5), v(side * 17, 88, 10), 2.8, BONEW);
         s.limb(v(side * 17, 88, 10), v(side * 15, 93, 15), 1.5, BONEW);
      }
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "R" : "L";
         s.bone("arm" + n, "chest", v(side * 23, 58, 0));
         s.box(side * 22 - 8, 52, -9, side * 22 + 8, 66, 8, plate);
         s.box(side * 23 - 8.6, 63, -10, side * 23 + 8.6, 67, 9, whole ? BRASS : OLDBRASS);
         for (int k = 0; k < 3; k++) {
            s.shard(v(side * 23, 66, -5 + k * 5), v(side * 26, 75, -7 + k * 6), 2.6, OLDIRON);
         }
         double[] el = v(side * 28, 41, 2), wr = v(side * 29, 25, 9);
         s.limb(v(side * 25, 55, 0), el, 9, BASALT);
         s.bone("fore" + n, "arm" + n, el);
         s.limb(el, wr, 11, plate);
         s.limb(mix(el, wr, .16), mix(el, wr, .4), 13, whole ? BRASS : OLDBRASS);
         if (whole) {
            s.limb(mix(el, wr, .46), mix(el, wr, .95), 11.6, IRON);
         } else {
            s.bone("gaps" + n, "fore" + n, el);
            for (int k = 0; k < 3; k++) {
               s.limb(mix(el, wr, .5 + k * .16), mix(el, wr, .55 + k * .16), 11.8, MOLTEN);
            }
         }
         s.bone("hand" + n, "fore" + n, wr);
         s.limb(wr, v(side * 29, 20, 11), 9, BASALT);
         if (side < 0) {
            for (int k = 0; k < 4; k++) {
               s.box(-33.4 + k * 2.4, 18, 14, -31.4 + k * 2.4, 22, 16.6, BASALT);
            }
         } else {
            // three where there should be five
            double[] at = whole ? new double[] {-4, -2, 0, 2} : new double[] {-3.4, 2.6};
            int f = 0;
            for (double q : at) {
               s.bone("finger" + f++, "handL", v(29 + q, 20, 13));
               s.limb(v(29 + q, 20.4, 12), v(29 + q * 1.2, 14.6, 15), whole ? 1.9 : 3, BASALT);
               s.limb(v(29 + q * 1.2, 15, 14.8), v(29 + q * 1.2, 10.6, 14), whole ? 1.7 : 2.6, plate);
            }
            s.bone("thumb", "handL", v(25.6, 21, 11));
            s.limb(v(25.8, 21, 11), v(23, 16.6, 14), whole ? 2.2 : 3, BASALT);
            s.limb(v(23, 17, 13.8), v(23.4, 13.6, 16), whole ? 1.9 : 2.6, plate);
         }
      }
      if (whole) {
         // the little hammer, if it was found
         s.bone("gift", "handL", v(29, 12, 14));
         s.limb(v(29, 9, 15), v(29, 9, 25), .7, ASH);
         s.box(27.6, 8, 24, 30.4, 10, 26, SILVER);
         return;
      }
      s.bone("nail", "handL", v(29, 14, 13));
      s.limb(v(12, 14, 13), v(44, 14, 13), 2.4, SILVER);
      s.box(43, 12, 11, 46, 16, 15, STEEL);
      // his hammer, held near its end: the head is before him and high
      s.bone("hammer", "handR", v(-29, 20, 12));
      s.limb(v(-29, 20, 4), v(-29, 20, 52), 3.4, HULL);
      s.limb(v(-29, 20, 6), v(-29, 20, 10), 4.2, OLDBRASS);
      s.bar(v(-29, 9, 52), v(-29, 32, 52), X, 14, 14, FORGE);
      s.bar(v(-29, 7.6, 52), v(-29, 10.6, 52), X, 15.6, 15.6, OLDBRASS);
      s.bar(v(-29, 30, 52), v(-29, 33.6, 52), X, 15.6, 15.6, OLDBRASS);
      s.bone("white", "hammer", v(-29, 7, 52));
      s.bar(v(-29, 6.6, 52), v(-29, 7.7, 52), X, 12, 12, WHITE);
      // soft: it shows at every joint
      s.bone("hot0", "chest", v(0, 46, 0));
      s.box(-19.4, 41, -12.4, 19.4, 42.6, 10.4, MOLTEN);
      s.box(-19.4, 55, -12.4, 19.4, 56.2, 10.4, HOT);
      s.box(-14.3, 31, -10.3, 14.3, 32.4, 9.4, MOLTEN);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "R" : "L";
         s.bone(side < 0 ? "hot1" : "hot2", "arm" + n, v(side * 23, 58, 0));
         s.box(side * 22 - 8.3, 57, -9.3, side * 22 + 8.3, 59, 8.3, HOT);
         s.limb(v(side * 27, 47, 1.2), v(side * 27.6, 44, 1.6), 9.6, WHITE);
         s.bone(side < 0 ? "hot3" : "hot4", "leg" + n, v(side * 7, 24, 0));
         s.limb(v(side * 8, 20, 1), v(side * 8.8, 17, 1.8), 9.6, MOLTEN);
      }
      // what the great hammer has left on him
      s.bone("scar0", "chest", v(-10, 60, 0));
      s.box(-20, 61, -13, -6, 65.6, 9, SCAR);
      s.bar(v(-19.6, 46, 10.4), v(-12, 58, 10.6), Z, 1, 1.6, SCAR);
      s.bone("scar1", "armL", v(23, 62, 0));
      s.box(14, 61, -10.6, 32, 68, 10, SCAR);
      s.bone("scar2", "head", v(0, 76, 0));
      s.box(-7, 75, -5, 3, 78, 9, SCAR);
      s.bar(v(-6.3, 66, 9), v(-1, 75, 9.4), Z, .8, 1.4, SCAR);
   }
}
