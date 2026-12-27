import java.io.File;

/**
 * Concept art for gate c6, Drum Mountain, and its Lord, the Drummer (docs/gates/c6-drum-mountain.md). The bodies are those of GateC6Bodies.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptC6.java
 * java -cp <tmp> GateConceptC6 docs/shots/gates/worlds/c6-drum-mountain.png <scale> <samples>
 */
public class GateConceptC6 extends GateConcept {
   static final Mat JADE = mat(ROCK, 0, .02, 0x5e8a56, 0x547d4d, 0x6a9660), JADED = mat(ROCK, 0, .02, 0x3f6242, 0x37573a, 0x486c4a), STONE = mat(ROCK, 0, .06, 0x74756e, 0x686a63, 0x82837b), TILE = mat(ROCK, 0, .2, 0x3a3f48, 0x32363f, 0x434853), LEAF = mat(CLOTH, .04, 0, 0xc4452c, 0xb03a24, 0xd6563a, 0xd8743c), MIST = mat(CLOTH, .16, 0, 0xcfd6d0, 0xc2cbc6, 0xdde2da), FARM = mat(ROCK, 0, 0, 0x5f7a78, 0x567070, 0x6a8582), RINGC = mat(GLOW, 3, 0, 0x30e4ff), RINGW = mat(GLOW, 3.4, 0, 0xe4fcff), LAMPS = mat(GLOW, 3.4, 0, 0xffb860);

   void bone(String n, String p, double[] at) {
   }

   static final Mat LACQ = mat(PLANK, .02, .35, 0xa62a20, 0x942319, 0xb8342a), LACQD = mat(PLANK, 0, .3, 0x561712, 0x48120e, 0x641c16), HIDE = mat(CLOTH, .03, .15, 0xe2d0a6, 0xd6c398, 0xecdcb6), HIDED = mat(CLOTH, 0, .1, 0xb89c6c, 0xa98e60, 0xc6aa7a), INK = mat(CLOTH, 0, .1, 0x2a2024, 0x22191d), WOOD = mat(PLANK, 0, .15, 0x5a3f2c, 0x4e3626, 0x684a34), WOODD = mat(PLANK, 0, .1, 0x33241b, 0x2a1d16, 0x3e2d22), PALEW = mat(PLANK, 0, .2, 0xb48a56, 0xa57c4a, 0xc49a64),
      ROPE = mat(CLOTH, 0, .1, 0xd6c79c, 0xc6b68a, 0xe2d5ae), BRASS = mat(METAL, .06, .9, 0xc99a44, 0xb6893a, 0xdcae56), IRON = mat(METAL, 0, .7, 0x4a4a50, 0x3e3e44, 0x585860), INDIGO = mat(CLOTH, 0, .05, 0x2c3c64, 0x243254, 0x364874), INDIGOD = mat(CLOTH, 0, .05, 0x1a2340, 0x151c34, 0x212b4c), LINEN = mat(CLOTH, .02, .05, 0xe8e2d2, 0xd8d1c0, 0xf2eee2), PAPER = mat(CLOTH, .05, 0, 0xf4eedc, 0xe6dfcb), PAPERR = mat(CLOTH, .03, 0, 0xc23a2c, 0xaf3024),
      FLESH = mat(CLOTH, 0, .2, 0x8c5a3e, 0x7e4f36, 0x9a6648), FLESHD = mat(CLOTH, 0, .1, 0x643e2c, 0x583626, 0x704834), HAIR = mat(CLOTH, 0, .4, 0x1d1a1e, 0x161317, 0x28242a), STRAW = mat(CLOTH, 0, .1, 0xc6a45e, 0xb59452, 0xd6b46e), STRAWD = mat(CLOTH, 0, .1, 0x8e7240, 0x806636, 0x9c804c), VOID = mat(CLOTH, 0, 0, 0x0e0c10, 0x0a080c), GOLD = mat(GLOW, 3.4, 0, 0xffcc66, 0xffc050), EYE = mat(GLOW, 4, 0, 0xffd98a);

   String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- drums

   /** A drum that lies along z, from z0 to z1: bulging staves, two hoops. No skins. */
   void barrel(double x, double y, double z0, double z1, double r, int staves, Mat a, Mat b, Mat hoop) {
      double mid = (z0 + z1) / 2, fat = r * 1.1;
      for (int i = 0; i < staves; i++) {
         double q = Math.PI * 2 * i / staves, c = Math.cos(q), w = Math.sin(q), wide = 2.25 * Math.PI * fat / staves;
         Mat m = i % 3 == 0 ? b : a;
         bar(v(x + c * r, y + w * r, z0), v(x + c * fat, y + w * fat, mid + .1), v(-w, c, 0), wide, r * .13, m);
         bar(v(x + c * fat, y + w * fat, mid - .1), v(x + c * r, y + w * r, z1), v(-w, c, 0), wide, r * .13, m);
      }
      for (int d = -1; d <= 1; d += 2) {
         ring(v(x, y, mid + d * (z1 - z0) * .42), v(0, 0, 1), r * 1.09, r * .1, (z1 - z0) * .07, staves + 2, hoop, 0);
      }
   }

   /** A skin on it, looking along {@code d} (1 south): hide, nails, and what is painted there: a ring that does not close. */
   void skin(double x, double y, double z, int d, double r, int nails) {
      disc(v(x, y, z), v(0, 0, 1), r * .97, r * .07, 14, HIDE);
      ring(v(x, y, z + d * r * .03), v(0, 0, 1), r * .97, r * .1, r * .1, 22, HIDED, 0);
      ring(v(x, y, z + d * r * .045), v(0, 0, 1), r * .62, r * .11, r * .03, 20, INK, .2);
      disc(v(x, y, z + d * r * .045), v(0, 0, 1), r * .2, r * .03, 6, LACQ);
      for (int i = 0; i < nails; i++) {
         double q = Math.PI * 2 * i / nails;
         box(x + Math.cos(q) * r - r * .045, y + Math.sin(q) * r - r * .045, z - r * .07, x + Math.cos(q) * r + r * .045, y + Math.sin(q) * r + r * .045, z + r * .1, BRASS);
      }
   }

   /** Folded paper on a rope: zigzag, hanging. */
   void paper(double x, double y, double z, double l, double wd, Mat m) {
      for (int i = 0; i < 3; i++) {
         double k = i % 2 == 0 ? 1 : -1;
         bar(v(x - k * wd * .22 * i, y - i * l / 3, z), v(x + k * wd * .3, y - (i + 1.1) * l / 3, z + .2), v(1, 0, 0), wd, .3, m);
      }
   }

   // ---------------------------------------------------------------- the Clapper

   /** Two boards that hate each other, on bird's legs. 20 high. */
   void clapper() {
      bone("body", "root", v(0, 9, -3));
      limb(v(0, 9, -5), v(0, 10.4, -1), 5, WOODD);
      for (int i = 0; i < 4; i++) {
         ring(v(0, 9.6 + .2 * i, -4 + i * 1.1), v(0, .3, 1), 2.9, .8, .9, 9, i % 2 == 0 ? ROPE : PAPERR, 0);
      }
      for (int t = 0; t < 2; t++) {
         boolean top = t == 0;
         double k = top ? 1 : -1, y = 9.8;
         bone(top ? "top" : "low", "body", v(0, 9.8, -2));
         for (int i = 0; i < 5; i++) {
            double z = -1.4 + i * 3.4, wide = 6.6 + 2.2 * Math.sin(Math.PI * (i + .8) / 6);
            box(-wide / 2, y + (top ? .25 : -2.5), z, wide / 2, y + (top ? 2.5 : -.25), z + 3.6, i % 2 == 0 ? PALEW : WOOD);
            box(-wide / 2 + .7, y + (top ? .02 : -.4), z + .2, wide / 2 - .7, y + (top ? .4 : -.02), z + 3.3, LACQ);
         }
         box(-2.6, y + (top ? .3 : -2.2), 15, 2.6, y + (top ? 2.2 : -.3), 17.6, WOODD);
         if (top) {
            // an eye painted on each side, and brows that were cut with a knife
            for (int d = -1; d <= 1; d += 2) {
               disc(v(d * 4.15, 11.2, 7.4), v(1, 0, 0), 1.5, .5, 6, LINEN);
               box(d * 4.4 - .3, 10.6, 7.2, d * 4.4 + .3, 11.8, 8.4, INK);
               bar(v(d * 3.6, 12.6, 4), v(d * 3.8, 13.4, 10), v(1, 0, 0), 1.6, .9, LACQD);
            }
            for (int i = 0; i < 5; i++) {
               shard(v(-2.4 + i * 1.2, 12, -1 + i % 2), v(-3.8 + i * 1.9, 17.4 + 1.6 * hash(i, 1, 61), -4 - 2 * hash(i, 2, 61)), 1.1, i % 2 == 0 ? PAPERR : HAIR);
            }
         }
         for (int d = -1; d <= 1; d += 2) {
            for (int i = 0; i < 4; i++) {
               box(d * 3.3 - .4, y + k * .1 - .35, 3 + i * 3.4, d * 3.3 + .4, y + k * .1 + .35, 4.2 + i * 3.4, BRASS);
            }
         }
      }
      bone("tail", "body", v(0, 10, -5));
      for (int i = 0; i < 5; i++) {
         bar(v((i - 2) * .8, 10, -5), v((i - 2) * 2.8, 13 - Math.abs(i - 2) * 1.6, -14 - 2 * hash(i, 3, 61)), v(1, 0, 0), 2, .4, i % 2 == 0 ? PAPER : PAPERR);
      }
      for (int d = -1; d <= 1; d += 2) {
         bone("leg" + side(d), "body", v(d * 2.2, 8.4, -3));
         limb(v(d * 2.2, 8.8, -3), v(d * 3, 4.8, -5.4), 1.5, PALEW);
         bone("shin" + side(d), "leg" + side(d), v(d * 3, 4.8, -5.4));
         limb(v(d * 3, 5, -5.4), v(d * 3, .4, -2.6), 1.1, WOODD);
         for (int i = -1; i <= 1; i++) {
            limb(v(d * 3, .4, -2.8), v(d * 3 + i * 1.7, .3, .4), .8, WOODD);
         }
         limb(v(d * 3, .4, -2.8), v(d * 3, .3, -4.6), .8, WOODD);
      }
   }

   // ---------------------------------------------------------------- the Thudder

   /** A drum that got up. Its tail is the stick. 38 high without it. */
   void thudder() {
      bone("trunk", "root", v(0, 20, 0));
      int n = 14;
      for (int i = 0; i < n; i++) {
         double q = Math.PI * 2 * i / n, c = Math.cos(q), w = Math.sin(q);
         Mat m = i % 3 == 0 ? LACQD : LACQ;
         bar(v(c * 12.4, 12, w * 12.4), v(c * 14.8, 23.1, w * 14.8), v(-w, 0, c), 7.2, 2, m);
         bar(v(c * 14.8, 22.9, w * 14.8), v(c * 13, 34, w * 13), v(-w, 0, c), 7.2, 2, m);
         // lacing, from hoop to hoop
         double q2 = Math.PI * 2 * (i + .5) / n;
         limb(v(c * 14.2, 33, w * 14.2), v(Math.cos(q2) * 15.8, 22.6, Math.sin(q2) * 15.8), .9, ROPE);
         limb(v(Math.cos(q2) * 15.8, 22.6, Math.sin(q2) * 15.8), v(c * 13.6, 13, w * 13.6), .9, ROPE);
      }
      disc(v(0, 12.4, 0), v(0, 1, 0), 12, 1.6, 7, WOODD);
      ring(v(0, 33.6, 0), v(0, 1, 0), 13.9, 1.8, 2, 18, HIDED, 0);
      ring(v(0, 14, 0), v(0, 1, 0), 13.6, 1.5, 1.6, 16, IRON, 0);
      bone("skin", "trunk", v(0, 34, 0));
      disc(v(0, 34.4, 0), v(0, 1, 0), 13, .9, 12, HIDE);
      ring(v(0, 34.95, 0), v(0, 1, 0), 8, 1.5, .3, 18, INK, .2);
      disc(v(0, 34.95, 0), v(0, 1, 0), 2.4, .3, 5, LACQ);
      bone("glow", "trunk", v(0, 23, 0));
      ring(v(0, 22.8, 0), v(0, 1, 0), 15.5, .5, 1.4, 20, GOLD, 0);
      // a carved face, hung from the front
      bone("head", "trunk", v(0, 24, 13));
      box(-6.4, 17, 13, 6.4, 27, 17.4, LACQD);
      box(-7.2, 25.4, 13.4, 7.2, 29, 18.6, LACQ);
      bar(v(-7, 26.8, 18.4), v(-1, 24.4, 19.4), v(0, 1, 0), 2.6, 2.2, HAIR);
      bar(v(7, 26.8, 18.4), v(1, 24.4, 19.4), v(0, 1, 0), 2.6, 2.2, HAIR);
      box(-1.9, 19.4, 17, 1.9, 24.4, 20.6, LACQ);
      box(-3, 18.6, 17, 3, 20.6, 20, LACQ);
      for (int d = -1; d <= 1; d += 2) {
         box(d * 3.9 - 1.5, 21.4, 17.2, d * 3.9 + 1.5, 24, 18.2, LINEN);
         box(d * 3.7 - .6, 21.8, 18, d * 3.7 + .6, 23.2, 18.6, INK);
         limb(v(d * 7, 26, 15), v(d * 11, 29, 13), 2.2, BRASS);
         shard(v(d * 11, 28.8, 13), v(d * 12.6, 34.8, 14.6), 1.8, BRASS);
         shard(v(d * 4.6, 16.6, 18), v(d * 5.4, 21.4, 19), 1.4, LINEN);
         bar(v(d * 6.6, 24, 15), v(d * 8.8, 17, 15), v(0, 0, 1), 4, 1.2, HAIR);
      }
      bone("jaw", "head", v(0, 17.6, 14));
      box(-5.6, 13.6, 13.4, 5.6, 17, 18.6, LACQ);
      box(-4.4, 16.6, 14, 4.4, 17.5, 18, INK);
      for (int i = 0; i < 6; i++) {
         box(-4.4 + i * 1.5, 16.6, 17.6, -3.3 + i * 1.5, 18.4, 18.5, LINEN);
      }
      for (int i = 0; i < 7; i++) {
         bar(v(-4.5 + i * 1.5, 14, 17), v(-5.4 + i * 1.8, 7 + 2 * hash(i, 4, 62), 16.4), v(1, 0, 0), 1.7, 1, i % 2 == 0 ? HAIR : ROPE);
      }
      // the tail: three lengths, and a head bound in rope
      bone("tail", "trunk", v(0, 24, -14));
      limb(v(0, 24, -13), v(0, 34, -24), 4, WOOD);
      bone("tail2", "tail", v(0, 34, -24));
      limb(v(0, 33.4, -23.6), v(0, 50, -22), 3.2, WOOD);
      ring(v(0, 34, -24), v(1, 0, 0), 2.6, 1, 3.6, 8, BRASS, 0);
      bone("tail3", "tail2", v(0, 50, -22));
      limb(v(0, 49.6, -22.2), v(0, 55, -8), 2.6, WOOD);
      ring(v(0, 50, -22), v(1, 0, 0), 2.1, .9, 3, 8, BRASS, 0);
      mallet(v(0, 56.6, -8), v(0, 50.4, -5), 4.6);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         String q = (fore ? "fore" : "hind") + side(d);
         double x = d * 8.6, z = fore ? 8 : -8;
         bone(q, "trunk", v(x, 14, z));
         limb(v(x, 15.4, z), v(x + d * 1.4, 6.4, z * 1.1), 6.4, WOOD);
         limb(v(x + d * 1.4, 8, z * 1.1), v(x + d * 1.4, 1, z * 1.1 + .6), 5, WOODD);
         ring(v(x + d * 1.4, 5.6, z * 1.1), v(0, 1, 0), 3.4, 1, 1.4, 8, BRASS, 0);
         box(x + d * 1.4 - 3.4, 0, z * 1.1 - 2.6, x + d * 1.4 + 3.4, 2, z * 1.1 + 4, IRON);
      }
   }

   /** The head of a beater, from end to end: wood bound round and round with rope, red at both faces. */
   void mallet(double[] a, double[] b, double r) {
      double[] m0 = mix(a, b, .12), m1 = mix(a, b, .88);
      limb(m0, m1, r * 1.62, ROPE);
      double[] n = v(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
      disc(a, n, r * .92, r * .34, 6, LACQ);
      disc(b, n, r * .92, r * .34, 6, LACQ);
      for (int i = 0; i < 4; i++) {
         ring(mix(a, b, .2 + .2 * i), n, r * .92, r * .2, r * .3, 10, i % 2 == 0 ? ROPE : HIDED, 0);
      }
   }

   // ---------------------------------------------------------------- the Cymbalist

   /** Straw, paper and two bronze plates. 37 high. */
   void cymbalist() {
      bone("hips", "root", v(0, 15, 0));
      for (int d = -1; d <= 1; d += 2) {
         bone("leg" + side(d), "root", v(d * 2.4, 14, 0));
         limb(v(d * 2.4, 14.6, 0), v(d * 2.8, 2, 0), 2.6, WOODD);
         box(d * 2.8 - 1.9, 0, -2.4, d * 2.8 + 1.9, 1, 3.4, PALEW);
         box(d * 2.8 - 1.7, 1, -1.8, d * 2.8 + 1.7, 2.6, 2.4, LINEN);
      }
      bone("chest", "hips", v(0, 16, 0));
      limb(v(0, 14, 0), v(0, 28, 0), 6, INDIGOD);
      // the coat: paper over straw, strip upon strip
      for (int row = 0; row < 4; row++) {
         bone("coat" + row % 2, "chest", v(0, 26, 0));
         int n = 11 + row;
         for (int i = 0; i < n; i++) {
            double q = Math.PI * 2 * (i + .5 * (row & 1)) / n, c = Math.cos(q), w = Math.sin(q), h = hash(i, row, 63), top = 28.6 - row * 5, r = 3.4 + row * .8;
            bar(v(c * r, top, w * r * .8), v(c * (r + 2.4 + .8 * h), top - 8.6 - 2 * h, w * (r + 2.2 + .8 * h) * .85), v(-w, 0, c), 3.3, .5, (i + row) % 5 == 0 ? PAPERR : (i + row) % 3 == 0 ? STRAW : row == 3 ? STRAWD : PAPER);
         }
      }
      ring(v(0, 17.4, 0), v(0, 1, 0), 5.9, 1, 1.6, 12, ROPE, 0);
      bone("head", "chest", v(0, 29, 0));
      box(-2.7, 28.4, -2.6, 2.7, 34, 2.8, VOID);
      box(-1.9, 31, 2.7, -.8, 31.8, 3.1, EYE);
      box(.8, 31, 2.7, 1.9, 31.8, 3.1, EYE);
      // a hat as wide as he is broad
      for (int i = 0; i < 16; i++) {
         double q = Math.PI * i / 8, c = Math.cos(q), w = Math.sin(q);
         bar(v(c * .6, 38, w * .6), v(c * 9.6, 31.6, w * 9.6), v(-w, 0, c), 4, .7, i % 2 == 0 ? STRAW : STRAWD);
         if (i % 2 == 0 && w < .8) {
            paper(c * 9.2, 31.4, w * 9.2, 6.6 + 2 * hash(i, 5, 63), 1.7, i % 6 == 0 ? PAPERR : PAPER);
         }
      }
      shard(v(0, 37.4, 0), v(0, 41.4, 0), 1.8, LACQ);
      for (int d = -1; d <= 1; d += 2) {
         bone("arm" + side(d), "chest", v(d * 4.6, 26.6, 0));
         limb(v(d * 4.4, 26.8, 0), v(d * 8.4, 20.4, 1), 3, INDIGO);
         bone("fore" + side(d), "arm" + side(d), v(d * 8.4, 20.4, 1));
         limb(v(d * 8.4, 20.6, 1), v(d * 8.8, 15, 7), 2.2, LINEN);
         bone("cym" + side(d), "fore" + side(d), v(d * 8.8, 14.6, 7.6));
         cymbal(v(d * 8.4, 14.2, 8), v(-d, .12, .2), 6.2);
      }
   }

   /** A bronze plate with a boss and a red cord. */
   void cymbal(double[] c, double[] n, double r) {
      double l = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]), x = n[0] / l, y = n[1] / l, z = n[2] / l;
      disc(c, n, r, r * .08, 9, BRASS);
      ring(c, n, r * .98, r * .09, r * .13, 18, IRON, 0);
      ring(c, n, r * .66, r * .05, r * .13, 14, HIDED, 0);
      disc(v(c[0] - x * r * .1, c[1] - y * r * .1, c[2] - z * r * .1), n, r * .34, r * .2, 5, BRASS);
      limb(v(c[0] - x * r * .2, c[1] - y * r * .2, c[2] - z * r * .2), v(c[0] - x * r * .5, c[1] - y * r * .5 - r * .3, c[2] - z * r * .5), r * .16, LACQ);
   }

   // ---------------------------------------------------------------- the Drummer

   /** His chest is a drum, his arms reach the ground, and his ears are bound. 82 high, 72 across the shoulders. */
   void drummer() {
      bone("hips", "root", v(0, 26, 0));
      box(-10, 21, -8, 10, 29, 8, INDIGOD);
      for (int i = 0; i < 4; i++) {
         ring(v(0, 25 + i * 1.7, 0), v(0, 1, 0), 11.4 - .2 * i, 1.8, 1.7, 14, i % 2 == 0 ? ROPE : LINEN, 0);
      }
      // the knot, its ends, and the apron
      bone("apron", "hips", v(0, 27, 10));
      for (int i = 0; i < 5; i++) {
         bar(v((i - 2) * 3, 26, 10.6), v((i - 2) * 3.6, 7 + Math.abs(i - 2) * 2, 13.4 - Math.abs(i - 2) * .5), v(1, 0, 0), 3.7, .9, i % 2 == 0 ? INDIGO : LINEN);
         box((i - 2) * 3.6 - 1.7, 6.2 + Math.abs(i - 2) * 2, 12.4 - Math.abs(i - 2) * .5, (i - 2) * 3.6 + 1.7, 7.8 + Math.abs(i - 2) * 2, 14 - Math.abs(i - 2) * .5, BRASS);
      }
      for (int d = -1; d <= 1; d += 2) {
         limb(v(d * 1.4, 28, 12), v(d * 5, 31, 14), 3.4, ROPE);
         limb(v(d * 1.2, 27.4, 12), v(d * 3.4, 17, 15.4), 2.2, ROPE);
         // short legs, bent outwards, in wide cloth
         bone("leg" + side(d), "root", v(d * 7.4, 25, 0));
         limb(v(d * 7, 26, 0), v(d * 12.6, 14.6, 3), 11.4, INDIGO);
         limb(v(d * 7.6, 25, -2.4), v(d * 13.4, 13.6, -1), 9.4, INDIGOD);
         bone("shin" + side(d), "leg" + side(d), v(d * 12.6, 14.4, 3));
         limb(v(d * 12.6, 16, 2.6), v(d * 12.4, 8, .8), 10.4, INDIGO);
         for (int i = 0; i < 4; i++) {
            ring(v(d * 12.2, 2.8 + i * 1.7, 0), v(0, 1, 0), 4.2, 1.4, 1.6, 10, i % 2 == 0 ? LINEN : ROPE, 0);
         }
         box(d * 12.2 - 3.4, 1.4, -3.6, d * 12.2 + 3.4, 9, 3.4, FLESHD);
         box(d * 12.2 - 4.4, 0, -4.4, d * 12.2 + 4.4, 2.6, 8.4, FLESH);
         for (int i = 0; i < 4; i++) {
            box(d * 12.2 - 4.2 + i * 2.2, 0, 8, d * 12.2 - 2.4 + i * 2.2, 2, 10, FLESHD);
         }
      }
      bone("chest", "hips", v(0, 30, 0));
      barrel(0, 46, -12, 12, 17, 18, LACQ, LACQD, IRON);
      // lacing between the two skins
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, b = Math.PI * 2 * (i + .5) / 18;
         limb(v(Math.cos(a) * 18.4, 46 + Math.sin(a) * 18.4, 12), v(Math.cos(b) * 20.4, 46 + Math.sin(b) * 20.4, 0), .9, ROPE);
         limb(v(Math.cos(b) * 20.4, 46 + Math.sin(b) * 20.4, 0), v(Math.cos(a) * 18.4, 46 + Math.sin(a) * 18.4, -12), .9, ROPE);
      }
      skin(0, 46, -12.6, -1, 17, 18);
      bone("skin", "chest", v(0, 46, 12));
      skin(0, 46, 12.6, 1, 17, 22);
      bone("glow", "chest", v(0, 46, 12));
      ring(v(0, 46, 13.8), v(0, 0, 1), 13.6, 1.1, .7, 24, GOLD, 0);
      disc(v(0, 46, 13.8), v(0, 0, 1), 3.8, .7, 6, GOLD);
      // a crack runs over it later
      bone("tear", "chest", v(0, 46, 12));
      double[][] line = {{-11, 55}, {-6.4, 51.6}, {-3.2, 53}, {.6, 47.4}, {3.4, 48.6}, {6.4, 41}, {10.6, 37}};
      for (int i = 0; i + 1 < line.length; i++) {
         bar(v(line[i][0], line[i][1], 14), v(line[i + 1][0], line[i + 1][1], 14), v(0, 0, 1), .8, 2.2 - Math.abs(i - 2.5) * .4, VOID);
         bar(v(line[i][0], line[i][1], 14.2), v(line[i + 1][0], line[i + 1][1], 14.2), v(0, 0, 1), .7, .7, GOLD);
      }
      // the yoke: rope as thick as a leg over both shoulders, and paper on it
      bone("yoke", "chest", v(0, 62, 0));
      double[] last = null;
      for (int i = 0; i <= 12; i++) {
         double q = Math.PI * i / 12, x = Math.cos(q) * 22, y = 57 + Math.sin(q) * 9;
         double[] p = v(x, y, 1 + 2 * Math.sin(q));
         if (last != null) {
            limb(last, p, 6.2, i % 2 == 0 ? ROPE : HIDED);
         }
         if (i % 2 == 0 && i > 0 && i < 12 && i != 6) {
            paper(x, y - 2, 6.6 + 2 * Math.sin(q), 12, 3.6, i % 4 == 0 ? PAPERR : PAPER);
         }
         last = p;
      }
      // four bronze plates on a hoop behind him: they ring when he is answered
      bone("hoop", "chest", v(0, 60, -12));
      ring(v(0, 62, -14), v(0, 0, 1), 25, 1.3, 1.6, 26, WOODD, 0);
      limb(v(0, 40, -13), v(0, 88, -14), 2, WOODD);
      for (int i = 0; i < 4; i++) {
         double q = Math.PI * (.14 + .24 * i), x = Math.cos(q) * 25, y = 62 + Math.sin(q) * 25;
         bone("pip" + i, "hoop", v(x, y, -14));
         disc(v(x, y, -13), v(0, 0, 1), 5, .9, 6, BRASS);
         ring(v(x, y, -12.8), v(0, 0, 1), 5, .7, 1.4, 14, IRON, 0);
         disc(v(x, y, -12.2), v(0, 0, 1), 1.7, 1.2, 4, HIDED);
         bone("lit" + i, "pip" + i, v(x, y, -13));
         ring(v(x, y, -12.2), v(0, 0, 1), 3.5, 1, .8, 14, GOLD, 0);
         disc(v(x, y, -11.8), v(0, 0, 1), 1.6, .9, 4, GOLD);
      }
      head();
      for (int d = -1; d <= 1; d += 2) {
         armAt[d < 0 ? 0 : 1] = boxes.size();
         arm(d);
      }
      armAt[2] = boxes.size();
   }

   void head() {
      bone("head", "chest", v(0, 62, 5));
      limb(v(0, 60, 3), v(0, 66, 7), 9, FLESHD);
      box(-6.6, 63, 2, 6.6, 77, 14, FLESH);
      box(-5.4, 61.6, 6, 5.4, 65, 15.2, FLESH);
      // the cloth, round and round over both ears
      for (int i = 0; i < 5; i++) {
         ring(v(0, 68.6 + i * 1.9, 8), v(.12 * (i % 2 * 2 - 1), 1, .06), 8.3 - .15 * i, 1.4, 1.8, 14, i % 2 == 0 ? LINEN : HIDE, 0);
      }
      for (int d = -1; d <= 1; d += 2) {
         disc(v(d * 8.4, 70.6, 7), v(1, 0, 0), 3.8, 2.4, 6, LINEN);
         bar(v(d * 8, 68.4, 3), v(d * 11, 55, -4), v(0, 0, 1), 3, .7, LINEN);
         box(d * 3.1 - 1.7, 67.4, 13.8, d * 3.1 + 1.7, 68.5, 15.8, EYE);
         bar(v(d * 1, 69.4, 15.6), v(d * 6, 70.8, 14.8), v(0, 0, 1), 2, 1.6, HAIR);
         // a moustache that hangs like two brushes
         limb(v(d * .8, 64.8, 15.6), v(d * 5.4, 63.4, 16), 2, HAIR);
         limb(v(d * 5.4, 63.4, 16), v(d * 7.6, 54.4, 16.6), 1.5, HAIR);
      }
      box(-1.5, 64.8, 14.4, 1.5, 68.4, 17, FLESH);
      box(-3.6, 62.6, 14.8, 3.6, 63.6, 15.6, VOID);
      bone("beard", "head", v(0, 62, 14));
      for (int i = 0; i < 5; i++) {
         limb(v((i - 2) * 1.9, 62.6, 14.4), v((i - 2) * 1.2, 52 + Math.abs(i - 2) * 2.4, 17), 2, HAIR);
      }
      box(-1.9, 54.4, 15.4, 1.9, 56, 18, LACQ);
      // hair, tied up, and as long as his back
      bone("knot", "head", v(0, 77, 5));
      limb(v(0, 76, 6), v(0, 81, 3), 6.4, HAIR);
      ring(v(0, 80, 3.6), v(0, 1, -.5), 3.7, 1.3, 1.8, 10, LACQ, 0);
      bone("mane", "knot", v(0, 82, 2));
      for (int i = 0; i < 9; i++) {
         double k = (i - 4) / 4.0, h = hash(i, 6, 64);
         limb(v(k * 1.6, 81, 2.6), v(k * 6, 85 - 3 * Math.abs(k) + h, -8), 2.4, HAIR);
         limb(v(k * 6, 85 - 3 * Math.abs(k) + h, -8), v(k * 9, 70 - 6 * h, -20 - 3 * h), 1.8, HAIR);
      }
   }

   void arm(int d) {
      String q = side(d);
      bone("arm" + q, "chest", v(d * 21, 57, 1));
      limb(v(d * 19, 57, 1), v(d * 26, 55.6, 1), 13, FLESH);
      limb(v(d * 24, 57, 1), v(d * 30, 39, 2), 10.4, FLESH);
      limb(v(d * 26.4, 53, 3.4), v(d * 30.4, 42, 4), 7, FLESHD);
      ring(v(d * 28.4, 44, 1.8), v(d * .3, -1, 0), 6.6, 1.4, 2.4, 12, LACQ, 0);
      ring(v(d * 28.8, 42.4, 1.8), v(d * .3, -1, 0), 6.5, 1, 1, 12, BRASS, 0);
      bone("fore" + q, "arm" + q, v(d * 30, 38.6, 2));
      limb(v(d * 30, 40.6, 1.6), v(d * 29.6, 24, 8), 9.4, FLESH);
      for (int i = 0; i < 6; i++) {
         ring(mix(v(d * 29.9, 35, 3.8), v(d * 29.6, 25, 7.6), i / 5.0), v(0, -1, .4), 5.6 - .1 * i, 1.4, 1.9, 11, i % 2 == 0 ? LINEN : ROPE, 0);
      }
      box(d * 29.6 - 4.6, 16.4, 5, d * 29.6 + 4.6, 24.6, 13.4, FLESH);
      bone("stick" + q, "fore" + q, v(d * 29.6, 20, 10));
      // the hand is shut round the handle; the head is bound rope, as large as a barrel
      limb(v(d * 29.6, 20.6, -6), v(d * 29.6, 19.4, 37), 3.6, WOOD);
      ring(v(d * 29.6, 20.6, -5), v(0, 0, 1), 2.8, 1.4, 2.4, 8, BRASS, 0);
      for (int i = 0; i < 4; i++) {
         box(d * 29.6 - 5.2, 16.6, 5.4 + i * 2.1, d * 29.6 + 5.2, 23.4, 7.1 + i * 2.1, FLESHD);
      }
      mallet(v(d * 29.6, 29.6, 37), v(d * 29.6, 9, 37), 7.4);
      for (int i = 0; i < 3; i++) {
         bar(v(d * 29.6 + (i - 1) * 1.6, 19, 29), v(d * 29.6 + (i - 1) * 3, 8 + 2 * i % 3, 27), v(1, 0, 0), 2, .4, i % 2 == 0 ? PAPERR : PAPER);
      }
   }
   static double terrace(double d) {
      return d < 20 ? 0 : d < 30 ? -5 : d < 42 ? -10 : d < 58 ? -15 : -15 - (d - 58) * 1.4;
   }

   void lump(double x, double y, double z, double r, int seed, Mat m) {
      double a = hash(seed, 1, 3) * 1.4 - .7, c = Math.cos(a), w = Math.sin(a);
      bar(v(x - c * r, y, z + w * r), v(x + c * r, y + .1 * r, z - w * r), v(0, 1, 0), r * .5, r * 1.3, m);
      bar(v(x - c * r * .6, y + r * .2, z + w * r), v(x + c * r * .6, y + r * .25, z - w * r), v(0, 1, 0), r * .56, r * .9, m);
   }

   void maple(double x, double y, double z, double h, int seed) {
      blocksAt(x, y, z, 70 * hash(seed, 1, 9));
      limb(v(0, -.5, 0), v(.3 * h * .2, h * .5, 0), h * .09, WOODD);
      for (int i = 0; i < 5; i++) { double q = i * 1.9 + seed; limb(v(.06 * h, h * .45, 0), v(Math.cos(q) * h * .34, h * (.62 + .06 * i), Math.sin(q) * h * .34), h * .045, WOODD); }
      for (int i = 0; i < 90; i++) { double q = i * 2.4, u = hash(i, seed, 5), r = h * .46 * Math.sqrt(hash(i, seed, 6)); double a = 6.28 * hash(i, seed, 8); box(Math.cos(q) * r - .5, h * (.58 + .34 * u * (1 - r / h)) - .3, Math.sin(q) * r - .5, Math.cos(q) * r + .5, h * (.58 + .34 * u * (1 - r / h)) + .35, Math.sin(q) * r + .5, LEAF); }
   }

   /** A drum as large as a house, under its own roof, looking south. */
   void house(double x, double y, double z, double turn, double k) {
      at(x, y, z, turn, 16 * k / 4);
      int from = boxes.size();
      barrel(0, 20, -12, 10, 14, 18, LACQ, LACQD, IRON); skin(0, 20, 10.6, 1, 14, 24);
      for (int d = -1; d <= 1; d += 2) { limb(v(d * 17, 0, 6), v(d * 17, 40, 6), 3, WOODD); limb(v(d * 17, 0, -9), v(d * 17, 40, -9), 3, WOODD); limb(v(d * 19, 1.5, -13), v(d * 19, 1.5, 13), 3, WOOD); limb(v(d * 17, 6, 6), v(d * 6, 3, 6), 2.4, WOOD); limb(v(d * 17, 34, 12), v(d * 17, 29, 12), .6, ROPE); box(d * 17 - 1.6, 24, 10.6, d * 17 + 1.6, 29, 13.6, LAMPS); }
      box(-19, -3, -14, 19, .4, 14, STONE);
      limb(v(-20, 38, 6), v(20, 38, 6), 3, WOOD); limb(v(-20, 38, -9), v(20, 38, -9), 3, WOOD);
      for (int d = -1; d <= 1; d += 2) for (int i = 0; i < 12; i++) { double q = -23.6 + i * 4.3, up = Math.pow(Math.abs(i - 5.5) / 5.5, 3) * 3.4; bar(v(q, 52, -1.5), v(q, 43, -1.5 + d * 10), v(1, 0, 0), 4.2, 1.4, TILE); bar(v(q, 43.2, -1.5 + d * 10), v(q, 39.6 + up, -1.5 + d * 19), v(1, 0, 0), 4.2, 1.4, TILE); }
      limb(v(-25, 53, -1.5), v(25, 53, -1.5), 3, TILE);
      for (int i = 0; i < 7; i++) paper(-15 + i * 5, 36, 9, 5, 1.6, i % 3 == 0 ? PAPERR : PAPER);
      limb(v(-17, 36.6, 9), v(17, 36.6, 9), 1.1, ROPE);
   }

   void mountain(double x, double y, double z, double h, double wide, int seed, boolean drum) {
      blocksAt(x, y, z, 0);
      for (int i = 0; i < 16; i++) { double t = i / 16.0, r = wide * Math.pow(1 - t, 1.25) + 3; for (int k = 0; k < 9; k++) { double q = Math.PI * k / 8 + .2 * hash(i, k, seed); double rr = r * (.86 + .3 * hash(k, i / 3, seed)); box(Math.cos(q) * rr - r * .3, t * h, Math.sin(q) * rr * .5 - r * .3, Math.cos(q) * rr + r * .3, t * h + h / 15.0, Math.sin(q) * rr * .5 + r * .3, FARM); } }
      if (drum) { disc(v(0, h + 9, 0), v(0, 0, 1), 11, 3, 12, HIDE); ring(v(0, h + 9, 1), v(0, 0, 1), 11.4, 1.4, 4, 24, LACQ, 0); ring(v(0, h + 9, 2.4), v(0, 0, 1), 7, 1.2, .6, 20, INK, .2); limb(v(-10, h - 2, 0), v(-8, h + 8, 0), 1.6, WOODD); limb(v(10, h - 2, 0), v(8, h + 8, 0), 1.6, WOODD); for (int d = -1; d <= 1; d += 2) box(d * 14 - 1, h + 1, 2, d * 14 + 1, h + 4, 4, LAMPS); }
   }

   /** One arm swung up about its shoulder: only boxes on that side, from the shoulder outwards. */
   void lift(int from, int side, double[] at, double deg) {
      double a = Math.toRadians(deg), c = Math.cos(a), s = Math.sin(a);
      for (int i = armAt[side > 0 ? 1 : 0]; i < armAt[side > 0 ? 2 : 1]; i++) {
         Box b = boxes.get(i);
         double y = b.cy - at[1], z = b.cz - at[2];
         b.cy = at[1] + y * c - z * s; b.cz = at[2] + y * s + z * c;
         double[] h = {b.hx, b.hy, b.hz}, e = new double[3], m;
         for (int r = 0; r < 3; r++) { double p = b.r[r * 3 + 1], q = b.r[r * 3 + 2]; b.r[r * 3 + 1] = p * c - q * s; b.r[r * 3 + 2] = p * s + q * c; for (int k = 0; k < 3; k++) e[k] += Math.abs(b.r[r * 3 + k]) * h[r]; }
         m = new double[] {b.cx, b.cy, b.cz};
         for (int k = 0; k < 3; k++) { b.lo[k] = m[k] - e[k]; b.hi[k] = m[k] + e[k]; }
      }
   }

   final int[] armAt = new int[3];

   void scene() {
      blocksAt(0, 0, 0, 0);
      // the skin he stands on
      disc(v(0, -.72, 0), v(0, 1, 0), 20, 1, 40, HIDE);
      ring(v(0, .1, 0), v(0, 1, 0), 12.4, 1.7, .12, 60, INK, .2);
      disc(v(0, .1, 0), v(0, 1, 0), 3.4, .12, 16, LACQ);
      ring(v(0, -.4, 0), v(0, 1, 0), 20.6, 1.4, 1.5, 64, LACQ, 0);
      for (int i = 0; i < 64; i++) { double q = Math.PI * i / 32; box(Math.cos(q) * 20.2 - .28, .2, Math.sin(q) * 20.2 - .28, Math.cos(q) * 20.2 + .28, .62, Math.sin(q) * 20.2 + .28, BRASS); bar(v(Math.cos(q) * 20.6, -1, Math.sin(q) * 20.6), v(Math.cos(q) * 21.4, -5, Math.sin(q) * 21.4), v(-Math.sin(q), 0, Math.cos(q)), 2.2, .4, i % 3 == 0 ? LACQD : LACQ); }
      // the terraces round it
      for (int x = -64; x < 64; x++) for (int z = -30; z < 44; z++) { double d = Math.hypot(x + .5, z + .5) + 2.4 * (n2(x, z, 11, 3) - .5); if (d < 21.4 || z < -14 - 6 * n2(x, 1, 7, 2) && Math.abs(x) < 60) continue; double y = Math.floor(terrace(d)); if (y < -34) continue; box(x, y - 6, z, x + 1, y, z + 1, n2(x, z, 5, 4) > .6 ? JADED : JADE); }
      // the wave: a ring that has left him and is on its way
      for (int i = 0; i < 92; i++) { double q = Math.PI * 2 * i / 92, r = 9.3; double c = Math.cos(q), w = Math.sin(q), x = -1.5 + c * r, z = -2.6 + w * r; if (Math.hypot(x, z) > 19.6) continue; bar(v(x - w * .34, .05, z + c * .34), v(x + w * .34, .05, z - c * .34), v(0, 1, 0), 1.3, .16, i % 4 == 0 ? RINGW : RINGC); bar(v(x - w * .34 + c * .3, .12, z + c * .34 + w * .3), v(x + w * .34 + c * .3, .12, z - c * .34 + w * .3), v(0, 1, 0), .5, .3, RINGC); }
      house(-17, -2.5, -21, 24, .4); house(22, -3, -14, -40, .36); house(33, -10, 6, -62, .32);
      for (int i = 0; i < 4; i++) { double q = Math.PI * (.25 + .5 * i); double x = Math.cos(q) * 17.4, z = Math.sin(q) * 17.4; if (z > 8) continue; at(x, 0, z, Math.toDegrees(Math.atan2(-x, -z)), 1.1); barrel(0, 24, -9, 9, 12, 14, LACQ, LACQD, IRON); skin(0, 24, 9.4, 1, 12, 16); for (int d = -1; d <= 1; d += 2) { limb(v(d * 12, 0, 8), v(d * 8, 14, -4), 2.6, WOODD); limb(v(d * 12, 0, -8), v(d * 8, 14, 4), 2.6, WOODD); } }
      maple(-27, -5, -8, 11, 1); maple(-34, -10, -9, 13, 2); maple(30, -5, -10, 10, 3); maple(41, -10, -6, 14, 4); maple(-42, -10, 4, 12, 5); maple(20, -5, -21, 9, 6);
      // mist between here and there
      for (int i = 0; i < 420; i++) { double t = hash(i, 1, 21), x = (hash(i, 2, 21) - .5) * (120 + 260 * t), z = -26 - 130 * t; lump(x, -20 + 9 * hash(i, 3, 21) - 6 * (1 - t), z, 5 + 9 * hash(i, 4, 21), i, MIST); }
      mountain(20, -26, -140, 66, 62, 7, true); mountain(-78, -30, -170, 58, 50, 8, false); mountain(112, -30, -180, 74, 56, 9, false); mountain(-34, -34, -210, 82, 60, 10, false);
      at(-1.6, 0, -2.6, 0, 1.45); int f0 = boxes.size(); drummer(); lift(f0, 1, v(-1.6 + 21 * 1.45 / 16, 57 * 1.45 / 16, -2.6), -128); lift(f0, -1, v(-1.6 - 21 * 1.45 / 16, 57 * 1.45 / 16, -2.6), -34);
      at(8.2, 0, 2.6, -40, 1.1); thudder(); at(-5.6, .7, 7.4, 50, 1.2); clapper(); at(-9.6, 0, 1.2, 52, 1.15); cymbalist();
      hunterAt(5.2, 1, 8.8, 24);
      double m = 190; sun(-.55 * m, .42 * m, .30 * m, 0xffd6a4, 1.7); sun(.6 * m, .5 * m, -.5 * m, 0xa8c8d0, .7);
      light(20, 62, -128, 0xffc070, 1500, 5);
      light(-1.5, 1.6, 4.6, 0x40e0ff, 30, 1);
   }

   static double[] heavenOf(double[] d) {
      double y = Math.max(0, d[1]), c = cloud(d, 1.2, 9);
      double[] low = rgb(0xf6dcb4), mid = rgb(0xa9c4bc), high = rgb(0x3f6a78), o = y < .16 ? mix(low, mid, y / .16) : mix(mid, high, Math.min(1, (y - .16) / .5));
      double k = .72 + .3 * c;
      return v(o[0] * k, o[1] * k, o[2] * k);
   }

   public static void main(String[] a) throws Exception {
      double k = Double.parseDouble(a[1]);
      GateConceptC6 c = new GateConceptC6();
      c.scene();
      c.heaven = GateConceptC6::heavenOf;
      c.eye = v(3.2, 3.6, 17.2); c.look = v(-.2, 5.4, 0); c.fov = 60;
      c.ambient = rgb(0x9ab0b0); for (int i = 0; i < 3; i++) c.ambient[i] *= .55;
      c.fog = v(.56, .60, .54); c.fogDepth = 230; c.exposure = .98; c.gloss = .12;
      c.render(new File(a[0]), (int) (1600 * k), (int) (1000 * k), Integer.parseInt(a[2]));
   }
}
