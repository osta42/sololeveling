package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.GateB2Street.House;
import com.sololeveling.Sculpt.Mat;
import java.util.ArrayList;
import java.util.List;

/** What is carved in the Lantern Night: its lanterns, stalls, masks, the Great Mask, and the few things that move alone. */
public final class GateB2Shapes {
   static final Mat LACQ = mat(Sculpt.METAL, 0, .7, 0x8a1a1c, 0x761517, 0x9c2224), DARKW = mat(Sculpt.PLANK, 0, .2, 0x33201c, 0x2a1a17, 0x3f2823), ROOFT = mat(Sculpt.BRICK, 0, .3, 0x2a3040, 0x232836, 0x343b4d),
      GOLDM = mat(Sculpt.METAL, .1, 1, 0xf0c050, 0xe0ae40, 0xffd46a), LARGE = mat(Sculpt.CLOTH, .52, .6, 0xddd0c6, 0xd5c8bc, 0xe3d7cc), LARGEB = mat(Sculpt.CLOTH, .52, .6, 0xc4b2ab, 0xbba8a1, 0xccbbb3), LARGEC = mat(Sculpt.CLOTH, .52, .6, 0xa08a88, 0x967f7e, 0xaa9592), PORC = mat(Sculpt.CLOTH, .1, .8, 0xf4efe8, 0xece6de), INK = mat(Sculpt.CLOTH, 0, .1, 0x18141a, 0x120f14),
      SILKR = mat(Sculpt.CLOTH, 0, .2, 0xb01c28, 0x981722, 0xc42834), SILKB = mat(Sculpt.CLOTH, 0, .15, 0x241a2c, 0x1d1524, 0x2e2238), CREAM = mat(Sculpt.CLOTH, 0, .1, 0xd8c8a8, 0xc8b898, 0xe4d6b8),
      REDL = mat(Sculpt.GLOW, 1.5, 0, 0xff4a22), ORANGEL = mat(Sculpt.GLOW, 1.8, 0, 0xffa03a), PAPER = mat(Sculpt.GLOW, .7, 0, 0xffb668), PAPERR = mat(Sculpt.GLOW, .7, 0, 0xff8a58), SHADOW = mat(Sculpt.CLOTH, 0, 0, 0x4a2418, 0x402016),
      REDEYE = mat(Sculpt.GLOW, 3, 0, 0xff3018), DAWN = mat(Sculpt.GLOW, 4, 0, 0xffe2a0), STEAM = mat(Sculpt.CLOTH, .1, 0, 0xb8b0b4), WHITEL = mat(Sculpt.GLOW, 2, 0, 0xe8f0ff), WHITEP = mat(Sculpt.CLOTH, .1, .1, 0xe6e2dc, 0xdad6d0),
      HILL = mat(Sculpt.CLOTH, 0, 0, 0x120c18, 0x0e0a14, 0x181020), FAR = mat(Sculpt.GLOW, 1, 0, 0xc83a1c), ASHP = mat(Sculpt.CLOTH, 0, 0, 0x3a2620, 0x30201a),
      SCALE = mat(Sculpt.GLOW, .7, 0, 0xe8542c), SCALEP = mat(Sculpt.GLOW, .7, 0, 0xffc88a), GOLDCLOTH = mat(Sculpt.CLOTH, 0, .2, 0xc8912c, 0xb88426, 0xd6a03a);
   private static final Mat FIELD = mat(Sculpt.CLOTH, .6, 0, 0xb8b060, 0xa8a454, 0xc6bc6c), FIELDG = mat(Sculpt.CLOTH, .6, 0, 0x8aa05a, 0x7c924e, 0x98ac66), HEDGE = mat(Sculpt.CLOTH, .6, 0, 0x4c6a40, 0x426038), MIST = mat(Sculpt.CLOTH, .6, 0, 0xe8dcc0, 0xe2d6ba),
      DAWNHILL = mat(Sculpt.CLOTH, .6, 0, 0x9aa88c, 0x90a084), DAWNFAR = mat(Sculpt.CLOTH, .6, 0, 0xc0c0a8, 0xb8baa4), DYE = mat(Sculpt.CLOTH, 0, .1, 0xd06030, 0xc05428), SLAT = mat(Sculpt.PLANK, 0, .2, 0x4a2a22, 0x40241d, 0x56322a);

   /** The strings of lanterns that stay up: z, how high over the paving, how far one end is before the other, how deep it hangs. */
   static final double[][] STRINGS = {{61, 14, 3, 2.6}, {56, 16, -4, 3}, {50, 13.5, 2, 2.6}, {38, 15, -3, 3}, {29, 14, 4, 2.4}, {19, 15, -2, 2.6}, {11, 13.5, 3, 2.4}, {3, 14.5, -4, 3.4}, {-6, 14, 3, 3.6}, {-16, 15, -2, 2.6}, {-22, 14, 3, 2.4},
      {-31, 14.5, 4, 3}, {-37, 16, -3, 3.4}, {-45, 13.5, 3, 3}, {-53, 16, -4, 3.4}, {-59, 14, 2, 3}};
   static final int ON_STRING = 7, SKIES = 6;

   public static int strings() {
      return STRINGS.length;
   }

   public static int skies() {
      return SKIES;
   }

   /** The strings that can be cut down: where the cleat is, and the line they fall on. */
   static final double[][] CLEATS = {{-13, 0, 31, 33}, {13, 0, 47, 44}, {-21, 8, 4, 0}, {21, 8, -11, -9}, {-19, 14, -34, -34}, {19, 14, -38, -41}, {-19, 14, -52, -49}, {19, 14, -56, -56}};
   /** The Tumblers' roads: line after line, from where to where, eight over the ground. x and z as for a yard on the east. */
   static final double[][] MARKET_LINES = {{-13, 8, 26, 13, 8, 26}, {-13, 8, 39, 13, 8, 39}, {-13, 8, 48, 13, 8, 48}, {-22, 16, -3, 22, 16, -3}, {-22, 16, -9, 22, 16, -9}};
   static final double[][] YARD_LINES = {{30, 12, -11, 58, 12, -11}, {30, 12, -1, 58, 12, -1}, {30, 12, 7, 58, 12, 7}};

   /** Something that is lit, and goes out with the rest: its bone, the arrangements it stands in (1, 2 or both), where it is. */
   public record Lit(String bone, int stands, double x, double y, double z) {
   }

   /** A house with its number and the arrangements it stands in. */
   record Numbered(House house, int number, int stands) {
   }

   private static final List<Numbered> HOUSES = new ArrayList<>();
   private static final List<Lit> LITS = new ArrayList<>();

   static {
      List<House> first = GateB2Street.houses(0), second = GateB2Street.houses(1);
      for (House h : first) {
         HOUSES.add(new Numbered(h, HOUSES.size(), second.contains(h) ? 3 : 1));
      }
      for (House h : second) {
         if (!first.contains(h)) {
            HOUSES.add(new Numbered(h, HOUSES.size(), 2));
         }
      }
      for (int i = 0; i < STRINGS.length; i++) {
         for (int k = 0; k < ON_STRING; k++) {
            double[] at = onString(i, k);
            LITS.add(new Lit("s" + i + "_" + k, 3, at[0], at[1], at[2]));
         }
      }
      for (Numbered n : HOUSES) {
         House h = n.house();
         int u = (h.from() + h.to()) / 2;
         for (int f = 0; f < h.storeys(); f++) {
            LITS.add(new Lit("h" + n.number() + "_" + f, n.stands(), h.x(u, 0), h.base() + 7 * f, h.z(u, 0)));
         }
      }
      double[][] stalls = GateB2Street.stalls();
      for (int i = 0; i < stalls.length; i++) {
         LITS.add(new Lit("stall" + i, 3, stalls[i][0], stalls[i][1], stalls[i][2]));
      }
      LITS.add(new Lit("yard1", 1, -44, 6, -4));
      LITS.add(new Lit("yard2", 2, 44, 6, -4));
      LITS.add(new Lit("loft", 2, -48, 18, -3));
   }

   /** Everything that is lit in the place, for the art and for the ending. */
   public static List<Lit> lits() {
      return LITS;
   }

   /** Bones that stand in one arrangement only. */
   public static final List<Lit> BODIES = List.of(new Lit("racks", 1, 0, 0, 0), new Lit("cloths", 2, 0, 0, 0), new Lit("cloths2", 2, 0, 0, 0), new Lit("lines1", 1, 0, 0, 0), new Lit("lines2", 2, 0, 0, 0), new Lit("lofty", 2, 0, 0, 0));

   private GateB2Shapes() {
   }

   private static double[] end(int i, int s) {
      double[] q = STRINGS[i];
      int z = (int)q[0];
      double half = GateB2Street.half(z) + .5;
      return v(s * half, GateB2Street.level(z) + q[1] + (hash(i, 6, 4) - .5) * 2 * s, q[0] + s * q[2] / 2);
   }

   /** Half the width of the way that is kept clear over the street, so that the Great Mask is seen from the way in: wider the farther up. */
   static double clear(double z) {
      return z > 45 ? 0 : Math.min(8.4, .8 + (56 - z) * .098);
   }

   /** Where the k-th lantern of a string hangs from. */
   static double[] onString(int i, int k) {
      double z = STRINGS[i][0], half = GateB2Street.half((int)z) + .5, free = clear(z), q = (k + 1) / (ON_STRING + 1.0);
      if (free > 0) {
         // three to one side and four to the other, by turns
         int left = i % 2 == 0 ? 4 : 3, n = k < left ? left : ON_STRING - left, j = k < left ? left - 1 - k : k - left;
         double x = free + (half - .9 - free) * (j + .3 + .3 * hash(i, k, 12)) / n;
         q = .5 + (k < left ? -x : x) / (2 * half);
      }
      double[] p = mix(end(i, -1), end(i, 1), q);
      p[1] -= STRINGS[i][3] * 4 * q * (1 - q);
      return p;
   }

   // ---------------------------------------------------------------- small things made often

   /** A lantern hanging from this point: six-sided, a dark cap and foot, a gold tassel. Ten boxes. */
   static void lantern(SculptProps s, double x, double y, double z, double size, Mat light) {
      s.blocksAt(x, y, z, hash((int)(x * 7), (int)(y * 3), (int)(z * 7)) * 60);
      s.disc(v(0, -.95 * size, 0), v(0, 1, 0), .62 * size, .72 * size, 3, light);
      s.disc(v(0, -.95 * size, 0), v(0, 1, 0), .46 * size, 1.14 * size, 3, light);
      s.box(-.27 * size, -.4 * size, -.27 * size, .27 * size, -.26 * size, .27 * size, INK);
      s.box(-.27 * size, -1.64 * size, -.27 * size, .27 * size, -1.5 * size, .27 * size, INK);
      s.box(-.05 * size, -.28 * size, -.05 * size, .05 * size, 0, .05 * size, INK);
      s.box(-.06 * size, -2.3 * size, -.06 * size, .06 * size, -1.62 * size, .06 * size, GOLDM);
      s.blocksAt(0, 0, 0, 0);
   }

   /** One of the market's masks, a hand's breadth or a house high: its middle here, looking toward {@code turn}. */
   static void mask(SculptProps s, double x, double y, double z, double turn, double size, int kind) {
      s.blocksAt(x, y, z, turn);
      double q = size;
      Mat face = switch (kind % 5) {
         case 1 -> SILKR;
         case 2 -> GOLDM;
         case 3 -> INK;
         case 4 -> CREAM;
         default -> PORC;
      }, line = kind % 5 == 3 ? REDEYE : INK;
      s.box(-.42 * q, -.1 * q, -.05 * q, .42 * q, .5 * q, .08 * q, face);
      s.box(-.32 * q, -.5 * q, -.04 * q, .32 * q, -.08 * q, .09 * q, face);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * .08 * q, .1 * q, .1 * q), v(k * .32 * q, (kind % 2 == 0 ? .2 : .06) * q, .1 * q), v(0, 1, 0), .1 * q, .04 * q, line);
         if (kind % 5 == 1 || kind % 5 == 3) {
            s.bar(v(k * .26 * q, .48 * q, 0), v(k * .46 * q, .86 * q, -.04 * q), v(1, 0, 0), .13 * q, .1 * q, kind % 5 == 1 ? GOLDM : SILKR);
         }
      }
      s.box(-.13 * q, -.3 * q, .08 * q, .13 * q, -.2 * q, .12 * q, kind % 5 == 1 ? INK : SILKR);
      s.blocksAt(0, 0, 0, 0);
   }

   private static double turn(int way) {
      return way == GateB2Street.WEST ? -90 : way == GateB2Street.EAST ? 90 : way == GateB2Street.SOUTH ? 0 : 180;
   }

   /** A box on a front: along it, up, and outward from its line (positive is into the house). */
   private static void on(SculptProps s, House h, double u0, double u1, double y0, double y1, double d0, double d1, Mat m) {
      double x0 = px(h, u0, d0), x1 = px(h, u1, d1), z0 = pz(h, u0, d0), z1 = pz(h, u1, d1);
      s.part(Math.min(x0, x1), y0, Math.min(z0, z1), Math.max(x0, x1), y1, Math.max(z0, z1), m);
   }

   private static double px(House h, double u, double d) {
      return h.way() == GateB2Street.WEST ? h.front() + d : h.way() == GateB2Street.EAST ? h.front() - d : u;
   }

   private static double pz(House h, double u, double d) {
      return h.way() == GateB2Street.NORTH ? h.front() + d : h.way() == GateB2Street.SOUTH ? h.front() - d : u;
   }

   private static double[] p(House h, double u, double y, double d) {
      return v(px(h, u, d), y, pz(h, u, d));
   }

   // ---------------------------------------------------------------- the hall

   static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < STRINGS.length; i++) {
         double[] a = end(i, -1), b = end(i, 1);
         s.bone("w" + i, "root", mix(a, b, .5));
         s.tube(a, b, STRINGS[i][3], .09, INK);
         for (int k = 0; k < ON_STRING; k++) {
            double[] at = onString(i, k);
            s.bone("s" + i + "_" + k, "w" + i, at);
            lantern(s, at[0], at[1], at[2], .95 + .4 * hash(i, k, 8), hash(i, k, 9) > .27 ? REDL : ORANGEL);
         }
      }
      for (Numbered n : HOUSES) {
         House h = n.house();
         for (int f = 0; f < h.storeys(); f++) {
            s.bone("h" + n.number() + "_" + f, "root", p(h, (h.from() + h.to()) / 2.0, h.base() + 7 * f + 3, -1));
            front(s, h, f);
         }
      }
      double[][] stalls = GateB2Street.stalls();
      for (int i = 0; i < stalls.length; i++) {
         s.bone("stall" + i, "root", v(stalls[i][0], stalls[i][1] + 3, stalls[i][2]));
         stall(s, stalls[i], i);
      }
      yardThings(s);
      market(s);
      far(s);
   }

   /** What is drawn on one storey of a house: paper with light behind it, the lattice, shadows of those within, lanterns under the eave, turned-up corners. */
   private static void front(SculptProps s, House h, int f) {
      int w = f, y0 = h.base() + 7 * f;
      for (int k = 0; k < h.bays(); k++) {
         int kind = h.bay(f, k);
         double a = h.post(k) + .5, b = h.post(k + 1) - .5;
         if (kind == GateB2Street.LIT) {
            on(s, h, a, b, y0 + 1, y0 + 5, w + .2, w + .32, hash(h.seed(), f, k) < .24 ? PAPERR : PAPER);
            for (int g = 1; g < 3; g++) {
               double u = a + (b - a) * g / 3;
               on(s, h, u - .06, u + .06, y0 + 1, y0 + 5, w - .26, w - .14, DARKW);
            }
            on(s, h, a, b, y0 + 3.2, y0 + 3.36, w - .24, w - .12, DARKW);
            on(s, h, a, b, y0 + 1, y0 + 1.16, w - .3, w - .1, LACQ);
            if (hash(h.seed(), f + 3, k) < .36) {
               // somebody at home, or his robe on a hook: nobody ever moves
               double u = a + (b - a) * (.3 + .4 * hash(h.seed(), k, 5));
               on(s, h, u - .5, u + .5, y0 + 1, y0 + 2.5, w + .1, w + .18, SHADOW);
               on(s, h, u - .28, u + .28, y0 + 2.5, y0 + 3.15, w + .1, w + .18, SHADOW);
            }
         } else if (kind == GateB2Street.SHOP && !h.closed()) {
            // masks on the back wall and one large one hung out
            int n = (int)Math.floor((b - a) / .95);
            for (int r = 0; r < 2; r++) {
               for (int i = 0; i < n; i++) {
                  double[] at = p(h, a + .5 + (b - a - 1) * (n == 1 ? .5 : i / (n - 1.0)), y0 + 2.2 + r * 1.25, 2.38);
                  mask(s, at[0], at[1], at[2], turn(h.way()), .8, (int)(97 * hash(h.seed(), i + 9 * r, k)));
               }
            }
            double[] at = p(h, (a + b) / 2, y0 + 3.9, 1);
            lantern(s, at[0], at[1] + 1, at[2], .8, ORANGEL);
            // a short curtain over the opening, in strips
            int strips = Math.max(2, (int)Math.round(b - a));
            for (int i = 0; i < strips; i++) {
               double u = a + (b - a) * i / strips;
               on(s, h, u + .04, u + (b - a) / strips - .04, y0 + 3.75 + .12 * hash(i, k, h.seed()), y0 + 5, -.12, -.04, i % 2 == 0 ? SILKR : SILKB);
            }
         }
      }
      if (h.row() && f + 1 < h.storeys()) {
         return;
      }
      int span = h.to() - h.from(), n = Math.max(1, Math.round(span / 4.5F));
      for (int k = 0; k < n; k++) {
         double[] at = p(h, h.from() + (k + .5) * span / n, y0 + 4.75, w - 1.7);
         if (!(h.closed() && f == 0)) {
            lantern(s, at[0], at[1], at[2], .78, hash(k, f, h.seed() + 2) > .3 ? REDL : ORANGEL);
         }
      }
      // corners turned up to the sky
      for (int e = -1; e <= 1; e += 2) {
         double u = e < 0 ? h.from() - .9 : h.to() + .9;
         double[] a = p(h, u, y0 + 5.62, w - 1.5), b = p(h, u + e * .42, y0 + 5.74, w - 2.5), c = p(h, u + e * .62, y0 + 6.12, w - 3), d = p(h, u + e * .7, y0 + 6.62, w - 3.2);
         s.limb(a, b, .34, ROOFT);
         s.limb(b, c, .26, ROOFT);
         s.limb(c, d, .17, GOLDM);
      }
      on(s, h, h.from() - 1, h.to() + 1, y0 + 4.86, y0 + 5.02, w - 2.6, w - 2.4, LACQ);
      if (f == 0 && !h.row() && !h.closed()) {
         // its sign: a long cloth with a painted mask and no name
         double u = h.post(1);
         on(s, h, u - .08, u + .08, y0 + 5.6, y0 + 5.76, -2.6, -.4, DARKW);
         on(s, h, u - .05, u + .05, y0 + 2.3, y0 + 5.6, -2.3, -1.1, hash(h.seed(), 1, 1) < .5 ? SILKR : GOLDCLOTH);
         on(s, h, u - .09, u + .09, y0 + 2.2, y0 + 2.36, -2.4, -1, LACQ);
         on(s, h, u - .09, u + .09, y0 + 3.5, y0 + 4.6, -2.05, -1.35, PORC);
         on(s, h, u - .11, u + .11, y0 + 3.75, y0 + 3.9, -1.85, -1.55, SILKR);
      }
   }

   private static void stall(SculptProps s, double[] at, int i) {
      double x = at[0], y = at[1], z = at[2];
      int out = x < 0 ? 1 : -1;
      // the awning in stripes, its scalloped hem, the posts before it
      for (int k = 0; k < 8; k++) {
         double q = z - 3.3 + (k + .5) * 6.6 / 8;
         Mat m = k % 2 == 0 ? SILKR : CREAM;
         s.bar(v(x - out * .9, y + 4.5, q), v(x + out * 2.4, y + 3.4, q), v(0, 0, 1), 6.6 / 8, .12, m);
         s.box((x + out * 2.4 - .05) * 1, y + 3 - .12 * (k % 2), q - .38, x + out * 2.4 + .05, y + 3.42, q + .38, m);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(x + out * 2.3, y, z + k * 3.1), v(x + out * 2.3, y + 3.4, z + k * 3.1), .16, LACQ);
      }
      // a board of masks behind the counter, more on it
      s.box(x - out * .9 - .06, y + 1.3, z - 2.9, x - out * .9 + .06, y + 4.3, z + 2.9, DARKW);
      double turn = out > 0 ? 90 : -90;
      for (int r = 0; r < 2; r++) {
         for (int k = 0; k < 5; k++) {
            mask(s, x - out * .78, y + 2 + r * 1.2, z - 2.2 + k * 1.1, turn, .92, (int)(83 * hash(i, r, k)));
         }
      }
      for (int k = 0; k < 4; k++) {
         mask(s, x + out * .1, y + 1.95, z - 1.8 + k * 1.2, turn + 14 * (hash(i, k, 6) - .5), .72, (int)(71 * hash(i, 5, k)));
      }
      for (int k = -1; k <= 1; k++) {
         lantern(s, x + out * 1.7, y + 3.55, z + k * 2.2, .62, k == 0 ? ORANGEL : REDL);
      }
   }

   private static void yardThings(SculptProps s) {
      // the Mender's racks: blank faces, drying
      s.bone("racks", "root", v(-48, 5, -5));
      for (int[] r : GateB2Street.RACKS) {
         double x = -r[0], z = r[1];
         for (int k = 0; k < 3; k++) {
            s.limb(v(x, 4.7 + k * 1.05, z - 2.6), v(x, 4.7 + k * 1.05, z + 2.6), .14, DARKW);
         }
         for (int k = 0; k < 10; k++) {
            int side = k % 2 == 0 ? 1 : -1;
            mask(s, x + side * .16, 4.95 + k / 4 * .95, z - 1.9 + (k % 4) * 1.25, side * 90, .84, hash(r[0], r[1], k) < .82 ? 0 : 4);
         }
      }
      s.bone("yard1", "root", v(-44, 6, -4));
      s.bone("yard2", "root", v(44, 6, -4));
      for (int side = -1; side <= 1; side += 2) {
         s.bone(side < 0 ? "yard1" : "yard2", "root", v(side * 44, 6, -4));
         for (int[] p : new int[][] {{38, -17}, {57, -17}, {57, 9}, {38, 9}}) {
            lantern(s, side * p[0], 8.9, p[1], 1.2, ORANGEL);
         }
         for (int k = 0; k < 4; k++) {
            lantern(s, side * (17 + k * 5.5), 6.2, k % 2 == 0 ? 34.9 : 40.1, .8, REDL);
            lantern(s, side * 30.4, 6.4 + Math.min(4, k * 1.4), 31 - k * 6, .8, k == 2 ? ORANGEL : REDL);
         }
         // over the steps to the terrace
         for (int k = 0; k < 3; k++) {
            lantern(s, side * (23.5 + k * 2.4), 13.9, -4, .8, k == 1 ? ORANGEL : REDL);
         }
      }
      // the Dyers' cloth, hanging in the way
      for (int set = 0; set < 2; set++) {
         s.bone(set == 0 ? "cloths" : "cloths2", "root", v(46, 11.4, set == 0 ? -17 : 9));
         for (int k = 0; k < 7; k++) {
            double x = 39.6 + k * 2 + (k > 3 ? 1.2 : 0), z = set == 0 ? -10.5 : -3 + (k % 3) * 3.4;
            Mat m = (k + set) % 3 == 0 ? GOLDCLOTH : (k + set) % 3 == 1 ? SILKR : DYE;
            s.bar(v(x, 11.4, z), v(x + .1, 7.4, z + .12), v(1, 0, 0), 1.7, .07, m);
            s.bar(v(x + .1, 7.5, z + .12), v(x - .05, 4.7 + .5 * hash(k, set, 3), z - .1), v(1, 0, 0), 1.66, .07, m);
         }
         double z = set == 0 ? -10.5 : 0;
         s.limb(v(38.6, 11.45, z), v(54.4, 11.45, z), .16, DARKW);
      }
      // washing lines, the Tumblers' road
      s.bone("lines", "root", v(0, 8, 26));
      for (double[] l : MARKET_LINES) {
         line(s, l, 1);
      }
      s.bone("lines1", "root", v(-44, 12, 0));
      for (double[] l : YARD_LINES) {
         line(s, l, -1);
      }
      s.bone("lines2", "root", v(44, 12, 0));
      for (double[] l : YARD_LINES) {
         line(s, l, 1);
      }
      s.bone("loft", "root", v(-48, 20, -3));
      for (int k = 0; k < 6; k++) {
         lantern(s, -55 + k % 3 * 7, 20.9, k < 3 ? -8 : 2, 1.05, k % 2 == 0 ? ORANGEL : REDL);
      }
      lantern(s, -30, 19.6, 3, .8, REDL);
      lantern(s, -31, 19.8, -4, .8, ORANGEL);
      s.bone("lofty", "root", v(-48, 18, -3));
      for (int k = 0; k < 7; k++) {
         mask(s, -57.3, 18.6, -11 + k * 2.6, 90, 1, k * 3);
      }
      for (int[] t : new int[][] {{-45, -9}, {-52, 3}, {-44, 4}}) {
         cup(s, t[0] - .5, 16.02, t[1] + .4);
         cup(s, t[0] + .7, 16.02, t[1] + .1);
      }
   }

   private static void line(SculptProps s, double[] l, int side) {
      double[] a = v(side * l[0], l[1], l[2]), b = v(side * l[3], l[4], l[5]);
      s.tube(a, b, .35, .07, CREAM);
      for (int k = 0; k < 6; k++) {
         double q = (k + .5 + .5 * hash(k, (int)l[2], 2)) / 6.6;
         double[] p = mix(a, b, q);
         if (hash(k, (int)l[2], 3) < .3 || side > 0 && Math.abs(p[0]) < Math.max(1.6, clear(l[2]) + .6) && l[0] < 0) {
            continue;
         }
         Mat m = k % 3 == 0 ? SILKB : k % 3 == 1 ? CREAM : GOLDCLOTH;
         double w = .7 + .5 * hash(k, (int)l[2], 4);
         s.box(p[0] - w, p[1] - 1.5 - .5 * hash(k, (int)l[2], 5), p[2] - .05, p[0] + w, p[1] - .1, p[2] + .05, m);
      }
   }

   private static void cup(SculptProps s, double x, double y, double z) {
      s.disc(v(x, y + .12, z), v(0, 1, 0), .13, .24, 3, PORC);
   }

   /** The rest of the market: tea things, three stalls that cook, the ropes and tassels of the great gate. */
   private static void market(SculptProps s) {
      s.bone("market", "root", v(0, 10, -3));
      for (int[] t : GateB2Street.TABLES) {
         for (int k = 0; k < 3; k++) {
            cup(s, t[0] - .9 + k * .9, 9.02, t[1] + .2 + .5 * (k % 2));
         }
         s.disc(v(t[0] + .4, 9.25, t[1] + .9), v(0, 1, 0), .24, .42, 4, LACQ);
         s.limb(v(t[0] + .6, 9.3, t[1] + .9), v(t[0] + .9, 9.44, t[1] + .9), .09, LACQ);
      }
      // the gate of the Great Mask: a rope as thick as a man with paper folds, tassels, gold on the beam
      s.bone("gate", "root", v(0, 47, -58));
      s.tube(v(-15, 46.8, -60), v(15, 46.8, -60), 1.5, .9, GOLDCLOTH);
      for (int k = 0; k < 6; k++) {
         double x = -11.5 + k * 4.6, y = 46.3 - 1.5 * (1 - Math.pow(x / 15, 2));
         for (int q = 0; q < 3; q++) {
            s.bar(v(x + (q % 2) * .5, y - q * .9, -59.6), v(x + ((q + 1) % 2) * .5, y - 1 - q * .9, -59.6), v(1, 0, 0), .9, .1, WHITEP);
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int k = 0; k < 5; k++) {
            s.disc(v(e * (4 + k * 4), 49.5, -61.3), v(0, 0, 1), 1, .5, 5, GOLDM);
         }
         // the ends of the roof
         s.limb(v(e * 28, 52.4, -59), v(e * 30.6, 53.4, -58.4), .9, LACQ);
         s.limb(v(e * 30.6, 53.4, -58.4), v(e * 32, 55.6, -58), .6, GOLDM);
         s.limb(v(e * 17, 59.4, -64.4), v(e * 19.4, 61.4, -64.4), .9, GOLDM);
         for (int k = 0; k < 3; k++) {
            lantern(s, e * (17 - .2), 42 - k * 7, -59.6, 2.1, k == 1 ? ORANGEL : REDL);
         }
         // cords from the beam to the ears of the mask
         s.limb(v(e * 12.6, 48, -61.6), v(e * 11.6, 38, -61.4), .34, SILKR);
         s.limb(v(e * 12.2, 36, -60.6), v(e * 12.6, 25, -60.4), .5, SILKR);
         s.disc(v(e * 12.6, 24.6, -60.4), v(0, 1, 0), .7, 1.6, 4, GOLDM);
      }
      // over the way in
      for (int k = -1; k <= 1; k++) {
         lantern(s, k * 4, 9, 62.2, 1.3, k == 0 ? ORANGEL : REDL);
      }
   }

   /** Beyond the houses: dark hills full of roofs, the lanterns let go into the sky, and what lies behind the mask in the morning. */
   private static void far(SculptProps s) {
      s.bone("hills", "root", v(0, 0, 0));
      for (int i = 0; i < 30; i++) {
         double a = Math.PI * 2 * i / 30 + .1 * hash(i, 1, 60), r = 96 + 90 * hash(i, 2, 60), x = Math.cos(a) * r, z = Math.sin(a) * r, top = -8 + 26 * hash(i, 3, 60) + r * .06, w = 16 + 14 * hash(i, 4, 60);
         if (z < -80 && Math.abs(x) < 70) {
            continue;
         }
         s.part(x - w, -40, z - w, x + w, top, z + w, HILL);
         s.part(x - w * .7, top, z - w * .7, x + w * .7, top + 5, z + w * .7, HILL);
         for (int k = 0; k < 4; k++) {
            double hx = x + (hash(i, k, 61) - .5) * w * 1.1, hz = z + (hash(i, k, 62) - .5) * w * 1.1, hy = top + 5 + 3 * hash(i, k, 63);
            s.part(hx - 3.4, top + 3, hz - 3.4, hx + 3.4, hy, hz + 3.4, HILL);
            s.part(hx - 4.4, hy, hz - 4.4, hx + 4.4, hy + 1, hz + 4.4, HILL);
            s.part(hx - 2.6, hy + 1, hz - 2.6, hx + 2.6, hy + 2.4, hz + 2.6, HILL);
         }
      }
      s.bone("hillLights", "root", v(0, 0, 0));
      for (int i = 0; i < 30; i++) {
         double a = Math.PI * 2 * i / 30 + .1 * hash(i, 1, 60), r = 96 + 90 * hash(i, 2, 60), x = Math.cos(a) * r, z = Math.sin(a) * r, top = -8 + 26 * hash(i, 3, 60) + r * .06, w = 16 + 14 * hash(i, 4, 60);
         if (z < -80 && Math.abs(x) < 70) {
            continue;
         }
         // on the side that looks at the market
         for (int k = 0; k < 7; k++) {
            double b = a + (hash(i, k, 65) - .5) * 1.7 * w / r, q = r - w * 1.43 - .5, y = top - 9 + 13 * hash(i, k, 67), d = .32 + .3 * hash(i, k, 68);
            s.part(Math.cos(b) * q - d, y, Math.sin(b) * q - d, Math.cos(b) * q + d, y + d * 2.4, Math.sin(b) * q + d, k % 4 == 0 ? ORANGEL : FAR);
         }
      }
      for (int b = 0; b < SKIES; b++) {
         s.bone("sky" + b, "root", v(0, 60, -40));
         for (int i = 0; i < 70; i++) {
            int n = b * 70 + i;
            double a = Math.PI * 2 * hash(n, 1, 81), r = 24 + 170 * Math.pow(hash(n, 2, 81), .7), x = Math.cos(a) * r, z = Math.sin(a) * r - 20, y = 40 + 95 * hash(n, 3, 81) + r * .1, q = .7 + 1.1 * hash(n, 4, 81) + r * .006;
            s.part(x - q / 2, y, z - q / 2, x + q / 2, y + q * 1.35, z + q / 2, hash(n, 5, 81) < .3 ? REDL : ORANGEL);
         }
      }
      // an ordinary morning: fields, hedges, low hills, mist
      s.bone("morning", "root", v(0, 0, -120));
      for (int j = 0; j < 9; j++) {
         double z1 = -76 - j * 16, z0 = z1 - 16, y = 9 - j * .7 + 2.4 * hash(j, 1, 90);
         for (int k = -4; k <= 4; k++) {
            double x = k * (15 + j * 2.4) + 9 * (hash(j, k, 91) - .5), w = 9 + j * 1.5;
            s.part(x - w, y - 7, z0, x + w, y + 1.6 * hash(j, k, 92), z1, hash(j, k, 93) < .5 ? FIELD : FIELDG);
            if (hash(j, k, 94) < .7) {
               s.part(x - w, y, z1 - .9, x + w * .6, y + 2.2 + 1.4 * hash(j, k, 95), z1, HEDGE);
            }
            if (hash(j, k, 96) < .3) {
               s.part(x - .4, y, z1 - 5, x + .4, y + 5, z1 - 4.2, HEDGE);
               s.part(x - 2.4, y + 3.6, z1 - 7, x + 2.4, y + 7.4, z1 - 2.2, HEDGE);
               s.part(x - 1.6, y + 7.4, z1 - 6.2, x + 1.6, y + 9, z1 - 3, HEDGE);
            }
         }
         s.part(-70 - j * 10, y + 1.6, z0 + 2, 70 + j * 10, y + 1.9, z0 + 6, MIST);
      }
      for (int k = 0; k < 11; k++) {
         double x = -150 + k * 30, h = 9 + 9 * hash(k, 1, 97);
         s.part(x - 26, -10, -236, x + 26, h, -220, DAWNHILL);
         s.part(x - 15, h, -236, x + 15, h + 4, -222, DAWNHILL);
         s.part(x - 34 + 12, -10, -262, x + 34 + 12, h + 9 + 6 * hash(k, 2, 97), -250, DAWNFAR);
      }
   }

   // ---------------------------------------------------------------- the Great Mask

   /** Where the crack runs at this height: it bends twice. */
   static double crack(double y) {
      return y > 5 ? 1.5 - (y - 5) * .12 : y > -4 ? .2 + (y + 4) * .145 : .2 + (-4 - y) * .1;
   }

   /** 23 wide, 27 high, its middle at the origin, looking south. Two leaves on hinges at the posts. */
   static void greatmask(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         s.bone("leaf" + n, "root", v(side * 12.2, 0, -.6));
         for (int y = -13; y <= 13; y++) {
            double round = Math.sqrt(Math.max(0, 1 - Math.pow(y / 14.5, 2))), w = 11.5 * round * (y < 0 ? 1 + .02 * y : 1), c = crack(y + .5);
            // three courses of curve, thickest in the middle
            for (int k = 0; k < 3; k++) {
               double e = w * (k == 0 ? 1 : k == 1 ? .84 : .6), in = c + side * .1, z0 = -1.2 + k * .9 * round, z1 = z0 + 1 * round + .3;
               if (side < 0 && -e < in || side > 0 && e > in) {
                  s.box(side < 0 ? -e : in, y, z0, side < 0 ? in : e, y + 1.02, z1, k == 0 ? LARGEC : k == 1 ? LARGEB : LARGE);
               }
            }
            if (side < 0) {
               // behind the crack it is dark
               s.box(c - .6, y, -1.5, c + .7, y + 1.02, -1.24, INK);
            }
         }
         // the socket of the eye, its light, its lid, its brow
         s.bar(v(side * 2.2, 1.5, 1.5), v(side * 8.4, 4.4, 1.1), v(0, 1, 0), 2.9, .9, INK);
         s.bone("eye" + n, "leaf" + n, v(side * 5, 3, 1.6));
         s.bar(v(side * 3, 1.9, 1.8), v(side * 7.5, 4, 1.4), v(0, 1, 0), 1.7, .7, REDEYE);
         s.bone("lid" + n, "leaf" + n, v(side * 5.2, 4.3, 1.6));
         s.bar(v(side * 2.4, 3.1, 1.95), v(side * 8.1, 5.7, 1.55), v(0, 1, 0), 1.5, .7, LARGEB);
         s.bone("brow" + n, "leaf" + n, v(side * 5, 8, 1.6));
         s.bar(v(side * 2.2, 6.7, 1.7), v(side * 5.6, 8.6, 1.6), v(0, 1, 0), 1.3, .8, SILKR);
         s.bar(v(side * 5.4, 8.5, 1.55), v(side * 8.6, 9, .9), v(0, 1, 0), 1.1, .8, SILKR);
         s.bone("leaf" + n, "root", null);
         s.disc(v(side * 6.7, -3.4, 1.05), v(side * .16, 0, 1), 1.9, .5, 6, SILKR);
         // painted lines from the eyes, as an actor has them
         s.bar(v(side * 8.4, 3.6, .75), v(side * 9.7, .4, .3), v(0, 1, 0), .5, .5, SILKR);
         s.bar(v(side * 9, 6.6, .45), v(side * 10.3, 4.6, .1), v(0, 1, 0), .4, .5, GOLDM);
         // half a nose, half a mouth
         s.bar(v(side * .7 + .2, 1.6, 1.9), v(side * .9 + .2, -2.6, 2.5), v(1, 0, 0), 1, 1, LARGE);
         s.box(Math.min(side * .2, side * 1.7), -3.6, 1.4, Math.max(side * .2, side * 1.7), -2.7, 2.6, LARGE);
         s.bone("mouth" + n, "leaf" + n, v(0, -7, 1.6));
         s.box(Math.min(side * .28, side * 3), -7.6, 1.3, Math.max(side * .28, side * 3), -6.4, 1.86, INK);
         s.bone("lip" + n, "leaf" + n, v(0, -6.2, 1.6));
         s.bar(v(side * .3, -6.35, 1.8), v(side * 3.4, -5.9, 1.55), v(0, 1, 0), .8, .7, SILKR);
         s.bone("low" + n, "leaf" + n, v(0, -7.6, 1.6));
         s.bar(v(side * .3, -7.8, 1.8), v(side * 2.8, -7.4, 1.55), v(0, 1, 0), .9, .7, SILKR);
         s.bone("leaf" + n, "root", null);
         // hinges of old copper
         for (int k = -1; k <= 1; k++) {
            s.box(Math.min(side * 10.6, side * 12.8) + (k == 0 ? 0 : -side * 1.4), k * 8 - .7, -1.7, Math.max(side * 10.6, side * 12.8) + (k == 0 ? 0 : -side * 1.4), k * 8 + .7, -.9, Sculpt.OLDBRASS);
         }
      }
      // the coin on the forehead, over the crack
      s.bone("leafL", "root", null);
      s.disc(v(.3, 10.6, 1.5), v(0, 0, 1), 1.9, .9, 6, GOLDM);
      s.box(-.2, 10.1, 1.9, .8, 11.1, 2.1, INK);
      // the light that comes through
      s.bone("dawn", "root", v(.8, 0, -.9));
      for (int y = -13; y <= 13; y++) {
         double c = crack(y + .5);
         s.box(c - .1, y, -1.2, c + .1, y + 1.02, 2, DAWN);
      }
      // shutters under the chin
      for (int k = 0; k < 7; k++) {
         s.bone("slat" + k, "root", v(0, -13.6 - k * .86, -1.2));
         s.box(-14.4, -14.4 - k * .86, -1.6, 14.4, -13.6 - k * .86, -1.2 + .12 * (k % 2), k % 2 == 0 ? LACQ : DARKW);
      }
      s.bone("sill", "root", v(0, -13, -1));
      s.box(-14.6, -13.7, -1.9, 14.6, -12.7, -.7, DARKW);
      for (int k = -2; k <= 2; k++) {
         s.disc(v(k * 5.6, -13.2, -.6), v(0, 0, 1), .5, .3, 4, GOLDM);
      }
   }

   // ---------------------------------------------------------------- things that stand alone

   static final int SECTIONS = 5, SLATS = 6;

   /** The row of shop shutters before the court: its foot at the origin, 26 wide, in five parts. */
   private static void shutter(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-13.5, 4, -.5, 13.5, 5.1, .6, DARKW);
      s.box(-13.5, 5, -.7, 13.5, 5.3, .9, LACQ);
      for (int k = 0; k <= SECTIONS; k++) {
         double x = -13.3 + 26.6 * k / SECTIONS;
         s.limb(v(x, 0, 0), v(x, 5, 0), .5, LACQ);
         s.disc(v(x, 4.5, .6), v(0, 0, 1), .36, .3, 4, GOLDM);
      }
      for (int k = 0; k < SECTIONS; k++) {
         double x0 = -13.3 + 26.6 * k / SECTIONS + .25, x1 = x0 + 26.6 / SECTIONS - .5, m = (x0 + x1) / 2;
         for (int j = 0; j < SLATS; j++) {
            double y1 = 4 - j * 4.0 / SLATS, y0 = y1 - 4.0 / SLATS + .03;
            s.bone("r" + k + "_" + j, "root", v(m, y1, 0));
            s.box(x0, y0, -.12, x1, y1, .1 + .08 * (j % 2), j % 2 == 0 ? DARKW : SLAT);
            // one face painted over each part, slat by slat: only together are they a face
            if (j == 1) {
               s.box(m - 1.5, y0, .1, m - .4, y0 + .22, .24, SILKR);
               s.box(m + .4, y0, .1, m + 1.5, y0 + .22, .24, SILKR);
            } else if (j == 2) {
               s.box(m - 1.3, y0 + .1, .1, m - .5, y0 + .3, .24, PORC);
               s.box(m + .5, y0 + .1, .1, m + 1.3, y0 + .3, .24, PORC);
            } else if (j == 4) {
               s.box(m - .5, y0 + .15, .1, m + .5, y0 + .45, .24, SILKR);
            }
         }
      }
   }

   /** A string that can be cut: the middle of its line on the ground at the origin, eleven over it the wire. */
   private static void string(SculptProps s, double half, int seed) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("wire", "root", v(0, 11, 0));
      s.tube(v(-half, 11, 0), v(half, 11, 0), 1.6, .1, INK);
      int n = (int)Math.round(half * 2 / 3.6);
      for (int k = 0; k < n; k++) {
         double q = (k + .5) / n;
         if (half > 15 && Math.abs(q - .5) * 2 * half < 5) {
            continue;
         }
         double x = -half + 2 * half * q, y = 11 - 6.4 * q * (1 - q);
         s.bone("l" + k, "wire", v(x, y, 0));
         lantern(s, x, y, 0, .9 + .25 * hash(k, seed, 3), k % 3 == 1 ? ORANGEL : REDL);
      }
   }

   /** The brass cleat a string is tied to, its wall behind it (north). */
   private static void cleat(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-.3, .8, -.12, .3, 1.8, .06, DARKW);
      s.limb(v(0, 1.3, 0), v(0, 1.3, .3), .16, Sculpt.BRASS);
      s.limb(v(0, .95, .3), v(0, 1.65, .3), .13, Sculpt.BRASS);
      for (int k = 0; k < 3; k++) {
         s.bar(v(-.14, 1.12 + k * .13, .3), v(.14, 1.2 + k * .13, .32), v(0, 1, 0), .07, .22, CREAM);
      }
      s.bone("rope", "root", v(0, 1.3, .3));
      s.limb(v(0, 1.4, .3), v(0, 11, 0), .09, CREAM);
      s.bone("tassel", "root", v(0, 1, .34));
      s.box(-.09, .72, .28, .09, .98, .44, GOLDM);
      s.box(-.13, .1, .26, .13, .74, .46, SILKR);
   }

   /** The paper carp on its broken wagon: 18 long, across the steps, its head to the east. */
   private static void carp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      // the wagon under it, one axle gone
      s.bar(v(-8, .9, 0), v(8, 1.7, 0), v(0, 0, 1), 3.6, .4, DARKW);
      for (int k = 0; k < 7; k++) {
         s.box(-7.8 + k * 2.4, .7 + k * .12, -2, -7.4 + k * 2.4, 1.6 + k * .12, 2, LACQ);
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int q = -1; q <= 1; q += 2) {
            if (e < 0 && q > 0) {
               // a wheel lies on the steps
               s.ring(v(-10, .3, 2.6), v(.1, 1, .15), 1.3, .25, .3, 10, LACQ, 0);
               continue;
            }
            double[] c = v(e * 5.6, e < 0 ? .5 : 1.2, q * 2.1);
            s.ring(c, v(0, 0, 1), 1.3, .28, .34, 10, LACQ, 0);
            for (int k = 0; k < 3; k++) {
               double a = Math.PI * k / 3;
               s.limb(v(c[0] - Math.cos(a) * 1.2, c[1] - Math.sin(a) * 1.2, c[2]), v(c[0] + Math.cos(a) * 1.2, c[1] + Math.sin(a) * 1.2, c[2]), .16, DARKW);
            }
         }
      }
      s.limb(v(9, 1.2, 1), v(12.6, .2, 2.8), .3, DARKW);
      // the body: hoops with paper over them, light inside
      double last = 0;
      String parent = "root";
      for (int k = 0; k < 9; k++) {
         double x = 6 - k * 1.55, r = new double[] {2.2, 2.75, 3, 2.95, 2.7, 2.35, 1.9, 1.4, .95}[k], y = 4.8 + .25 * Math.sin(k * .7) - k * .06;
         String name = "seg" + k;
         s.bone(name, parent, v(x + .8, y, 0));
         s.disc(v(x, y, 0), v(1, 0, 0), r, 1.5, 4, k % 2 == 0 ? SCALE : SCALEP);
         s.ring(v(x + .75, y, 0), v(1, 0, 0), r + .06, .16, .14, 8, DARKW, 0);
         for (int q = 0; q < 6; q++) {
            // scales
            double a = Math.PI * (.12 + .76 * q / 5.0) + (k % 2) * .1;
            s.bar(v(x + .5, y + Math.sin(a) * (r + .06), Math.cos(a) * (r + .06)), v(x - .55, y + Math.sin(a) * (r + .2), Math.cos(a) * (r + .2)), v(0, -Math.cos(a), Math.sin(a)), r * .46, .09, q % 2 == 0 ? SILKR : GOLDCLOTH);
         }
         if (k > 1 && k < 7) {
            s.bar(v(x + .7, y + r, 0), v(x - .8, y + r + 1.5 - Math.abs(k - 4) * .2, 0), v(1, 0, 0), 1.3, .12, SILKR);
         }
         parent = name;
      }
      s.bone("tail", "seg8", v(-7.1, 4.6, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(-7, 4.6, 0), v(-10.4, 4.6 + e * 3, .3 * e), v(0, 1, 0), 1.8, .14, SILKR);
         s.bar(v(-7.2, 4.6, 0), v(-9.6, 4.6 + e * 1.5, 0), v(0, 1, 0), 1.6, .18, GOLDCLOTH);
      }
      s.bone("head", "root", v(6.6, 4.9, 0));
      s.disc(v(7.4, 4.9, 0), v(1, 0, 0), 2.05, 1.7, 4, SCALEP);
      s.disc(v(8.5, 4.8, 0), v(1, 0, 0), 1.6, 1.2, 4, SCALE);
      s.ring(v(9.2, 4.6, 0), v(1, -.1, 0), 1.1, .4, .5, 8, SILKR, 0);
      s.disc(v(9.05, 4.6, 0), v(1, 0, 0), .85, .2, 4, INK);
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(7.9, 5.8, e * 1.75), v(.2, .2, e), .72, .3, 5, PORC);
         s.disc(v(7.95, 5.82, e * 1.9), v(.2, .2, e), .36, .3, 4, INK);
         s.limb(v(8.9, 4.2, e * 1), v(10.2, 2.9, e * 1.5), .13, GOLDM);
         s.limb(v(10.2, 2.9, e * 1.5), v(10.5, 1.9, e * 1.3), .1, GOLDM);
         s.bone("fin" + (e < 0 ? "L" : "R"), "root", v(4, 3.6, e * 2.6));
         s.bar(v(4.4, 3.8, e * 2.5), v(2, 2.1, e * 4.7), v(1, 0, 0), 2.2, .12, SILKR);
         s.bone("head", "root", null);
      }
   }

   /** The mender's bench: a lamp, his tools, and the Lord's right-hand gold mask on its stand, looking east. */
   private static void bench(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-1, .95, -2, 1, 1.12, 2, DARKW);
      for (int k = -1; k <= 1; k += 2) {
         s.box(-.8, 0, k * 1.7 - .15, -.5, .96, k * 1.7 + .15, LACQ);
         s.box(.5, 0, k * 1.7 - .15, .8, .96, k * 1.7 + .15, LACQ);
      }
      s.limb(v(.3, 1.2, -1.4), v(.7, 1.2, -.9), .08, Sculpt.STEEL);
      s.limb(v(-.2, 1.2, -1.5), v(.3, 1.2, -1.7), .1, DARKW);
      s.disc(v(-.3, 1.24, 1.4), v(0, 1, 0), .26, .26, 4, GOLDM);
      s.disc(v(.3, 1.2, 1.5), v(0, 1, 0), .2, .16, 4, SILKR);
      mask(s, -.5, 1.5, -1.5, 80, .7, 0);
      s.limb(v(-.7, 1.1, 1.8), v(-.7, 3.6, 1.8), .12, LACQ);
      s.limb(v(-.7, 3.6, 1.8), v(-.1, 3.7, .9), .1, LACQ);
      lantern(s, -.1, 3.7, .9, .55, ORANGEL);
      s.limb(v(-.1, 1.1, 0), v(-.1, 1.7, 0), .2, DARKW);
      for (int e = -1; e <= 1; e += 2) {
         s.bone(e < 0 ? "maskL" : "maskR", "root", v(0, 1.5, 0));
         landlord(s, 0, 2.15, 0, 90, 1.25, e);
      }
      for (int k = 0; k < 3; k++) {
         s.bone("crack" + k, "root", v(.2, 2.1, 0));
         double z = (k - 1) * .3;
         s.limb(v(.27, 2.75 - k * .15, z), v(.27, 2.3, z + .16 - k * .1), .06, DAWN);
         s.limb(v(.27, 2.3, z + .16 - k * .1), v(.29, 1.75 + k * .1, z - .05), .05, DAWN);
      }
   }

   /** Half of the gold mask (or, with side 0, all of it), at any size. */
   static void landlord(SculptProps s, double x, double y, double z, double turn, double q, int side) {
      s.blocksAt(x, y, z, turn);
      for (int e = -1; e <= 1; e += 2) {
         if (side != 0 && e != side) {
            continue;
         }
         s.box(Math.min(0, e * .4 * q), -.1 * q, -.05 * q, Math.max(0, e * .4 * q), .5 * q, .12 * q, GOLDM);
         s.box(Math.min(0, e * .46 * q), -.55 * q, -.04 * q, Math.max(0, e * .46 * q), -.08 * q, .16 * q, GOLDM);
         s.box(Math.min(e * .04 * q, e * .42 * q), .16 * q, .1 * q, Math.max(e * .04 * q, e * .42 * q), .3 * q, .22 * q, Sculpt.OLDBRASS);
         s.box(Math.min(e * .1 * q, e * .32 * q), .04 * q, .1 * q, Math.max(e * .1 * q, e * .32 * q), .13 * q, .15 * q, INK);
         s.box(Math.min(0, e * .3 * q), -.36 * q, .14 * q, Math.max(0, e * .3 * q), -.24 * q, .19 * q, INK);
      }
      s.blocksAt(0, 0, 0, 0);
   }

   /** The stall that is shut, five wide; its front line at the origin, looking south. */
   private static void closed(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int j = 0; j < 7; j++) {
         s.bone("sh" + j, "root", v(0, 4.9 - j * .7, 0));
         s.box(-2.5, 4.2 - j * .7, -.1, 2.5, 4.88 - j * .7, .08 + .06 * (j % 2), DARKW);
      }
      s.bone("inner", "root", v(0, 1, -1.5));
      s.box(-2.2, .9, -2.3, 2.2, 1.06, -1.3, Sculpt.SPRUCE);
      s.box(-2.1, 0, -2.2, 2.1, .9, -2, DARKW);
      // an apron, folded; a cup that still steams; a broom by the door
      s.box(-1.7, 1.06, -2.1, -.9, 1.2, -1.5, SILKB);
      s.box(-1.66, 1.2, -2.06, -.94, 1.27, -1.54, CREAM);
      cup(s, .2, 1.06, -1.7);
      s.limb(v(2.85, .1, .6), v(2.6, 2.6, .25), .1, Sculpt.SPRUCE);
      s.bar(v(2.88, .02, .64), v(2.8, .7, .5), v(1, 0, 0), .5, .2, GOLDCLOTH);
      s.box(1, 1.06, -2.05, 1.8, 1.4, -1.5, LACQ);
      s.box(1.36, 1.2, -1.5, 1.44, 1.32, -1.44, GOLDM);
      s.bone("lid", "root", v(1.4, 1.4, -2.05));
      s.box(.97, 1.4, -2.08, 1.83, 1.5, -1.47, LACQ);
      s.bone("glint", "root", v(1.4, 1.36, -1.8));
      s.box(1.1, 1.36, -1.96, 1.7, 1.42, -1.6, DAWN);
      s.bone("within", "root", v(0, 3.4, -1.6));
      lantern(s, 0, 4.6, -1.6, .6, ORANGEL);
      s.bone("slit", "root", v(0, 2.8, -.2));
      for (int j = 1; j < 7; j++) {
         s.box(-2.3, 4.2 - j * .7 + .66, -.16, 2.3, 4.2 - j * .7 + .74, -.02, ORANGEL);
      }
      // the lantern of the new day, taken in till then
      s.bone("sign", "root", v(0, 5, 1.2));
      lantern(s, 0, 5, 1.2, 1.1, WHITEL);
   }

   /** The Morning Lamp: a plain white lantern on a pole, unlit. */
   private static void lamp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, .12, 0), v(0, 1, 0), .8, .24, 5, Sculpt.STONE);
      s.disc(v(0, .34, 0), v(0, 1, 0), .5, .24, 4, Sculpt.STONE);
      s.limb(v(0, .4, 0), v(0, 3.3, 0), .16, Sculpt.SPRUCE);
      s.limb(v(0, 3.3, 0), v(.85, 3.42, 0), .13, Sculpt.SPRUCE);
      s.limb(v(0, 2.7, 0), v(.5, 3.32, 0), .1, Sculpt.SPRUCE);
      s.bone("lantern", "root", v(.85, 3.4, 0));
      s.disc(v(.85, 2.55, 0), v(0, 1, 0), .5, 1.1, 4, WHITEP);
      s.disc(v(.85, 3.16, 0), v(0, 1, 0), .34, .14, 4, Sculpt.SPRUCE);
      s.disc(v(.85, 1.94, 0), v(0, 1, 0), .34, .14, 4, Sculpt.SPRUCE);
      s.limb(v(.85, 3.2, 0), v(.85, 3.42, 0), .06, INK);
      s.box(.8, 1.3, -.05, .9, 1.9, .05, WHITEP);
      s.bone("glimmer", "lantern", v(.85, 2, 0));
      s.disc(v(.85, 2.55, 0), v(0, 1, 0), .53, 1, 4, WHITEL);
   }

   private static void plate(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("plate", "root", v(0, 0, 0));
      s.disc(v(0, 0, 0), v(0, 1, 0), .56, .07, 5, PORC);
      s.disc(v(0, .05, 0), v(0, 1, 0), .36, .05, 4, SILKR);
      s.disc(v(0, .07, 0), v(0, 1, 0), .24, .05, 3, PORC);
   }

   /** Her robe on the paving when she has gone, and on it her own face, whole. */
   private static void fallen(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("heap", "root", v(0, 0, 0));
      for (int k = 0; k < 20; k++) {
         double a = Math.PI * 2 * k / 20, r = 2 + .7 * hash(k, 1, 5), c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * .35, .5 + .2 * hash(k, 2, 5), q * .35), v(c * r * .7, .22, q * r * .7), v(-q, 0, c), .62, .12, k % 3 == 0 ? SILKB : SILKR);
         s.bar(v(c * r * .66, .24, q * r * .66), v(c * r, .06, q * r), v(-q, 0, c), .8, .1, k % 3 == 0 ? SILKB : SILKR);
         s.bar(v(c * (r - .14), .1, q * (r - .14)), v(c * (r + .12), .05, q * (r + .12)), v(-q, 0, c), .84, .13, GOLDM);
      }
      s.disc(v(0, .5, 0), v(0, 1, 0), .8, .3, 6, SILKR);
      s.bar(v(-1.1, .55, .4), v(.9, .58, -.3), v(0, 0, 1), .5, .1, GOLDCLOTH);
      s.bone("face", "root", v(0, .8, 0));
      s.box(-.34, .7, -.5, .34, .84, .36, PORC);
      s.box(-.26, .72, .3, .26, .84, .6, PORC);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * .07, .86, -.06), v(e * .25, .86, -.14), v(0, 0, 1), .06, .04, INK);
         s.box(e * .2 - .06, .83, .06, e * .2 + .06, .87, .18, SILKR);
      }
      s.box(-.07, .83, .26, .07, .88, .34, SILKR);
   }

   /** A sky lantern that has come down: folded, out, at somebody's feet. */
   private static void folded(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, .1, 0), v(.1, 1, .05), .46, .14, 4, CREAM);
      s.disc(v(.04, .19, 0), v(-.06, 1, .1), .4, .06, 4, GOLDCLOTH);
      s.box(-.12, .2, -.12, .12, .26, .12, INK);
   }

   /** The parasol she throws away in a red gate, over the court. */
   private static void umbrella(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("top", "root", v(0, 0, 0));
      GateB2Bodies.canopy(s, 0, 9, 0, 27);
      s.limb(v(0, -46, 0), v(0, 9, 0), 1.2, LACQ);
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "greatmask" -> greatmask(s);
         case "shutter" -> shutter(s);
         case "string0" -> string(s, 13, 1);
         case "string1" -> string(s, 22, 2);
         case "string2" -> string(s, 20, 3);
         case "cleat" -> cleat(s);
         case "carp" -> carp(s);
         case "bench" -> bench(s);
         case "closed" -> closed(s);
         case "lamp" -> lamp(s);
         case "plate" -> plate(s);
         case "fallen" -> fallen(s);
         case "folded" -> folded(s);
         case "umbrella" -> umbrella(s);
         case "bigmask" -> mask(s, 0, 0, 0, 0, 2.2, 4);
         case "falsemask" -> GateB2Bodies.falsemask(s);
         default -> GateB2Bodies.make(name, s);
      }
   }
}
