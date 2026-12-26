package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Floor08House.Bed;
import com.sololeveling.Sculpt.Mat;

/** Everything carved on floor 8: the beds and who lies in them, the Great Sun, lamps, roots, the still, and the four who were planted. */
final class Floor08Shapes {
   static final Mat LEAF = mat(Sculpt.CLOTH, 0, 0, 0x4f8038, 0x44702f, 0x5c9142, 0x3b6429), LEAFD = mat(Sculpt.CLOTH, 0, 0, 0x33582c, 0x2b4c26, 0x3d6634), LEAFY = mat(Sculpt.CLOTH, 0, 0, 0x86ad48, 0x7a9f40, 0x95bd55),
      STEM = mat(Sculpt.CLOTH, 0, 0, 0x5f8a44, 0x547b3c, 0x6b984e), CANE = mat(Sculpt.PLANK, 0, 0, 0x8a7450, 0x7a6644, 0x99825c),
      ROOT = mat(Sculpt.CLOTH, 0, 0, 0xb7a78c, 0xa59678, 0xc6b79d), ROOTD = mat(Sculpt.CLOTH, 0, 0, 0x7f6f58, 0x71624d, 0x8d7c63), VEIN = mat(Sculpt.GLOW, .3, 0, 0x7a56b8),
      PALLID = mat(Sculpt.CLOTH, 0, 0, 0xcdbd9f, 0xc0b092, 0xd8caaf), PALLIDD = mat(Sculpt.CLOTH, 0, 0, 0xa3927a, 0x96866f, 0xb09f86),
      CLAY = mat(Sculpt.ROCK, 0, 0, 0xa3583a, 0x964f33, 0xb06443), CLAYD = mat(Sculpt.ROCK, 0, 0, 0x77402b, 0x6b3926, 0x834831), SOIL = mat(Sculpt.ROCK, 0, 0, 0x4a3726, 0x3f2e1f, 0x55402d),
      ROSE = mat(Sculpt.CLOTH, 0, 0, 0xd98aa6, 0xcc7a98, 0xe49db5), ROSED = mat(Sculpt.CLOTH, 0, 0, 0xa85674, 0x994b68, 0xb56381), CREAM = mat(Sculpt.CLOTH, 0, 0, 0xeae2cf, 0xddd4bf, 0xf4edde), DARKEYE = mat(Sculpt.CLOTH, 0, 0, 0x3a2430, 0x301c27),
      YELLOW = mat(Sculpt.CLOTH, 0, 0, 0xe0c244, 0xd2b338, 0xecd05a), YELLOWD = mat(Sculpt.CLOTH, 0, 0, 0xa8862c, 0x997a26, 0xb69436),
      MOONP = mat(Sculpt.GLOW, 2, 0, 0xcfe0ff), MOONB = mat(Sculpt.GLOW, 2, 0, 0x9dbcf6), BUD = mat(Sculpt.CLOTH, 0, 0, 0x7f9484, 0x728777, 0x8ca191),
      SUNW = mat(Sculpt.GLOW, 6, 0, 0xfbffd6), SUNY = mat(Sculpt.GLOW, 5, 0, 0xe6f08e), SUNG = mat(Sculpt.GLOW, 5, 0, 0xffd873), SUNGD = mat(Sculpt.GLOW, 4, 0, 0xf0ab48), SUNR = mat(Sculpt.GLOW, 4, 0, 0xff7a40), SUNRD = mat(Sculpt.GLOW, 3, 0, 0xd94a2c),
      LITLEAF = mat(Sculpt.GLOW, 1.5, 0, 0xc87a26), LITLEAF2 = mat(Sculpt.GLOW, 1.5, 0, 0xa8621c), SHADOW = mat(Sculpt.CLOTH, 0, 0, 0x1c120c, 0x150d08),
      GLAZE = mat(Sculpt.CRYSTAL, .2, 0, 0xa9d8c8, 0xc0e8da, 0x92c4b4), GLINT = mat(Sculpt.GLOW, .8, 0, 0xe8fff6), BALL = mat(Sculpt.GLOW, 1.5, 0, 0x4fd68a), ENAMEL = mat(Sculpt.TILE, 0, 0, 0xe2ded2, 0xd8d4c7), INK = mat(Sculpt.CLOTH, 0, 0, 0x2a1c10, 0x231709),
      SAIL = mat(Sculpt.CLOTH, 0, 0, 0xcfc4a6, 0xc3b798, 0xdacfb3), VERDI = mat(Sculpt.METAL, 0, 0, 0x4f9a83, 0x468c77, 0x5aa890), AGED = mat(Sculpt.METAL, 0, 0, 0x5d8a6a, 0x537c5f, 0x6b7a4a), GLASSV = mat(Sculpt.GLOW, .6, 0, 0x8a48e0), SLUG = mat(Sculpt.GLOW, 2, 0, 0xc9a2ff),
      HERB = mat(Sculpt.CLOTH, 0, 0, 0x8f9a5a, 0x818c4f, 0x9da867), HERBD = mat(Sculpt.CLOTH, 0, 0, 0x9c7f52, 0x8d7248, 0xab8d5e);
   static final Mat BRASS = Sculpt.BRASS, OLDBRASS = Sculpt.OLDBRASS, GOLD = Sculpt.GOLD, LINEN = mat(Sculpt.CLOTH, 0, 0, 0xe6dfcc, 0xd9d1bc, 0xf0eadb), IRON = Sculpt.IRON, OAK = Sculpt.OAK, BANDAGE = Sculpt.BANDAGE, STEEL = Sculpt.STEEL;
   private static final double[] UP = v(0, 1, 0), X = v(1, 0, 0), Z = v(0, 0, 1);

   private final SculptProps s;

   Floor08Shapes(SculptProps s) {
      this.s = s;
   }

   void make(String name) {
      this.s.blocksAt(0, 0, 0, 0);
      switch (name) {
         case "hall" -> this.hall();
         case "lamp" -> this.lamp(10, 9);
         case "wander" -> this.lamp(7, 3);
         case "cord" -> this.cord();
         case "ball" -> this.ball();
         case "winch" -> this.winch();
         case "blind" -> this.blind();
         case "gate_wide" -> this.gate(7);
         case "gate_small" -> this.gate(3);
         case "grasp" -> this.grasp();
         case "hedge" -> this.hedge();
         case "cutting" -> this.cutting();
         case "espalier" -> this.espalier();
         case "heliotrope" -> this.heliotrope();
         case "cloche" -> this.cloche();
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- small helps

   private static double[] add(double[] a, double x, double y, double z) {
      return v(a[0] + x, a[1] + y, a[2] + z);
   }

   private static double[] along(double[] a, double[] d, double l) {
      return v(a[0] + d[0] * l, a[1] + d[1] * l, a[2] + d[2] * l);
   }

   /** A pointed leaf, broad in its middle and drooping at the tip. */
   private void leaf(double[] from, double dx, double dy, double dz, double len, double wide, Mat m) {
      double[] d = norm(v(dx, dy, dz)), side = norm(cross(Math.abs(d[1]) > .95 ? X : UP, d)), mid = along(from, d, len * .58), tip = along(from, norm(v(d[0], d[1] - .35, d[2])), len);
      this.s.bar(from, mid, side, wide, wide * .16, m);
      this.s.bar(along(from, d, len * .5), tip, side, wide * .56, wide * .13, m);
   }

   private void fingers(double[] wrist, double[] d, double[] side, double size, double curl, Mat m) {
      double[] palm = along(wrist, d, size);
      this.s.bar(wrist, palm, side, size * .95, size * .42, m);
      for (int i = 0; i < 4; i++) {
         double k = (i - 1.5) * size * .27;
         double[] a = add(palm, side[0] * k, side[1] * k, side[2] * k), b = add(along(a, d, size * (.62 - .06 * Math.abs(i - 1.4))), side[0] * k * .35, side[1] * k * .35 - curl * size * .2, side[2] * k * .35), c = add(along(b, d, size * .45), 0, -curl * size * .5, 0);
         this.s.limb(a, b, size * .2, m);
         this.s.limb(b, c, size * .16, m);
      }
      double[] t = add(along(wrist, d, size * .3), side[0] * size * .45, side[1] * size * .45, side[2] * size * .45);
      this.s.limb(t, add(along(t, d, size * .6), side[0] * size * .3, side[1] * size * .3 - curl * size * .2, side[2] * size * .3), size * .2, m);
   }

   /** The brass toe tag of floor 5, with the sprout of those who were planted. Its string's end at the point; faces south. */
   private void tag(double x, double y, double z, double size, int number, boolean digits) {
      SculptProps s = this.s;
      double w = 2.4 * size, h = 7.5 * size, t = .32 * size;
      s.limb(v(x, y, z), v(x, y - 1.5 * size, z + .1), .3 * size, LINEN);
      double top = y - 1.1 * size;
      s.box(x - w, top - h, z - t, x + w, top - 1.3 * size, z + t, BRASS);
      s.box(x - w * .62, top - 1.35 * size, z - t * .94, x + w * .62, top, z + t * .94, BRASS);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(x + side * w * .95, top - 1.45 * size, z), v(x + side * w * .58, top - .1 * size, z), v(1, 1, 0), .5 * size, t * 2.3, GOLD);
      }
      s.box(x - .42 * size, top - 1.1 * size, z - t * 1.2, x + .42 * size, top - .35 * size, z + t * 1.2, INK);
      double f = z + t * 1.35;
      if (digits) {
         String text = String.format("%05d", number);
         for (int i = 0; i < 5; i++) {
            this.digit(x - w * .8 + i * w * .4, top - 3.7 * size, f, .56 * size, text.charAt(i) - '0');
         }
      } else {
         for (int i = 0; i < 5; i++) {
            s.box(x - w * .8 + i * w * .37, top - 3.6 * size, f - .06, x - w * .8 + i * w * .37 + .5 * size, top - 2.4 * size, f, INK);
         }
      }
      // the sprout
      s.box(x - .16 * size, top - 6.7 * size, f - .06, x + .16 * size, top - 5 * size, f, INK);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(x, top - 5.5 * size, f), v(x + side * 1.2 * size, top - 4.5 * size, f), v(-side, 1, 0), .7 * size, .08, INK);
      }
   }

   /** One stamped digit of seven strokes. */
   private void digit(double x, double y, double z, double w, int n) {
      int on = new int[] {0x77, 0x24, 0x5D, 0x6D, 0x2E, 0x6B, 0x7B, 0x25, 0x7F, 0x6F}[n];
      double h = w * 1.05, t = w * .22;
      double[][] bars = {{0, 2 * h, w, 2 * h}, {0, h, 0, 2 * h}, {w, h, w, 2 * h}, {0, h, w, h}, {0, 0, 0, h}, {w, 0, w, h}, {0, 0, w, 0}};
      for (int i = 0; i < 7; i++) {
         if ((on >> i & 1) != 0) {
            double[] b = bars[i];
            this.s.box(x + b[0] - t, y + b[1] - t, z - .05 - i * .004, x + b[2] + t, y + b[3] + t, z + i * .004, INK);
         }
      }
   }

   static int number(int house, int bed) {
      return 20000 + (house * 3989 + bed * 97 + (int)(hash(bed, house, 8) * 90)) % 12000;
   }

   // ---------------------------------------------------------------- the beds

   private void kerb(Bed b, int house, boolean digits) {
      SculptProps s = this.s;
      s.at(b.x(), b.y(), b.z(), 0, 1);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 16.6 - 1, -1, -40.5, side * 16.6 + 1, 2 + .1 * (b.n() & 1), 40.5, side < 0 ? OLDBRASS : BRASS);
         s.box(-15.6, -1, side * 40 - 1, 15.6, 1.8, side * 40 + 1, OLDBRASS);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(side * 16.6, 1.6, k * 40), v(side * 16.6, 3.6, k * 40), v(1, 0, 1), 2.6, 2.6, BRASS);
         }
      }
      // its stake at the south end, with the tag, and the older ones behind it
      s.limb(v(11.4, -1, 38), v(11.4, 21, 37), 1.1, OLDBRASS);
      s.limb(v(11.4, 20.6, 37), v(11.4, 21.2, 40), .8, OLDBRASS);
      int old = house == 6 ? 0 : 1 + (int)(3 * hash(b.n(), house, 3));
      for (int i = 0; i < old; i++) {
         s.box(8.9 - i * .5, 7.2 - i * .8, 38.6 - i * .55, 13.4 + i * .6, 17.6, 38.9 - i * .55, AGED);
      }
      this.tag(11.4, 21, 40, 1.7, number(house, b.n()), digits);
   }

   private void sown(Bed b) {
      SculptProps s = this.s;
      this.kerb(b, 2, false);
      double q = hash(b.n(), 1, 1) * 3 - 1.5;
      // a mound as long as somebody
      s.disc(v(q, .6, -25), UP, 6, 5, 4, SOIL);
      s.bar(v(q, 1.2, -19), v(q * .5, 1.6, 2), X, 17, 6.4, SOIL);
      s.bar(v(q * .8, 2, -16), v(q * .5, 2.2, -2), X, 11, 7.6, SOIL);
      s.bar(v(q * .5, .8, 0), v(0, .2, 26), X, 12, 5.4, SOIL);
      s.bar(v(-2.6, .4, 22), v(-3.2, 2, 28), X, 4.4, 4, SOIL);
      s.bar(v(2.8, .4, 22), v(3.4, 1.8, 28.5), X, 4.4, 4, SOIL);
      s.bone("sprouts" + b.n(), "sown", v(0, 2, -4));
      for (int side = -1; side <= 1; side += 2) {
         // five shoots at each hand
         for (int i = 0; i < 5; i++) {
            double x = side * (9 + (i == 4 ? -3 : Math.abs(i - 1.5) * .3)), z = -7 + i * 1.7 + (i == 4 ? 1.5 : 0), tall = 4.2 + 2.2 * hash(b.n(), i, side + 5) - (i == 4 ? 1.6 : 0);
            s.limb(v(x, 0, z), v(x + side * .3, tall * .6, z + .3), 1.15, PALLID);
            s.limb(v(x + side * .3, tall * .55, z + .3), v(x + side * .1, tall, z + 1), .9, PALLID);
            if (hash(b.n(), i, side + 9) < .45) {
               this.leaf(v(x, tall * .8, z + .6), side * (hash(i, b.n(), 2) - .2), .7, hash(i, b.n(), 4) - .5, 3.6, 1.7, LEAFY);
            }
         }
      }
      for (int i = 0; i < 5; i++) {
         double x = -10 + 5 * i + 2 * hash(i, b.n(), 6), z = i % 2 == 0 ? 33 : -33.5;
         this.leaf(v(x, 1, z), .4 - hash(i, b.n(), 7), 1, .3, 4, 1.6, LEAFY);
         this.leaf(v(x, 1, z), hash(i, b.n(), 7) - .9, .9, -.4, 3.2, 1.5, LEAF);
      }
      s.bone("sown", "", null);
   }

   private void cut(Bed b) {
      SculptProps s = this.s;
      this.kerb(b, 5, false);
      s.bar(v(0, .3, -22), v(0, .2, 24), X, 15, 3.4, SOIL);
      for (int i = 0; i < 3; i++) {
         double z = -18 + i * 18 + 4 * hash(b.n(), i, 1), x = 6 * hash(b.n(), i, 2) - 3, h = 6 + 5 * hash(b.n(), i, 3);
         s.limb(v(x, 0, z), v(x + .8, h, z + .4), 3.4, STEM);
         s.limb(v(x + .7, h - .2, z + .3), v(x + .9, h + .3, z + .5), 2.6, LEAFY);
         // cut clean, and bound
         s.limb(v(x + .4, h * .62 - .8, z + .2), v(x + .6, h * .62 + .8, z + .3), 4.3, LINEN);
         s.limb(v(x + .6, h * .62 + .7, z + .4), v(x + .5, h * .62 + 2.1, z + .3), 3.9, BANDAGE);
         s.bar(v(x + 2.4, h * .6, z + 1.6), v(x + 4.6, h * .6 - 3.4, z + 2.6), X, 1.2, .3, LINEN);
         this.leaf(v(x, 1.4, z), .8 * (hash(i, 1, b.n()) - .5), .25, 1, 7, 3, LEAFD);
         this.leaf(v(x, 1.2, z), -1, .3, hash(i, 2, b.n()) - .5, 6, 2.8, LEAF);
      }
   }

   private void bare(Bed b) {
      SculptProps s = this.s;
      this.kerb(b, 6, false);
      double q = hash(b.n(), 4, 4) * 4 - 2;
      s.disc(v(q, .1, -23), UP, 5, 2.6, 4, Sculpt.ROCKM);
      s.bar(v(q, .2, -18), v(0, .4, 20), X, 13, 2.8, SOIL);
      s.bar(v(q + 3, 1.4, -10), v(q - 2, 1.5, 8), X, 1, .6, INK);
      s.bar(v(q - 2, 1.5, 8), v(q + 2.4, 1.4, 17), X, .8, .6, INK);
      s.limb(v(8, 0, -20), v(9, 6, -21), .5, ROOTD);
   }

   /** The folded leaves somebody sleeps under: as they are, or with the low sun coming through them. */
   private void blanket(Bed b, Mat one, Mat two) {
      for (int row = 0; row < 7; row++) {
         double z = -17 + row * 7, high = 10.4 - Math.abs(row - 1.2) * .75, wide = 13 - Math.max(0, row - 3) * 1.1;
         for (int i = 0; i < 4; i++) {
            double u = (i - 1.5) / 1.5 + .22 * (hash(b.n(), row, i) - .5), x = u * wide * .62, y = high - 6.2 * u * u + .35 * (i & 1) + .12 * row;
            this.s.bar(v(x * .8, y, z - 4), v(x * 1.05, y - .9, z + 5.4), v(1, -u * .9, 0), 6.8, .7, hash(b.n(), row, i + 7) < .55 ? one : two);
         }
      }
   }

   private void flower(Bed b) {
      SculptProps s = this.s;
      int n = b.n();
      s.bone("flower", "root", v(0, 0, 0));
      this.kerb(b, 4, true);
      s.box(-14.4, -.6, -38.4, 14.4, .7, 38.4, SOIL);
      // somebody, on their back, the head to the north; hands folded round the stem
      s.disc(v(0, 3.4, -28.5), UP, 5.4, 4, 4, LEAFD);
      s.box(-2.9, 3.6, -31.4, 2.9, 9, -24.8, PALLID);
      s.box(-2.2, 8.7, -30.4, 2.2, 9.9, -25.8, PALLID);
      s.box(-.5, 9.4, -28.4, .5, 10.8, -27, PALLID);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 1.3 - .75, 9.55, -29, side * 1.3 + .75, 10.05, -28.5, PALLIDD);
         s.limb(v(side * 8, 6, -19), v(side * 9, 7.6, -9), 2.8, PALLID);
         s.limb(v(side * 9, 7.6, -9), v(side * 1.8, 11.3, -11), 2.4, PALLID);
         s.limb(v(side * 2.6, .8, 28), v(side * 3.6, 6.8, 31), 3, PALLID);
      }
      s.box(-3, 3, -25, 3, 6.4, -20, PALLIDD);
      s.box(-2.6, 11, -13, 2.6, 12.8, -8.8, PALLID);
      s.box(-1.8, 12.4, -12.4, 2, 13.6, -9.4, PALLIDD);
      s.bone("blanket" + n, "flower", v(0, 3, 0));
      this.blanket(b, LEAF, n % 2 == 0 ? LEAFD : LEAFY);
      s.bone("lit" + n, "flower", v(0, 3, 0));
      this.blanket(b, LITLEAF, LITLEAF2);
      // the dark of a body seen through the leaves
      s.bar(v(0, 10.9, -19), v(0, 11.4, 4), X, 9, 1.1, SHADOW);
      s.bar(v(-2.5, 9.9, 2), v(-3, 6.9, 29), X, 3.6, 1.6, SHADOW);
      s.bar(v(2.5, 9.9, 2), v(3, 6.9, 29), X, 3.6, 1.6, SHADOW);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 5.5, 11.2, -17), v(side * 7.4, 10.4, -7), 2.2, SHADOW);
         s.limb(v(side * 7.4, 10.4, -7), v(side * 1, 12.4, -10), 2, SHADOW);
      }
      // low growth round them
      s.bone("flower", "", null);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * (i + hash(n, i, 1)) / 9, x = Math.cos(a) * 11, z = Math.sin(a) * 33;
         this.leaf(v(x, .8, z), Math.cos(a) * .6 + .5 * (hash(n, i, 2) - .5), .9, Math.sin(a) * .5, 6 + 4 * hash(n, i, 3), 2.8, i % 3 == 0 ? LEAFY : i % 3 == 1 ? LEAF : LEAFD);
      }
      // the stem from the breastbone; how tall is chance, but never over a hunter's eyes near the ways
      double tall = Math.abs(b.x()) > 20 || Math.abs(b.z() - Floor08House.GZ) > 22 ? 34 + 8 * hash(n, 3, 3) : 22 + 5 * hash(n, 3, 3), lean = 3 * hash(n, 4, 3) - 1.5;
      s.bone("stem" + n, "flower", v(0, 11, -11));
      s.limb(v(0, 8, -11), v(lean * .4, tall * .5, -10.4), 1.7, STEM);
      s.limb(v(lean * .4, tall * .48, -10.4), v(lean, tall, -11), 1.35, STEM);
      for (int i = 0; i < 4; i++) {
         double y = 14 + i * tall * .16, side = (i & 1) == 0 ? 1 : -1;
         this.leaf(v(lean * y / tall, y, -10.6), side, .55, .5 - hash(n, i, 8), 7 - i, 2.7, i == 3 ? LEAFY : LEAF);
      }
      double[] top = v(lean, tall, -11);
      s.bone("bloom" + n, "stem" + n, top);
      switch (n % 3) {
         case 0 -> {
            // heartbell: a spire of bells
            s.limb(add(top, 0, -1, 0), add(top, .3, 12, .6), 1, STEM);
            for (int i = 0; i < 9; i++) {
               double a = i * 2.4, y = top[1] + i * 1.25, r = 2.6 - i * .16;
               double[] at = v(top[0] + Math.cos(a) * r * .5, y, top[2] + Math.sin(a) * r * .5 + .4), out = v(top[0] + Math.cos(a) * r * 1.35, y - 2.4 + i * .1, top[2] + Math.sin(a) * r * 1.35 + 1.2);
               s.limb(at, mix(at, out, .6), 1.5 - i * .07, i > 6 ? LEAFY : ROSE);
               s.limb(mix(at, out, .55), out, 2.3 - i * .15, i > 6 ? ROSE : i % 2 == 0 ? ROSED : ROSE);
            }
         }
         case 1 -> {
            // stillcup: a white cup, dark within
            s.disc(add(top, 0, .4, .6), v(0, .5, 1), 1.9, 1.6, 3, LEAFY);
            for (int i = 0; i < 6; i++) {
               double a = Math.PI * 2 * i / 6, x = Math.cos(a), y = Math.sin(a);
               double[] p = v(top[0] + x * 1.2, top[1] + 1 + y * 1, top[2] + 1.4), q = v(top[0] + x * 4, top[1] + 1.6 + y * 3.8, top[2] + 3.6 + .3 * (i & 1)), r = v(top[0] + x * 5.6, top[1] + 1.8 + y * 5.2, top[2] + 6.2);
               s.bar(p, q, v(-y, x, 0), 3.4, .6, CREAM);
               s.bar(q, r, v(-y, x, 0), 3.8, .5, CREAM);
            }
            s.disc(add(top, 0, 1.3, 2.6), Z, 1.7, 1.4, 3, DARKEYE);
            s.disc(add(top, 0, 1.3, 3.5), Z, .7, 1, 3, YELLOW);
         }
         default -> {
            // moonflower by day: a tall bud, shut
            s.disc(add(top, 0, .3, 0), v(0, 1, .3), 1.8, 1.2, 3, LEAFD);
            s.limb(add(top, 0, 0, 0), add(top, 0, 5, 1), 2.8, BUD);
            s.limb(add(top, 0, 4, .8), add(top, 0, 8.4, 1.4), 1.8, BUD);
            s.limb(add(top, 0, 8, 1.3), add(top, 0, 10, 1.5), .8, LEAFY);
         }
      }
      // the white flower that only opens in the dark: one in every bed, on the stem or beside it
      double[] m = n % 3 == 2 ? add(top, 0, 1.2, 1) : v(-9 + 18 * (n & 1), 15 + 4 * hash(n, 5, 5), 14);
      s.bone("night" + n, n % 3 == 2 ? "stem" + n : "flower", m);
      if (n % 3 != 2) {
         s.bone("flower", "", null);
         s.limb(v(m[0], 0, m[2] - 2), add(m, 0, 0, -.6), 1, STEM);
         this.leaf(v(m[0], 5, m[2] - 1.6), 1, .5, .3, 5, 2.2, LEAF);
         this.leaf(v(m[0], 8, m[2] - 1.2), -1, .6, .1, 4.4, 2, LEAFD);
         s.bone("bud" + n, "flower", m);
         s.limb(add(m, 0, -.6, -.6), add(m, 0, 4.6, .4), 1.9, BUD);
      }
      s.bone("night" + n, "", m);
      this.moonflower(m, n % 3 == 2 ? 1.35 : 1);
      s.bone("root", "", null);
   }

   /** Six long petals round a small bright heart, open to the south. */
   private void moonflower(double[] m, double k) {
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * (i + .25) / 6, x = Math.cos(a), y = Math.sin(a);
         double[] p = v(m[0] + x * .8 * k, m[1] + y * .8 * k, m[2] + .8), q = v(m[0] + x * 4.2 * k, m[1] + y * 4.2 * k, m[2] + 2.6 * k + .15 * (i & 1)), r = v(m[0] + x * 7 * k, m[1] + y * 7 * k - .4, m[2] + 1.8 * k);
         this.s.bar(p, q, v(-y, x, 0), 2.7 * k, .45, MOONP);
         this.s.bar(q, r, v(-y, x, 0), 1.5 * k, .4, MOONB);
      }
      this.s.disc(add(m, 0, 0, 2 * k), Z, 1.1 * k, 1.6, 3, SUNG);
   }

   // ---------------------------------------------------------------- the hall

   private void hall() {
      SculptProps s = this.s;
      s.bone("sown", "root", v(0, 0, 0));
      for (Bed b : Floor08House.SOWN) {
         this.sown(b);
      }
      for (Bed b : Floor08House.FLOWER) {
         this.flower(b);
      }
      s.bone("cut", "root", v(0, 0, 0));
      for (Bed b : Floor08House.CUT) {
         this.cut(b);
      }
      this.racks();
      this.still();
      s.bone("bare", "root", v(0, 0, 0));
      for (Bed b : Floor08House.BARE) {
         this.bare(b);
      }
      this.main();
      s.bone("trained", "root", v(0, 0, 0));
      this.trellises();
      s.bone("root", "", null);
      this.posts();
      this.porch();
      this.heap();
      this.rootWell();
      this.sun();
      this.signs();
      s.bone("root", "", null);
   }

   private void sun() {
      SculptProps s = this.s;
      s.blocksAt(0, 0, 0, 0);
      // its rail, toothed, from one horizon over the top to the other
      double[][] way = Floor08.SKY;
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i + 1 < way.length; i++) {
            double[] a = v(side * way[i][0], way[i][1] + 6.6, Floor08House.GZ), b = v(side * way[i + 1][0], way[i + 1][1] + 6.6, Floor08House.GZ);
            if (i == way.length - 2) {
               a = v(a[0], a[1], a[2]);
               b = v(side * 33.4, b[1], b[2]);
            }
            for (int k = -1; k <= 1; k += 2) {
               s.limb(add(a, 0, 0, k * .55), add(b, 0, 0, k * .55), .28, VERDI);
            }
            int teeth = (int)(Math.hypot(b[0] - a[0], b[1] - a[1]) / 1.1);
            for (int k = 0; k < teeth; k++) {
               double[] p = mix(a, b, (k + .5) / teeth);
               s.box(p[0] - .16, p[1] - .16, p[2] - .75, p[0] + .16, p[1] + .16, p[2] + .75, k % 2 == 0 ? BRASS : OLDBRASS);
            }
            double roof = Floor08House.roof((int)Math.round(a[0]), Floor08House.GZ);
            if (i < way.length - 2) {
               s.limb(a, v(a[0], roof, a[2]), .2, VERDI);
            }
         }
      }
      double[] m = v(0, way[0][1], Floor08House.GZ);
      s.bone("sun", "root", m);
      s.box(-1.3, m[1] + 6.1, m[2] - 1, 1.3, m[1] + 7.3, m[2] + 1, OLDBRASS);
      s.disc(add(m, 0, 6.6, 1.1), Z, .8, .4, 5, BRASS);
      s.disc(add(m, 0, 6.6, -1.1), Z, .8, .4, 5, BRASS);
      s.limb(add(m, 0, 5, 0), add(m, 0, 6.2, 0), .7, BRASS);
      s.ring(m, Z, 5, .5, .8, 24, BRASS, 0);
      s.ring(m, X, 4.96, .4, .5, 20, OLDBRASS, 0);
      s.ring(m, UP, 4.93, .4, .5, 20, OLDBRASS, 0);
      s.bone("rays", "sun", m);
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, x = Math.cos(a), y = Math.sin(a), out = i % 2 == 0 ? 6.15 : 5.8;
         s.bar(add(m, x * 5.2, y * 5.2, 0), add(m, x * out, y * out, 0), v(-y, x, 0), i % 2 == 0 ? .75 : .42, .3, i % 2 == 0 ? BRASS : GOLD);
      }
      Mat[][] cols = {{SUNW, SUNY}, {SUNG, SUNGD}, {SUNR, SUNRD}};
      for (int c = 0; c < 3; c++) {
         s.bone("sun" + c, "sun", m);
         // a faceted globe of small panes, brightest in its middle
         for (int row = -4; row <= 4; row++) {
            double e = row * Math.PI / 9.4, r = 4.62 * Math.cos(e), y = 4.62 * Math.sin(e);
            s.disc(add(m, 0, y, 0), UP, r, 1.52, 7, Math.abs(row) < 2 || (row & 1) == 0 ? cols[c][0] : cols[c][1]);
         }
      }
      // the louvres of the two horizons
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 7; i++) {
            double y = 14 + i * 1.86;
            String name = (side < 0 ? "west" : "east") + i;
            s.bone(name, "root", v(side * 34, y, Floor08House.GZ));
            s.box(side * 34 - .12, y - .98, Floor08House.GZ - 7.45, side * 34 + .12, y + .98, Floor08House.GZ + 7.45, i % 2 == 0 ? VERDI : BRASS);
            s.box(side * 34 - .22, y - .16, Floor08House.GZ - 7.4, side * 34 + .22, y + .16, Floor08House.GZ + 7.4, OLDBRASS);
         }
      }
      s.bone("root", "", null);
   }

   private void rootWell() {
      SculptProps s = this.s;
      s.blocksAt(0, 0, 0, 0);
      double cz = Floor08House.GZ;
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * i / 24;
         s.limb(v(Math.cos(a) * 8.6, 3, cz + Math.sin(a) * 8.6), v(Math.cos(a) * 8.6, 4.15, cz + Math.sin(a) * 8.6), i % 6 == 0 ? .3 : .12, i % 6 == 0 ? BRASS : OLDBRASS);
         if (i % 6 == 0) {
            s.disc(v(Math.cos(a) * 8.6, 4.35, cz + Math.sin(a) * 8.6), UP, .26, .3, 4, GOLD);
         }
      }
      s.ring(v(0, 4.1, cz), UP, 8.6, .16, .16, 36, BRASS, 0);
      s.ring(v(0, 3.5, cz), UP, 8.6, .08, .1, 36, OLDBRASS, 0);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * (i + .4 * hash(i, 1, 9)) / 9, high = 7.5 + 4.5 * hash(i, 2, 9), r = 4.6 + 1.8 * hash(i, 3, 9), thick = .95 + .5 * hash(i, 4, 9);
         double[] low = v(Math.cos(a) * 2.2, -10.6, cz + Math.sin(a) * 2.2), hip = v(Math.cos(a) * r, -1 + hash(i, 5, 9), cz + Math.sin(a) * r), neck = v(Math.cos(a + .25) * r * .82, high * .62, cz + Math.sin(a + .25) * r * .82), tip = v(Math.cos(a + .1) * r * .5, high, cz + Math.sin(a + .1) * r * .5);
         Mat m = i % 4 == 3 ? ROOTD : ROOT;
         this.root(low, add(low, Math.cos(a + 1) * 2, 3, Math.sin(a + 1) * 2), add(hip, Math.cos(a) * .6, -3.4, Math.sin(a) * .6), hip, thick * 1.35, thick, 5, m);
         this.root(add(hip, 0, -2.4, 0), add(hip, Math.cos(a) * 1.4, -.6, Math.sin(a) * 1.4), add(hip, Math.cos(a - .5) * 1.4, 1, Math.sin(a - .5) * 1.4), add(hip, Math.cos(a - .7) * .8, 2.8, Math.sin(a - .7) * .8), .34, .12, 5, ROOTD);
         s.bone("reach" + i, "root", hip);
         double[] knee = add(mix(hip, neck, .5), Math.cos(a) * 1.1, 0, Math.sin(a) * 1.1), up = add(neck, Math.cos(a + 1) * .5, -1.6, Math.sin(a + 1) * .5);
         this.root(hip, knee, up, neck, thick, thick * .68, 6, m);
         this.root(add(hip, thick * .46, 0, 0), add(knee, thick * .46, 0, 0), add(up, thick * .4, 0, 0), add(neck, thick * .32, 0, 0), .14, .1, 5, VEIN);
         s.bone("tip" + i, "reach" + i, neck);
         double[] wrist = mix(neck, tip, .6);
         this.root(neck, add(mix(neck, tip, .2), .2, 0, .2), add(mix(neck, tip, .45), -.1, 0, .1), wrist, thick * .68, thick * .46, 3, m);
         // the end parts like a hand
         for (int k = 0; k < 5; k++) {
            double b = Math.PI * 2 * k / 5 + i;
            double[] to = add(tip, Math.cos(b) * 1.1, .7 * hash(i, k, 9), Math.sin(b) * 1.1);
            this.root(wrist, add(wrist, Math.cos(b) * .5, .5, Math.sin(b) * .5), add(to, Math.cos(b) * .1, -.7, Math.sin(b) * .1), to, thick * .24, .09, 3, m);
         }
         if (i % 3 == 0) {
            s.disc(add(tip, 0, .1, 0), v(.2, 1, .3), .32, .2, 4, ROSE);
         }
         s.bone("root", "", null);
      }
   }

   private void heap() {
      SculptProps s = this.s;
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 17; i++) {
         double x = -13.6 + i * 1.7 + .8 * hash(i, 1, 13), high = 2.2 + 2.7 * hash(i, 2, 13), thick = .62 + .85 * hash(i, 3, 13), lean = 9 * hash(i, 4, 13) - 4.5;
         Mat m = i % 3 == 0 ? ROOTD : ROOT;
         double[] a = v(x, -1, 26.4 - .8 * hash(i, 6, 13)), b = v(x + lean * .1, high * 1.35, 25), c = v(x + lean * .7, high * 1.45, 21.4), d = v(x + lean * 1.3, 2.4, 18.4 + 1.6 * hash(i, 7, 13));
         this.root(a, b, c, d, thick, thick * .55, 8, m);
         // smaller ones that leave it and hold a few flowers they pulled down
         double[] f = curve(a, b, c, d, .42), g = v(f[0] + lean * .3 + 1.2 * hash(i, 8, 13) - .6, f[1] + 1.5 + 1.2 * hash(i, 5, 13), f[2] - .5);
         this.root(f, add(f, -lean * .12, .8, .3), add(g, 0, -.6, .5), g, thick * .34, .1, 4, m);
         if (i % 2 == 0) {
            this.root(add(a, thick * .42, .1, .1), add(b, thick * .42, .1, .1), add(c, thick * .42, .1, .1), add(d, thick * .3, .1, .1), .13, .09, 7, VEIN);
         } else {
            for (int k = 0; k < 5; k++) {
               double t = Math.PI * 2 * k / 5 + i;
               s.bar(g, add(g, Math.cos(t) * .42, .16, Math.sin(t) * .42), v(-Math.sin(t), 0, Math.cos(t)), .22, .05, i % 4 == 1 ? ROSE : CREAM);
            }
         }
      }
   }

   private static double[] curve(double[] a, double[] b, double[] c, double[] d, double t) {
      double u = 1 - t;
      double[] p = new double[3];
      for (int i = 0; i < 3; i++) {
         p[i] = u * u * u * a[i] + 3 * u * u * t * b[i] + 3 * u * t * t * c[i] + t * t * t * d[i];
      }
      return p;
   }

   /** A root along a curve, thinner towards its end, with a knot here and there. */
   private void root(double[] a, double[] b, double[] c, double[] d, double from, double to, int parts, Mat m) {
      double[] last = curve(a, b, c, d, 0);
      for (int i = 1; i <= parts; i++) {
         double[] p = curve(a, b, c, d, i / (double)parts), w = norm(v(p[0] - last[0], p[1] - last[1], p[2] - last[2]));
         double wide = from + (to - from) * (i - .5) / parts;
         // each a little into the next, turned a little, so that no edge runs through
         this.s.bar(along(last, w, -wide * .22), along(p, w, wide * .22), v(Math.cos(i * 1.3), .2, Math.sin(i * 1.3)), wide * (i % 3 == 1 ? 1.08 : .98), wide * (i % 3 == 1 ? .98 : .9), m);
         last = p;
      }
   }

   private void trellises() {
      SculptProps s = this.s;
      int n = 0;
      for (int[] t : Floor08House.TRELLISES) {
         boolean along = t[0] == t[2];
         int from = along ? t[1] : t[0], to = along ? t[3] : t[2];
         s.blocksAt(along ? t[0] : (from + to) / 2.0, 3, along ? (from + to) / 2.0 : t[1], along ? 90 : 0);
         double half = (to - from + 1) / 2.0;
         for (double y : new double[] {.4, 1.6, 2.8, 4, 4.95}) {
            s.limb(v(-half, y, 0), v(half, y, 0), y > 4.5 ? .16 : .09, y > 4.5 ? BRASS : OLDBRASS);
         }
         for (double x = -half; x <= half + .01; x += half * 2 / Math.max(1, Math.round(half * 2 / 2.4))) {
            s.limb(v(x, 0, .02), v(x, 5.2, .02), .15, BRASS);
            s.disc(v(x, 5.3, .02), UP, .16, .24, 3, GOLD);
         }
         int leaves = (int)(half * 13);
         for (int i = 0; i < leaves; i++) {
            double x = (hash(i, n, 1) * 2 - 1) * half, y = .3 + 4.6 * Math.pow(hash(i, n, 2), .8), side = hash(i, n, 3) < .5 ? -1 : 1;
            this.leaf(v(x, y, side * .06), hash(i, n, 4) - .5, .35, side * .9, .5 + .3 * hash(i, n, 5), .3, i % 3 == 0 ? LEAFY : i % 3 == 1 ? LEAF : LEAFD);
         }
         for (int i = 0; i < half; i++) {
            double x = -half + 1 + 2 * i;
            s.limb(v(x, 0, .1), v(x + .4, 2.4, .13), .12, CANE);
            s.limb(v(x + .4, 2.35, .13), v(x - .1, 4.8, -.1), .09, CANE);
         }
         // those who are being trained, asleep, tied with bows
         if (half > 4.5) {
            for (int k = -1; k <= 1; k += 2) {
               double x = k * half * .52, side = (n + k & 2) == 0 ? .3 : -.3;
               this.trained(x, side, n * 2 + k);
            }
         }
         n++;
      }
   }

   private void trained(double x, double z, int seed) {
      SculptProps s = this.s;
      double q = Math.signum(z);
      s.limb(v(x, 0, z), v(x + .05, 1.5, z), .26, ROOTD);
      s.bar(v(x + .05, 1.4, z), v(x, 2.8, z), X, .42, .26, PALLID);
      s.limb(v(x, 2.75, z), v(x + .12, 3.25, z + q * .08), .15, PALLID);
      s.box(x - .06, 3.15, z - .14 + q * .08, x + .3, 3.66, z + .14 + q * .08, PALLID);
      for (int i = 0; i < 3; i++) {
         s.bar(v(x - .17, 1.7 + i * .26, z + q * .15), v(x + .2, 1.74 + i * .26, z + q * .15), UP, .07, .05, PALLIDD);
      }
      for (int side = -1; side <= 1; side += 2) {
         double y = side < 0 ? 2.8 : 1.6;
         s.limb(v(x + side * .18, y - .1, z), v(x + side * .9, y + .06, z), .14, PALLID);
         s.limb(v(x + side * .86, y + .06, z), v(x + side * 1.7, y, z), .11, PALLID);
         s.box(x + side * .84 - .05, y - .06, z - .1, x + side * .84 + .05, y + .18, z + .1, LINEN);
         s.bar(v(x + side * .84, y + .1, z + q * .1), v(x + side * .84 + .12, y - .22, z + q * .16), X, .06, .03, LINEN);
         for (int k = 0; k < 3; k++) {
            this.leaf(v(x + side * (.4 + k * .5), y + .06, z), side * .3, 1, q * .6, .36, .2, k == 1 ? LEAFY : LEAF);
         }
      }
   }

   private void posts() {
      SculptProps s = this.s;
      for (int[] p : Floor08House.POSTS) {
         s.at(p[0], p[1], p[2], hash(p[0], 1, p[2]) * 90, 1);
         s.disc(v(0, .6, 0), UP, 3, 1.6, 4, OLDBRASS);
         s.limb(v(0, 1, 0), v(0, 27, 0), 1.2, VERDI);
         s.disc(v(0, 14, 0), UP, 1.2, 1.2, 4, BRASS);
         s.disc(v(0, 27.6, 0), UP, 2.6, .9, 4, BRASS);
         s.limb(v(0, 28, 0), v(0, 32.4, 0), 2.8, Sculpt.LAMP);
         for (int i = 0; i < 4; i++) {
            double a = Math.PI / 2 * i + .4;
            s.limb(v(Math.cos(a) * 2.2, 27.8, Math.sin(a) * 2.2), v(Math.cos(a) * 1.9, 33, Math.sin(a) * 1.9), .4, BRASS);
         }
         s.disc(v(0, 33, 0), UP, 3.1, 1, 5, VERDI);
         s.disc(v(0, 34.2, 0), UP, 1.7, 1.4, 4, BRASS);
      }
   }

   private void signs() {
      // a foot, crossed out: keep off the beds
      SculptProps s = this.s;
      for (int[] p : new int[][] {{5, 0, 48, 0}, {-13, 0, 31, 0}, {13, 0, 41, 0}, {17, 3, -6, -90}, {-5, 3, -5, 0}, {5, 3, -19, 180}, {8, 6, -56, 0}}) {
         s.at(p[0], p[1], p[2], p[3], 1);
         s.limb(v(0, 0, 0), v(0, 13, 0), .8, OLDBRASS);
         s.bar(v(0, 11, .6), v(0, 20, -1.4), X, 10, .8, ENAMEL);
         s.bar(v(0, 13, .7), v(0, 16, .1), X, 2, .4, INK);
         s.bar(v(0, 16.4, 0), v(0, 18.2, -.4), X, 2.8, .4, INK);
         for (int i = 0; i < 4; i++) {
            s.box(-1.4 + i * .8, 18.4 - i * .18, -.6, -.9 + i * .8, 19 - i * .18, -.2, INK);
         }
         s.bar(v(-3.6, 12.2, 1), v(3.6, 19, -.4), v(1, -1, 0), .9, .4, Sculpt.RED);
      }
   }

   private void porch() {
      SculptProps s = this.s;
      // potting benches on both sides, pots in stacks, glass bells in a row, a watering can
      for (int side = -1; side <= 1; side += 2) {
         s.at(side * 12.5, 0, 57, side < 0 ? 90 : -90, 1);
         s.box(-54, 13.4, -8, 54, 15.4, 8, OAK);
         s.box(-52, 4, -6.6, 52, 5.2, 6.6, Sculpt.SPRUCE);
         for (int i = 0; i < 4; i++) {
            double x = -50 + i * 33.3;
            s.box(x - 1.2, 0, -7, x + 1.2, 13.6, -4.8, OAK);
            s.box(x - 1.2, 0, 4.8, x + 1.2, 13.6, 7, OAK);
         }
         for (int i = 0; i < 9; i++) {
            double x = -46 + i * 11.4 + 2 * hash(i, side, 1), z = 4 * hash(i, side, 2) - 3;
            if ((i + (side > 0 ? 1 : 0)) % 3 == 0) {
               for (int k = 0; k < 2 + 3 * hash(i, side, 3); k++) {
                  this.pot(x, 15.4 + k * 2.4, z, 3.4, 5);
               }
            } else if ((i + (side > 0 ? 1 : 0)) % 3 == 1) {
               this.bell(x, 15.4, z, 3.8, 9);
            } else {
               this.pot(x, 15.4, z, 3.6, 5.4);
               this.leaf(v(x, 20, z), .5, 1, .3, 6, 2.4, LEAFY);
               this.leaf(v(x, 20, z), -.6, 1, -.1, 5, 2.4, LEAF);
               s.limb(v(x, 19, z), v(x + .5, 27, z + .5), .6, STEM);
            }
         }
         for (int i = 0; i < 6; i++) {
            this.pot(-44 + i * 17, 5.2, 1, 4.6, 7);
         }
         // tools in the order of their size
         s.box(-40, 38, -9.4, 40, 40, -7.6, OAK);
         for (int i = 0; i < 8; i++) {
            double x = -35 + i * 10, l = 6 + i * 1.7;
            s.limb(v(x, 39, -7.2), v(x, 38 - l * .55, -6.8), 1, Sculpt.SPRUCE);
            s.limb(v(x, 38 - l * .5, -6.8), v(x, 38 - l, -6.6), .6, IRON);
            s.bar(v(x, 38 - l, -6.6), v(x, 34 - l * 1.12, -6), X, 1.6 + i * .25, .4, STEEL);
         }
      }
      // a watering can and a tin bird that somebody has wound
      s.at(8.5, 0, 53, 30, 1);
      s.disc(v(0, 4, 0), UP, 4.4, 8, 6, VERDI);
      s.limb(v(0, 2.4, 4), v(0, 10, 12), 1.1, VERDI);
      s.disc(v(0, 10.4, 12.4), v(0, .8, 1), 2.2, .7, 5, BRASS);
      s.ring(v(0, 9, -1.4), X, 4.6, .7, .9, 10, BRASS, .3);
      s.at(-11.7, 1, 53.2, 40, 1);
      s.disc(v(0, .6, 0), UP, 4.6, 1, 6, BRASS);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         s.limb(v(Math.cos(a) * 4, 1, Math.sin(a) * 4), v(Math.cos(a) * 3.8, 8.4, Math.sin(a) * 3.8), .24, BRASS);
         s.limb(v(Math.cos(a) * 3.8, 8.3, Math.sin(a) * 3.8), v(0, 11.4, 0), .24, BRASS);
      }
      s.limb(v(-3.6, 4, 0), v(3.6, 4, 0), .35, OLDBRASS);
      s.bone("bird", "root", v(0, 4.2, 0));
      s.limb(v(0, 5, -1.6), v(0, 5.9, .9), 1.8, STEEL);
      s.box(-.8, 5.8, .5, .8, 7.3, 2, STEEL);
      s.limb(v(0, 6.5, 1.9), v(0, 6.3, 2.9), .45, GOLD);
      s.bar(v(0, 5.1, -1.4), v(0, 5.8, -4), X, 1.2, .3, VERDI);
      s.bone("root", "", null);
   }

   private void pot(double x, double y, double z, double r, double h) {
      this.s.disc(v(x, y + h * .42, z), UP, r * .84, h * .84, 5, CLAY);
      this.s.disc(v(x, y + h * .88, z), UP, r, h * .26, 5, CLAYD);
      this.s.disc(v(x, y + h * .98, z), UP, r * .8, h * .08, 4, SOIL);
   }

   private void bell(double x, double y, double z, double r, double h) {
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8, c = Math.cos(a), q = Math.sin(a);
         this.s.limb(v(x + c * r, y, z + q * r), v(x + c * r * .9, y + h * .62, z + q * r * .9), .4, GLAZE);
         this.s.limb(v(x + c * r * .9, y + h * .6, z + q * r * .9), v(x, y + h, z), .36, i % 4 == 0 ? GLINT : GLAZE);
      }
      this.s.ring(v(x, y + .3, z), UP, r, .5, .6, 10, BRASS, 0);
      this.s.disc(v(x, y + h + .4, z), UP, .9, 1.2, 3, BRASS);
   }

   private void racks() {
      SculptProps s = this.s;
      s.blocksAt(0, 0, 0, 0);
      int n = 0;
      for (int z : new int[] {-52, -65}) {
         for (int part = 0; part < 8; part++) {
            s.blocksAt(0, 0, 0, 0);
            s.bone("rack" + n, "cut", v(0, 18, z));
            for (int i = 0; i < 6; i++) {
               double x = -46 + part * 12 + i * 1.95 + .5 * hash(n, i, 1), low = 14.6 + 1.5 * hash(n, i, 2);
               if (x > 47) {
                  continue;
               }
               Mat m = hash(n, i, 3) < .5 ? HERB : HERBD;
               s.limb(v(x, 17.9, z), v(x, low + 1.7, z), .07, LINEN);
               s.limb(v(x, low + 2, z), v(x, low + 1.1, z), .26, m);
               s.limb(v(x, low + 1.47, z), v(x, low + 1.63, z), .34, BANDAGE);
               for (int k = 0; k < 5; k++) {
                  double a = Math.PI * 2 * k / 5 + i, r = .3 + .2 * hash(n, i, k + 5);
                  double[] tip = v(x + Math.cos(a) * r, low - .2 * hash(n, k, i), z + Math.sin(a) * r);
                  s.limb(v(x, low + 1.3, z), tip, .15, k % 2 == 0 ? m : HERB);
                  s.limb(add(tip, 0, .08, 0), add(tip, Math.cos(a) * .06, -.12, Math.sin(a) * .06), .27, (part + i) % 3 == 0 ? ROSED : (part + i) % 3 == 1 ? CREAM : YELLOWD);
               }
            }
            n++;
         }
      }
      s.bone("cut", "", null);
      s.blocksAt(0, 0, 0, 0);
      // the rail of the wandering lamp
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(-44, 21.6, -58 + k * .4), v(44, 21.6, -58 + k * .4), .18, VERDI);
      }
      for (int x = -44; x <= 44; x += 4) {
         s.box(x - .12, 21.45, -58.5, x + .12, 21.75, -57.5, OLDBRASS);
         if (x % 12 == 0) {
            s.limb(v(x, 21.7, -58), v(x, 27.6, -58), .14, IRON);
         }
      }
   }

   /** All of the garden runs through this: belly, swan's neck, coil, and one spoon on a tray with a gold rim. */
   private void still() {
      SculptProps s = this.s;
      s.blocksAt(0, 6, -67, 0);
      s.box(-3.4, 0, -1.4, 3.4, .5, 1.4, Sculpt.DTILE);
      s.box(-3.2, .48, -1.2, 3.2, .7, 1.2, BRASS);
      // belly
      s.disc(v(-1.6, 1, 0), UP, .95, .7, 7, Sculpt.BLACK);
      s.disc(v(-1.6, 1.05, .35), Z, .3, 1.3, 5, Sculpt.CANDLE);
      s.disc(v(-1.6, 1.55, 0), UP, 1.05, .5, 8, BRASS);
      s.disc(v(-1.6, 2.1, 0), UP, 1.2, .7, 8, BRASS);
      s.disc(v(-1.6, 2.7, 0), UP, 1, .6, 8, BRASS);
      s.disc(v(-1.6, 3.15, 0), UP, .62, .5, 7, OLDBRASS);
      s.ring(v(-1.6, 1.82, 0), UP, 1.24, .1, .12, 16, OLDBRASS, 0);
      s.ring(v(-1.6, 2.42, 0), UP, 1.16, .1, .12, 16, OLDBRASS, 0);
      // swan's neck
      double[][] neck = {{-1.6, 3.3}, {-1.5, 4}, {-1.1, 4.5}, {-.4, 4.55}, {.3, 4.2}, {1, 3.7}, {1.5, 3.4}};
      for (int i = 0; i + 1 < neck.length; i++) {
         s.limb(v(neck[i][0], neck[i][1], 0), v(neck[i + 1][0], neck[i + 1][1], 0), .42 - i * .035, i % 2 == 0 ? BRASS : OLDBRASS);
      }
      // coil in its open cage
      for (int i = 0; i < 40; i++) {
         double a = i * Math.PI / 5, b = (i + 1) * Math.PI / 5;
         s.limb(v(1.6 + Math.cos(a) * .55, 3.4 - i * .045, Math.sin(a) * .55), v(1.6 + Math.cos(b) * .55, 3.4 - (i + 1) * .045, Math.sin(b) * .55), .12, i % 5 == 0 ? GLINT : GLAZE);
      }
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i + .78;
         s.limb(v(1.6 + Math.cos(a) * .8, .7, Math.sin(a) * .8), v(1.6 + Math.cos(a) * .8, 3.7, Math.sin(a) * .8), .1, BRASS);
      }
      s.ring(v(1.6, 3.7, 0), UP, .8, .1, .14, 12, BRASS, 0);
      s.limb(v(1.9, 1.6, .4), v(1.9, 1.62, 1.1), .12, BRASS);
      s.limb(v(1.9, 1.64, 1.08), v(1.9, 1.42, 1.12), .1, BRASS);
      // sacks of what was cut
      for (int i = 0; i < 3; i++) {
         s.disc(v(-3 + i * .1, 1 + i * .02, .7 - i * .8), v(.1, 1, 0), .42, .7, 5, Sculpt.HOOD);
         s.disc(v(-3 + i * .1, 1.42, .7 - i * .8), v(.2, 1, .1), .24, .24, 4, HERB);
      }
      // a green drop, on its way
      s.bone("drop", "cut", v(1.9, 1.38, 1.12));
      s.limb(v(1.9, 1.4, 1.12), v(1.9, 1.28, 1.12), .09, BALL);
      s.bone("tray", "cut", v(1.9, .74, 1.12));
      s.box(1.35, .72, .84, 2.45, .77, 1.38, LINEN);
      s.box(1.3, .74, .8, 2.5, .82, .85, GOLD);
      s.box(1.3, .74, 1.37, 2.5, .82, 1.42, GOLD);
      s.box(1.28, .735, .82, 1.33, .815, 1.4, GOLD);
      s.box(2.47, .735, .82, 2.52, .815, 1.4, GOLD);
      s.disc(v(1.9, .82, 1.12), UP, .13, .05, 5, STEEL);
      s.disc(v(1.9, .85, 1.12), UP, .09, .03, 4, BALL);
      s.limb(v(1.8, .84, 1.12), v(1.42, .9, 1.06), .04, STEEL);
      // the dumb waiter's frame in the wall behind
      s.bone("cut", "", null);
      s.box(.6, .7, -1.38, 3.2, 3.2, -1.3, Sculpt.BLACK);
      for (int side = -1; side <= 1; side += 2) {
         s.box(1.9 + side * 1.35 - .12, .68, -1.42, 1.9 + side * 1.35 + .12, 3.4, -1.2, OAK);
      }
      s.box(.42, 3.3, -1.44, 3.38, 3.6, -1.16, OAK);
      s.disc(v(1.9, 3.45, -1.12), Z, .22, .1, 6, GOLD);
   }

   /** The violet main only passes through, sleeved in brass, with one window. As floor 6 drew it. */
   private void main() {
      SculptProps s = this.s;
      s.blocksAt(-65, 0, -31, 0);
      s.disc(v(0, 1.2, 0), UP, 1.2, 2.6, 7, OLDBRASS);
      s.disc(v(0, 3.5, 0), UP, .96, 2.2, 7, GLASSV);
      s.disc(v(0, 9, 0), UP, 1.15, 9, 7, OLDBRASS);
      for (double y : new double[] {2.5, 4.6, 8, 12}) {
         s.disc(v(0, y, 0), UP, 1.32, .4, 8, BRASS);
      }
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5 + .3;
         s.limb(v(Math.cos(a) * 1.1, 2.5, Math.sin(a) * 1.1), v(Math.cos(a) * 1.1, 4.6, Math.sin(a) * 1.1), .16, BRASS);
      }
      s.bone("slug", "bare", v(0, 4.4, 0));
      s.disc(v(0, 4.2, 0), UP, .99, .5, 7, SLUG);
      s.bone("bare", "", null);
      // the keeper's chair by the basin, and a can
      s.at(-49.5, 0, -11.5, 100, 1);
      s.box(-5, 7, -5, 5, 8.4, 5, Sculpt.SPRUCE);
      for (int i = 0; i < 4; i++) {
         s.limb(v(i < 2 ? -4.3 : 4.3, 0, i % 2 == 0 ? -4.3 : 4.3), v(i < 2 ? -4 : 4, 7.2, i % 2 == 0 ? -4 : 4), 1.1, OAK);
      }
      s.bar(v(0, 8, -4.6), v(0, 20, -6.4), X, 9, .9, Sculpt.SPRUCE);
      // the bench in the last lane of the trellises
      s.bone("trained", "root", v(0, 0, 0));
      s.at(66.5, 3, -9, -90, 1);
      s.box(-40, 7, -7, 40, 8.6, 6, Sculpt.SPRUCE);
      s.bar(v(0, 11, -6.8), v(0, 20, -9), X, 80, 1, Sculpt.SPRUCE);
      for (int i = -1; i <= 1; i++) {
         s.box(i * 34 - 1.4, 0, -6, i * 34 + 1.4, 7.1, 5, VERDI);
         s.bar(v(i * 34, 7, -6.4), v(i * 34, 21, -9.6), X, 2, 1.4, VERDI);
      }
   }

   // ---------------------------------------------------------------- things that are used

   /** A sun-lamp: a pleated shade, a small sun, an iris that shuts under it, and the edge of its light on the ground. */
   private void lamp(double pool, double chain) {
      SculptProps s = this.s;
      for (int i = 0; i < chain * 1.6; i++) {
         s.bar(v(0, 1.5 + i * .62, 0), v(0, 2 + i * .62, 0), (i & 1) == 0 ? X : Z, .24, .08, OLDBRASS);
      }
      s.disc(v(0, 1.45, 0), UP, .4, .5, 5, BRASS);
      s.disc(v(0, 1.1, 0), UP, .62, .4, 6, VERDI);
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), q = Math.sin(a), k = i % 2 == 0 ? 1 : .93;
         s.bar(v(c * .5, 1.1, q * .5), v(c * 1.5 * k, .3, q * 1.5 * k), v(-q, 0, c), .46, .08, i % 2 == 0 ? VERDI : AGED);
      }
      s.ring(v(0, .28, 0), UP, 1.48, .12, .16, 18, BRASS, 0);
      s.bone("bulb", "root", v(0, .68, 0));
      for (int row = -2; row <= 2; row++) {
         double e = row * .55;
         s.disc(v(0, .68 + .56 * Math.sin(e), 0), UP, .66 * Math.cos(e), .31, 7, row < 1 ? SUNW : SUNY);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8, c = Math.cos(a), q = Math.sin(a);
         s.bone("iris" + i, "root", v(c * 1.42, .16, q * 1.42));
         s.bar(v(c * 1.42, .16 - .012 * i, q * 1.42), v(c * .72, .02 - .012 * i, q * .72), v(-q, 0, c), 1.06, .05, i % 2 == 0 ? BRASS : OLDBRASS);
         s.bar(v(c * .8, .03 - .012 * i, q * .8), v(c * .06, -.06 - .012 * i, q * .06), v(-q, 0, c), .6, .05, i % 2 == 0 ? BRASS : OLDBRASS);
      }
      // where its light ends, on the ground
      s.bone("pool", "root", v(0, pool > 8 ? -12.94 : -10.94, 0));
      double low = pool > 8 ? -12.95 : -10.95;
      s.ring(v(0, low, 0), UP, pool, .16, .03, 72, SUNY, .3);
      s.ring(v(0, low, 0), UP, pool - .5, .07, .025, 60, SUNG, .55);
      s.bone("root", "", null);
   }

   private void cord() {
      SculptProps s = this.s;
      s.disc(v(0, .06, 0), UP, .34, .14, 5, OLDBRASS);
      s.limb(v(0, .1, 0), v(0, 3.3, 0), .13, VERDI);
      s.limb(v(0, 3.25, 0), v(0, 3.4, .75), .11, VERDI);
      s.limb(v(0, 2.6, .02), v(0, 3.25, .5), .07, BRASS);
      s.disc(v(0, 3.3, .75), X, .2, .1, 6, BRASS);
      for (int side = -1; side <= 1; side += 2) {
         s.ring(v(side * .08, 3.3, .75), X, .2, .05, .04, 8, OLDBRASS, 0);
      }
      s.bone("pull", "root", v(0, 3.2, .75));
      for (int i = 0; i < 9; i++) {
         s.bar(v(0, 3.2 - i * .16, .93), v(0, 3.05 - i * .16, .93), (i & 1) == 0 ? X : Z, .07, .025, BRASS);
      }
      this.pullball(v(0, 1.55, .93));
      s.bone("root", "", null);
   }

   private void pullball(double[] c) {
      SculptProps s = this.s;
      for (int row = -2; row <= 2; row++) {
         double e = row * .55;
         s.disc(add(c, 0, .2 * Math.sin(e), 0), UP, .21 * Math.cos(e), .11, 4, BALL);
      }
      s.disc(add(c, 0, .24, 0), UP, .12, .1, 4, GOLD);
      s.ring(c, UP, .22, .04, .05, 10, BRASS, 0);
      s.limb(add(c, 0, -.2, 0), add(c, 0, -.42, 0), .05, LINEN);
      for (int i = 0; i < 4; i++) {
         s.limb(add(c, 0, -.38, 0), add(c, Math.cos(i * 1.57) * .08, -.66, Math.sin(i * 1.57) * .08), .05, LINEN);
      }
   }

   private void ball() {
      SculptProps s = this.s;
      s.bone("pull", "root", v(0, 1.55, 0));
      for (int i = 0; i < 58; i++) {
         s.bar(v(0, 1.75 + i * .24, 0), v(0, 1.97 + i * .24, 0), (i & 1) == 0 ? X : Z, .08, .03, BRASS);
      }
      this.pullball(v(0, 1.55, 0));
      s.bone("root", "", null);
   }

   private void winch() {
      SculptProps s = this.s;
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * .4, 0, -.3), v(side * .4, 1.2, 0), X, .1, .16, VERDI);
         s.bar(v(side * .4, 0, .3), v(side * .4, 1.2, 0), X, .09, .15, VERDI);
      }
      s.box(-.55, 0, -.42, .55, .1, .42, OLDBRASS);
      s.limb(v(-.52, 1.1, 0), v(.62, 1.1, 0), .1, STEEL);
      s.bone("wheel", "root", v(0, 1.1, 0));
      s.disc(v(0, 1.1, 0), X, .2, .62, 6, SAIL);
      s.disc(v(-.33, 1.1, 0), X, .3, .06, 6, BRASS);
      s.disc(v(.33, 1.1, 0), X, .3, .06, 6, BRASS);
      s.ring(v(.62, 1.1, 0), X, .62, .1, .1, 16, BRASS, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.limb(v(.62, 1.1, 0), v(.62, 1.1 + Math.cos(a) * .6, Math.sin(a) * .6), .06, OLDBRASS);
         s.limb(v(.62, 1.1 + Math.cos(a) * .66, Math.sin(a) * .66), v(.62, 1.1 + Math.cos(a) * .82, Math.sin(a) * .82), .09, GOLD);
      }
      s.disc(v(.64, 1.1, 0), X, .13, .14, 5, GOLD);
      s.bone("root", "", null);
      s.limb(v(0, 1.3, -.1), v(0, 12, -.8), .05, LINEN);
   }

   /** Half of the dome's blind: strips of sailcloth that run down the ribs. Its middle is the dome's, twenty over the ground. */
   private void blind() {
      SculptProps s = this.s;
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * (k + .5) / 8 - Math.PI / 2, c = Math.cos(a), q = Math.sin(a), wide = Math.PI / 8;
         double[] last = null;
         for (int i = 0; i <= 8; i++) {
            double e = Math.PI / 2 * (1 - i / 8.6) * .94, r = 31 * Math.cos(e) + 1.6, y = 6 + 19 * Math.sin(e);
            double[] p = v(c * r, y - 1.6, q * r);
            if (last != null) {
               double w = 2 * Math.tan(wide / 2) * r;
               s.bone("sail" + k + "_" + (i - 1), "root", last);
               s.bar(last, p, v(-q, 0, c), w * .92, .12, SAIL);
               s.limb(add(p, q * w * .46, 0, -c * w * .46), add(p, -q * w * .46, 0, c * w * .46), .2, OLDBRASS);
            }
            last = p;
         }
      }
      s.bone("root", "", null);
   }

   /** A gate woven of moonflower stems, shut like a bud: it opens from the middle. */
   private void gate(int half) {
      SculptProps s = this.s;
      double high = half > 4 ? 7.4 : 7.6;
      for (int side = -1; side <= 1; side += 2) {
         String name = side < 0 ? "left" : "right";
         s.bone(name, "root", v(side * half, 0, 0));
         int n = half * 2;
         for (int i = 0; i <= n; i++) {
            double x = side * half * (1 - i / (double)n), bend = side * (hash(i, half, 1) - .5) * 1.8, h = high * (.86 + .14 * hash(i, half, 2));
            s.limb(v(x, 0, .12 * (i & 1)), v(x + bend * .5, h * .5, .1), .17, i % 2 == 0 ? STEM : LEAFD);
            s.limb(v(x + bend * .5, h * .48, .1), v(x + bend * .1, h, .12 * (i & 1)), .12, STEM);
            if (i < n) {
               for (int k = 0; k < 3; k++) {
                  double y = 1 + k * 2.3 + hash(i, k, half);
                  s.limb(v(x, y, -.1), v(x - side * .55, y + 1.5, .14), .08, k == 1 ? LEAFD : STEM);
                  s.limb(v(x - side * .55, y, .14), v(x, y + 1.4, -.06), .07, STEM);
               }
            }
            for (int k = 0; k < 6; k++) {
               double y = .5 + (h - 1) * hash(k * 7 + 1, i, half + side), out = hash(i, k, half + 6) < .75 ? 1 : -1;
               this.leaf(v(x + bend * (y < h / 2 ? y / h : 1 - y / h) , y, .06 * out), 1.6 * hash(i, k, 6 + side) - .8, .35, out, .5 + .35 * hash(k, i, 8), .34, k % 3 == 0 ? LEAFY : k % 3 == 1 ? LEAF : LEAFD);
            }
            double by = 1.6 + 4.4 * hash(i, half + side, 5), at = x + bend * (by < h / 2 ? by / h : 1 - by / h);
            s.bone(name + "bud" + i, name, v(at, by, .2));
            s.limb(v(at, by, .2), v(at, by + .4, .34), .15, BUD);
            s.bone(name + "bloom" + i, name, v(at, by, .25));
            s.at(at, by, .3, 0, 1);
            this.moonflower(v(0, 0, 0), .9);
            s.blocksAt(0, 0, 0, 0);
            s.bone(name, "", null);
         }
      }
      s.bone("root", "", null);
   }

   /** A hand out of a bed. */
   private void grasp() {
      SculptProps s = this.s;
      s.at(0, 0, 0, 0, 1);
      s.disc(v(0, .3, 0), UP, 7, 1.6, 5, SOIL);
      s.bone("arm", "root", v(0, -6, 0));
      s.limb(v(0, -8, 0), v(0, 2, .4), 3.4, PALLID);
      s.limb(v(1.2, -6, 1), v(-.8, 1.6, 1.6), .7, ROOTD);
      s.box(-2.4, 1.6, -1.2, 2.4, 6, 1.6, PALLID);
      for (int i = 0; i < 5; i++) {
         double x = i == 4 ? -3 : -2 + i * 1.35, y = i == 4 ? 3.2 : 5.8;
         s.bone("f" + i, "arm", v(x, y, 0));
         s.limb(v(x, y, 0), v(x * 1.25, y + 3, .4), 1.15, PALLID);
         s.bone("g" + i, "f" + i, v(x * 1.25, y + 3, .4));
         s.limb(v(x * 1.25, y + 2.8, .4), v(x * 1.3, y + 5.6, 1.4), .9, PALLID);
         if (i % 2 == 0) {
            this.leaf(v(x * 1.25, y + 3, .2), x, 1, -.4, 3, 1.4, LEAFY);
         }
      }
      s.bone("root", "", null);
   }

   /** Five columns of trained stems and leaves round blocks of leaves, on two brass rods; each comes up and goes alone. */
   private void hedge() {
      SculptProps s = this.s;
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 5; i++) {
         double x = (i - 2) * 16;
         s.bone("cell" + i, "root", v(x, 0, 0));
         for (int k = -1; k <= 1; k += 2) {
            // stems that cross on each face, out of a foot of earth
            s.limb(v(x - k * 5, -1, k * 7), v(x + k * 2, 24, k * 8.8), 1.5, ROOTD);
            s.limb(v(x + k * 2, 23, k * 8.8), v(x - k * 3, 47, k * 8.4), 1.1, CANE);
            s.limb(v(x + k * 6, -1, k * 7.4), v(x - k * 4, 38, k * 9), 1, STEM);
            s.disc(v(x + k * 3, .5, k * 7), UP, 4.6, 1.6, 4, SOIL);
            s.limb(v(x - 8, 15, k * 9.2), v(x + 8, 15, k * 9.2), .6, OLDBRASS);
            s.limb(v(x - 8, 34, k * 9.2), v(x + 8, 34, k * 9.2), .6, OLDBRASS);
            s.box(x + k * 2.2 - .8, 13.6, k * 9 - .8, x + k * 2.2 + .8, 16.4, k * 9 + .8, LINEN);
            for (int n = 0; n < 9; n++) {
               double lx = x + (hash(i, n, 11 + k) * 2 - 1) * 6.4, ly = 2 + n * 4.8 + 2 * hash(i, n, 14 + k);
               this.leaf(v(lx, ly, k * 7.6), hash(i, n, 17 + k) - .5, .45, k * .9, 6.4 + 2 * hash(i, n, 20 + k), 4.6, n % 3 == 0 ? LEAFY : n % 3 == 1 ? LEAF : LEAFD);
            }
         }
         for (int n = 0; n < 4; n++) {
            this.leaf(v(x - 6 + n * 4, 46.5, (n % 2 == 0 ? 1 : -1) * 3.5), n - 1.5, 1.6, n % 2 == 0 ? 1 : -1, 6.5, 3.6, n % 2 == 0 ? LEAFY : LEAF);
         }
         if (i % 2 == 0) {
            s.disc(v(x + 1, 28, 11), v(0, .2, 1), 1.6, 1, 4, ROSE);
            s.disc(v(x - 3, 40, -11), v(0, .2, -1), 1.6, 1, 4, ROSE);
         }
      }
      s.bone("root", "", null);
   }

   // ---------------------------------------------------------------- those who were planted

   /** A forearm far too large in a clay pot; it walks on its fingers and drags the pot. */
   private void cutting() {
      SculptProps s = this.s;
      s.at(0, 0, 0, 0, 1);
      double[] axis = norm(v(0, .42, 1)), up = norm(cross(axis, X)), base = v(0, 6.6, -18);
      s.bone("pot", "root", v(0, 7.4, -11));
      s.disc(along(base, axis, .5), axis, 4.9, 1, 5, CLAYD);
      s.disc(along(base, axis, 12), axis, 6.2, 1, 5, SOIL);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), q = Math.sin(a);
         double[] d = v(c, up[1] * q, up[2] * q), t = norm(cross(axis, d)), low = along(base, d, 4.9), high = along(along(base, axis, 11.6), d, 6.9);
         s.bone("shard" + i / 2, "pot", along(along(base, axis, 6), d, 6));
         s.bar(low, high, t, 4.35, 1, i % 3 == 0 ? CLAYD : CLAY);
         double[] r0 = along(along(base, axis, 10.6), d, 7.4), r1 = along(along(base, axis, 14), d, 7.7);
         s.bar(r0, r1, t, 5, 1.3, CLAY);
         if (i == 2) {
            // a chip out of the rim, mended with wire
            s.bar(along(r0, axis, -3), along(r1, axis, .4), t, .4, 1.7, IRON);
         }
      }
      s.bone("pot", "", null);
      this.tagAt(along(along(base, axis, 12), v(-1, 0, 0), 8), 7);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .4;
         double[] p = along(add(base, Math.cos(a) * 4.6, up[1] * Math.sin(a) * 4.6, up[2] * Math.sin(a) * 4.6), axis, 12.6);
         this.leaf(p, Math.cos(a), .7 + .4 * Math.sin(a), .5, 5.5 + 2 * hash(i, 1, 1), 2.6, i % 2 == 0 ? LEAF : LEAFD);
      }
      double[] mouth = along(base, axis, 11), elbow = v(0, 18.6, 1), wrist = v(0, 13.6, 11);
      s.bone("fore", "root", mouth);
      s.limb(mouth, elbow, 5, PALLID);
      s.limb(add(mouth, 1.8, 1, 0), add(elbow, 1.7, -.4, .4), 1.4, PALLIDD);
      s.limb(add(mouth, -2.2, .4, 0), add(elbow, -1.4, 1.2, 0), 1.2, ROOTD);
      for (int i = 0; i < 9; i++) {
         double[] p = mix(mouth, elbow, .2 + .1 * i);
         double side = (i & 1) == 0 ? 1 : -1;
         this.leaf(add(p, side * 2, 1, 0), side, .9 - .1 * i, -.3 + .2 * hash(i, 2, 2), 6.5 - .3 * i, 3, i % 3 == 0 ? LEAFY : i % 3 == 1 ? LEAF : LEAFD);
      }
      // out of its sleeve when it is about to throw them
      s.bone("barbs", "fore", mix(mouth, elbow, .5));
      for (int i = 0; i < 10; i++) {
         double a = i * 2.4;
         double[] p = mix(mouth, elbow, .15 + .085 * i), d = norm(v(Math.cos(a), .55 + .3 * Math.sin(a), .25));
         s.limb(p, along(p, d, 5.6), 1.1, STEM);
         s.limb(along(p, d, 5.2), along(p, d, 8.6), .55, CREAM);
      }
      s.bone("wrist", "fore", elbow);
      s.limb(elbow, wrist, 4.1, PALLID);
      s.limb(add(elbow, .9, 1.4, 0), add(wrist, .7, 1.6, 0), 1, PALLIDD);
      s.limb(add(elbow, -1, 1.3, .4), add(wrist, -.8, 1.5, 0), .9, PALLIDD);
      for (int i = 0; i < 5; i++) {
         double side = (i & 1) == 0 ? 1 : -1;
         this.leaf(add(mix(elbow, wrist, .1 + .15 * i), side * 1.6, 1.2, 0), side, .7, .3, 4.6, 2.2, i == 2 ? LEAFY : LEAF);
      }
      s.bone("hand", "wrist", wrist);
      s.bar(add(wrist, 0, .4, -1), v(0, 11, 18), X, 6.6, 3.2, PALLID);
      s.bar(v(0, 13, 13), v(0, 12.2, 18), X, 5, 1.8, PALLIDD);
      for (int i = 0; i < 5; i++) {
         boolean thumb = i == 4;
         double x = thumb ? -3.6 : -2.7 + i * 1.8, spread = thumb ? -5.6 : x * 1.75;
         double[] k = thumb ? v(x, 11.4, 13.6) : v(x, 11, 17.6), mid = thumb ? v(spread, 9.4, 16.4) : v(spread, 11.6 - .5 * Math.abs(i - 1.5), 22.4), tip = thumb ? v(spread * 1.1, .2, 18) : v(spread * 1.16, .2, 24.8);
         s.bone("f" + i, "hand", k);
         s.limb(k, mid, 1.9, PALLID);
         s.disc(k, X, 1.25, 2, 3, PALLIDD);
         s.bone("g" + i, "f" + i, mid);
         s.disc(mid, X, 1.1, 1.8, 3, PALLID);
         s.limb(mid, mix(mid, tip, .55), 1.55, PALLID);
         s.limb(mix(mid, tip, .5), tip, 1.1, PALLID);
      }
      // what comes out of the palm when it is over
      s.bone("last", "hand", v(0, 12, 14));
      s.limb(v(0, 12, 14), v(0, 18, 15), .8, STEM);
      s.disc(v(0, 18.5, 15), v(0, 1, .3), 1.2, .8, 3, YELLOW);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.bar(v(Math.cos(a), 18.4, 15 + Math.sin(a)), v(Math.cos(a) * 3.8, 19.6, 15 + Math.sin(a) * 3.8), v(-Math.sin(a), 0, Math.cos(a)), 1.7, .4, CREAM);
      }
      s.bone("root", "", null);
   }

   private void tagAt(double[] p, int seed) {
      this.tag(p[0], p[1], p[2], .62, number(7, seed), false);
   }

   /** Somebody trained flat along brass rods: three pairs of arms, tied with bows; each side folds like a page. */
   private void espalier() {
      SculptProps s = this.s;
      s.at(0, 0, 0, 0, 1);
      s.bone("trunk", "root", v(0, 17, 0));
      s.bar(v(0, 15, 0), v(0, 21, .3), X, 6, 4, PALLIDD);
      s.bar(v(0, 20, .2), v(0, 30, .6), X, 4.6, 3.2, PALLID);
      s.bar(v(0, 29, .4), v(0, 41, .2), X, 8, 4, PALLID);
      s.box(-.6, 21, 1.6, .6, 40, 2.6, PALLIDD);
      for (int i = 0; i < 5; i++) {
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * .5, 30.5 + i * 2.1, 2.4), v(k * 4.4, 32 + i * 2, 1.4), UP, .8, .7, PALLIDD);
         }
      }
      // a cane up the back, and stems wound round it all
      s.limb(v(0, 10, -2.8), v(0, 47, -2.4), 1.3, CANE);
      for (int i = 0; i < 9; i++) {
         double a = i * 1.1, b = (i + 1) * 1.1;
         s.limb(v(Math.cos(a) * 3.8, 14 + i * 3.1, Math.sin(a) * 2.8), v(Math.cos(b) * 3.8, 17.1 + i * 3.1, Math.sin(b) * 2.8), .8, i % 2 == 0 ? STEM : ROOTD);
         this.leaf(v(Math.cos(a) * 3.8, 15 + i * 3.1, Math.sin(a) * 2.8), Math.cos(a), .4, Math.sin(a) + .4, 4.2, 2.1, i % 3 == 0 ? LEAFY : LEAF);
      }
      s.bone("head", "trunk", v(0, 41, .2));
      s.limb(v(0, 40, .2), v(.5, 45, .8), 2.2, PALLID);
      s.bar(v(.5, 44, .9), v(1.2, 52.4, .4), X, 4, 4.4, PALLID);
      s.bar(v(.7, 46, 3), v(1.1, 51, 2.8), X, 2.4, .5, PALLIDD);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(1 + k * 1 - .5, 48.7, 3.1), v(1 + k * 1 + .5, 48.5, 3.1), UP, .5, .5, INK);
      }
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7;
         this.leaf(v(1.2 + Math.cos(a) * 1.2, 51.6, .4 + Math.sin(a) * 1.2), Math.cos(a), .9, Math.sin(a), 4.8, 2, i % 2 == 0 ? LEAFY : LEAF);
      }
      this.tagAt(v(2.4, 30, 3.4), 11);
      for (int k = -1; k <= 1; k += 2) {
         String q = k < 0 ? "L" : "R";
         s.bone("leg" + q, "root", v(k * 1.8, 16.5, 0));
         s.limb(v(k * 1.6, 17, 0), v(k * 2.8, 9, .8), 2.6, PALLIDD);
         s.limb(v(k * 2.8, 9.4, .8), v(k * 3, 1.6, -.4), 2, ROOTD);
         for (int i = 0; i < 4; i++) {
            double a = -.4 + i * .75 + (k < 0 ? 1 : 0);
            s.limb(v(k * 3, 2, -.4), v(k * 3 + Math.cos(a) * 4.4, .3, Math.sin(a) * 4), .9, i % 2 == 0 ? ROOTD : ROOT);
         }
         // the page: post, rods, and what is tied to them
         s.bone("side" + q, "trunk", v(0, 30, 0));
         s.limb(v(k * 25.4, 5, -1), v(k * 25.4, 49, -1), 1.2, BRASS);
         s.disc(v(k * 25.4, 50, -1), UP, 1.1, 1.8, 3, GOLD);
         for (int t = 0; t < 3; t++) {
            double y = 20 + t * 10.5;
            s.bone("side" + q, "", null);
            s.limb(v(k * 1.8, y - 1.3, -1.6), v(k * 25.8, y - 1.3, -1.6), .75, OLDBRASS);
            double[] sh = v(k * 2.6, y + (t == 0 ? 3 : t == 1 ? 4 : -.6), 0), el = v(k * 11.5, y + 1.2, 1), wr = v(k * 20, y, .6);
            s.bone("arm" + t + q, "side" + q, sh);
            s.limb(sh, el, 2.1, PALLID);
            s.limb(add(sh, 0, .7, .3), add(el, 0, .8, .2), .9, PALLIDD);
            for (int i = 0; i < 2; i++) {
               this.leaf(add(mix(sh, el, .35 + .4 * i), 0, .8, 0), k * .4, 1, .5 - i * .7, 5, 2.4, i == 0 ? LEAF : LEAFD);
            }
            s.bone("fore" + t + q, "arm" + t + q, el);
            s.limb(el, wr, 1.7, PALLID);
            s.disc(el, Z, 1.3, 2, 3, PALLIDD);
            this.fingers(wr, norm(v(k, -.12, .1)), UP, 3, .5, PALLID);
            for (int i = 0; i < 4; i++) {
               this.leaf(add(mix(el, wr, .12 + .26 * i), 0, .6, 0), k * .5, 1, .7 * (i % 2 == 0 ? 1 : -1), 4.8, 2.3, i % 3 == 0 ? LEAFY : i % 3 == 1 ? LEAF : LEAFD);
            }
            if (t == 1) {
               s.disc(add(wr, 0, 1.8, 1), v(0, .4, 1), 1.4, .9, 3, ROSE);
            }
            // bows
            for (int i = 0; i < 2; i++) {
               double[] p = i == 0 ? mix(sh, el, .72) : mix(el, wr, .7);
               s.bone("tie" + t + i + q, "side" + q, p);
               s.box(p[0] - .7, y - 2, -2.2, p[0] + .7, p[1] + 1.4, 1.9, LINEN);
               for (int w = -1; w <= 1; w += 2) {
                  s.bar(v(p[0], p[1], 2), v(p[0] + w * 2.3, p[1] + 1.1, 2.5), UP, 1.3, .4, LINEN);
                  s.bar(v(p[0], p[1], 2.1), v(p[0] + w * 1.1, p[1] - 3, 2.7), X, .8, .3, LINEN);
               }
            }
         }
      }
      s.bone("root", "", null);
   }

   /** Grown thin into a stalk, the head become a dish that turns to the nearest light. */
   private void heliotrope() {
      SculptProps s = this.s;
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, c = Math.cos(a), q = Math.sin(a), r = 6.5 + 2.4 * hash(i, 1, 4);
         s.bone("skirt" + i, "root", v(c * 1.6, 15, q * 1.6));
         s.limb(v(c * 1.4, 16, q * 1.4), v(c * 4, 7, q * 4), 1.7, i % 2 == 0 ? ROOT : ROOTD);
         s.limb(v(c * 4, 7.4, q * 4), v(c * r, .3, q * r), 1.3, i % 2 == 0 ? ROOT : ROOTD);
         if (i % 3 == 0) {
            this.leaf(v(c * 3, 11, q * 3), c, .1, q, 6, 3, LEAFD);
         }
      }
      s.bone("body", "root", v(0, 14, 0));
      s.limb(v(0, 12, 0), v(0, 20, 0), 4, ROOTD);
      s.bar(v(0, 19, 0), v(0, 28, .6), X, 3, 2.6, STEM);
      s.bar(v(0, 27, .5), v(0, 35, 0), X, 5.4, 3, PALLID);
      for (int i = 0; i < 3; i++) {
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * .4, 28.8 + i * 2, 2), v(k * 2.8, 29.8 + i * 1.9, 1.2), UP, .6, .5, PALLIDD);
         }
      }
      for (int i = 0; i < 6; i++) {
         double side = (i & 1) == 0 ? 1 : -1;
         this.leaf(v(side * 1.6, 17 + i * 1.7, .4), side, .5, .5 - .2 * i, 6 - .4 * i, 2.8, i % 3 == 0 ? LEAFY : LEAF);
      }
      this.tagAt(v(1.6, 25, 2), 17);
      for (int k = -1; k <= 1; k += 2) {
         String q = k < 0 ? "L" : "R";
         double[] sh = v(k * 2.8, 34, 0), el = v(k * 6, 28, 1.6), wr = v(k * 1, 29.6, 5.6);
         s.bone("arm" + q, "body", sh);
         s.limb(sh, el, 1.5, PALLID);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, wr, 1.2, PALLID);
         this.fingers(wr, norm(v(-k * .25, 1, .3)), Z, 1.7, 0, PALLID);
      }
      double[] a = v(0, 34.5, 0), b = v(0, 45, -4), c = v(0, 53, -2), d = v(0, 56, 5);
      s.bone("neck0", "body", a);
      s.limb(a, b, 2.4, STEM);
      s.limb(add(a, .9, 0, .4), add(b, .8, 0, .4), .8, PALLIDD);
      this.leaf(add(mix(a, b, .5), 1, 0, 0), 1, .3, .2, 6.4, 3, LEAF);
      this.leaf(add(mix(a, b, .7), -1, 0, 0), -1, .4, -.2, 5.6, 2.7, LEAFY);
      s.bone("neck1", "neck0", b);
      s.limb(b, c, 2, STEM);
      s.disc(b, X, 1.3, 2.2, 3, STEM);
      this.leaf(add(mix(b, c, .6), 0, 0, -1), .3, .3, -1, 5.4, 2.6, LEAFD);
      s.bone("neck2", "neck1", c);
      s.limb(c, d, 1.8, STEM);
      s.disc(c, X, 1.2, 2, 3, STEM);
      s.bone("dish", "neck2", d);
      double[] n = norm(v(0, -.18, 1)), m = along(d, n, 2);
      s.disc(m, n, 4, 2.4, 5, LEAFD);
      s.disc(along(m, n, .9), n, 8.6, 1.4, 8, YELLOWD);
      s.ring(along(m, n, 1.8), n, 8.6, 1, 1.2, 18, BRASS, 0);
      s.bone("lens", "dish", m);
      s.disc(along(m, n, 1.7), n, 7.6, .8, 7, SUNG);
      s.disc(along(m, n, 2.1), n, 4.8, .8, 6, SUNW);
      s.bone("dull", "dish", m);
      s.disc(along(m, n, 1.7), n, 7.6, .8, 7, HERBD);
      s.disc(along(m, n, 2.1), n, 4.8, .8, 6, YELLOWD);
      double[] u = norm(cross(UP, n)), w = cross(n, u);
      for (int i = 0; i < 14; i++) {
         double t = Math.PI * 2 * i / 14, x = Math.cos(t), y = Math.sin(t);
         double[] out = v(u[0] * x + w[0] * y, u[1] * x + w[1] * y, u[2] * x + w[2] * y), side = cross(n, out), p = along(along(m, n, 1.2 + .16 * (i & 1)), out, 8.4), q = along(along(m, n, 2.6 + .16 * (i & 1)), out, 13.2), r = along(along(m, n, 5), out, 16.4);
         s.bone("petal" + i, "dish", p);
         s.bar(p, q, side, 4.3, .6, i % 3 == 0 ? YELLOWD : YELLOW);
         s.bar(q, r, side, 2.7, .5, YELLOW);
      }
      s.bone("root", "", null);
   }

   /** A gardener's glass bell as big as a cart, leaves pressed against it, and in the leaves somebody asleep. */
   private void cloche() {
      SculptProps s = this.s;
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * (i + .5) / 9, c = Math.cos(a), q = Math.sin(a);
         double[] hip = v(c * 19, 14, q * 19), knee = v(c * 27, 12 + 2 * hash(i, 1, 6), q * 27), foot = v(c * 25, .4, q * 25);
         s.bone("leg" + i, "root", hip);
         s.limb(hip, knee, 4.6, i % 2 == 0 ? ROOT : ROOTD);
         s.limb(add(hip, 0, 1.6, 0), add(knee, 0, 1.4, 0), 1.3, ROOTD);
         s.bone("shin" + i, "leg" + i, knee);
         s.limb(knee, foot, 3.4, i % 2 == 0 ? ROOT : ROOTD);
         for (int k = -1; k <= 1; k++) {
            s.limb(add(foot, 0, 1.6, 0), v(foot[0] + c * 4 - q * k * 3, .3, foot[2] + q * 4 + c * k * 3), 1.3, ROOT);
         }
      }
      s.bone("bell", "root", v(0, 14, 0));
      s.disc(v(0, 13, 0), UP, 25, 2.4, 9, SOIL);
      s.ring(v(0, 14, 0), UP, 27, 2.6, 4.4, 20, BRASS, 0);
      s.ring(v(0, 17, 0), UP, 26.4, 1.4, 1.2, 20, GOLD, 0);
      s.ring(v(0, 11.4, 0), UP, 26, 1.6, 1.2, 20, OLDBRASS, 0);
      // leaves that press outward
      for (int i = 0; i < 46; i++) {
         double a = i * 2.39996, y = 17 + 40 * hash(i, 2, 6), wide = 24 * Math.sqrt(Math.max(.05, 1 - Math.pow((y - 18) / 46, 2)));
         double c = Math.cos(a), q = Math.sin(a);
         if (q > .55 && Math.abs(c) < .5 && y < 50) {
            continue; // open in front, where one sees who sits there
         }
         this.leaf(v(c * wide * .55, y - 4, q * wide * .55), c, .55, q, wide * .5 + 2, 8, i % 4 == 0 ? LEAFY : i % 4 == 1 ? LEAFD : LEAF);
      }
      s.limb(v(3, 14, -8), v(-2, 40, -6), 2, STEM);
      s.limb(v(-2, 39, -6), v(3, 56, -2), 1.5, STEM);
      this.tag(12, 12, 27.6, 1.3, number(7, 23), true);
      // the sleeper: knees up, head on them
      s.bone("hips", "bell", v(0, 17, -4));
      s.box(-6, 14.4, -9, 6, 20.6, 1, PALLIDD);
      for (int k = -1; k <= 1; k += 2) {
         s.bone("thigh" + (k < 0 ? "L" : "R"), "hips", v(k * 3.4, 18, 0));
         s.limb(v(k * 3.4, 18, -1), v(k * 4, 30, 7.4), 4, PALLID);
         s.limb(v(k * 4, 30, 7.4), v(k * 3.4, 15.6, 11), 3, PALLID);
         s.disc(v(k * 4, 30.2, 7.4), X, 2.2, 3.4, 4, PALLIDD);
         s.bar(v(k * 3.4, 15.2, 10), v(k * 3.6, 14.8, 16), X, 2.8, 1.8, PALLID);
      }
      s.bone("spine", "hips", v(0, 20, -4));
      s.bar(v(0, 19, -5), v(0, 29, -7), X, 8, 5.4, PALLID);
      s.bar(v(0, 28, -7), v(0, 38, -3), X, 11.4, 6, PALLID);
      for (int i = 0; i < 7; i++) {
         s.box(-1, 20.6 + i * 2.3, -11 + (i > 3 ? (i - 3) * 1.1 : -i * .2), 1, 22 + i * 2.3, -9 + (i > 3 ? (i - 3) * 1.1 : -i * .2), PALLIDD);
      }
      s.bone("face", "spine", v(0, 38, -2));
      s.limb(v(0, 37, -2.6), v(0, 40.4, 0), 3, PALLID);
      s.bar(v(0, 39, .6), v(0, 47, 3.6), X, 6.4, 6.6, PALLID);
      s.bar(v(0, 38.8, 3.6), v(0, 42, 6), X, 4.4, 2.4, PALLID);
      s.bar(v(0, 41.4, 6), v(0, 44, 7.2), X, 1, 1.6, PALLID);
      s.bone("lids", "face", v(0, 44, 6));
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 1.6 - .9, 43.9, 6.8), v(k * 1.6 + .9, 43.8, 6.8), UP, .8, .7, PALLIDD);
      }
      s.bone("eyes", "face", v(0, 44, 6));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.6 - .9, 43.2, 6.5, k * 1.6 + .9, 45, 7.2, INK);
         s.box(k * 1.6 - .35, 43.7, 6.9, k * 1.6 + .35, 44.4, 7.5, MOONP);
      }
      s.bone("face", "", null);
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * (.05 + .9 * i / 10), c = Math.cos(a);
         this.leaf(v(c * 2.8, 46, 1 - Math.sin(a) * 2.4), c * .7, -.2, -Math.sin(a), 9 + 4 * hash(i, 5, 6), 2.8, i % 2 == 0 ? LEAF : LEAFD);
      }
      for (int k = -1; k <= 1; k += 2) {
         String q = k < 0 ? "L" : "R";
         double[] sh = v(k * 6, 36, -3.4), el = v(k * 9.4, 24.6, 2), wr = v(k * 3, 22.6, 11);
         s.bone("arm" + q, "spine", sh);
         s.limb(sh, el, 3, PALLID);
         s.disc(sh, X, 2.3, 3.4, 4, PALLID);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, wr, 2.4, PALLID);
         s.limb(add(el, 0, .9, 0), add(wr, 0, .8, 0), .8, ROOTD);
         s.bone("palm" + q, "fore" + q, wr);
         this.fingers(wr, norm(v(-k * .6, -.1, .6)), UP, 4.4, .5, PALLID);
      }
      // the glass: ribs, two hoops, glints; four quarters that go one after the other
      for (int part = 0; part < 4; part++) {
         s.bone("glass" + part, "bell", v(0, 30, 0));
         for (int i = 0; i < 5; i++) {
            double a = Math.PI / 2 * part + Math.PI / 2 * i / 5 + .16, c = Math.cos(a), q = Math.sin(a);
            double[] last = v(c * 26.4, 17, q * 26.4);
            for (int k = 1; k <= 5; k++) {
               double e = k / 5.0, y = 17 + 47 * (e < .5 ? e * 1.15 : .575 + (e - .5) * .85), r = 26.4 * Math.pow(1 - Math.pow((y - 17) / 47.6, 3), .5);
               double[] p = v(c * r, y, q * r);
               s.bar(last, p, v(-q, 0, c), i % 5 == 2 ? 1.5 : .8, .5, i == 1 ? GLINT : GLAZE);
               last = p;
            }
         }
         for (int h = 0; h < 2; h++) {
            double y = h == 0 ? 33 : 48, r = 26.5 * Math.pow(1 - Math.pow((y - 17) / 47.6, 3), .5);
            for (int i = 0; i < 5; i++) {
               double a = Math.PI / 2 * (part + i / 5.0) + .16, b = Math.PI / 2 * (part + (i + 1) / 5.0) + .16;
               s.limb(v(Math.cos(a) * r, y, Math.sin(a) * r), v(Math.cos(b) * r, y, Math.sin(b) * r), .8, h == 0 ? GLAZE : OLDBRASS);
            }
         }
         // what is left standing of a quarter that broke
         s.bone("jag" + part, "bell", v(0, 17, 0));
         for (int i = 0; i < 6; i++) {
            double a = Math.PI / 2 * (part + (i + .4) / 6), c = Math.cos(a), q = Math.sin(a), h = 5 + 11 * hash(i, part, 7);
            s.bar(v(c * 26.4, 17, q * 26.4), v(c * 26.2 - q * 1.6, 17 + h, q * 26.2 + c * 1.6), v(-q, 0, c), 2.6 - .2 * i, .5, i % 3 == 0 ? GLINT : GLAZE);
         }
      }
      s.bone("knob", "bell", v(0, 64, 0));
      s.disc(v(0, 64, 0), UP, 6.4, 1.6, 7, BRASS);
      s.disc(v(0, 66, 0), UP, 2.4, 3, 5, OLDBRASS);
      s.disc(v(0, 68.6, 0), UP, 3.2, 3, 6, BRASS);
      s.disc(v(0, 70.4, 0), UP, 1.9, 1.4, 5, GOLD);
      // what opens over it at the end
      s.bone("last", "bell", v(0, 30, 2));
      s.limb(v(0, 28, 2), v(0, 52, 3), 1.8, STEM);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, y = 38 + i * 2, r = 5 - i * .35;
         s.limb(v(Math.cos(a) * 1, y, 3 + Math.sin(a)), v(Math.cos(a) * r, y - 3.4, 3 + Math.sin(a) * r), 3 - i * .2, i % 2 == 0 ? ROSE : ROSED);
      }
      s.bone("root", "", null);
   }
}
