package com.sololeveling;

import static com.sololeveling.Sculpt.*;

/** What the Admitting Hall's things and people are made of. How they move is in {@code client.Floor01Art}. */
final class Floor01Shapes {
   /** The hall's own materials: cream glass, paper, the coats people came in. */
   static final Mat MILK = mat(GLOW, 3, 0, 0xfff0c4), PAPER = mat(CLOTH, 0, 0, 0xe9dfc4, 0xddd2b4, 0xf2ead4), OLDPAPER = mat(CLOTH, 0, 0, 0xc4b48e, 0xb5a57f, 0xd0c29f), INK = mat(CLOTH, 0, 0, 0x16141c, 0x100f16),
      FIGURE = mat(GLOW, 1.2, 0, 0xffdf9c), BRIGHT = mat(METAL, .2, .9, 0xffd268, 0xf2bf4c, 0xffe08c), GREENED = mat(METAL, 0, .3, 0x4d8a78, 0x3f7566, 0x5c9a86), GLINT = mat(GLOW, 6, 0, 0xfff6d0),
      GOWN = mat(CLOTH, 0, 0, 0xcfc6ac, 0xc2b89d, 0xdad2ba), DUSTY = mat(CLOTH, 0, 0, 0x6d6a66, 0x615e5b, 0x787571), DUSTCOAT = mat(CLOTH, 0, 0, 0x4a4848, 0x403f40, 0x545252), GREYSKIN = mat(CLOTH, 0, 0, 0x85807a, 0x78736e, 0x918c85),
      WEB = mat(CLOTH, 0, 0, 0xa4a4aa, 0xb4b4ba), CHARCOAL = mat(CLOTH, 0, 0, 0x26282f, 0x20222a, 0x2e3038), BROWN = mat(CLOTH, 0, 0, 0x46342a, 0x3c2c23, 0x503d32), NAVY = mat(CLOTH, 0, 0, 0x222c42, 0x1c2538, 0x2a354d),
      MOSS = mat(CLOTH, 0, 0, 0x333c30, 0x2b3329, 0x3c4638), WHITEHAIR = mat(CLOTH, 0, 0, 0xb4b0a8, 0xa6a29a), DARKHAIR = mat(CLOTH, 0, 0, 0x2a221e, 0x221b18), FAIRHAIR = mat(CLOTH, 0, 0, 0x7a6344, 0x6c573b),
      SHIRT = mat(CLOTH, 0, 0, 0xc9c4b8, 0xbbb6aa), GARTER = mat(CLOTH, 0, 0, 0x7a2430, 0x6a1e29), RUBBER = mat(CLOTH, 0, 0, 0x8c2b2a, 0x7c2423), CANVAS = mat(CLOTH, 0, 0, 0x6e6654, 0x625b4a, 0x7a715e),
      CAPCLOTH = mat(CLOTH, 0, 0, 0x4d4a42, 0x44413a, 0x57534a), APRONHIDE = mat(STAINED, 0, 0, 0x5a3b25, 0x4e321f, 0x65442c), SHEET = mat(STAINED, 0, 0, 0xb6ae9b, 0xa89f8c, 0xc3bba8), CLOCK = mat(CLOTH, .1, 0, 0xd8cda8, 0xcfc39c),
      WARN = mat(GLOW, 3, 0, 0xff8a2a), WARNDIM = mat(GLOW, 1, 0, 0xb4541a), RED2 = mat(GLOW, 3, 0, 0xff4030), RED2DIM = mat(GLOW, 1, 0, 0x9c241c), GREENSHADE = mat(METAL, .2, .6, 0x1f5a44, 0x1a4c3a, 0x276a50), SHADE = mat(CLOTH, 0, 0, 0x07070a);

   private Floor01Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "bell" -> {
            s.at(0, 0, 0, 0, 1);
            bell(s);
         }
         case "board" -> board(s);
         case "ticket" -> ticket(s);
         case "doors" -> doors(s, true);
         case "waiting1", "waiting2", "waiting3", "waiting4" -> waiting(s, name.charAt(7) - '0');
         case "clerk" -> clerk(s);
         case "porter" -> porter(s);
         case "runaway" -> trolley(s, "root");
         case "lane" -> lane(s);
         case "stamp" -> stamp(s);
         case "ink" -> ink(s);
         case "slips" -> slips(s);
         case "page" -> page(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- figures

   /** A figure drawn in the plane that faces south, its middle at x, y: serifs and swelling strokes, as cut in brass. */
   static void figure(SculptProps s, int n, double x, double y, double z, double high, double deep, Mat m) {
      double w = high * 0.31, h = high / 2, fat = high * 0.15, thin = high * 0.075;
      switch (n) {
         case 0 -> oval(s, x, y, z, w, h - fat / 2, fat, thin, deep, m, 0, 14);
         case 1 -> {
            stroke(s, x, y - h, x, y + h, z, fat, deep, m);
            stroke(s, x - w * 0.8, y + h * 0.55, x - fat * 0.2, y + h * 0.94, z, thin, deep * 0.9, m);
            stroke(s, x - w * 0.8, y - h + thin / 2, x + w * 0.8, y - h + thin / 2, z, thin, deep * 0.9, m);
         }
         case 2 -> {
            oval(s, x, y + h * 0.42, z, w, h * 0.5, fat, thin, deep, m, -2, 5);
            stroke(s, x + w * 0.78, y + h * 0.16, x - w * 0.9, y - h * 0.8, z, fat * 0.8, deep * 0.96, m);
            stroke(s, x - w, y - h + fat * 0.4, x + w, y - h + fat * 0.4, z, fat * 0.8, deep, m);
            stroke(s, x + w, y - h + fat * 0.3, x + w * 1.05, y - h * 0.55, z, thin, deep * 0.9, m);
         }
         case 3 -> {
            oval(s, x, y + h * 0.48, z, w * 0.9, h * 0.45, fat, thin, deep, m, -3, 5);
            oval(s, x, y - h * 0.42, z, w, h * 0.5, fat, thin, deep, m, -5, 3);
         }
         case 4 -> {
            stroke(s, x + w * 0.42, y - h, x + w * 0.42, y + h, z, fat, deep, m);
            stroke(s, x + w * 0.3, y + h * 0.92, x - w, y - h * 0.3, z, thin, deep * 0.9, m);
            stroke(s, x - w * 1.1, y - h * 0.34, x + w * 1.15, y - h * 0.34, z, thin * 1.2, deep * 0.95, m);
            stroke(s, x, y - h + thin / 2, x + w * 0.85, y - h + thin / 2, z, thin, deep * 0.9, m);
         }
         default -> {
            oval(s, x, y + h * 0.48, z, w * 0.82, h * 0.44, fat, thin, deep, m, 0, 14);
            oval(s, x, y - h * 0.42, z, w, h * 0.5, fat, thin, deep, m, 0, 14);
         }
      }
   }

   private static void stroke(SculptProps s, double x0, double y0, double x1, double y1, double z, double wide, double deep, Mat m) {
      s.bar(v(x0, y0, z), v(x1, y1, z), v(-(y1 - y0), x1 - x0, 0), wide, deep, m);
   }

   /** Part of an oval, from one fourteenth to another, from the right side round over the top. Thick at the sides. */
   private static void oval(SculptProps s, double x, double y, double z, double rx, double ry, double fat, double thin, double deep, Mat m, int from, int to) {
      for (int i = from; i < to; i++) {
         double a = Math.PI * 2 * i / 14, b = Math.PI * 2 * (i + 1.12) / 14, side = Math.abs(Math.cos((a + b) / 2));
         stroke(s, x + Math.cos(a) * rx, y + Math.sin(a) * ry, x + Math.cos(b) * rx, y + Math.sin(b) * ry, z, thin + (fat - thin) * side, deep * (1 + (i & 1) * 0.06), m);
      }
   }

   private static void number(SculptProps s, String figures, double x, double y, double z, double high, double deep, Mat m) {
      double wide = high * 0.82;
      for (int i = 0; i < figures.length(); i++) {
         figure(s, figures.charAt(i) - '0', x + (i - (figures.length() - 1) / 2.0) * wide, y, z, high, deep, m);
      }
   }

   // ---------------------------------------------------------------- the bell

   /** In sixteenths, on whatever the shape's origin has been set to. The notch in its rim is what floor 19 is known by. */
   static void bell(SculptProps s) {
      s.bone("base", "root", v(0, 0, 0));
      s.box(-10, 0, -10, 10, 2.2, 10, OAK);
      s.box(-9.2, 2.2, -9.2, 9.2, 3, 9.2, SPRUCE);
      s.disc(v(0, 3.5, 0), v(0, 1, 0), 9, 1, 8, OLDBRASS);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + Math.PI / 2 * i;
         s.disc(v(Math.cos(a) * 11.6, 3.2, Math.sin(a) * 11.6), v(0, 1, 0), 0.8, 0.7, 4, GOLD);
      }
      s.bone("bell", "root", v(0, 4, 0));
      // the lowest ring is laid in pieces, so that one can be missing: front left
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 24, half = 8 * Math.tan(Math.PI / 24) + 0.12;
         if (i == 7) {
            continue;
         }
         double cx = Math.cos(a), cz = Math.sin(a);
         s.bar(v(cx * 7.1, 4, cz * 7.1), v(cx * 7.1, 6, cz * 7.1), v(-cz, 0, cx), half * 2, 1.8, BRASS);
      }
      // the dark inside shows through the gap
      s.disc(v(0, 5, 0), v(0, 1, 0), 6.15, 2, 12, SHADE);
      s.disc(v(0, 7, 0), v(0, 1, 0), 8, 2, 12, GOLD);
      s.disc(v(0, 6.95, 0), v(0, 1, 0), 8.25, 0.5, 12, OLDBRASS);
      s.disc(v(0, 9, 0), v(0, 1, 0), 7, 2, 12, BRASS);
      s.disc(v(0, 10.2, 0), v(0, 1, 0), 6.3, 0.8, 10, BRASS);
      s.disc(v(0, 11.2, 0), v(0, 1, 0), 5.5, 1.4, 10, BRASS);
      s.disc(v(0, 12.3, 0), v(0, 1, 0), 3.5, 1, 8, BRASS);
      s.disc(v(0, 13, 0), v(0, 1, 0), 1.9, 0.8, 6, OLDBRASS);
      s.bone("button", "bell", v(0, 13, 0));
      s.disc(v(0, 14, 0), v(0, 1, 0), 0.9, 2.2, 4, OLDBRASS);
      s.disc(v(0, 15.3, 0), v(0, 1, 0), 2, 0.7, 7, BRIGHT);
      s.disc(v(0, 15.8, 0), v(0, 1, 0), 1.4, 0.5, 6, BRIGHT);
      s.bone("wave", "root", v(0, 3.3, 0));
      s.ring(v(0, 3.3, 0), v(0, 1, 0), 9, 0.35, 0.35, 28, MILK, 0);
   }

   // ---------------------------------------------------------------- the board

   /** The numbers over the desk, its middle at the origin: 18 blocks wide. */
   private static void board(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-9, -3, -.6, 9, 3, -.2, OAK);
      for (int side = -1; side <= 1; side += 2) {
         s.box(-9.4, side * 3 - .35, -.6, 9.4, side * 3 + .35, .55, OLDBRASS);
         s.box(-9.2, side * 2.72 - .08, -.3, 9.2, side * 2.72 + .08, .66, GOLD);
         s.box(side * 9.05 - .35, -3.2, -.6, side * 9.05 + .35, 3.2, .6, OLDBRASS);
         s.disc(v(side * 9.05, 3.6, 0), v(0, 0, 1), .75, .7, 8, BRASS);
         s.disc(v(side * 9.05, 3.6, .3), v(0, 0, 1), .4, .4, 6, GOLD);
         s.disc(v(side * 9.05, -3.6, 0), v(0, 0, 1), .55, .6, 7, BRASS);
         // scrolls that carry it
         s.ring(v(side * 7.4, -4.1, 0), v(0, 0, 1), .75, .22, .4, 12, OLDBRASS, 0);
         s.bar(v(side * 8.2, -4.1, 0), v(side * 9.3, -5.8, -.2), v(1, 0, 0), .5, .4, OLDBRASS);
      }
      // a crest with an hour-glass: the hall's only ornament
      s.bar(v(-3.4, 3.3, 0), v(0, 4.9, 0), v(0, 1, 0), .5, .5, OLDBRASS);
      s.bar(v(3.4, 3.3, 0), v(0, 4.9, 0), v(0, 1, 0), .5, .46, OLDBRASS);
      s.box(-.7, 5.6, -.3, .7, 5.8, .5, GOLD);
      s.box(-.7, 3.6, -.3, .7, 3.8, .5, GOLD);
      s.bar(v(-.5, 5.6, .1), v(.45, 3.8, .1), v(1, 0, 0), .3, .3, MILK);
      s.bar(v(.5, 5.6, .1), v(-.45, 3.8, .1), v(1, 0, 0), .3, .28, MILK);
      for (int i = 0; i < 4; i++) {
         double x = -5.1 + i * 3.4;
         s.box(x - .14, -2.7, -.2, x + .14, 2.7, .5, OLDBRASS);
         for (int k = -2; k <= 2; k++) {
            s.disc(v(x, k * 1.15, .5), v(0, 0, 1), .1, .14, 3, GOLD);
         }
      }
      for (int i = 0; i < 5; i++) {
         double x = -7.2 + i * 3.6;
         s.bar(v(x, 3.2, .4), v(x, 3.9, 1.5), v(1, 0, 0), .16, .16, OLDBRASS);
         s.bar(v(x, 4.05, 1.3), v(x, 3.35, 2), v(1, 0, 0), 1.5, .14, BRASS);
         s.bar(v(x - .6, 3.7, 1.5), v(x + .6, 3.7, 1.5), v(0, 1, 0), .18, .18, MILK);
      }
      // five leaves that turn over; only the figures each will need are cut
      int[][] cut = {{4, 0}, {8, 0}, {1, 0}, {1, 0}, {2, 3, 1}};
      for (int i = 0; i < 5; i++) {
         double x = -6.8 + i * 3.4;
         String leaf = "leaf" + i;
         s.bone(leaf, "root", v(x, 0, .22));
         s.box(x - 1.48, -2.5, .12, x + 1.48, 2.5, .3, SHADE);
         for (int side = -1; side <= 1; side += 2) {
            s.box(x - 1.52, side * 2.46 - .07, .08, x + 1.52, side * 2.46 + .07, .36, BRASS);
            s.box(x + side * 1.47 - .06, -2.5, .09, x + side * 1.47 + .06, 2.5, .35, BRASS);
            s.disc(v(x + side * 1.6, 0, .22), v(1, 0, 0), .2, .16, 5, GOLD);
         }
         s.box(x - 1.46, -.035, .28, x + 1.46, .035, .33, OLDBRASS);
         for (int n : cut[i]) {
            s.bone(leaf + "n" + n, leaf, v(x, 0, .22));
            figure(s, n, x, 0, .36, 3.9, .16, FIGURE);
         }
      }
   }

   // ---------------------------------------------------------------- the ticket machine

   private static void ticket(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.box(-9, 0, -8, 9, 2, 8, BLACK);
      s.box(-8, 2, -7, 8, 4, 7, OLDBRASS);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         s.limb(v(Math.cos(a) * 4, 4, Math.sin(a) * 4), v(Math.cos(a) * 3.2, 17, Math.sin(a) * 3.2), 1.6, i % 2 == 0 ? BRASS : OLDBRASS);
      }
      s.disc(v(0, 10, 0), v(0, 1, 0), 3, 13, 6, OAK);
      s.disc(v(0, 17.6, 0), v(0, 1, 0), 6.5, 1.2, 9, OLDBRASS);
      s.box(-7, 18.2, -5, 7, 33, 5, OAK);
      s.disc(v(0, 33, 0), v(0, 0, 1), 7, 10, 11, OAK);
      s.disc(v(0, 33, 4.9), v(0, 0, 1), 7.4, 1.2, 12, BRASS);
      s.disc(v(0, 33, 5.4), v(0, 0, 1), 5.8, 1, 11, SHADE);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 7 - .7, 18, 4, side * 7 + .7, 33, 5.9, BRASS);
         s.box(side * 7 - .8, 18, -5.6, side * 7 + .8, 33, -4.2, OLDBRASS);
      }
      s.box(-7.6, 17.8, -5.6, 7.6, 19.2, 5.8, BRASS);
      number(s, "48113", 0, 33.4, 6.1, 2.55, .5, FIGURE);
      s.box(-5.4, 30.4, 5.6, 5.4, 30.9, 6.4, GOLD);
      s.box(-5.4, 35.8, 5.6, 5.4, 36.2, 6.4, GOLD);
      // the mouth, and a tray worn bright by hands
      s.box(-3.4, 25.4, 4.6, 3.4, 26.8, 6.2, OLDBRASS);
      s.box(-2.9, 25.8, 5.8, 2.9, 26.3, 6.5, SHADE);
      s.bar(v(0, 21, 5), v(0, 20.4, 8.6), v(1, 0, 0), 7, .7, BRIGHT);
      s.box(-3.6, 20.2, 8, 3.6, 21.6, 8.8, BRASS);
      s.disc(v(0, 40.6, 0), v(0, 1, 0), 2.2, 1, 6, BRASS);
      s.disc(v(0, 42.4, 0), v(0, 1, 0), 1.3, 3, 6, MILK);
      s.disc(v(0, 44.2, 0), v(0, 1, 0), 1.7, .7, 6, GOLD);
      s.bone("crank", "root", v(7.6, 27, 0));
      s.disc(v(8.4, 27, 0), v(1, 0, 0), 1.6, 1.4, 6, OLDBRASS);
      s.ring(v(9, 27, 0), v(1, 0, 0), 4.6, .7, .8, 14, BRASS, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i;
         s.limb(v(9, 27, 0), v(9, 27 + Math.cos(a) * 4.5, Math.sin(a) * 4.5), .6, OLDBRASS);
      }
      s.limb(v(9, 31.4, 0), v(12, 31.4, 0), 1.1, SPRUCE);
      s.bone("slip", "root", v(0, 26, 5.6));
      s.bar(v(0, 26.05, 2), v(0, 26, 6.4), v(1, 0, 0), 4.6, .16, PAPER);
      s.bone("slip2", "slip", v(0, 26, 6.4));
      s.bar(v(0, 26, 6.4), v(0, 20.8, 7.6), v(1, 0, 0), 4.6, .16, PAPER);
      s.bone("slip3", "slip2", v(0, 23.4, 7));
      s.at(0, 23.4 / 16, 7.12 / 16, 0, 1);
      number(s, "48113", 0, 0, .1, 1.05, .1, INK);
      s.box(-1.9, 1.2, -.36, 1.9, 1.4, -.12, INK);
      s.box(-1.9, -1.3, .12, 1.9, -1.15, .5, INK);
      s.at(0, 0, 0, 0, 1);
   }

   // ---------------------------------------------------------------- the ward doors

   /** Two leaves, each 2.5 by 9 blocks. The west pair is part of the hall and has no handles. */
   private static void doors(SculptProps s, boolean open) {
      s.blocksAt(0, 0, 0, 0);
      doorLeaves(s, 0, 0, open);
   }

   private static void doorLeaves(SculptProps s, double x, double z, boolean open) {
      for (int side = -1; side <= 1; side += 2) {
         double hinge = x + side * 2.48, in = x + side * .03, mid = (hinge + in) / 2;
         if (open) {
            s.bone(side < 0 ? "west" : "east", "root", v(hinge, 0, z));
         }
         s.box(Math.min(hinge, in), .06, z - .14, Math.max(hinge, in), 8.95, z + .14, OAK);
         for (double y : new double[] {.5, 3.2, 6.1, 8.55}) {
            s.box(mid - 1.2, y - .2, z - .22, mid + 1.2, y + .2, z + .22, SPRUCE);
         }
         for (int e = -1; e <= 1; e += 2) {
            s.box(mid + e * 1.05 - .16, .1, z - .23, mid + e * 1.05 + .16, 8.9, z + .23, SPRUCE);
         }
         s.box(mid - .85, .1, z - .25, mid + .85, 1.1, z + .25, BRASS);
         // a round window, lit from the corridor
         s.disc(v(mid, 7.3, z), v(0, 0, 1), .72, .5, 9, OLDBRASS);
         s.disc(v(mid, 7.3, z), v(0, 0, 1), .54, .56, 8, open ? MILK : SHADE);
         s.box(mid - .6, 7.26, z - .34, mid + .6, 7.34, z + .34, OLDBRASS);
         s.box(mid - .04, 6.7, z - .36, mid + .04, 7.9, z + .36, OLDBRASS);
         for (double y : new double[] {1.6, 4.6, 7.9}) {
            s.box(hinge - .12, y - .3, z - .3, hinge + .12, y + .3, z + .3, IRON);
            s.bar(v(hinge, y, z + .24), v(mid, y + .12, z + .24), v(0, 1, 0), .16, .1, IRON);
         }
         if (open) {
            s.limb(v(in + side * .3, 3.6, z + .36), v(in + side * .3, 5.2, z + .36), .1, GOLD);
            s.box(in + side * .3 - .1, 3.6, z + .1, in + side * .3 + .1, 3.75, z + .38, BRASS);
            s.box(in + side * .3 - .1, 5.05, z + .1, in + side * .3 + .1, 5.2, z + .38, BRASS);
         }
      }
   }

   // ---------------------------------------------------------------- the hall's fittings

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < Floor01.ROWS.length; i++) {
         int z = Floor01.ROWS[i];
         s.bone("tags" + i, "root", v(0, .46, z + .1));
         for (int side = -1; side <= 1; side += 2) {
            s.bone("row" + i + (side < 0 ? "w" : "e"), "root", null);
            for (int n = 0; n < 2; n++) {
               double from = n == 0 ? 4.55 : 15.55, x0 = side < 0 ? -from - 7.9 : from;
               bench(s, x0, z, 7.9, i * 4 + n * 2 + (side + 1) / 2);
            }
         }
      }
      for (int[] one : Floor01.SETTLED) {
         int i = 0;
         while (Floor01.ROWS[i] != one[0]) {
            i++;
         }
         settled(s, "row" + i + (one[1] < 0 ? "w" : "e"), "tags" + i, one[1], one[0], one[2]);
      }
      double[][] left = {{29, 23, 0}, {24, 14.6, 1}, {24, -12, 2}, {24, -22, 3}, {19, 21.8, 4}, {19, -21, 0}, {14, 12, 3}, {14, 22.4, 1}, {14, -12.3, 5}, {0, -18, 4}, {0, -22, 0}, {0, 5.4, 2}, {-5, 12, 3}, {-5, 19, 5}, {-5, -8, 1}, {-5, -23, 4}, {-10, 7, 0}, {-10, -20, 2}, {-10, 23, 1}};
      for (double[] at : left) {
         int i = 0;
         while (Floor01.ROWS[i] != (int)at[0]) {
            i++;
         }
         s.bone("row" + i + (at[1] < 0 ? "w" : "e"), "", null);
         belongings(s, at[1], .56, at[0] - .12, (int)at[2]);
      }
      desk(s);
      records(s);
      clock(s);
      globes(s);
      corners(s);
      rails(s);
      gallery(s);
      wards(s);
   }

   /** Slats, a back that leans, cast-iron ends with scrolls and a brass number plate. Sitters face north. */
   private static void bench(SculptProps s, double x0, double z, double wide, int seed) {
      double x1 = x0 + wide;
      for (int i = 0; i < 4; i++) {
         double a = z - .46 + i * .2, sag = .012 * hash(i, seed, 1);
         s.box(x0 + .05, .47 - sag, a, x1 - .05, .54 - sag, a + .17, i == 0 ? SPRUCE : OAK);
      }
      for (int i = 0; i < 4; i++) {
         double y = .68 + i * .2;
         if (hash(seed, i, 5) < .07) {
            // a slat has gone from this one
            s.bar(v(x0 + .1, y, z + .36 + i * .035), v(x0 + wide * .45, y - .02, z + .36 + i * .035), v(0, 1, 0), .16, .06, OAK);
            continue;
         }
         s.bar(v(x0 + .05, y, z + .36 + i * .035), v(x1 - .05, y, z + .36 + i * .035), v(0, 1, 0), .165, .06, i % 2 == 0 ? OAK : SPRUCE);
      }
      s.bar(v(x0, 1.46, z + .5), v(x1, 1.46, z + .5), v(0, 1, 0), .1, .15, SPRUCE);
      s.box(x0 + .1, .4, z - .4, x1 - .1, .47, z - .32, IRON);
      for (int i = 0; i < 4; i++) {
         double x = x0 + .12 + i * (wide - .24) / 3;
         s.bar(v(x, .47, z - .38), v(x, 0, z - .5), v(1, 0, 0), .1, .08, IRON);
         s.bar(v(x, 1.42, z + .53), v(x, .4, z + .33), v(1, 0, 0), .1, .07, IRON);
         s.bar(v(x, .44, z + .34), v(x, 0, z + .5), v(1, 0, 0), .1, .08, IRON);
         if (i == 0 || i == 3) {
            s.bar(v(x, .84, z + .4), v(x, .8, z - .34), v(1, 0, 0), .15, .07, SPRUCE);
            s.bar(v(x, .8, z - .3), v(x, .48, z - .42), v(1, 0, 0), .09, .07, IRON);
            s.ring(v(x, .24, z), v(1, 0, 0), .16, .05, .06, 7, IRON, 0);
         }
      }
      double px = x0 < 0 ? x1 : x0;
      s.box(px - .06, .95, z + .3, px + .06, 1.2, z + .56, BRASS);
   }

   /** The boneless weight of one who has been here too long. All dust, all grey, and lower than the bench's back. */
   private static void settled(SculptProps s, String row, String tags, double x, double z, int how) {
      s.bone(row, "", null);
      double lean = how == 0 ? -.3 : how == 1 ? .3 : .06;
      if (how == 3) {
         // lying along it, a coat over the face
         s.bar(v(x - .5, .68, z - .02), v(x + .25, .7, z - .04), v(0, 0, 1), .46, .26, DUSTCOAT);
         s.bar(v(x + .2, .68, z - .02), v(x + .78, .64, z - .16), v(0, 0, 1), .3, .2, DUSTY);
         s.bar(v(x + .74, .66, z - .15), v(x + 1.15, .6, z + .02), v(0, 0, 1), .22, .16, DUSTY);
         s.bar(v(x + 1.1, .64, z), v(x + 1.34, .72, z + .02), v(0, 0, 1), .16, .12, GREYSKIN);
         s.box(x - .92, .56, z - .2, x - .56, .84, z + .1, GREYSKIN);
         s.bar(v(x - 1, .84, z - .3), v(x - .3, .88, z + .06), v(0, 0, 1), .5, .05, DUSTCOAT);
         s.bar(v(x - .98, .85, z - .28), v(x - 1.04, .5, z - .34), v(0, 0, 1), .42, .05, DUSTCOAT);
         s.bar(v(x - .3, .7, z - .28), v(x - .2, .2, z - .5), v(0, 0, 1), .12, .1, DUSTCOAT);
         s.bar(v(x - .2, .22, z - .5), v(x - .18, .05, z - .52), v(0, 0, 1), .1, .07, GREYSKIN);
         web(s, x + .3, z, .85);
      } else {
         double nx = x + lean, ny = how == 2 ? 1.13 : 1.08, nz = z + (how == 2 ? .02 : .16);
         s.bar(v(x, .56, z - .06), v(nx, ny, nz), v(1, 0, 0), .46, .28, DUSTCOAT);
         s.bar(v(x - .02, .58, z - .16), v(nx * .98 + x * .02, ny - .06, nz - .12), v(1, 0, 0), .24, .14, DUSTY);
         s.bar(v(nx - .27, ny - .04 - lean * .3, nz), v(nx + .27, ny - .04 + lean * -.6, nz), v(0, 0, 1), .26, .17, DUSTCOAT);
         // the head has gone over
         double hx = nx + lean * .75, hy = ny + (how == 2 ? .1 : .13), hz = nz - (how == 2 ? .22 : .02);
         s.bar(v(nx, ny - .04, nz), v(hx, hy, hz), v(1, 0, 0), .13, .13, GREYSKIN);
         double[] up = how == 2 ? v(0, .3, -.95) : v(lean * 2.6, .55, .1);
         double[] d = norm(up), top = v(hx + d[0] * .27, hy + d[1] * .27, hz + d[2] * .27);
         s.bar(v(hx - d[0] * .06, hy - d[1] * .06, hz - d[2] * .06), top, v(d[1], -d[0], 0), .25, .26, GREYSKIN);
         s.bar(v(hx + d[0] * .12, hy + d[1] * .12, hz + d[2] * .12 + .03), v(top[0] + d[0] * .03, top[1] + d[1] * .03, top[2] + .03), v(d[1], -d[0], 0), .28, .27, DUSTY);
         for (int i = -1; i <= 1; i += 2) {
            // thighs out, shins slid far forward: no feet show under the seat
            double k = x + i * .13 + lean * .2;
            s.bar(v(x + i * .11, .62, z - .1), v(k + i * .08, .58, z - .56), v(1, 0, 0), .19, .17, DUSTY);
            s.bar(v(k + i * .08, .58, z - .54), v(k + i * .14, .1, z - .98), v(1, 0, 0), .14, .13, i < 0 ? DUSTY : GREYSKIN);
            s.bar(v(k + i * .14, .08, z - .94), v(k + i * .2, .16, z - 1.18), v(1, 0, 0), .12, .1, GREYSKIN);
            double ex = nx + i * .32, ey = .78 - (i * lean > 0 ? .1 : 0);
            s.bar(v(nx + i * .25, ny - .06, nz), v(ex, ey, z - .02), v(1, 0, 0), .15, .14, DUSTCOAT);
            boolean hangs = i * lean > 0 && how != 2;
            double[] w = hangs ? v(ex + i * .1, .5, z - .5) : v(x + i * .06, .72, z - .34);
            s.bar(v(ex, ey, z - .02), w, v(1, 0, 0), .12, .11, DUSTCOAT);
            s.bar(w, v(w[0] - (hangs ? 0 : i * .1), w[1] - (hangs ? .16 : .02), w[2] - .06), v(1, 0, 0), .09, .06, GREYSKIN);
         }
         // skirts of the coat over the seat's edge
         for (int i = 0; i < 4; i++) {
            double k = x - .27 + i * .18;
            s.bar(v(k, .58, z - .3), v(k + .03, .26 - .12 * hash(i, (int)x, how), z - .5), v(1, 0, 0), .19, .04, DUSTCOAT);
         }
         web(s, nx, z, ny);
      }
      s.bone(tags, "", null);
      double tx = x + (how == 1 ? -.16 : .16);
      s.bar(v(tx, .46, z + .1), v(tx + .01, .27, z + .1), v(1, 0, 0), .018, .018, OLDPAPER);
      tag(s, tx, .27, z + .1, .75, GREENED);
   }

   private static void web(SculptProps s, double x, double z, double y) {
      for (int i = 0; i < 5; i++) {
         double a = x - .3 + i * .15, b = x - .75 + i * .4;
         s.bar(v(a, y - .04 * (i & 1), z + .22), v(b, 1.4, z + .46), v(1, 0, 0), .012, .012, WEB);
         if (i > 0) {
            s.bar(v(a - .1, y + (1.4 - y) * .55, z + .35), v(a + .04 + i * .02, y + (1.4 - y) * .5, z + .34), v(0, 1, 0), .012, .012, WEB);
         }
      }
   }

   /** Floor 5's tag: upright, its two top corners cut, a hole, a mark under the number. Hangs from y; units are the caller's. */
   private static void tag(SculptProps s, double x, double y, double z, double size, Mat m) {
      double w = .15 * size, h = .47 * size, t = .03 * size;
      s.box(x - w, y - h, z - t, x + w, y - h * .26, z + t, m);
      s.box(x - w * .62, y - h * .27, z - t * .96, x + w * .62, y - h * .02, z + t * .96, m);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(x + side * w * .82, y - h * .28, z), v(x + side * w * .5, y - h * .04, z), v(1, 0, 0), w * .4, t * 1.8, m);
      }
      s.box(x - w * .2, y - h * .2, z - t * 1.15, x + w * .2, y - h * .1, z + t * 1.15, SHADE);
      s.box(x - w * .7, y - h * .56, z - t * 1.2, x + w * .7, y - h * .48, z + t * 1.2, SHADE);
      s.box(x - w * .7, y - h * .8, z - t * 1.1, x + w * .7, y - h * .76, z + t * 1.1, SHADE);
   }

   /** What people put down beside them. Never in the shape of a person. */
   private static void belongings(SculptProps s, double x, double y, double z, int kind) {
      switch (kind) {
         case 0 -> {
            // a case, with straps
            s.box(x - .42, y, z - .2, x + .42, y + .42, z + .16, LEATHER);
            s.box(x - .43, y + .26, z - .21, x + .43, y + .3, z + .17, HOOD);
            for (int i = -1; i <= 1; i += 2) {
               s.box(x + i * .24 - .04, y - .005, z - .215, x + i * .24 + .04, y + .43, z + .175, HOOD);
               s.box(x + i * .24 - .05, y + .24, z + .17, x + i * .24 + .05, y + .32, z + .2, BRASS);
            }
            s.ring(v(x, y + .44, z - .02), v(0, 0, 1), .1, .035, .05, 8, HOOD, 0);
         }
         case 1 -> {
            // a bowler, brim up, a glove in it
            s.disc(v(x, y + .22, z), v(.1, 1, .05), .27, .035, 9, CHARCOAL);
            s.disc(v(x + .01, y + .12, z), v(.1, 1, .05), .17, .2, 8, CHARCOAL);
            s.disc(v(x + .015, y + .18, z), v(.1, 1, .05), .178, .04, 8, GARTER);
            for (int i = 0; i < 3; i++) {
               s.bar(v(x - .05 + i * .05, y + .2, z), v(x - .16 + i * .09, y + .36 - .04 * i, z - .1), v(1, 0, 0), .035, .03, LEATHER);
            }
         }
         case 2 -> {
            // crutches, leant on the back and slid
            for (int i = 0; i < 2; i++) {
               double a = x + i * .3;
               s.bar(v(a, .04, z - .6), v(a + .35 + i * .2, 1.7, z + .5), v(1, 0, 0), .05, .05, SPRUCE);
               s.bar(v(a + .07, .04, z - .58), v(a + .48 + i * .2, 1.68, z + .5), v(1, 0, 0), .045, .045, SPRUCE);
               s.bar(v(a + .26 + i * .2, 1.7, z + .5), v(a + .58 + i * .2, 1.72, z + .5), v(0, 1, 0), .1, .11, DUSTY);
               s.bar(v(a + .17 + i * .1, .86, z - .05), v(a + .33 + i * .1, .87, z - .05), v(0, 1, 0), .045, .06, SPRUCE);
            }
         }
         case 3 -> {
            // a coat folded in four, a scarf over it
            for (int i = 0; i < 4; i++) {
               s.box(x - .36 + .02 * i, y + i * .06, z - .24 + .015 * (i & 1), x + .36 - .03 * i, y + .055 + i * .06, z + .2, i % 2 == 0 ? DUSTCOAT : BROWN);
            }
            s.bar(v(x + .1, y + .26, z + .16), v(x + .06, y + .25, z - .3), v(1, 0, 0), .16, .035, GARTER);
            s.bar(v(x + .06, y + .26, z - .28), v(x + .02, y - .14, z - .36), v(1, 0, 0), .16, .03, GARTER);
         }
         case 4 -> {
            // flowers, long dead, in paper
            s.bar(v(x - .3, y + .06, z), v(x + .12, y + .1, z - .06), v(0, 0, 1), .2, .12, OLDPAPER);
            for (int i = 0; i < 6; i++) {
               double a = y + .05 + .1 * hash(i, 3, 3), b = z - .2 + i * .06;
               s.bar(v(x + .08, y + .1, z - .05), v(x + .4 + .05 * (i & 1), a, b), v(0, 1, 0), .02, .02, HOOD);
               s.disc(v(x + .42 + .05 * (i & 1), a, b), v(1, .2, 0), .05, .05, 3, i % 3 == 0 ? GARTER : BROWN);
            }
         }
         default -> {
            // an umbrella, and a newspaper somebody finished
            s.bar(v(x - .6, y + .05, z - .05), v(x + .5, y + .07, z + .05), v(0, 1, 0), .1, .1, CHARCOAL);
            s.bar(v(x - .3, y + .05, z - .02), v(x + .3, y + .07, z + .03), v(0, 1, 0), .14, .13, CHARCOAL);
            s.bar(v(x + .48, y + .07, z + .05), v(x + .66, y + .08, z + .07), v(0, 1, 0), .035, .035, SPRUCE);
            s.ring(v(x + .66, y + .02, z + .07), v(0, 0, 1), .06, .03, .03, 6, SPRUCE, .3);
            s.bar(v(x - .5, y + .02, z - .28), v(x + .1, y + .03, z - .24), v(0, 0, 1), .34, .03, OLDPAPER);
         }
      }
   }

   private static void desk(SculptProps s) {
      s.bone("desk", "root", null);
      // the counter, 9 wide and waist high, moulded front and a worn top
      s.box(-4.5, 0, -43.45, 4.5, .92, -41.62, OAK);
      s.box(-4.5, .92, -43.6, 4.5, 1.05, -41.4, SPRUCE);
      s.box(-4.5, .86, -43.55, 4.5, .93, -41.46, BRASS);
      s.box(-4.5, 0, -43.5, 4.5, .14, -41.5, BLACK);
      for (int i = 0; i < 6; i++) {
         double x = -3.75 + i * 1.5;
         s.box(x - .58, .24, -41.66, x + .58, .78, -41.54, SPRUCE);
         s.box(x - .46, .32, -41.6, x + .46, .7, -41.49, OAK);
         s.box(x - .78, .14, -41.64, x - .7, .86, -41.47, OLDBRASS);
      }
      // what still lies on it: an open book, a pen, a spike of slips
      s.bar(v(-2.62, 1.09, -42.5), v(-2.02, 1.14, -42.44), v(0, 0, 1), .8, .06, PAPER);
      s.bar(v(-2.02, 1.14, -42.44), v(-1.42, 1.09, -42.38), v(0, 0, 1), .8, .06, PAPER);
      s.box(-2.72, 1.05, -42.92, -1.34, 1.08, -41.98, LEATHER);
      for (int i = 0; i < 6; i++) {
         s.bar(v(-2.55, 1.135, -42.8 + i * .11), v(-2.1, 1.17, -42.76 + i * .11), v(0, 0, 1), .02, .012, INK);
      }
      s.bar(v(-1.1, 1.08, -42.5), v(-.8, 1.1, -42.1), v(0, 1, 0), .03, .03, SPRUCE);
      s.disc(v(2.2, 1.08, -42.5), v(0, 1, 0), .16, .06, 6, IRON);
      s.limb(v(2.2, 1.05, -42.5), v(2.2, 1.6, -42.5), .025, STEEL);
      for (int i = 0; i < 6; i++) {
         s.bar(v(2.02, 1.14 + i * .05, -42.6 + .03 * i), v(2.4, 1.15 + i * .05, -42.42 - .02 * i), v(0, 0, 1), .22, .015, i % 2 == 0 ? OLDPAPER : PAPER);
      }
      for (int side = -1; side <= 1; side += 2) {
         // towers: pilasters, cornices, a carved slip on each panel
         for (double x : new double[] {5, 11.5, 18}) {
            s.box(side * x - .5, 0, -40.62, side * x + .5, 6.4, -40.3, OAK);
            for (int k = -1; k <= 1; k++) {
               s.box(side * x + k * .27 - .07, .9, -40.34, side * x + k * .27 + .07, 5.5, -40.22, SPRUCE);
            }
            s.box(side * x - .6, 0, -40.6, side * x + .6, .7, -40.2, BLACK);
            s.box(side * x - .62, 5.7, -40.6, side * x + .62, 6.15, -40.16, BRASS);
            s.disc(v(side * x, 7.95, -41), v(0, 1, 0), .34, .3, 7, OLDBRASS);
            s.disc(v(side * x, 8.35, -41), v(0, 1, 0), .26, .7, 7, MILK);
            s.disc(v(side * x, 8.8, -41), v(0, 1, 0), .34, .16, 7, BRASS);
            s.limb(v(side * x, 8.8, -41), v(side * x, 9.2, -41), .09, GOLD);
         }
         double lo = side < 0 ? -18.7 : 4.3, hi = side < 0 ? -4.3 : 18.7;
         s.box(lo, 6.35, -40.66, hi, 6.7, -40.05, SPRUCE);
         s.box(lo - .1, 6.7, -40.7, hi + .1, 6.92, -39.86, OLDBRASS);
         for (double x : new double[] {8.25, 14.75}) {
            s.box(side * x - 2.3, 1.1, -40.56, side * x + 2.3, 5.3, -40.44, SPRUCE);
            s.box(side * x - 2, 1.4, -40.5, side * x + 2, 5, -40.38, OAK);
            // a hand holding a slip, in low relief
            s.bar(v(side * x - .5, 2.1, -40.36), v(side * x + .1, 3.2, -40.36), v(1, 0, 0), .5, .14, OLDBRASS);
            for (int k = 0; k < 4; k++) {
               s.bar(v(side * x - .15 + k * .2, 3 + .05 * k, -40.35), v(side * x - .1 + k * .24, 3.75 - .08 * Math.abs(k - 1), -40.33), v(1, 0, 0), .16, .14, OLDBRASS);
            }
            s.bar(v(side * x + .15, 3.4, -40.27), v(side * x + .4, 4.6, -40.27), v(1, 0, 0), .75, .06, BRASS);
         }
      }
      // the lamp over the bell, on its long arm
      s.bar(v(4.6, 6.3, -42.6), v(2.2, 6.6, -42.3), v(0, 1, 0), .14, .14, OLDBRASS);
      s.bar(v(2.2, 6.6, -42.3), v(.1, 5.1, -42), v(0, 1, 0), .11, .11, BRASS);
      s.disc(v(2.2, 6.6, -42.3), v(0, 0, 1), .2, .24, 6, GOLD);
      s.limb(v(.1, 5.15, -42), v(0, 4.55, -42), .1, BRASS);
      s.disc(v(0, 4.5, -42), v(0, 1, 0), .24, .18, 8, BRASS);
      s.disc(v(0, 4.3, -42), v(0, 1, 0), .46, .24, 9, GREENSHADE);
      s.disc(v(0, 4.08, -42), v(0, 1, 0), .68, .22, 10, GREENSHADE);
      s.ring(v(0, 3.94, -42), v(0, 1, 0), .7, .06, .08, 14, GOLD, 0);
      s.disc(v(0, 3.98, -42), v(0, 1, 0), .34, .16, 7, MILK);
      s.limb(v(.42, 3.95, -42), v(.42, 3.4, -42), .02, GOLD);
      s.disc(v(.42, 3.38, -42), v(0, 1, 0), .05, .08, 4, GOLD);
   }

   private static void records(SculptProps s) {
      // drawers left open, slips hanging out of them, ladders on a rail: cut into parts for the light
      for (int part = 0; part < 6; part++) {
         s.bone("records" + part, "root", null);
         for (int i = 0; i < 34; i++) {
            int x = -29 + part * 10 + (int)(hash(i, part, 11) * 9), y = 1 + (int)(hash(i, part, 12) * 27);
            if (y > 13 && y < 24 && Math.abs(x) < 11 || y % 6 == 0 || Math.floorMod(x, 6) == 3 || y > 24 && Math.abs(x) > 22) {
               continue;
            }
            double out = .25 + .7 * hash(i, part, 13), z = -51.5;
            if (hash(i, part, 14) < .55) {
               s.box(x - .4, y + .12, z, x + .4, y + .62, z + out, OAK);
               s.box(x - .45, y + .08, z + out, x + .45, y + .68, z + out + .07, SPRUCE);
               s.box(x - .32, y + .6, z + .05, x + .32, y + .74, z + out - .06, OLDPAPER);
               s.box(x - .14, y + .3, z + out + .06, x + .14, y + .4, z + out + .13, BRASS);
            }
            if (hash(i, part, 15) < .7) {
               double sway = (hash(i, part, 16) - .5) * .5, l = .5 + 1.1 * hash(i, part, 17);
               s.bar(v(x - .1, y + .3, z + .1), v(x - .1, y + .24, z + out + .1), v(1, 0, 0), .34, .02, PAPER);
               s.bar(v(x - .1, y + .26, z + out + .1), v(x - .1 + sway, y - l, z + out + .14 + Math.abs(sway) * .3), v(1, 0, 0), .34, .02, hash(i, part, 18) < .5 ? PAPER : OLDPAPER);
            }
         }
      }
      s.bone("ladders", "root", null);
      s.bar(v(-29.5, 18.4, -50.2), v(-9.8, 18.4, -50.2), v(0, 1, 0), .14, .14, BRASS);
      s.bar(v(9.8, 18.4, -50.2), v(29.5, 18.4, -50.2), v(0, 1, 0), .14, .14, BRASS);
      for (double x : new double[] {-21.4, 17.2}) {
         double lean = x < 0 ? 0 : .5;
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(x + side * .55, .1, -48.6), v(x + lean + side * .5, 18.6, -50.1), v(1, 0, 0), .12, .2, SPRUCE);
            s.disc(v(x + side * .55, .14, -48.55), v(1, 0, 0), .15, .12, 6, IRON);
            s.ring(v(x + lean + side * .5, 18.45, -50.2), v(1, 0, 0), .22, .06, .12, 8, OLDBRASS, 0);
         }
         for (int i = 1; i < 24; i++) {
            double t = i / 24.0;
            s.bar(v(x + lean * t - .54, .1 + 18.5 * t, -48.6 - 1.5 * t), v(x + lean * t + .54, .1 + 18.5 * t, -48.6 - 1.5 * t), v(0, 1, 0), .07, .13, OAK);
         }
      }
      // paper has come down in drifts
      for (int h = 0; h < 4; h++) {
         s.bone("drift" + h, "root", null);
         double x = new double[] {-25, 24, -12.5, 36}[h], z = new double[] {-48.7, -48.9, -39.3, -45}[h];
         for (int i = 0; i < 34; i++) {
            double a = Math.PI * 2 * hash(i, h, 21), r = 2.4 * Math.sqrt(hash(i, h, 22)), y = .03 + .3 * hash(i, h, 23) * Math.max(0, 1 - r / 2) + i * .0016, t = (hash(i, h, 24) - .5) * .16, q = Math.PI * hash(i, h, 25);
            double dx = Math.cos(q) * .22, dz = Math.sin(q) * .22, px = x + Math.cos(a) * r * 1.4, pz = z + Math.sin(a) * r * .6;
            s.bar(v(px - dx, y - t * .3 + .02, pz - dz), v(px + dx, y + Math.abs(t) + .02, pz + dz), v(-dz, 0, dx), .3, .014, i % 3 == 0 ? OLDPAPER : PAPER);
         }
      }
   }

   /** Over the lift: nine blocks across, and no hands. */
   private static void clock(SculptProps s) {
      s.bone("clock", "root", null);
      double y = 21, z = 47.3;
      s.disc(v(0, y, z), v(0, 0, 1), 4.6, .5, 16, OLDBRASS);
      s.ring(v(0, y, z - .3), v(0, 0, 1), 4.45, .4, .5, 32, BRASS, 0);
      s.disc(v(0, y, z - .22), v(0, 0, 1), 4.2, .3, 16, CLOCK);
      s.ring(v(0, y, z - .4), v(0, 0, 1), 3.75, .06, .06, 32, INK, 0);
      s.ring(v(0, y, z - .4), v(0, 0, 1), 2.75, .06, .06, 28, INK, 0);
      for (int i = 0; i < 60; i++) {
         double a = Math.PI * 2 * i / 60, c = Math.cos(a), q = Math.sin(a);
         if (i % 5 == 0) {
            for (int k = i % 15 == 0 ? -1 : 0; k <= (i % 15 == 0 ? 1 : 0); k++) {
               double ox = -q * k * .24, oy = c * k * .24;
               s.bar(v(c * 2.85 + ox, y + q * 2.85 + oy, z - .42), v(c * 3.62 + ox, y + q * 3.62 + oy, z - .42), v(-q, c, 0), .15, .07, INK);
            }
         } else {
            s.bar(v(c * 3.8, y + q * 3.8, z - .42), v(c * 4, y + q * 4, z - .42), v(-q, c, 0), .05, .05, INK);
         }
      }
      // the boss is still there, and the two pale places where the hands wore the face
      s.disc(v(0, y, z - .5), v(0, 0, 1), .34, .3, 8, BRASS);
      s.disc(v(0, y, z - .66), v(0, 0, 1), .14, .2, 6, SHADE);
      s.bar(v(0, y - 5.1, z), v(0, y - 8.6, z), v(1, 0, 0), 2.6, .5, OAK);
      s.box(-1.5, y - 5.2, z - .35, 1.5, y - 4.7, z + .3, OLDBRASS);
      s.box(-1.5, y - 8.9, z - .35, 1.5, y - 8.5, z + .3, OLDBRASS);
      s.box(-1, y - 8.4, z - .3, 1, y - 5.3, z - .24, SHADE);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 1.15 - .15, y - 8.5, z - .42, side * 1.15 + .15, y - 5.2, z, BRASS);
      }
      s.bone("pendulum", "root", v(0, y - 5.2, z - .4));
      s.bar(v(0, y - 5.2, z - .4), v(0, y - 7.6, z - .4), v(1, 0, 0), .09, .06, BRASS);
      s.disc(v(0, y - 7.7, z - .42), v(0, 0, 1), .44, .1, 9, GOLD);
      s.disc(v(0, y - 7.7, z - .46), v(0, 0, 1), .28, .1, 8, BRASS);
   }

   private static void globes(SculptProps s) {
      int n = 0;
      for (int z : new int[] {27, 15, 7, -3, -15}) {
         for (int side = -1; side <= 1; side += 2) {
            double x = side * 14, top = Floor01.vault((int)x, z);
            s.bone("globe" + n++, "root", v(x, top, z));
            s.limb(v(x, 12.4, z), v(x, top, z), .1, OLDBRASS);
            for (double y = 15; y < top - 1; y += 4.5) {
               s.disc(v(x, y, z), v(0, 1, 0), .15, .3, 6, BRASS);
            }
            s.disc(v(x, top - .2, z), v(0, 1, 0), .6, .3, 8, OLDBRASS);
            s.disc(v(x, 12.3, z), v(0, 1, 0), .3, .5, 7, BRASS);
            s.disc(v(x, 11.95, z), v(0, 1, 0), .62, .22, 9, BRASS);
            double[][] slices = {{.5, 11.7, .24}, {.7, 11.48, .24}, {.8, 11.2, .36}, {.74, 10.88, .3}, {.54, 10.62, .24}, {.28, 10.45, .16}};
            for (double[] b : slices) {
               s.disc(v(x, b[1], z), v(0, 1, 0), b[0], b[2], 9, MILK);
            }
            s.ring(v(x, 11.2, z), v(0, 1, 0), .84, .06, .1, 14, BRASS, 0);
            s.disc(v(x, 10.32, z), v(0, 1, 0), .1, .18, 5, GOLD);
            for (int i = 0; i < 3; i++) {
               double a = Math.PI * 2 * i / 3 + side;
               s.bar(v(x + Math.cos(a) * .6, 11.95, z + Math.sin(a) * .6), v(x + Math.cos(a) * .86, 11.2, z + Math.sin(a) * .86), v(-Math.sin(a), 0, Math.cos(a)), .07, .05, BRASS);
            }
         }
      }
   }

   private static void corners(SculptProps s) {
      s.bone("small", "root", null);
      // three benches for children: nobody on them, one hat
      for (int z : new int[] {30, 27, 24}) {
         for (int i = 0; i < 3; i++) {
            s.box(33.6, .28, z - .28 + i * .16, 37.4, .33, z - .15 + i * .16, i == 1 ? SPRUCE : OAK);
            s.bar(v(33.6, .44 + i * .14, z + .24 + i * .03), v(37.4, .44 + i * .14, z + .24 + i * .03), v(0, 1, 0), .11, .045, i == 1 ? SPRUCE : OAK);
         }
         for (int i = 0; i < 3; i++) {
            double x = 33.75 + i * 1.75;
            s.bar(v(x, .3, z - .22), v(x, 0, z - .28), v(1, 0, 0), .07, .06, IRON);
            s.bar(v(x, .84, z + .33), v(x, 0, z + .24), v(1, 0, 0), .07, .055, IRON);
         }
      }
      s.disc(v(35, .36, 26.9), v(.05, 1, 0), .16, .03, 8, NAVY);
      s.disc(v(35, .43, 26.9), v(.05, 1, 0), .1, .13, 7, NAVY);
      s.disc(v(35, .4, 26.9), v(.05, 1, 0), .108, .035, 7, GARTER);
      s.bar(v(35.09, .4, 26.95), v(35.3, .34, 27.05), v(0, 0, 1), .05, .02, GARTER);
      s.bone("luggage", "root", null);
      double[][] heap = {{-40, 0, 30, 0}, {-39, 0, 30.2, 0}, {-39.6, .42, 30.1, 3}, {-40, 0, 28, 0}, {-38, 0, 28, 0}, {-40, .42, 28.1, 1}, {-40, 0, 26, 3}, {-39, 0, 25, 0}, {-39.1, .43, 25, 5}, {-38, .43, 28, 4}};
      for (double[] p : heap) {
         belongings(s, p[0], p[1], p[2], (int)p[3]);
      }
      // a trunk on its end, and a rack with one umbrella
      s.box(-41.2, 0, 26.7, -40.5, 1.5, 27.3, LEATHER);
      s.box(-41.25, .7, 26.65, -40.45, .8, 27.35, BRASS);
      s.box(-41.25, 0, 26.65, -40.45, .1, 27.35, OLDBRASS);
      s.box(-41.25, 1.42, 26.65, -40.45, 1.54, 27.35, OLDBRASS);
      s.bone("bay", "root", null);
      for (int z : new int[] {4, 7, 10}) {
         parked(s, 39.9, z, z == 7);
      }
      s.limb(v(41.4, 4.2, 7), v(40.4, 4.2, 7), .1, IRON);
      s.limb(v(40.4, 4.2, 7), v(40.4, 3.7, 7), .04, IRON);
      s.box(40.2, 3.1, 6.8, 40.6, 3.6, 7.2, MILK);
      s.box(40.12, 3.58, 6.72, 40.68, 3.72, 7.28, OLDBRASS);
      s.box(40.12, 3, 6.72, 40.68, 3.12, 7.28, OLDBRASS);
      s.bone("window", "root", null);
      // the clerk's window: a grille, a shelf worn in the middle, a dish for coins
      for (int i = 0; i < 15; i++) {
         double z = 4.7 + i * .33;
         if (Math.abs(z - 7) < .55) {
            s.limb(v(-39.42, 1.8, z), v(-39.42, 4.4, z), .055, BRASS);
         } else {
            s.limb(v(-39.42, 1.05, z), v(-39.42, 4.4, z), .055, BRASS);
         }
      }
      for (double y : new double[] {2.6, 3.9}) {
         s.bar(v(-39.42, y, 4.5), v(-39.42, y, 9.5), v(0, 1, 0), .08, .1, OLDBRASS);
      }
      s.ring(v(-39.42, 1.75, 7), v(1, 0, 0), .62, .08, .1, 14, GOLD, 0);
      s.box(-40, .98, 4.5, -38.9, 1.1, 9.5, SPRUCE);
      s.box(-39, .84, 4.4, -38.8, .98, 9.6, BRASS);
      s.disc(v(-39.1, 1.13, 7), v(0, 1, 0), .24, .06, 8, BRIGHT);
      s.box(-39.6, 4.4, 4.3, -39.2, 4.9, 9.7, OAK);
      s.box(-39.65, 4.9, 4.1, -39.05, 5.1, 9.9, OLDBRASS);
      for (int i = 0; i < 2; i++) {
         s.bone("ropes" + i, "root", null);
         double x = i == 0 ? -14 : 15, z = i == 0 ? -21.5 : -20.5;
         for (int k = 0; k < 4; k++) {
            double px = x + k * 2.1, pz = z + (k % 2 == 0 ? 0 : 1.1);
            boolean down = k == 2;
            double[] foot = v(px, .06, pz), head = down ? v(px + 1, .16, pz + .5) : v(px, 1.1, pz);
            s.disc(foot, down ? v(.8, .3, .4) : v(0, 1, 0), .3, .08, 8, OLDBRASS);
            s.limb(foot, head, .09, BRASS);
            s.disc(head, down ? v(.8, .1, .4) : v(0, 1, 0), .11, .16, 6, GOLD);
            if (k == 0) {
               s.tube(v(px, .98, pz), v(px + 2.1, .98, pz + 1.1), .3, .07, RED);
            }
         }
      }
   }

   /** A trolley left against the wall, lying along x. */
   private static void parked(SculptProps s, double x, double z, boolean sheet) {
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(x - 1.4, .86, z + side * .46), v(x + 1.4, .86, z + side * .46), v(0, 1, 0), .07, .07, IRON);
         s.bar(v(x - 1.2, .3, z + side * .44), v(x + 1.2, .3, z + side * .44), v(0, 1, 0), .05, .05, IRON);
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(x + e * 1.2, .16, z + side * .44), v(x + e * 1.2, .9, z + side * .46), .07, IRON);
            s.disc(v(x + e * 1.2, .16, z + side * .44), v(0, 0, 1), .16, .08, 7, OLDBRASS);
            s.bar(v(x + e * 1.4, .86, z + side * .46), v(x + e * 1.5, 1.25, z + side * .46), v(0, 0, 1), .06, .06, IRON);
         }
      }
      s.bar(v(x + 1.5, 1.25, z - .46), v(x + 1.5, 1.25, z + .46), v(0, 1, 0), .07, .07, IRON);
      s.box(x - 1.38, .88, z - .43, x + 1.38, 1, z + .43, LEATHER);
      if (sheet) {
         s.bar(v(x - 1.2, 1.06, z), v(x + 1.1, 1.05, z), v(0, 0, 1), .8, .1, SHEET);
         s.bar(v(x - .6, 1.04, z + .42), v(x - .4, .5, z + .52), v(1, 0, 0), 1.1, .04, SHEET);
      } else {
         s.box(x + .8, 1, z - .32, x + 1.3, 1.14, z + .32, SHEET);
         for (int i = -1; i <= 1; i += 2) {
            s.bar(v(x + i * .5, 1.03, z - .46), v(x + i * .5 + .05, 1.04, z + .46), v(1, 0, 0), .1, .04, LEATHER);
         }
      }
   }

   private static void rails(SculptProps s) {
      for (int side = -1; side <= 1; side += 2) {
         s.bone("rail" + (side < 0 ? "w" : "e"), "root", null);
         s.bar(v(side * 9, 4.32, 37), v(side * 31, 4.32, 37), v(0, 1, 0), .13, .16, BRASS);
         for (int i = 0; i <= 11; i++) {
            double x = side * (9 + i * 2);
            s.limb(v(x, 3.9, 37), v(x, 4.3, 37), .08, OLDBRASS);
            if (i % 11 == 0) {
               s.disc(v(x, 4.5, 37), v(0, 1, 0), .22, .3, 7, GOLD);
            }
         }
         // down the great stair
         s.bar(v(side * 8.6, 4.2, 36.9), v(side * 8.6, 1.15, 33.4), v(1, 0, 0), .13, .13, BRASS);
         s.limb(v(side * 8.6, 0, 33.4), v(side * 8.6, 1.15, 33.4), .16, OLDBRASS);
         s.disc(v(side * 8.6, 1.3, 33.4), v(0, 1, 0), .2, .3, 7, GOLD);
         s.limb(v(side * 8.6, 1.2, 35.2), v(side * 8.6, 2.7, 35.2), .1, OLDBRASS);
      }
   }

   /** Up in the galleries they are only shapes against the light, all turned one way. */
   private static void gallery(SculptProps s) {
      int n = 0;
      for (int side = -1; side <= 1; side += 2) {
         for (int z : new int[] {25, 13, -11}) {
            s.bone("above" + n++, "root", null);
            for (int k = 0; k < 4; k++) {
               double x = side * (33.2 + k * 1.7), y = 14, q = z + (k & 1) * .1, lean = (hash(k, z, side) - .5) * .5, h = hash(k, z, side + 5) * .16;
               s.bar(v(x, y + .5, q), v(x + lean * .5, y + 1.16 - h, q + .05), v(1, 0, 0), .48, .3, DUSTCOAT);
               s.bar(v(x + lean * .5 - .28, y + 1.12 - h, q + .05), v(x + lean * .5 + .28, y + 1.12 - h - lean * .2, q + .05), v(0, 0, 1), .26, .17, DUSTCOAT);
               s.bar(v(x + lean * .5, y + 1.14 - h, q + .02), v(x + lean * .95, y + 1.5 - h, q - .04), v(1, 0, 0), .25, .26, GREYSKIN);
               s.bar(v(x + lean * .8, y + 1.38 - h, q + .02), v(x + lean, y + 1.56 - h, q), v(1, 0, 0), .28, .29, k == 2 ? BROWN : DUSTY);
               for (int i = -1; i <= 1; i += 2) {
                  s.bar(v(x + i * .12, y + .55, q - .05), v(x + i * .15, y + .5, q - .6), v(1, 0, 0), .19, .17, DUSTY);
                  s.bar(v(x + i * .15, y + .5, q - .56), v(x + i * .16, y + .04, q - .66), v(1, 0, 0), .14, .13, DUSTY);
               }
            }
            double a = side < 0 ? -39.3 : 32.3;
            s.box(a, 14.4, z - .35, a + 7, 14.5, z + .3, OAK);
            s.box(a, 14.75, z + .34, a + 7, 15.1, z + .42, OAK);
            for (int i = 0; i < 3; i++) {
               s.box(a + .1 + i * 3.35, 14, z - .3, a + .2 + i * 3.35, 14.8, z + .36, IRON);
            }
         }
      }
   }

   private static void wards(SculptProps s) {
      s.bone("wards", "root", null);
      doorLeaves(s, -34, -49.42, false);
      // what the east pair hides: one of floor 2's beds behind its curtain, and the light that never goes out
      s.bone("ward", "root", null);
      double ox = s.ox, oy = s.oy, oz = s.oz, turn = s.turn, unit = s.unit;
      s.bed(33, 0, -56.4, 0, true);
      s.at(ox, oy, oz, 0, 16);
      s.turn = turn;
      s.unit = unit;
      s.limb(v(34.3, 3, -58.4), v(34.3, 3, -54.9), .1, BRASS);
      s.limb(v(34.3, 3, -54.9), v(31.6, 3, -54.9), .1, BRASS);
      s.limb(v(34.3, 3, -54.9), v(34.3, 5, -58.4), .06, OLDBRASS);
      for (int i = 0; i < 6; i++) {
         double z = -58.2 + i * .3;
         s.ring(v(34.3, 2.96, z), v(0, 0, 1), .09, .03, .03, 6, BRASS, 0);
         s.bar(v(34.3 + (i & 1) * .12, 2.92, z), v(34.3 + (i & 1) * .12, .42, z), v(0, 0, 1), .33, .035, LINEN);
         s.bar(v(34.3 + (i & 1) * .12, .5, z), v(34.3 + (i & 1) * .12, .35, z), v(0, 0, 1), .335, .045, GARTER);
      }
      s.disc(v(34.9, .12, -54.6), v(0, 1, 0), .16, .1, 7, BRASS);
      s.disc(v(34.9, .24, -54.6), v(0, 1, 0), .12, .18, 7, AMBER);
   }

   // ---------------------------------------------------------------- the Waiting

   /** In sixteenths, 34 high. Everything hangs from "all"; "tagS" lies by its heel under the seat while it sits. */
   private static void waiting(SculptProps s, int kind) {
      Mat coat = kind == 1 ? CHARCOAL : kind == 2 ? BROWN : kind == 3 ? NAVY : MOSS, hair = kind == 1 ? DARKHAIR : kind == 2 ? WHITEHAIR : kind == 3 ? FAIRHAIR : DARKHAIR;
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 15, 0));
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "R" : "L";
         double x = side * 2.1;
         s.bone("leg" + q, "all", v(x, 15, 0));
         s.limb(v(x, 15.6, 0), v(x * 1.08, 11, .25), 3.3, GOWN);
         s.limb(v(x * 1.04, 12, .1), v(x * 1.12, 8.2, .3), 2.4, SKIN);
         s.box(x * 1.12 - 1.05, 7.4, -.5, x * 1.12 + 1.05, 9.1, 1.6, SKIN);
         s.bone("shin" + q, "leg" + q, v(x * 1.12, 8.2, .3));
         s.limb(v(x * 1.12, 8.2, .3), v(x * 1.14, 1.4, -.3), 1.75, SKIN);
         s.limb(v(x * 1.13, 7.2, -.3), v(x * 1.14, 4.2, -.7), 1.9, SKIN);
         s.box(x * 1.14 - 1, .6, -1.5, x * 1.14 + 1, 2, .8, SKIN);
         s.bone("foot" + q, "shin" + q, v(x * 1.14, 1.2, 0));
         s.bar(v(x * 1.14, 1, -1.6), v(x * 1.2, .7, 2.2), v(1, 0, 0), 2, 1.1, SKIN);
         for (int i = 0; i < 4; i++) {
            s.box(x * 1.2 - 1.05 + i * .54, .15, 2 + (side < 0 ? 3 - i : i) * -.14, x * 1.2 - .62 + i * .54, .85, 3.2 + (side < 0 ? 3 - i : i) * -.2, SKIN);
         }
      }
      // one toe, a loop, the tag. It drags beside the foot when the thing walks
      s.bone("tag", "footR", v(-2.9, .7, 2.9));
      s.ring(v(-2.9, .6, 2.7), v(0, .3, 1), .6, .18, .2, 7, OLDPAPER, 0);
      s.bar(v(-2.9, .3, 3), v(-3.6, .25, 4.6), v(0, 1, 0), .16, .16, OLDPAPER);
      s.bone("tagB", "tag", v(-3.6, .3, 4.6));
      flat(s, -3.7, .3, 4.5, BRIGHT);
      s.bone("tagG", "tag", v(-3.6, .3, 4.6));
      flat(s, -3.7, .3, 4.5, GREENED);
      // the body: a gown, and a good coat over it
      s.bone("body", "all", v(0, 15, 0));
      s.bar(v(0, 14.4, 0), v(0, 20.2, .1), v(1, 0, 0), 6.8, 3.9, GOWN);
      s.bar(v(0, 19.4, .1), v(0, 26.2, -.2), v(1, 0, 0), 7.6, 4.2, GOWN);
      s.bar(v(0, 17.6, -.7), v(0, 26.4, -.8), v(1, 0, 0), 9, 4.4, coat);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 3.4, 15, .8), v(side * 3.1, 25.6, 1.4), v(1, 0, 0), 2.6, 2.3, coat);
         s.bar(v(side * 2.7, 18.4, 2.6), v(side * 1.7, 26, 2.5), v(1, 0, 0), 1.5, .5, coat);
         s.bar(v(side * 1.1, 26.6, 1.2), v(side * 5.4, 25.2, -.5), v(0, 0, 1), 3.9, 1.7, coat);
         s.bar(v(side * 1.9, 26.4, 1.9), v(side * 2.5, 28.4, -1.6), v(1, 0, 0), .8, 1.7, coat);
         s.disc(v(side * 2.9, 21.6, 2.7), v(0, 0, 1), .42, .3, 4, OLDBRASS);
         s.disc(v(side * 3.1, 18.6, 2.5), v(0, 0, 1), .42, .3, 4, OLDBRASS);
      }
      s.bar(v(-2.4, 27.3, -2.3), v(2.4, 27.3, -2.3), v(0, 1, 0), 2.2, .8, coat);
      // three ties down the gown
      for (int i = 0; i < 3; i++) {
         s.bar(v(-.8, 24 - i * 2.6, 2.35), v(.9, 23.5 - i * 2.6, 2.4), v(0, 1, 0), .35, .3, LINEN);
         s.bar(v(.1, 23.8 - i * 2.6, 2.5), v(.4, 22.4 - i * 2.6, 2.7), v(1, 0, 0), .3, .2, LINEN);
      }
      if (kind == 3) {
         s.bar(v(-2.8, 27, 1.4), v(3, 26.4, 1.8), v(0, 1, 0), 1.6, 1.3, GARTER);
         s.bar(v(1.6, 26.6, 2.6), v(2, 19.4, 3.3), v(1, 0, 0), 1.7, .6, GARTER);
      }
      if (kind == 4) {
         // a shawl
         s.bar(v(0, 27.6, -2.6), v(0, 19.6, -3.6), v(1, 0, 0), 8.6, .7, CANVAS);
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * 1.8, 27.2, -.2), v(side * 6.6, 23.4, -.6), v(0, 0, 1), 5.8, 2.4, CANVAS);
            s.bar(v(side * 3.6, 26, 2.3), v(side * -.4, 21, 3.3 + side * .2), v(1, 0, 0), 3, .6, CANVAS);
         }
         for (int i = 0; i < 6; i++) {
            s.bar(v(-3.8 + i * 1.5, 19.9, -3.6), v(-3.9 + i * 1.55, 18.4, -3.9), v(1, 0, 0), .4, .3, CANVAS);
         }
      }
      // skirts: front panels go with the thighs, back ones hang
      s.bone("skirtF", "all", v(0, 16, 1.2));
      for (int i = 0; i < 5; i++) {
         double x = -3 + i * 1.5, low = 7.2 + 1.2 * hash(i, kind, 41);
         s.bar(v(x * .9, 16.4, 2), v(x * 1.2, low, 2.5 + .3 * (i & 1)), v(1, 0, 0), 1.8, .5, GOWN);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 3.5, 17, 1.6), v(side * 4.6, 5.8 + hash(side, kind, 42), 2.4), v(1, 0, 0), 2.4, .8, coat);
         s.bar(v(side * 4.4, 17, -.2), v(side * 5.4, 5.4 + hash(side, kind, 43), .2), v(0, 0, 1), 2.8, .8, coat);
      }
      s.bone("skirtB", "all", v(0, 16, -1.6));
      for (int i = 0; i < 5; i++) {
         double x = -3.6 + i * 1.8, low = 4.8 + 1.6 * hash(i, kind, 44);
         s.bar(v(x * .9, 17.6, -2.4), v(x * 1.22, low, -3.4 - .4 * (i & 1)), v(1, 0, 0), 2.1, .7, coat);
      }
      // the head: calm, its eyes shut, its jaw tied up with a strip of sheet
      s.bone("head", "body", v(0, 26.6, -.2));
      s.limb(v(0, 25.4, -.3), v(0, 28.6, .1), 2.1, SKIN);
      s.box(-2.35, 28.3, -2.5, 2.35, 33.4, 2.3, SKIN);
      s.box(-1.9, 27.3, -.6, 1.9, 29.2, 2.45, SKIN);
      s.bar(v(0, 27.2, 1.4), v(0, 28.4, 2.8), v(1, 0, 0), 1.7, .9, SKIN);
      s.bar(v(-2.1, 31.6, 2.35), v(2.1, 31.6, 2.35), v(0, 1, 0), .6, .5, SKIN);
      s.bar(v(0, 31.6, 2.3), v(0, 29.8, 3.35), v(1, 0, 0), .7, .8, SKIN);
      s.box(-.55, 29.5, 2.3, .55, 30, 3.2, SKIN);
      s.bar(v(-.85, 28.85, 2.55), v(.85, 28.8, 2.55), v(0, 1, 0), .22, .2, HOOD);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 1.15 - .75, 30.4, 2.05, side * 1.15 + .75, 31.35, 2.38, GREYSKIN);
         s.bar(v(side * .5, 30.62, 2.45), v(side * 1.85, 30.5, 2.35), v(0, 1, 0), .2, .18, HOOD);
         s.bar(v(side * 2.3, 30.4, 1.2), v(side * 1.8, 28.8, 2), v(0, 0, 1), 1, .5, GREYSKIN);
         s.box(side * 2.45 - .3, 29.8, -.7, side * 2.45 + .3, 31.3, .5, SKIN);
         s.bar(v(side * 2.62, 27.6, .5), v(side * 2.6, 33.4, -.3), v(0, 0, 1), 1.5, .35, BANDAGE);
      }
      s.bar(v(-2.6, 27.3, .7), v(2.6, 27.3, .7), v(0, 0, 1), 1.6, .5, BANDAGE);
      s.bar(v(-2.7, 33.6, -.3), v(2.7, 33.6, -.3), v(0, 0, 1), 1.55, .5, BANDAGE);
      s.bar(v(0, 33.7, -.3), v(-1.5, 35, .2), v(0, 0, 1), .8, .4, BANDAGE);
      s.bar(v(0, 33.7, -.3), v(1.6, 34.8, -.7), v(0, 0, 1), .8, .38, BANDAGE);
      s.box(-2.5, 31.2, -2.75, 2.5, 33.3, -.9, hair);
      s.box(-2.2, 33, -2.3, 2.2, 33.75, 1.6, hair);
      for (int i = 0; i < 7; i++) {
         double x = -2.2 + i * .73, l = kind == 2 ? 7 : kind == 4 ? 5 : 1.8;
         s.bar(v(x, 32.4, -2.6), v(x * 1.15, 31 - l + hash(i, kind, 45), -3 - (kind == 2 ? .5 : 0)), v(1, 0, 0), .8, .45, hair);
      }
      if (kind == 1) {
         s.disc(v(0, 34, -.4), v(0, 1, -.06), 3.9, .45, 10, INK);
         s.disc(v(0, 35.2, -.4), v(0, 1, -.06), 2.7, 2.2, 9, INK);
         s.disc(v(0, 36.5, -.5), v(0, 1, -.06), 2, .7, 8, INK);
         s.disc(v(0, 34.6, -.4), v(0, 1, -.06), 2.82, .7, 9, GARTER);
      } else if (kind == 3) {
         s.disc(v(0, 34.2, -.6), v(0, 1, .12), 3, 1.5, 9, BROWN);
         s.bar(v(0, 33.7, 1.6), v(0, 33.3, 4), v(1, 0, 0), 4.2, .4, BROWN);
         s.disc(v(0, 35.2, -.7), v(0, 1, .12), .4, .4, 4, BROWN);
      }
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "R" : "L";
         double[] sh = v(side * 5, 25.2, -.3), el = v(side * 6.2, 18.4, -.8), wr = v(side * 6, 11.4, .4), hd = v(side * 5.8, 9.4, .8);
         s.bone("arm" + q, "body", sh);
         s.limb(v(side * 4.6, 25.7, -.3), el, 3, coat);
         s.limb(mix(sh, el, .1), mix(sh, el, .5), 3.4, coat);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(v(side * 6.2, 19.2, -.9), mix(el, wr, .8), 2.6, coat);
         s.limb(mix(el, wr, .68), mix(el, wr, .84), 3, coat);
         s.limb(mix(el, wr, .8), mix(el, wr, .96), 2, GOWN);
         s.limb(mix(el, wr, .9), wr, 1.35, SKIN);
         s.bone("hand" + q, "fore" + q, wr);
         s.bar(wr, hd, v(0, 0, 1), 2, 1, SKIN);
         for (int i = 0; i < 4; i++) {
            double z = .8 + (i - 1.5) * .56, long_ = 2.7 - Math.abs(i - 1.4) * .35;
            double[] k = v(side * 5.7, 9.5 - long_ * .55, z + .1), e = v(side * 5.35, 9.5 - long_, z + .15);
            s.limb(v(side * 5.8, 9.6, z), k, .5, SKIN);
            s.limb(k, e, .4, SKIN);
         }
         s.limb(v(side * 5.6, 10.8, 1.4), v(side * 5, 9, 2.3), .5, SKIN);
      }
      // the ticket stands up out of the fingers
      s.bone("ticket", "handR", v(-5.6, 8.4, .8));
      s.bar(v(-5.35, 9.2, .8), v(-5.2, 4.2, .9), v(0, 0, 1), 3, .16, PAPER);
      s.bar(v(-5.42, 7.4, .85), v(-5.38, 6.6, .85), v(0, 0, 1), 2.1, .14, INK);
      s.bar(v(-5.3, 5.6, .85), v(-5.29, 5.3, .85), v(0, 0, 1), 2.1, .12, INK);
      // under the seat: placed for a sitter whose bench is behind it
      s.bone("tagS", "root", v(-2.6, 3.6, -15.6));
      s.bar(v(-2.4, 2.4, -12), v(-2.6, 5.6, -15.4), v(1, 0, 0), .16, .16, OLDPAPER);
      s.at(-2.6 / 16, 5.6 / 16, -15.6 / 16, 0, 16);
      tag(s, 0, 0, 0, .72, BRIGHT);
      s.at(0, 0, 0, 0, 1);
      s.bone("glint", "root", v(-2.6, 3.4, -16.4));
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 * i, r = i % 2 == 0 ? 1.7 : .8;
         s.bar(v(-2.6 - Math.cos(a) * r, 3.4 - Math.sin(a) * r, -16.4), v(-2.6 + Math.cos(a) * r, 3.4 + Math.sin(a) * r, -16.4), v(-Math.sin(a), Math.cos(a), 0), .3 - .02 * i, .1 + .02 * i, GLINT);
      }
   }

   /** A tag lying flat on the floor, its hole towards the toe. In sixteenths. */
   private static void flat(SculptProps s, double x, double y, double z, Mat m) {
      s.box(x - 1.3, y - .16, z + 1.1, x + 1.3, y + .16, z + 4.4, m);
      s.box(x - .8, y - .15, z, x + .8, y + .15, z + 1.2, m);
      s.bar(v(x - 1.05, y, z + 1.2), v(x - .6, y, z + .1), v(1, 0, 0), .55, .29, m);
      s.bar(v(x + 1.05, y, z + 1.2), v(x + .6, y, z + .1), v(1, 0, 0), .55, .29, m);
      s.box(x - .25, y - .19, z + .4, x + .25, y + .19, z + .9, SHADE);
      s.box(x - .9, y - .2, z + 2.2, x + .9, y + .2, z + 2.7, SHADE);
      s.box(x - .9, y - .19, z + 3.5, x + .9, y + .19, z + 3.7, SHADE);
   }

   // ---------------------------------------------------------------- the Clerk

   /** 42 high, narrow and stooped: a waistcoat, sleeves inked to the elbow, a lit grille for a face, a stamp for a hand. */
   private static void clerk(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 20, 0));
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "R" : "L";
         double x = side * 1.7;
         s.bone("leg" + q, "all", v(x, 20, 0));
         s.limb(v(x, 20.6, 0), v(x * 1.2, 11, .8), 2.3, CHARCOAL);
         s.bone("shin" + q, "leg" + q, v(x * 1.2, 11, .8));
         s.limb(v(x * 1.2, 11.6, .8), v(x * 1.25, 1.6, -.3), 1.8, CHARCOAL);
         s.limb(v(x * 1.25, 3.8, 0), v(x * 1.25, 1, -.2), 2.3, SHIRT);
         s.bar(v(x * 1.25, .7, -1.6), v(x * 1.4, .55, 3.4), v(1, 0, 0), 1.9, 1.2, INK);
         for (int i = 0; i < 3; i++) {
            s.disc(v(x * 1.25 + side * 1.2, 1.4 + i * .9, 0), v(1, 0, 0), .2, .2, 3, OLDBRASS);
         }
      }
      s.bone("body", "all", v(0, 20, 0));
      s.bar(v(0, 19.4, 0), v(0, 27, .9), v(1, 0, 0), 5.4, 3.2, INK);
      s.bar(v(0, 26, .8), v(0, 32.6, 2.8), v(1, 0, 0), 6.4, 3.8, INK);
      s.bar(v(0, 21, 1.9), v(0, 31.6, 4.7), v(1, 0, 0), 2, .5, SHIRT);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 1.9, 18.8, 2), v(side * 1.7, 31.4, 5), v(1, 0, 0), 2.3, .5, CHARCOAL);
         s.bar(v(side * 1.2, 18.9, 2.2), v(side * 2.3, 17.2, 2.4), v(0, 1, 0), 1.4, .5, CHARCOAL);
         s.bar(v(side * .8, 33.4, 3.6), v(side * 4.6, 32, 2.6), v(0, 0, 1), 3.4, 1.7, SHIRT);
         // coat tails, long and split
         for (int i = 0; i < 2; i++) {
            s.bar(v(side * (1.2 + i * 1.5), 22, -1.4 + i * .5), v(side * (1.6 + i * 1.9), 7.6 + 2 * i + hash(i, side, 51), -3.6 + i), v(1, 0, 0), 2, .6, INK);
         }
      }
      for (int i = 0; i < 5; i++) {
         s.disc(v(.9, 21 + i * 2, 2.6 + i * .52), v(0, -.25, 1), .32, .3, 4, BRASS);
      }
      s.tube(v(-2.8, 24.4, 3.4), v(.9, 25, 3.7), .8, .25, GOLD);
      s.disc(v(-2.8, 23.8, 3.5), v(0, -.2, 1), .8, .4, 6, GOLD);
      // the collar and a neck too long for it
      s.ring(v(0, 34.1, 4), v(0, 1, .4), 1.8, .5, 1.4, 9, SHIRT, 0);
      s.bar(v(-1.2, 33.4, 5.6), v(1.2, 33.4, 5.6), v(0, 1, 0), 1, .6, GARTER);
      s.bone("head", "body", v(0, 34, 3.8));
      s.limb(v(0, 33.4, 3.4), v(0, 37.4, 6.2), 1.5, SKIN);
      s.limb(v(0, 35, 3.9), v(0, 36, 4.7), 1.9, SKIN);
      // the grille: a frame with a rounded top, five bars, a sill with a dish, light behind
      s.box(-2.9, 35.6, 4.6, 2.9, 41, 7, HOOD);
      s.disc(v(0, 41, 5.8), v(0, 0, 1), 2.9, 2.3, 9, HOOD);
      s.bar(v(-2.4, 40.6, 4.3), v(-2, 36, 3.6), v(0, 0, 1), 2, 1, DARKHAIR);
      s.bar(v(2.4, 40.6, 4.3), v(2, 36, 3.6), v(0, 0, 1), 2, 1, DARKHAIR);
      s.bar(v(0, 43.2, 5), v(0, 36.4, 3.9), v(1, 0, 0), 5, 1.3, DARKHAIR);
      s.box(-3.4, 35.2, 6.2, -2.5, 41, 8.3, BRASS);
      s.box(2.5, 35.2, 6.2, 3.4, 41, 8.3, BRASS);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * i / 7, b = Math.PI * (i + 1.08) / 7;
         s.bar(v(Math.cos(a) * 2.95, 41 + Math.sin(a) * 2.95, 7.25), v(Math.cos(b) * 2.95, 41 + Math.sin(b) * 2.95, 7.25), v(0, 0, 1), 2.1, .85, BRASS);
      }
      for (int i = 0; i < 5; i++) {
         double x = -1.9 + i * .95, top = 41 + Math.sqrt(7 - x * x);
         s.limb(v(x, 35.8, 7.9), v(x, top, 7.9), .42, HOOD);
      }
      s.bar(v(-2.6, 38.6, 8), v(2.6, 38.6, 8), v(0, 1, 0), .5, .5, OLDBRASS);
      s.box(-3.7, 34.4, 6, 3.7, 35.4, 9.5, SPRUCE);
      s.box(-3.8, 34.9, 9.3, 3.8, 35.5, 9.8, BRASS);
      s.disc(v(0, 35.6, 8.6), v(0, 1, 0), .9, .3, 6, OLDBRASS);
      s.disc(v(0, 44.4, 7.2), v(0, 0, 1), .7, .7, 6, GOLD);
      s.bone("lamp", "head", v(0, 38.6, 7));
      s.box(-2.3, 35.7, 7.02, 2.3, 41, 7.2, AMBER);
      s.disc(v(0, 41, 7.08), v(0, 0, 1), 2.25, .2, 7, AMBER);
      // the ledger, open, on two chains
      s.bone("ledger", "body", v(0, 32.6, 4.6));
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 9; i++) {
            double[] a = mix(v(side * 1.6, 33.2, 4.4), v(side * 4.6, 24.6, 9.8), i / 9.0), b = mix(v(side * 1.6, 33.2, 4.4), v(side * 4.6, 24.6, 9.8), (i + .8) / 9);
            s.bar(a, b, i % 2 == 0 ? v(1, 0, 0) : v(0, 0, 1), .6, .22, OLDBRASS);
         }
         s.bar(v(side * .2, 24, 8.6), v(side * 5.2, 24.9, 8.6), v(0, 0, 1), 7, .5, LEATHER);
         s.bar(v(side * .3, 24.7, 8.6), v(side * 4.9, 25.4, 8.6), v(0, 0, 1), 6.4, .9, PAPER);
         s.bar(v(side * .3, 25.15, 8.7), v(side * 4.7, 25.95, 8.6), v(0, 0, 1), 6.1, .16, OLDPAPER);
         for (int i = 0; i < 5; i++) {
            s.bar(v(side * .9, 25.42, 6.4 + i * 1.05), v(side * (3 + 1.2 * hash(i, side, 52)), 25.8, 6.4 + i * 1.05), v(0, 0, 1), .24, .1, INK);
         }
         s.limb(v(side * 5, 24.6, 4.8), v(side * 4.6, 25, 9.8), .4, OLDBRASS);
      }
      s.bone("page", "ledger", v(0, 25.2, 8.6));
      s.bar(v(0, 25.4, 8.6), v(4.6, 26.3, 8.6), v(0, 0, 1), 6, .12, PAPER);
      // the left arm: a pen hand, long as a spider's
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "R" : "L";
         double[] sh = v(side * 4.4, 32, 2.6), el = v(side * 6.6, 23.6, .6), wr = v(side * 6.2, 17, 5.4);
         s.bone("arm" + q, "body", sh);
         s.limb(sh, el, 2.3, SHIRT);
         s.limb(mix(sh, el, .2), mix(sh, el, .75), 2.8, SHIRT);
         s.limb(mix(sh, el, .56), mix(sh, el, .68), 3, GARTER);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, mix(el, wr, .5), 2.2, SHIRT);
         // ink to the elbow, its edge uneven
         s.limb(mix(el, wr, .3), wr, 1.9, INK);
         s.bar(mix(el, wr, .16), mix(el, wr, .42), v(1, 0, 0), 1, 2.25, INK);
         s.bone("hand" + q, "fore" + q, wr);
         if (side > 0) {
            s.limb(wr, v(6, 15.4, 6.6), 1.7, INK);
            for (int i = 0; i < 4; i++) {
               double x = 5.2 + i * .6;
               s.limb(v(x, 15.6, 6.8), v(x - .1, 13.4, 8.4 - .2 * i), .5, INK);
               s.limb(v(x - .1, 13.4, 8.4 - .2 * i), v(x - .3, 11.2, 8.2 - .2 * i), .38, INK);
            }
            s.limb(v(5, 16, 6.2), v(4.2, 14, 8), .5, INK);
         } else {
            // it has grown round the stamp's knob
            s.limb(wr, v(-6.1, 15.4, 6.6), 2, INK);
            s.disc(v(-6.1, 14.6, 7), v(0, 1, -.5), 1.5, 1.6, 7, SPRUCE);
            for (int i = 0; i < 5; i++) {
               double a = Math.PI * 2 * i / 5;
               s.limb(v(-6.1 + Math.cos(a) * 1.2, 15.6, 6.7 + Math.sin(a) * 1.2), v(-6.1 + Math.cos(a) * 1.75, 13.8, 7.3 + Math.sin(a) * 1.7), .55, INK);
            }
            s.disc(v(-6.1, 13, 7.8), v(0, 1, -.5), .9, 2.2, 6, OLDBRASS);
            s.bar(v(-6.1, 12.2, 8.2), v(-6.1, 9.2, 9.7), v(1, 0, 0), 5.8, 4.4, BRASS);
            s.bar(v(-6.1, 11.5, 8.55), v(-6.1, 11, 8.8), v(1, 0, 0), 6.2, 4.8, GOLD);
            s.bar(v(-6.1, 9.4, 9.6), v(-6.1, 8.3, 10.15), v(1, 0, 0), 5.4, 4, RUBBER);
            for (int i = 0; i < 4; i++) {
               s.disc(v(-9.2, 10.2, 7.9 + i * .9), v(1, 0, 0), .5, .8, 5, STEEL);
            }
         }
      }
      // what he falls into
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * hash(i, 1, 55), r = 1 + 3.5 * hash(i, 2, 55), y = Floor01Mobs.leaf(i);
         s.bone("leaf" + i, "root", v(Math.cos(a) * r, y, Math.sin(a) * r + 2));
         s.bar(v(Math.cos(a) * r - 1.7, y, Math.sin(a) * r + 2), v(Math.cos(a) * r + 1.7, y + .4, Math.sin(a) * r + 2), v(0, 0, 1), 4.4, .12, i % 3 == 0 ? OLDPAPER : PAPER);
         s.bar(v(Math.cos(a) * r - 1.1, y + .15, Math.sin(a) * r + 1.6), v(Math.cos(a) * r + 1.1, y + .42, Math.sin(a) * r + 1.6), v(0, 0, 1), .4, .1, INK);
      }
   }

   // ---------------------------------------------------------------- the Porter

   /** 51 high, all shoulder: an apron, four belts, a cap buttoned down over everything above the neck. */
   private static void porter(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 21, 0));
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "R" : "L";
         double x = side * 4;
         s.bone("leg" + q, "all", v(x, 21, 0));
         s.limb(v(x, 22, 0), v(x * 1.12, 11, .6), 6, CANVAS);
         s.bone("shin" + q, "leg" + q, v(x * 1.12, 11.4, .6));
         s.limb(v(x * 1.12, 12, .6), v(x * 1.15, 4, -.3), 5, CANVAS);
         s.limb(v(x * 1.15, 8.4, 0), v(x * 1.15, 1.4, -.4), 5.4, LEATHER);
         s.bar(v(x * 1.15, 1.4, -3), v(x * 1.25, 1.3, 5.6), v(1, 0, 0), 5.2, 2.6, LEATHER);
         s.bar(v(x * 1.15, .4, -3.2), v(x * 1.25, .4, 6), v(1, 0, 0), 5.7, .8, HOOD);
         s.bar(v(x * 1.2, 2.6, 2), v(x * 1.25, 2.2, 5.4), v(1, 0, 0), 4.4, 1.6, LEATHER);
         for (int i = 0; i < 2; i++) {
            s.bar(v(x * 1.15 - 2.9, 5 + i * 2.4, -.2), v(x * 1.15 + 2.9, 5.2 + i * 2.4, -.2), v(0, 1, 0), .8, 5.9, HOOD);
            s.box(x * 1.15 + side * 2.7 - .5, 4.6 + i * 2.4, .4, x * 1.15 + side * 2.7 + .5, 5.8 + i * 2.4, 1.6, OLDBRASS);
         }
      }
      s.bone("body", "all", v(0, 21, 0));
      s.bar(v(0, 20, 0), v(0, 29, .4), v(1, 0, 0), 14.4, 9.2, CANVAS);
      s.bar(v(0, 28, .3), v(0, 38, 1), v(1, 0, 0), 18.2, 11, CANVAS);
      s.bar(v(0, 35, -1.6), v(0, 42, 1.4), v(1, 0, 0), 17.4, 9, CANVAS);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 2, 42.4, .8), v(side * 11.4, 38.6, .6), v(0, 0, 1), 8.6, 5, CANVAS);
         s.bar(v(side * 7.4, 41.4, 2.2), v(side * 11.6, 38, 2), v(0, 0, 1), 4.4, 1.2, LEATHER);
         s.bar(v(side * 7.4, 20.5, .4), v(side * 8.6, 33, .8), v(0, 0, 1), 7, 1.6, CANVAS);
      }
      s.bar(v(-6, 41.6, -4), v(6, 41.6, -4), v(0, 1, 0), 3, 2.4, CANVAS);
      // the apron: bib, then a skirt of it to the shins
      s.bar(v(0, 38, 6.9), v(0, 21.4, 5.9), v(1, 0, 0), 12, 1.1, APRONHIDE);
      s.bar(v(-4.6, 38, 6.8), v(-3, 43.4, 2), v(1, 0, 0), 1.8, .8, LEATHER);
      s.bar(v(4.6, 38, 6.8), v(3, 43.4, 2), v(1, 0, 0), 1.8, .8, LEATHER);
      s.box(-8, 20.4, -5.2, 8, 22.8, 6.8, LEATHER);
      s.box(-2, 20, 6.6, 2, 23.2, 7.6, OLDBRASS);
      // four restraint belts across the chest, buckles out of line, their ends hanging
      for (int i = 0; i < 4; i++) {
         double a = 25.6 + i * 3.5, tilt = (i % 2 == 0 ? 1 : -1) * (1 + .3 * i), w = 8.2 + i * .35;
         s.bar(v(-w, a - tilt, 7.9 + .12 * i), v(w, a + tilt, 7.9 + .12 * i), v(0, 1, 0), 1.7, .6, LEATHER);
         s.bar(v(-w, a - tilt, -4.9 - .3 * i), v(w, a + tilt, -4.9 - .3 * i), v(0, 1, 0), 1.7, .7, LEATHER);
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * (w + .1), a + side * tilt, 7.8), v(side * (w + .1), a + side * tilt, -5), v(0, 1, 0), 1.7, .6, LEATHER);
         }
         double bx = i == 0 ? -3.2 : i == 1 ? 2.6 : i == 2 ? -.9 : 3.6;
         s.ring(v(bx, a + tilt * bx / w, 8.6 + .1 * i), v(0, 0, 1), 1.3, .45, .5, 4, OLDBRASS, 0);
         s.limb(v(bx - 1, a, 8.7), v(bx + 1.1, a + .2, 8.8), .3, IRON);
         s.bar(v(bx + 1.4, a + tilt * bx / w, 8.6), v(bx + 2.2, a - 3.4 - i * .5, 9.2), v(1, 0, 0), 1.3, .4, LEATHER);
      }
      s.bone("apron", "all", v(0, 22, 6));
      for (int i = 0; i < 5; i++) {
         double x = -6 + i * 3;
         s.bar(v(x * .95, 22.4, 6.6 - .1 * Math.abs(i - 2)), v(x * 1.15, 5.4 + 1.4 * hash(i, 1, 61), 7.4 + .5 * (i & 1) - .5 * Math.abs(i - 2)), v(1, 0, 0), 3.5, .9, APRONHIDE);
      }
      s.box(-3.6, 15.6, 7.4, 3.6, 19.4, 8.3, LEATHER);
      // the head: the cap has been pulled down to the chin and buttoned there
      s.bone("head", "body", v(0, 42, 1.4));
      s.limb(v(0, 41, 1), v(0, 44, 2), 5.6, CAPCLOTH);
      s.box(-3.6, 42.6, -1.4, 3.6, 49, 5.4, CAPCLOTH);
      s.bar(v(0, 42.8, 5), v(0, 48, 5.6), v(1, 0, 0), 5.8, 1.6, CAPCLOTH);
      s.bar(v(0, 47, 5.7), v(0, 45, 7), v(1, 0, 0), 1.5, 1.1, CAPCLOTH);
      for (int side = -1; side <= 1; side += 2) {
         // hollows where the cloth has sunk in over the eyes
         s.bar(v(side * .7, 47.4, 6.5), v(side * 2.7, 47, 6.1), v(0, 1, 0), 1, .3, HOOD);
         s.bar(v(side * 3.5, 48.6, 4.4), v(side * 3.2, 43, 4.6), v(0, 0, 1), 1.8, .8, CAPCLOTH);
         s.bar(v(side * 1.8, 44.8, 6.4), v(side * 2.8, 43, 5.6), v(1, 0, 0), .4, .4, HOOD);
      }
      s.disc(v(0, 49.2, 1.6), v(0, 1, .12), 4.8, 1.6, 10, CAPCLOTH);
      s.disc(v(0, 50.2, 1.2), v(0, 1, .1), 5.2, 1.1, 10, CAPCLOTH);
      s.disc(v(0, 50.9, 1.1), v(0, 1, .1), .7, .6, 5, OLDBRASS);
      s.bar(v(0, 48.6, 5.4), v(0, 47.6, 9), v(1, 0, 0), 6.4, .6, HOOD);
      s.bar(v(-3, 43.4, 6), v(3, 43.4, 6), v(0, 1, 0), 1.6, .9, HOOD);
      for (int i = 0; i < 3; i++) {
         s.disc(v(-1.8 + i * 1.8, 43.4, 6.6), v(0, 0, 1), .6, .4, 5, BRASS);
      }
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "R" : "L";
         double[] sh = v(side * 10.6, 38.4, .6), el = v(side * 13, 27.4, -.6), wr = v(side * 11.4, 18.4, 3.4);
         s.bone("arm" + q, "body", sh);
         s.limb(sh, el, 5.6, CANVAS);
         s.limb(mix(sh, el, .05), mix(sh, el, .5), 6.4, CANVAS);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(mix(sh, el, .95), mix(el, wr, .5), 5.4, CANVAS);
         s.limb(mix(el, wr, .36), mix(el, wr, .56), 6, CANVAS);
         s.limb(mix(el, wr, .5), wr, 3.8, SKIN);
         s.limb(mix(el, wr, .82), mix(el, wr, .95), 4.4, LEATHER);
         s.bone("hand" + q, "fore" + q, wr);
         double[] k = v(side * 11, 15.6, 4.8);
         s.limb(wr, k, 3.7, SKIN);
         for (int i = 0; i < 4; i++) {
            double x = side * 11 + (i - 1.5) * 1.05;
            s.limb(v(x, 15.6, 5.2), v(x, 13.6, 7), 1, SKIN);
            s.limb(v(x, 13.6, 7), v(x, 12.4, 5.6), .9, SKIN);
         }
         s.limb(v(side * 9.4, 16.6, 5), v(side * 8.6, 14.4, 6.6), 1.1, SKIN);
      }
      // the belt he fights with, link by link
      String last = "handR";
      for (int i = 0; i < 8; i++) {
         String one = "belt" + i;
         double y = 14 - i * 5;
         s.bone(one, last, v(-11, y, 5.6));
         s.bar(v(-11, y + .3, 5.6), v(-11, y - 5.1, 5.6), v(1, 0, 0), 1.9, .55, LEATHER);
         if (i % 2 == 1) {
            s.box(-12.1, y - 2.8, 5.2, -9.9, y - 2, 6, OLDBRASS);
         }
         if (i == 7) {
            s.ring(v(-11, y - 6.4, 5.6), v(0, 0, 1), 1.7, .55, .8, 4, STEEL, 0);
            s.limb(v(-11, y - 5, 5.6), v(-11, y - 7.8, 5.6), .45, STEEL);
         }
         last = one;
      }
      trolley(s, "root");
   }

   /** 2.8 blocks long, before whoever pushes it: iron, four wheels, a sheet strapped over something flat, a lantern. */
   private static void trolley(SculptProps s, String parent) {
      s.at(0, 0, 0, 0, 1);
      s.bone("trolley", parent, v(0, 0, 30));
      double back = 11, front = 53;
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 8, 14, back), v(side * 8, 14, front), v(0, 1, 0), 1.3, 1.3, IRON);
         s.bar(v(side * 7.4, 5.4, back + 4), v(side * 7.4, 5.4, front - 4), v(0, 1, 0), .9, .9, IRON);
         s.bar(v(side * 8, 14, back + 1), v(side * 8, 21.6, back - 1), v(0, 0, 1), 1.2, 1.2, IRON);
         for (int e = 0; e < 2; e++) {
            double z = e == 0 ? back + 5 : front - 5;
            s.limb(v(side * 7.6, 3, z), v(side * 8, 14, z), 1.2, IRON);
            s.bar(v(side * 7.5, 5, z + (e == 0 ? .5 : -.5)), v(side * 7.9, 13.6, z + (e == 0 ? 9 : -9)), v(1, 0, 0), .7, .7, OLDBRASS);
         }
         for (int i = 0; i < 6; i++) {
            double z = back + 7 + i * 5.6;
            s.bar(v(side * 8, 14, z), v(side * 8.4, 17.4, z), v(0, 0, 1), .6, .5, IRON);
         }
         s.bar(v(side * 8.4, 17.5, back + 6), v(side * 8.4, 17.5, front - 11), v(0, 1, 0), .8, .8, STEEL);
      }
      s.bar(v(-8.4, 21.8, back - 1), v(8.4, 21.8, back - 1), v(0, 1, 0), 1.4, 1.4, SPRUCE);
      s.bar(v(-8, 14, front), v(8, 14, front), v(0, 1, 0), 1.5, 1.5, IRON);
      s.bar(v(-8, 5.4, back + 5), v(8, 5.4, back + 5), v(0, 1, 0), .8, .8, IRON);
      s.bar(v(-8, 5.4, front - 5), v(8, 5.4, front - 5), v(0, 1, 0), .8, .8, IRON);
      // a bumper that has met many doors
      s.bar(v(-9, 11, front + 1.4), v(9, 11.3, front + 1.7), v(0, 1, 0), 3, 1.1, LEATHER);
      s.bar(v(-9.3, 11, front + .7), v(9.3, 11, front + .7), v(0, 1, 0), 1.6, .8, IRON);
      s.box(-7.6, 14.2, back + 1, 7.6, 16, front - 1, LEATHER);
      // under the sheet: long, narrow, and flatter than it should be
      s.bar(v(0, 17, back + 4), v(0, 17.3, front - 5), v(1, 0, 0), 11.4, 2.2, SHEET);
      s.bar(v(0, 18.3, back + 16), v(0, 18.5, front - 14), v(1, 0, 0), 8.4, 1.6, SHEET);
      s.bar(v(0, 18.4, front - 11), v(0, 18.6, front - 6), v(1, 0, 0), 5, 2.6, SHEET);
      s.bar(v(-1.6, 18, back + 4), v(-1.6, 19, back + 6), v(1, 0, 0), 2, 2.2, SHEET);
      s.bar(v(1.6, 18, back + 4), v(1.6, 19.2, back + 6), v(1, 0, 0), 2, 2.2, SHEET);
      for (int i = 0; i < 8; i++) {
         for (int side = -1; side <= 1; side += 2) {
            double z = back + 6 + i * 4.4, low = 8 + 4 * hash(i, side, 71);
            s.bar(v(side * 5.4, 17.4, z), v(side * 8.7, 15.6, z), v(0, 0, 1), 4.5, .5, SHEET);
            s.bar(v(side * 8.8, 16, z), v(side * (9.1 + .5 * (i & 1)), low, z + .4), v(0, 0, 1), 4.5, .45, SHEET);
         }
      }
      for (double z : new double[] {back + 12, back + 24, front - 12.5}) {
         s.bar(v(-8.9, 17.2, z), v(0, 20, z), v(0, 0, 1), 1.8, .5, LEATHER);
         s.bar(v(0, 20, z), v(8.9, 17.2, z), v(0, 0, 1), 1.8, .5, LEATHER);
         s.box(2, 18.9, z - 1.3, 4.4, 20.2, z + 1.3, STEEL);
      }
      // a foot has slipped out at the near end, with its tag
      s.bar(v(3.6, 17.2, back + 5), v(3.9, 18.6, back + 1.4), v(1, 0, 0), 1.8, 1.4, SKIN);
      s.bar(v(3.8, 18, back + 1.6), v(4, 15.8, back + .2), v(1, 0, 0), .2, .2, OLDPAPER);
      s.bar(v(4, 16, back + .2), v(4.1, 12.8, back - .1), v(1, 0, 0), 2.1, .3, GREENED);
      for (int i = 0; i < 4; i++) {
         double x = i % 2 == 0 ? -7.6 : 7.6, z = i < 2 ? back + 5 : front - 5;
         s.bone("wheel" + i, "trolley", v(x, 3, z));
         s.ring(v(x, 3, z), v(1, 0, 0), 2.6, .9, 1.2, 12, HOOD, 0);
         s.disc(v(x, 3, z), v(1, 0, 0), .9, 1.6, 5, BRASS);
         for (int k = 0; k < 3; k++) {
            double a = Math.PI * k / 3;
            s.limb(v(x, 3 + Math.cos(a) * 2.4, z + Math.sin(a) * 2.4), v(x, 3 - Math.cos(a) * 2.4, z - Math.sin(a) * 2.4), .45, STEEL);
         }
      }
      s.bone("trolley", "", null);
      s.bar(v(-5, 14, front), v(-5, 25, front + 1), v(1, 0, 0), .9, .9, IRON);
      s.bar(v(-5, 25, front + 1), v(-5, 25.4, front + 6), v(1, 0, 0), .9, .9, IRON);
      s.bone("lantern", "trolley", v(-5, 25, front + 5.5));
      s.ring(v(-5, 24, front + 5.5), v(1, 0, 0), .8, .3, .3, 7, OLDBRASS, 0);
      s.disc(v(-5, 22.8, front + 5.5), v(0, 1, 0), 1.6, .8, 7, OLDBRASS);
      s.disc(v(-5, 22.1, front + 5.5), v(0, 1, 0), 2.4, .7, 8, BRASS);
      s.disc(v(-5, 19.6, front + 5.5), v(0, 1, 0), 1.7, 4.2, 7, AMBER);
      s.disc(v(-5, 17.2, front + 5.5), v(0, 1, 0), 2.4, .8, 8, BRASS);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + Math.PI / 2 * i;
         s.limb(v(-5 + Math.cos(a) * 2, 17.2, front + 5.5 + Math.sin(a) * 2), v(-5 + Math.cos(a) * 2, 22, front + 5.5 + Math.sin(a) * 2), .35, BRASS);
      }
   }

   // ---------------------------------------------------------------- signs and weapons

   /** Chevrons on the floor, one bone a block: as many are shown as the run is long. */
   private static void lane(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 42; i++) {
         s.bone("step" + i, "root", v(0, 0, i + .5));
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * 1.4, .035, i + .02), v(side * 1.4, .035, i + .98), v(1, 0, 0), .12, .03, WARN);
            if (i % 2 == 0) {
               s.bar(v(side * 1.15, .03, i + .1), v(side * .02, .03, i + 1.1), v(1, 0, 0), .3, .02, WARNDIM);
               s.bar(v(side * 1.15, .034, i + .3), v(side * .02, .034, i + 1.3), v(1, 0, 0), .08, .024, WARN);
            }
         }
      }
      s.bone("end", "root", v(0, 0, 0));
      s.box(-1.45, .02, -.12, 1.45, .05, .06, WARN);
   }

   /** The square it will land on, and the stamp itself, three blocks wide. */
   private static void stamp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("square", "root", v(0, 0, 0));
      for (int k = 0; k < 4; k++) {
         double c = Math.cos(Math.PI / 2 * k), q = Math.sin(Math.PI / 2 * k);
         double[] a = v(c * 1.5 - q * 1.5, .035, q * 1.5 + c * 1.5), b = v(c * 1.5 + q * 1.5, .035, q * 1.5 - c * 1.5);
         s.bar(a, b, v(c, 0, q), .13, .03, RED2);
         s.bar(mix(a, b, .06), mix(a, b, .94), v(c, 0, q), .5, .012, RED2DIM);
         s.box(a[0] - .16, .01, a[2] - .16, a[0] + .16, .07, a[2] + .16, GOLD);
      }
      s.bone("fill", "root", v(0, 0, 0));
      for (int i = -4; i <= 4; i++) {
         double l = 1.4 - Math.abs(i) * .29 * .99, o = i * .29;
         s.bar(v(o - l, .024, o * -1 - l), v(o + l, .024, o * -1 + l), v(1, 0, -1), .1, .014, RED2DIM);
      }
      s.bone("stamp", "root", v(0, 0, 0));
      s.box(-1.42, 0, -1.42, 1.42, .3, 1.42, RUBBER);
      s.box(-1.5, .3, -1.5, 1.5, 1.15, 1.5, BRASS);
      s.box(-1.58, .5, -1.58, 1.58, .66, 1.58, GOLD);
      s.box(-1.3, 1.15, -1.3, 1.3, 1.35, 1.3, OLDBRASS);
      s.at(0, .9, 1.52, 0, 16);
      number(s, "48113", 0, 0, 0, .42, .07, FIGURE);
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 5; i++) {
         s.disc(v(1.62, .95, -.9 + i * .45), v(1, 0, 0), .2, .26, 7, STEEL);
      }
      s.disc(v(0, 1.6, 0), v(0, 1, 0), .8, .5, 9, OLDBRASS);
      s.disc(v(0, 2.6, 0), v(0, 1, 0), .38, 1.8, 8, SPRUCE);
      s.disc(v(0, 3.2, 0), v(0, 1, 0), .5, .16, 8, BRASS);
      s.disc(v(0, 3.7, 0), v(0, 1, 0), .62, .6, 9, SPRUCE);
      s.disc(v(0, 4.2, 0), v(0, 1, 0), .8, .6, 10, SPRUCE);
      s.disc(v(0, 4.62, 0), v(0, 1, 0), .56, .34, 9, SPRUCE);
      s.limb(v(0, 4.7, 0), v(0, 26, 0), .1, OLDBRASS);
      for (int i = 0; i < 26; i++) {
         s.disc(v(0, 5.2 + i * .8, 0), v(i % 2, 0, (i + 1) % 2), .2, .1, 4, OLDBRASS);
      }
   }

   private static void ink(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("ink", "root", v(0, 0, 0));
      for (int k = 0; k < 4; k++) {
         double c = Math.cos(Math.PI / 2 * k), q = Math.sin(Math.PI / 2 * k);
         for (int i = 0; i < 5; i++) {
            double t = -1.3 + i * .55, w = .2 + .2 * hash(i, k, 81);
            s.bar(v(c * 1.36 - q * t, .014 + .001 * i, q * 1.36 + c * t), v(c * 1.36 - q * (t + .58), .014 + .001 * i, q * 1.36 + c * (t + .58)), v(c, 0, q), w, .012, INK);
         }
      }
      // the number, as the floor will read it
      for (int i = 0; i < 5; i++) {
         inked(s, "48113".charAt(i) - '0', -.96 + i * .48, .56);
      }
      for (int i = 0; i < 26; i++) {
         double a = Math.PI * 2 * hash(i, 5, 82), r = .3 + 1.6 * hash(i, 6, 82), w = .08 + .2 * hash(i, 7, 82);
         s.disc(v(Math.cos(a) * r, .012 + .0008 * i, Math.sin(a) * r), v(0, 1, 0), w, .01, 4, INK);
      }
      s.box(-1.1, .012, -.72, 1.1, .024, -.58, INK);
      s.box(-1.1, .012, .6, 1.1, .024, .7, INK);
   }

   /** A figure lying on the floor, in plain strokes. */
   private static void inked(SculptProps s, int n, double x, double high) {
      double w = high * .3, h = high / 2, t = .09, y = .026;
      double[][] lines = switch (n) {
         case 1 -> new double[][] {{0, -1, 0, 1}, {-.7, -.5, 0, -1}, {-.8, 1, .8, 1}};
         case 3 -> new double[][] {{-1, -.9, .8, -1}, {.8, -1, .9, -.1}, {-.4, 0, .9, 0}, {.9, 0, .9, .9}, {.9, 1, -1, .9}};
         case 4 -> new double[][] {{.5, -1, .5, 1}, {.5, -1, -1, .35}, {-1, .4, 1, .4}};
         default -> new double[][] {{-.8, -1, .8, -1}, {-.8, -1, -.8, 0}, {.8, -1, .8, 0}, {-1, 0, 1, 0}, {-1, 0, -1, 1}, {1, 0, 1, 1}, {-1, 1, 1, 1}};
      };
      for (double[] l : lines) {
         double x0 = x + l[0] * w, z0 = l[1] * h, x1 = x + l[2] * w, z1 = l[3] * h;
         s.bar(v(x0, y, z0), v(x1, y, z1), v(-(z1 - z0), 0, x1 - x0), t, .012, INK);
      }
   }

   /** A form as long as a man, pressed on the floor; round it the ring it cuts in, and the blades of paper that stand up out of it. */
   private static void page(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double r = Floor01Mobs.PAGE_WIDE;
      s.bone("sheet", "root", v(0, .04, 0));
      s.bar(v(0, .05, -1.75), v(0, .05, 1.75), v(1, 0, 0), 2.5, .02, OLDPAPER);
      s.bar(v(0, .064, -1.68), v(0, .064, 1.68), v(1, 0, 0), 2.36, .012, PAPER);
      s.box(-1.0, .07, -1.5, 1.0, .08, -1.28, INK);
      for (int i = 0; i < 9; i++) {
         double z = -1.05 + i * .24;
         s.box(-1.0, .07, z, -.35 + 1.3 * hash(i, 1, 95), .078, z + .06, INK);
      }
      // the box to be signed, still empty, and the red stamp across it
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * .95 - .03, .07, 1.15, side * .95 + .03, .08, 1.55, GARTER);
         s.box(-.95, .07, 1.35 + side * .2 - .03, .95, .08, 1.35 + side * .2 + .03, GARTER);
      }
      s.bar(v(-.7, .085, .75), v(.75, .085, .25), v(.3, 0, 1), .34, .012, RED2DIM);
      s.bar(v(-.6, .094, .72), v(.65, .094, .28), v(.3, 0, 1), .12, .01, RED2);
      s.bone("ring", "root", v(0, 0, 0));
      int n = 28;
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + (i % 2 == 0 ? .96 : .7)) / n;
         s.bar(v(Math.cos(a) * r, .035, Math.sin(a) * r), v(Math.cos(b) * r, .035, Math.sin(b) * r), v(Math.cos(a), 0, Math.sin(a)), .13, .03, i % 2 == 0 ? RED2 : RED2DIM);
      }
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10 + .2, d = i % 2 == 0 ? r * .82 : r * .5, x = Math.cos(a) * d, z = Math.sin(a) * d;
         s.bone("blade" + i, "root", v(x, 0, z));
         s.bar(v(x - Math.sin(a) * .3, 0, z + Math.cos(a) * .3), v(x + Math.sin(a) * .05, .85 + .3 * hash(i, 2, 95), z - Math.cos(a) * .05), v(Math.cos(a), 0, Math.sin(a)), .03, .34, PAPER);
         s.bar(v(x - Math.sin(a) * .1, 0, z + Math.cos(a) * .1), v(x + Math.sin(a) * .08, .95 + .3 * hash(i, 2, 95), z - Math.cos(a) * .08), v(Math.cos(a), 0, Math.sin(a)), .035, .07, RED2DIM);
      }
   }

   private static void slips(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 3; i++) {
         s.bone("way" + i, "root", v(0, 1.5, 0));
         s.bone("slip" + i, "way" + i, v(0, 1.5, 0));
         s.bar(v(0, 1.5, -.42), v(0, 1.53, .1), v(1, 0, 0), .62, .025, PAPER);
         s.bar(v(0, 1.53, .08), v(0, 1.45, .46), v(1, 0, 0), .6, .024, PAPER);
         for (int k = 0; k < 3; k++) {
            s.bar(v(-.2, 1.545, -.28 + k * .16), v(.16 - .06 * k, 1.555, -.28 + k * .16), v(0, 0, 1), .05, .02, INK);
         }
         // torn along its hind edge
         for (int k = 0; k < 5; k++) {
            s.bar(v(-.25 + k * .125, 1.5, -.4), v(-.26 + k * .13, 1.49, -.5 - .1 * hash(k, i, 91)), v(1, 0, 0), .1, .02, PAPER);
         }
      }
   }
}
