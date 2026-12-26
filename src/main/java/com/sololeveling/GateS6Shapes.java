package com.sololeveling;

import static com.sololeveling.GateS6Bodies.*;

import java.util.ArrayList;
import java.util.List;

/** Everything carved in gate s6 that is not a figure: 999 swords, eleven of them for giants, grass that a dead wind holds, branches, and what the fight needs. */
final class GateS6Shapes {
   static final double THOLE = 1.0, NOVICE = .76, MAGPIE = .73, LENDER = .79, ANSWERER = .8, SUNDERER = 1.12, QUICK = .95;
   /** Rings in which the hill's swords sink at the end: one to so many blocks from the middle. */
   static final int RINGS = 12;
   static final double RING = 7.5;
   private static final Sculpt.Mat DRY = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0xc2ab7a, 0xb39c6c, 0xd0ba8a), PLUME = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xe8dcb8, 0xdccda4, 0xf3e9cc), BARK = Sculpt.mat(Sculpt.STAINED, 0, .1, 0xd6d2c6, 0xc6c2b6, 0xe2dfd4),
      FLAME = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xffd890), WAX = cloth(0xe6dcc2, 0xd8ceb4, 0xf0e8d2), STONE = Sculpt.mat(Sculpt.TILE, 0, .2, 0xb4ad9e, 0xa69f90, 0xc0baac), WOOD = Sculpt.mat(Sculpt.PLANK, 0, .1, 0x9c7a4c, 0x8c6c42, 0xac8856),
      ECHO = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xffd8d0), CRIMSON = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xff2a3c);

   private GateS6Shapes() {
   }

   private static Sculpt.Mat cloth(int... hex) {
      return Sculpt.mat(Sculpt.CLOTH, 0, .08, hex);
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "novice" -> novice(s, NOVICE);
         case "magpie" -> magpie(s, MAGPIE);
         case "lender" -> lender(s, LENDER);
         case "answerer" -> answerer(s, ANSWERER);
         case "sunderer" -> sunderer(s, SUNDERER);
         case "quick" -> quick(s, QUICK);
         case "thole", "vigil" -> thole(s, THOLE);
         case "hall" -> hall(s);
         case "near" -> near(s);
         case "giants" -> giants(s);
         case "stand_long" -> stand(s, 0);
         case "stand_twin" -> stand(s, 1);
         case "stand_great" -> stand(s, 2);
         case "stand_needle" -> stand(s, 3);
         case "flung" -> flung(s);
         case "pale" -> pale(s);
         case "hedge" -> hedge(s);
         case "company" -> company(s);
         case "own" -> {
            s.at(0, 0, 0, 0, 1);
            s.bone("sword", "root", v(0, 0, 0));
            ownDown(s);
         }
         case "candles" -> candles(s);
         case "first" -> first(s);
         default -> throw new IllegalArgumentException("Gate s6 has no " + name);
      }
   }

   // ---------------------------------------------------------------- swords in the ground

   /** Where a point of a thing lies in the world, when the thing leans: its foot, its three axes, its size in blocks a unit. */
   private record Place(double x, double y, double z, double[] e, double[] up, double[] f, double unit) {
      static Place of(double x, double y, double z, double turn, double leanX, double leanZ, double size) {
         double[] up = Sculpt.norm(v(leanX, 1, leanZ));
         double a = Math.toRadians(turn);
         double[] side = v(Math.cos(a), 0, -Math.sin(a));
         double p = Sculpt.dot(side, up);
         double[] e = Sculpt.norm(v(side[0] - up[0] * p, side[1] - up[1] * p, side[2] - up[2] * p));
         return new Place(x, y, z, e, up, Sculpt.cross(e, up), size / 16);
      }

      double[] at(double a, double b, double c) {
         return v(this.x + (this.e[0] * a + this.up[0] * b + this.f[0] * c) * this.unit, this.y + (this.e[1] * a + this.up[1] * b + this.f[1] * c) * this.unit, this.z + (this.e[2] * a + this.up[2] * b + this.f[2] * c) * this.unit);
      }

      void bar(Sculpt s, double[] a, double[] b, double wide, double thick, boolean flat, Sculpt.Mat m) {
         s.bar(this.at(a[0], a[1], a[2]), this.at(b[0], b[1], b[2]), flat ? this.f : this.e, wide * this.unit, thick * this.unit, m);
      }
   }

   /**
    * One planted sword, its point in the ground: seven kinds, long, great, curved, needle, short, broad, broken. Its knot
    * stands out to the east, in a wind that has stopped. {@code near}: with everything on it.
    */
   private static void planted(Sculpt s, Place p, int kind, int knot, int seed, boolean near) {
      Sculpt.Mat steel = kind == 6 || seed % 5 == 0 ? RUST : seed % 3 == 0 ? DARK : PALE, metal = seed % 2 == 0 ? BRASS : DARK;
      double l = new double[] {20, 32, 19, 24, 13, 17, 9}[kind], w = new double[] {2, 3.4, 2, 1, 2.8, 3, 2.4}[kind], g = new double[] {4, 6.4, 2.6, 2.4, 3, 3.4, 4}[kind], h = new double[] {5, 9, 5.4, 4.6, 4, 4.6, 5}[kind];
      if (kind == 2) {
         p.bar(s, v(1.4, -4, 0), v(.4, l * .5, 0), w, .8, false, steel);
         p.bar(s, v(.4, l * .48, 0), v(0, l, 0), w, .8, false, steel);
      } else {
         p.bar(s, v(0, -4, 0), v(0, l, 0), w, .8, false, steel);
         if (near && w > 1.6) {
            p.bar(s, v(0, -4, 0), v(0, l - 1, 0), w * .3, 1.15, false, DARK);
         }
      }
      p.bar(s, v(-g, l + (kind == 5 ? .8 : 0), 0), v(g, l, 0), 1.3, 1.2, true, metal);
      if (near && kind == 3) {
         p.bar(s, v(1.8, l, 0), v(1.2, l + 4, 0), .6, .6, false, BRASS);
         p.bar(s, v(-1.6, l + .4, 0), v(1.6, l + .4, 0), 3.4, 1, true, BRASS);
      }
      p.bar(s, v(0, l, 0), v(0, l + h, 0), 1.2, 1.2, false, GRIP);
      p.bar(s, v(-1.1, l + h + .7, 0), v(1.1, l + h + .7, 0), 1.3, 2, true, metal);
      if (near) {
         p.bar(s, v(0, l + h - .4, 0), v(0, l + h + 1.8, 0), 1.3, 1.4, false, metal);
      }
      // the knot blows east, however the blade is turned
      double[] a = p.at(0, l + h - .6, 0);
      double u = p.unit;
      for (int i = 0; i < (near ? 3 : 2); i++) {
         double[] b = v(a[0] + (3.4 + h(seed, i, 3)) * u * (near ? 1 : 1.4), a[1] + (i == 0 ? .5 : -.9 - .8 * h(seed, i, 4)) * u, a[2] + (h(seed, i, 5) - .5) * 1.6 * u);
         s.bar(a, b, Y, (1.6 - .25 * i) * u, .3 * u, KNOT[knot]);
         a = Sculpt.mix(a, b, .94);
      }
   }

   private static Place place(double[] w) {
      return Place.of(w[0], w[1], w[2], w[3], w[6], w[7], w[8]);
   }

   static int ring(double x, double z) {
      return Math.min(RINGS - 1, Math.max(0, (int)((Math.hypot(x, z) - 20) / (RING * .78))));
   }

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      // the slot in the empty place
      s.disc(v(0, .53, GateS6Hill.EMPTY_Z), Y, 1.02, .12, 6, STONE);
      s.box(-.34, .5, GateS6Hill.EMPTY_Z - .12, .34, .61, GateS6Hill.EMPTY_Z + .12, VOID);
      double[][] swords = GateS6Hill.swords();
      for (int i = GateS6Hill.NEAR; i < swords.length; i++) {
         double[] w = swords[i];
         s.bone("ring" + ring(w[0], w[2]), "root", v(0, 0, 0));
         planted(s, place(w), (int)w[4], (int)w[5], i, false);
      }
      s.bone("grass", "root", v(0, 0, 0));
      int put = 0;
      for (int i = 0; i < 2600 && put < 620; i++) {
         double a = Math.PI * 2 * h(i, 1, 90), r = 21 + 64 * Math.sqrt(h(i, 2, 90)), x = Math.sin(a) * r, z = Math.cos(a) * r;
         if (GateS6Hill.hump(x, z, 11, 17) < .36 || !GateS6Hill.free(x, z, .1)) {
            continue;
         }
         put++;
         tuft(s, x, GateS6Hill.foot(x, z), z, i);
      }
      s.bone("tents", "root", v(0, 0, 0));
      for (double[] t : GateS6Hill.trees()) {
         branches(s, t[0], GateS6Hill.LOW, t[1], (int)t[2], (int)t[3], true);
      }
      branches(s, -60, GateS6Hill.LOW, 52, 11, 41, false);
      branches(s, -41, GateS6Hill.LOW, 57, 8, 42, false);
      // on the practice posts: old cuts, and a hat one of them was given
      s.disc(v(-15, GateS6Hill.YARD + 4.1, 68), v(.1, 1, .05), .8, .1, 6, STRAWHAT);
      s.disc(v(-15, GateS6Hill.YARD + 4.25, 68), v(.1, 1, .05), .4, .28, 5, STRAWHAT);
   }

   /** Tall grass bent to the east, and staying so. */
   private static void tuft(Sculpt s, double x, double y, double z, int i) {
      double k = (1.1 + .9 * h(i, 5, 9)) / 16;
      for (int b = 0; b < 2; b++) {
         double a = (h(i, b, 1) - .3) * 6, c = (h(i, b, 2) - .5) * 7, l = 11 + 8 * h(i, b, 3);
         double[] p = v(x + a * k, y - .06, z + c * k), q = v(x + (a + l * .5) * k, y + l * .72 * k, z + (c + .4) * k), t = v(x + (a + l * 1.25) * k, y + l * .88 * k, z + (c + .7) * k);
         s.bar(p, q, Z, .9 * k, .45 * k, DRY);
         s.bar(q, t, Z, 1.8 * k, .8 * k, PLUME);
      }
   }

   /** The thin ends of a tree, and in the grove what hangs from them: scabbards nobody needed again. */
   private static void branches(Sculpt s, double x, double y, double z, int tall, int seed, boolean hung) {
      double bend = GateS6Hill.bend(seed);
      int n = 0;
      for (double[] e : GateS6Hill.twigs(tall, seed)) {
         double bx = x + bend * e[3] * e[3] / tall / tall;
         double[] a = v(bx, y + e[3] + .5, z), b = v(x + e[0], y + e[1] + .5, z + e[2]), m = Sculpt.mix(a, b, .34);
         s.bar(m, b, Y, .42, .42, BARK);
         for (int k = 0; k < 3; k++) {
            double[] p = Sculpt.mix(a, b, .55 + k * .2);
            double t = h(seed, n, k) * 6.3, l = 1.6 + 1.4 * h(seed, n, k + 4);
            double[] q = v(p[0] + Math.cos(t) * l, p[1] + .8 + h(seed, k, n), p[2] + Math.sin(t) * l);
            s.bar(p, q, Y, .2, .2, BARK);
            if (hung && (k + n) % 2 == 0) {
               double c = .7 + 1.3 * h(seed, n, k + 9), o = .16 + .2 * h(n, seed, k);
               s.bar(q, v(q[0] + o, q[1] - c, q[2]), Z, .05, .05, KNOT[(n + k) % 6]);
               s.bar(v(q[0] + o, q[1] - c, q[2]), v(q[0] + o + .32, q[1] - c - 1.5 - .5 * h(k, n, seed), q[2]), Z, .17, .11, (n + k) % 3 == 0 ? LEATHER : (n + k) % 3 == 1 ? INKD : IVORY);
               s.bar(v(q[0] + o, q[1] - c, q[2]), v(q[0] + o + .04, q[1] - c - .2, q[2]), Z, .21, .15, BRASS);
            }
         }
         n++;
      }
   }

   /** The swords round the Round, a bone each: they fall outwards, and later sink. */
   private static void near(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double[][] swords = GateS6Hill.swords();
      for (int i = 0; i < GateS6Hill.NEAR; i++) {
         double[] w = swords[i];
         s.bone("n" + i, "root", v(w[0], w[1], w[2]));
         planted(s, place(w), (int)w[4], (int)w[5], i, true);
      }
   }

   private static void giants(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      int n = 0;
      for (double[] g : GateS6Hill.giants()) {
         double y = GateS6Hill.foot(g[0], g[1]);
         s.bone("g" + n, "root", v(g[0], y, g[1]));
         Place p = Place.of(g[0], y, g[1], g[4], g[5], g[6], g[2] / 13);
         p.bar(s, v(0, -34, 0), v(0, 150, 0), 17, 3.4, false, DARK);
         p.bar(s, v(0, -34, 0), v(0, 146, 0), 5, 4.6, false, Sculpt.IRON);
         for (int k = 0; k < 5; k++) {
            // rust in stripes, and notches where it met something
            double h0 = 10 + k * 27 + 8 * h(n, k, 3);
            p.bar(s, v((h(n, k, 1) - .5) * 5, h0, 0), v((h(n, k, 2) - .5) * 5, h0 + 18, 0), 8, 3.9, false, RUST);
            p.bar(s, v(k % 2 == 0 ? 8 : -8, h0 + 5, 0), v(k % 2 == 0 ? 8.6 : -8.6, h0 + 9, 0), 2.4, 3.7, false, RUST);
         }
         p.bar(s, v(-34, 148, 0), v(34, 154, 0), 9, 8, true, DARK);
         for (int q = -1; q <= 1; q += 2) {
            p.bar(s, v(q * 33, 151 + q * 3, 0), v(q * 38, 141 + q * 3, 0), 9, 9, false, BRASS);
         }
         p.bar(s, v(0, 150, 0), v(0, 206, 0), 6.4, 6.4, false, GRIP);
         for (int k = 0; k < 6; k++) {
            p.bar(s, v(0, 156 + k * 8, 0), v(0, 158 + k * 8, 0), 7.6, 7.6, false, LEATHER);
         }
         p.bar(s, v(0, 204, 0), v(0, 218, 0), 11, 7, false, BRASS);
         p.bar(s, v(-7.6, 211, 0), v(7.6, 211, 0), 8, 6.6, true, BRASS);
         double u = p.unit;
         double[] a = p.at(0, 200, 0);
         s.bone("cloth" + n, "g" + n, a);
         for (int i = 0; i < 6; i++) {
            double[] b = v(a[0] + 15 * u, a[1] + (i == 0 ? 3 : -3 - 2 * h(i, 4, n)) * u, a[2] + 6 * (h(i, 7, n) - .5) * u);
            s.bar(a, b, Y, (13 - i) * u, u, KNOT[(int)g[3]]);
            a = Sculpt.mix(a, b, .96);
         }
         n++;
      }
   }

   // ---------------------------------------------------------------- what the fight needs

   /** A sword he may take: 0 long, 1 twin, 2 great, 3 needle, the same he will have in his hand. */
   private static void stand(SculptProps s, int kind) {
      s.at(0, 0, 0, 0, 1);
      s.disc(v(0, .3, 0), Y, 6, .9, 7, STONE);
      s.ring(v(0, .8, 0), Y, 5.2, .7, .8, 10, STONE, 0);
      s.bone("sword", "root", v(0, 0, 0));
      s.blocksAt(0, 0, 0, 0);
      switch (kind) {
         case 1 -> {
            planted(s, Place.of(-.1, 0, 0, 0, -.22, .04, 1.15), 5, 2, 4, true);
            planted(s, Place.of(.1, 0, .1, 0, .24, 0, 1.15), 5, 2, 4, true);
         }
         case 2 -> planted(s, Place.of(0, 0, 0, 0, .05, .04, 1.3), 1, 4, 3, true);
         case 3 -> planted(s, Place.of(0, 0, 0, 0, -.04, .08, 1.3), 3, 3, 4, true);
         default -> planted(s, Place.of(0, 0, 0, 0, .06, .05, 1.25), 0, 1, 4, true);
      }
   }

   /** Thrown: its point ahead, along +z; "spin" turns it about that line, "tumble" head over heels. */
   private static void flung(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("spin", "root", v(0, 0, 0));
      s.bar(v(0, 0, -6), v(0, 0, 14), X, 2.2, .8, PALE);
      s.bar(v(0, 0, 13.6), v(0, 0, 17), X, 1.2, .7, PALE);
      s.bar(v(0, 0, -6), v(0, 0, 10), X, .8, 1.1, DARK);
      s.bar(v(-4, 0, -6.4), v(4, 0, -6.4), Z, 1.3, 1.2, BRASS);
      s.limb(v(0, 0, -6), v(0, 0, -11.4), 1.2, GRIP);
      s.limb(v(0, 0, -11.2), v(0, 0, -12.8), 2, BRASS);
      s.bone("ribbon", "spin", v(0, 0, -12));
      s.bar(v(0, 0, -12), v(.6, 0, -20), X, 1.5, .3, KNOT[0]);
      s.bar(v(.4, 0, -19.6), v(-.4, 0, -27), X, 1.2, .3, KNOT[0]);
      // the light along its edge: the next of the thousand
      s.bone("edge", "spin", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 1.25, 0, -6), v(q * 1.25, 0, 13.6), X, .5, .95, CRIMSON);
         s.bar(v(q * 1.2, 0, 13.4), v(0, 0, 17.6), X, .5, .8, CRIMSON);
      }
   }

   /** The echo's blade: it stands, hilt in a hand nobody has, and falls. */
   private static void pale(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("arm", "root", v(0, 26, 0));
      s.bone("sword", "arm", v(0, 26, 11));
      s.limb(v(0, 26, 7), v(0, 26, 13), 1.2, ECHO);
      s.bar(v(-4, 26, 13.4), v(4, 26, 13.4), Z, 1, 1, ECHO);
      s.bar(v(0, 26, 13.6), v(0, 26, 40), Y, 2, .5, ECHO);
      s.bar(v(0, 26, 40), v(0, 26, 45), Y, 1.1, .5, ECHO);
      for (int i = 0; i < 5; i++) {
         s.bone("trail" + i, "arm", v(0, 26, 0));
         double a = Math.toRadians(9 + i * 9), b = Math.toRadians(17 + i * 9);
         s.bar(v(0, 26 + Math.sin(a) * 38, Math.cos(a) * 38), v(0, 26 + Math.sin(b) * 38, Math.cos(b) * 38), X, .4, 5 - i * .8, ECHO);
      }
   }

   /** Swords crossed over the foot of the stair: x -3.6 to 3.6, each a bone. */
   private static void hedge(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 14; i++) {
         double x = -3.7 + i * .57, lean = (i % 2 == 0 ? .62 : -.62) + .1 * (h(i, 1, 6) - .5), z = (i % 2) * .34 - .17 + .1 * (h(i, 2, 6) - .5);
         s.bone("h" + i, "root", v(x, 0, z));
         planted(s, Place.of(x, -.1, z, 0, lean, .04 * (i % 3 - 1), 1.75 + .4 * h(i, 3, 6)), new int[] {0, 1, 5, 0, 3}[i % 5], i % 6, i + 1, true);
      }
   }

   /** How many of the beaten come back to bow. */
   static final int COMPANY = 70;
   private static double[][] company;

   /** Where they stand: {x, foot, z, turn towards the middle}. Behind swords that are seen from the Round. */
   static synchronized double[][] company() {
      if (company == null) {
         List<double[]> all = new ArrayList<>();
         for (int i = 0; all.size() < COMPANY; i++) {
            double a = Math.toRadians(100 + 160 * h(i, 1, 77)), r = 23.6 + 23 * h(i, 2, 77), x = Math.sin(a) * r, z = Math.cos(a) * r;
            boolean room = GateS6Hill.free(x, z, .4);
            for (double[] c : all) {
               room &= Math.hypot(c[0] - x, c[2] - z) > 2;
            }
            if (room || i > 4000) {
               all.add(new double[] {x, GateS6Hill.foot(x, z), z, Math.toDegrees(Math.atan2(-x, -z))});
            }
         }
         company = all.toArray(new double[0][]);
      }
      return company;
   }

   private static void company(SculptProps s) {
      Sculpt.Mat[][] cloths = {{STRAW, WRAP}, {INKD, BONE}, {GREY, INK}, {TEAL, BONE}, {PLUM, DARK}, {BONE, INK}};
      double[][] all = company();
      for (int i = 0; i < all.length; i++) {
         double[] c = all[i];
         Sculpt.Mat a = cloths[i % 6][0], b = cloths[i % 6][1];
         double k = .74 + .12 * h(i, 5, 77);
         s.at(c[0], c[1], c[2], c[3], k);
         s.bone("c" + i, "root", v(0, 0, 0));
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 2.2, 20, 0), v(q * 2.4, 0, .4), X, 3.4, 3.4, b);
         }
         s.bar(v(0, 8 + 4 * h(i, 6, 7), 0), v(0, 22, 0), X, 8.4, 5.4, a);
         s.bone("b" + i, "c" + i, v(0, 21, 0));
         s.bar(v(0, 20, 0), v(0, 33.4, 0), X, 9.4, 5.4, a);
         s.bar(v(3.8, 32, 3), v(-3.8, 25, 3), X, .9, .5, WOUND);
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 6, 33, 0), v(q * 6.6, 19, 1.4), X, 2.9, 3, a);
         }
         s.box(-2.2, 33.4, -2, 2.2, 39, 2.2, VOID);
         s.bar(v(0, 32.8, -1), v(0, 40.4, -1), X, 5.4, 4, i % 6 == 4 ? DARK : a);
         if (i % 6 == 5) {
            s.disc(v(0, 39.4, .2), Y, 8.4, .9, 7, STRAWHAT);
         } else if (i % 6 == 3) {
            s.disc(v(0, 39, .2), Y, 4.8, .9, 6, DARK);
         } else {
            s.box(-2.6, 38.8, -2.4, 2.6, 41, 2.6, i % 6 == 4 ? DARK : a);
         }
      }
   }

   /** His own, standing point down. */
   private static void ownDown(Sculpt s) {
      s.bar(v(1.6, -4, 0), v(.6, 8, 0), X, 1.7, .7, NIGHT);
      s.bar(v(.6, 7.6, 0), v(0, 23, 0), X, 1.8, .7, NIGHT);
      s.bar(v(.7, -4, 0), v(-.3, 8, 0), X, .35, .6, EDGE);
      s.bar(v(-.3, 7.6, 0), v(-.95, 23, 0), X, .35, .6, EDGE);
      s.disc(v(0, 23.4, 0), Y, 2, .7, 5, BRASS);
      s.bar(v(0, 23.6, 0), v(0, 31.4, 0), X, 1.3, 1.3, INKD);
      for (int k = 0; k < 4; k++) {
         s.box(-.8, 24.6 + k * 1.6, -.8, .8, 25.2 + k * 1.6, .8, IVORY);
      }
      s.box(-.95, 31.2, -.95, .95, 32.4, .95, BRASS);
   }

   /** A hold is about this: an empty slot, and forty candles that somebody keeps lighting. */
   private static void candles(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.disc(v(0, 1.6, 0), Y, 17, 3.2, 8, STONE);
      s.disc(v(0, 4.4, 0), Y, 11, 2.8, 6, STONE);
      s.box(-5.4, 5.4, -1.9, 5.4, 6.1, 1.9, VOID);
      s.ring(v(0, 5.6, 0), Y, 9.6, .8, 1, 14, BRASS, 0);
      for (int i = 0; i < 40; i++) {
         double a = Math.PI * 2 * i / 40 + .12 * h(i, 1, 21), r = i % 3 == 0 ? 13 : i % 3 == 1 ? 18 : 20.6, y = i % 3 == 0 ? 3.2 : 0, l = 2.4 + 4 * h(i, 2, 21), x = Math.cos(a) * r, z = Math.sin(a) * r;
         s.bone("root", null, null);
         s.bar(v(x, y, z), v(x, y + l, z), X, 1.7, 1.7, WAX);
         s.box(x - 1.3, y, z - 1.3, x + 1.3, y + .5, z + 1.3, WAX);
         s.bone("f" + i, "root", v(x, y + l, z));
         s.bar(v(x, y + l, z), v(x, y + l + 1.8, z), X, .8, .8, FLAME);
      }
   }

   /** The first of all of them. */
   private static void first(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bar(v(0, -3, 0), v(.6, 11, .8), X, 1.9, 1, WOOD);
      s.bar(v(-2.8, 11.4, .8), v(4, 10.8, .8), Z, 1.3, 1.3, WOOD);
      s.bar(v(.6, 11, .8), v(.8, 14.6, 1), X, 1.3, 1.3, WOOD);
      for (int k = 0; k < 2; k++) {
         s.box(-.3, 11.8 + k * 1.3, .1, 1.6, 12.4 + k * 1.3, 1.8, WRAP);
      }
      double y = 0;
      for (int i = 0; i < 5; i++) {
         double r = 3.8 - i * .62, t = 1.6 - i * .14;
         s.disc(v(-9 + .6 * h(i, 1, 4), y + t / 2, 1 + .6 * h(i, 2, 4)), v(.1 * (h(i, 3, 4) - .5), 1, .1 * (h(i, 4, 4) - .5)), r, t, 4, i % 2 == 0 ? STONE : DARK);
         y += t;
      }
      for (int i = 0; i < 2; i++) {
         double x = 7 + i * 4.4, z = 3 - i * 3;
         s.ring(v(x, .9, z), Y, 1.2, .6, 1.8, 6, i == 0 ? KNOT[0] : IVORY, 0);
         s.disc(v(x, .3, z), Y, 1.2, .5, 4, i == 0 ? KNOT[0] : IVORY);
      }
   }
}
