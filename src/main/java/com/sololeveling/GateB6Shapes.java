package com.sololeveling;

import static com.sololeveling.Sculpt.CLOTH;
import static com.sololeveling.Sculpt.PLANK;
import static com.sololeveling.Sculpt.ROCK;
import static com.sololeveling.Sculpt.TILE;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/**
 * What is drawn on and round the Walking Hill over its real blocks (docs/gates/b6-walking-hill.md, section 7): the land it
 * goes over, its limbs, neck and head, its harness, and the things that can be touched. The numbers of its walk are here
 * too, for the server that sounds its steps and the art that takes them.
 */
public final class GateB6Shapes extends GateB6Bodies {
   /** The land: so far below, in so many strips of so many blocks; how fast it goes by. */
   public static final double LAND = -46, STRIP = 40, SPEED = 0.2;
   public static final int STRIPS = 12;
   public static final double ROUND = STRIPS * STRIP;
   /** Ticks for all four limbs to step once, and between one footfall and the next. */
   public static final int STRIDE = 160, STEP = 40;
   /** Where its limbs begin: hind left, front left, hind right, front right of whoever looks north from the entry is +x. How long half a limb is. */
   public static final double[][] LIMBS = {{25, -15, 42}, {39, -14, -36}, {-25, -15, 42}, {-39, -14, -36}};
   public static final double BONE = 27;
   /** Neck and head: where the neck turns, where the head does, and how large the head is. */
   public static final double[] NAPE = {0, 0, -56}, SKULL = {0, 15, -76};
   public static final double HEAD = 1.4;
   public static final int BIRDS = 12, BELLS = 8;
   /** His seat, and where his chains are made fast: over the ground there. */
   public static final double SEAT = -43, CHAIN = 4.6;
   /** The drawn boulder's half width. */
   public static final double STONE = 1.15;

   private GateB6Shapes(SculptProps to) {
      super(to);
   }

   static final List<String> ALL = List.of("hall", "spur", "buckle", "stone", "splinter", "goad", "burr", "gadfly", "hobbler", "farrier", "lord");

   static void make(String name, SculptProps s) {
      GateB6Shapes d = new GateB6Shapes(s);
      switch (name) {
         case "hall" -> d.hall();
         case "spur" -> d.spur();
         case "buckle" -> d.buckle();
         case "stone" -> d.stone();
         case "splinter" -> d.splinter();
         case "goad" -> d.left();
         case "burr" -> {
            d.at(0, 0, 0, 0, 1);
            d.burr();
            d.lane();
            d.fan("snap", 90);
         }
         case "gadfly" -> {
            d.at(0, 0, 0, 0, 1);
            d.gadfly();
            d.lane();
         }
         case "hobbler" -> {
            d.at(0, 0, 0, 0, 1);
            d.hobbler();
            d.lane();
            d.fan("maulfan", 110);
            // the chain it throws, one block long
            d.bone("throw", "root", v(0, .35, .5));
            for (int i = 0; i < 4; i++) {
               d.bar(v(0, .35, .5 + i * .25), v(0, .35, .78 + i * .25), i % 2 == 0 ? v(1, 0, 0) : v(0, 1, 0), .16, .07, IRONB);
            }
            d.bone("root", "", null);
         }
         case "farrier" -> {
            d.at(0, 0, 0, 0, 1);
            d.farrier();
            d.lane();
            d.fan("blow", 130);
            d.fan("nailfan", 60);
         }
         default -> d.lord();
      }
   }

   // ---------------------------------------------------------------- warnings on the ground

   /** A strip one block wide and one long, for the art to draw out. */
   private void lane() {
      this.strip("lane");
   }

   private void strip(String name) {
      blocksAt(0, 0, 0, 0);
      bone(name, "root", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) {
         box(s * .5 - .035, .05, 0, s * .5 + .035, .1, 1, VIOLET);
      }
      box(-.5, .05, .985, .5, .1, 1, VIOLET);
      for (int i = 0; i < 7; i++) {
         box(-.28, .04, .08 + i * .13, .28, .08, .095 + i * .13, VIOLET);
      }
      bone("root", "", null);
   }

   /** Part of a ring before it, one block out: this many degrees. */
   private void fan(String name, double degrees) {
      blocksAt(0, 0, 0, 0);
      bone(name, "root", v(0, 0, 0));
      int n = Math.max(6, (int)(degrees / 9));
      double half = Math.toRadians(degrees / 2);
      for (int i = 0; i < n; i++) {
         double a = -half + 2 * half * i / n, b = -half + 2 * half * (i + 1) / n;
         bar(v(Math.sin(a), .08, Math.cos(a)), v(Math.sin(b), .08, Math.cos(b)), v(0, 1, 0), .05, .035, VIOLET);
         if (i % 2 == 0) {
            bar(v(Math.sin(a) * .62, .06, Math.cos(a) * .62), v(Math.sin(b) * .62, .06, Math.cos(b) * .62), v(0, 1, 0), .04, .02, VIOLET);
         }
      }
      if (degrees < 350) {
         for (int s = -1; s <= 1; s += 2) {
            bar(v(Math.sin(half) * s * .16, .08, Math.cos(half) * .16), v(Math.sin(half) * s, .08, Math.cos(half)), v(0, 1, 0), .05, .025, VIOLET);
         }
      }
      bone("root", "", null);
   }

   // ---------------------------------------------------------------- the Lord

   private void lord() {
      at(0, 0, 0, 0, 1);
      goad();
      lane();
      fan("lashfan", 170);
      fan("ring", 360);
      for (int i = 0; i < 7; i++) {
         strip("s" + i);
      }
      // the rein as it flies: one block of it, and the loop at its end
      blocksAt(0, 0, 0, 0);
      bone("line", "root", v(0, 2.2, .8));
      box(-.06, 2.16, .8, .06, 2.24, 1.8, OXDARK);
      bone("loop", "root", v(0, 2.2, .8));
      ring(v(0, 2.2, 1.4), v(0, 1, 0), .62, .12, .1, 12, HIDE, 0);
      // turf that his roots push up, and the ground they leave open
      bone("clods", "root", v(0, 0, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .3 * hash(i, 1, 3)) / 12, r = 1.5 + .5 * hash(i, 2, 3), g = .35 + .35 * hash(i, 3, 3);
         bar(v(Math.cos(a) * r, -.2, Math.sin(a) * r), v(Math.cos(a) * (r + .35), g, Math.sin(a) * (r + .35)), v(-Math.sin(a), 0, Math.cos(a)), .7, .4, i % 3 == 0 ? MOSSG[0] : TURF);
      }
      bone("root", "", null);
   }

   private static final Mat TURF = mat(CLOTH, 0, 0, 0x6a4a30, 0x5e4129, 0x765538), SORE = mat(CLOTH, 0, .2, 0xa8403c, 0x983632, 0xb84c46), PETALP = mat(CLOTH, 0, 0, 0xf6dfe6, 0xf0d0da, 0xfcecf0);

   // ---------------------------------------------------------------- what can be touched

   /** A spur in the giant's shoulder. +z is the way to his seat; the chain goes there in pieces of two blocks. */
   private void spur() {
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 9; i++) {
         double g = Math.PI * 2 * i / 9, c = Math.cos(g), s = Math.sin(g);
         bar(v(c * .5, .05, s * .5), v(c * (1.1 + .5 * hash(i, 1, 2)), .02, s * (1.1 + .5 * hash(i, 1, 2))), v(0, 1, 0), .08, .3, SORE);
      }
      disc(v(0, .04, 0), v(0, 1, 0), .62, .06, 6, DARKV);
      bone("glow", "root", v(0, 0, 0));
      ring(v(0, .1, 0), v(0, 1, 0), 2.2, .07, .07, 26, VIOLET, 0);
      ring(v(0, .1, 0), v(0, 1, 0), 1.3, .05, .05, 18, VIOLET, 0);
      bone("spur", "root", v(0, 0, 0));
      double[] a = v(0, -.7, .1), b = v(0, 3.5, -.75);
      taper(a, b, .56, .36, 4, IRONB);
      for (int i = 0; i < 3; i++) {
         double[] p = mix(a, b, .38 + i * .2);
         for (int s = -1; s <= 1; s += 2) {
            limb(p, v(s * (.85 - i * .12), p[1] + .75, p[2] - .1), .17, STEEL);
         }
         ring(p, sub(b, a), .3, .12, .16, 7, STEEL, 0);
      }
      ring(v(0, 3.85, -.8), v(1, 0, 0), .5, .17, .2, 10, IRONB, 0);
      for (int i = 0; i < 13; i++) {
         bone("k" + i, "root", v(0, 3.9, -.6 + i * 2));
         for (int k = 0; k < 2; k++) {
            double z = -.6 + i * 2 + k;
            boolean flat = k == 0;
            for (int s = -1; s <= 1; s += 2) {
               limb(v(flat ? s * .22 : 0, 3.9 + (flat ? 0 : s * .22), z), v(flat ? s * .22 : 0, 3.9 + (flat ? 0 : s * .22), z + 1.12), .13, IRONB);
               limb(v(flat ? -.22 : 0, 3.9 - (flat ? 0 : .22), z + (s < 0 ? 0 : 1.12)), v(flat ? .22 : 0, 3.9 + (flat ? 0 : .22), z + (s < 0 ? 0 : 1.12)), .13, IRONB);
            }
         }
      }
      // what is left of the chain once he has none
      bone("heap", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double g = i * .9, r = 1.1 + .13 * i;
         ring(v(Math.cos(g) * r, .12, Math.sin(g) * r + .6), i % 2 == 0 ? v(0, 1, .1) : v(1, .3, 0), .3, .11, .11, 7, IRONB, 0);
      }
      bone("root", "", null);
   }

   /** The buckle over the gate of the girth, seen from the south. */
   private void buckle() {
      blocksAt(0, 0, 0, 0);
      double z = 1.75;
      for (int s = -1; s <= 1; s += 2) {
         box(s * 4 - .55, -.1, z - .2, s * 4 + .55, 7.2, z + .25, BRASS);
         limb(v(s * 4, 7.2, z), v(s * 4, 8, z), .5, BRASS);
         for (int i = 0; i < 4; i++) {
            disc(v(s * 4, .9 + i * 1.8, z + .3), v(0, 0, 1), .26, .14, 5, HIDE);
         }
      }
      box(-4.5, 6.4, z - .2, 4.5, 7.3, z + .25, BRASS);
      for (int i = -2; i <= 2; i++) {
         disc(v(i * 1.7, 6.85, z + .3), v(0, 0, 1), .24, .14, 5, HIDE);
      }
      // the tongue: it lies across, and swings up
      bone("tongue", "root", v(-4, 3.2, z));
      limb(v(-4.2, 3.2, z + .3), v(4.6, 3.2, z + .3), .62, BRASS);
      disc(v(-4, 3.2, z + .3), v(0, 0, 1), .7, .5, 6, BRASS);
      bone("root", "", null);
      for (int s = -1; s <= 1; s += 2) {
         bone(s < 0 ? "chimeR" : "chimeL", "root", v(s * 2.6, 6.3, z));
         limb(v(s * 2.6, 6.4, z), v(s * 2.6, 5.6, z), .07, HIDE);
         bellAt(s * 2.6, 5.6, z, .42);
      }
      bone("root", "", null);
   }

   private void bellAt(double x, double y, double z, double r) {
      turned(x, z, new double[][] {{r * .35, y}, {r * .62, y - r * .7}, {r, y - r * 1.7}}, 8, .09, BRASS);
      limb(v(x, y - r * .4, z), v(x, y - r * 1.9, z), r * .3, IRONB);
   }

   /** A boulder, its middle over the origin; and its way, a strip. */
   private void stone() {
      this.strip("lane");
      blocksAt(0, 0, 0, 0);
      bone("ball", "root", v(0, STONE, 0));
      box(-.8, STONE - .8, -.8, .8, STONE + .8, .8, HIDEG[1]);
      for (int i = 0; i < 14; i++) {
         double u = 1 - 2 * (i + .5) / 14, g = i * 2.39996, q = Math.sqrt(1 - u * u);
         double[] n = v(Math.cos(g) * q, u, Math.sin(g) * q);
         bar(v(n[0] * .5, STONE + n[1] * .5, n[2] * .5), v(n[0] * STONE, STONE + n[1] * STONE, n[2] * STONE), v(n[2], 0.2, -n[0]), .8, .8, i % 4 == 0 ? MOSSG[1] : HIDEG[i % 3]);
      }
      bone("root", "", null);
   }

   /** What rubs: a splinter of the harness, deep in the turf. */
   private void splinter() {
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 8; i++) {
         double g = Math.PI * 2 * i / 8, c = Math.cos(g), s = Math.sin(g);
         bar(v(c * .25, .06, s * .25), v(c * (.8 + .3 * hash(i, 2, 2)), .02, s * (.8 + .3 * hash(i, 2, 2))), v(0, 1, 0), .07, .22, SORE);
      }
      bone("wood", "root", v(0, 0, 0));
      taper(v(0, -.6, 0), v(.5, 1.5, .2), .34, .16, 3, OAKD, OAK);
      limb(v(.12, .2, .05), v(-.16, .7, .1), .1, OAKD);
      ring(v(.2, .3, .08), v(.3, 1, .1), .2, .08, .12, 6, IRONB, 0);
      bone("bloom", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double g = i * 2.4, r = .15 + .09 * i, x = Math.cos(g) * r, z = Math.sin(g) * r;
         limb(v(x, 0, z), v(x * 1.1, .35 + .3 * hash(i, 3, 3), z * 1.1), .05, MOSSG[2]);
         box(x * 1.1 - .1, .34 + .3 * hash(i, 3, 3), z * 1.1 - .1, x * 1.1 + .1, .46 + .3 * hash(i, 3, 3), z * 1.1 + .1, i % 2 == 0 ? FLOWERW : PETALP);
      }
      bone("root", "", null);
   }

   /** What is left of him: his goad upright in the turf, his coat, and a yoke for no one. */
   private void left() {
      blocksAt(0, 0, 0, 0);
      limb(v(0, -.5, 0), v(.25, 6.2, .1), .15, OAK);
      limb(v(.25, 6.1, .1), v(.3, 7.1, .1), .22, IRONB);
      limb(v(.3, 7, .1), v(.32, 8.3, .1), .12, STEEL);
      limb(v(.3, 7.1, .1), v(-.1, 7.7, .1), .1, STEEL);
      for (int i = 0; i < 9; i++) {
         double g = i * .7, r = .5 + .11 * i;
         bar(v(Math.cos(g) * r * .4, .1 + .04 * i, Math.sin(g) * r * .4), v(Math.cos(g) * r * 1.4, .05, Math.sin(g) * r * 1.4), v(-Math.sin(g), 0, Math.cos(g)), .7, .1, i % 2 == 0 ? OXBLOOD : OXDARK);
      }
      limb(v(-1.9, .3, .8), v(.4, .8, .5), .32, OAK);
      limb(v(.3, .8, .5), v(2.2, .25, .1), .3, OAK);
      for (int i = 0; i < 5; i++) {
         double x = -.5 + i * .4;
         limb(v(x, 0, -.9), v(x * 1.1, .5 + .2 * hash(i, 1, 1), -1), .05, MOSSG[2]);
         box(x * 1.1 - .09, .5 + .2 * hash(i, 1, 1), -1.09, x * 1.1 + .09, .64 + .2 * hash(i, 1, 1), -.91, FLOWERW);
      }
   }

   // ---------------------------------------------------------------- everything over, under and round it

   private void hall() {
      blocksAt(0, 0, 0, 0);
      bone("land", "root", v(0, LAND, 0));
      for (int i = 0; i < STRIPS; i++) {
         this.strip(i);
      }
      this.limbs();
      this.head();
      this.harness();
      this.birds();
      // its belly: nobody ought to look into a hollow hill
      bone("root", "", null);
      blocksAt(0, 0, 0, 0);
      box(-24, -31, -44, 24, -28, 46, HIDEG[1]);
      box(-30, -29.5, -40, 30, -27, 10, HIDEG[2]);
   }

   private static final Mat[] FIELDS = {mat(ROCK, 0, 0, 0x6f9a44, 0x668f3e, 0x79a54c), mat(ROCK, 0, 0, 0x8dad52, 0x82a24a, 0x98b85c), mat(ROCK, 0, 0, 0xd0b862, 0xc4ac58, 0xdac470), mat(ROCK, 0, 0, 0x5a8a40, 0x527f3a, 0x649648),
      mat(ROCK, 0, 0, 0xa8925c, 0x9c8653, 0xb39e68), mat(ROCK, 0, 0, 0x7aa24e, 0x709747, 0x85ad58)};
   private static final Mat WATERB = mat(TILE, .05, .9, 0x6fb0c8, 0x62a4bd, 0x7cbcd2), ROAD = mat(CLOTH, 0, 0, 0xc8b48a, 0xbca87e, 0xd2c096), WALLW = mat(CLOTH, 0, 0, 0xe8dcc4, 0xdccfb4, 0xf0e6d2), ROOFR = mat(TILE, 0, .1, 0xb05a3c, 0xa24f33, 0xbe6848),
      SNOW = mat(CLOTH, 0, .1, 0xeef2f4, 0xe2e8ec, 0xf8fafa), FAR = mat(ROCK, 0, 0, 0x8aa870, 0x829f6a, 0x93b179), HILLB = mat(ROCK, 0, 0, 0x7c94a0, 0x728a96, 0x869eaa), HILLG = mat(ROCK, 0, 0, 0x64885c, 0x5b7e54, 0x6e9366);

   /** One strip of country, from z 0 to 40: the art lays them behind one another and carries them south. */
   private void strip(int i) {
      bone("t" + i, "land", v(0, LAND, 0));
      // fields and hedges
      for (int k = -5; k < 5; k++) {
         double x = k * 17 + 4 * hash(i, 5, 5), mid = 14 + 12 * hash(i, k, 6);
         Mat one = FIELDS[(int)(hash(i, k, 7) * 6)], two = FIELDS[(int)(hash(i, k, 8) * 6)];
         box(x, LAND - 1, 0, x + 17.1, LAND + .14 * hash(i, k, 9), mid, one);
         box(x, LAND - 1, mid, x + 17.1, LAND + .14 * hash(i, k, 10), 40, two);
         box(x + .4, LAND, mid - .5, x + 16.6, LAND + 1.3, mid + .5, LEAFC[k & 1]);
         box(x - .5, LAND, 1, x + .5, LAND + 1.2, mid - 1, LEAFC[2]);
         if (hash(i, k, 11) > .5) {
            box(x - .5, LAND, mid + 1, x + .5, LAND + 1.4, 39, LEAFC[0]);
         }
         if (two == FIELDS[2] || two == FIELDS[4]) {
            for (int f = 0; f < 4; f++) {
               box(x + 2 + f * 3.6, LAND, mid + 2, x + 2.7 + f * 3.6, LAND + .35, 38, STRAWC);
            }
         }
      }
      box(-240, LAND - 1.2, 0, -84, LAND - .1, 40, FAR);
      box(88, LAND - 1.2, 0, 240, LAND - .1, 40, FAR);
      // a river to the east, a road to the west: both come round again after twelve strips
      for (int k = 0; k < 8; k++) {
         double z = k * 5, r = river(i * STRIP + z), q = river(i * STRIP + z + 5), w = road(i * STRIP + z), u = road(i * STRIP + z + 5);
         bar(v(r, LAND + .1, z - .3), v(q, LAND + .1, z + 5.3), v(1, 0, 0), 9, .5, WATERB);
         bar(v(w, LAND + .1, z - .2), v(u, LAND + .1, z + 5.2), v(1, 0, 0), 2.4, .5, ROAD);
      }
      if (i % 4 == 1) {
         double r = river(i * STRIP + 20);
         box(r - 8, LAND + .8, 18.6, r + 8, LAND + 1.6, 21.4, STONEP);
         for (int s = -1; s <= 1; s++) {
            box(r + s * 5 - .8, LAND - .5, 18.8, r + s * 5 + .8, LAND + 1, 21.2, STONEP);
         }
      }
      // woods
      for (int k = 0; k < 46; k++) {
         double x = (hash(i, k, 21) - .5) * 176, z = 1 + 38 * hash(i, k, 22);
         boolean wood = hash((int)Math.floor(x / 22), i, 24) > .52;
         if (Math.abs(x - river(i * STRIP + z)) < 7 || Math.abs(x - road(i * STRIP + z)) < 3.5 || !wood && k % 3 > 0) {
            continue;
         }
         tree(x, z, (Math.abs(x) < 50 ? 3 : 4.4) + 3 * hash(i, k, 23), k);
      }
      if (i % 3 == 0) {
         village(road(i * STRIP + 20), i);
      }
      // hills on both sides, their heads as high as the hunter's; behind them mountains
      for (int s = -1; s <= 1; s += 2) {
         for (int k = 0; k < 3; k++) {
            double x = s * (98 + 34 * hash(i, k * s, 31)), z = 4 + 32 * hash(i, k * s, 32), h = 18 + 30 * hash(i, k * s, 33);
            down(x, z, 14 + h * .36, h, i * 7 + k * 3 + s + 1);
         }
         double x = s * (164 + 34 * hash(i, s, 35));
         hill(x, 20, 34, 58 + 34 * hash(i, s, 36), i * 11 + s);
      }
   }

   private static final Mat STONEP = mat(ROCK, 0, .1, 0xb0aa9c, 0xa29c8e, 0xbcb6a8);

   private static double river(double z) {
      double a = Math.PI * 2 * z / ROUND;
      return 66 + 9 * Math.sin(a * 2) + 4 * Math.sin(a * 5 + 1);
   }

   private static double road(double z) {
      double a = Math.PI * 2 * z / ROUND;
      return -66 + 7 * Math.sin(a * 3 + 2) + 3 * Math.sin(a * 7);
   }

   private void tree(double x, double z, double h, int seed) {
      double w = h * (.34 + .1 * hash(seed, 1, 41));
      limb(v(x, LAND - .3, z), v(x, LAND + h * .4, z), .5, BARKC);
      box(x - w, LAND + h * .25, z - w * .9, x + w, LAND + h * .7, z + w * .9, LEAFC[seed % 3]);
      box(x - w * .66, LAND + h * .5, z - w * .7, x + w * .7, LAND + h, z + w * .62, LEAFC[(seed + 1) % 3]);
   }

   private void village(double x, int i) {
      for (int k = 0; k < 7; k++) {
         double hx = x + (k % 2 == 0 ? 1 : -1) * (4.6 + 4.4 * hash(i, k, 51)), hz = 5 + k * 4.6, w = 1.7 + .7 * hash(i, k, 52), l = 2.4 + hash(i, k, 53);
         box(hx - w, LAND, hz - l, hx + w, LAND + 2.4, hz + l, WALLW);
         for (int s = -1; s <= 1; s += 2) {
            bar(v(hx + s * (w + .4), LAND + 2.2, hz), v(hx, LAND + 4.2, hz), v(0, 0, 1), l * 2 + .8, .3, ROOFR);
         }
      }
      // a tower, and somebody's great wheel of a windmill
      double tx = x + 9, tz = 21;
      box(tx - 1.2, LAND, tz - 1.2, tx + 1.2, LAND + 8, tz + 1.2, WALLW);
      box(tx - 1.6, LAND + 8, tz - 1.6, tx + 1.6, LAND + 9, tz + 1.6, ROOFR);
      limb(v(tx, LAND + 9, tz), v(tx, LAND + 11.6, tz), 1.1, ROOFR);
   }

   /** A near hill in terraces, one on another, all lying the same way: turf below, darker above, trees standing on its steps. */
   private void down(double x, double z, double r, double h, int seed) {
      int n = 10;
      double lx = (hash(seed, 1, 63) - .5) * r * .5, lz = (hash(seed, 1, 64) - .5) * r * .4;
      for (int k = 0; k < n; k++) {
         double t = k / (double)n, q = r * (Math.pow(1 - t, .75) * .92 + .08) * (.95 + .1 * hash(seed, k, 61)), cx = x + lx * t, cz = z + lz * t, y0 = LAND - 1 + h * t - .4, y1 = LAND - 1 + h * (t + 1.0 / n);
         Mat m = t < .35 ? FIELDS[k + seed & 1] : t < .6 ? FIELDS[3] : HILLG;
         // three across one another make it round; each a hair lower, so that their tops do not flicker
         box(cx - q, y0, cz - q * .42, cx + q, y1, cz + q * .42, m);
         box(cx - q * .74, y0, cz - q * .72, cx + q * .74, y1 - .12, cz + q * .72, m);
         box(cx - q * .42, y0, cz - q * .95, cx + q * .42, y1 - .24, cz + q * .95, m);
         for (int f = 0; f < 4; f++) {
            double g = hash(seed * 5 + f, k, 66) * 6.283, a = .78 * q, tx = cx + Math.cos(g) * a, tz = cz + Math.sin(g) * a * .9, s = 1.0 + 1.3 * hash(seed, k * 3 + f, 67);
            box(tx - s, y1 - .6, tz - s, tx + s, y1 + s * 2.1, tz + s, LEAFC[(k + f) % 3]);
         }
      }
   }

   /** A mountain far off, in rough courses, each a little smaller and turned against the last. */
   private void hill(double x, double z, double r, double h, int seed) {
      int n = 11;
      for (int k = 0; k < n; k++) {
         double t = k / (double)n, q = r * (Math.pow(1 - t, .8) * .95 + .05) * (.92 + .16 * hash(seed, k, 61)), turn = (hash(seed, k, 62) - .5) * 1.5;
         double[] c = v(x + (hash(seed, k, 63) - .5) * r * .3, 0, z + (hash(seed, k, 64) - .5) * r * .3);
         Mat m = t > .66 ? SNOW : t > .3 ? HILLB : HILLG;
         bar(v(c[0], LAND - 1 + h * t, c[2]), v(c[0], LAND - 1 + h * (t + 1.08 / n), c[2]), v(Math.cos(turn), 0, Math.sin(turn)), q * 2, q * 1.8, m);
         if (k < n - 1) {
            // the same again across its corners: rounder
            bar(v(c[0], LAND - 1 + h * t, c[2]), v(c[0], LAND - 1 + h * (t + .9 / n), c[2]), v(Math.cos(turn + .785), 0, Math.sin(turn + .785)), q * 1.9, q * 1.8, m);
         }
         if (k > 0 && k < n - 1) {
            double g = hash(seed, k, 65) * 6.283;
            bar(v(c[0] + Math.cos(g) * q * .8, LAND - 1 + h * (t - .06), c[2] + Math.sin(g) * q * .8), v(c[0] + Math.cos(g) * q * .7, LAND - 1 + h * (t + .8 / n), c[2] + Math.sin(g) * q * .7), v(Math.cos(g + 1), 0, Math.sin(g + 1)), q * .9, q * .8, m);
         }
      }
   }

   // ---------------------------------------------------------------- the giant

   /** Four limbs, hanging straight down from where they begin: a, b, and c the foot or hand. The art bends them. */
   private void limbs() {
      for (int k = 0; k < 4; k++) {
         double x = LIMBS[k][0], y = LIMBS[k][1], z = LIMBS[k][2], fat = k % 2 == 0 ? 1.15 : 1;
         blocksAt(0, 0, 0, 0);
         bone("a" + k, "root", v(x, y, z));
         rough(x, y + 4, y - BONE, z, 8.4 * fat, 5.6 * fat, 6, k);
         bone("b" + k, "a" + k, v(x, y - BONE, z));
         rough(x, y - BONE + 3, y - 2 * BONE, z, 5.8 * fat, 4.2 * fat, 6, k + 9);
         bone("c" + k, "b" + k, v(x, y - 2 * BONE, z));
         if (k % 2 == 1) {
            blocksAt(x, y - 2 * BONE, z, 180);
            giantHand("c" + k, x > 0 ? -1 : 1);
            blocksAt(0, 0, 0, 0);
         } else {
            double f = y - 2 * BONE;
            box(x - 6, f - 1.6, z - 9, x + 6, f + 3, z + 6, HIDEG[0]);
            box(x - 5, f + 2.6, z - 7, x + 5, f + 4.4, z + 4, MOSSG[1]);
            for (int t = 0; t < 4; t++) {
               box(x - 5.8 + t * 3, f - 1.7, z - 13.4 + Math.abs(t - 1), x - 3 + t * 3, f + 1.5, z - 8.6, HIDEG[t % 3]);
               box(x - 5.4 + t * 3, f + .6, z - 13.8 + Math.abs(t - 1), x - 3.4 + t * 3, f + 1.3, z - 12.4, NAILC);
            }
         }
      }
      bone("root", "", null);
   }

   /** Rock and moss round a line straight down. */
   private void rough(double x, double from, double to, double z, double ra, double rb, int rings, int seed) {
      for (int i = 0; i < rings; i++) {
         double t = i / (double)rings, u = (i + 1.12) / rings, r = ra + (rb - ra) * t, q = ra + (rb - ra) * Math.min(1, u), y = from + (to - from) * t, w = from + (to - from) * u;
         for (int k = 0; k < 7; k++) {
            double a = Math.PI * 2 * (k + (i & 1) * .5) / 7, c = Math.cos(a), s = Math.sin(a), j = .8 + .14 * hash(seed, i, k);
            bar(v(x + c * r * j, y, z + s * r * j), v(x + c * q * j, w, z + s * q * j), v(-s, 0, c), r * .98, r * .5, hash(seed + 3, i, k) > .7 ? MOSSG[k % 3] : HIDEG[(i + k + seed) % 3]);
         }
      }
   }

   private void head() {
      blocksAt(0, 0, 0, 0);
      bone("neck", "root", v(NAPE[0], NAPE[1], NAPE[2]));
      // the neck in courses, grown over
      double[] a = v(0, -8, -50), b = v(0, 11, -82);
      for (int i = 0; i < 6; i++) {
         double[] p = mix(a, b, i / 6.0), q = mix(a, b, (i + 1.2) / 6.0);
         double w = 26 - i * 1.1;
         bar(p, q, v(1, 0, 0), w, w * .86, HIDEG[i % 3]);
         // its back is overgrown, in humps
         for (int k = 0; k < 9; k++) {
            double x = (k - 4) * w * .115 + (hash(i, k, 72) - .5) * 1.4, t = (hash(i, k, 73) - .5) * .5, l = .5 + .35 * hash(i, k, 74), drop = Math.abs(k - 4) * Math.abs(k - 4) * .16;
            double[] m = mix(p, q, t), n = mix(p, q, t + l);
            double up = w * .35 + 1.1 * hash(i, k, 75) - drop;
            bar(v(x, m[1] + up, m[2] + w * .19), v(x + (hash(i, k, 76) - .5) * 2, n[1] + up + .5, n[2] + w * .19), v(1, 0, (hash(i, k, 77) - .5) * .6), 3.4 + 1.4 * hash(i, k, 78), 2.4, hash(i, k, 79) > .8 ? HIDEG[k % 3] : MOSSG[(i + k) % 3]);
         }
         for (int s = -1; s <= 1; s += 2) {
            bar(v(p[0] + s * w * .48, p[1] - 2, p[2]), v(q[0] + s * w * .47, q[1] - 2, q[2]), v(0, 1, .4), w * .5, 3, HIDEG[(i + 1) % 3]);
         }
      }
      for (int i = 0; i < 60; i++) {
         double t = hash(i, 2, 71), x = (hash(i, 3, 71) - .5) * 19, y = -8 + 19 * t + 11 - x * x * .03, z = -50 - 32 * t + 6;
         limb(v(x, y - 1, z), v(x * 1.1, y + 1 + 1.2 * hash(i, 4, 71), z + .8), .35, i % 9 == 0 ? FLOWERW : MOSSG[i % 3]);
      }
      at(SKULL[0], SKULL[1] + 4, SKULL[2] - 14 * HEAD, 180, 16 * HEAD);
      this.pivoted = true;
      giantHead();
      this.pivoted = false;
      blocksAt(0, 0, 0, 0);
      bone("root", "", null);
   }

   private boolean pivoted;

   /** The head hangs on the neck here, not on nothing. */
   @Override
   void bone(String name, String parent, double[] pivot) {
      super.bone(name, this.pivoted && name.equals("skull") ? "neck" : parent, pivot);
   }

   // ---------------------------------------------------------------- the harness

   private void harness() {
      blocksAt(0, 0, 0, 0);
      // the reins, one block long, to be drawn out to the bit: they begin at his seat
      for (int s = -1; s <= 1; s += 2) {
         String n = s < 0 ? "reinR" : "reinL";
         bone(n, "root", v(s * 14, 6, -52));
         for (int i = 0; i < 20; i++) {
            double z = -52 - i / 20.0, e = z - 1.14 / 20;
            for (int q = -1; q <= 1; q += 2) {
               if (i % 2 == 0) {
                  bar(v(s * 14 + q * .34, 6, z), v(s * 14 + q * .34, 6, e), v(1, 0, 0), .2, .2, IRONB);
               } else {
                  bar(v(s * 14, 6 + q * .34, z), v(s * 14, 6 + q * .34, e), v(1, 0, 0), .2, .2, IRONB);
               }
            }
         }
         // and from his hands to the rings in its neck
         bone(s < 0 ? "seatR" : "seatL", "root", v(s * 2.4, CHAIN, SEAT));
         double[] a = v(s * 2.4, CHAIN, SEAT), b = v(s * 14, 6, -52);
         for (int i = 0; i < 12; i++) {
            bar(mix(a, b, i / 12.0), mix(a, b, (i + 1.2) / 12), i % 2 == 0 ? v(0, 1, 0) : v(1, 0, 1), .62, .2, IRONB);
         }
         bone("root", "", null);
         limb(v(s * 11, 3, -51), v(s * 14, 6, -52), .9, IRONB);
         ring(v(s * 14, 6, -52), v(0, 0, 1), 1.1, .35, .4, 9, IRONB, 0);
      }
      bone("root", "", null);
      // ropes that hold the panniers, over the flank to the girth and the spine
      for (int s = -1; s <= 1; s += 2) {
         for (double[] r : new double[][] {{38, 2, 4, 30, .2, -7}, {38, 2, 20, 28, .4, 21}, {50, 2, 4, 32, 4.6, -7.6}, {50, 2, 20, 27, .5, 24}}) {
            tube(v(s * r[0], r[1], r[2]), v(s * r[3], r[4], r[5]), r[0] > 45 ? .9 : .4, .34, HIDE);
         }
         for (int k = 0; k < 2; k++) {
            box(s * 28 - .5, -.1, 20.6 + k * 3 - .5, s * 28 + .5, 1.1, 21.6 + k * 3, OAKD);
         }
      }
      // bells on short straps, that say each step again
      for (int i = 0; i < BELLS; i++) {
         double[] b = bell(i);
         bone("bell" + i, "root", v(b[0], b[1], b[2]));
         limb(v(b[0], b[1] + .1, b[2]), v(b[0], b[1] - .7, b[2]), .08, HIDE);
         bellAt(b[0], b[1] - .7, b[2], .36);
         bone("root", "", null);
      }
      // ribbons tied into the hawthorn by those who lived here
      for (int i = 0; i < 7; i++) {
         double g = i * 2.4, r = 2 + 2.4 * hash(i, 1, 81), x = GateB6Place.TREE_X + .5 + Math.cos(g) * r, z = GateB6Place.TREE_Z + 2.5 + Math.sin(g) * r, y = 4.6;
         bone("rib" + i, "root", v(x, y, z));
         bar(v(x, y + .3, z), v(x, y - 1.2 - .5 * hash(i, 2, 81), z), v(1, 0, 0), .16, .04, i % 3 == 0 ? OXBLOOD : i % 3 == 1 ? FLOWERW : STRAWC);
      }
      bone("root", "", null);
   }

   /** Where the bells hang: on the girth's south side, and at both gangways. */
   private static double[] bell(int i) {
      int s = i % 2 == 0 ? 1 : -1;
      return switch (i / 2) {
         case 0 -> v(s * 8, 3.4, -6.9);
         case 1 -> v(s * 13, 3.4, -6.9);
         case 2 -> v(s * 19, 3.4, -6.9);
         default -> v(s * 4.6, 9.4, 56);
      };
   }

   private void birds() {
      for (int i = 0; i < BIRDS; i++) {
         String n = "f" + (char)('A' + i);
         blocksAt(0, 0, 0, 0);
         bone(n, "root", v(0, 0, 0));
         limb(v(0, 0, -.7), v(0, .04, .6), .3, FLOWERW);
         limb(v(0, .05, .5), v(0, .1, 1.1), .18, FLOWERW);
         limb(v(0, .1, 1.05), v(0, .06, 1.35), .08, OAK);
         for (int s = -1; s <= 1; s += 2) {
            String w = n + (s < 0 ? "R" : "L");
            bone(w, n, v(s * .12, .08, 0));
            bar(v(s * .1, .08, .05), v(s * 1.1, .14, -.05), v(0, 0, 1), .5, .06, FLOWERW);
            bone(w + "t", w, v(s * 1.1, .14, -.05));
            bar(v(s * 1.05, .14, -.05), v(s * 1.9, .1, -.35), v(0, 0, 1), .34, .05, HUSKD);
         }
      }
      bone("root", "", null);
   }
}
