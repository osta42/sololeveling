package com.sololeveling;

import static com.sololeveling.GateB7Bodies.*;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved on the Long Odds, in blocks (docs/gates/b7-long-odds.md, section 6). Blocks make the boat; this is its gilt, its lamps and its games. */
final class GateB7Shapes {
   static final List<String> NAMES = List.of("hall", "paddle", "shore", "machine", "table", "piano", "chandelier", "card", "chips", "red", "black", "ball", "tower", "thrown", "cups", "cup", "wave", "grille", "lifeboat", "till", "leaving",
      "punter", "lady", "stake", "sleight", "pitboss", "croupier");
   /** Rows of lamps from the stern (0) to the bow: they go out one after another. */
   static final int GROUPS = 12;
   private static final Mat BULB = mat(Sculpt.GLOW, 4.2, 0, 0xffd894), WARM = mat(Sculpt.GLOW, 2.4, 0, 0xffb45a), WHEELR = mat(Sculpt.PLANK, 0, .25, 0x9c2828, 0x8a2122, 0xac302f), WHEELD = mat(Sculpt.PLANK, 0, .25, 0x5e2024, 0x521b1f, 0x6a252a),
      WHITEW = mat(Sculpt.PLANK, 0, .15, 0xc8bfae, 0xbbb1a0, 0xd4ccbc), DECK = mat(Sculpt.PLANK, 0, .2, 0x6a5040, 0x5d4537, 0x765a48), FOAM = mat(Sculpt.CLOTH, .12, .2, 0x9ab4c4, 0x88a4b4), DEEP = mat(Sculpt.CRYSTAL, .02, .8, 0x1c3a7c, 0x193472, 0x204088),
      BOTTLE = mat(Sculpt.CRYSTAL, .5, 1, 0x3a8a54, 0x327a4a), AMBER = mat(Sculpt.CRYSTAL, .7, 1, 0xd08a30, 0xc07c28), ROSE = mat(Sculpt.CRYSTAL, .5, 1, 0xb84a5a, 0xa8404e), ROPE = mat(Sculpt.CLOTH, 0, 0, 0xa08860, 0x927a54),
      HILL = mat(Sculpt.CLOTH, 0, 0, 0x18283c, 0x152436, 0x1b2d42), TREE = mat(Sculpt.CLOTH, 0, 0, 0x101e2c, 0x0e1a27, 0x132332), STONE = mat(Sculpt.BRICK, 0, 0, 0x3a4458, 0x343d50, 0x414c62), LITW = mat(Sculpt.GLOW, 2.2, 0, 0xffc878),
      SMOKE = mat(Sculpt.CLOTH, .02, 0, 0x343c50, 0x3c4458), LITR = mat(Sculpt.GLOW, 1.7, 0, 0xff3a34), LITB = mat(Sculpt.GLOW, 1.5, 0, 0xa878ff), LITG = mat(Sculpt.GLOW, 1.0, 0, 0x3fc98a), WOOL = mat(Sculpt.CLOTH, 0, 0, 0x6a7a9a, 0x5e6d8c), BREAD = mat(Sculpt.CLOTH, 0, 0, 0xb88448, 0xa8763e);

   private static final Mat CURTAIN = mat(Sculpt.GLOW, 1.5, 0, 0xffa648), FELTR = mat(Sculpt.CLOTH, 0, 0, 0x8a2020, 0x811d1e, 0x922423), FELTB = mat(Sculpt.CLOTH, 0, 0, 0x111217, 0x0f1014, 0x14151a);

   private GateB7Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "punter" -> punter(s, false);
         case "lady" -> punter(s, true);
         case "stake" -> stake(s);
         case "sleight" -> sleight(s);
         case "pitboss" -> pitboss(s);
         case "croupier" -> croupier(s);
         default -> {
            s.blocksAt(0, 0, 0, 0);
            switch (name) {
               case "hall" -> hall(s);
               case "paddle" -> paddle(s);
               case "shore" -> shore(s);
               case "machine" -> machine(s);
               case "table" -> table(s);
               case "piano" -> piano(s);
               case "chandelier" -> chandelier(s);
               case "card" -> great(s);
               case "chips" -> chips(s);
               case "red" -> fields(s, 0, LITR);
               case "black" -> fields(s, 1, LITB);
               case "ball" -> ball(s);
               case "tower" -> tower(s);
               case "thrown" -> thrown(s);
               case "cups" -> {
                  for (int i = 0; i < 3; i++) {
                     standing(s, "c" + i, "e" + i);
                  }
               }
               case "cup" -> standing(s, "c", "e");
               case "wave" -> wave(s);
               case "grille" -> grille(s);
               case "lifeboat" -> lifeboat(s);
               case "till" -> till(s);
               default -> leaving(s);
            }
         }
      }
   }

   private static void root(SculptProps s) {
      s.bone("root", "", null);
   }

   private static int group(double z) {
      return Math.clamp((int)((29 - z) / 7.2), 0, GROUPS - 1);
   }

   /** A bulb of the row this place belongs to. */
   private static void bulb(SculptProps s, double x, double y, double z, double h) {
      s.bone("l" + group(z), "root", v(0, 0, 0));
      s.box(x - h, y - h, z - h, x + h, y + h, z + h, BULB);
      root(s);
   }

   // ---------------------------------------------------------------- the boat's fittings

   private static void hall(SculptProps s) {
      for (int i = 0; i < GROUPS; i++) {
         s.bone("l" + i, "root", v(0, 0, 0));
      }
      root(s);
      // the river goes on, beyond what is water
      for (int i = -10; i < 10; i++) {
         for (int k = -10; k < 10; k++) {
            double x = i * 21, z = k * 21;
            if (Math.abs(x + 10.5) > 74 || Math.abs(z + 10.5) > 74) {
               s.part(x, -5.5, z, x + 21, -5.12, z + 21, DEEP);
            }
         }
      }
      // foam along the hull, which runs back
      s.bone("foam", "root", v(0, 0, 0));
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 74; i++) {
            double z = -64 + i * 1.75, x = Math.max(1.5, GateB7Place.hull(Math.clamp(z + 1.5, -60.4, 29))) + .5 + Sculpt.hash(i, side, 1) * .8 + Math.max(0, z - 29) * .12;
            s.part(side * x - .12, -5.08, z, side * x + .12, -5.02, z + .8 + Sculpt.hash(i, side, 2), FOAM);
            if (i % 2 == 0) {
               x += 1 + Sculpt.hash(i, side, 3) * 2.4;
               s.part(side * x - .08, -5.08, z, side * x + .08, -5.03, z + .5 + Sculpt.hash(i, side, 4), FOAM);
            }
         }
      }
      root(s);
      gilt(s);
      curtains(s);
      sign(s);
      chimneys(s);
      saloon(s);
      table12(s);
      // what holds the great wheel, and tows the raft
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 12.6, -.6, 29), v(side * 12.6, GateB7Place.AXLE, GateB7Place.WZ + .8), v(1, 0, 0), .7, 1.5, WHITEW);
         s.bar(v(side * 12.6, 6.6, 29), v(side * 12.6, GateB7Place.AXLE + .2, GateB7Place.WZ), v(1, 0, 0), .5, .8, GILT);
         s.disc(v(side * 12.6, GateB7Place.AXLE, GateB7Place.WZ), v(1, 0, 0), 1.1, 1.1, 7, GILT);
         s.tube(v(side * 6, .3, 52), v(side * 9.6, -1, 29.6), 1.4, .16, ROPE);
         bulb(s, side * 12.6, GateB7Place.AXLE + 1.7, GateB7Place.WZ, .26);
      }
   }

   /** Drawn curtains with the light behind them, in every window; they belong to the rows of lamps, and go out with them. */
   private static void curtains(SculptProps s) {
      for (int up = 0; up < 2; up++) {
         double y = 1 + up * 8;
         for (int z = -14; z <= 21; z += 5) {
            s.bone("l" + group(z), "root", v(0, 0, 0));
            for (int side = -1; side <= 1; side += 2) {
               double x = side * 17;
               s.box(x - .06, y, z - .5, x + .06, y + 3.5, z - .08, CURTAIN);
               s.box(x - .06, y, z + 1.08, x + .06, y + 3.5, z + 1.5, CURTAIN);
               s.box(x - .08, y + 3.1, z - .5, x + .08, y + 4, z + 1.5, CURTAIN);
            }
         }
         s.bone("l" + group(24), "root", v(0, 0, 0));
         for (int x : new int[] {-13, -8, 7, 12}) {
            s.box(x - .5, y, 23.94, x - .08, y + 3.5, 24.06, CURTAIN);
            s.box(x + 1.08, y, 23.94, x + 1.5, y + 3.5, 24.06, CURTAIN);
            s.box(x - .5, y + 3.1, 23.92, x + 1.5, y + 4, 24.08, CURTAIN);
         }
      }
      for (int i = 0; i < 24; i++) {
         double w = i * 15 + 7.5;
         // not where the two doors may be
         if (Math.abs(w - 180) < 8 || Math.abs(w - 90) < 8 || Math.abs(w - 270) < 8) {
            continue;
         }
         double a = Math.toRadians(w), c = Math.sin(a), q = -Math.cos(a), r = 17.5, cz = GateB7Place.CZ;
         s.bone("l" + group(cz + q * r), "root", v(0, 0, 0));
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(c * r - q * .85 * k, 3, cz + q * r + c * .85 * k), v(c * r - q * .85 * k, 10.6, cz + q * r + c * .85 * k), v(q, 0, -c), .42, .1, CURTAIN);
         }
         s.bar(v(c * r, 9.7, cz + q * r), v(c * r, 11, cz + q * r), v(q, 0, -c), 2.1, .14, CURTAIN);
      }
      root(s);
   }

   private static void gilt(SculptProps s) {
      for (int side = -1; side <= 1; side += 2) {
         double x = side * 22.62;
         for (double y : new double[] {7.5, 14.5}) {
            s.box(x - .1, y - .3, -19.5, x + .1, y - .16, 28.5, GILT);
            s.box(x - .1, y - 1.02, -19.5, x + .1, y - .92, 28.5, GILT);
         }
         for (int z = -18; z <= 28; z++) {
            if (Math.floorMod(z, 6) == 4) {
               // a bracket on each side of every post, on both decks
               for (double y : new double[] {6.5, 13.5}) {
                  for (int k = -1; k <= 1; k += 2) {
                     for (int i = 0; i < 4; i++) {
                        double a = Math.PI / 2 * i / 4, b = Math.PI / 2 * (i + 1) / 4;
                        s.limb(v(side * 22, y - 1.6 + Math.sin(a) * 1.5, z + k * (2.1 - Math.cos(a) * 1.5)), v(side * 22, y - 1.6 + Math.sin(b) * 1.5, z + k * (2.1 - Math.cos(b) * 1.5)), .13, GILT);
                     }
                     s.box(side * 22 - .1, y - .5, z + k * 1.2 - .3, side * 22 + .1, y - .2, z + k * 1.2 + .3, GILT);
                  }
                  s.box(side * 22 - .62, y - 1.75, z - .62, side * 22 + .62, y - 1.55, z + .62, GILT);
                  s.box(side * 22 - .62, y - 6.3, z - .62, side * 22 + .62, y - 6.1, z + .62, GILT);
               }
            }
            for (double y : new double[] {6.4, 13.4}) {
               bulb(s, side * 22.75, y, z, .13);
            }
         }
         // the hull's line of gold, down to the bow
         for (int z = -60; z < 29; z += 2) {
            double a = GateB7Place.hull(z) + .28, b = GateB7Place.hull(Math.min(29, z + 2)) + .28;
            s.limb(v(side * a, -1.55, z), v(side * b, -1.55, z + 2), .16, GILT);
         }
      }
      for (int x = -21; x <= 21; x++) {
         for (double y : new double[] {6.4, 13.4}) {
            bulb(s, x, y, 28.75, .13);
         }
         if (Math.floorMod(x, 7) == 0) {
            for (int k = -1; k <= 1; k += 2) {
               for (double y : new double[] {6.5, 13.5}) {
                  for (int i = 0; i < 4; i++) {
                     double a = Math.PI / 2 * i / 4, b = Math.PI / 2 * (i + 1) / 4;
                     s.limb(v(x + k * (2.1 - Math.cos(a) * 1.5), y - 1.6 + Math.sin(a) * 1.5, 28), v(x + k * (2.1 - Math.cos(b) * 1.5), y - 1.6 + Math.sin(b) * 1.5, 28), .13, GILT);
                  }
               }
            }
         }
      }
      for (double y : new double[] {7.5, 14.5}) {
         s.box(-22.5, y - .3, 28.52, 22.5, y - .16, 28.72, GILT);
         s.box(-22.5, y - 1.02, 28.52, 22.5, y - .92, 28.72, GILT);
      }
      s.box(-22.8, -1.64, 29.5, 22.8, -1.46, 29.68, GILT);
      // rows of bulbs on the third storey's edge
      for (int x = -10; x <= 10; x += 2) {
         bulb(s, x, 19.8, 13.4, .14);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -15; z <= 12; z += 3) {
            bulb(s, side * 11.4, 19.8, z, .14);
         }
      }
   }

   /** On the roof's edge over the stern: a wheel between four cards, and bulbs that run round. */
   private static void sign(SculptProps s) {
      double z = 25, up = 7.6;
      s.box(-10.6, 16 + up, z - .4, 10.6, 23.4 + up, z + .2, BLACK);
      s.box(-10.9, 15.7 + up, z - .5, 10.9, 16.1 + up, z + .4, GILT);
      s.box(-10.9, 23.3 + up, z - .5, 10.9, 23.7 + up, z + .4, GILT);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 10.7 - .25, 15.7 + up, z - .5, side * 10.7 + .25, 23.7 + up, z + .4, GILT);
         s.limb(v(side * 8, 14.8, z - 6), v(side * 8, 20.4 + up, z - .4), .4, IRON);
         s.limb(v(side * 8, 14.8, z - .2), v(side * 8, 16 + up, z - .2), .6, IRON);
      }
      for (int i = 0; i < 56; i++) {
         double q = i * 1.0, x = q < 20 ? -10 + q : q < 28 ? 10 : q < 48 ? 10 - (q - 28) : -10, y = q < 20 ? 23 : q < 28 ? 23 - (q - 20) * .8 : q < 48 ? 16.6 : 16.6 + (q - 48) * .8;
         y += up;
         s.bone("s" + i % 3, "root", v(0, 0, 0));
         s.box(x - .2, y - .2, z + .2, x + .2, y + .2, z + .6, BULB);
      }
      s.bone("signwheel", "root", v(0, (19.8 + up), z + .3));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * .8, (19.8 + up) + q * .8, z + .35), v(c * 2.4, (19.8 + up) + q * 2.4, z + .35), v(-q, c, 0), 1.0, .2, i % 2 == 0 ? HOT : INK);
      }
      s.disc(v(0, (19.8 + up), z + .45), v(0, 0, 1), .7, .3, 6, GILT);
      s.bone("signlit", "root", v(0, 0, 0));
      s.ring(v(0, (19.8 + up), z + .45), v(0, 0, 1), 2.6, .22, .2, 24, WARM, 0);
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 2; k++) {
            double x = side * (4.6 + k * 2.7), lean = side * (.3 + k * .3);
            s.bar(v(x - lean, 18 + up, z + .3), v(x + lean, 21.6 + up, z + .3), v(1, 0, 0), 2.2, .14, k == 0 ? CARD : WARM);
            s.bar(v(x - lean * .3, 19.2 + up, z + .42), v(x + lean * .3, 20.4 + up, z + .42), v(1, 0, 0), .9, .12, k == 0 ? RED : INK);
         }
      }
      root(s);
   }

   private static void chimneys(SculptProps s) {
      for (int side = -1; side <= 1; side += 2) {
         double x = side * 13, z = -4;
         for (double y : new double[] {21.5, 28.5}) {
            s.ring(v(x, y, z), v(0, 1, 0), 2.62, .3, .5, 18, GILT, 0);
         }
         s.ring(v(x, 35.9, z), v(0, 1, 0), 2.9, .5, .7, 18, GILT, 0);
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * i / 6;
            s.shard(v(x + 2.9 * Math.cos(a), 35.9, z + 2.9 * Math.sin(a)), v(x + 3.9 * Math.cos(a), 39.6, z + 3.9 * Math.sin(a)), .8, GILT);
         }
         for (int i = 0; i < 5; i++) {
            s.bone((side < 0 ? "pl" : "pr") + i, "root", v(x, 37, z));
            for (int k = 0; k < 5; k++) {
               double h = 1.3 + Sculpt.hash(i, k, 5) * .8, dx = (Sculpt.hash(i, k, 6) - .5) * 2.4, dy = (Sculpt.hash(i, k, 7) - .5) * 1.6, dz = (Sculpt.hash(i, k, 8) - .5) * 2.4;
               s.box(x + dx - h, 37 + dy - h * .7, z + dz - h, x + dx + h, 37 + dy + h * .7, z + dz + h, SMOKE);
            }
         }
         root(s);
         s.tube(v(x, 30, z), v(0, 24.8, -9), 1.2, .14, IRON);
      }
      s.limb(v(-10.7, 32, -4), v(10.7, 32, -4), .3, GILT);
      s.disc(v(0, 32, -4), v(0, 0, 1), 1.4, .3, 8, GILT);
      s.disc(v(0, 32, -3.8), v(0, 0, 1), 1, .3, 6, RED);
   }

   private static void bottles(SculptProps s, int side) {
      for (int z = 0; z < 24; z++) {
         for (double y : new double[] {2, 4}) {
            double at = 7.8 + z * .5, h = .5 + Sculpt.hash(z, (int)y, 3) * .5, x = side * 15.8;
            Mat m = switch ((int)(Sculpt.hash(z, (int)y, 4) * 4)) {
               case 0 -> BOTTLE;
               case 1 -> AMBER;
               case 2 -> ROSE;
               default -> INK;
            };
            s.box(x - .15, y, at - .15, x + .15, y + h, at + .15, m);
            s.box(x - .06, y + h, at - .06, x + .06, y + h + .26, at + .06, z % 3 == 0 ? GILT : m);
         }
      }
      for (int i = 0; i < 9; i++) {
         double z = 8.6 + i * 1.25, x = side * (12.1 + (Sculpt.hash(i, 1, 9) - .5) * .4);
         s.box(x - .09, 1.5, z - .09, x + .09, 1.56, z + .09, IVORY);
         s.box(x - .02, 1.56, z - .02, x + .02, 1.76, z + .02, IVORY);
         s.box(x - .1, 1.74, z - .1, x + .1, 1.98, z + .1, i % 2 == 0 ? AMBER : ROSE);
      }
      // a mirror in gilt over the shelves
      s.box(side * 16.42 - .06, 5.0, 9.5, side * 16.42 + .06, 6.8, 17.5, STEEL);
      s.box(side * 16.36 - .1, 4.9, 9.3, side * 16.36 + .1, 5.1, 17.7, GILT);
      s.box(side * 16.36 - .1, 6.7, 9.3, side * 16.36 + .1, 6.9, 17.7, GILT);
   }

   private static void saloon(SculptProps s) {
      for (int a = 0; a < 2; a++) {
         s.bone("a" + a, "root", v(0, 0, 0));
         bottles(s, a == 0 ? 1 : -1);
      }
      root(s);
      for (int side = -1; side <= 1; side += 2) {
         for (int z : new int[] {7, 14, 21}) {
            for (double y : new double[] {5.4, 12.4}) {
               s.box(side * 13 - .66, y, z - .66, side * 13 + .66, y + .18, z + .66, GILT);
               s.box(side * 13 - .58, y + .3, z - .58, side * 13 + .58, y + .42, z + .58, GILT);
            }
            s.box(side * 13 - .6, .5, z - .6, side * 13 + .6, .66, z + .6, GILT);
         }
         s.box(side * 12.42 - .06, 7.1, 6.5, side * 12.42 + .06, 7.2, 21.5, GILT);
         // pictures on the balcony's wall, all of the same landing
         for (int i = 0; i < 3; i++) {
            double z = 5.0 + i * 5, x = side * 16.44;
            s.box(x - .08, 9.6, z - .95, x + .08, 11.4, z + .95, GILT);
            s.box(x - .12, 9.8, z - .76, x + .12, 11.2, z + .76, NIGHT);
            s.box(x - .15, 10.0, z - .7, x + .15, 10.2, z + .7, HILL);
            for (int k = 0; k < 5; k++) {
               s.box(x - .17, 10.3 + k % 2 * .16, z - .5 + k * .24, x + .17, 10.4 + k % 2 * .16, z - .42 + k * .24, LAMP);
            }
         }
      }
      s.box(-13, 7.1, 6.52, 13, 7.2, 6.64, GILT);
      // over the door under the balcony, a hand of cards
      for (int i = 0; i < 5; i++) {
         double t = Math.toRadians((i - 2) * 17), z = 2.62 + i * .05;
         card(s, v(Math.sin(t) * .7, 11.4 + Math.cos(t) * .7, z + 4), v(Math.sin(t) * 2.4, 11.4 + Math.cos(t) * 2.4, z + 4), v(0, 0, 1), 1.0, .06, i % 2 == 0 ? RED : INK);
      }
      // small lamps on the arcade's and the cabinets' posts
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -14; z <= -3; z += 11) {
            bulb(s, side * 4, 4.6, z + .75, .16);
            s.box(side * 4 - .2, 4.2, z + .5, side * 4 + .2, 4.4, z + .9, GILT);
         }
         // screens of the machines run on: a line of light over each row
         s.box(side * 7.5 - .1, 5.9, -14.6, side * 7.5 + .1, 6.05, -3.4, GILT);
         for (int i = 0; i < 8; i++) {
            bulb(s, side * 7.5, 5.8, -14 + i * 1.5, .13);
         }
      }
   }

   /** The table that is the hall's floor: gilt between the fields, the rail the ball runs on, and what hangs over it. */
   private static void table12(SculptProps s) {
      double cz = GateB7Place.CZ;
      for (int i = 0; i < 12; i++) {
         double a = Math.toRadians(i * 30), c = Math.sin(a), q = -Math.cos(a);
         // the felt is cut straight on both sides of the line, where blocks can only make steps
         for (int k = -1; k <= 1; k += 2) {
            double ox = -q * k * .46, oz = c * k * .46;
            s.bar(v(c * 3 + ox, .012, cz + q * 3 + oz), v(c * 13.3 + ox, .012, cz + q * 13.3 + oz), v(q, 0, -c), .92, .024, (i % 2 == 0) == (k > 0) ? FELTR : FELTB);
         }
         s.bar(v(c * 3, .03, cz + q * 3), v(c * 13.4, .03, cz + q * 13.4), v(q, 0, -c), .14, .06, GILT);
         double m = Math.toRadians(i * 30 + 15), mc = Math.sin(m), mq = -Math.cos(m);
         for (int k = 0; k < 7; k++) {
            double r = 6.1 + k * 1.1, half = r * Math.tan(Math.toRadians(15)) - .7;
            s.bar(v(mc * r - mq * half, .008, cz + mq * r + mc * half), v(mc * r + mq * half, .008, cz + mq * r - mc * half), v(mc, 0, mq), 1.12, .016, i % 2 == 0 ? FELTR : FELTB);
         }
         s.bar(v(mc * 3, .006, cz + mq * 3), v(mc * 5.7, .006, cz + mq * 5.7), v(mq, 0, -mc), 1.5, .012, i % 2 == 0 ? FELTR : FELTB);
         s.disc(v(mc * 11.6, .03, cz + mq * 11.6), v(0, 1, 0), .62, .06, 6, i % 2 == 0 ? CARD : GILT);
         s.disc(v(mc * 11.6, .05, cz + mq * 11.6), v(0, 1, 0), .4, .06, 5, i % 2 == 0 ? RED : INK);
         // panels: a gilt arch round each window, a lamp on each rib
         double r = 16.86;
         for (int side = -1; side <= 1; side += 2) {
            double w = Math.toRadians(i * 30 + side * 7.5), wc = Math.sin(w), wq = -Math.cos(w);
            for (int k = 0; k < 2; k++) {
               double h = k == 0 ? 1.9 : 10.9;
               s.bar(v(wc * r - wq * 1.6, h, cz + wq * r + wc * 1.6), v(wc * r + wq * 1.6, h, cz + wq * r - wc * 1.6), v(0, 1, 0), .16, .2, GILT);
            }
            for (int k = -1; k <= 1; k += 2) {
               s.limb(v(wc * r - wq * 1.6 * k, 1.9, cz + wq * r + wc * 1.6 * k), v(wc * r - wq * 1.6 * k, 10.9, cz + wq * r - -wc * 1.6 * k), .13, GILT);
            }
         }
         double b = 16.3;
         s.limb(v(c * 16.9, 7.4, cz + q * 16.9), v(c * b, 7.0, cz + q * b), .16, GILT);
         s.disc(v(c * b, 7.1, cz + q * b), v(0, 1, 0), .34, .12, 5, GILT);
         bulb(s, c * b, 7.5, cz + q * b, .26);
         // the dome's ribs, from inside
         for (int k = 0; k < 6; k++) {
            double y0 = 14 + k * 1.3, y1 = y0 + 1.3, r0 = 17.0 * Math.sqrt(Math.max(0, 1 - Math.pow((y0 - 14) / 8.4, 2))), r1 = 17.0 * Math.sqrt(Math.max(0, 1 - Math.pow((y1 - 14) / 8.4, 2)));
            s.limb(v(c * r0, y0, cz + q * r0), v(c * r1, y1, cz + q * r1), .2, GILT);
         }
      }
      s.ring(v(0, .03, cz), v(0, 1, 0), 3, .2, .06, 28, GILT, 0);
      s.ring(v(0, .04, cz), v(0, 1, 0), 13.4, .2, .08, 60, GILT, 0);
      s.ring(v(0, .1, cz), v(0, 1, 0), 15.05, .22, .24, 64, WOOD, 0);
      s.ring(v(0, .12, cz), v(0, 1, 0), 15.45, .14, .3, 64, GILT, 0);
      s.ring(v(0, 13.6, cz), v(0, 1, 0), 16.8, .3, .4, 60, GILT, 0);
      // the hub: a star of eight
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * i / 4;
         s.bar(v(Math.cos(a) * .4, .04, cz + Math.sin(a) * .4), v(Math.cos(a) * 2.6, .04, cz + Math.sin(a) * 2.6), v(-Math.sin(a), 0, Math.cos(a)), i % 2 == 0 ? .3 : .16, .06, GILT);
      }
      s.disc(v(0, .05, cz), v(0, 1, 0), .6, .08, 6, GILT);
      // the great lamp: three crowns of bulbs
      s.limb(v(0, 22, cz), v(0, 14, cz), .2, GILT);
      for (int k = 0; k < 3; k++) {
         double r = 4.4 - k * 1.3, y = 12.6 + k * 1.5;
         int n = 20 - k * 5;
         s.ring(v(0, y, cz), v(0, 1, 0), r, .2, .3, n, GILT, 0);
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            bulb(s, Math.cos(a) * r, y + .4, cz + Math.sin(a) * r, .15);
         }
         for (int i = 0; i < 4; i++) {
            double a = Math.PI / 2 * i + k * .5;
            s.limb(v(Math.cos(a) * r, y, cz + Math.sin(a) * r), v(0, y + 2.4, cz), .09, GILT);
         }
      }
   }

   private static void paddle(SculptProps s) {
      double r = GateB7Place.WHEEL;
      s.bone("wheel", "root", v(0, 0, 0));
      s.limb(v(-12.6, 0, 0), v(12.6, 0, 0), .8, IRON);
      for (int h = -2; h <= 2; h++) {
         double x = h * 5;
         s.ring(v(x, 0, 0), v(1, 0, 0), r - .7, .42, .44, 28, WHEELR, 0);
         s.ring(v(x, 0, 0), v(1, 0, 0), r * .55, .3, .34, 20, WHEELR, 0);
         s.disc(v(x, 0, 0), v(1, 0, 0), 1.1, .7, 7, GILT);
         for (int i = 0; i < 16; i++) {
            double a = Math.PI * i / 8;
            s.limb(v(x, 0, 0), v(x, Math.cos(a) * r, Math.sin(a) * r), .3, WHEELR);
         }
      }
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * i / 8, c = Math.cos(a), q = Math.sin(a);
         for (int k = 0; k < 4; k++) {
            s.bar(v(-11 + k * 5.5, c * r, q * r), v(-11 + (k + 1) * 5.5, c * r, q * r), v(0, c, q), 1.6, .24, (i + k) % 2 == 0 ? WHEELR : WHEELD);
         }
         s.bar(v(-11, c * (r - .9), q * (r - .9)), v(11, c * (r - .9), q * (r - .9)), v(0, c, q), .16, .3, GILT);
      }
   }

   /** The banks: twelve pieces of 25 blocks that go by for ever, and the one landing that at last comes alongside. */
   private static void shore(SculptProps s) {
      for (int i = 0; i < 12; i++) {
         s.bone("s" + i, "root", v(0, 0, 0));
         for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 6; k++) {
               double x = side * (78 + 34 * Sculpt.hash(i, k, side + 1)), z = -12.5 + 25 * Sculpt.hash(i, k, side + 3), h = 3 + 9 * Sculpt.hash(i, k, side + 5), w = 7 + 7 * Sculpt.hash(i, k, side + 7);
               s.part(x - w, -5.5, z - w, x + w, -5.5 + h * .6, z + w, HILL);
               s.part(x - w * .6, -5.5, z - w * .7, x + w * .6, -5.5 + h, z + w * .7, HILL);
            }
            for (int k = 0; k < 4; k++) {
               // poplars
               double x = side * (71 + 14 * Sculpt.hash(i, k, side + 9)), z = -12.5 + 25 * Sculpt.hash(i, k, side + 11), h = 7 + 7 * Sculpt.hash(i, k, side + 13);
               s.limb(v(x, -5.5, z), v(x, 0, z), .5, TREE);
               s.shard(v(x, -2.5, z), v(x, h, z), 2.4, TREE);
               s.shard(v(x + .4, -1.5, z + .5), v(x + .3, h - 1.6, z + .2), 2.6, TREE);
            }
            if (i == 0 && side < 0) {
               landing(s, -66, 1);
            }
            if (i == 4 && side > 0) {
               // a church: one window lit
               s.part(76, -5, -4, 86, 3, 4, STONE);
               s.part(74, -5, -2.5, 78, 10, 2.5, STONE);
               s.shard(v(76, 9, 0), v(76, 20, 0), 4.4, TREE);
               s.part(73.9, 5, -.5, 74.1, 7, .5, LITW);
            }
            if (i == 8 && side < 0) {
               // a mill that does not turn
               s.shard(v(-80, -5, 0), v(-80, 20, 0), 8, STONE);
               for (int k = 0; k < 4; k++) {
                  double a = Math.PI / 2 * k + .4;
                  s.bar(v(-75, 9, 0), v(-75, 9 + Math.cos(a) * 9, Math.sin(a) * 9), v(0, -Math.sin(a), Math.cos(a)), 1.4, .2, STONE);
               }
               s.part(-76.4, 0, -.4, -76, 1.2, .4, LITW);
            }
         }
      }
      s.bone("pier", "root", v(0, 0, 0));
      landing(s, 0, -1);
      for (int k = 0; k < 14; k++) {
         double x = 24 + 26 * Sculpt.hash(k, 1, 21), z = -44 + 88 * Sculpt.hash(k, 2, 21), w = 7 + 5 * Sculpt.hash(k, 3, 21);
         s.part(x - w, -5.5, z - w, x + w, -3.5 + 4 * Sculpt.hash(k, 4, 21), z + w, HILL);
      }
      for (int k = 0; k < 9; k++) {
         double x = 26 + 20 * Sculpt.hash(k, 5, 21), z = -40 + 80 * Sculpt.hash(k, 6, 21), h = 9 + 5 * Sculpt.hash(k, 7, 21);
         s.shard(v(x, -3, z), v(x, h, z), 2.6, TREE);
      }
      root(s);
   }

   /** Five lamps, a few planks on posts, and a hut. It goes from {@code x} away from the boat; {@code to} -1 is toward +x. */
   private static void landing(SculptProps s, double x, int to) {
      int d = -to;
      s.part(Math.min(x, x + d * 16), -1.3, -4, Math.max(x, x + d * 16), -1.0, 4, DECK);
      for (int i = 0; i < 5; i++) {
         double px = x + d * (1 + i * 3.4), pz = i % 2 == 0 ? -3.6 : 3.6;
         s.limb(v(px, -5.5, pz), v(px, 2.2, pz), .34, WHEELD);
         s.box(px - .3, 2.2, pz - .3, px + .3, 3, pz + .3, BULB);
         s.box(px - .42, 3, pz - .42, px + .42, 3.16, pz + .42, IRON);
      }
      double h = x + d * 18.5;
      s.part(h - 2.5, -1.2, -3, h + 2.5, 2.4, 3, DECK);
      s.part(h - 3, 2.4, -3.6, h + 3, 2.9, 3.6, TREE);
      s.part(h - d * 2.6 - .06, -.2, -.9, h - d * 2.6 + .06, 1.4, .9, LITW);
   }

   // ---------------------------------------------------------------- what is played on

   private static void machine(SculptProps s) {
      s.box(-.48, 0, -.48, .48, 1.0, .4, WOOD);
      s.box(-.42, 1.0, -.48, .42, 1.86, .26, WINE);
      s.box(-.46, .92, -.48, .46, 1.02, .46, GILT);
      s.box(-.36, 1.12, .24, .36, 1.62, .3, INK);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * .4 - .04, 1.02, .24, k * .4 + .04, 1.74, .34, GILT);
         s.box(k * .125 - .02, 1.12, .28, k * .125 + .02, 1.62, .36, GILT);
      }
      s.box(-.42, 1.64, .24, .42, 1.72, .36, GILT);
      s.box(-.26, .3, .38, .26, .62, .44, INK);
      s.box(-.3, .24, .38, .3, .32, .54, GILT);
      s.disc(v(0, 1.86, -.1), v(0, 0, 1), .4, .36, 7, WINE);
      s.disc(v(0, 1.9, .1), v(0, 0, 1), .24, .06, 6, GILT);
      s.bone("lamp", "root", v(0, 0, 0));
      s.box(-.09, 2.24, -.18, .09, 2.42, 0, HOT);
      for (int i = 0; i < 4; i++) {
         s.box(-.33 + i * .2, 1.77, .26, -.27 + i * .2, 1.83, .33, LAMP);
      }
      for (int r = 0; r < 3; r++) {
         s.bone("r" + r, "root", v((r - 1) * .245, 1.37, .16));
         for (int f = 0; f < 6; f++) {
            double a = Math.PI * f / 3, c = Math.cos(a), q = Math.sin(a), x = (r - 1) * .245;
            s.bar(v(x, 1.37 + q * .17 - c * .1, .16 + c * .17 + q * .1), v(x, 1.37 + q * .17 + c * .1, .16 + c * .17 - q * .1), v(1, 0, 0), .2, .03, f % 3 == 0 ? RED : f % 3 == 1 ? CARD : GILT);
         }
      }
      s.bone("lever", "root", v(.5, .9, 0));
      s.limb(v(.52, .9, 0), v(.6, 1.5, .02), .06, STEEL);
      s.box(.52, 1.46, -.08, .68, 1.62, .1, RED);
   }

   private static void table(SculptProps s) {
      s.disc(v(0, .06, 0), v(0, 1, 0), .8, .12, 7, WOOD);
      s.limb(v(0, .1, 0), v(0, .84, 0), .4, WOOD);
      s.ring(v(0, .4, 0), v(0, 1, 0), .3, .1, .14, 8, GILT, 0);
      s.disc(v(0, .92, 0), v(0, 1, 0), 1.44, .16, 12, WOOD);
      s.disc(v(0, 1.0, 0), v(0, 1, 0), 1.3, .06, 11, FELT);
      s.ring(v(0, 1.0, 0), v(0, 1, 0), 1.44, .1, .12, 26, GILT, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i + .4, x = Math.cos(a) * .92, z = Math.sin(a) * .92;
         for (int k = 0; k < 2; k++) {
            double b = a + 1.5 + k * .3;
            s.bar(v(x + k * .1, 1.045 + k * .01, z), v(x + k * .1 + Math.cos(b) * .34, 1.045 + k * .01, z + Math.sin(b) * .34), v(-Math.sin(b), 0, Math.cos(b)), .24, .02, CARD);
         }
         int n = 1 + (int)(Sculpt.hash(i, 3, 5) * 4);
         for (int k = 0; k < n; k++) {
            s.disc(v(Math.cos(a + .5) * .7, 1.06 + k * .06, Math.sin(a + .5) * .7), v(0, 1, 0), .13, .055, 5, k % 2 == 0 ? RED : INK);
         }
         // a stool for each
         double sx = Math.cos(a) * 1.95, sz = Math.sin(a) * 1.95;
         s.limb(v(sx, 0, sz), v(sx, .56, sz), .1, GILT);
         s.disc(v(sx, .6, sz), v(0, 1, 0), .32, .12, 6, WINE);
         s.disc(v(sx, .04, sz), v(0, 1, 0), .26, .07, 5, IRON);
      }
      s.limb(v(0, 1, 0), v(0, 1.5, 0), .08, GILT);
      s.bone("lamp", "root", v(0, 0, 0));
      s.box(-.1, 1.46, -.1, .1, 1.6, .1, BULB);
      root(s);
      s.disc(v(0, 1.68, 0), v(0, 1, 0), .34, .14, 6, FELT);
      s.disc(v(0, 1.8, 0), v(0, 1, 0), .18, .12, 5, FELT);
   }

   private static void piano(SculptProps s) {
      s.box(-1.45, 0, -1.0, 1.45, .3, .3, WOOD);
      s.box(-1.5, .3, -1.05, 1.5, 1.7, -.3, WOOD);
      s.box(-1.56, 1.7, -1.1, 1.56, 1.84, -.2, INK);
      s.box(-1.5, .82, -.32, 1.5, .96, .36, WOOD);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.4 - .1, 0, .1, k * 1.4 + .1, .84, .34, WOOD);
         s.box(k * 1.44 - .08, .94, -.3, k * 1.44 + .08, 1.1, .36, WOOD);
         s.limb(v(k * 1.0, 1.4, -.28), v(k * 1.0, 1.4, 0), .05, GILT);
         s.box(k * 1.0 - .05, 1.42, -.05, k * 1.0 + .05, 1.62, .05, IVORY);
         s.box(k * 1.0 - .035, 1.62, -.035, k * 1.0 + .035, 1.72, .035, BULB);
      }
      s.box(-.7, 1.2, -.32, .7, 1.66, -.26, GILT);
      s.box(-.4, 1.12, -.26, .4, 1.62, -.22, CARD);
      for (int i = 0; i < 8; i++) {
         s.bone("k" + i, "root", v(0, .96, -.2));
         for (int j = 0; j < 3; j++) {
            double x = -1.32 + (i + j * 8) * .11;
            s.box(x, .96, -.26, x + .1, 1.0, .3, IVORY);
         }
      }
      s.bone("dark", "root", v(0, 0, 0));
      for (int i = 0; i < 23; i++) {
         if (i % 7 != 2 && i % 7 != 6) {
            s.box(-1.25 + i * .11, 1.0, -.26, -1.18 + i * .11, 1.04, .06, INK);
         }
      }
      root(s);
      s.disc(v(0, .6, 1.2), v(0, 1, 0), .36, .14, 6, WINE);
      s.limb(v(0, 0, 1.2), v(0, .56, 1.2), .12, GILT);
   }

   private static void chandelier(SculptProps s) {
      s.limb(v(0, .5, 0), v(0, -1.6, 0), .1, GILT);
      s.disc(v(0, -1.7, 0), v(0, 1, 0), .5, .3, 6, GILT);
      s.disc(v(0, -2.3, 0), v(0, 1, 0), .24, .4, 5, GILT);
      s.ring(v(0, -1.9, 0), v(0, 1, 0), 2.1, .12, .2, 20, GILT, 0);
      s.ring(v(0, -1.3, 0), v(0, 1, 0), 1.2, .1, .16, 14, GILT, 0);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * i / 5, c = Math.cos(a), q = Math.sin(a);
         s.limb(v(c * .4, -1.7, q * .4), v(c * 2.1, -1.9, q * 2.1), .08, GILT);
         s.box(c * 2.1 - .06, -1.8, q * 2.1 - .06, c * 2.1 + .06, -1.5, q * 2.1 + .06, IVORY);
         s.shard(v(c * 2.1, -2.0, q * 2.1), v(c * 2.1, -2.5, q * 2.1), .12, STEEL);
      }
      s.bone("lit", "root", v(0, 0, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * i / 5;
         s.box(Math.cos(a) * 2.1 - .1, -1.5, Math.sin(a) * 2.1 - .1, Math.cos(a) * 2.1 + .1, -1.26, Math.sin(a) * 2.1 + .1, BULB);
         if (i % 2 == 0) {
            s.box(Math.cos(a) * 1.2 - .1, -1.2, Math.sin(a) * 1.2 - .1, Math.cos(a) * 1.2 + .1, -.96, Math.sin(a) * 1.2 + .1, BULB);
         }
      }
   }

   // ---------------------------------------------------------------- the rule and the score

   /** The great card on its foot, nine blocks high: a back, and four signs of which one is there. */
   private static void great(SculptProps s) {
      s.box(-2.4, 0, -.5, 2.4, .5, .5, WOOD);
      s.box(-2.6, .4, -.6, 2.6, .6, .6, GILT);
      s.limb(v(0, .5, 0), v(0, 1.6, 0), .4, GILT);
      s.bone("card", "root", v(0, 6, 0));
      s.box(-3.3, 1.5, -.16, 3.3, 10.5, .1, GILT);
      s.box(-3.1, 1.7, -.2, 3.1, 10.3, .14, NIGHT);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 9; i++) {
            s.box(k * 2.8 - .1, 2.1 + i * .95, .12, k * 2.8 + .1, 2.3 + i * .95, .24, LAMP);
         }
      }
      for (int i = 0; i < 4; i++) {
         s.bone("s" + i, "card", v(0, 6, 0));
         GateB7Bodies.sign(s, i, 0, 6, .16, 2.2);
         // the same in small, as in the corners of a card
         GateB7Bodies.sign(s, i, -2, 9.3, .16, .42);
         GateB7Bodies.sign(s, i, 2, 2.7, .16, .42);
      }
      s.bone("back", "card", v(0, 6, 0));
      for (int i = 0; i < 5; i++) {
         for (int k = 0; k < 7; k++) {
            if ((i + k) % 2 == 0) {
               double x = -2 + i, y = 2.7 + k * 1.1;
               s.bar(v(x, y - .5, .2), v(x, y + .5, .2), v(1, 0, 0), .14, .1, WINE);
               s.bar(v(x - .5, y, .2), v(x + .5, y, .2), v(0, 1, 0), .14, .1, WINE);
            }
         }
      }
   }

   /** A pile on a stand: h0 to h6 are the house's, y0 to y2 the hunters'. */
   private static void chips(SculptProps s) {
      s.disc(v(0, .2, 0), v(0, 1, 0), 1.3, .4, 9, WOOD);
      s.disc(v(0, .46, 0), v(0, 1, 0), 1.4, .14, 9, GILT);
      for (int i = 0; i < 7; i++) {
         s.bone("h" + i, "root", v(0, .5 + i * .6, 0));
         pile(s, .52 + i * .6, INK, HOT);
      }
      for (int i = 0; i < 3; i++) {
         s.bone("y" + i, "root", v(0, .5 + i * .6, 0));
         pile(s, .52 + i * .6, CARD, VIOLET);
      }
      // whose it is: a roof with a chimney, or a sword
      s.bone("house", "root", v(0, 0, 0));
      s.box(-.42, .06, 1.22, .42, .4, 1.4, LAMP);
      s.bar(v(-.62, .36, 1.32), v(0, .74, 1.32), v(0, 0, 1), .16, .12, LAMP);
      s.bar(v(.62, .36, 1.32), v(0, .74, 1.32), v(0, 0, 1), .16, .12, LAMP);
      s.bone("ours", "root", v(0, 0, 0));
      s.bar(v(-.5, .06, 1.32), v(.5, .62, 1.32), v(0, 0, 1), .16, .14, VIOLET);
      s.bar(v(-.36, .32, 1.34), v(-.1, .06, 1.34), v(0, 0, 1), .16, .12, VIOLET);
   }

   private static void pile(SculptProps s, double y, Mat m, Mat rim) {
      s.disc(v(0, y + .28, 0), v(0, 1, 0), 1.0, .54, 9, m);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * i / 4;
         s.bar(v(Math.cos(a) * .95, y + .04, Math.sin(a) * .95), v(Math.cos(a) * .95, y + .52, Math.sin(a) * .95), v(-Math.sin(a), 0, Math.cos(a)), .26, .2, rim);
      }
   }

   private static void fields(SculptProps s, int colour, Mat m) {
      s.bone("lit", "root", v(0, 0, 0));
      for (int f = colour; f < 12; f += 2) {
         double a = Math.toRadians(f * 30 + 15), c = Math.sin(a), q = -Math.cos(a);
         for (int i = 0; i < 13; i++) {
            double r = 3.25 + i * .8, half = r * Math.tan(Math.toRadians(14.2));
            s.bar(v(c * r - q * half, .05, q * r + c * half), v(c * r + q * half, .05, q * r - c * half), v(c, 0, q), .66, .05, m);
         }
      }
      // what is green is nobody's: it is lit with either
      s.ring(v(0, .06, 0), v(0, 1, 0), 14.2, .5, .06, 48, LITG, 0);
      s.ring(v(0, .06, 0), v(0, 1, 0), 2.2, .3, .06, 20, LITG, 0);
      s.disc(v(0, .06, 0), v(0, 1, 0), 1.2, .06, 6, LITG);
   }

   private static void ball(SculptProps s) {
      s.bone("ball", "root", v(0, 0, 0));
      s.disc(v(0, .55, -15.05), v(0, 1, 0), .5, .36, 6, WHITE);
      s.disc(v(0, .55, -15.05), v(0, 1, 0), .4, .7, 6, WHITE);
      s.disc(v(0, .55, -15.05), v(0, 1, 0), .22, .96, 5, WHITE);
   }

   private static void tower(SculptProps s) {
      for (int i = 0; i < 10; i++) {
         double y = i * .42, dx = (Sculpt.hash(i, 1, 31) - .5) * .16, dz = (Sculpt.hash(i, 2, 31) - .5) * .16;
         s.bone("t" + i, "root", v(0, y, 0));
         s.disc(v(dx, y + .21, dz), v(0, 1, 0), 1.18, .39, 9, i % 4 == 0 ? RED : i % 4 == 1 ? FELT : i % 4 == 2 ? INK : GILT);
         for (int k = 0; k < 8; k++) {
            double a = Math.PI * k / 4 + i;
            s.bar(v(dx + Math.cos(a) * 1.12, y + .02, dz + Math.sin(a) * 1.12), v(dx + Math.cos(a) * 1.12, y + .4, dz + Math.sin(a) * 1.12), v(-Math.sin(a), 0, Math.cos(a)), .3, .22, CARD);
         }
      }
   }

   private static void thrown(SculptProps s) {
      s.bone("card", "root", v(0, 0, 0));
      card(s, v(0, 0, -.5), v(0, 0, .5), v(0, 1, 0), .72, .05, RED);
      s.box(-.4, -.03, -.55, -.35, .03, .55, VIOLET);
      s.box(.35, -.03, -.55, .4, .03, .55, VIOLET);
   }

   /** One of three great cards that stand face down. Its bent corner is a bone of its own. */
   private static void standing(SculptProps s, String name, String corner) {
      s.bone(name, "root", v(0, 0, 0));
      for (int f = -1; f <= 1; f += 2) {
         s.box(-1.2, .15, f * .06 - .04, 1.2, 3.6, f * .06 + .04, WINE);
         for (int i = 0; i < 3; i++) {
            for (int k = 0; k < 5; k++) {
               if ((i + k) % 2 == 0) {
                  s.box(-.8 + i * .6, .6 + k * .56, f * .11 - .02, -.4 + i * .6, 1.0 + k * .56, f * .11 + .02, GILT);
               }
            }
         }
         for (int k = -1; k <= 1; k += 2) {
            s.box(k * 1.12 - .06, .15, f * .11 - .02, k * 1.12 + .06, 3.6, f * .11 + .02, GILT);
            s.box(-1.2, k > 0 ? 3.5 : .15, f * .11 - .02, 1.2, k > 0 ? 3.62 : .27, f * .11 + .02, GILT);
         }
      }
      s.bone(corner, name, v(.7, 3.1, 0));
      s.bar(v(.72, 3.66, .06), v(1.26, 3.12, .06), v(1, 1, 0), .9, .24, CARD);
      s.bar(v(.62, 3.52, .3), v(1.12, 3.02, .3), v(1, 1, 0), .6, .1, WHITE);
   }

   private static void wave(SculptProps s) {
      for (int i = 0; i < GateB7.SEGMENTS; i++) {
         s.bone("w" + i, "root", v(-16.5 + i, 0, 0));
         for (int k = 0; k < 5; k++) {
            double x = -16.5 + i, z = (Sculpt.hash(i, k, 41) - .5) * .7;
            Mat m = switch ((i * 3 + k * 5) % 7 % 4) {
               case 0 -> RED;
               case 1 -> INK;
               case 2 -> GILT;
               default -> FELT;
            };
            s.box(x - .5, k * .56, z - .8 + k * .06, x + .5, k * .56 + .52, z + .8 + k * .1, m);
            s.box(x - .16, k * .56 + .04, z + .74 + k * .1, x + .16, k * .56 + .48, z + .86 + k * .1, CARD);
         }
         s.box(-17 + i, 2.8, -.1, -16 + i, 2.9, .9, VIOLET);
      }
   }

   // ---------------------------------------------------------------- doors, the boat, the till, those who go

   private static void grille(SculptProps s) {
      s.bone("g", "root", v(0, 7, 0));
      for (int i = 0; i <= 8; i++) {
         double x = -2.4 + i * .6;
         s.limb(v(x, 0, 0), v(x, 7, 0), .11, GILT);
         s.shard(v(x, .3, 0), v(x, -.05, 0), .22, GILT);
      }
      for (double y : new double[] {.5, 2.4, 4.6, 6.6}) {
         s.box(-2.5, y - .08, -.12, 2.5, y + .08, .12, GILT);
      }
      for (int i = 0; i < 4; i++) {
         card(s, v(-1.5 + i, 2.9, .1), v(-1.5 + i, 4.1, .1), v(0, 0, 1), .8, .08, i % 2 == 0 ? RED : INK);
      }
   }

   private static void lifeboat(SculptProps s) {
      s.bone("boat", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double z = -2.4 + i * .6, w = 1.05 * Math.sqrt(1 - Math.pow((z + .0) / 2.9, 2));
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * w * .6, .1, z - .32), v(side * w * .6, .1, z + .32), v(1, 0, 0), .5, .12, WHITEW);
            s.bar(v(side * w, .34, z - .32), v(side * w, .34, z + .32), v(0, 1, 0), .5, .1, WHITEW);
            s.bar(v(side * (w + .04), .66, z - .32), v(side * (w + .04), .66, z + .32), v(0, 1, 0), .18, .16, i % 4 == 0 ? GILT : WHEELR);
         }
      }
      for (int k = -1; k <= 1; k += 2) {
         s.box(-.9, .42, k * 1.2 - .16, .9, .5, k * 1.2 + .16, DECK);
         s.limb(v(k * .2 - .1, .56, -2.2), v(k * .5, .62, 1.7), .08, DECK);
         s.box(k * .5 - .12, .56, 1.6, k * .5 + .12, .68, 2.3, DECK);
      }
      // a blanket, a child's shoe box with bread in it, and the lantern
      s.box(-.7, .16, -.9, .5, .3, .3, WOOL);
      s.box(-.6, .3, -.7, .1, .4, .1, WOOL);
      s.box(.1, .5, -1.5, .7, .74, -1.05, WINE);
      s.box(.18, .66, -1.42, .62, .82, -1.13, BREAD);
      s.box(-.16, .5, 1.06, .16, .56, 1.36, IRON);
      s.box(-.18, .86, 1.04, .18, .94, 1.38, IRON);
      s.box(-.1, .56, 1.12, .1, .86, 1.32, STEEL);
      s.bone("lit", "boat", v(0, 0, 0));
      s.box(-.13, .57, 1.09, .13, .85, 1.35, BULB);
      s.bone("ropes", "root", v(0, 4, 0));
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(0, .7, k * 2.1), v(0, 4, k * 2.1), .07, ROPE);
      }
      root(s);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(-2.4, .4, k * 2.1), v(-2.2, 3.4, k * 2.1), .18, IRON);
         s.limb(v(-2.2, 3.4, k * 2.1), v(-1.2, 4.2, k * 2.1), .18, IRON);
         s.limb(v(-1.2, 4.2, k * 2.1), v(0, 4, k * 2.1), .18, IRON);
      }
   }

   /** What the guests put in: twenty stacks round a brass till. */
   private static void till(SculptProps s) {
      s.box(-.8, 0, -.7, .8, .5, .7, WOOD);
      s.box(-.7, .5, -.6, .7, 1.2, .5, GILT);
      s.bar(v(0, 1.0, .5), v(0, 1.6, -.2), v(1, 0, 0), 1.3, .24, GILT);
      s.box(-.6, 1.6, -.5, .6, 2.1, -.1, WOOD);
      s.box(-.5, 1.7, -.12, .5, 2.0, -.04, LAMP);
      s.box(-.72, .14, .66, .72, .4, .76, GILT);
      s.limb(v(.8, .9, 0), v(1.06, .9, 0), .08, STEEL);
      s.limb(v(1.06, .9, 0), v(1.06, 1.3, .1), .08, STEEL);
      s.box(.96, 1.26, 0, 1.16, 1.42, .2, RED);
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * 2 * i / 20, r = 1.5 + i % 2 * .34;
         int n = 2 + (int)(Sculpt.hash(i, 1, 51) * 4);
         s.bone("c" + i, "root", v(0, 0, 0));
         for (int k = 0; k < n; k++) {
            s.disc(v(Math.cos(a) * r, .06 + k * .11, Math.sin(a) * r), v(0, 1, 0), .22, .1, 5, k % 3 == 0 ? GILT : k % 3 == 1 ? RED : FELT);
         }
      }
   }

   /** The guests go ashore: only their lights are seen. Each is a bone, at the hall's side door. */
   private static void leaving(SculptProps s) {
      for (int i = 0; i < 12; i++) {
         s.bone("g" + i, "root", v(0, 0, 0));
         s.box(-.12, .8, -.12, .12, 1.06, .12, BULB);
         s.box(-.15, 1.06, -.15, .15, 1.12, .15, IRON);
         s.box(-.15, .74, -.15, .15, .8, .15, IRON);
      }
      s.bone("plank", "root", v(0, 0, 0));
      s.box(18, -.35, -1.2, 27, -.15, 1.2, DECK);
   }
}
