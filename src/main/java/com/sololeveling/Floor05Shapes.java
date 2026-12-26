package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** All that is carved on floor 5: the tower's drawers and fittings, its dead, and the Mortician. Plain Java. */
final class Floor05Shapes {
   static final Mat PORCELAIN = Sculpt.mat(Sculpt.METAL, 0, .6, 0xe6e2d6, 0xdedace, 0xeeeade), ENAMEL = Sculpt.mat(Sculpt.METAL, 0, .4, 0xa9a79c, 0x9f9d93, 0xb2b0a4),
      ENAMEL2 = Sculpt.mat(Sculpt.METAL, 0, .4, 0x98978f, 0x8d8c85, 0xa3a298), PEWTER = Sculpt.mat(Sculpt.METAL, 0, .5, 0x6d7179, 0x62666e, 0x7a7e86),
      WAX = Sculpt.mat(Sculpt.CLOTH, 0, .15, 0x5f636d, 0x555963, 0x6b6f79), WAXDARK = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x3f434c, 0x383b44, 0x494d57),
      VEIL = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x868a94, 0x7b7f89, 0x9296a0), SHEET = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0xc4bda9, 0xb8b19d, 0xcfc8b4),
      SOILED = Sculpt.mat(Sculpt.STAINED, 0, .03, 0xb5ad98, 0xa79f8b, 0xc1b9a4), PALLID = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xaeb0a6, 0xa0a299, 0xbabcb2), BRUISE = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x74747a, 0x686870, 0x808086),
      INK = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x1a140c, 0x15100a), VOIDS = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x0b0c10, 0x0e0f14), CORPSE = Sculpt.mat(Sculpt.GLOW, 4, 0, 0x7ff0e0),
      GLOBE = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xd4fff8), ALARM = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xff9238);

   private Floor05Shapes() {
   }

   static void draw(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "tray" -> traybearer(s);
         case "drawn" -> drawn(s);
         case "vigil" -> vigil(s);
         case "loaded" -> loaded(s);
         case "unloaded" -> unloaded(s);
         case "cabinet" -> {
            s.at(0, 0, 0, 0, 1);
            cabinet(s, "root", v(0, 0, 0), 0, 0);
         }
         case "long" -> longDrawer(s);
         case "shove" -> shove(s);
         case "drop" -> drop(s);
         case "disc" -> disc(s);
         case "fallen" -> fallen(s);
         case "ladder" -> {
            s.at(0, 0, 0, 0, 16);
            s.bone("roll", "root", v(0, 0, 0));
            ladder(s);
         }
         case "lid" -> lid(s);
         default -> {
            // tag_<number>_<mark>
            String[] parts = name.split("_");
            if (parts.length == 3 && parts[0].equals("tag")) {
               s.at(0, 0, 0, 0, 1);
               s.bone("tag", "root", v(0, 16, 0));
               toeTag(s, v(0, 16, 0), 12, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            }
         }
      }
   }

   // ---------------------------------------------------------------- the toe tag

   /** Which strokes a digit has: top, upper left, upper right, middle, lower left, lower right, bottom. */
   private static final int[] STROKES = {0b1110111, 0b0010010, 0b1011101, 0b1011011, 0b0111010, 0b1101011, 0b1101111, 0b1010010, 0b1111111, 0b1111011};

   /** The brass toe tag of the hospital's dead, hanging from {@code top} and facing +z; {@code size} is its height in the shape's own units. */
   static void toeTag(SculptProps s, double[] top, double size, int number, int mark) {
      double w = size * .32, x = top[0], y = top[1], z = top[2], d = size * .045;
      // the plate, its two upper corners cut
      s.box(x - w, y - size, z - d, x + w, y - size * .2, z + d, Sculpt.BRASS);
      s.box(x - w * .62, y - size * .21, z - d * .96, x + w * .62, y, z + d * .96, Sculpt.BRASS);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(x + side * w * .52, y - size * .055, z), v(x + side * w * .84, y - size * .235, z), v(0, 0, 1), d * 1.9, size * .13, Sculpt.BRASS);
         s.box(x + side * w - size * .02, y - size * 1.01, z - d * 1.25, x + side * w + size * .02, y - size * .2, z + d * 1.25, Sculpt.GOLD);
         s.bar(v(x + side * w, y - size * .2, z), v(x + side * w * .6, y + size * .005, z), v(0, 0, 1), d * 2.5, size * .04, Sculpt.GOLD);
      }
      s.box(x - w * 1.02, y - size * 1.02, z - d * 1.3, x + w * 1.02, y - size * .98, z + d * 1.3, Sculpt.GOLD);
      s.box(x - w * .62, y - size * .02, z - d * 1.3, x + w * .62, y + size * .02, z + d * 1.3, Sculpt.GOLD);
      // the hole and its string
      s.disc(v(x, y - size * .13, z), v(0, 0, 1), size * .075, d * 2.7, 3, Sculpt.OLDBRASS);
      s.disc(v(x, y - size * .13, z), v(0, 0, 1), size * .045, d * 3, 3, INK);
      s.limb(v(x, y - size * .13, z + d * 1.6), v(x + size * .05, y + size * .16, z + d), size * .03, SHEET);
      s.limb(v(x, y - size * .13, z - d * 1.6), v(x + size * .05, y + size * .16, z + d), size * .03, SHEET);
      // five digits, always five
      double dw = w * 2 * .095, dh = size * .2, line = size * .024, by = y - size * .53;
      for (int i = 0; i < 5; i++) {
         int digit = number / (int)Math.pow(10, 4 - i) % 10, on = STROKES[digit];
         double cx = x + (i - 2) * w * .37, f = z + d;
         for (int k = 0; k < 7; k++) {
            if ((on & 1 << 6 - k) == 0) {
               continue;
            }
            boolean flat = k == 0 || k == 3 || k == 6;
            double px = flat ? cx : cx + (k == 1 || k == 4 ? -dw / 2 : dw / 2), py = by + (k == 0 ? dh / 2 : k == 3 ? 0 : k == 6 ? -dh / 2 : k < 3 ? dh / 4 : -dh / 4);
            double hx = flat ? dw / 2 : line / 2, hy = flat ? line / 2 : dh / 4 + line * .4;
            s.box(px - hx, py - hy, f - d * .2, px + hx, py + hy, f + d * (flat ? .16 : .2), INK);
         }
      }
      // where the body went, in one punched mark
      double my = y - size * .82, r = size * .1, f = z + d * 1.02;
      switch (mark) {
         case Floor05.PLANTED -> {
            s.limb(v(x, my - r, f), v(x, my + r * .4, f), line, INK);
            for (int side = -1; side <= 1; side += 2) {
               s.bar(v(x, my + r * .1, f), v(x + side * r, my + r * .9, f), v(1, 1, 0), line * 2.4, line * .7, INK);
            }
         }
         case Floor05.FROZEN -> {
            for (int i = 0; i < 3; i++) {
               double a = Math.PI * i / 3;
               s.limb(v(x - Math.sin(a) * r, my - Math.cos(a) * r, f), v(x + Math.sin(a) * r, my + Math.cos(a) * r, f), line * (1 + i * .02), INK);
            }
         }
         case Floor05.BURNED -> {
            s.bar(v(x - r * .55, my - r * .7, f), v(x + r * .05, my + r, f), v(1, 0, 0), line * 1.8, line * .7, INK);
            s.bar(v(x + r * .55, my - r * .7, f), v(x + r * .3, my + r * .4, f), v(1, 0, 0), line * 1.8, line * .72, INK);
            s.box(x - r * .75, my - r, f - line * .3, x + r * .75, my - r * .5, f + line * .34, INK);
         }
         default -> s.box(x - r * 1.3, my - line * .7, f - d * .2, x + r * 1.3, my + line * .7, f + d * .18, INK);
      }
   }

   /** A tag seen from too far to be read. */
   private static void smallTag(SculptProps s, double x, double y, double z, double size, double lean) {
      s.bar(v(x + lean * .4, y + size * .35, z), v(x, y, z), v(1, 0, 0), size * .06, size * .06, SHEET);
      s.bar(v(x, y, z), v(x - lean, y - size, z + size * .04), v(1, 0, 0), size * .6, size * .1, Sculpt.BRASS);
   }

   // ---------------------------------------------------------------- the tower

   private static void wallAt(SculptProps s, double t, double r, double y) {
      s.at(Floor05Tower.x(t, r), y, Floor05Tower.z(t, r), 180 - t, 16);
   }

   private static void hall(SculptProps s) {
      drawers(s);
      rails(s);
      lamp(s);
      litters(s);
      king(s);
      s.blocksAt(0, 0, 0, 0);
      s.bone("still", "root", v(0, 10, 0));
      s.bone("ladders", "root", v(0, 0, 0));
      for (double[] at : new double[][] {{24, Floor05Tower.walk(24)}, {148, Floor05Tower.walk(148)}, {296, Floor05Tower.upper(296)}}) {
         wallAt(s, at[0], 38.7, at[1]);
         ladder(s);
      }
      slab(s);
      hatch(s);
      gates(s);
      clutter(s);
      winch(s);
   }

   /** One front, in its own place: x across, y up from the row's foot, z out of the wall. */
   private static void front(SculptProps s, double out, int look, boolean tag) {
      Mat face = look % 3 == 0 ? ENAMEL2 : ENAMEL;
      s.box(-1.5, .16, out - .2, 1.5, 1.84, out + .1, face);
      s.box(-.42, .62, out + .1, .42, .78, out + .3, Sculpt.OLDBRASS);
      s.box(-.34, 1.12, out + .08, .34, 1.46, out + .15, look % 7 == 0 ? VOIDS : SHEET);
      if (tag) {
         smallTag(s, .62, .72, out + .16, .44, look % 5 * .03 - .06);
      }
   }

   private static void drawers(SculptProps s) {
      boolean[][] moving = new boolean[Floor05Tower.FACETS][Floor05Tower.TOP];
      for (int hour = 0; hour < 12; hour++) {
         for (int k = 0; k < 4; k++) {
            int y = Floor05Tower.row(hour, Floor05Tower.WAVE[k]);
            if (y < 0) {
               continue;
            }
            double mid = hour * 30 + 180;
            wallAt(s, mid, Floor05Tower.FRONT, y);
            s.bone("d" + hour + "_" + k, "root", v(0, 1, 0));
            for (int f = 0; f < 6; f++) {
               double t = (mid - 12.5 + f * 5) % 360;
               moving[(int)Math.round((t - 2.5) / 5 + 72) % 72][y] = true;
               wallAt(s, t, Floor05Tower.FRONT, y);
               int look = (int)(hash(hour, k, f) * 100);
               front(s, 0, look, true);
               // the tray behind it, a body under its sheet, and the cold light it lies in
               s.box(-1.36, .3, -2.5, 1.36, .42, -.2, Sculpt.STEEL);
               s.box(-1.4, .24, -2.5, -1.3, .8, -.2, PEWTER);
               s.box(1.3, .24, -2.5, 1.4, .8, -.2, PEWTER);
               s.box(-1.2, .42, -2.45, 1.2, .5, -.22, CORPSE);
               if (look % 4 != 0) {
                  s.bar(v(-1.1, .62, -1.2 - look % 3 * .2), v(1.15, .7, -1.3), v(0, 0, 1), 1.1, .5, SHEET);
                  s.bar(v(-.9, .9, -1.25), v(.5, .82, -1.3), v(0, 0, 1), .7, .34, SHEET);
               }
               if (look % 5 == 1) {
                  s.bar(v(.4, .8, -.1), v(.5, -.7 - look % 3 * .3, .28), v(1, 0, 0), .9, .07, SHEET);
               } else if (look % 9 == 2) {
                  // a hand that hangs out
                  s.limb(v(-.7, .7, -.5), v(-.75, .2, .24), .16, PALLID);
                  for (int i = 0; i < 4; i++) {
                     s.limb(v(-.84 + i * .07, .22, .25), v(-.88 + i * .09, -.12 - i % 2 * .05, .3), .05, PALLID);
                  }
               }
            }
         }
      }
      double half = Floor05Tower.FRONT * Math.tan(Math.toRadians(2.5));
      for (int c = 0; c < Floor05Tower.FACETS; c++) {
         double t = c * 5 + 2.5;
         for (int y = 0; y < Floor05Tower.TOP; y += 2) {
            wallAt(s, c / 3 * 15 + 7.5, Floor05Tower.FRONT, y / 4 * 4);
            s.bone("w" + c / 3 + "_" + y / 4, "root", v(0, 2, 0));
            wallAt(s, t, Floor05Tower.FRONT, y);
            boolean taken = Floor05Tower.taken(t, y + .3, y + 1.7) && Floor05Tower.taken(t, y + 1, y + 1.05);
            if (!Floor05Tower.taken(t + 2.4, y + .9, y + 1.1)) {
               s.box(half - .22, 0, -.25, half + .22, 2, .16, PEWTER);
            }
            if (y % 6 == 0 && !Floor05Tower.taken(t, y - .1, y + .1)) {
               s.box(-half - .02, -.12, -.2, half + .02, .14, .3 + (c & 1) * .012, PEWTER);
            }
            if (moving[c][y] || taken) {
               continue;
            }
            int look = (int)(hash(c, y, 17) * 1000);
            boolean near = Math.abs(y - Floor05Tower.walk(t)) < 5 && t > 10 && t < 330 || y < 7 || t > 185 && Math.abs(y - Floor05Tower.upper(t)) < 5;
            boolean ajar = look % 19 == 0, wide = look % 157 == 3;
            double out = wide ? 1.9 : ajar ? .32 : 0;
            front(s, out, look, near);
            if (wide) {
               s.box(-1.36, .3, -.3, 1.36, .4, 1.75, Sculpt.STEEL);
               s.box(-1.41, .25, -.3, -1.31, .85, 1.75, PEWTER);
               s.box(1.31, .25, -.3, 1.41, .85, 1.75, PEWTER);
               s.box(-1.45, .2, -.3, 1.45, 1.8, .02, VOIDS);
               s.bar(v(-.5, .5, .4), v(.9, .52, .9), v(0, 0, 1), .9, .16, SHEET);
            } else if (ajar) {
               s.box(-1.44, .2, -.3, 1.44, 1.8, .13, VOIDS);
               if (near) {
                  s.bar(v(-.8, .9, .3), v(-.75, -.5, .5), v(1, 0, 0), 1.1, .08, SHEET);
               }
            }
         }
      }
   }

   private static void rails(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int part = 0; part < 2; part++) {
         for (int t = part == 0 ? 12 : 186; t < (part == 0 ? 276 : 349); t += 4) {
            double a = part == 0 ? Floor05Tower.walk(t) : Floor05Tower.upper(t), b = part == 0 ? Floor05Tower.walk(t + 4) : Floor05Tower.upper(t + 4);
            s.blocksAt(0, 0, 0, 0);
            s.bone("rail" + part + "_" + t / 20, "root", v(Floor05Tower.x(t, 35), a + 1, Floor05Tower.z(t, 35)));
            double[] p = v(Floor05Tower.x(t, 34.85), a + 1.52, Floor05Tower.z(t, 34.85)), q = v(Floor05Tower.x(t + 4.1, 34.85), b + 1.52, Floor05Tower.z(t + 4.1, 34.85));
            s.bar(p, q, v(0, 1, 0), .16, .3, Sculpt.BRASS);
            s.bar(v(p[0], p[1] - .28, p[2]), v(q[0], q[1] - .28, q[2]), v(0, 1, 0), .1, .12, Sculpt.OLDBRASS);
            // the walk's lip, which hides the steps of its edge
            s.bar(v(Floor05Tower.x(t, 34.3), a - .5, Floor05Tower.z(t, 34.3)), v(Floor05Tower.x(t + 4.1, 34.3), b - .5, Floor05Tower.z(t + 4.1, 34.3)), v(0, 1, 0), .62, .26, PEWTER);
            s.bar(v(Floor05Tower.x(t, 34.25), a - .92, Floor05Tower.z(t, 34.25)), v(Floor05Tower.x(t + 4.1, 34.25), b - .92, Floor05Tower.z(t + 4.1, 34.25)), v(0, 1, 0), .16, .44, Sculpt.OLDBRASS);
         }
      }
      // the landing's own
      s.bone("landing", "root", v(0, 24, 30));
      for (double y : new double[] {25.5, 25.2}) {
         s.bar(v(-7.4, y, 29.9), v(7.4, y, 29.9), v(0, 1, 0), y > 25.3 ? .16 : .1, y > 25.3 ? .3 : .12, y > 25.3 ? Sculpt.BRASS : Sculpt.OLDBRASS);
      }
      s.box(-7.7, 23.1, 29.3, 7.7, 23.7, 29.7, PEWTER);
      s.box(-7.75, 22.9, 29.2, 7.75, 23.12, 29.74, Sculpt.OLDBRASS);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 7.6 - .15, 23.1, 29.5, side * 7.6 + .15, 23.7, 35, PEWTER);
      }
      // a great round plate under it: a tag, turned to its back
      s.at(0, 23.4, 29.2, 0, 16);
      s.box(-1.1, -3.2, -.1, 1.1, -.7, .1, Sculpt.OLDBRASS);
      s.box(-.7, -.8, -.09, .7, -.1, .09, Sculpt.OLDBRASS);
   }

   private static void lamp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("lamp", "root", v(0, 60, 0));
      s.ring(v(0, 44, 0), v(0, 1, 0), 9, .35, .7, 24, Sculpt.BRASS, 0);
      s.ring(v(0, 44.5, 0), v(0, 1, 0), 9.3, .2, .18, 24, Sculpt.GOLD, 0);
      s.ring(v(0, 43.5, 0), v(0, 1, 0), 9.25, .2, .16, 24, Sculpt.OLDBRASS, 0);
      s.ring(v(0, 45.6, 0), v(0, 1, 0), 4.6, .28, .4, 16, Sculpt.OLDBRASS, 0);
      s.disc(v(0, 45.6, 0), v(0, 1, 0), 1.1, .8, 6, Sculpt.BRASS);
      s.disc(v(0, 44.9, 0), v(0, 1, 0), .7, .8, 5, Sculpt.OLDBRASS);
      s.shard(v(0, 44.6, 0), v(0, 41.8, 0), .7, Sculpt.GOLD);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, x = Math.cos(a), z = Math.sin(a);
         s.limb(v(x, 45.6, z), v(x * 9, 44.1, z * 9), i % 3 == 0 ? .3 : .16, i % 3 == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
         // a globe in its cage
         double[] c = v(x * 9, 42.2, z * 9);
         s.limb(v(c[0], 43.6, c[2]), v(c[0], 43, c[2]), .22, Sculpt.BRASS);
         s.disc(v(c[0], 43, c[2]), v(0, 1, 0), .62, .24, 5, Sculpt.BRASS);
         s.disc(c, v(0, 1, 0), .74, .86, 4, GLOBE);
         s.disc(c, v(0, 1, 0), .5, 1.36, 4, GLOBE);
         s.disc(v(c[0], 41.4, c[2]), v(0, 1, 0), .34, .2, 4, Sculpt.OLDBRASS);
         for (int k = 0; k < 3; k++) {
            double b = Math.PI * 2 * k / 3 + a, dx = Math.cos(b) * .86, dz = Math.sin(b) * .86;
            s.limb(v(c[0] + dx * .7, 43, c[2] + dz * .7), v(c[0] + dx, 42.2, c[2] + dz), .07, Sculpt.OLDBRASS);
            s.limb(v(c[0] + dx, 42.2, c[2] + dz), v(c[0] + dx * .4, 41.4, c[2] + dz * .4), .07, Sculpt.OLDBRASS);
         }
         if (i % 3 == 0) {
            // four chains to the dome
            double[] from = v(x * 9, 44.4, z * 9), to = v(x * 2.4, 59.5, z * 2.4);
            for (int k = 0; k < 12; k++) {
               s.bar(mix(from, to, k / 12.0), mix(from, to, (k + .84) / 12), (k & 1) == 0 ? v(-z, 0, x) : v(0, 1, .2), .32, .1, PEWTER);
            }
         }
      }
   }

   private static void litters(SculptProps s) {
      double[][] at = {{-10, 36, -14, 20}, {12, 33, 13, -35}, {-14, 41, 21, 70}};
      for (int i = 0; i < 3; i++) {
         s.at(at[i][0], at[i][1], at[i][2], at[i][3], 16);
         s.bone("litter" + i, "root", v(0, 57 - at[i][1], 0));
         s.box(-1.3, -.06, -3.4, 1.3, .1, 3.4, Sculpt.STEEL);
         for (int side = -1; side <= 1; side += 2) {
            s.box(side * 1.34 - .09, -.12, -3.5, side * 1.34 + .09, .34, 3.5, PEWTER);
            s.box(-1.3, -.1, side * 3.42 - .08, 1.3, .36, side * 3.42 + .08, PEWTER);
            for (int end = -1; end <= 1; end += 2) {
               s.limb(v(side * 1.34, .3, end * 3.2), v(side * .35, 2.6, 0), .07, Sculpt.OLDBRASS);
            }
         }
         s.disc(v(0, 2.7, 0), v(0, 1, 0), .5, .2, 5, Sculpt.BRASS);
         double up = 57 - at[i][1];
         for (int k = 0; k < (int)(up / .8) - 3; k++) {
            s.bar(v(0, 2.8 + k * .8, 0), v(0, 3.5 + k * .8, 0), (k & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .26, .09, PEWTER);
         }
         // whoever lies there, tied under the sheet
         s.bar(v(0, .4, -2.6), v(0, .42, -1.9), v(1, 0, 0), .8, .7, SHEET);
         s.bar(v(0, .42, -1.9), v(0, .44, .4), v(1, 0, 0), 1.5, .72, SHEET);
         s.bar(v(0, .4, .3), v(0, .3, 2.7), v(1, 0, 0), 1, .52, SHEET);
         s.bar(v(0, .5, 2.4), v(0, .62, 2.95), v(1, 0, 0), .8, .7, SHEET);
         s.bar(v(-.7, .6, -1.6), v(-1.5, -.5 - .3 * i, -1.2), v(0, 0, 1), 1.7, .08, SHEET);
         s.bar(v(.7, .6, .6), v(1.52, -.8 + .2 * i, .8), v(0, 0, 1), 1.4, .08, SHEET);
         for (double z : new double[] {-1.4, .1, 1.7}) {
            s.box(-.8, .1, z - .07, .8, .86 - Math.abs(z) * .08, z + .07, Sculpt.LEATHER);
         }
         if (i == 1) {
            s.limb(v(1.1, .3, -1), v(1.55, -.9, -.9), .18, PALLID);
            s.limb(v(1.55, -.9, -.9), v(1.5, -1.8, -.8), .15, PALLID);
            for (int f = 0; f < 4; f++) {
               s.limb(v(1.44 + f * .05, -1.8, -.88 + f * .06), v(1.4 + f * .07, -2.2 - f % 2 * .06, -.9 + f * .08), .045, PALLID);
            }
         }
         smallTag(s, .2, .1, 3.6, .5, .05);
      }
   }

   private static void king(SculptProps s) {
      s.at(0, Floor05Tower.KING, -40.2, 0, 16);
      s.bone("frame", "root", v(0, 2, 0));
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 2.75 - .24, -.2, -.5, side * 2.75 + .24, 4.3, .5, Sculpt.GOLD);
         s.box(side * 2.75 - .36, -.2, -.6, side * 2.75 + .36, .35, .66, Sculpt.OLDBRASS);
         s.box(side * 2.75 - .36, 3.9, -.6, side * 2.75 + .36, 4.3, .66, Sculpt.OLDBRASS);
         for (int i = -1; i <= 1; i++) {
            s.box(side * 2.75 + i * .15 - .04, .4, .5, side * 2.75 + i * .15 + .04, 3.9, .56, Sculpt.BRASS);
         }
         s.shard(v(side * 2.75, 4.3, 0), v(side * 2.75, 5.8, 0), .4, Sculpt.GOLD);
         // its lamps, the one warm light here
         s.limb(v(side * 3.3, 2.6, 0), v(side * 3.7, 2.9, .9), .12, Sculpt.BRASS);
         s.disc(v(side * 3.7, 2.7, 1), v(0, 1, 0), .3, .1, 5, Sculpt.GOLD);
         s.disc(v(side * 3.7, 3.05, 1), v(0, 1, 0), .2, .56, 4, Sculpt.CANDLE);
         s.disc(v(side * 3.7, 3.4, 1), v(0, 1, 0), .28, .12, 5, Sculpt.GOLD);
      }
      s.box(-3.1, 4.2, -.55, 3.1, 4.62, .6, Sculpt.GOLD);
      s.box(-3.3, 4.6, -.6, 3.3, 4.78, .7, Sculpt.OLDBRASS);
      for (int i = 0; i < 7; i++) {
         double x = (i - 3) * .46, h = .7 + (i % 2 == 0 ? .5 : 0) + (i == 3 ? .5 : 0);
         s.shard(v(x, 4.75, 0), v(x * 1.25, 4.75 + h, 0), .28, Sculpt.GOLD);
      }
      s.bone("king", "root", v(0, 2, 0));
      s.box(-2.46, .06, -.3, 2.46, 3.94, .1, Sculpt.OLDBRASS);
      s.box(-2.2, .32, .08, 2.2, 3.68, .2, Sculpt.BRASS);
      s.box(-1.8, .72, .18, 1.8, 3.28, .26, Sculpt.OLDBRASS);
      for (int i = 0; i < 4; i++) {
         double x = (i % 2 * 2 - 1) * 2, y = i < 2 ? .52 : 3.48;
         s.disc(v(x, y, .2), v(0, 0, 1), .2, .2, 4, Sculpt.GOLD);
      }
      s.limb(v(-1, 1.3, .55), v(1, 1.3, .55), .2, Sculpt.GOLD);
      s.limb(v(-.9, 1.3, .2), v(-.9, 1.3, .6), .2, Sculpt.GOLD);
      s.limb(v(.9, 1.3, .2), v(.9, 1.3, .6), .2, Sculpt.GOLD);
      toeTag(s, v(0, 3.1, .34), 1.35, 1, Floor05.KEPT);
      // the bed inside: made, and never slept in
      s.box(-2.3, .1, -3.6, 2.3, .4, -.3, Sculpt.OAK);
      s.box(-2.2, .4, -3.5, 2.2, .95, -.35, SHEET);
      s.bar(v(0, 1, -2.6), v(0, 1, -.4), v(1, 0, 0), 4.5, .16, Sculpt.ROYAL);
      s.bar(v(0, 1.06, -2.75), v(0, 1.08, -2.4), v(1, 0, 0), 4.45, .16, SHEET);
      s.bar(v(0, 1.1, -3.4), v(0, 1.35, -2.9), v(1, 0, 0), 2.4, .4, PORCELAIN);
      s.box(-.6, 1.08, -1.5, .6, 1.3, -.9, SHEET);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 2.36 - .1, .06, -3.6, side * 2.36 + .1, 1.5, -.3, Sculpt.OAK);
      }
   }

   private static void ladder(SculptProps s) {
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * .62, .3, .75), v(side * .5, 13.6, -.5), .16, Sculpt.OAK);
         s.disc(v(side * .62, .26, .75), v(1, 0, 0), .26, .12, 5, Sculpt.OLDBRASS);
         s.bar(v(side * .5, 13.3, -.45), v(side * .5, 13.9, -.85), v(1, 0, 0), .16, .1, Sculpt.BRASS);
      }
      for (int i = 0; i < 16; i++) {
         double f = (i + .8) / 17;
         s.limb(v(-.6, .3 + f * 13.3, .75 - f * 1.25), v(.6, .3 + f * 13.3, .75 - f * 1.25), .1, i == 6 ? Sculpt.OLDBRASS : Sculpt.SPRUCE);
      }
      s.box(-1.3, 13.75, -.95, 1.3, 13.87, -.83, Sculpt.BRASS);
      s.bar(v(.5, 5.2, .3), v(.62, 3.6, .62), v(1, 0, 0), .5, .1, SHEET);
   }

   private static void slab(SculptProps s) {
      s.blocksAt(0, 1, -7.5, 0);
      s.bone("slab", "root", v(0, 0, 0));
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 1.58 - .1, -.16, -3.1, side * 1.58 + .1, .2, 3.1, Sculpt.BRASS);
         s.box(-1.6, -.15, side * 3.08 - .1, 1.6, .19, side * 3.08 + .1, Sculpt.BRASS);
         s.box(side * .95 - .05, .0, -2.6, side * .95 + .05, .05, 2.6, PEWTER);
      }
      // the one being seen to
      s.bar(v(0, .36, -2.7), v(0, .4, -2), v(1, 0, 0), .8, .62, SHEET);
      s.bar(v(0, .36, -2), v(0, .38, -.2), v(1, 0, 0), 1.5, .62, SHEET);
      s.bar(v(0, .36, -.4), v(0, .26, 1.7), v(1, 0, 0), 1.05, .5, SHEET);
      s.bar(v(.6, .5, -1), v(1.75, -.7, -.8), v(0, 0, 1), 2, .07, SHEET);
      s.bar(v(-.6, .5, .1), v(-1.72, -.4, .2), v(0, 0, 1), 1.5, .07, SHEET);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * .22, .24, 1.5), v(side * .24, .24, 2.1), .22, PALLID);
         s.bar(v(side * .24, .16, 2.1), v(side * .27, .62, 2.2), v(1, 0, 0), .24, .16, PALLID);
      }
      s.at(.3, 1.62, -5.18, 0, 16);
      toeTag(s, v(.02, -.02, .06), .47, 44817, Floor05.KEPT);
      s.blocksAt(0, 1, -7.5, 0);
      // punch, mallet, and the tray of blank tags
      s.box(-1.4, .05, 1.9, -.55, .14, 2.8, Sculpt.STEEL);
      for (int i = 0; i < 9; i++) {
         s.bar(v(-1.28 + i % 3 * .27, .15 + i / 3 * .02, 2.1 + i / 3 * .26), v(-1.28 + i % 3 * .27, .19 + i / 3 * .02, 2.3 + i / 3 * .26), v(1, 0, hash(i, 1, 1) - .5), .14, .03, Sculpt.BRASS);
      }
      s.limb(v(.7, .16, 2.3), v(1.35, .16, 2.65), .07, Sculpt.OAK);
      s.limb(v(1.25, .2, 2.35), v(1.45, .2, 2.9), .22, Sculpt.LEATHER);
   }

   private static void hatch(SculptProps s) {
      s.blocksAt(0, 0, -20, 0);
      s.bone("hatch", "root", v(0, 0, 0));
      s.ring(v(0, .06, 0), v(0, 1, 0), 3.1, .3, .16, 20, Sculpt.BRASS, 0);
      s.ring(v(0, .05, 0), v(0, 1, 0), 1.5, .16, .12, 14, Sculpt.OLDBRASS, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.bar(v(Math.cos(a) * 1.5, .05, Math.sin(a) * 1.5), v(Math.cos(a) * 3, .05, Math.sin(a) * 3), v(0, 1, 0), .1, .16, Sculpt.OLDBRASS);
         s.disc(v(Math.cos(a + .5) * 2.4, .08, Math.sin(a + .5) * 2.4), v(0, 1, 0), .16, .14, 4, Sculpt.BRASS);
      }
      s.ring(v(0, .22, .1), v(0, 1, .3), .6, .12, .12, 10, PEWTER, 0);
   }

   private static void gates(SculptProps s) {
      // the gate that shuts the walk: three drawers over each other, across its whole width
      wallAt(s, Floor05Tower.GATE, 37.4, Floor05Tower.walk(Floor05Tower.GATE));
      s.bone("gate", "root", v(0, 0, 0));
      for (int i = 0; i < 3; i++) {
         s.box(-.45, i * 1.15 + .05, -2.6, .45, i * 1.15 + 1.1, 2.4, i == 1 ? ENAMEL2 : ENAMEL);
         s.box(-.5, i * 1.15 + .02, 2.38, .5, i * 1.15 + 1.14, 2.6, PEWTER);
         for (int side = -1; side <= 1; side += 2) {
            s.box(side * .52 - .07, i * 1.15 + .5, -.9, side * .52 + .07, i * 1.15 + .64, .7, Sculpt.OLDBRASS);
            s.box(side * .48 - .03, i * 1.15 + .75, -.4, side * .48 + .03, i * 1.15 + 1, .2, SHEET);
         }
         smallTag(s, .62, i * 1.15 + .5, .9, .4, .04);
      }
      // the lower gate, under the landing
      s.blocksAt(0, 0, 41, 0);
      s.bone("lower", "root", v(0, 0, 0));
      for (int i = -6; i <= 6; i++) {
         s.limb(v(i * .5, .05, 0), v(i * .5, 5, 0), i % 3 == 0 ? .16 : .09, i % 3 == 0 ? Sculpt.BRASS : PEWTER);
      }
      for (double y : new double[] {.3, 2.4, 4.6}) {
         s.box(-3.3, y - .1, -.11, 3.3, y + .1, .11, Sculpt.OLDBRASS);
      }
      s.disc(v(0, 2.4, -.12), v(0, 0, 1), .7, .2, 7, Sculpt.BRASS);
      s.disc(v(0, 2.4, -.2), v(0, 0, 1), .4, .2, 6, Sculpt.OLDBRASS);
      s.bone("still", "root", null);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 3.7 - .3, 0, -1.3, side * 3.7 + .3, 5.4, -.7, Sculpt.OLDBRASS);
      }
      s.box(-4.2, 5.3, -1.4, 4.2, 5.9, -.7, Sculpt.BRASS);
   }

   private static void clutter(SculptProps s) {
      s.bone("still", "root", null);
      // on the landing: scales, a stack of linen, and boxes of cards
      s.at(-5.6, 24, 38.2, 30, 16);
      s.box(-.7, 0, -.5, .7, 1.1, .5, Sculpt.OAK);
      s.box(-.8, 1.1, -.6, .8, 1.22, .6, Sculpt.SPRUCE);
      s.limb(v(0, 1.2, 0), v(0, 2.3, 0), .12, Sculpt.BRASS);
      s.bar(v(-.7, 2.2, 0), v(.7, 2.36, 0), v(0, 0, 1), .1, .08, Sculpt.BRASS);
      for (int side = -1; side <= 1; side += 2) {
         double y = 2.28 + side * .08;
         s.limb(v(side * .66, y, 0), v(side * .5, 1.7 + side * .08, 0), .03, Sculpt.OLDBRASS);
         s.limb(v(side * .66, y, 0), v(side * .82, 1.7 + side * .08, 0), .03, Sculpt.OLDBRASS);
         s.disc(v(side * .66, 1.66 + side * .08, 0), v(0, 1, 0), .24, .06, 5, Sculpt.BRASS);
      }
      double[][] piles = {{90, 42, 18}, {178, 42, 11}, {8.4, 38.6, 24}};
      for (int p = 0; p < 3; p++) {
         double y = p < 2 ? Math.floor(Floor05Tower.walk(piles[p][0])) + (p < 2 ? .5 : 0) : 24;
         wallAt(s, piles[p][0], piles[p][1] + (p < 2 ? .8 : 0), y);
         for (int i = 0; i < 5; i++) {
            double n = hash(p, i, 3) * .12;
            s.bar(v(-1.6 + n, .12 + i * .2, 0), v(-.6 + n, .12 + i * .2, .05), v(0, 0, 1), .8 - n, .18, i % 2 == 0 ? SHEET : SOILED);
         }
         s.box(.4, 0, -.35, 1.3, .5, .35, Sculpt.OAK);
         for (int i = 0; i < 7; i++) {
            s.bar(v(.5 + i * .11, .3, 0), v(.52 + i * .11, .66 + hash(i, p, 4) * .08, -.03), v(0, 0, 1), .5, .03, SHEET);
         }
      }
      // buckets by the drain
      double[][] pails = {{26, 24.5}, {71, 26}, {150, 26.5}};
      for (double[] p : pails) {
         wallAt(s, p[0], p[1], 0);
         s.disc(v(0, .3, 0), v(0, 1, 0), .34, .6, 6, PEWTER);
         s.disc(v(0, .6, 0), v(0, 1, 0), .4, .08, 6, Sculpt.OLDBRASS);
         s.disc(v(0, .62, 0), v(0, 1, 0), .3, .08, 5, VOIDS);
         s.ring(v(0, .62, 0), v(.4, 0, 1), .4, .05, .05, 8, PEWTER, .4);
      }
   }

   private static void winch(SculptProps s) {
      s.blocksAt(0, 60.2, 0, 0);
      s.bone("winch", "root", v(0, 0, 0));
      s.gear(v(0, 0, 0), v(1, 0, 0), 2, PEWTER);
      s.limb(v(-3.8, 0, 0), v(3.8, 0, 0), .4, Sculpt.OLDBRASS);
      s.disc(v(1.4, 0, 0), v(1, 0, 0), 1, .9, 7, Sculpt.OAK);
   }

   // ---------------------------------------------------------------- what the drawers do in the fight

   /** A drawer that runs out over the floor: +z is the way it goes. Its trays are 24 long as made and drawn as far as it is out. */
   private static void longDrawer(SculptProps s) {
      s.at(0, 0, 0, 0, 16);
      s.bone("mouth", "root", v(0, 0, 0));
      s.box(-1.5, .1, -.12, 1.5, 1.36, .02, VOIDS);
      double[] wide = {1.42, 1.28, 1.14};
      for (int i = 0; i < 3; i++) {
         s.bone("rail" + i, "root", v(0, 0, 0));
         double w = wide[i], low = .2 + i * .08;
         s.box(-w, low, 0, w, low + .07, 24, i == 2 ? Sculpt.STEEL : PEWTER);
         for (int side = -1; side <= 1; side += 2) {
            s.box(side * w - .05, low - .05, 0, side * w + .05, low + .52 - i * .06, 24, i == 1 ? Sculpt.STEEL : PEWTER);
            s.box(side * w - .08, low + .46 - i * .06, 0, side * w + .08, low + .54 - i * .06, 24, Sculpt.OLDBRASS);
         }
      }
      s.bone("front", "root", v(0, .7, 0));
      s.box(-1.55, .06, -.2, 1.55, 1.28, .14, ENAMEL);
      s.box(-1.3, .2, .12, 1.3, 1.14, .2, ENAMEL2);
      s.box(-.55, .42, .18, .55, .56, .44, Sculpt.OLDBRASS);
      s.box(-.4, .74, .16, .4, 1.02, .24, SHEET);
      smallTag(s, .7, .5, .34, .44, .05);
      for (int side = -1; side <= 1; side += 2) {
         s.disc(v(side * 1.2, .1, -.1), v(1, 0, 0), .16, .16, 4, Sculpt.OLDBRASS);
      }
      s.bone("glow", "front", v(0, .7, 0));
      s.box(-1.62, 1.26, -.16, 1.62, 1.36, .2, ALARM);
      s.box(-1.62, -.02, -.16, 1.62, .07, .2, ALARM);
      s.box(-1.66, -.02, -.15, -1.56, 1.36, .19, ALARM);
      s.box(1.56, -.02, -.15, 1.66, 1.36, .19, ALARM);
      s.bone("load", "front", v(0, .5, -.4));
      s.bar(v(0, .72, -.7), v(0, .66, -1.3), v(1, 0, 0), .9, .8, SHEET);
      s.bar(v(0, .7, -1.2), v(0, .72, -3.3), v(1, 0, 0), 1.6, .74, SHEET);
      s.bar(v(0, .66, -3.2), v(0, .56, -5.4), v(1, 0, 0), 1.1, .52, SHEET);
      s.bar(v(.7, .9, -2), v(1.5, .3, -2.2), v(0, 0, 1), 1.6, .08, SHEET);
      s.box(-.85, .4, -2.1, .85, 1.12, -1.96, Sculpt.LEATHER);
      s.box(-.62, .4, -4.2, .62, .92, -4.06, Sculpt.LEATHER);
   }

   private static void shove(SculptProps s) {
      s.at(0, 0, 0, 0, 16);
      s.bone("out", "root", v(0, 1, 0));
      double half = Floor05Tower.FRONT * Math.tan(Math.toRadians(2.5));
      for (int c = -1; c <= 1; c++) {
         double off = Math.abs(c) * .1;
         s.box(c * half * 2 - 1.5, .15, -3, c * half * 2 + 1.5, 1.8, .18 + off, c == 0 ? ENAMEL2 : ENAMEL);
         s.box(c * half * 2 - .45, .65, .16 + off, c * half * 2 + .45, .8, .42 + off, Sculpt.OLDBRASS);
         s.box(c * half * 2 - .34, 1.1, .16 + off, c * half * 2 + .34, 1.42, .24 + off, SHEET);
      }
      s.bone("glow", "out", v(0, 1, 0));
      s.box(-half * 3, 1.8, -.1, half * 3, 1.92, .34, ALARM);
      s.box(-half * 3, .04, -.1, half * 3, .15, .34, ALARM);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * half * 3 - .06, .04, -.1, side * half * 3 + .06, 1.92, .33, ALARM);
      }
   }

   /** A body tipped out of a drawer high above; its foot is where it lands. */
   private static void drop(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("fall", "root", v(0, 10, 0));
      s.bar(v(0, 8, 14), v(0, 9, 22), v(1, 0, 0), 9, 9, SHEET);
      s.bar(v(0, 8, 15), v(1, 9, -6), v(1, 0, 0), 17, 10, SHEET);
      s.bar(v(1, 9, -5), v(-1, 6, -24), v(1, 0, 0), 12, 7, SHEET);
      s.bar(v(-1, 6, -23), v(-1, 11, -27), v(1, 0, 0), 9, 5, SHEET);
      for (double z : new double[] {8, -4, -17}) {
         s.box(-8, 3, z - 1, 8, 14, z + 1, Sculpt.LEATHER);
      }
      s.bone("sheet", "fall", v(0, 12, 10));
      s.bar(v(-4, 13, 12), v(-9, 34, 16), v(0, 0, 1), 12, .8, SHEET);
      s.bar(v(4, 13, 2), v(8, 30, 0), v(0, 0, 1), 14, .8, SOILED);
      s.bar(v(0, 10, -16), v(2, 27, -20), v(1, 0, 0), 10, .8, SHEET);
   }

   /** The Traybearer's tray in the air: flat, its hollow side up, its cord behind it. It turns about its middle. */
   private static void disc(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("disc", "root", v(0, 0, 0));
      s.box(-9.4, -.4, -16.2, 9.4, .3, 16.2, Sculpt.STEEL);
      s.box(-6.8, -.7, -12.8, 6.8, -.35, 12.8, Sculpt.STEEL);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 9.45 - .55, -.8, -16.8, side * 9.45 + .55, 2, 16.8, PEWTER);
         s.box(-9.4, -.7, side * 16.3 - .55, 9.4, 1.9, side * 16.3 + .55, PEWTER);
         s.limb(v(side * 9.9, .8, -3), v(side * 11.6, 1, -2.6), .8, Sculpt.OLDBRASS);
         s.limb(v(side * 11.6, 1, -2.8), v(side * 11.6, 1, 2.8), .9, Sculpt.OLDBRASS);
         s.limb(v(side * 9.9, .8, 3), v(side * 11.6, 1, 2.6), .8, Sculpt.OLDBRASS);
         for (int end = -1; end <= 1; end += 2) {
            s.disc(v(side * 8.2, -.6, end * 14.8), v(0, 1, 0), .8, .9, 4, Sculpt.OLDBRASS);
         }
      }
      s.bar(v(0, -.6, -11.6), v(0, -.6, 11.6), v(1, 0, 0), .8, .5, PEWTER);
      s.disc(v(0, .1, -10), v(0, 1, 0), 1.3, .7, 5, VOIDS);
      s.bone("cord", "root", v(0, 0, 0));
      s.limb(v(0, .4, -2), v(1.2, -1.4, -20), .5, Sculpt.LEATHER);
      s.limb(v(1.2, -1.4, -20), v(-.8, -3.6, -36), .45, Sculpt.LEATHER);
   }

   private static void fallen(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("heap", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = 3 + i * 1.1;
         s.bar(v(Math.cos(a) * r - 5, 1 + hash(i, 1, 1) * 3, Math.sin(a) * r), v(Math.cos(a) * r + 6, 1.4 + hash(i, 2, 1) * 4, Math.sin(a) * r + 4), v(0, 0, 1), 7 + hash(i, 3, 1) * 5, 1.4, i % 3 == 0 ? SOILED : SHEET);
      }
      s.bone("light", "heap", v(0, 3, 0));
      s.disc(v(0, 1.2, 0), v(0, 1, 0), 9, .5, 7, CORPSE);
      smallTag(s, 6, 4, 6, 6, .5);
   }

   /** What a hunter shut in a drawer sees: the back of its front, and a slit of light. */
   private static void lid(SculptProps s) {
      s.at(0, 0, 0, 0, 16);
      s.bone("lid", "root", v(0, .5, .4));
      for (int i = 0; i < 4; i++) {
         s.box(-.5, i * .25 + .005, .40 + i % 2 * .01, .5, i * .25 + .24, .47, i % 2 == 0 ? PEWTER : Sculpt.IRON);
      }
      s.box(-.44, .72, .37, .44, .75, .46, CORPSE);
      s.box(-.42, .1, .36, -.34, .92, .42, Sculpt.OLDBRASS);
      s.box(.34, .1, .36, .42, .92, .42, Sculpt.OLDBRASS);
   }

   // ---------------------------------------------------------------- the dead

   private static void hand(SculptProps s, double[] at, double[] to, double size, Mat m) {
      double[] d = Sculpt.norm(Sculpt.sub(to, at));
      double[] side = Sculpt.norm(Sculpt.cross(Math.abs(d[1]) > .9 ? v(0, 0, 1) : v(0, 1, 0), d));
      double[] palm = v(at[0] + d[0] * size, at[1] + d[1] * size, at[2] + d[2] * size);
      s.bar(at, palm, side, size, size * .5, m);
      for (int i = 0; i < 4; i++) {
         double o = (i - 1.5) * size * .28, len = size * (1.5 - Math.abs(i - 1.3) * .16);
         double[] k = v(palm[0] + side[0] * o, palm[1] + side[1] * o, palm[2] + side[2] * o);
         double[] e = v(k[0] + d[0] * len * .55 + side[0] * o * .4, k[1] + d[1] * len * .55 + side[1] * o * .4, k[2] + d[2] * len * .55 + side[2] * o * .4);
         s.limb(k, e, size * .2, m);
         s.limb(e, v(e[0] + d[0] * len * .5 - side[0] * o * .1, e[1] + d[1] * len * .5 - size * .12, e[2] + d[2] * len * .5 - side[2] * o * .1), size * .16, m);
      }
      s.limb(at, v(at[0] + side[0] * size * .8 + d[0] * size, at[1] + side[1] * size * .8 + d[1] * size, at[2] + side[2] * size * .8 + d[2] * size), size * .2, m);
   }

   private static void traybearer(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int side = -1; side <= 1; side += 2) {
         String leg = side < 0 ? "legL" : "legR";
         s.bone(leg, "root", v(side * 2.4, 17, 0));
         s.limb(v(side * 2.6, 18, 0), v(side * 2.3, 9, 1), 4.6, SHEET);
         s.limb(v(side * 2.3, 9.4, 1), v(side * 2.2, 1.6, 0), 3.4, SOILED);
         for (int i = 0; i < 4; i++) {
            double y = 3.4 + i * 3.4, w = 3.8 + i * .4;
            s.bar(v(side * 2.3 - w / 2, y - .5, .4), v(side * 2.3 + w / 2, y + .6, .4), v(0, 0, 1), w * 1.06, 1, i % 2 == 0 ? Sculpt.BANDAGE : SHEET);
         }
         s.box(side * 2.2 - 1.5, 0, -1.4, side * 2.2 + 1.5, 1.9, 4, PALLID);
         for (int i = 0; i < 3; i++) {
            s.box(side * 2.2 - 1.4 + i, .1, 3.9, side * 2.2 - .6 + i, 1.2, 4.9 - i * .2, PALLID);
         }
      }
      s.bone("body", "root", v(0, 17, 0));
      s.bar(v(0, 16, -.2), v(0, 23, .4), v(1, 0, 0), 9.4, 6, SHEET);
      s.bar(v(0, 22, .2), v(0, 30, 1.4), v(1, 0, 0), 11.6, 6.8, SHEET);
      s.bar(v(-5.4, 29.4, 1), v(5.4, 29.8, 1), v(0, 0, 1), 6, 3.4, SOILED);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 3.6, 31.6, 1), v(side * 7.4, 27.4, 1.4), v(0, 0, 1), 5.8, 2.6, SHEET);
      }
      // the wrapping, wound twice round and crossing, and the cords
      for (int i = 0; i < 5; i++) {
         double y = 18 + i * 2.6, w = 10.4 + i * .5, z = .1 + i * .28;
         s.bar(v(-w / 2, y - 1, z), v(w / 2, y + 1, z), v(0, 0, 1), 7.4, 1.5, i % 2 == 0 ? Sculpt.BANDAGE : SHEET);
         s.bar(v(-w / 2 - .1, y + 1.4, z), v(w / 2 + .1, y - .2, z), v(0, 0, 1), 7.2, 1, SOILED);
      }
      s.bar(v(-5.3, 19.6, .1), v(5.3, 19.2, .1), v(0, 0, 1), 7.9, .9, Sculpt.LEATHER);
      s.bar(v(2, 19.4, 4), v(2.6, 13, 4.8), v(1, 0, 0), .8, .5, Sculpt.LEATHER);
      s.bone("rag", "body", v(-3, 20, -3.2));
      s.bar(v(-3, 20, -3.4), v(-4, 9, -5), v(1, 0, 0), 4, .5, SHEET);
      s.bar(v(.5, 18, -3.4), v(1.4, 6, -5.4), v(1, 0, 0), 3, .5, SOILED);
      s.bone("head", "body", v(0, 31, 2));
      s.box(-2.2, 30, -.4, 2.2, 33, 3.6, Sculpt.BANDAGE);
      s.bar(v(0, 32, 2.4), v(0, 39.6, 1.8), v(1, 0, 0), 6.4, 6.8, SHEET);
      s.bar(v(0, 38.6, 1.6), v(0, 40.8, 1.2), v(1, 0, 0), 4.8, 5, SOILED);
      s.bar(v(-3.5, 37, 2), v(3.5, 37.6, 2), v(0, 0, 1), 7.4, 1, Sculpt.LEATHER);
      s.bar(v(-3.4, 33.8, 2.2), v(3.4, 35.4, 2.2), v(0, 0, 1), 7.2, 1.3, Sculpt.BANDAGE);
      s.bar(v(-3.3, 36, 2.1), v(3.3, 34.4, 2.1), v(0, 0, 1), 7.3, .9, SHEET);
      // where the cloth has sunk into a mouth and eyes
      s.box(-1.2, 32.9, 5.4, 1.2, 34, 5.95, VOIDS);
      s.box(-2.3, 35.9, 5.2, -.9, 36.7, 5.72, Sculpt.HOOD);
      s.box(.9, 35.9, 5.2, 2.3, 36.7, 5.72, Sculpt.HOOD);
      s.bone("tail", "head", v(3, 37.4, -1));
      s.bar(v(3, 37.6, -1.6), v(5, 30, -3.6), v(1, 0, 0), 1.8, .4, Sculpt.BANDAGE);
      s.bar(v(2, 37.4, -1.8), v(2.6, 27.6, -4.4), v(1, 0, 0), 1.5, .4, SHEET);
      for (int side = -1; side <= 1; side += 2) {
         String arm = side < 0 ? "armL" : "armR";
         s.bone(arm, "body", v(side * 6.4, 29, 1.4));
         double[] sh = v(side * 6.6, 29, 1.4), el = v(side * 9, 21.6, .6), wr = v(side * 8.8, 21, 5.4);
         s.limb(sh, el, 3.2, SHEET);
         s.limb(el, wr, 2.5, Sculpt.BANDAGE);
         s.limb(mix(el, wr, .3), mix(el, wr, .5), 3, SOILED);
         hand(s, wr, v(side * 8.6, 21, 9), 1.7, PALLID);
      }
      // the tray, upright: its hollow side to whoever carries it
      s.bone("tray", "root", v(0, 21, 11));
      s.box(-9.4, 2.6, 11.4, 9.4, 35, 12.1, Sculpt.STEEL);
      s.box(-10, 2, 9.7, -8.9, 35.6, 12.5, PEWTER);
      s.box(8.9, 2, 9.7, 10, 35.6, 12.5, PEWTER);
      s.box(-9.4, 1.9, 9.8, 9.4, 3, 12.6, PEWTER);
      s.box(-9.4, 34.6, 9.8, 9.4, 35.7, 12.6, PEWTER);
      s.box(-6.8, 6, 12, 6.8, 31.6, 12.35, Sculpt.STEEL);
      s.bar(v(0, 7, 12.3), v(0, 30, 12.3), v(1, 0, 0), .8, .5, PEWTER);
      s.bar(v(-5.4, 10, 12.3), v(5.4, 10.6, 12.3), v(0, 1, 0), .8, .42, PEWTER);
      s.disc(v(0, 8.6, 12.2), v(0, 0, 1), 1.3, .7, 5, VOIDS);
      s.bar(v(2.6, 24, 12.3), v(5.8, 18.6, 12.4), v(1, 0, 0), .5, .3, Sculpt.IRON);
      s.bar(v(3.6, 25, 12.3), v(6.4, 20.4, 12.4), v(1, 0, 0), .4, .28, Sculpt.IRON);
      for (int i = 0; i < 4; i++) {
         s.disc(v(i % 2 == 0 ? -8.2 : 8.2, i < 2 ? 4 : 33.6, 12.2), v(0, 0, 1), .8, .9, 4, Sculpt.OLDBRASS);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 9.9, 18, 10.6), v(side * 11.6, 18.6, 10.2), .8, Sculpt.OLDBRASS);
         s.limb(v(side * 11.6, 18.4, 10.2), v(side * 11.6, 23.6, 10.2), .9, Sculpt.OLDBRASS);
         s.limb(v(side * 9.9, 24, 10.6), v(side * 11.6, 23.4, 10.2), .8, Sculpt.OLDBRASS);
      }
      toeTag(s, v(-11.8, 17.6, 11), 7.5, 43206, Floor05.KEPT);
   }

   private static void drawn(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 11, 0));
      // a long back, its ribs and every knob of its spine
      s.bar(v(0, 11, -9), v(0, 11.6, 1), v(1, 0, 0), 5.6, 4, PALLID);
      s.bar(v(0, 11.4, 0), v(0, 12.4, 9), v(1, 0, 0), 8.6, 5.4, PALLID);
      s.bar(v(0, 10.6, -11.6), v(0, 11, -7.4), v(1, 0, 0), 7.2, 4.4, SOILED);
      s.bar(v(-3, 9.4, -10), v(-3.6, 4.6, -11), v(1, 0, 0), 3, .5, SOILED);
      s.bar(v(2.6, 9.4, -9.6), v(2.8, 3.8, -10), v(1, 0, 0), 3.4, .5, SHEET);
      for (int i = 0; i < 9; i++) {
         double z = -9 + i * 2.1;
         s.box(-.7, 13 + i * .15, z - .55, .7, 14.3 + i * .17, z + .55, Sculpt.BONE);
      }
      for (int i = 0; i < 5; i++) {
         double z = .4 + i * 1.8, w = 3.7 + i * .25;
         for (int side = -1; side <= 1; side += 2) {
            s.limb(v(side * 1, 14 + i * .1, z), v(side * w * 1.18, 12.4, z + .7), .7, BRUISE);
            s.limb(v(side * w * 1.18, 12.4, z + .7), v(side * 2, 8.6, z + 1.2), .7, BRUISE);
         }
      }
      s.bone("head", "body", v(0, 11.4, 9.4));
      // it hangs back: the crown is down, the jaw is up
      s.limb(v(0, 12, 8.8), v(0, 10.4, 13.2), 2.6, PALLID);
      s.box(-2.9, 4.4, 11.8, 2.9, 10.6, 17, PALLID);
      s.box(-2.4, 3.6, 12.4, 2.4, 4.8, 16.4, PALLID);
      s.box(-2.1, 10.2, 13, 2.1, 12, 17.4, PALLID);
      s.box(-1.7, 9.2, 16.7, 1.7, 10.4, 17.25, VOIDS);
      for (int i = 0; i < 5; i++) {
         s.box(-1.5 + i * .62, 10.1, 16.9, -1.1 + i * .62, 10.7, 17.5, Sculpt.BONE);
         s.box(-1.5 + i * .62, 8.9, 16.8, -1.12 + i * .62, 9.4, 17.4, Sculpt.BONE);
      }
      s.box(-.5, 7.4, 16.9, .5, 8.8, 17.7, PALLID);
      s.bar(v(-3.1, 6.4, 14.6), v(3.1, 6, 14.6), v(0, 0, 1), 5.6, 2, Sculpt.BANDAGE);
      s.bar(v(-3, 5.7, 14.6), v(3, 6.8, 14.6), v(0, 0, 1), 5.8, .9, SOILED);
      s.bone("strip", "head", v(3, 6.2, 12));
      s.bar(v(3, 6.4, 12), v(4.2, -1.6, 10.6), v(0, 0, 1), 1.6, .4, Sculpt.BANDAGE);
      for (int i = 0; i < 7; i++) {
         s.bar(v(-2.1 + i * .7, 4.2, 12.6 + i % 2), v(-2.4 + i * .8, .6 - hash(i, 1, 8) * 2.4, 12 + i % 3), v(1, 0, 0), .7, .3, Sculpt.HAIR);
      }
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         double[] sh = v(side * 4.2, 12.6, 7.8), el = v(side * 13.4, 19.4, 11), wr = v(side * 14.6, 3.2, 18.4);
         s.bone("arm" + n, "body", sh);
         s.disc(sh, v(1, 0, 0), 1.9, 2.4, 4, PALLID);
         s.limb(sh, el, 2.2, PALLID);
         s.limb(mix(sh, el, .16), mix(sh, el, .5), 2.8, PALLID);
         s.bone("fore" + n, "arm" + n, el);
         s.disc(el, v(1, 0, 0), 1.4, 2, 4, BRUISE);
         s.limb(el, wr, 1.7, PALLID);
         s.limb(mix(el, wr, .1), mix(el, wr, .4), 2.3, PALLID);
         s.bar(mix(el, wr, .86), mix(el, wr, .96), v(1, 0, 0), 2.5, 2.4, Sculpt.BANDAGE);
         hand(s, wr, v(side * 15.4, 0, 21.6), 2.4, BRUISE);
         double[] hip = v(side * 2.8, 10.8, -9.4), knee = v(side * 10.4, 16, -10.6), foot = v(side * 11, 1.4, -16.6);
         s.bone("leg" + n, "body", hip);
         s.limb(hip, knee, 2.6, PALLID);
         s.bone("shin" + n, "leg" + n, knee);
         s.disc(knee, v(1, 0, 0), 1.6, 2.2, 4, BRUISE);
         s.limb(knee, foot, 1.8, PALLID);
         s.bar(foot, v(side * 11.6, .5, -21), v(1, 0, 0), 2.2, 1.2, PALLID);
         if (side > 0) {
            s.at(11.6 / 16, 1.7 / 16, -21.2 / 16, 180, 1);
            toeTag(s, v(0, 0, .6), 5.6, 41939, Floor05.KEPT);
            s.at(0, 0, 0, 0, 1);
         }
      }
   }

   private static void vigil(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 26, 0));
      // nobody is in it: two layers of veil over a dark inside
      s.bar(v(0, 3, 0), v(0, 36, 0), v(1, 0, 0), 4.4, 4, VOIDS);
      for (int layer = 0; layer < 2; layer++) {
         int n = layer == 0 ? 12 : 9;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + layer * .4) / n, c = Math.cos(a), q = Math.sin(a), low = layer == 0 ? .6 + hash(i, 1, 5) * 2.6 : 9 + hash(i, 2, 5) * 8;
            double top = 3.4 + layer * .7, mid = 5 + layer * .6, foot = 7 + hash(i, 3, 5) * 1.6;
            if (layer == 0) {
               s.bone("hem" + i / 3, "body", v(Math.cos(Math.PI * 2 * (i / 3 * 3 + 1.5) / n) * 3.6, 20, Math.sin(Math.PI * 2 * (i / 3 * 3 + 1.5) / n) * 3.6));
               s.bar(v(c * mid, 21, q * mid * .84), v(c * foot, low, q * foot * .86), v(-q, 0, c), 4.2, .5, i % 4 == 0 ? VEIL : WAX);
            }
            s.bone("body", "root", null);
            s.bar(v(c * top, 37.6, q * top * .8), v(c * mid, layer == 0 ? 20.4 : low, q * mid * .84), v(-q, 0, c), layer == 0 ? 3 : 3.7, .5, layer == 0 ? WAX : VEIL);
         }
      }
      s.bar(v(-4.6, 36.4, 0), v(4.6, 36.4, 0), v(0, 0, 1), 6, 2.6, VEIL);
      s.bone("head", "body", v(0, 38, 0));
      // the veil over a bowed head that is not there
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), q = Math.sin(a);
         if (q > .8) {
            continue;
         }
         s.bar(v(c * .7, 46.8, q * .7 - .3), v(c * 3.2, 43, q * 3.2), v(-q, 0, c), 2.3, .5, VEIL);
         s.bar(v(c * 3.1, 43.4, q * 3.1), v(c * 4.4, 35.4 - hash(i, 1, 9) * 3, q * 4), v(-q, 0, c), 2.9, .5, VEIL);
      }
      s.bar(v(0, 46.4, .6), v(0, 42.6, 3.4), v(1, 0, 0), 2.6, .5, VEIL);
      s.box(-1.9, 37, -1.4, 1.9, 43, 2.2, VOIDS);
      s.bar(v(-1.6, 43.2, 3), v(-2.4, 36, 3.8), v(1, 0, 0), 1.2, .5, VEIL);
      s.bar(v(1.6, 43.2, 3), v(2.6, 34.6, 3.8), v(1, 0, 0), 1.2, .5, VEIL);
      // the pole, held by nothing, and the bowl over its head
      s.bone("pole", "body", v(0, 28, 5.4));
      s.limb(v(0, 8, 6.2), v(0, 47, 5), .9, Sculpt.OLDBRASS);
      s.limb(v(0, 47, 5), v(0, 51.6, 1.6), .8, Sculpt.OLDBRASS);
      for (int i = 0; i < 3; i++) {
         s.disc(v(0, 18 + i * 9, 5.9 - i * .28), v(0, 1, 0), 1, .8, 4, Sculpt.BRASS);
      }
      s.shard(v(0, 8.6, 6.2), v(0, 3.6, 6.3), 1.1, Sculpt.OLDBRASS);
      s.disc(v(0, 51.6, 0), v(0, 1, 0), 2.2, 1, 5, Sculpt.OLDBRASS);
      s.disc(v(0, 52.6, 0), v(0, 1, 0), 3.8, 1.1, 7, Sculpt.BRASS);
      s.ring(v(0, 53.6, 0), v(0, 1, 0), 4.5, .7, 1.3, 12, Sculpt.BRASS, 0);
      s.disc(v(0, 53.3, 0), v(0, 1, 0), 3.9, .6, 6, SHEET);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .3, l = 1.6 + hash(i, 4, 4) * 4;
         s.limb(v(Math.cos(a) * 4.7, 54, Math.sin(a) * 4.7), v(Math.cos(a) * 4.9, 54 - l, Math.sin(a) * 4.9), .7, SHEET);
      }
      s.bone("flame", "pole", v(0, 53.6, 0));
      s.shard(v(0, 53.4, 0), v(0, 63, 0), 2.6, CORPSE);
      s.shard(v(.9, 53.6, .5), v(1.4, 59, .8), 1.5, GLOBE);
      s.shard(v(-.9, 53.6, -.5), v(-1.5, 58, -.6), 1.5, CORPSE);
      s.at(0, 0, 0, 180, 1);
      s.bone("body", "root", null);
      toeTag(s, v(0, 22, 6.4), 7, 47001, Floor05.KEPT);
      s.at(0, 0, 0, 0, 1);
   }

   // ---------------------------------------------------------------- the Mortician

   /** The chest of nine drawers: its foot at y, the wall side at z; drawers on both faces. Bones c0 to c8 are those on its back. */
   private static void cabinet(SculptProps s, String parent, double[] pivot, double y, double z) {
      s.bone("cabinet", parent, pivot);
      s.box(-26, y + 3, z - 9, 26, y + 53, z + 9, PEWTER);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 26 - 1.6, y + 1.6, z - 10, side * 26 + 1.6, y + 54, z + 10, ENAMEL);
         s.box(side * 27.4 - .5, y + 8, z - 6.6, side * 27.4 + .5, y + 47, z + 6.6, ENAMEL2);
         for (int f = -1; f <= 1; f += 2) {
            s.limb(v(side * 23, y + 4, z + f * 6.6), v(side * 24.4, y, z + f * 7.6), 3.2, Sculpt.OLDBRASS);
            s.box(side * 26 - 2, y + 24, z + f * 9 - 1.6, side * 26 + 2, y + 31, z + f * 9 + 1.6, Sculpt.OLDBRASS);
         }
         // what is carried on its sides
         s.limb(v(side * 28, y + 40, z - 3), v(side * 30, y + 40.4, z - 3), .9, Sculpt.OLDBRASS);
      }
      s.limb(v(29.8, y + 41, z - 3), v(29.6, y + 18, z - 3.6), 1, Sculpt.STEEL);
      s.ring(v(29.5, y + 16, z - 3.6), v(1, 0, 0), 2.4, .8, .8, 8, Sculpt.STEEL, 0);
      s.bar(v(-29.6, y + 41, z - 3), v(-30, y + 20, z - 3.4), v(0, 0, 1), 7, 1.4, SHEET);
      s.bar(v(-30.2, y + 40, z + 2), v(-30.8, y + 25, z + 2.4), v(0, 0, 1), 4, 1, SOILED);
      s.box(-28.4, y + 53, z - 11, 28.4, y + 55.4, z + 11, Sculpt.OLDBRASS);
      s.box(-27.2, y + 55.2, z - 10, 27.2, y + 57, z + 10, Sculpt.BRASS);
      s.box(-27.6, y + 2, z - 10.8, 27.6, y + 4.4, z + 10.8, Sculpt.OLDBRASS);
      // rolled linen on top, a box of cards, and a small lamp at the corner
      s.disc(v(-10, y + 60.6, z), v(1, 0, 0), 3.8, 26, 6, SHEET);
      s.disc(v(-10, y + 60.6, z), v(1, 0, 0), 4.1, 2, 6, Sculpt.LEATHER);
      s.disc(v(-3, y + 60.6, z), v(1, 0, 0), 4.1, 2, 6, Sculpt.LEATHER);
      s.box(8, y + 57, z - 5, 17, y + 61.6, z + 4, Sculpt.OAK);
      for (int i = 0; i < 6; i++) {
         s.bar(v(9 + i * 1.3, y + 60, z - .5), v(9.3 + i * 1.3, y + 63.4 + hash(i, 3, 3), z - 1), v(0, 0, 1), 7, .3, SHEET);
      }
      s.limb(v(23, y + 57, z + 6), v(23, y + 69, z + 6), .9, Sculpt.OLDBRASS);
      s.limb(v(23, y + 69, z + 6), v(23, y + 69.4, z + 11), .8, Sculpt.OLDBRASS);
      s.box(21.2, y + 61.6, z + 9.2, 24.8, y + 66.6, z + 12.8, CORPSE);
      s.box(20.6, y + 66.4, z + 8.6, 25.4, y + 67.8, z + 13.4, Sculpt.BRASS);
      s.box(20.6, y + 60.4, z + 8.6, 25.4, y + 61.8, z + 13.4, Sculpt.BRASS);
      for (int k = 0; k < 9; k++) {
         double x = (k % 3 - 1) * 16.6, h = y + 5 + (2 - k / 3) * 16;
         for (int face = 0; face < 2; face++) {
            double f = face == 0 ? -1 : 1, z0 = z + f * 9;
            s.bone(face == 0 ? "c" + k : "cabinet", "cabinet", v(x, h + 7, z));
            if (face == 0) {
               s.box(x - 7, h + 2, z - 7, x + 7, h + 3, z - 9, CORPSE);
               s.box(x - 7.2, h + 1.4, z + 4, x + 7.2, h + 6, z - 8, Sculpt.IRON);
            }
            s.box(x - 7.7, h + .4, z0 - .5 * f, x + 7.7, h + 15, z0 + 1.6 * f, (k + face) % 4 == 0 ? ENAMEL2 : ENAMEL);
            s.box(x - 6, h + 2.4, z0 + 1.5 * f, x + 6, h + 13, z0 + 2 * f, (k + face) % 4 == 0 ? ENAMEL : ENAMEL2);
            s.box(x - 2.8, h + 5, z0 + 1.8 * f, x + 2.8, h + 6.2, z0 + 3.4 * f, Sculpt.OLDBRASS);
            s.box(x - 2.2, h + 9, z0 + 1.8 * f, x + 2.2, h + 11.6, z0 + 2.4 * f, k == 4 ? VOIDS : SHEET);
         }
      }
      s.bone("cabinet", parent, null);
   }

   /** The porcelain face: a smooth oval with an empty card slot. Its middle at y, its back at z. */
   private static void face(SculptProps s, double y, double z, double size, boolean lit) {
      double[] wide = {2.2, 3.3, 3.9, 4.1, 4, 3.6, 2.7, 1.5};
      for (int i = 0; i < 8; i++) {
         double low = y + (i - 4) * 1.75 * size, bulge = 1.9 - Math.abs(i - 3.4) * .42;
         s.box(-wide[i] * size, low, z, wide[i] * size, low + 1.82 * size, z + bulge * size, PORCELAIN);
      }
      // the slot, in a brass holder as on every drawer, and a crack mended with brass
      s.box(-3 * size, y + 1.1 * size, z + 1.4 * size, 3 * size, y + 3.7 * size, z + 2.25 * size, Sculpt.BRASS);
      s.box(-2.5 * size, y + 1.6 * size, z + 1.5 * size, 2.5 * size, y + 3.2 * size, z + 2.4 * size, VOIDS);
      s.bar(v(1.2 * size, y - .4 * size, z + 1.85 * size), v(2.6 * size, y - 4.2 * size, z + 1.3 * size), v(1, 0, 0), .35 * size, .5 * size, Sculpt.GOLD);
      s.bar(v(2 * size, y - 2.4 * size, z + 1.6 * size), v(3.4 * size, y - 2 * size, z + 1.2 * size), v(0, 1, 0), .3 * size, .5 * size, Sculpt.GOLD);
   }

   /** The long steel hook for the high rows, held upright at the hand. */
   private static void hook(SculptProps s, String parent, double[] at) {
      double x = at[0], y = at[1], z = at[2];
      s.bone("hook", parent, at);
      s.limb(v(x, y - 24, z), v(x, y + 62, z), 1.5, Sculpt.STEEL);
      s.limb(v(x, y - 5, z), v(x, y + 7, z), 2.1, Sculpt.LEATHER);
      for (double d : new double[] {-24, -6, 8, 44, 60}) {
         s.disc(v(x, y + d, z), v(0, 1, 0), 1.6, 1.2, 4, Sculpt.OLDBRASS);
      }
      s.shard(v(x, y - 24, z), v(x, y - 29, z), 1.6, Sculpt.STEEL);
      double[] last = v(x, y + 61, z);
      double[][] bend = {v(x, y + 66, z + 1), v(x, y + 69.4, z + 5), v(x, y + 69, z + 10), v(x, y + 65, z + 13), v(x, y + 59.6, z + 13)};
      for (int i = 0; i < bend.length; i++) {
         s.limb(last, bend[i], 2 - i * .22, Sculpt.STEEL);
         last = bend[i];
      }
      s.shard(v(x, y + 60.6, z + 13), v(x, y + 55.4, z + 11.4), 1.1, Sculpt.STEEL);
      // a second, short prong, for card slots
      s.limb(v(x, y + 52, z), v(x, y + 54, z - 5), 1.1, Sculpt.STEEL);
      smallTag(s, x + .4, y + 49, z + 1.2, 5, .6);
      smallTag(s, x - .8, y + 47, z - 1.4, 4.4, -.5);
   }

   private static void loaded(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         s.bone("leg" + n, "root", v(side * 8, 20, 0));
         s.limb(v(side * 8, 21, 0), v(side * 9, 10, 3), 10, WAXDARK);
         s.bone("shin" + n, "leg" + n, v(side * 9, 11, 3));
         s.limb(v(side * 9, 11.4, 3), v(side * 9.4, 2, 0), 8.4, WAX);
         s.bar(v(side * 9.2, 9, 1.6), v(side * 9.3, 4, .8), v(1, 0, 0), 9.4, 9, Sculpt.LEATHER);
         s.box(side * 9.4 - 5, 0, -5, side * 9.4 + 5, 4, 8.6, Sculpt.LEATHER);
         s.box(side * 9.4 - 4.4, .1, 8.4, side * 9.4 + 4.4, 2.8, 11, Sculpt.HOOD);
         s.box(side * 9.4 - 5.3, 5.4, -4.4, side * 9.4 + 5.3, 6.6, 6.2, Sculpt.OLDBRASS);
      }
      s.bone("body", "root", v(0, 21, 0));
      s.bar(v(0, 18, -1), v(0, 30, 2), v(1, 0, 0), 25, 17, WAXDARK);
      s.bar(v(0, 27, 1), v(0, 42, 7), v(1, 0, 0), 29, 17, WAX);
      s.bar(v(0, 38, 3), v(0, 46, 6), v(1, 0, 0), 34, 14, WAX);
      // the shawl: three layers of waxed cloth, each with its own fall
      for (int layer = 0; layer < 3; layer++) {
         for (int i = 0; i < 9; i++) {
            double a = Math.PI * (.02 + .96 * i / 8), c = Math.cos(a), q = Math.sin(a), low = 26 + layer * 5 + hash(i, layer, 3) * 4;
            double r = 17.6 - layer * 1.6;
            s.bar(v(c * (9 - layer), 47.6 - layer * .4, 5 + q * (3 + layer * .5)), v(c * r, low + (1 - q) * 3, 5 + q * (9.6 + layer * 1.3)), v(-q, 0, c), 7.4 - layer * .8, .9, layer == 1 ? WAXDARK : layer == 2 ? VEIL : WAX);
         }
      }
      // apronless: a skirt of heavy panels
      s.bone("skirt", "body", v(0, 26, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14 + .22, c = Math.cos(a), q = Math.sin(a), low = 5.4 + 4 * hash(i, 3, 1);
         s.bar(v(c * 12, 28, q * 8.4 + .6), v(c * 17.4, low, q * 13.4 + .6), v(-q, 0, c), 7.6, 1, i % 3 == 0 ? WAX : WAXDARK);
      }
      // the belt, and forty tags on it
      s.bone("body", "root", null);
      s.box(-14.4, 26, -8.4, 14.4, 29, 10.6, Sculpt.LEATHER);
      s.box(-3, 25.4, 10.2, 3, 29.8, 11.8, Sculpt.BRASS);
      s.box(-1.9, 26.4, 11.5, 1.9, 28.8, 12.3, VOIDS);
      for (int quarter = 0; quarter < 4; quarter++) {
         double qa = Math.PI / 2 * quarter + Math.PI / 4;
         s.bone("tags" + quarter, "body", v(Math.cos(qa) * 14, 27, Math.sin(qa) * 10));
         for (int i = 0; i < 10; i++) {
            double a = Math.PI / 2 * (quarter + (i + .3) / 10), c = Math.cos(a), q = Math.sin(a), low = i % 2 * 4.4 + hash(i, quarter, 6) * 1.4;
            s.limb(v(c * 14.6, 27, q * 10.4 + .9), v(c * 16.4, 23.6 - low, q * 12 + .9), .35, SHEET);
            s.bar(v(c * 16.3, 24 - low, q * 12 + .9), v(c * 17.4, 17.6 - low, q * 13.2 + .9), v(-q, 0, c), 3.7, .55, i % 5 == 2 ? Sculpt.GOLD : i % 3 == 0 ? Sculpt.OLDBRASS : Sculpt.BRASS);
         }
      }
      // straps over the chest, and the mallet at the hip
      s.bone("straps", "body", v(0, 40, 0));
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 9, 48.4, 2), v(side * 10.6, 40, 15.6), v(1, 0, 0), 4, 1.2, Sculpt.LEATHER);
         s.bar(v(side * 10.6, 40.6, 15.6), v(side * 12.6, 28, 12), v(1, 0, 0), 4, 1.2, Sculpt.LEATHER);
         s.bar(v(side * 9, 48, 2.6), v(side * 9.6, 49.6, -9), v(1, 0, 0), 4.2, 1.2, Sculpt.LEATHER);
         s.box(side * 11 - 2.8, 36.6, 15, side * 11 + 2.8, 40.4, 16.8, Sculpt.BRASS);
      }
      s.bar(v(-10.8, 34.6, 14.8), v(10.8, 34.2, 14.8), v(0, 1, 0), 2.6, 1.1, Sculpt.LEATHER);
      s.bone("mallet", "body", v(-14, 25, 6));
      s.limb(v(-15.4, 26, 6), v(-17.6, 11, 7), 1.4, Sculpt.OAK);
      s.limb(v(-20.4, 11.4, 5.2), v(-15, 10.6, 9.4), 5, Sculpt.SPRUCE);
      s.limb(v(-20.8, 11.5, 4.8), v(-19.6, 11.3, 5.8), 5.5, Sculpt.OLDBRASS);
      s.bone("head", "body", v(0, 44, 9));
      s.bar(v(0, 43, 6), v(0, 47.6, 14), v(1, 0, 0), 8, 7, WAXDARK);
      s.bar(v(0, 44, 13.6), v(0, 56, 14), v(1, 0, 0), 9.4, 9, WAXDARK);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (-.12 + 1.24 * i / 8), c = Math.cos(a), q = -Math.sin(a);
         s.bar(v(c * 2.4, 58.4, 13.4 + q * 2.4), v(c * 6, 53, 13.8 + q * 5.6), v(-q, 0, c), 3.4, .9, VEIL);
         s.bar(v(c * 5.9, 53.6, 13.8 + q * 5.5), v(c * 7.4, 41 - hash(i, 6, 6) * 4, 13 + q * 7.4), v(-q, 0, c), 4, .9, VEIL);
      }
      face(s, 50, 18, 1, false);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         double[] sh = v(side * 16, 43, 5), el = v(side * 23.6, 31, 5), wr = side < 0 ? v(-22, 22, 15) : v(24.6, 30.6, 18);
         s.bone("arm" + n, "body", sh);
         s.limb(sh, el, 8, WAX);
         s.bar(v(side * 13, 47.4, 5), v(side * 20.6, 40, 5), v(0, 0, 1), 12, 2.4, VEIL);
         s.bar(mix(sh, el, .2), v(side * 24, 28.6, 5), v(0, 0, 1), 9.6, 6.4, WAXDARK);
         s.bone("fore" + n, "arm" + n, el);
         s.limb(el, wr, 6, WAX);
         s.limb(mix(el, wr, .2), mix(el, wr, .5), 7.2, WAXDARK);
         s.limb(mix(el, wr, .72), mix(el, wr, .84), 6.8, Sculpt.LEATHER);
         double[] d = Sculpt.norm(Sculpt.sub(wr, el));
         hand(s, wr, v(wr[0] + d[0] * 5, wr[1] + d[1] * 5, wr[2] + d[2] * 5), 4.4, WAXDARK);
         if (side > 0) {
            hook(s, "foreR", v(25.6, 30, 23));
         }
      }
      cabinet(s, "body", v(0, 30, -8), 26, -18);
   }

   private static void unloaded(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         s.bone("leg" + n, "root", v(side * 2.8, 46, 0));
         s.limb(v(side * 2.8, 46, 0), v(side * 3, 24, 1), 4, WAXDARK);
         s.limb(v(side * 3, 24.6, 1), v(side * 3, 2, 0), 3, WAXDARK);
         s.box(side * 3 - 1.8, 0, -2, side * 3 + 1.8, 2.4, 6, Sculpt.LEATHER);
      }
      s.bone("body", "root", v(0, 46, 0));
      s.bar(v(0, 44, 0), v(0, 60, -.6), v(1, 0, 0), 8, 6, WAX);
      s.bar(v(0, 58, -.6), v(0, 74, 0), v(1, 0, 0), 12, 7, WAX);
      s.bar(v(-9, 73, 0), v(9, 73, 0), v(0, 0, 1), 6.4, 4, WAX);
      // the marks the straps have left
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 5.4, 75.4, 1), v(side * 4.6, 58, 3.4), v(1, 0, 0), 2.6, .7, Sculpt.LEATHER);
         s.bar(v(side * 4.6, 60, 3.3), v(side * 7, 52, 3.8), v(1, 0, 0), 1.6, .5, Sculpt.LEATHER);
      }
      for (int i = 0; i < 7; i++) {
         s.box(-3.8 + hash(i, 1, 2) * .5, 47 + i * 1.9, 2.4, 3.8 - hash(i, 2, 2) * .5, 48 + i * 1.9, 3.7 + i % 2 * .15, WAXDARK);
      }
      // a robe that falls straight to the ground
      for (int part = 0; part < 4; part++) {
         double pa = Math.PI / 2 * part + Math.PI / 4;
         s.bone("robe" + part, "body", v(Math.cos(pa) * 4.6, 50, Math.sin(pa) * 3.6));
         for (int i = 0; i < 5; i++) {
            double a = Math.PI / 2 * (part + (i + .5) / 5), c = Math.cos(a), q = Math.sin(a), low = .8 + 4 * hash(i, part, 8);
            s.bar(v(c * 4.8, 52, q * 3.9), v(c * 6.8, 26, q * 6), v(-q, 0, c), 2.8, .7, (i + part) % 3 == 0 ? VEIL : WAX);
            s.bar(v(c * 6.7, 27, q * 5.9), v(c * 10.4, low, q * 9.6), v(-q, 0, c), 4, .7, (i + part) % 4 == 0 ? VEIL : WAX);
            if (i % 2 == 0) {
               s.bar(v(c * 10, low + 6.4, q * 9.4), v(c * 11, low + 1, q * 10.6), v(-q, 0, c), 2.6, .5, i == 0 ? Sculpt.GOLD : Sculpt.BRASS);
               s.limb(v(c * 8.6, low + 11, q * 8), v(c * 10, low + 6.4, q * 9.4), .3, SHEET);
            }
         }
      }
      s.bone("head", "body", v(0, 75, 0));
      s.limb(v(0, 73, -.4), v(0, 80, 1), 3.6, WAXDARK);
      s.bar(v(0, 77, .6), v(0, 88, .2), v(1, 0, 0), 7, 7, WAXDARK);
      face(s, 82.6, 3.4, .92, true);
      s.bone("slot", "head", v(0, 84.8, 5));
      s.box(-2.2, 84.2, 4.9, 2.2, 85.4, 5.75, CORPSE);
      s.bone("head", "body", null);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (-.14 + 1.28 * i / 8), c = Math.cos(a), q = -Math.sin(a);
         s.bar(v(c * .8, 92.4, q * .8 - .6), v(c * 4.6, 86.6, q * 4.4 + .4), v(-q, 0, c), 2.8, .7, VEIL);
         s.bar(v(c * 4.5, 87.2, q * 4.3 + .4), v(c * 6.4, 72 - hash(i, 6, 7) * 5, q * 6 + .2), v(-q, 0, c), 3.5, .7, VEIL);
      }
      // the veil, three blocks of it, trailing
      double[][] fall = {v(0, 86, -4.6), v(0, 58, -8), v(0, 26, -13), v(0, 4, -26), v(0, 1.4, -48)};
      for (int k = 0; k < 4; k++) {
         s.bone("veil" + k, k == 0 ? "body" : "veil" + (k - 1), fall[k]);
         for (int i = 0; i < 5; i++) {
            double x = (i - 2) * (2.3 + k * .75), x2 = (i - 2) * (2.3 + (k + 1) * .75), w = 2.7 + k * .85, dz = Math.abs(i - 2) * .7;
            double[] to = v(x2, fall[k + 1][1] + (k == 3 ? hash(i, 5, 5) * 1.4 : 0), fall[k + 1][2] + dz + (k == 3 ? hash(i, 7, 5) * 10 : 0));
            s.bar(v(x, fall[k][1], fall[k][2] + dz), to, v(1, 0, 0), w, .5 + i % 2 * .1, i % 2 == 0 ? VEIL : WAX);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         double[] sh = v(side * 9, 73, 0), el = v(side * 12, 47, -1), wr = v(side * 11.4, 22, 3);
         s.bone("arm" + n, "body", sh);
         s.disc(sh, v(1, 0, 0), 3, 3.4, 5, WAX);
         s.limb(sh, el, 3.6, WAX);
         s.bar(mix(sh, el, .1), mix(sh, el, .7), v(0, 0, 1), 5.6, 2.8, VEIL);
         s.bone("fore" + n, "arm" + n, el);
         s.disc(el, v(1, 0, 0), 2, 2.8, 4, WAXDARK);
         s.limb(el, wr, 2.7, WAX);
         s.bar(mix(el, wr, .05), mix(el, wr, .6), v(0, 0, 1), 4.4, 2.2, WAXDARK);
         s.bar(mix(el, wr, .3), v(side * 12.6, 24, -4), v(0, 0, 1), 3.4, .5, VEIL);
         hand(s, wr, v(side * 11, 14, 5), 4.4, PORCELAIN);
         if (side > 0) {
            hook(s, "foreR", v(11.6, 17, 6.4));
         }
      }
      s.bone("body", "root", null);
      toeTag(s, v(0, 71, 4.4), 7, 2, Floor05.KEPT);
   }
}
