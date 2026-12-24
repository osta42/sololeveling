package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Floor18City.House;
import com.sololeveling.Sculpt.Mat;
import java.util.ArrayList;
import java.util.List;

/** What is carved in the Sleeping City: the fittings of its houses, its windows, its sleepers, and the thing under the cloth. The creatures are in {@link Floor18Bodies}. */
final class Floor18Shapes {
   static final Mat ROSE = mat(Sculpt.CLOTH, 1.4, 0, 0xffb59a, 0xffc2a8, 0xf5a688), MOONLIT = mat(Sculpt.GLOW, 3, 0, 0xdfe6ff), NIGHTLIGHT = mat(Sculpt.GLOW, 3, 0, 0xffb59a), WARN = mat(Sculpt.GLOW, 2, 0, 0xff7a1e),
      STARS = mat(Sculpt.GLOW, 3, 0, 0xe6e9ff), PLUM = mat(Sculpt.CLOTH, 0, 0, 0x5a2a52, 0x4d2247, 0x68335f), PLUMDARK = mat(Sculpt.CLOTH, 0, 0, 0x3f1b3b, 0x371634, 0x482143), DOORWOOD = mat(Sculpt.PLANK, 0, 0, 0x4d3320, 0x41291a, 0x5a3d27),
      IVY = mat(Sculpt.CLOTH, 0, 0, 0x3f5d48, 0x35503d, 0x4a6b54), POT = mat(Sculpt.ROCK, 0, 0, 0x9a5b43, 0x8b4f3a, 0xa8674d), IRONWORK = mat(Sculpt.METAL, 0, 0, 0x2b2d36, 0x24262e, 0x353843), ROPE = mat(Sculpt.CLOTH, 0, 0, 0xb9ab8f, 0xa99b80),
      CREAM = mat(Sculpt.CLOTH, 0, 0, 0xe3dccb, 0xd6cebc, 0xeee8da), SLATE = mat(Sculpt.TILE, 0, 0, 0x3a3d4c, 0x333645, 0x434759), FARWALL = mat(Sculpt.BRICK, 0, 0, 0x5d6280, 0x676c8c, 0x545975), GLINT = mat(Sculpt.GLOW, 1, 0, 0xbccaf0),
      CASTLE = mat(Sculpt.BRICK, 0, 0, 0x3b3c4a, 0x343542, 0x454656), CASTLEROOF = mat(Sculpt.TILE, 0, 0, 0x2b2c3a, 0x252633, 0x333444), CRAG = mat(Sculpt.ROCK, 0, 0, 0x5b5b63, 0x4e4e57, 0x67676f), WARM = mat(Sculpt.GLOW, 3, 0, 0xffc477),
      AMETHYSTLINE = mat(Sculpt.GLOW, .8, 0, 0x9a68e0), SPARK = mat(Sculpt.GLOW, 4, 0, 0xffd86a), LENS = mat(Sculpt.GLOW, .6, 0, 0x2a2650), PAPER = mat(Sculpt.GLOW, 1, 0, 0xb9c0dc), GRAIN = mat(Sculpt.GLOW, 4, 0, 0xffffff),
      CANALINK = mat(Sculpt.GLOW, .6, 0, 0x141030), GREENROOF = mat(Sculpt.TILE, 0, 0, 0x3d5f5c, 0x355451, 0x476b67);
   /** The quilts' and the doors' soft colours. */
   static final Mat[] QUILTS = {cloth(0xc58a97), cloth(0x8ba3c9), cloth(0xa3b894), cloth(0xd0b184), cloth(0xa892c4), cloth(0xd8cdbb)};
   private static final Mat[] DOORS = {cloth(0x5a7186), cloth(0x7b4e5c), cloth(0x58705e), cloth(0x8a7146), cloth(0x5d5380)};

   private Floor18Shapes() {
   }

   static Mat cloth(int hex) {
      return mat(Sculpt.CLOTH, 0, 0, hex, shade(hex, 0.9), shade(hex, 1.08));
   }

   static int shade(int hex, double by) {
      return (int)Math.min(255, (hex >> 16 & 255) * by) << 16 | (int)Math.min(255, (hex >> 8 & 255) * by) << 8 | (int)Math.min(255, (hex & 255) * by);
   }

   // ---------------------------------------------------------------- the streets' fittings

   private static List<double[]> lamps;

   /** Where the street lamps stand: x, the ground's y, z. */
   static synchronized List<double[]> lamps() {
      if (lamps != null) {
         return lamps;
      }
      Floor18City city = Floor18City.get();
      List<double[]> all = new ArrayList<>();
      for (Floor18City.Street s : Floor18City.STREETS) {
         double left = 5;
         int side = 1;
         for (int i = 1; i < s.line().length; i++) {
            double ax = s.line()[i - 1][0], az = s.line()[i - 1][1], bx = s.line()[i][0], bz = s.line()[i][1], len = Math.hypot(bx - ax, bz - az), dx = (bx - ax) / len, dz = (bz - az) / len;
            for (; left < len; left += s.main() ? 12 : 19) {
               side = -side;
               lamp(city, all, ax + dx * left - dz * side * (s.half() - 0.7), az + dz * left + dx * side * (s.half() - 0.7));
            }
            left -= len;
         }
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         lamp(city, all, Math.cos(a) * 21, Floor18City.SQUARE_Z + Math.sin(a) * 21);
      }
      lamp(city, all, -57, -16);
      lamp(city, all, -31, -16);
      lamp(city, all, -57, 8);
      return lamps = all;
   }

   private static void lamp(Floor18City city, List<double[]> all, double x, double z) {
      int bx = (int)Math.round(x), bz = (int)Math.round(z);
      if (!city.street(bx, bz) || city.court(bx, bz) || Floor18City.canal(bx, bz) < 1 || bz > 56) {
         return;
      }
      for (double[] o : all) {
         if (Math.hypot(o[0] - bx, o[2] - bz) < 8) {
            return;
         }
      }
      all.add(new double[] {bx, Floor18City.level(bx, bz), bz});
   }

   /** One lamp post, four and a half high, in blocks. */
   private static void post(SculptProps s, double x, double y, double z, double turn, double scale) {
      s.at(x, y, z, turn, 16 * scale);
      s.disc(v(0, .12, 0), v(0, 1, 0), .34, .24, 4, IRONWORK);
      s.disc(v(0, .42, 0), v(0, 1, 0), .2, .4, 3, IRONWORK);
      s.limb(v(0, .5, 0), v(0, 3.5, 0), .13, IRONWORK);
      s.disc(v(0, 1.5, 0), v(0, 1, 0), .14, .12, 3, Sculpt.OLDBRASS);
      s.limb(v(-.42, 3.25, 0), v(.42, 3.25, 0), .07, IRONWORK);
      s.disc(v(0, 3.55, 0), v(0, 1, 0), .24, .1, 4, Sculpt.OLDBRASS);
      s.disc(v(0, 3.92, 0), v(0, 1, 0), .2, .62, 4, MOONLIT);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + Math.PI / 2 * i;
         s.limb(v(Math.cos(a) * .22, 3.55, Math.sin(a) * .22), v(Math.cos(a) * .3, 4.28, Math.sin(a) * .3), .05, IRONWORK);
      }
      s.disc(v(0, 4.32, 0), v(0, 1, 0), .36, .1, 4, IRONWORK);
      s.disc(v(0, 4.46, 0), v(0, 1, 0), .22, .2, 3, IRONWORK);
      s.limb(v(0, 4.5, 0), v(0, 4.8, 0), .07, Sculpt.OLDBRASS);
   }

   static double turn(House h) {
      return h.face == Floor18City.S ? 0 : h.face == Floor18City.E ? 90 : h.face == Floor18City.N ? 180 : 270;
   }

   static void hall(SculptProps s) {
      Floor18City city = Floor18City.get();
      int n = 0;
      for (double[] p : lamps()) {
         s.bone("lamp" + n++, "root", v(0, 0, 0));
         post(s, p[0], p[1], p[2], hash((int)p[0], 1, (int)p[2]) * 90, 1);
      }
      // beyond the ends of the streets the lamps go on, smaller and smaller, into the dark
      for (int i = 0; i < 9; i++) {
         double k = Math.pow(.82, i), off = 6 + 9 * i + i * i * .6;
         s.blocksAt(0, 0, 0, 0);
         s.bone("beyond" + i % 3, "root", v(0, 0, 0));
         post(s, -85 - off, -.4 * i, -8 + (i % 2 == 0 ? -4 : 4) * k, 0, k);
         post(s, 84 + off, .5 * i, -22 + (i % 2 == 0 ? 4 : -4) * k, 0, k);
         post(s, (i % 2 == 0 ? 5 : -5) * k, 8 + 1.6 * i, -87 - off, 0, k);
      }
      s.blocksAt(0, 0, 0, 0);
      s.bone("kerbs", "root", v(0, 0, 0));
      for (int i = 0; i < 4; i++) {
         for (int q = -1; q <= 1; q += 2) {
            double t = .1 + .05 * i;
            s.box(-82 - i - t, 1.02 + (i == 3 ? .5 : 0), -8 + q * 5 - t, -82 - i + t, 1.1 + (i == 3 ? .5 : 0), -8 + q * 5 + t, WARN);
            s.box(81 + i - t, 1.02 + (i == 3 ? .5 : 0), -22 + q * 5 - t, 81 + i + t, 1.1 + (i == 3 ? .5 : 0), -22 + q * 5 + t, WARN);
            s.box(q * 6 - t, 9.02 + (i == 3 ? .5 : 0), -83 - i - t, q * 6 + t, 9.1 + (i == 3 ? .5 : 0), -83 - i + t, WARN);
         }
      }
      for (House h : city.houses) {
         s.blocksAt(0, 0, 0, 0);
         if (h.near) {
            fittings(s, h);
         }
         windows(s, h);
      }
      tower(s);
      boats(s);
      far(s);
   }

   /** Carved things on the front of one house; no two have the same. */
   private static void fittings(SculptProps s, House h) {
      s.bone("house" + h.id, "root", v(0, 0, 0));
      double t = turn(h);
      int jet = h.jetty ? 1 : 0;
      int door = h.door();
      if (door >= 0) {
         // a carved door in a frame, with no handle on it
         s.blocksAt(h.px(door, 0), 0, h.pz(door, 0), t);
         Mat paint = DOORS[(int)(h.chance(30) * DOORS.length)];
         s.box(-.46, 0, -.42, .46, 1.96, -.3, paint);
         for (int i = 0; i < 2; i++) {
            for (int q = -1; q <= 1; q += 2) {
               s.box(q * .22 - .15, .16 + i * .92, -.31, q * .22 + .15, .86 + i * .92, -.25, DOORWOOD);
               s.box(q * .22 - .09, .24 + i * .92, -.27, q * .22 + .09, .78 + i * .92, -.21, paint);
            }
         }
         s.box(-.5, 0, .1, -.38, 2, .56, DOORWOOD);
         s.box(.38, 0, .1, .5, 2, .56, DOORWOOD);
         s.box(-.62, 1.92, .46, .62, 2.1, .74, Sculpt.PALE);
         s.bar(v(-.6, 2.1, .62), v(0, 2.42, .62), v(0, 0, 1), .3, .1, Sculpt.PALE);
         s.bar(v(.6, 2.1, .62), v(0, 2.42, .62), v(0, 0, 1), .3, .1, Sculpt.PALE);
      }
      double pick = h.chance(31);
      int far = door < 0 ? h.wide - 1 : door < h.wide / 2 ? h.wide - 1 : 0;
      if (h.shop) {
         // striped cloth over the shop window
         double c0 = door < h.wide / 2 ? door + 2 : 1, c1 = door < h.wide / 2 ? h.wide - 2 : door - 2, len = c1 - c0 + 1.4;
         s.blocksAt(h.px((c0 + c1) / 2, 0), 0, h.pz((c0 + c1) / 2, 0), t);
         int stripes = (int)Math.round(len / .55);
         Mat colour = QUILTS[(int)(h.chance(32) * 5)];
         for (int i = 0; i < stripes; i++) {
            double x = -len / 2 + (i + .5) * len / stripes;
            s.bar(v(x, 3.35, .52), v(x, 2.62, 1.85), v(1, 0, 0), len / stripes, .07, i % 2 == 0 ? colour : CREAM);
            s.box(x - len / stripes / 2 + .02, 2.34 + (i % 2) * .05, 1.82, x + len / stripes / 2 - .02, 2.62, 1.88, i % 2 == 0 ? colour : CREAM);
         }
         s.limb(v(-len / 2, 2.62, 1.84), v(len / 2, 2.62, 1.84), .06, IRONWORK);
         s.limb(v(-len / 2, 2.6, .5), v(-len / 2, 2.62, 1.84), .05, IRONWORK);
         s.limb(v(len / 2, 2.6, .5), v(len / 2, 2.62, 1.84), .05, IRONWORK);
         wares(s, h, len);
      }
      if (h.shop || pick < .4) {
         sign(s, h, far, jet, t);
      }
      if (pick > .3) {
         // flower boxes under the windows of the first floor
         for (int u : h.windows()) {
            if (h.oriel || h.chance(40 + u) < .35) {
               continue;
            }
            s.blocksAt(h.px(u, -jet), 4, h.pz(u, -jet), t);
            s.box(-.62, .98, .54, .62, 1.24, .96, DOORWOOD);
            for (int i = 0; i < 6; i++) {
               double x = -.5 + i * .2, y = 1.3 + .22 * hash(h.id, i, u);
               s.bar(v(x, 1.2, .74), v(x + .12 * (hash(i, h.id, 3) - .5), y, .8 + .16 * hash(i, u, 4)), v(1, 0, 0), .16, .1, IVY);
               s.box(x - .06, y - .02, .74 + .1 * (i % 2), x + .06, y + .1, .86 + .1 * (i % 2), QUILTS[(i + h.id) % 5]);
            }
            s.bar(v(.4, 1.1, .97), v(.46, .5 + .3 * hash(h.id, u, 5), 1.02), v(1, 0, 0), .2, .06, IVY);
         }
      }
      if (h.chance(33) < .4) {
         // a rainpipe that ends in a dragon's mouth
         int u = far;
         s.blocksAt(h.px(u, 0), 0, h.pz(u, 0), t);
         double x = u == 0 ? -.3 : .3;
         for (int i = 0; i < h.high(); i += 2) {
            double z = i >= 4 ? .62 + jet : .62;
            s.limb(v(x, Math.max(.7, i), z), v(x, i + 2 - (i + 2 == h.high() ? .3 : 0), z), .15, Sculpt.OLDBRASS);
            s.disc(v(x, i + 1.9, z), v(0, 1, 0), .13, .1, 3, Sculpt.OLDBRASS);
         }
         if (jet > 0) {
            s.limb(v(x, 4, .62), v(x, 4, 1.62), .15, Sculpt.OLDBRASS);
         }
         s.limb(v(x, .72, .62), v(x, .42, .98), .19, Sculpt.OLDBRASS);
         s.box(x - .1, .42, .9, x + .1, .52, 1.2, Sculpt.OLDBRASS);
         s.box(x - .08, .28, .9, x + .08, .35, 1.14, Sculpt.OLDBRASS);
         s.limb(v(x - .08, .52, .92), v(x - .14, .72, .8), .05, Sculpt.OLDBRASS);
         s.limb(v(x + .08, .52, .92), v(x + .14, .72, .8), .05, Sculpt.OLDBRASS);
      }
      if (h.chance(34) < .38 && !h.shop) {
         ivy(s, h, far, t, jet);
      }
      if (h.chance(35) < .3) {
         cat(s, h, jet, t);
      }
      if (h.chance(36) < .5 && door >= 0) {
         // a hook with a small dead lantern beside the door
         s.blocksAt(h.px(door, 0), 0, h.pz(door, 0), t);
         double x = door < h.wide / 2 ? .8 : -.8;
         s.limb(v(x, 2.5, .5), v(x, 2.62, .95), .06, IRONWORK);
         s.limb(v(x, 2.62, .95), v(x, 2.4, .95), .04, IRONWORK);
         s.disc(v(x, 2.36, .95), v(0, 1, 0), .15, .07, 3, IRONWORK);
         s.disc(v(x, 2.17, .95), v(0, 1, 0), .1, .3, 3, CREAM);
         s.disc(v(x, 2, .95), v(0, 1, 0), .14, .06, 3, IRONWORK);
         s.box(x - .24, 0, .62, x - .2, .2, .9, IRONWORK);
         s.box(x + .1, 0, .62, x + .14, .2, .9, IRONWORK);
         s.box(x - .24, .17, .73, x + .14, .22, .77, IRONWORK);
      }
      // pots on the chimney
      s.blocksAt(Math.round(h.cx), Math.floor(h.cy), Math.round(h.cz), 0);
      s.disc(v(0, .05, 0), v(0, 1, 0), .42, .12, 4, Sculpt.PALE);
      s.disc(v(0, .32, 0), v(0, 1, 0), .2, .5, 4, POT);
      s.disc(v(0, .58, 0), v(0, 1, 0), .25, .1, 4, POT);
   }

   /** In the shop window, on a shelf. */
   private static void wares(SculptProps s, House h, double len) {
      int kind = (int)(h.chance(37) * 4);
      for (int i = 0; i < 4; i++) {
         double x = -len / 2 + .5 + i * (len - 1) / 3, y = 1.02;
         switch (kind) {
            case 0 -> {
               // hats on stands
               s.limb(v(x, y, -.3), v(x, y + .5 + .2 * (i % 2), -.3), .05, IRONWORK);
               s.disc(v(x, y + .55 + .2 * (i % 2), -.3), v(0, 1, .2), .3, .05, 5, QUILTS[i]);
               s.disc(v(x, y + .68 + .2 * (i % 2), -.3), v(0, 1, .2), .16, .24, 4, QUILTS[i]);
            }
            case 1 -> {
               s.box(x - .26, y, -.45, x + .26, y + .2, -.2, mat(Sculpt.CLOTH, 0, 0, 0xb98a55, 0xa87b49));
               s.box(x - .18, y + .18, -.42, x + .18, y + .3, -.24, mat(Sculpt.CLOTH, 0, 0, 0xc99a63, 0xb98a55));
            }
            case 2 -> {
               // clocks without hands
               s.box(x - .16, y, -.42, x + .16, y + .5, -.24, DOORWOOD);
               s.disc(v(x, y + .52, -.3), v(0, 0, 1), .24, .14, 5, Sculpt.BRASS);
               s.disc(v(x, y + .52, -.24), v(0, 0, 1), .18, .1, 5, CREAM);
            }
            default -> {
               s.disc(v(x, y + .2, -.3), v(0, 1, 0), .16, .4, 4, QUILTS[(i + 2) % 5]);
               s.disc(v(x, y + .45, -.3), v(0, 1, 0), .1, .14, 3, Sculpt.BRASS);
            }
         }
      }
   }

   /** A sign on an iron arm: a picture and no words. */
   private static void sign(SculptProps s, House h, int u, int jet, double t) {
      s.blocksAt(h.px(u, -jet), h.jetty ? 3.5 : 2.6, h.pz(u, -jet), t);
      s.limb(v(0, 1.2, .5), v(0, 1.2, 1.9), .08, IRONWORK);
      s.limb(v(0, .6, .5), v(0, 1.18, 1.3), .05, IRONWORK);
      s.ring(v(0, .98, .72), v(1, 0, 0), .16, .04, .05, 6, IRONWORK, 0);
      s.disc(v(0, 1.2, 1.95), v(0, 0, 1), .08, .1, 3, Sculpt.BRASS);
      s.limb(v(0, 1.2, .85), v(0, .98, .85), .03, IRONWORK);
      s.limb(v(0, 1.2, 1.65), v(0, .98, 1.65), .03, IRONWORK);
      Mat board = DOORS[(int)(h.chance(38) * 5)], gold = Sculpt.GOLD;
      s.box(-.05, .1, .74, .05, .98, 1.76, board);
      s.box(-.07, .04, .7, .07, .12, 1.8, Sculpt.OLDBRASS);
      s.box(-.07, .94, .7, .07, 1.01, 1.8, Sculpt.OLDBRASS);
      double c = 1.25;
      switch ((int)(h.chance(39) * 5)) {
         case 0 -> {
            // fish
            s.box(-.09, .42, c - .26, .09, .66, c + .16, gold);
            s.box(-.085, .47, c + .14, .085, .61, c + .3, gold);
            s.bar(v(0, .54, c - .24), v(0, .72, c - .42), v(1, 0, 0), .17, .1, gold);
            s.bar(v(0, .54, c - .24), v(0, .36, c - .42), v(1, 0, 0), .17, .1, gold);
         }
         case 1 -> {
            // boot
            s.box(-.09, .4, c - .2, .09, .82, c + .02, gold);
            s.box(-.1, .28, c - .22, .1, .46, c + .28, gold);
         }
         case 2 -> {
            // key
            s.ring(v(0, .72, c), v(1, 0, 0), .14, .06, .18, 7, gold, 0);
            s.box(-.08, .24, c - .04, .08, .6, c + .04, gold);
            s.box(-.08, .26, c + .02, .08, .34, c + .18, gold);
         }
         case 3 -> {
            // scissors
            s.bar(v(0, .3, c - .16), v(0, .82, c + .14), v(1, 0, 0), .17, .07, gold);
            s.bar(v(0, .3, c + .16), v(0, .82, c - .14), v(1, 0, 0), .18, .07, gold);
            s.ring(v(0, .28, c - .18), v(1, 0, 0), .09, .04, .16, 6, gold, 0);
            s.ring(v(0, .28, c + .18), v(1, 0, 0), .09, .04, .16, 6, gold, 0);
         }
         default -> {
            // a hat
            s.box(-.1, .36, c - .32, .1, .44, c + .32, gold);
            s.box(-.09, .42, c - .18, .09, .76, c + .18, gold);
            s.bar(v(0, .46, c + .16), v(0, .86, c + .32), v(1, 0, 0), .2, .06, CREAM);
         }
      }
   }

   private static void ivy(SculptProps s, House h, int u, double t, int jet) {
      s.blocksAt(h.px(u, 0), 0, h.pz(u, 0), t);
      double way = u == 0 ? 1 : -1;
      double[] last = v(-way * .3, 0, .56);
      for (int i = 0; i < 6; i++) {
         double[] next = v(-way * .3 + way * (.2 * i + .3 * hash(h.id, i, 6)), (i + 1) * .6, .56);
         if (jet > 0 && next[1] > 3) {
            break;
         }
         s.limb(last, next, .08, DOORWOOD);
         for (int k = 0; k < 3; k++) {
            double[] p = mix(last, next, k / 3.0);
            double w = .22 + .14 * hash(h.id, i, k + 9);
            double[] q = v(p[0] + (hash(i, k, h.id) - .5) * .7, p[1] + .1, .57 + .02 * (k + i % 2));
            s.bar(q, v(q[0] + .1 * (k - 1), q[1] - .34, q[2] + .1), v(1, 0, 0), w, .06, IVY);
         }
         last = next;
      }
   }

   /** Asleep in the air a hand above the sill. */
   private static void cat(SculptProps s, House h, int jet, double t) {
      int u = h.windows()[h.windows().length - 1];
      s.blocksAt(h.px(u, -jet), h.oriel ? 9.7 : 5.75, h.pz(u, -jet), t + 14);
      Mat fur = h.chance(41) < .5 ? cloth(0x3a3843) : cloth(0xb98a63);
      s.box(-.26, .02, .72, .26, .26, 1.08, fur);
      s.box(-.2, .2, .76, .16, .33, 1.02, fur);
      s.box(.14, .0, .96, .38, .2, 1.18, fur);
      s.limb(v(.18, .18, 1.12), v(.17, .29, 1.12), .06, fur);
      s.limb(v(.33, .18, 1.12), v(.35, .29, 1.12), .06, fur);
      s.limb(v(-.24, .1, .84), v(-.3, .05, 1.12), .09, fur);
      s.limb(v(-.3, .05, 1.12), v(.06, .04, 1.2), .08, fur);
   }

   // ---------------------------------------------------------------- windows

   /** The sheets of light behind the panes, by street; about one in twelve burns from the start. */
   private static void windows(SculptProps s, House h) {
      double t = turn(h);
      for (int side = 0; side < (Floor18Build.hangs(h) ? 2 : 1); side++) {
         boolean up = side == 0;
         for (int storey = h.near ? 0 : 1; storey < h.storeys; storey++) {
            for (int u : h.windows()) {
               if (storey == 0 && (h.gate || h.shop || u == h.door())) {
                  continue;
               }
               boolean oriel = h.oriel && storey == 1 && Math.abs(u - orielAt(h)) <= 1;
               pane(s, h, u, storey * 4 + 1, 2, storey > 0 && h.jetty || oriel ? 1 : 0, 1, up, t);
            }
         }
         if (h.shop) {
            int d = h.door(), c0 = d < h.wide / 2 ? d + 2 : 1, c1 = d < h.wide / 2 ? h.wide - 2 : d - 2;
            pane(s, h, (c0 + c1) / 2.0, 1, 2, 0, c1 - c0 + 1, up, t);
         }
         int m = h.wide / 2, jet = h.jetty ? 1 : 0;
         if (h.kind == House.EAVES && h.chance(12) < .7) {
            pane(s, h, m, h.high(), 2, jet, 1, up, t);
         } else if ((h.kind == House.GABLE || h.kind == House.STEPS) && h.wide > 5) {
            pane(s, h, m, h.high() + 1, 2, jet, 1, up, t);
         } else if (h.kind == House.MANSARD) {
            for (int u : h.windows()) {
               pane(s, h, u, h.high(), 2, jet, 1, up, t);
            }
         }
      }
   }

   private static int orielAt(House h) {
      return h.wide == 9 ? 4 : h.chance(3) < .5 ? 5 : 1;
   }

   private static void pane(SculptProps s, House h, double u, int y, int high, int out, double wide, boolean up, double t) {
      boolean on = hash(h.id * 31 + (int)(u * 2), y, up ? 5 : 6) < .085;
      String bone = up ? "w" + h.group + (on ? "on" : "") : on ? "w5on" : "w5";
      // the whole street is one part; its own light needs no place
      s.blocksAt(0, 0, 0, 0);
      s.bone(bone, "root", v(0, 0, 0));
      double low = up ? y : 62 - y - high;
      s.blocksAt(h.px(u, -out), low, h.pz(u, -out), t);
      s.box(-wide / 2 + .02, .02, -.42, wide / 2 - .02, high - .02, -.36, ROSE);
   }

   // ---------------------------------------------------------------- far and near things of the hall

   private static void tower(SculptProps s) {
      s.blocksAt(0, 0, Floor18City.SQUARE_Z, 0);
      s.bone("lantern", "root", v(0, 0, 0));
      s.disc(v(0, 33.5, 0), v(0, 1, 0), 1.1, 3, 6, MOONLIT);
      s.bone("towerworks", "root", v(0, 0, 0));
      s.disc(v(0, 35.4, 0), v(0, 1, 0), 1.7, .5, 6, Sculpt.BRASS);
      s.disc(v(0, 31.6, 0), v(0, 1, 0), 1.7, .5, 6, Sculpt.BRASS);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.limb(v(Math.cos(a) * 1.5, 31.6, Math.sin(a) * 1.5), v(Math.cos(a) * 1.5, 35.4, Math.sin(a) * 1.5), .16, Sculpt.OLDBRASS);
         // the gallery's rail, hanging
         s.limb(v(Math.cos(a) * 5.4, 34.7, Math.sin(a) * 5.4), v(Math.cos(a) * 5.4, 36, Math.sin(a) * 5.4), .14, IRONWORK);
      }
      s.ring(v(0, 34.8, 0), v(0, 1, 0), 5.4, .12, .12, 16, IRONWORK, 0);
      s.shard(v(0, 27.4, 0), v(0, 23.4, 0), .5, Sculpt.BRASS);
      s.disc(v(0, 26.4, 0), v(0, 1, 0), .5, .5, 5, Sculpt.BRASS);
      s.bone("beam", "root", v(0, 0, 0));
      // light is only what hangs in it: short threads and motes down the length of the cone
      for (int i = 0; i < 90; i++) {
         double a = Math.PI * 2 * hash(i, 1, 96), t = hash(i, 2, 96), len = .02 + .05 * hash(i, 3, 96), out = 1.2 + 1.8 * hash(i, 4, 96), r = 1.6 + (2 + 4.4 * t) * Math.sqrt(out / 3) + t * out, q = r + len * 6;
         s.bar(v(Math.cos(a) * r, 31 - 30.5 * t, Math.sin(a) * r), v(Math.cos(a) * q, 31 - 30.5 * (t + len * .8), Math.sin(a) * q), v(-Math.sin(a), 0, Math.cos(a)), .035 + .03 * (i % 3), .03, MOONLIT);
      }
   }

   private static void boats(SculptProps s) {
      double[][] at = {{-58, 23.6, 8}, {4, 14.6, -7}, {66, .4, 14}};
      for (int i = 0; i < 3; i++) {
         s.blocksAt(at[i][0], -2.6, at[i][1], 90 + at[i][2]);
         s.bone("boat" + i, "root", v(0, 0, 0));
         Mat hull = DOORS[i];
         for (int k = -4; k <= 4; k++) {
            double z = k * .52, w = 1.0 * Math.sqrt(Math.max(.05, 1 - k * k / 19.0)), lift = k * k * .022;
            for (int q = -1; q <= 1; q += 2) {
               s.bar(v(q * w * .45, lift, z), v(q * w, .72 + lift, z), v(0, 0, 1), .56, .1, k % 2 == 0 ? hull : DOORWOOD);
            }
            s.box(-w * .5, -.06 + lift, z - .27, w * .5, .05 + lift, z + .27, DOORWOOD);
         }
         s.shard(v(0, .3, 2.1), v(0, 1.5, 2.8), .2, DOORWOOD);
         s.shard(v(0, .3, -2.1), v(0, 1.3, -2.7), .2, DOORWOOD);
         s.box(-.8, .42, -.2, .8, .52, .2, DOORWOOD);
         s.limb(v(.5, .55, -1.6), v(.2, .6, 1.5), .08, DOORWOOD);
         s.disc(v(0, 1.5, 2.8), v(0, 1, 0), .16, .3, 3, CREAM);
      }
      // iron rings and chains along the quays
      s.blocksAt(0, 0, 0, 0);
      s.bone("quay", "root", v(0, 0, 0));
      Floor18City city = Floor18City.get();
      for (int i = 0; i < 40; i++) {
         double x = -80 + i * 4.1;
         for (int q = -1; q <= 1; q += 2) {
            double z = 0;
            for (double k = -30; k < 40; k += .25) {
               if (Floor18City.canal(x, k * q + 10) < 0) {
                  z = k * q + 10;
               }
            }
            if (i % 3 == 0 && city.water((int)Math.round(x), (int)Math.round(z - q))) {
               s.ring(v(x, -1.2, z - q * .1), v(0, 0, 1), .26, .07, .07, 7, IRONWORK, 0);
            }
         }
      }
   }

   /** Roofs on small islands, out to where they are only shapes, over and under. */
   private static void far(SculptProps s) {
      for (int i = 0; i < 40; i++) {
         double a = Math.PI * 2 * (i + .7 * hash(i, 1, 70)) / 40, r = 118 + 96 * hash(i, 2, 70), y = i % 3 == 2 ? 62 + 40 * hash(i, 3, 70) : -46 + 84 * hash(i, 4, 70), size = 1.1 + 1.1 * hash(i, 5, 70);
         boolean over = i % 3 == 2;
         s.blocksAt(0, 0, 0, 0);
         s.bone("far" + i / 5, "root", v(0, 0, 0));
         s.at(Math.cos(a) * r, y, Math.sin(a) * r, 360 * hash(i, 6, 70), 16 * size);
         double f = over ? -1 : 1;
         s.disc(v(0, -1 * f, 0), v(0, 1, 0), 11, 2, 4, FARWALL);
         s.disc(v(1, -3.5 * f, 0), v(0, 1, 0), 7, 3, 3, SLATE);
         s.disc(v(0, -6.5 * f, 1), v(0, 1, 0), 3, 4, 3, SLATE);
         for (int k = 0; k < 4; k++) {
            double x = -7 + k * 4.6, z = (hash(i, k, 71) - .5) * 6, h = 4 + 5 * hash(i, k, 72), w = 2 + .5 * hash(i, k, 73);
            Mat roof = hash(i, k, 74) < .3 ? GREENROOF : SLATE;
            s.box(x - w, 0, z - 2, x + w, h * f, z + 2, FARWALL);
            s.bar(v(x - w - .4, (h - .3) * f, z), v(x + .15, (h + 3.2) * f, z), v(0, 0, 1), 4.8, .5, roof);
            s.bar(v(x + w + .4, (h - .3) * f, z), v(x - .15, (h + 3.2) * f, z), v(0, 0, 1), 4.7, .5, roof);
            if (k % 2 == 0) {
               s.box(x - .5, (h - 2.4) * f, z - 2.06, x + .3, (h - 1) * f, z + 2.06, NIGHTLIGHT);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the sleepers

   /** One of the city's people, curled up under a quilt; origin under the middle, a head to the east. */
   static void sleeper(SculptProps s, int seed) {
      Mat quilt = QUILTS[seed % 5], other = QUILTS[(seed + 2) % 5], cap = QUILTS[(seed + 3) % 5];
      // in sixteenths: 26 long
      s.box(-13, 0, -6, 9, 4, 6, CREAM);
      s.box(-12, 2.5, -6.8, -1, 9.5, 6.4, quilt);
      s.box(-6, 3.5, -7.2, 6, 11.6, 6.8, quilt);
      s.box(-2, 10.8, -5, 4.6, 13, 4.6, quilt);
      s.bar(v(-11.6, 7, 0), v(-15.4, 2.2, 0), v(0, 0, 1), 11, 1.4, quilt);
      for (int i = 0; i < 3; i++) {
         s.box(-10.4 + i * 5.4, 4.6 + (i % 2) * .8, 6.2 + (i > 0 ? .5 : .1), -6.8 + i * 5.4, 8.4 + (i % 2) * .8, 7.3, i % 2 == 0 ? other : CREAM);
         s.box(-9 + i * 5, 4.4, -7.7, -5.4 + i * 5, 8.2, -6.6, i % 2 == 0 ? CREAM : other);
      }
      s.box(-4.6, 11.4, -3.4, -1.4, 12.2, 2.8, other);
      s.bar(v(-4, 4, 7), v(-3.4, -4.5 - 2 * hash(seed, 1, 3), 7.6), v(1, 0, 0), 7, .8, quilt);
      s.bar(v(4, 3, -7), v(4.4, -3 - 2 * hash(seed, 2, 3), -7.6), v(1, 0, 0), 5, .8, other);
      s.box(6.5, 1.8, -5.6, 15, 5.4, 5.6, CREAM);
      s.box(7, 4.8, -3, 12, 9.6, 3, Sculpt.HAIR);
      s.bar(v(8.6, 7, 0), v(12.4, 11.2, .4), v(0, 0, 1), 6.6, 5.6, cap);
      s.limb(v(12, 10.6, .4), v(16, 9.6, 2), 3.6, cap);
      s.limb(v(15.6, 9.8, 2), v(18, 5.6, 3.2), 2.4, cap);
      s.disc(v(18.2, 4.8, 3.3), v(0, 1, 0), 1.7, 2.8, 3, CREAM);
   }

   /** Which chimneys have a sleeper: at most sixty, one in every so many houses. */
   static List<House> moored() {
      List<House> all = Floor18City.get().houses, some = new ArrayList<>();
      for (int i = 0; i < all.size(); i++) {
         if (hash(i, 9, 90) < 60.0 / all.size()) {
            some.add(all.get(i));
         }
      }
      return some;
   }

   /** The people of the city, on ribbons over their chimneys; twelve parts from south to north, so the breath is a wave. */
   static void sleepers(SculptProps s) {
      int n = 0;
      for (House h : moored()) {
         int part = Math.clamp((int)((62 - h.cz) / 11.5), 0, 11);
         s.blocksAt(0, 0, 0, 0);
         s.bone("breath" + part, "root", v(0, 0, 0));
         double x = Math.round(h.cx), z = Math.round(h.cz), rise = h.cy + 5 + 9 * hash(h.id, 7, 90), dx = 4 * (hash(h.id, 8, 90) - .5), dz = 4 * (hash(h.id, 10, 90) - .5);
         double[] low = v(x, h.cy - 1.6, z), top = v(x + dx, rise, z + dz), last = low;
         // the ribbon goes down into the chimney, so that it can rise and sink
         for (int i = 1; i <= 5; i++) {
            double t = i / 5.0;
            double[] p = v(x + dx * t * t, low[1] + (top[1] - low[1]) * t, z + dz * t * t + .3 * Math.sin(t * 5 + h.id) * (1 - t));
            s.bar(last, p, v(i % 2, 0, 1 - i % 2), .16, .04, QUILTS[(h.id + 1) % 5]);
            last = p;
         }
         s.at(top[0], top[1], top[2], 360 * hash(h.id, 11, 90), 1.0 + .16 * hash(h.id, 12, 90));
         sleeper(s, h.id);
         n++;
      }
   }

   // ---------------------------------------------------------------- the court's washing

   static final double[][] LINES = {{-58.6, -13, -29.6, -9.5}, {-58.6, -4.5, -29.6, -1}, {-58.6, 3.5, -29.6, 6}};

   static void washing(SculptProps s) {
      for (int i = 0; i < 3; i++) {
         double[] l = LINES[i];
         double len = Math.hypot(l[2] - l[0], l[3] - l[1]), turn = -Math.toDegrees(Math.atan2(l[3] - l[1], l[2] - l[0]));
         s.blocksAt(l[0], 5, l[1], turn);
         s.bone("line" + i, "root", v(len / 2, 0, 0));
         for (int k = 0; k < 10; k++) {
            double a = k / 10.0, b = (k + 1) / 10.0;
            s.limb(v(a * len, a * (1 - a) * 1.6, 0), v(b * len, b * (1 - b) * 1.6, 0), .06, ROPE);
         }
         s.bone("cloths" + i, "line" + i, v(len / 2, .3, 0));
         for (int k = 0; k < 9; k++) {
            double x = 2 + k * (len - 4) / 8, y = x / len * (1 - x / len) * 1.6;
            Mat m = QUILTS[(k * 2 + i) % 6];
            int kind = (int)(3 * hash(i, k, 91));
            if (kind == 0) {
               // a shirt, standing on its hem
               s.box(x - .5, y, -.05, x + .5, y + 1.2, .05, m);
               s.bar(v(x - .45, y + 1.12, 0), v(x - 1.05, y + 1.5, .1), v(0, 0, 1), .1, .34, m);
               s.bar(v(x + .45, y + 1.12, 0), v(x + 1.05, y + 1.6, -.1), v(0, 0, 1), .1, .34, m);
               s.box(x - .16, y + 1.14, -.07, x + .16, y + 1.26, .07, CREAM);
            } else if (kind == 1) {
               for (int q = 0; q < 4; q++) {
                  s.bar(v(x - .75 + q * .5, y, 0), v(x - .75 + q * .5, y + 2.1 + .1 * (q % 2), .16 * (q % 2 == 0 ? 1 : -1)), v(1, 0, 0), .52, .05, k % 2 == 0 ? CREAM : m);
               }
            } else {
               for (int q = -1; q <= 1; q += 2) {
                  s.box(x + q * .28 - .14, y, -.06, x + q * .28 + .14, y + 1.5, .06, m);
                  s.box(x + q * .28 - .15, y + .9, -.07, x + q * .28 + .15, y + 1.05, .07, CREAM);
                  s.box(x + q * .28 - .14, y + 1.42, -.06, x + q * .28 + .14, y + 1.62, .32, m);
               }
            }
            s.box(x - .34, y - .1, -.09, x - .28, y + .12, .09, DOORWOOD);
            s.box(x + .28, y - .1, -.09, x + .34, y + .12, .09, DOORWOOD);
         }
      }
   }

   // ---------------------------------------------------------------- his window

   static void window(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("frame", "root", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 9.2, 5.6, 64.8), v(q * 9.2, 26.4, 64.8), .36, Sculpt.OLDBRASS);
      }
      s.limb(v(-10.4, 26.6, 65.4), v(10.4, 26.6, 65.4), .24, Sculpt.BRASS);
      for (int i = 0; i < 22; i++) {
         s.ring(v(-9.9 + i * .943, 26.6, 65.4), v(1, 0, 0), .24, .06, .08, 6, Sculpt.OLDBRASS, 0);
      }
      s.disc(v(-10.5, 26.6, 65.4), v(1, 0, 0), .4, .5, 4, Sculpt.BRASS);
      s.disc(v(10.5, 26.6, 65.4), v(1, 0, 0), .4, .5, 4, Sculpt.BRASS);
      // two tall casements, wide open, their panes dark
      for (int q = -1; q <= 1; q += 2) {
         String bone = q < 0 ? "casementL" : "casementR";
         s.bone(bone, "root", v(q * 8.4, 6, 62.6));
         for (int i = 0; i <= 3; i++) {
            double z = 62.4 - i * 2.2;
            s.limb(v(q * (8.6 + i * .5), 6.3, z), v(q * (8.6 + i * .5), 23.8 - i * .1, z), i == 0 || i == 3 ? .3 : .13, i == 0 || i == 3 ? DOORWOOD : IRONWORK);
         }
         for (int i = 0; i <= 6; i++) {
            double y = 6.3 + i * 2.9;
            s.limb(v(q * 8.6, y, 62.4), v(q * 10.1, y, 55.8), i == 0 || i == 6 ? .3 : .11, i == 0 || i == 6 ? DOORWOOD : IRONWORK);
         }
      }
      // curtains, blown out into the night
      for (int q = -1; q <= 1; q += 2) {
         for (int i = 0; i < 6; i++) {
            double x = q * (9.6 - i * .62);
            String a = "curtain" + (q < 0 ? "L" : "R") + i;
            s.bone(a, "root", v(x, 26.4, 65.4));
            double[] p0 = v(x, 26.4, 65.4), p1 = v(x + q * .2, 20 - i * .4, 63.4 - i * .3), p2 = v(x + q * .5, 14.6 - i * .5, 59.4 - i * .6), p3 = v(x + q * .9, 11.4 - i * .3 + (i % 2), 54.6 - i * .7);
            Mat m = i % 3 == 1 ? PLUMDARK : PLUM;
            s.bar(p0, p1, v(1, 0, 0), .74, .16, m);
            s.bone(a + "b", a, p1);
            s.bar(p1, p2, v(1, 0, 0), .78, .14, m);
            s.bone(a + "c", a + "b", p2);
            s.bar(p2, p3, v(1, 0, 0), .8, .12, m);
            s.bar(mix(p2, p3, .93), mix(p2, p3, 1.04), v(1, 0, 0), .84, .2, Sculpt.BRASS);
         }
      }
      // his chair, pulled up to the sill: tall back, worn seat, a blanket over one arm
      s.at(6.2, 6, 68.4, 166, 1.35);
      s.bone("chair", "root", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 7, 0, 7), v(q * 7, 11, 6.4), 1.8, DOORWOOD);
         s.limb(v(q * 7, 0, -8), v(q * 7.2, 34, -7), 1.9, DOORWOOD);
         s.limb(v(q * 7.4, 17.6, -6), v(q * 7.6, 17, 7.6), 2, DOORWOOD);
         s.limb(v(q * 7.4, 11, 6.6), v(q * 7.4, 17, 6.6), 1.5, DOORWOOD);
         s.disc(v(q * 7.2, 35.4, -6.9), v(0, 1, 0), 1.7, 2.4, 3, Sculpt.OLDBRASS);
      }
      s.box(-7.6, 9.4, -7.4, 7.6, 11.2, 7.6, DOORWOOD);
      s.box(-6.6, 10.8, -6.4, 6.6, 13, 6.8, PLUM);
      s.box(-4.2, 12.6, -3.6, 4.2, 13.15, 5, PLUMDARK);
      s.box(-6.2, 14, -7.9, 6.2, 32, -6.2, PLUM);
      s.box(-4, 20, -6.4, 3.6, 29, -5.7, PLUMDARK);
      s.bar(v(-7, 32, -7.2), v(0, 36.6, -7.2), v(0, 0, 1), 1.8, 1.6, DOORWOOD);
      s.bar(v(7, 32, -7.2), v(0, 36.6, -7.2), v(0, 0, 1), 1.7, 1.6, DOORWOOD);
      s.bar(v(7.6, 18.6, 4), v(9.6, 3.4, 4.6), v(0, 0, 1), 8, .8, QUILTS[1]);
      s.bar(v(7.6, 18.8, 4), v(1.6, 13.6, 3), v(0, 0, 1), 7.6, .8, QUILTS[1]);
      s.bar(v(1.8, 13.8, 3), v(.6, 13.2, 9), v(1, 0, 0), 6.4, .7, QUILTS[1]);
      for (int i = 0; i < 5; i++) {
         s.limb(v(9.6, 3.6, 1.4 + i * 1.6), v(9.9, 1.9, 1.5 + i * 1.6), .4, CREAM);
      }
      // a small table, a cup gone cold, a night-light burnt down
      s.at(9.2, 6, 70.4, 20, 1.2);
      s.disc(v(0, 12, 0), v(0, 1, 0), 6.4, 1.1, 6, DOORWOOD);
      s.limb(v(0, 1.4, 0), v(0, 12, 0), 1.6, DOORWOOD);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3;
         s.limb(v(0, 2.6, 0), v(Math.cos(a) * 5, .4, Math.sin(a) * 5), 1.1, DOORWOOD);
      }
      s.disc(v(-2, 12.8, 1), v(0, 1, 0), 2, .4, 5, CREAM);
      s.disc(v(-2, 14, 1), v(0, 1, 0), 1.2, 2, 4, CREAM);
      s.ring(v(-3.5, 14, 1), v(0, 0, 1), .7, .3, .3, 5, CREAM, 0);
      s.disc(v(2.4, 12.9, -1), v(0, 1, 0), 1.7, .5, 5, Sculpt.BRASS);
      s.disc(v(2.4, 14, -1), v(0, 1, 0), .8, 2, 3, CREAM);
      s.bone("flame", "root", v(2.4, 15, -1));
      s.shard(v(2.4, 14.9, -1), v(2.4, 17, -1), .7, NIGHTLIGHT);
   }

   // ---------------------------------------------------------------- what is under the cloth

   /** Plum velvet with a brass hem over all of it: origin at the middle of the square. */
   static void cloth(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("cloth", "root", v(0, 17.4, 0));
      s.disc(v(0, 17.2, 0), v(0, 1, 0), 2.6, .5, 8, PLUM);
      s.disc(v(0, 17.7, 0), v(0, 1, 0), .8, .7, 5, Sculpt.BRASS);
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * i / 24, c = Math.cos(a), q = Math.sin(a), f = i % 2 == 0 ? .35 : -.15, g = .5 * hash(i, 1, 93);
         double[] side = v(-q, 0, c), p0 = v(c * 1.6, 17.3, q * 1.6), p1 = v(c * (5.7 + f), 14.2, q * (5.7 + f)), p2 = v(c * (8 + f), 8.4, q * (8 + f)), p3 = v(c * (8.5 + f * 2 + g), .5 + .5 * hash(i, 2, 93), q * (8.5 + f * 2 + g));
         Mat m = i % 2 == 0 ? PLUM : PLUMDARK;
         s.bone("top" + i, "cloth", p0);
         s.bar(p0, p1, side, 1.75, .16, m);
         s.bone("mid" + i, "top" + i, p1);
         s.bar(p1, p2, side, 2.3, .15, m);
         s.bone("low" + i, "mid" + i, p2);
         s.bar(p2, p3, side, 2.5, .14, m);
         s.bar(mix(p2, p3, .955), mix(p2, p3, 1.01), side, 2.56, .24, Sculpt.BRASS);
         s.disc(mix(p2, p3, 1.05), v(0, 1, 0), .16, .5, 3, Sculpt.GOLD);
      }
   }

   /** The dome, its plinth's brass, twenty lights and a lens: origin at the middle of the square. */
   static void dome(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("dome", "root", v(0, 0, 0));
      s.ring(v(0, 3.15, 0), v(0, 1, 0), 7.5, .5, .34, 32, Sculpt.BRASS, 0);
      s.ring(v(0, 3.45, 0), v(0, 1, 0), 7.3, .26, .3, 32, Sculpt.GOLD, 0);
      double high = 13.6;
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12;
         double[] last = null;
         for (int k = 0; k <= 8; k++) {
            double e = Math.PI / 2 * k / 8, r = 7.3 * Math.cos(e);
            double[] p = v(Math.cos(a) * r, 3.4 + high * Math.sin(e), Math.sin(a) * r);
            if (last != null) {
               s.bar(last, p, v(-Math.sin(a), 0, Math.cos(a)), .16, .22, Sculpt.BRASS);
            }
            last = p;
         }
      }
      for (double e : new double[] {.34, .8}) {
         s.ring(v(0, 3.4 + high * Math.sin(e), 0), v(0, 1, 0), 7.3 * Math.cos(e), .1, .12, 24, Sculpt.OLDBRASS, 0);
      }
      s.disc(v(0, 17.1, 0), v(0, 1, 0), .8, .4, 6, Sculpt.BRASS);
      s.disc(v(0, 17.6, 0), v(0, 1, 0), .4, .7, 4, Sculpt.GOLD);
      // the glass itself is only what glances off it
      s.bone("glints", "root", v(0, 0, 0));
      for (int i = 0; i < 26; i++) {
         double a = Math.PI * 2 * hash(i, 1, 94), e = .15 + 1.0 * hash(i, 2, 94), w = .1 + .12 * hash(i, 3, 94);
         double[] p = v(Math.cos(a) * 7.32 * Math.cos(e), 3.4 + high * Math.sin(e), Math.sin(a) * 7.32 * Math.cos(e)),
            o = v(Math.cos(a + w) * 7.32 * Math.cos(e + w), 3.4 + high * Math.sin(e + w), Math.sin(a + w) * 7.32 * Math.cos(e + w));
         s.bar(p, o, v(-Math.sin(a), .4, Math.cos(a)), .05 + .05 * (i % 2), .02, GLINT);
      }
      // twenty lights down the south face
      s.bone("panel", "root", v(0, 0, 0));
      s.box(-.42, .1, 7.42, .42, 2.98, 7.7, Sculpt.BLACK);
      s.box(-.52, .04, 7.5, -.4, 3.04, 7.82, Sculpt.BRASS);
      s.box(.4, .04, 7.5, .52, 3.04, 7.82, Sculpt.BRASS);
      for (int i = 1; i <= 20; i++) {
         double y = 2.92 - i * .134;
         s.bone("panel", "root", v(0, 0, 0));
         s.ring(v(0, y, 7.72), v(0, 0, 1), .055, .02, .04, 5, Sculpt.OLDBRASS, 0);
         s.bone("light" + i, "root", v(0, y, 7.74));
         s.box(-.04, y - .04, 7.7, .04, y + .04, 7.77, SPARK);
      }
      s.bone("spark", "root", v(0, 2.92, 7.8));
      s.disc(v(0, 2.92, 7.8), v(0, 0, 1), .1, .06, 4, SPARK);
      // the lens on its arm, and the city in it
      s.bone("lens", "root", v(LENS_X, 1.25, 9.1));
      s.limb(v(.44, .51, 7.7), v(.7, .5, 8.5), .08, Sculpt.BRASS);
      s.limb(v(.7, .5, 8.5), v(.8, .72, 9), .08, Sculpt.BRASS);
      s.disc(v(.7, .5, 8.5), v(0, 1, 0), .1, .14, 4, Sculpt.OLDBRASS);
      s.ring(v(LENS_X, 1.25, 9.05), v(0, 0, 1), .66, .1, .16, 24, Sculpt.BRASS, 0);
      s.disc(v(LENS_X, 1.25, 9), v(0, 0, 1), .62, .05, 10, LENS);
      double k = LENS_SCALE;
      for (int i = 1; i < Floor18City.CANAL.length; i++) {
         double[] a = Floor18City.CANAL[i - 1], b = Floor18City.CANAL[i];
         s.bar(lens(a[0], a[1], .032), lens(b[0], b[1], .032), v(1, 0, 0), 8 * k, .012, CANALINK);
      }
      for (Floor18City.Street t : Floor18City.STREETS) {
         for (int i = 1; i < t.line().length; i++) {
            double[] a = t.line()[i - 1], b = t.line()[i], p = lens(a[0], a[1], .04), q = lens(b[0], b[1], .04);
            double[] d = Sculpt.sub(q, p);
            s.bar(p, q, v(-d[1], d[0], 0), Math.max(.012, t.half() * 2 * k), .01 + .001 * i, PAPER);
         }
      }
      s.disc(lens(Floor18City.SQUARE_X, Floor18City.SQUARE_Z, .046), v(0, 0, 1), 27 * k, .012, 8, PAPER);
      s.box(lens(-59, 0, 0)[0], lens(0, 10, 0)[1], 9.036, lens(-29, 0, 0)[0], lens(0, -18, 0)[1], 9.05, PAPER);
      s.disc(lens(0, Floor18City.SQUARE_Z, .056), v(0, 0, 1), 8 * k, .02, 6, SPARK);
      s.bone("grain", "lens", lens(0, 0, .08));
      s.disc(lens(0, 0, .08), v(0, 0, 1), .021, .02, 4, GRAIN);
   }

   /** One block of the city in the lens. */
   static final double LENS_SCALE = .0066, LENS_X = 1.2;

   private static double[] lens(double x, double z, double out) {
      return v(LENS_X + x * LENS_SCALE, 1.25 - (z + 4) * LENS_SCALE, 9 + out);
   }

   /** The Citadel, one to twenty-two, from the real one's own measures (hollowcrown Citadel.java): origin at the plinth's top. */
   static void citadel(SculptProps s) {
      s.at(0, 0, 0, 0, 16 / 22.0);
      s.bone("crag", "root", v(0, 0, 0));
      double cz = -30;
      for (int i = 0; i < 5; i++) {
         s.disc(v(0, 2 + i * 4, 31 + cz), v(0, 1, 0), 116 - i * 4.4, 4.6, 8, CRAG);
      }
      for (int i = 0; i < 26; i++) {
         double a = Math.PI * 2 * i / 26 + .1, r = 110 + 8 * hash(i, 1, 95);
         s.shard(v(Math.cos(a) * r, 0, 31 + cz + Math.sin(a) * r), v(Math.cos(a) * (r - 14), 12 + 9 * hash(i, 2, 95), 31 + cz + Math.sin(a) * (r - 14)), 15, CRAG);
      }
      s.ring(v(0, 21, 31 + cz), v(0, 1, 0), 98, 2, 4, 28, CASTLE, 0);
      // the causeway
      for (int i = 0; i < 5; i++) {
         s.box(-5.5, -1, 126 + cz + i * 7, 5.5, 18.6 - i * 3.6, 133.4 + cz + i * 7, CASTLE);
      }
      double g = 20;
      s.bone("castle", "root", v(0, 0, 0));
      int[][] blocks = {{-10, 104, 10, 124, 30, 1, 0}, {-13, 22, 13, 44, 48, 1, 4}, {22, -11, 42, 11, 72, 0, 4}, {-42, -11, -22, 11, 72, 0, 4}, {-62, 12, -28, 44, 40, 1, 3}, {-74, 45, -28, 80, 30, 1, 2}, {-64, 81, -28, 106, 20, 1, 2},
         {28, 12, 62, 44, 40, 1, 3}, {28, 45, 74, 78, 30, 1, 2}, {28, 79, 60, 102, 20, 1, 2}, {-27, 98, 27, 110, 20, 0, 1}, {-50, -40, -28, -12, 50, 1, 3}, {28, -38, 50, -12, 40, 1, 3}};
      for (int[] b : blocks) {
         s.bone("castle", "root", v(0, 0, 0));
         double x0 = b[0], z0 = b[1] + cz, x1 = b[2], z1 = b[3] + cz, eave = b[4], half = (b[5] == 1 ? x1 - x0 : z1 - z0) / 2;
         s.box(x0, g - 1, z0, x1, g + eave, z1, CASTLE);
         for (int i = 0; i < 5; i++) {
            double in = half * i / 5 - 1.5 * (i == 0 ? 1 : 0), y = g + eave + half * 1.25 * i / 5, up = half * 1.25 / 5 + .6;
            if (b[5] == 1) {
               s.box(x0 + in, y, z0 - .8 + i * .1, x1 - in, y + up, z1 + .8 - i * .1, CASTLEROOF);
            } else {
               s.box(x0 - .8 + i * .1, y, z0 + in, x1 + .8 - i * .1, y + up, z1 - in, CASTLEROOF);
            }
         }
         s.box(x0 - .6, g + eave - 2.4, z0 - .6, x1 + .6, g + eave - 1.2, z1 + .6, AMETHYSTLINE);
         // its windows, floor by floor, on the long sides and the south
         s.bone("lit" + b[6], "root", v(0, 0, 0));
         for (int y = 4; y < eave - 4; y += 10) {
            for (double x = x0 + 5; x < x1 - 3; x += 8.5) {
               if (hash((int)x, y, b[1]) < .8) {
                  s.box(x - 1.3, g + y, z1, x + 1.3, g + y + 4.6, z1 + .7, WARM);
               }
            }
            for (double z = z0 + 6; z < z1 - 4; z += 11) {
               double x = x0 < 0 && x1 < 0 ? x0 : x1, q = x0 < 0 && x1 < 0 ? -.7 : .7;
               if (hash((int)z, y, b[0]) < .7) {
                  s.box(Math.min(x, x + q), g + y, z - 1.3, Math.max(x, x + q), g + y + 4.6, z + 1.3, WARM);
               }
            }
         }
      }
      // the keep: three steps, a lantern, the great spire; the apse behind
      s.bone("castle", "root", v(0, 0, 0));
      s.disc(v(0, g + 24, -34 + cz), v(0, 1, 0), 14, 50, 4, CASTLE);
      cone(s, 0, g + 48, -34 + cz, 15, 22);
      s.disc(v(0, g + 40, cz), v(0, 1, 0), 27, 82, 4, CASTLE);
      s.disc(v(0, g + 81.6, cz), v(0, 1, 0), 28, 2.4, 4, AMETHYSTLINE);
      s.disc(v(0, g + 100, cz), v(0, 1, 0), 19, 42, 4, CASTLE);
      s.disc(v(0, g + 121, cz), v(0, 1, 0), 20, 2.4, 4, AMETHYSTLINE);
      s.disc(v(0, g + 136, cz), v(0, 1, 0), 12, 34, 4, CASTLE);
      s.disc(v(0, g + 153, cz), v(0, 1, 0), 13, 2, 4, AMETHYSTLINE);
      cone(s, 0, g + 153, cz, 14, 50);
      for (int k = 0; k < 8; k++) {
         double a = Math.PI / 4 * k, c = Math.cos(a), q = Math.sin(a), turn = Math.toDegrees(Math.atan2(c, q));
         for (int row = 0; row < 11; row++) {
            double y = row < 5 ? 10 + row * 15 : row < 8 ? 86 + (row - 5) * 11 : 124 + (row - 8) * 10, r = row < 5 ? 27 : row < 8 ? 19 : 12;
            if (row < 3 && k == 2) {
               continue;
            }
            s.bone(row < 3 ? "lit4" : row < 5 ? "lit5" : row < 8 ? "lit6" : "lit7", "root", v(0, 0, 0));
            s.bar(v(c * (r + .3), g + y, cz + q * (r + .3)), v(c * (r + .3), g + y + 7, cz + q * (r + .3)), v(-q, 0, c), 2.6, .9, WARM);
         }
      }
      double[][] towers = {{-17, -17, 7, 116, 3.4}, {17, -17, 7, 112, 3.4}, {-17, 17, 7, 110, 3.4}, {17, 17, 7, 108, 3.4}, {42, -11, 3, 80, 4}, {42, 11, 3, 80, 4}, {-42, -11, 3, 80, 4}, {-42, 11, 3, 80, 4}, {-46, -44, 10, 112, 2.9}, {44, -38, 8, 92, 3},
         {-58, 108, 12, 72, 2.8}, {64, 80, 8, 56, 3}, {-62, 12, 4, 64, 4}, {62, 12, 4, 60, 4}, {-74, 45, 4, 44, 4}, {74, 45, 4, 42, 4}, {-70, 84, 4, 34, 4}, {-14, 120, 8, 42, 2.8}, {14, 120, 8, 42, 2.8}};
      for (double[] t : towers) {
         s.bone("castle", "root", v(0, 0, 0));
         double x = t[0], z = t[1] + cz, r = t[2], top = g + t[3];
         s.disc(v(x, (g + top) / 2 - 1, z), v(0, 1, 0), r, t[3] + 2, r < 5 ? 3 : 4, CASTLE);
         s.disc(v(x, top - 1.5, z), v(0, 1, 0), r + .9, 2, r < 5 ? 3 : 4, AMETHYSTLINE);
         cone(s, x, top, z, r + 2, (r + 2) * t[4]);
         if (r >= 7) {
            s.bone(t[1] > 90 ? "lit0" : t[3] > 100 ? "lit6" : "lit3", "root", v(0, 0, 0));
            for (double y = 12; y < t[3] - 8; y += 16) {
               s.box(x - 1.1, g + y, z + r - .4, x + 1.1, g + y + 5, z + r + .6, WARM);
               double q = x < 0 ? -1 : 1;
               s.box(x + q * r - .6, g + y + 7, z - 1.1, x + q * r + .6, g + y + 12, z + 1.1, WARM);
            }
         }
      }
      // the glasshouse
      s.bone("castle", "root", v(0, 0, 0));
      for (int i = 0; i < 8; i++) {
         double a = Math.PI / 4 * i, c = Math.cos(a), q = Math.sin(a);
         s.limb(v(70 + c * 12, g, 104 + cz + q * 12), v(70 + c * 12, g + 15, 104 + cz + q * 12), 1.2, Sculpt.IRON);
         s.limb(v(70 + c * 12, g + 15, 104 + cz + q * 12), v(70 + c * 6, g + 22, 104 + cz + q * 6), 1.1, Sculpt.IRON);
         s.limb(v(70 + c * 6, g + 22, 104 + cz + q * 6), v(70, g + 25, 104 + cz), 1.1, Sculpt.IRON);
      }
      s.bone("lit1", "root", v(0, 0, 0));
      s.disc(v(70, g + 5, 104 + cz), v(0, 1, 0), 8, 6, 4, mat(Sculpt.GLOW, 1, 0, 0x7fae8e));
      s.box(-3.4, g, 124.1 + cz, 3.4, g + 9, 124.9 + cz, WARM);
   }

   private static void cone(SculptProps s, double x, double y, double z, double r, double high) {
      int n = high > 40 ? 8 : 6;
      for (int i = 0; i < n; i++) {
         double k = (double)i / n;
         s.disc(v(x, y + high * (k + .5 / n), z), v(0, 1, 0), r * (1 - k) * .97 + .3, high / n + .3, i > n - 3 ? 2 : 3, CASTLEROOF);
      }
      s.limb(v(x, y + high - 1, z), v(x, y + high + r * .5 + 2, z), .9, AMETHYSTLINE);
   }

   // ---------------------------------------------------------------- the end

   /** The same cloth, for the whole city: it hangs from the middle of the air and comes down round everything. */
   static void cover(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("cover", "root", v(0, 0, 0));
      for (int i = 0; i < 48; i++) {
         double a = Math.PI * 2 * i / 48, r = i % 2 == 0 ? 124 : 120, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * r, 120, q * r), v(c * (r + 4), 0, q * (r + 4)), v(-q, 0, c), 17, .8, i % 2 == 0 ? PLUM : PLUMDARK);
         s.bar(v(c * (r + 4), 3.6, q * (r + 4)), v(c * (r + 4), -.6, q * (r + 4)), v(-q, 0, c), 17.4, 1.4, Sculpt.BRASS);
         s.bar(v(c * r, 119.5, q * r), v(c * 60, 134, q * 60), v(-q, 0, c), 17, .8, i % 2 == 0 ? PLUM : PLUMDARK);
         s.bar(v(c * 61, 133.8, q * 61), v(0, 138, 0), v(-q, 0, c), 8.4, .8 + i * .004, i % 2 == 0 ? PLUM : PLUMDARK);
      }
   }

   /** A ring of night-light, one block across: its art lets it grow. */
   static void ring(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 40; i++) {
         double a = Math.PI * 2 * i / 40;
         s.bone("arc" + i, "root", v(0, 0, 0));
         s.bar(v(1, .06, -.09), v(1, .06, .09), v(0, 1, 0), .12, .1, NIGHTLIGHT);
         s.bar(v(.94, .3, -.06), v(.94, .3, .06), v(0, 1, 0), .5, .03, ROSE);
      }
   }

   /** One who goes home: a sleeper with an end of ribbon. */
   static void drifter(SculptProps s, int n) {
      s.at(0, 0, 0, 0, 1);
      s.bone("drifter", "root", v(0, 0, 0));
      double[] last = v(0, 1, 0);
      for (int i = 1; i <= 5; i++) {
         double[] p = v(2.4 * Math.sin(i * 1.3), 1 - i * 7, 1.6 * Math.cos(i * 1.1));
         s.bar(last, p, v(i % 2, 0, 1), 1, .4, QUILTS[(n + 1) % 5]);
         last = p;
      }
      sleeper(s, n + 1);
   }

   /** A roof slate on its way down. */
   static void slate(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("slate", "root", v(0, 8, 0));
      s.bar(v(0, 1, 0), v(0, 14, 1), v(1, 0, 0), 11, 1.4, GREENROOF);
      s.bar(v(-1, 9, .8), v(-1, 15.4, 1.6), v(1, 0, 0), 8, 1.4, SLATE);
      s.box(-1, 11, 1.2, 1, 12.6, 3, IRONWORK);
   }

   /** A ribbon eight blocks long, along its own way; its art stretches it. */
   static void tether(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("tether", "root", v(0, 0, 0));
      for (int i = 0; i < 8; i++) {
         s.bar(v(.06 * Math.sin(i * 1.7), -.04 * i * (8 - i) * .25, i), v(.06 * Math.sin((i + 1) * 1.7), -.04 * (i + 1) * (7 - i) * .25, i + 1), v(1, i % 2 * .6, 0), .15, .03, QUILTS[0]);
      }
      s.disc(v(0, 0, 0), v(0, 1, 0), .16, .16, 3, QUILTS[0]);
   }
}
