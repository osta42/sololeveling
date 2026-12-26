package com.sololeveling;

import static com.sololeveling.Sculpt.CLOTH;
import static com.sololeveling.Sculpt.ROCK;
import static com.sololeveling.Sculpt.TILE;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is drawn in Rope City over its real blocks (docs/gates/c5-rope-city.md, section 6): every rope, the houses that hang out of reach, cloth, birds, and the leaves as they fall. */
public final class GateC5Shapes extends GateC5Bodies {
   /** The houses that hang: x, floor, z, the way they look, how long the rope over them is. Two and two are joined by a bridge. */
   public static final double[][] HOUSES = {{-16, 9, -45, 30, 14}, {15, 12, -48, -24, 13}, {-24, -9, -36, 60, 19}, {24, -7, -37, -50, 19}, {-9, 16, -62, 14, 12}, {11, 6, -66, -10, 19}, {-19, 18, -78, 24, 13}, {20, 17, -82, -30, 14},
      {-7, -12, -55, 0, 20}, {13, -16, -60, -20, 22}, {-15, -18, -72, 24, 22}, {3, 22, -90, 0, 13}, {24, 9, -7, -78, 14}, {-22.5, 13, 2, 72, 13}, {22, -9, 29, -120, 20}, {-24, 7, 33, 130, 15}};
   /** From a house's floor up to where its own ropes meet. */
   public static final double SLING = 9;
   /** The floor of the valley, where they stand in the end. */
   public static final double VALLEY = -44;
   public static final int SWIFTS = 14, LINES = 8;
   /** The Great Knot, over the middle of the square. */
   public static final double KNOT = 26;
   /** A leaf in its own frame: its pin stands at the origin, the leaf reaches away along +z. */
   public static final double PIN = 5.6, HINGE = 1.0, LONG = 9.8, STAY_Y = 9, STAY_Z = 4.4, CORNER = 9.0, LOW = Math.hypot(9.1, 5.6);
   private static final Mat[] ROCKS = {mat(CLOTH, 0, .03, 0xa85a34, 0x9d5230, 0xb3633b), mat(CLOTH, 0, .03, 0xc47a48, 0xb86f40, 0xcf8652), mat(CLOTH, 0, .03, 0xd8a06a, 0xcc9460, 0xe2ac76), mat(CLOTH, 0, .03, 0x94482c, 0x894228, 0x9f5032), mat(CLOTH, 0, .03, 0xe6c396, 0xdab78a, 0xeecda2),
      mat(CLOTH, 0, .03, 0xb86a3e, 0xac6238, 0xc37446)};
   private static final Mat MEADOW = mat(ROCK, 0, .05, 0x6f9a46, 0x648e3e, 0x7ba850), RIVER = mat(TILE, .05, .9, 0x4f9cb4, 0x448fa8, 0x5caac0);

   private GateC5Shapes(SculptProps to) {
      super(to);
   }

   static final List<String> ALL = List.of("hall", "leaf", "windlass", "span0", "span1", "tin", "hat", "wash0", "wash1", "wash2", "rigger", "ballast", "foreman", "ropewalker");

   static void make(String name, SculptProps s) {
      GateC5Shapes d = new GateC5Shapes(s);
      switch (name) {
         case "hall" -> d.hall();
         case "leaf" -> d.leaf();
         case "windlass" -> d.windlass();
         case "span0" -> d.span(14);
         case "span1" -> d.span(11);
         case "tin" -> d.tin();
         case "hat" -> d.hat();
         case "rigger" -> d.riggerWhole();
         case "ballast" -> d.ballastWhole(false);
         case "foreman" -> d.ballastWhole(true);
         case "ropewalker" -> d.lord();
         default -> d.washWhole(name.charAt(name.length() - 1) - '0');
      }
   }

   // ---------------------------------------------------------------- warnings on the ground

   /** A strip one block long, for the art to draw out: this wide. */
   private void lane(double wide) {
      blocksAt(0, 0, 0, 0);
      bone("lane", "root", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) {
         box(s * wide / 2 - .05, .05, 0, s * wide / 2 + .05, .1, 1, VIOLET);
      }
      box(-wide / 2, .05, .985, wide / 2, .1, 1, VIOLET);
      for (int i = 0; i < 7; i++) {
         box(-wide * .28, .04, .08 + i * .13, wide * .28, .08, .095 + i * .13, VIOLET);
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

   // ---------------------------------------------------------------- who is here

   private void washWhole(int kind) {
      at(0, 0, 0, 0, 1);
      washing(kind);
      lane(1.4);
      fan("slap", 90);
   }

   private void riggerWhole() {
      at(0, 0, 0, 0, 1);
      rigger();
      lane(1.2);
      fan("hook", 100);
      // the grapnel in the air, and its line, one block long
      blocksAt(0, 0, 0, 0);
      bone("line", "root", v(0, 1.35, .4));
      box(-.04, 1.31, .4, .04, 1.39, 1.4, HEMP);
      bone("grapnel", "root", v(0, 1.35, .4));
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3, c = Math.cos(a), s = Math.sin(a);
         limb(v(0, 1.35, .7), v(c * .22, 1.35 + s * .22, .78), .07, BLADE);
         limb(v(c * .22, 1.35 + s * .22, .78), v(c * .26, 1.35 + s * .26, .5), .06, BLADE);
      }
      limb(v(0, 1.35, .3), v(0, 1.35, .74), .1, IRONC);
      // the line it swings on
      bone("swing", "root", v(0, 2.6, 0));
      box(-.05, 2.6, -.05, .05, 12.6, .05, HEMP);
      bone("root", "", null);
   }

   private void ballastWhole(boolean elite) {
      at(0, 0, 0, 0, elite ? 1.3 : 1);
      ballast();
      if (elite) {
         // a bell for a hat, off somebody's front door
         bone("bell", "head", v(0, 47, 0));
         ring(v(0, 40, 0), v(0, 1, 0), 9.6, 1.4, 2, 14, MARI, 0);
         for (int i = 0; i < 14; i++) {
            double a = Math.PI * 2 * i / 14, c = Math.cos(a), q = Math.sin(a);
            bar(v(c * 9, 40.6, q * 9), v(c * 6.6, 46, q * 6.6), v(-q, 0, c), 4.2, 1, BRASSY);
            bar(v(c * 6.6, 46, q * 6.6), v(c * 5, 51, q * 5), v(-q, 0, c), 3, 1, BRASSY);
         }
         disc(v(0, 51.6, 0), v(0, 1, 0), 5.4, 1.4, 7, BRASSY);
         limb(v(0, 40, 0), v(0, 36.4, 0), 2.4, IRONC);
         ring(v(0, 53.6, 0), v(1, 0, 0), 1.8, .9, .9, 8, IRONC, 0);
      }
      fan("fist", 120);
      bone("root", "", null);
   }

   private static final Mat BRASSY = mat(Sculpt.METAL, 0, .9, 0xcf9a3c, 0xbf8b32, 0xdfae52);

   private void lord() {
      at(0, 0, 0, 0, 1);
      ropewalker();
      lane(1.3);
      fan("sweep", 200);
      blocksAt(0, 0, 0, 0);
      // the second blow of the sweep: straight down before him
      bone("chop", "root", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) {
         box(s * .9 - .05, .05, .6, s * .9 + .05, .1, 6.8, VIOLET);
      }
      box(-.9, .05, 6.7, .9, .1, 6.8, VIOLET);
      for (int i = 0; i < 6; i++) {
         box(-.55, .04, 1.2 + i * .95, .55, .08, 1.3 + i * .95, VIOLET);
      }
      // his noose: the line one block long, and the loop at its end
      bone("noose", "root", v(0, 2.6, .8));
      box(-.05, 2.55, .8, .05, 2.65, 1.8, HEMP);
      bone("loop", "root", v(0, 2.6, .8));
      ring(v(0, 2.6, 1.5), v(0, 1, 0), .7, .11, .11, 14, HEMP, 0);
      ring(v(0, 2.6, .82), v(0, 0, 1), .13, .1, .16, 6, HEMPD, 0);
      // the line he walks in on
      bone("wire", "root", v(0, 0, 0));
      limb(v(0, -.12, 1), v(0, 5.4, -26), .2, HEMP);
      // what he runs down into
      bone("heap", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         ring(v((hash(i, 1, 5) - .5) * .5, .1 + i * .11, (hash(i, 2, 5) - .5) * .5), v((hash(i, 3, 5) - .5) * .2, 1, (hash(i, 4, 5) - .5) * .2), 1.15 - i * .13, .15, .15, 18, i % 2 == 0 ? HEMP : HEMPD, 0);
      }
      bone("root", "", null);
   }

   private void hat() {
      at(0, -73 / 16.0, 0, 0, 1);
      turned(0, 0, new double[][] {{15, 74.6}, {10.5, 76.4}, {5.4, 78.4}, {1, 82.4}}, 16, .8, STRAW, STRAW, STRAWD);
      ring(v(0, 74.5, 0), v(0, 1, 0), 15, .8, 1.1, 20, STRAWD, 0);
      ring(v(0, 78.6, 0), v(0, 1, 0), 5.4, .7, 1.5, 12, CORAL, 0);
      disc(v(0, 82.4, 0), v(0, 1, 0), 1.3, 1, 4, TAR);
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 4; i++) {
         ring(v((hash(i, 1, 5) - .5) * .3, .07 + i * .05, (hash(i, 2, 5) - .5) * .3), v(.05 * i, 1, 0), 1.25 - i * .1, .13, .13, 18, i % 2 == 0 ? HEMP : HEMPD, 0);
      }
   }

   // ---------------------------------------------------------------- the square

   /** One leaf of the square, seen from its pin: the pin, the stay, and the boards once they are no blocks any more. */
   private void leaf() {
      blocksAt(0, 0, 0, 0);
      double knotY = KNOT - 2.2, knotZ = -PIN + 2.2;
      // the pin: a post, and the rope made fast round it
      box(-.34, 0, -.34, .34, .16, .34, WOODD);
      box(-.17, .1, -.17, .17, .5, .17, WOODD);
      bone("pin", "root", v(0, .4, 0));
      box(-.17, .5, -.17, .17, 1.5, .17, WOODD);
      limb(v(-.5, 1.12, 0), v(.5, 1.12, 0), .15, IRONC);
      disc(v(0, 1.54, 0), v(0, 1, 0), .25, .12, 5, IRONC);
      for (int i = 0; i < 4; i++) {
         ring(v(0, .62 + i * .12, 0), v(.06, 1, .04 * i), .26, .11, .12, 9, i % 2 == 0 ? HEMP : HEMPD, 0);
      }
      bone("pinglow", "pin", v(0, .4, 0));
      ring(v(0, .8, 0), v(0, 1, 0), .4, .06, .1, 12, VIOLET, 0);
      ring(v(0, 1.3, 0), v(0, 1, 0), .32, .06, .08, 12, VIOLET, 0);
      disc(v(0, 1.62, 0), v(0, 1, 0), .16, .1, 4, VIOLET);
      ring(v(0, .06, 0), v(0, 1, 0), .8, .08, .05, 20, VIOLET, 0);
      // from the pin up to the knot, and out over it to the ring
      bone("up", "root", v(0, knotY, knotZ));
      limb(v(0, 1.1, 0), v(0, knotY, knotZ), .15, HEMP);
      bone("stay", "root", v(0, knotY, knotZ));
      limb(v(0, knotY, knotZ), v(0, STAY_Y, STAY_Z), .26, HEMP);
      for (int i = 0; i < 5; i++) {
         ring(v(0, STAY_Y + .4 + i * .16, STAY_Z - .22 - i * .08), v(0, 1, -.5), .17, .1, .14, 7, HEMPD, 0);
      }
      ring(v(0, STAY_Y - .1, STAY_Z), v(1, 0, 0), .42, .14, .16, 12, IRONC, 0);
      bone("vstay", "stay", v(0, knotY, knotZ));
      limb(v(0, knotY, knotZ), v(0, STAY_Y, STAY_Z), .32, VIOLET);
      // two ropes from the ring to the leaf's outer corners; made hanging straight down, so that the art can point them
      bone("low", "root", v(0, STAY_Y, STAY_Z));
      for (int s = -1; s <= 1; s += 2) {
         limb(v(0, STAY_Y, STAY_Z), v(s * 3.9, STAY_Y - LOW, STAY_Z), .2, HEMP);
      }
      bone("vlow", "low", v(0, STAY_Y, STAY_Z));
      for (int s = -1; s <= 1; s += 2) {
         limb(v(0, STAY_Y, STAY_Z), v(s * 3.9, STAY_Y - LOW, STAY_Z), .26, VIOLET);
      }
      // round the boards that will go
      bone("edge", "root", v(0, 0, HINGE));
      double t = Math.tan(Math.PI / 8);
      for (int s = -1; s <= 1; s += 2) {
         bar(v(s * (PIN + HINGE) * t, .07, HINGE), v(s * (PIN + LONG + .4) * t, .07, LONG + .4), v(0, 1, 0), .06, .2, VIOLET);
      }
      bar(v(-(PIN + HINGE) * t, .07, HINGE), v((PIN + HINGE) * t, .07, HINGE), v(0, 1, 0), .06, .2, VIOLET);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI / 8 * (i / 4.0 - 1), b = Math.PI / 8 * ((i + 1) / 4.0 - 1), r = PIN + LONG + .4;
         bar(v(Math.sin(a) * r, .07, Math.cos(a) * r - PIN), v(Math.sin(b) * r, .07, Math.cos(b) * r - PIN), v(0, 1, 0), .06, .2, VIOLET);
      }
      for (int i = 0; i < 4; i++) {
         double r = PIN + 2.4 + i * 2.1, half = r * t * .72;
         bar(v(-half, .06, r - PIN), v(half, .06, r - PIN), v(0, 1, 0), .04, .1, VIOLET);
      }
      // the leaf itself
      bone("deck", "root", v(0, -.5, HINGE));
      for (int i = 0; i < 10; i++) {
         double r = PIN + HINGE + .5 + i, half = r * t * .985;
         bar(v(-half, -.5, r - PIN), v(half, -.5, r - PIN), v(0, 0, 1), .97, .96, i % 5 == 2 ? WOODD : i % 2 == 0 ? WOODC : STRAWD);
      }
      for (int s = -1; s <= 1; s += 2) {
         limb(v(s * 2.3, -1.3, HINGE + .2), v(s * 3.3, -1.3, LONG + .6), .7, WOODD);
         limb(v(s * 3.9, -.2, LONG), v(s * 3.9, .5, LONG), .3, IRONC);
      }
      for (int i = 0; i < 7; i++) {
         double a = Math.PI / 8 * (i / 3.0 - 1) * .94, r = PIN + LONG + .1, x = Math.sin(a) * r, z = Math.cos(a) * r - PIN;
         box(x - .12, 0, z - .12, x + .12, 1, z + .12, WOODD);
         if (i > 0) {
            double b = Math.PI / 8 * ((i - 1) / 3.0 - 1) * .94;
            for (double y : new double[] {.45, .85}) {
               limb(v(x, y, z), v(Math.sin(b) * r, y, Math.cos(b) * r - PIN), .12, WOODD);
            }
         }
      }
      bone("root", "", null);
   }

   /** The Windlass: it holds the whole city, and nobody has turned it for a long time. Its skipping rope lies along +z. */
   private void windlass() {
      blocksAt(0, 0, 0, 0);
      turned(0, 0, new double[][] {{1.62, 0}, {1.55, .32}, {1.2, .5}}, 12, .16, WOODD, WOODC);
      bone("drum", "root", v(0, 0, 0));
      turned(0, 0, new double[][] {{1.1, .4}, {.92, 1.0}, {.92, 1.7}, {1.18, 2.2}, {1.3, 2.35}}, 12, .2, WOODC, WOODC, WOODD);
      disc(v(0, 2.5, 0), v(0, 1, 0), 1.34, .34, 8, WOODD);
      disc(v(0, 2.72, 0), v(0, 1, 0), .8, .16, 6, IRONC);
      for (int i = 0; i < 6; i++) {
         ring(v(0, .72 + i * .2, 0), v(.03, 1, .02), 1.02 + (i % 2) * .03, .2, .2, 18, i % 2 == 0 ? HEMP : HEMPD, 0);
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .3, c = Math.cos(a), s = Math.sin(a);
         limb(v(c * .7, 2.5, s * .7), v(c * 2.35, 2.42, s * 2.35), .17, WOODC);
         ring(v(c * 2.2, 2.43, s * 2.2), v(c, 0, s), .12, .06, .3, 6, i % 2 == 0 ? CORAL : INDIGO, 0);
      }
      ring(v(0, 2.5, 0), v(0, 1, 0), 1.38, .1, .2, 20, IRONC, 0);
      // the four ropes of the middle, straight up into the knot
      bone("root", "", null);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i + .4, c = Math.cos(a), s = Math.sin(a);
         limb(v(c * 6.1, -.1, s * 6.1), v(c * 2.2, KNOT - 1.6, s * 2.2), .22, HEMPD);
         ring(v(c * 6.1, .16, s * 6.1), v(0, 1, 0), .24, .12, .2, 8, HEMP, 0);
      }
      // the rope that is swept round the square at the height of a shin
      bone("skip", "root", v(0, 0, 0));
      limb(v(0, .5, 1.5), v(0, .42, 16.4), .2, VIOLET);
      for (int i = 0; i < 14; i++) {
         ring(v(0, .46, 2.2 + i * 1.05), v(0, 0, 1), .17, .08, .2, 7, HEMP, 0);
      }
      bone("turns", "root", v(0, 0, 0));
      for (int i = 0; i < 3; i++) {
         double r = 5 + i * 4.6;
         for (int k = 0; k < 7; k++) {
            double a = .06 + k * .055, b = a + .035;
            bar(v(Math.sin(a) * r, .07, Math.cos(a) * r), v(Math.sin(b) * r, .07, Math.cos(b) * r), v(0, 1, 0), .06, .24 - k * .025, VIOLET);
         }
      }
      bone("root", "", null);
   }

   /** The last bridge, from the square's rim outward along +z, in four lengths that hang on each other; the ropes one holds are there once it is up. */
   private void span(int rows) {
      blocksAt(0, 0, 0, 0);
      int each = (rows + 3) / 4;
      for (int k = 0; k < 4; k++) {
         double z0 = k * each;
         bone("s" + k, k == 0 ? "root" : "s" + (k - 1), v(0, -GateC5Town.sag((rows - z0) / rows, rows - 1) - .5, z0));
         for (int i = k * each; i < Math.min(rows, (k + 1) * each); i++) {
            double y = -GateC5Town.sag((i + .5) / rows, rows - 1);
            box(-2.5, y - .5, i + .03, 2.5, y, i + .97, i % 4 == 0 ? WOODD : i % 2 == 0 ? WOODC : STRAWD);
         }
         for (int s = -1; s <= 1; s += 2) {
            double y = -GateC5Town.sag((z0 + .5) / rows, rows - 1);
            limb(v(s * 2.62, y - .3, z0), v(s * 2.62, -GateC5Town.sag(Math.min(1, (z0 + each) / rows), rows - 1) - .3, Math.min(rows, z0 + each)), .14, HEMP);
         }
      }
      bone("hold", "root", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) {
         for (double y : new double[] {.55, 1.15}) {
            tube(v(s * 3, y, 0), v(s * 3, y, rows), rows * .05, .1, HEMP);
         }
      }
      bone("root", "", null);
   }

   /** One end of the children's telephone. */
   private void tin() {
      blocksAt(0, 0, 0, 0);
      box(-.1, 0, -.1, .1, 1.3, .1, WOODD);
      box(-.16, 1.26, -.12, .16, 1.34, .12, WOODC);
      bone("tin", "root", v(0, 1.34, 0));
      ring(v(0, 1.52, 0), v(0, 0, 1), .15, .03, .34, 12, BLADE, 0);
      ring(v(0, 1.52, .16), v(0, 0, 1), .165, .04, .03, 12, IRONC, 0);
      disc(v(0, 1.52, -.15), v(0, 0, 1), .15, .02, 6, IRONC);
      ring(v(0, 1.52, 0), v(0, 0, 1), .157, .03, .16, 12, CORAL, 0);
      bone("hum", "tin", v(0, 1.52, 0));
      ring(v(0, 1.52, .3), v(0, 0, 1), .26, .03, .03, 14, LAMPC, 0);
      ring(v(0, 1.52, .42), v(0, 0, 1), .38, .03, .03, 16, LAMPC, 0);
      bone("root", "", null);
   }

   // ---------------------------------------------------------------- everything over, under and round it

   private void awning(double x, double y, double z, int s, int half, int seed) {
      Mat cloth = seed % 4 == 0 ? MARI : seed % 4 == 1 ? CORAL : seed % 4 == 2 ? SKYC : MARI;
      for (int q = -half; q <= half; q++) {
         bar(v(x, y, z + q), v(x - s * 1.9, y - .75, z + q), v(0, 0, 1), .98, .07, (q + 20) % 2 == 0 ? LINENW : cloth);
      }
   }

   private void hall() {
      blocksAt(0, 0, 0, 0);
      bone("root", "", null);
      double sz = GateC5Town.SZ;
      // the Great Knot and what holds it
      at(0, KNOT, sz, 0, 16);
      knot(0, 0, 0, 3.4, 2.1, 18, HEMP, HEMPD);
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * (i + .25) / 9;
         int s = Math.cos(a) > 0 ? 1 : -1;
         double z = Math.clamp(sz + Math.sin(a) * 34, -48, 40);
         tube(v(Math.cos(a) * 2.6, KNOT + .6, sz + Math.sin(a) * 2.6), v(s * 44, 31 + 6 * hash(i, 3, 6), z), 1.6, .62, i % 2 == 0 ? HEMP : HEMPD);
      }
      // shades over the doors
      for (int s = -1; s <= 1; s += 2) {
         int[] all = s < 0 ? GateC5Town.WEST : GateC5Town.EAST;
         for (int i = 0; i < all.length; i++) {
            awning(s * 40.5, 9.4, all[i], s, 3, i + 1);
         }
      }
      for (int[] one : GateC5Town.CLIFF) {
         awning(one[0] * (GateC5Town.front(one) - .5), one[2] + 3.6, one[1], one[0], one[3], Math.abs(one[1]));
      }
      homes();
      far();
      cloth();
      court();
      strings();
      for (int i = 0; i < SWIFTS; i++) {
         swiftOn(i);
      }
      blocksAt(0, 0, 0, 0);
      bone("root", "", null);
   }

   private void homes() {
      for (int i = 0; i < HOUSES.length; i++) {
         double[] h = HOUSES[i];
         blocksAt(0, 0, 0, 0);
         bone("h" + i, "root", v(h[0], h[1], h[2]));
         blocksAt(h[0], h[1], h[2], h[3]);
         double w = 4 + hash(i, 1, 2) * 2.2, d = 3.6 + hash(i, 2, 2) * 1.4, high = 2.7 + hash(i, 3, 2) * .5;
         hut(i * 5 + 2, w, d, high, SLING);
         // a chimney, and the lamps that are lit when it stands in the valley
         box(w * .28, high + .4, -d * .3, w * .28 + .5, high + 2.3, -d * .3 + .5, STONEW2);
         bone("lit" + i, "h" + i, v(0, 0, 0));
         for (int s = -1; s <= 1; s += 2) {
            if (w > 3.4) {
               box(s * (w / 2 - .85) - .36, 1.12, d / 2 + .04, s * (w / 2 - .85) + .36, 1.95, d / 2 + .08, LAMPC);
            }
            box(s * w / 2 + s * .04, 1.12, -.4, s * w / 2 + s * .08, 1.95, .4, LAMPC);
         }
         blocksAt(0, 0, 0, 0);
         // its own rope, from the great one that crosses the canyon
         double top = h[1] + SLING + h[4];
         bone("r" + i, "root", v(h[0], top, h[2]));
         limb(v(h[0], top, h[2]), v(h[0], h[1] + SLING, h[2]), .24, i % 2 == 0 ? HEMP : HEMPD);
         bone("root", "", null);
         double t = (h[0] + 44) / 88, sag = 2.4 * 4 * t * (1 - t);
         tube(v(-44, top + sag, h[2] - 2), v(44, top + sag, h[2] + 2), 2.4, .36, i % 2 == 0 ? HEMP : HEMPD);
      }
      for (int i = 0; i + 1 < HOUSES.length - 4; i += 2) {
         double[] a = HOUSES[i], b = HOUSES[i + 1], d = Sculpt.norm(v(b[0] - a[0], 0, b[2] - a[2])), n = v(-d[2] * .8, 0, d[0] * .8);
         double[] p = v(a[0] + d[0] * 3.4, a[1] - .1, a[2] + d[2] * 3.4), q = v(b[0] - d[0] * 3.4, b[1] - .1, b[2] - d[2] * 3.4);
         bone("b" + i / 2, "h" + i, p);
         int planks = (int)(Math.hypot(q[0] - p[0], q[2] - p[2]) * 1.5);
         for (int k = 0; k <= planks; k++) {
            double t = k / (double)planks;
            double[] c = Sculpt.mix(p, q, t);
            c[1] -= 1.8 * 4 * t * (1 - t);
            bar(v(c[0] - n[0], c[1], c[2] - n[2]), v(c[0] + n[0], c[1], c[2] + n[2]), d, .5, .1, k % 4 == 0 ? WOODD : WOODC);
         }
         for (int s = -1; s <= 1; s += 2) {
            tube(v(p[0] + n[0] * s, p[1] + 1, p[2] + n[2] * s), v(q[0] + n[0] * s, q[1] + 1, q[2] + n[2] * s), 1.6, .1, HEMP);
         }
      }
      bone("root", "", null);
   }

   /** The canyon beyond the last block: coarser the farther it is, and in the end only haze. */
   private void far() {
      for (int s = -1; s <= 1; s += 2) {
         for (int k = 0; k < 20; k++) {
            double z = -50.5 - k * 6, w = 38 + 5 * Sculpt.blob(k * 9 + 40, s * 40 + 60, 7) - k * .55;
            for (int j = 0; j < 23; j++) {
               double y = -46 + j * 4.2, out = w + Math.floor(j / 3.0) * 1.5 + 2.4 * hash(k, j, 13 + s) - (j < 4 ? (4 - j) * 1.6 : 0);
               if (y > 40 + k * .5) {
                  break;
               }
               box(s > 0 ? out : -out - 9, y, z - 6, s > 0 ? out + 9 : -out, y + 4.2, z, ROCKS[(int)(hash((int)(j + 1.7 * Sculpt.blob(k * 5, s + 9, 3)), 3, 41) * 6)]);
               if (hash(k, j, 77) > .62 && j > 3) {
                  box(s > 0 ? out - .5 : -out - 4, y + 4.1, z - 5, s > 0 ? out + 4 : -out + .5, y + 4.6, z - 1, LEAFG);
               }
            }
         }
      }
      for (int k = 0; k < 20; k++) {
         double z = -50.5 - k * 6, r = GateC5Town.river(z - 3);
         box(-44, -45, z - 6, r - 3.4, -44, z, MEADOW);
         box(r + 3.4, -45, z - 6, 44, -44, z, MEADOW);
         box(r - 3.6, -45.4, z - 6, r + 3.6, -44.25, z, RIVER);
         for (int t = 0; t < 2; t++) {
            double x = (hash(k, t, 51) - .5) * 50, big = 2.4 + 2 * hash(k, t, 52);
            if (Math.abs(x - r) > 7) {
               box(x - .4, -44, z - 3.4, x + .4, -41, z - 2.6, WOODD);
               box(x - big / 2, -41.6, z - 3 - big / 2, x + big / 2, -41.6 + big * .8, z - 3 + big / 2, LEAFG);
               box(x - big * .35, -41.2, z - 3 - big * .62, x + big * .35, -41.2 + big * .95, z - 3 + big * .62, LEAFG);
            }
         }
      }
   }

   /** Lines from wall to wall with washing and flags on them, each a bone that sways. */
   private void cloth() {
      double[][] at = {{-37, 13, -30, -4, 17, -46, 14, 1}, {5, 11, -46, 37, 14, -30, 13, 2}, {-38, 8, 6, -17, 11, -2, 10, 3}, {38, 12, 0, 19, 8, -4, 9, 4}, {-38, 24, -52, 38, 22, -56, 24, 5}, {-40, 30, -8, 40, 27, 4, 26, 6}, {-36, -4, -66, 36, -6, -62, 20, 7}, {-38, 14, 27, 38, 16, 30, 26, 8}};
      for (int i = 0; i < LINES; i++) {
         double[] l = at[i];
         bone("w" + i, "root", v((l[0] + l[3]) / 2, (l[1] + l[4]) / 2, (l[2] + l[5]) / 2));
         washline(v(l[0], l[1], l[2]), v(l[3], l[4], l[5]), l[6] > 18 ? 2.6 : 1.4, (int)l[6], (int)l[7]);
      }
      bone("root", "", null);
   }

   /** The court's own lines, over the heads of those who cross it. */
   private void court() {
      for (int i = 0; i < GateC5Town.LINES.length; i++) {
         int[] l = GateC5Town.LINES[i];
         bone("c" + i, "root", v((l[0] + l[2]) / 2.0, 2.9, (l[1] + l[3]) / 2.0));
         washline(v(l[0], 2.9, l[1]), v(l[2], 2.9, l[3]), .25, 9, 20 + i);
      }
      for (int i = 0; i < GateC5Town.STREET.length; i++) {
         int s = GateC5Town.STREET[i][0], z = GateC5Town.STREET[i][1];
         bone("d" + i, "root", v(s * 35, 3.6, z));
         washline(v(s * 31, 2.9, z), v(s * 39, 4.3, z), .2, 6, 40 + i);
      }
      bone("root", "", null);
   }

   /** The string between the two tins: which it is depends on the arrangement. */
   private void strings() {
      for (int i = 0; i < 2; i++) {
         double[] a = GateC5Town.TINS[i][0], b = GateC5Town.TINS[i][1];
         bone("t" + i, "root", v(a[0], a[1], a[2]));
         tube(v(a[0], a[1] + 1.52, a[2]), v(b[0], b[1] + 1.52, b[2]), .5, .035, LINENW);
      }
      bone("root", "", null);
   }

   private void swiftOn(int i) {
      String n = "b" + (char)('A' + i);
      blocksAt(0, 0, 0, 0);
      bone(n, "root", v(0, 0, 0));
      limb(v(0, 0, -.35), v(0, .03, .4), .16, INDIGOD);
      limb(v(0, 0, -.3), v(.14, 0, -.7), .06, INDIGOD);
      limb(v(0, 0, -.3), v(-.14, 0, -.7), .06, INDIGOD);
      for (int s = -1; s <= 1; s += 2) {
         bone(n + (s < 0 ? "R" : "L"), n, v(s * .06, 0, 0));
         bar(v(s * .05, 0, .1), v(s * .6, 0, 0), v(0, 0, 1), .26, .05, INDIGOD);
         bar(v(s * .58, 0, .02), v(s * 1.15, .02, -.4), v(0, 0, 1), .16, .04, INDIGOD);
      }
      bone("root", "", null);
   }
}
