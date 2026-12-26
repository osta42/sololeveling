package com.sololeveling;

import static com.sololeveling.Sculpt.GLOW;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is drawn at the Iron Carousel over its real blocks (docs/gates/d6-iron-carousel.md, section 6): the decks and the roof that turn, everything that hangs, moves or shines. */
public final class GateD6Shapes extends GateD6Bodies {
   private static final Mat REDBULB = mat(GLOW, 2.1, 0, 0xff4a34);
   private static final Mat DROP = mat(GLOW, .5, 0, 0x7fa4b6);
   /** The horses under the roof: twelve outside, four inside. */
   public static final int HORSES = 16;
   /** Cells of rain to a side, how wide each is, and after how many blocks its streaks begin again. */
   public static final int CELLS = 7, CELL = 5, FALL = 8;
   public static final int[] WHEEL = {-46, 34, -66};
   static final double WHEEL_R = 32;
   /** Horses are this much larger than they are drawn, under the roof and on the rails. */
   private static final double BIG = 1.3;

   private GateD6Shapes(SculptProps to) {
      super(to);
   }

   static final List<String> ALL = List.of("hall", "gear0", "gear1", "gear2", "rails", "ride", "mark", "hoop", "roller", "lever", "ringarm", "striker", "queue", "car", "galloper0", "galloper1", "galloper2", "drumhorse", "hoopla", "ringmaster");

   static void make(String name, SculptProps s) {
      GateD6Shapes d = new GateD6Shapes(s);
      switch (name) {
         case "hall" -> d.hall();
         case "gear0", "gear1", "gear2" -> d.gear();
         case "rails" -> d.rails();
         case "ride" -> d.ride();
         case "mark" -> d.mark();
         case "hoop" -> d.hoop();
         case "roller" -> d.roller();
         case "lever" -> d.lever();
         case "ringarm" -> d.ringarm();
         case "striker" -> d.striker();
         case "queue" -> d.queue();
         case "car" -> d.car();
         case "drumhorse" -> d.drumhorse();
         case "hoopla" -> d.ringman();
         case "ringmaster" -> d.lord();
         default -> d.steed(name.charAt(name.length() - 1) - '0');
      }
   }

   /** The angle a horse under the roof hangs at, from the east toward the south, how far out, and how high at rest. */
   public static double[] horse(int k) {
      boolean out = k < 12;
      return new double[] {Math.PI * 2 * (out ? k / 12.0 : (k - 12) / 4.0) + (out ? .1 : .45), out ? 16.4 : 9.4, (out ? 4.9 : 4.3) + .7 * Math.sin(k * 2.1)};
   }

   static double tent(double r) {
      double t = (21 - r) / 21;
      return 12.6 + 3.2 * t + 12.6 * t * t * t;
   }

   private void lathe(double[][] p, int parts, double thick, Mat... m) {
      turned(0, 0, p, parts, thick, m);
   }

   // ================================================================ the whole place

   private void hall() {
      decks();
      roof();
      drum();
      upper();
      for (int arr = 0; arr < 2; arr++) {
         little(arr);
      }
      stalls();
      strings();
      arch();
      engine();
      winter();
      wheel();
      switchback();
      rain();
      reds();
      bone("root", "", null);
   }

  /** Every group of bulbs once more in red, for the red gate: the art shows the one or the other. */
   private void reds() {
      for (Sculpt.Bone bone : java.util.List.copyOf(this.to.bones)) {
         if (bone.boxes.isEmpty() || !bone.name.matches("b[adefrt]|b[elsw]\\d+|s\\d")) {
            continue;
         }
         Sculpt.Bone twin = new Sculpt.Bone("red_" + bone.name, bone.parent, bone.x, bone.y, bone.z);
         for (Sculpt.Box box : bone.boxes) {
            Sculpt.Box one = new Sculpt.Box();
            System.arraycopy(box.r, 0, one.r, 0, 9);
            one.cx = box.cx;
            one.cy = box.cy;
            one.cz = box.cz;
            one.hx = box.hx;
            one.hy = box.hy;
            one.hz = box.hz;
            one.id = box.id;
            one.m = box.m.glow >= 0.5 ? REDBULB : box.m;
            twin.boxes.add(one);
         }
         this.to.bones.add(twin);
      }
   }

   /** Rings of boards between brass rails, over the still iron. */
   private void decks() {
      double[] ring = {5.35, 7.45, 7.75, 10.25, 10.55, 11.9, 12.1, 13.65, 13.95, 16.05, 16.35, 18.45, 18.75, 19.95};
      blocksAt(GateD6Deck.CX, GateD6Deck.CY, GateD6Deck.CZ, 0);
      for (int j = 0; j + 1 < ring.length; j += 2) {
         bone(j < 6 ? "deck1" : "deck2", "root", v(0, 0, 0));
         double m = (ring[j] + ring[j + 1]) / 2;
         int b = (int)(2 * Math.PI * m / 1.3);
         for (int k = 0; k < b; k++) {
            double a = Math.PI * 2 * k / b, c = Math.cos(a), s = Math.sin(a);
            // one in thirty is gone, and the iron is seen going by under it
            if (hash(k, j, 31) > .97) {
               continue;
            }
            bar(v(c * ring[j], .03, s * ring[j]), v(c * ring[j + 1], .03, s * ring[j + 1]), v(-s, 0, c), 2 * Math.PI * ring[j + 1] / b * .955, .06, (k + j) % 6 == 0 ? BOARDP : hash(k, j, 9) > .8 ? PLUM : BOARD);
         }
      }
      for (int i = 0; i < GateD6Deck.RAILS.length; i++) {
         bone(i < 2 ? "deck1" : "deck2", "root", v(0, 0, 0));
         ring(v(0, .04, 0), v(0, 1, 0), GateD6Deck.RAILS[i], .15, .1, i < 2 ? 40 : 60, GILT, 0);
      }
      bone("deck1", "root", null);
      ring(v(0, .04, 0), v(0, 1, 0), 11.95, .12, .1, 48, CAST, 0);
      ring(v(0, .04, 0), v(0, 1, 0), 5.3, .16, .1, 28, CAST, 0);
      bone("deck2", "root", null);
      ring(v(0, .04, 0), v(0, 1, 0), 12.08, .12, .1, 48, CAST, 0);
      ring(v(0, .04, 0), v(0, 1, 0), 20, .2, .12, 72, GILT, 0);
   }

   private void roof() {
      blocksAt(GateD6Deck.CX, GateD6Deck.CY, GateD6Deck.CZ, 0);
      int n = 24;
      double[] rr = {21, 17, 13, 9, 5.5, 2.6, .4};
      bone("roof", "root", v(0, 0, 0));
      for (int k = 0; k < n; k++) {
         double a = Math.PI * 2 * (k + .5) / n, c = Math.cos(a), s = Math.sin(a);
         Mat m = k % 2 == 0 ? CREAM : PETROL;
         for (int i = 0; i + 1 < rr.length; i++) {
            bar(v(c * rr[i], tent(rr[i]), s * rr[i]), v(c * rr[i + 1], tent(rr[i + 1]), s * rr[i + 1]), v(-s, 0, c), 2 * Math.PI * (rr[i] * .62 + rr[i + 1] * .38) / n * 1.05, .22, m);
         }
         limb(v(Math.cos(a + .131) * 21, tent(21) + .1, Math.sin(a + .131) * 21), v(Math.cos(a + .131) * 9, tent(9) + .2, Math.sin(a + .131) * 9), .16, GILT);
         // rounding boards, each with a looking glass, and a scalloped edge under them
         double w0 = 2 * Math.PI * 21.1 / n;
         bar(v(c * 21.1, 10.7, s * 21.1), v(c * 21.1, 13.3, s * 21.1), v(-s, 0, c), w0 * 1.01, .3, k % 2 == 0 ? PLUM : PETROLD);
         bar(v(c * 21.36, 11.2, s * 21.36), v(c * 21.36, 12.8, s * 21.36), v(-s, 0, c), 3, .14, GILT);
         disc(v(c * 21.46, 12, s * 21.46), v(c, 0, s), .62, .16, 6, MIRROR);
         for (int q = -1; q <= 1; q += 2) {
            bar(v(c * 21.44 - s * q * .8, 11.6, s * 21.44 + c * q * .8), v(c * 21.44 - s * q * 1.3, 12.4, s * 21.44 + c * q * 1.3), v(-s, 0, c), .3, .16, CREAM);
         }
         for (int q = -1; q <= 1; q++) {
            double b = a + q * .0873;
            bar(v(Math.cos(b) * 21, 10.8, Math.sin(b) * 21), v(Math.cos(b) * 21, 9.7 - (q == 0 ? .5 : 0), Math.sin(b) * 21), v(-Math.sin(b), 0, Math.cos(b)), 1.6, .14, (k * 3 + q + 1) % 2 == 0 ? CREAM : PLUM);
         }
         if (k % 2 == 0) {
            limb(v(c * 4, 11.6, s * 4), v(c * 20.8, 11.2, s * 20.8), .34, CAST);
         }
      }
      lathe(new double[][] {{2.8, 25}, {2.4, 28.6}}, 12, .2, PLUM, CREAM);
      lathe(new double[][] {{3.8, 28.4}, {2, 30}, {.3, 33}}, 12, .2, PETROL, CREAM);
      limb(v(0, 33, 0), v(0, 36.4, 0), .2, GILT);
      bar(v(0, 36, 0), v(3, 35, .8), v(0, 1, 0), 1.6, .1, PLUM);
      // the inside of the roof, dark, so that no sky is seen through it
      for (int k = 0; k < 12; k++) {
         double a = Math.PI * 2 * k / 12, c = Math.cos(a), s = Math.sin(a);
         bar(v(c * 4.6, 12.3 + k % 2 * .13, s * 4.6), v(c * 20.6, 12 + k % 2 * .13, s * 20.6), v(-s, 0, c), 6.6, .1, k % 2 == 0 ? PETROLD : PLUM);
      }
      // three rounds of bulbs at the edge that run after each other, then the ribs, then the lantern on top
      for (int g = 0; g < 3; g++) {
         bone("be" + g, "roof", v(0, 0, 0));
         for (int k = g; k < 72; k += 3) {
            double b = Math.PI * 2 * (k + .5) / 72, c = Math.cos(b) * 21.4, s = Math.sin(b) * 21.4;
            box(c - .16, 13.3, s - .16, c + .16, 13.65, s + .16, BULB);
            box(c - .14, 10.45, s - .14, c + .14, 10.75, s + .14, BULB);
         }
      }
      bone("br", "roof", v(0, 0, 0));
      for (int k = 0; k < n; k += 2) {
         double a = Math.PI * 2 * (k + .5) / n, c = Math.cos(a), s = Math.sin(a);
         for (int i = 0; i < 6; i++) {
            box(c * (6 + i * 2.6) - .13, 10.96, s * (6 + i * 2.6) - .13, c * (6 + i * 2.6) + .13, 11.22, s * (6 + i * 2.6) + .13, BULB);
         }
      }
      bone("bt", "roof", v(0, 0, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         box(Math.cos(a) * 3.8 - .16, 28, Math.sin(a) * 3.8 - .16, Math.cos(a) * 3.8 + .16, 28.4, Math.sin(a) * 3.8 + .16, BULB);
      }
      box(-.3, 36.3, -.3, .3, 36.9, .3, BULB);
   }

   /** The still middle: looking glasses, gilt columns, organ pipes, over the drum's blocks. */
   private void drum() {
      blocksAt(GateD6Deck.CX, GateD6Deck.CY, GateD6Deck.CZ, 0);
      for (int k = 0; k < 12; k++) {
         double a = Math.PI * 2 * (k + .5) / 12, c = Math.cos(a), s = Math.sin(a), b = a + Math.PI / 12;
         // each part hangs on its own bone, so that each takes the light where it is
         bone("drum" + k / 3, "root", v(Math.cos(a) * 5, 0, Math.sin(a) * 5));
         bar(v(c * 5.05, 0, s * 5.05), v(c * 5.05, 1.1, s * 5.05), v(-s, 0, c), 2.8, .3, PLUM);
         bar(v(c * 5.02, 1.1, s * 5.02), v(c * 5.02, 9.8, s * 5.02), v(-s, 0, c), 2.76, .22, PETROLD);
         if (k % 3 == 1) {
            // a rank of the organ
            for (int i = -3; i <= 3; i++) {
               double h = 7.4 - Math.abs(i) * .7, x = c * 5.3 - s * i * .34, z = s * 5.3 + c * i * .34;
               limb(v(x, 2, z), v(x, 2 + h * .75, z), .28, GILT);
               box(x - .1, 2.5, z - .17, x + .1, 2.8, z + .17, INKY);
            }
            bar(v(c * 5.3, 1.5, s * 5.3), v(c * 5.3, 2.1, s * 5.3), v(-s, 0, c), 2.6, .4, CREAM);
         } else {
            bar(v(c * 5.2, 1.8, s * 5.2), v(c * 5.2, 9.1, s * 5.2), v(-s, 0, c), 1.7, .12, MIRROR);
            bar(v(c * 5.2, 9, s * 5.2), v(c * 5.2, 9.5, s * 5.2), v(-s, 0, c), 2.1, .2, GILT);
         }
         limb(v(Math.cos(b) * 5.25, 0, Math.sin(b) * 5.25), v(Math.cos(b) * 5.25, 10.4, Math.sin(b) * 5.25), .4, GILT);
         bar(v(c * 5.1, 9.8, s * 5.1), v(c * 5.8, 11.4, s * 5.8), v(-s, 0, c), 3, .3, GILT);
         bone("bd", "root", v(0, 0, 0));
         for (int i = 0; i < 6; i++) {
            double x = Math.cos(b) * 5.52, z = Math.sin(b) * 5.52;
            box(x - .12, 2.4 + i * 1.3, z - .12, x + .12, 2.7 + i * 1.3, z + .12, BULB);
         }
      }
   }

   /** The horses under the roof. Each slides on its pole; the pole is a bone of its own that grows down after it. */
   private void upper() {
      for (int k = 0; k < HORSES; k++) {
         double[] h = horse(k);
         double x = Math.cos(h[0]) * h[1], z = Math.sin(h[0]) * h[1];
         blocksAt(GateD6Deck.CX, GateD6Deck.CY, GateD6Deck.CZ, 0);
         bone("q" + k, "roof", v(x, 11.3, z));
         limb(v(x, h[2] + 1.6, z), v(x, 11.3, z), .15, GILT);
         bone("h" + k, "roof", v(x, h[2], z));
         at(GateD6Deck.CX + x, GateD6Deck.CY + h[2], GateD6Deck.CZ + z, 180 - Math.toDegrees(h[0]), BIG);
         this.lite = true;
         int coat = k % 3;
         cast(leap(k), () -> galloper(false, coat));
         this.lite = false;
      }
   }

   private static Object[] leap(int k) {
      if (k % 2 == 0) {
         return LEAP;
      }
      return new Object[] {"body", v(7, 0, 0), "fR", v(-24, 0, 0), "fR2", v(60, 0, 0), "fL", v(-12, 0, 0), "fL2", v(40, 0, 0), "bR", v(-22, 0, 0), "bR2", v(40, 0, 0), "bL", v(-34, 0, 0), "bL2", v(58, 0, 0), "neck", v(-6, 0, 0), "head", v(18, 0, 0), "jaw", v(10, 0, 0), "tail", v(-14, 0, 0)};
   }

   /** The children's roundabout: over (0, 22), or in the tent. */
   private void little(int arr) {
      int[] at = GateD6Deck.SMALL[arr];
      blocksAt(at[0], 0, at[1], 0);
      bone("deck0" + arr, "root", v(0, 0, 0));
      double[] ring = {.75, 2.5, 2.7, 4.5, 4.7, 6.2};
      for (int j = 0; j < 6; j += 2) {
         int b = (int)(2 * Math.PI * (ring[j] + ring[j + 1]) / 2 / 1.05);
         for (int k = 0; k < b; k++) {
            double a = Math.PI * 2 * k / b, c = Math.cos(a), s = Math.sin(a);
            bar(v(c * ring[j], .03, s * ring[j]), v(c * ring[j + 1], .03, s * ring[j + 1]), v(-s, 0, c), 2 * Math.PI * ring[j + 1] / b * .95, .06, (k + j / 2) % 3 == 0 ? BOARDP : (k + j / 2) % 3 == 1 ? BOARD : PLUM);
         }
      }
      ring(v(0, .04, 0), v(0, 1, 0), 2.6, .12, .1, 20, GILT, 0);
      ring(v(0, .04, 0), v(0, 1, 0), 4.6, .12, .1, 32, GILT, 0);
      ring(v(0, .05, 0), v(0, 1, 0), 6.35, .2, .12, 40, GILT, 0);
      // its umbrella, on the post
      bone("top0" + arr, "deck0" + arr, v(0, 5, 0));
      lathe(new double[][] {{3.6, 4.7}, {1.6, 5.7}, {.2, 7.2}}, 12, .1, CREAM, PLUM);
      for (int k = 0; k < 12; k++) {
         double a = Math.PI * 2 * k / 12, c = Math.cos(a), s = Math.sin(a);
         bar(v(c * 3.62, 4.75, s * 3.62), v(c * 3.66, 4.25, s * 3.66), v(-s, 0, c), 1.7, .06, k % 2 == 0 ? PETROL : CREAM);
         limb(v(c * .3, 4.4, s * .3), v(c * 3.5, 4.75, s * 3.5), .07, GILT);
      }
      lathe(new double[][] {{.72, 0}, {.6, .5}, {.6, 4.2}, {.9, 4.7}}, 8, .12, PLUM, CREAM);
      bone("bl" + arr, "deck0" + arr, v(0, 0, 0));
      for (int k = 0; k < 24; k++) {
         double a = Math.PI * 2 * k / 24, c = Math.cos(a), s = Math.sin(a);
         if (k % 2 == 0) {
            box(c * 3.68 - .09, 4.05, s * 3.68 - .09, c * 3.68 + .09, 4.25, s * 3.68 + .09, BULB);
         }
         box(c * 6.35 - .09, .08, s * 6.35 - .09, c * 6.35 + .09, .2, s * 6.35 + .09, BULB);
      }
   }

   // ---------------------------------------------------------------- the avenue


   /** Awnings and prizes; the bones st0 to st2 stand in arrangement 0, st0 alone in 1. */
   private void stalls() {
      List<GateD6Fair.Stall> all = GateD6Fair.stalls(0);
      for (int i = 0; i < all.size(); i++) {
         GateD6Fair.Stall t = all.get(i);
         int s = t.side(), z = t.z();
         Mat m = t.kind() % 2 == 0 ? WOOLP : WOOLR;
         blocksAt(0, 0, 0, 0);
         bone("st" + i, "root", v(s * 10, 3, z));
         double f = s * 8.5;
         for (int q = -4; q <= 4; q++) {
            bar(v(f + s * 1.2, 5.75, z + q * .84), v(f - s * 1.6, 4.3, z + q * .84), v(0, 0, 1), .83, .12, q % 2 == 0 ? WOOLC : m);
            bar(v(f - s * 1.6, 4.35, z + q * .84), v(f - s * 1.64, 3.75, z + q * .84), v(0, 0, 1), .78, .1, q % 2 == 0 ? WOOLC : m);
         }
         for (int k = 0; k < 9; k++) {
            double q = z - 2.3 + k * .57, x = s * 12, y = 1.5;
            if (t.kind() == 0) {
               limb(v(x, y, q), v(x, y + .75, q), .2, BOARD);
               ring(v(x, y + .15, q), v(0, 1, 0), .24, .06, .06, 8, k % 2 == 0 ? CAST : RUSTY, 0);
            } else if (t.kind() == 1) {
               turned(x, q, new double[][] {{.14, y}, {.22, y + .35}, {.09, y + .75}, {.14, y + 1}}, 6, .07, CREAM, PLUM);
            } else {
               box(x - .22, y, q - .22, x + .22, y + .44, q + .22, k % 3 == 0 ? GILT : k % 3 == 1 ? PLUM : MIRROR);
               if (k % 2 == 0) {
                  box(x - .16, y + .46, q - .16, x + .16, y + .78, q + .16, CREAM);
               }
            }
            // and a second row hung under the roof
            double hy = 3.5 + .2 * hash(k, i, 3);
            limb(v(s * 11.3, hy, q), v(s * 11.3, 4.95, q), .03, INKY);
            Mat toy = k % 3 == 0 ? PLUM : k % 3 == 1 ? PETROL : CREAM;
            box(s * 11.3 - .17, hy - .35, q - .15, s * 11.3 + .17, hy, q + .15, toy);
            box(s * 11.3 - .13, hy - .02, q - .12, s * 11.3 + .13, hy + .24, q + .12, toy);
         }
         bone("bs" + i, "root", v(s * 10, 3, z));
         for (int q = -4; q <= 4; q++) {
            box(f - s * 1.7 - .1, 3.5, z + q * .84 - .1, f - s * 1.7 + .1, 3.74, z + q * .84 + .1, BULB);
         }
         for (int q = -3; q <= 3; q++) {
            box(s * 12.6 - .09, 4.4, z + q * .8 - .09, s * 12.6 + .09, 4.6, z + q * .8 + .09, BULB);
         }
      }
   }

   private void strings() {
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < GateD6Fair.STRINGS.length; i++) {
         double z = GateD6Fair.STRINGS[i], sag = 1.5 + .5 * hash(i, 4, 4);
         double[] a = v(-7.9, 8.7, z), b = v(7.9, 8.7, z);
         bone("w" + i, "root", v(0, 8.7, z));
         tube(a, b, sag, .07, INKY);
         for (int k = 1; k < 6; k += 2) {
            // little flags between the bulbs
            double[] p = mix(a, b, k / 6.0);
            double y = p[1] - sag * 4 * k / 6.0 * (1 - k / 6.0);
            bar(v(p[0], y, z), v(p[0] + .1, y - .75, z + .03), v(1, 0, 0), .5, .05, k % 4 == 1 ? PLUM : PETROL);
         }
         bone("s" + i, "w" + i, v(0, 8.7, z));
         for (int k = 1; k < 16; k++) {
            double q = k / 16.0;
            double[] p = mix(a, b, q);
            p[1] -= sag * 4 * q * (1 - q) + .1;
            box(p[0] - .06, p[1] - .06, p[2] - .06, p[0] + .06, p[1] + .1, p[2] + .06, INKY);
            box(p[0] - .13, p[1] - .34, p[2] - .13, p[0] + .13, p[1] - .06, p[2] + .13, BULB);
         }
      }
   }

   /** The arch over the way in, with the ride itself on it. */
   private void arch() {
      blocksAt(0, 0, 0, 0);
      bone("arch", "root", v(0, 9, 37));
      for (int k = 0; k < 13; k++) {
         double a = Math.PI * k / 12, b = Math.PI * (k + 1) / 12;
         if (k < 12) {
            limb(v(Math.cos(a) * 6.4, 10.4 + Math.sin(a) * 2.6, 37.6), v(Math.cos(b) * 6.4, 10.4 + Math.sin(b) * 2.6, 37.6), .5, GILT);
            bar(v(Math.cos(a + .13) * 5.8, 10.4, 37.8), v(Math.cos(a + .13) * 5.8, 10.4 + Math.sin(a + .13) * 2.4, 37.8), v(1, 0, 0), 1.5, .3, k % 2 == 0 ? CREAM : PLUM);
         }
      }
      at(-2.2, 9.6, 37.3, 90, 1);
      cast(LEAP, () -> galloper(false, 0));
      at(2.4, 9.6, 37.3, -90, 1);
      cast(LEAP, () -> galloper(false, 2));
      blocksAt(0, 0, 0, 0);
      bone("ba", "root", v(0, 9, 37));
      for (int k = 0; k <= 24; k++) {
         double a = Math.PI * k / 24, x = Math.cos(a) * 6.4, y = 10.4 + Math.sin(a) * 2.6;
         box(x - .13, y - .13, 37.15, x + .13, y + .13, 37.4, BULB);
         box(-6 + k * .5 - .1, 8.7, 37.35, -6 + k * .5 + .1, 8.9, 37.55, BULB);
      }
   }

   // ---------------------------------------------------------------- west and east of the carousel

   private void engine() {
      blocksAt(-28, 3, -14, 0);
      bone("fly", "root", v(0, 0, 0));
      ring(v(0, 0, 0), v(1, 0, 0), 2.7, .4, .5, 24, CAST, 0);
      for (int k = 0; k < 6; k++) {
         double a = Math.PI * 2 * k / 6;
         limb(v(0, 0, 0), v(0, Math.cos(a) * 2.6, Math.sin(a) * 2.6), .24, k % 2 == 0 ? PLUM : GILT);
      }
      disc(v(0, 0, 0), v(1, 0, 0), .6, .9, 6, GILT);
      box(-.7, -.2, 1.3, -.4, .2, 1.7, GILT);
      bone("engine", "root", v(-3, 0, 0));
      limb(v(-.2, 0, -2.1), v(-.2, 0, 2.1), .4, CAST);
      // the belt that goes under the carousel's rim
      for (int s = -1; s <= 1; s += 2) {
         bar(v(.35, s * 1.1, 0), v(3.6, -2.1 + s * .3, 0), v(0, 0, 1), .6, .1, INKY);
      }
      ring(v(3.6, -2.2, 0), v(0, 0, 1), .5, .2, .8, 10, CAST, 0);
      // gauges, pipes, a gilt band round the boiler
      disc(v(-1.2, 1.9, 1.5), v(.3, .4, 1), .45, .14, 7, GILT);
      disc(v(-1.2, 1.9, 1.56), v(.3, .4, 1), .34, .14, 7, CREAM);
      tube(v(-2.2, 2.6, .6), v(-.4, 1.2, 1.5), .3, .18, GILT);
      tube(v(-5, 2.8, -.6), v(-2.4, 2.9, -.9), -.4, .16, BRASS);
      bone("piston", "engine", v(-2, 0, 1.7));
      limb(v(-3.2, .2, 1.8), v(-1.2, .2, 1.8), .22, GILT);
      box(-3.6, -.1, 1.6, -3.1, .5, 2, CAST);
   }

   private void winter() {
      for (int[] w : new int[][] {{33, -30}, {33, -12}}) {
         blocksAt(0, 0, 0, 0);
         bone("wagon" + (w[1] == -30 ? 0 : 1), "root", v(w[0] + 1.5, 2, w[1] + 3.5));
         for (int b : new int[] {1, 6}) {
            for (int a : new int[] {-1, 4}) {
               double x = w[0] + a + (a < 0 ? .35 : -.35), z = w[1] + b;
               ring(v(x, .75, z), v(1, 0, 0), .7, .14, .16, 12, PLUM, 0);
               for (int k = 0; k < 3; k++) {
                  double q = Math.PI * k / 3;
                  limb(v(x, .75 - Math.cos(q) * .66, z - Math.sin(q) * .66), v(x, .75 + Math.cos(q) * .66, z + Math.sin(q) * .66), .09, GILT);
               }
            }
         }
         for (int k = 0; k < 8; k++) {
            box(w[0] - .7, 4.9, w[1] + k - .35, w[0] - .5, 5.2, w[1] + k + .35, k % 2 == 0 ? GILT : CREAM);
         }
      }
      // the one that was broken, on its side in the wet
      bone("fallen", "root", v(31, 1, -20));
      at(31, -1.02, -20, 40, BIG);
      cast(new Object[] {"body", v(0, 0, 84), "neck", v(16, 0, 0), "head", v(20, 0, 0), "fR", v(-40, 0, 0), "fR2", v(66, 0, 0), "bL", v(20, 0, 0), "tail", v(30, 0, 0)}, () -> galloper(false, 1));
   }

   private void wheel() {
      double r = WHEEL_R;
      blocksAt(WHEEL[0], WHEEL[1], WHEEL[2], 0);
      // the art turns this one 24 degrees, and "wheel" goes round inside it
      bone("stand", "root", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) {
         limb(v(0, 0, s * 2.4), v(-r * .42, -r * 1.1, s * 5), 1, CAST);
         limb(v(0, 0, s * 2.4), v(r * .42, -r * 1.1, s * 5), 1, CAST);
      }
      disc(v(0, 0, 0), v(0, 0, 1), 1.4, 5.8, 6, PLUM);
      bone("wheel", "stand", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) {
         ring(v(0, 0, s * 1.6), v(0, 0, 1), r, .5, .4, 48, CAST, 0);
         ring(v(0, 0, s * 1.6), v(0, 0, 1), r * .8, .3, .3, 32, CAST, 0);
         for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16;
            limb(v(0, 0, s * 1.4), v(Math.cos(a) * r, Math.sin(a) * r, s * 1.6), .26, CAST);
         }
      }
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16;
         bone("bw" + i, "wheel", v(0, 0, 0));
         for (int k = 1; k < 9; k++) {
            box(Math.cos(a) * r * k / 9 - .3, Math.sin(a) * r * k / 9 - .3, 1.8, Math.cos(a) * r * k / 9 + .3, Math.sin(a) * r * k / 9 + .3, 2.3, BULBO);
         }
         for (int k = 0; k < 6; k++) {
            double b = a + Math.PI * 2 * k / 96;
            box(Math.cos(b) * r - .34, Math.sin(b) * r - .34, 1.8, Math.cos(b) * r + .34, Math.sin(b) * r + .34, 2.4, k % 3 == 0 ? BULB : BULBO);
         }
         double b = a + Math.PI / 16, x = Math.cos(b) * r, y = Math.sin(b) * r;
         Mat m = i % 2 == 0 ? CREAM : PLUM;
         bone("cab" + i, "wheel", v(x, y, 0));
         limb(v(x, y, 0), v(x, y - 1.4, 0), .3, CAST);
         box(x - 1.3, y - 4, -1.2, x + 1.3, y - 2.6, 1.2, m);
         bar(v(x - 1.6, y - 1.5, 0), v(x + 1.6, y - 1.5, 0), v(0, 0, 1), 2.8, .3, PETROL);
         for (int q = -1; q <= 1; q += 2) {
            limb(v(x + q * 1.1, y - 2.7, 1), v(x + q * 1.1, y - 1.5, 1), .12, GILT);
            limb(v(x + q * 1.1, y - 2.7, -1), v(x + q * 1.1, y - 1.5, -1), .12, GILT);
         }
      }
   }

   /** Far off on the hills: a switchback, and the tops of other tents. */
   private void switchback() {
      blocksAt(0, 0, 0, 0);
      bone("far", "root", v(40, 10, -80));
      double[] last = null;
      for (int i = 0; i <= 40; i++) {
         double x = 6 + i * 2.4, y = 13 + 7 * Math.sin(i * .42) + 4 * Math.sin(i * .19 + 1), z = -84 + 6 * Math.sin(i * .15);
         double[] p = v(x, y, z);
         if (last != null) {
            for (int s = -1; s <= 1; s += 2) {
               limb(v(last[0], last[1], last[2] + s), v(p[0], p[1], p[2] + s), .28, CAST);
            }
         }
         if (i % 2 == 0) {
            limb(v(x, -6, z), p, .3, CAST);
            limb(v(x, y * .35, z), v(x + 4.8, y * .7, z), .16, CAST);
         }
         last = p;
      }
      for (int[] t : new int[][] {{-62, -20, 11}, {58, -58, 13}, {60, 10, 10}, {-58, 34, 9}}) {
         for (int k = 0; k < 12; k++) {
            double a = Math.PI * 2 * k / 12, c = Math.cos(a), s = Math.sin(a), r = t[2];
            Mat m = k % 2 == 0 ? CREAM : k % 4 == 1 ? PLUM : PETROL;
            bar(v(t[0] + c * r, 5, t[1] + s * r), v(t[0] + c * r * .45, 10.5, t[1] + s * r * .45), v(-s, 0, c), r * .47, .3, m);
            bar(v(t[0] + c * r * .45, 10.5, t[1] + s * r * .45), v(t[0], 18, t[1]), v(-s, 0, c), r * .22, .3, m);
            bar(v(t[0] + c * r, -4, t[1] + s * r), v(t[0] + c * r, 5.2, t[1] + s * r), v(-s, 0, c), r * .53, .3, m);
         }
      }
      bone("bf", "root", v(40, 10, -80));
      for (int i = 0; i <= 80; i++) {
         double q = i / 2.0, x = 6 + q * 2.4, y = 13 + 7 * Math.sin(q * .42) + 4 * Math.sin(q * .19 + 1), z = -84 + 6 * Math.sin(q * .15);
         box(x - .2, y + .3, z + .8, x + .2, y + .7, z + 1.2, i % 4 == 0 ? BULB : BULBO);
      }
      for (int[] t : new int[][] {{-62, -20}, {58, -58}, {60, 10}, {-58, 34}}) {
         box(t[0] - .3, 18, t[1] - .3, t[0] + .3, 18.6, t[1] + .3, BULB);
      }
   }

   /** Rain in square cells, all alike, so that they can go along with whoever looks and nobody sees them move. */
   private void rain() {
      blocksAt(0, 0, 0, 0);
      for (int k = 0; k < CELLS * CELLS; k++) {
         bone("r" + k, "root", v(0, 0, 0));
         for (int i = 0; i < 7; i++) {
            double x = (hash(i, 1, 71) - .5) * CELL, z = (hash(i, 3, 71) - .5) * CELL, l = .4 + .45 * hash(i, 4, 71);
            for (int up = 0; up < 2; up++) {
               double y = FALL * (hash(i, 2, 71) + up);
               limb(v(x, y, z), v(x + .07 * l, y + l, z), .011, DROP);
            }
         }
      }
   }

   // ================================================================ what stands in it

   private void gear() {
      blocksAt(0, 0, 0, 0);
      bone("gear", "root", v(0, 0, 0));
      disc(v(0, .3, 0), v(0, 1, 0), .5, .1, 6, GILT);
   }

   private void rails() {
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < GateD6Deck.RAILS.length; i++) {
         double r = GateD6Deck.RAILS[i];
         bone("r" + i, "root", v(0, 0, 0));
         ring(v(0, .12, 0), v(0, 1, 0), r, .26, .12, i < 2 ? 40 : 60, HOTPINK, 0);
         // how wide a horse is: two thin lines
         ring(v(0, .1, 0), v(0, 1, 0), r - 1.2, .07, .06, i < 2 ? 40 : 60, HOTPINK, 0);
         ring(v(0, .1, 0), v(0, 1, 0), r + 1.2, .07, .06, i < 2 ? 40 : 60, HOTPINK, 0);
      }
   }

   /** Three horses, each hung on two bones: one turns round the middle, one goes out along it. */
   private void ride() {
      for (int i = 0; i < 3; i++) {
         blocksAt(0, 0, 0, 0);
         bone("c" + i, "root", v(0, 0, 0));
         bone("g" + i, "c" + i, v(0, 0, 0));
         at(0, 0, 0, 0, BIG);
         this.pre = "" + (char)('x' + i);
         this.base = "g" + i;
         this.lite = true;
         galloper(true, i);
         this.lite = false;
         this.pre = "";
         this.base = "root";
      }
      bone("root", "", null);
   }

   /** Something will land here: a ring one block in radius, and one inside it that grows to meet it. */
   private void mark() {
      blocksAt(0, 0, 0, 0);
      bone("ring", "root", v(0, 0, 0));
      ring(v(0, .1, 0), v(0, 1, 0), .97, .07, .05, 28, HOTPINK, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i, c = Math.cos(a), s = Math.sin(a);
         limb(v(c * .78, .1, s * .78), v(c * .94, .1, s * .94), .06, HOTPINK);
      }
      bone("grow", "root", v(0, 0, 0));
      ring(v(0, .11, 0), v(0, 1, 0), .95, .04, .04, 24, HOTPINK, 0);
      ring(v(0, .11, 0), v(0, 1, 0), .6, .03, .03, 18, HOTPINK, 0);
   }

   private void hoop() {
      blocksAt(0, 0, 0, 0);
      bone("ring", "root", v(0, 0, 0));
      ring(v(0, .1, 0), v(0, 1, 0), 1.26, .09, .07, 32, HOTPINK, 0);
      ring(v(0, .1, 0), v(0, 1, 0), .5, .06, .05, 14, HOTPINK, 0);
      bone("hoop", "root", v(0, .15, 0));
      ring(v(0, .15, 0), v(0, 1, 0), .62, .12, .12, 18, CAST, 0);
      ring(v(0, .15, 0), v(0, 1, 0), .55, .05, .16, 18, GILT, 0);
   }

   /** A hoop that is bowled: it stands on its edge and rolls along +z. */
   private void roller() {
      blocksAt(0, 0, 0, 0);
      bone("go", "root", v(0, .6, 0));
      ring(v(0, .6, 0), v(1, 0, 0), .54, .12, .14, 18, CAST, 0);
      ring(v(0, .6, 0), v(1, 0, 0), .47, .05, .2, 18, HOTPINK, 0);
      limb(v(0, .08, 0), v(0, 1.12, 0), .06, RUSTY);
   }

   /** A small toothed wheel whose axis lies east and west. */
   private void cog(double[] c, double r) {
      disc(c, v(1, 0, 0), r, .16, 8, CAST);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         limb(v(c[0], c[1] + Math.cos(a) * r * .9, c[2] + Math.sin(a) * r * .9), v(c[0], c[1] + Math.cos(a) * (r + .1), c[2] + Math.sin(a) * (r + .1)), .12, CAST);
      }
      disc(c, v(1, 0, 0), .12, .3, 5, GILT);
   }

   /** The brake: on the drum's south side, at the height of a hand. */
   private void lever() {
      blocksAt(0, 0, 0, 0);
      bar(v(0, 0, -.3), v(0, 1.2, -.3), v(1, 0, 0), .9, .5, PLUM);
      box(-.55, 1.1, -.62, .55, 1.3, .05, GILT);
      cog(v(0, 1.3, -.1), .42);
      box(-.62, .3, -.04, .62, .85, .02, CREAM);
      for (int i = 0; i < 3; i++) {
         limb(v(-.35 + i * .35, .42, .02), v(-.25 + i * .35, .74, .02), .06, PLUM);
      }
      bone("arm", "root", v(0, 1.3, -.1));
      limb(v(0, 1.3, -.1), v(0, 2.9, .3), .15, CAST);
      limb(v(0, 2.7, .25), v(0, 3.1, .35), .3, PLUM);
      bone("bulb", "root", v(0, 1.4, 0));
      box(-.5, 1.32, -.42, -.24, 1.56, -.2, BULB);
      box(.24, 1.32, -.42, .5, 1.56, -.2, BULB);
   }

   /** An iron arm over the deck, with a brass ring in its fingers. It reaches along +z. */
   private void ringarm() {
      blocksAt(0, 0, 0, 0);
      limb(v(0, 0, 0), v(0, 3.4, 0), .22, CAST);
      disc(v(0, .08, 0), v(0, 1, 0), .5, .16, 6, CAST);
      disc(v(0, 3.4, 0), v(0, 1, 0), .24, .3, 5, GILT);
      bone("arm", "root", v(0, 3.3, 0));
      limb(v(0, 3.3, 0), v(0, 2.7, 1.5), .16, CAST);
      limb(v(0, 2.7, 1.5), v(0, 2.45, 2.2), .12, CAST);
      for (int s = -1; s <= 1; s += 2) {
         limb(v(0, 2.47, 2.15), v(s * .09, 2.3, 2.4), .06, GILT);
      }
      bone("ring", "arm", v(0, 2.3, 2.4));
      ring(v(0, 2.1, 2.4), v(1, 0, 0), .2, .07, .07, 12, GILT, 0);
   }

   private void striker() {
      blocksAt(0, 0, 0, 0);
      box(-.75, 0, -.5, .75, .3, .9, PLUM);
      box(-.8, .28, -.55, .8, .36, .95, GILT);
      bar(v(0, .3, -.3), v(0, 6.3, -.3), v(1, 0, 0), .9, .24, CREAM);
      for (int s = -1; s <= 1; s += 2) {
         limb(v(s * .48, .3, -.3), v(s * .48, 6.4, -.3), .14, GILT);
      }
      for (int i = 0; i < 9; i++) {
         box(-.3, 1 + i * .55, -.2, .3, 1.08 + i * .55, -.14, i > 6 ? PLUM : PETROL);
      }
      disc(v(0, 6.7, -.3), v(0, 0, 1), .8, .3, 7, PLUM);
      ring(v(0, 6.7, -.2), v(0, 0, 1), .8, .12, .3, 16, GILT, 0);
      bone("pad", "root", v(0, .5, .45));
      lathe2(.45, new double[][] {{.42, .36}, {.42, .56}, {.05, .6}}, 10, .1, CAST);
      bone("weight", "root", v(0, .9, -.1));
      box(-.2, .75, -.18, .2, 1.05, 0, GILT);
      bone("bell", "root", v(0, 7.1, -.1));
      turned(0, -.05, new double[][] {{.36, 6.35}, {.3, 6.6}, {.12, 6.9}}, 10, .08, GILT, BRASS);
      bone("bulbs", "root", v(0, 3, 0));
      for (int i = 0; i < 10; i++) {
         for (int s = -1; s <= 1; s += 2) {
            box(s * .48 - .08, .8 + i * .56, -.24, s * .48 + .08, .96 + i * .56, -.1, BULB);
         }
      }
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         box(Math.cos(a) * .8 - .08, 6.7 + Math.sin(a) * .8 - .08, -.1, Math.cos(a) * .8 + .08, 6.7 + Math.sin(a) * .8 + .08, .06, BULB);
      }
   }

   private void lathe2(double z, double[][] p, int parts, double thick, Mat... m) {
      turned(0, z, p, parts, thick, m);
   }

   /** The gate of the queue: two leaves of gilt iron between the posts at x -4 and 4. */
   private void queue() {
      blocksAt(0, 0, 0, 0);
      bone("top", "root", v(0, 5, 0));
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * k / 8, b = Math.PI * (k + 1) / 8;
         limb(v(Math.cos(a) * 4, 5.6 + Math.sin(a) * 1.4, 0), v(Math.cos(b) * 4, 5.6 + Math.sin(b) * 1.4, 0), .28, GILT);
      }
      disc(v(0, 7.1, 0), v(0, 0, 1), .7, .3, 7, PLUM);
      disc(v(0, 7.1, .1), v(0, 0, 1), .45, .3, 7, MIRROR);
      bone("bq", "top", v(0, 5, 0));
      for (int k = 0; k <= 16; k++) {
         double a = Math.PI * k / 16;
         box(Math.cos(a) * 4 - .11, 5.75 + Math.sin(a) * 1.4, -.1, Math.cos(a) * 4 + .11, 5.98 + Math.sin(a) * 1.4, .1, BULB);
      }
      for (int s = -1; s <= 1; s += 2) {
         bone(s < 0 ? "leafL" : "leafR", "root", v(s * 3.5, 0, 0));
         for (int i = 0; i < 8; i++) {
            double x = s * (.2 + i * .44), h = 3.2 + .8 * Math.cos((i - .5) * .3);
            limb(v(x, .15, 0), v(x, h, 0), .1, i % 2 == 0 ? CAST : GILT);
            shard(v(x, h - .1, 0), v(x, h + .4, 0), .14, GILT);
         }
         for (double y : new double[] {.3, 1.6, 3}) {
            box(Math.min(s * .1, s * 3.5), y - .07, -.07, Math.max(s * .1, s * 3.5), y + .07, .07, GILT);
         }
         ring(v(s * 1.8, 2.3, 0), v(0, 0, 1), .55, .1, .1, 14, GILT, 0);
         ring(v(s * 1.8, 1, 0), v(0, 0, 1), .45, .08, .08, 12, CAST, 0);
      }
   }

   /** A dodgem, facing +z, with the pole that takes its power from the grid. */
   private void car() {
      blocksAt(0, 0, 0, 0);
      box(-.62, .14, -.95, .62, .42, .95, PETROL);
      for (int k = 0; k < 16; k++) {
         double a = Math.PI * 2 * k / 16, b = Math.PI * 2 * (k + 1) / 16;
         limb(v(Math.cos(a) * .78, .26, Math.sin(a) * 1.12), v(Math.cos(b) * .78, .26, Math.sin(b) * 1.12), .22, INKY);
      }
      bar(v(0, .4, 1), v(0, .85, .35), v(1, 0, 0), 1.16, .3, PETROL);
      bar(v(0, .44, 1.02), v(0, .92, .35), v(1, 0, 0), .34, .3, CREAM);
      for (int s = -1; s <= 1; s += 2) {
         box(s * .6 - .1, .4, -.95, s * .6 + .1, .84, .4, PETROL);
         box(s * .6 - .13, .82, -.95, s * .6 + .13, .9, .42, GILT);
         disc(v(s * .4, .62, .92), v(0, .5, 1), .14, .1, 5, MIRROR);
      }
      box(-.55, .4, -.95, .55, 1.12, -.68, PETROL);
      box(-.5, .42, -.7, .5, .56, -.1, PLUM);
      box(-.5, .56, -.72, .5, 1.02, -.58, PLUM);
      limb(v(0, .7, .4), v(0, 1, .1), .08, CAST);
      ring(v(0, 1.02, .06), v(0, .7, -.7), .2, .05, .05, 10, INKY, 0);
      limb(v(0, 1.05, -.85), v(0, 5.9, -.95), .08, CAST);
      box(-.12, 5.8, -1.2, .12, 5.95, -.7, GILT);
      bone("spark", "root", v(0, 5.95, -.95));
      shard(v(0, 5.95, -.95), v(.2, 6.2, -.8), .08, BULB);
      shard(v(0, 5.95, -.95), v(-.24, 5.7, -1.05), .07, BULB);
   }

   // ================================================================ creatures, with what they warn with

   /** A strip on the floor before it, one block long and as wide as it is: the art draws it out to its length. */
   private void lane(double wide) {
      blocksAt(0, 0, 0, 0);
      bone("lane", "root", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) {
         box(s * wide / 2 - .05, .08, 0, s * wide / 2 + .05, .13, 1, HOTPINK);
      }
      box(-wide / 2, .08, .985, wide / 2, .13, 1, HOTPINK);
      for (int i = 1; i < 6; i++) {
         double z = i / 6.0;
         for (int s = -1; s <= 1; s += 2) {
            bar(v(0, .1, z + .02), v(s * wide * .3, .1, z - .04), v(0, 1, 0), .05, .06, HOTPINK);
         }
      }
      bone("root", "", null);
   }

   /** The edge of a round blow, one block in radius. */
   private void round(String name, double x, double z) {
      blocksAt(0, 0, 0, 0);
      bone(name, "root", v(x, 0, z));
      ring(v(x, .1, z), v(0, 1, 0), .97, .06, .05, 30, HOTPINK, 0);
      bone("root", "", null);
   }

   /** An arc before it, one block in radius. */
   private void arc(String name, double degrees) {
      blocksAt(0, 0, 0, 0);
      bone(name, "root", v(0, 0, 0));
      int n = (int)(degrees / 9);
      for (int i = 0; i < n; i++) {
         double a = Math.toRadians(-degrees / 2 + degrees * i / n), b = Math.toRadians(-degrees / 2 + degrees * (i + 1) / n);
         limb(v(Math.sin(a), .1, Math.cos(a)), v(Math.sin(b), .1, Math.cos(b)), .05, HOTPINK);
      }
      for (int s = -1; s <= 1; s += 2) {
         double a = Math.toRadians(s * degrees / 2);
         limb(v(Math.sin(a) * .3, .1, Math.cos(a) * .3), v(Math.sin(a), .1, Math.cos(a)), .035, HOTPINK);
      }
      bone("root", "", null);
   }

   private void steed(int coat) {
      at(0, 0, 0, 0, 1);
      galloper(false, coat);
      longPole();
      lane(1.8);
      round("stamp", 0, 1.1);
      round("kick", 0, -1.7);
   }

   /** The rest of the pole a sleeper still hangs on. */
   private void longPole() {
      bone("long", "body", v(0, 41, 0));
      limb(v(0, 40, .4), v(0, 130, .4), 1.6, GILT);
      for (int i = 0; i < 18; i++) {
         double g = i * 1.1;
         box(Math.cos(g) * .8 - .5, 42 + i * 5, .4 + Math.sin(g) * .8 - .5, Math.cos(g) * .8 + .5, 43.4 + i * 5, .4 + Math.sin(g) * .8 + .5, BRASS);
      }
      bone("root", "", null);
   }

   private void drumhorse() {
      at(0, 0, 0, 0, BIG);
      galloper(false, 2);
      longPole();
      for (int s = -1; s <= 1; s += 2) {
         // a kettle drum on each flank
         bone(s < 0 ? "drumR" : "drumL", "body", v(s * 8, 25, 0));
         double x = s * 10.6;
         turned(x, 0, new double[][] {{1.4, 15.6}, {4.4, 18}, {5.4, 22}, {5.4, 26}}, 12, .7, GILT, BRASS);
         disc(v(x, 26.2, 0), v(0, 1, 0), 5.2, .6, 8, CREAM);
         ring(v(x, 26.2, 0), v(0, 1, 0), 5.5, .8, 1.3, 16, PLUM, 0);
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8;
            limb(v(x + Math.cos(a) * 5.7, 26.4, Math.sin(a) * 5.7), v(x + Math.cos(a) * 5, 19.4, Math.sin(a) * 5), .5, i % 2 == 0 ? GILT : PLUM);
         }
         bar(v(s * 4.6, 28.4, -1), v(s * 8, 26.6, -1), v(0, 0, 1), 3, .7, PLUM);
      }
      // a crest over its brow, higher than the others'
      bone("head", "neck", null);
      for (int i = -2; i <= 2; i++) {
         shard(v(i * .5, 46, 13), v(i * 2.6, 58 - Math.abs(i) * 2, 11), 1.8, i % 2 == 0 ? CREAM : PLUM);
      }
      lane(2.2);
      round("stamp", 0, 1.4);
      round("kick", 0, -2.1);
      round("tattoo", 0, 0);
   }

   private void ringman() {
      at(0, 0, 0, 0, 1);
      hoopla(4);
      // the ones that slide down his hat when he fills up again are these same four
      lane(1.2);
      arc("crook", 70);
   }

   private void lord() {
      at(0, 0, 0, 0, 1);
      ringmaster();
      // strips and bands of his own, so that they turn with him and with the floor
      lane(1.8);
      arc("backhand", 200);
      blocksAt(0, 0, 0, 0);
      bone("band", "root", v(0, 0, 0));
      ring(v(0, .1, 0), v(0, 1, 0), 2.6, .12, .06, 32, HOTPINK, 0);
      ring(v(0, .1, 0), v(0, 1, 0), 7.5, .14, .06, 56, HOTPINK, 0);
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * i / 24, b = a + .12;
         limb(v(Math.cos(a) * 3.2, .09, Math.sin(a) * 3.2), v(Math.cos(b) * 6.9, .09, Math.sin(b) * 6.9), .06, HOTPINK);
      }
      // the pole he comes down
      bone("brass", "root", v(0, 0, 0));
      limb(v(-.62, 0, .1), v(-.62, 14, .1), .17, GILT);
      for (int i = 0; i < 26; i++) {
         double g = i * 1.1;
         box(-.62 + Math.cos(g) * .08 - .05, .3 + i * .52, .1 + Math.sin(g) * .08 - .05, -.62 + Math.cos(g) * .08 + .05, .46 + i * .52, .1 + Math.sin(g) * .08 + .05, BRASS);
      }
      // the horse of The Last Lap
      at(0, 0, 0, 0, BIG);
      this.pre = "m";
      this.lite = true;
      galloper(true, 0);
      this.lite = false;
      this.pre = "";
      bone("root", "", null);
   }
}
