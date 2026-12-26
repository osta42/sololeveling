package com.sololeveling;

import static com.sololeveling.Floor17Statues.v;

/**
 * The heirs that live, and the things of the hall that move (docs/floors/17-hall-of-heirs.md, sections 5 and 6). Units
 * of 1/16 block, feet at 0, looking to +z, so their left is +x. All share porcelain hide under flaking gold leaf, a crest
 * like a fan, and wing skin that hangs from the arms like sleeves.
 */
public final class Floor17Shapes {
   static final Sculpt.Mat HIDE = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0xcfc6ca, 0xc4babf, 0xd9d1d4), HIDED = Sculpt.mat(Sculpt.CLOTH, 0, .2, 0xa3969d, 0x978a91, 0xaea2a8), LEAF = Sculpt.mat(Sculpt.METAL, 0, .9, 0xd2a546, 0xbf9239, 0xe2ba60),
      WING = Sculpt.mat(Sculpt.CLOTH, .22, 0, 0xa85a70, 0x9a4f65, 0xb5677d), WINGD = Sculpt.mat(Sculpt.CLOTH, .1, 0, 0x7a3d51, 0x6d3447, 0x86465b), LID = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0xe0cfcf, 0xd6c4c5),
      LASH = Sculpt.mat(Sculpt.ROCK, 0, 0, 0x3a2430), PUPIL = Sculpt.mat(Sculpt.ROCK, 0, 1, 0x1d1018), BLADE = Sculpt.mat(Sculpt.METAL, 0, 1, 0xe6dfe0, 0xd8cfd2), PERSON = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xc9a58f, 0xbf9a84, 0xd2b09b),
      NAIL = Sculpt.mat(Sculpt.CLOTH, 0, .2, 0xe2c6b8), GLINT = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xffe2a0), SCALE = Sculpt.mat(Sculpt.METAL, 0, .8, 0xb98c36, 0xa97e2e, 0xcaa04a), ABYSS = Sculpt.mat(Sculpt.ROCK, 0, 0, 0x0b080c, 0x09070a);
   private static final double PI = Math.PI;
   /** Crowns by pair of heirs. */
   public static final int[] KINDS = {Floor16Crown.PLAIN, Floor16Crown.THORNED, Floor16Crown.SLUMPED, Floor16Crown.ROOTED};
   /** The Ninth's train: this many pieces, this far apart, in blocks. */
   public static final int TRAIN = 18;
   public static final double PITCH = 1.12;
   /** How far below the hook the crown's foot hangs, and how long the chain over it is, in blocks. */
   public static final double HANG = 1.35;
   private static final int LINKS = 100;
   private final SculptProps s;

   Floor17Shapes(SculptProps s) {
      this.s = s;
   }

   static void draw(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      Floor17Shapes own = new Floor17Shapes(s);
      char last = name.charAt(name.length() - 1);
      switch (name) {
         case "hall" -> new Floor17Fittings(s).hall();
         case "robe" -> {
            s.bone("robe", "root", null);
            new Floor17Fittings(s).robe();
         }
         case "page1", "page2", "page3", "page4" -> own.page(last - '1');
         case "cadet1", "cadet2", "cadet3" -> own.cadet(last - '1');
         case "pretender" -> own.pretender();
         case "ninth" -> own.ninth();
         case "crown1", "crown2", "crown3", "crown4" -> own.crown(last - '1');
         case "cloth1", "cloth2", "cloth3", "cloth4" -> own.cloth(last - '1');
         case "chain" -> own.chain();
         case "lid" -> own.lid();
         case "beam" -> own.beam();
         case "quill" -> own.quill();
         case "wreath" -> {
            s.bone("wreath", "root", null);
            own.wreath(0, 0, 0, false);
         }
         case "candle" -> own.candle();
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- what they share

   /** Flakes of leaf on a limb: thin plates a little off the hide, thicker towards {@code a}. */
   private void leaf(double[] a, double[] b, double wide, int n, int seed) {
      double[] d = Sculpt.norm(Sculpt.sub(b, a)), u = Sculpt.norm(Sculpt.cross(Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), d)), w = Sculpt.cross(d, u);
      for (int i = 0; i < n; i++) {
         double t = Math.pow(Sculpt.hash(i, seed, 71), 1.5), k = Sculpt.hash(i, seed, 72), l = .5 + Sculpt.hash(i, seed, 73) * 1.1, side = k * 4;
         double[] c = Sculpt.mix(a, b, t), out = side < 1 ? u : side < 2 ? w : side < 3 ? Sculpt.v(-u[0], -u[1], -u[2]) : Sculpt.v(-w[0], -w[1], -w[2]), along = side < 1 || side >= 2 && side < 3 ? w : u;
         double o = wide / 2 + .06, off = (Sculpt.hash(i, seed, 74) - .5) * wide * .5;
         c = v(c[0] + out[0] * o + along[0] * off, c[1] + out[1] * o + along[1] * off, c[2] + out[2] * o + along[2] * off);
         s.bar(v(c[0] - d[0] * l / 2, c[1] - d[1] * l / 2, c[2] - d[2] * l / 2), v(c[0] + d[0] * l / 2, c[1] + d[1] * l / 2, c[2] + d[2] * l / 2), along, wide * (.35 + .3 * k), .18, LEAF);
      }
   }

   /** A sleeve of wing skin on an arm: three pieces that hang one from the other, open in front, on thin finger bones. */
   private void sleeve(String name, String arm, double[] at, double wide, double[] len, int q) {
      double y = at[1], w = wide;
      String on = arm;
      for (int i = 0; i < 3; i++) {
         String bone = name + (i + 1);
         s.bone(bone, on, v(at[0], y, at[2]));
         double low = y - len[i], w1 = w * (i == 0 ? 1.45 : i == 1 ? 1.2 : .8);
         for (int j = 0; j < 4; j++) {
            double u0 = (j + .5) / 4 - .5, u1 = u0 * (1 + .06 * j), z0 = at[2] + u0 * w, z1 = at[2] + u1 * w1, x0 = at[0] + q * (j % 2) * .35;
            s.bar(v(x0, y + .3, z0), v(x0 + q * .25, low - (i == 2 ? 1.2 * Sculpt.hash(j, q, 81) + (j - 1.5) * -.5 : .3), z1), v(0, 0, 1), Math.max(w, w1) / 4 * 1.18, .42, (j + i) % 2 == 0 ? WING : WINGD);
         }
         for (int j = 0; j < 2; j++) {
            double u = j - .5;
            s.limb(v(at[0], y, at[2] + u * w * .92), v(at[0] + q * .2, low, at[2] + u * w1 * .92), .5 - i * .08, HIDED);
         }
         if (i == 2) {
            s.bar(v(at[0] + q * .2, low + .2, at[2] - w1 * .4), v(at[0] + q * .2, low - .7, at[2] + w1 * .4), v(1, 0, 0), .55, .5, LEAF);
         }
         on = bone;
         y = low;
         w = w1;
      }
   }

   /** A crest like a fan: quills round a point, each its own bone, webs of skin on them. */
   private void fan(String head, double x, double y, double z, int n, double from, double len, double thick, boolean torn) {
      for (int i = 0; i < n; i++) {
         s.bone("q" + i, head, v(x, y, z));
         double l = len * (i == n / 2 ? 1.08 : i % 2 == 0 ? 1 : .88) * (torn && (i == 1 || i == 5) ? .55 : 1);
         s.limb(v(x, y, z), v(x, y + l * .62, z - l * .1), thick, HIDE);
         s.shard(v(x, y + l * .56, z - l * .09), v(x, y + l, z - l * .24), thick * .9, LEAF);
         // the web leans to the middle, so that a folded crest is a slim one
         double q = i < n / 2 ? 1 : -1, w = len * .3;
         if (!(torn && i == 3)) {
            s.bar(v(x + q * w * .18, y + from, z - .3), v(x + q * w * .42, y + l * .66, z - l * .11), v(1, 0, 0), w * .5, thick * .3, (i & 1) == 0 ? WING : WINGD);
            s.bar(v(x + q * w * .1, y + from, z - .2), v(x + q * w * .16, y + l * (torn ? .7 : .82), z - l * .14), v(1, 0, 0), w * .36, thick * .34, (i & 1) == 0 ? WINGD : WING);
         }
      }
   }

   /** A white glint on what is about to strike. */
   private void glint(String name, String on, double x, double y, double z, double r) {
      s.bone(name, on, v(x, y, z));
      for (int i = 0; i < 4; i++) {
         double a = PI * i / 4, l = (i & 1) == 0 ? r : r * .5;
         s.bar(v(x - Math.cos(a) * l, y - Math.sin(a) * l, z), v(x + Math.cos(a) * l, y + Math.sin(a) * l, z), v(0, 0, 1), r * .13, r * .13, GLINT);
      }
      s.bar(v(x, y, z - r), v(x, y, z + r), v(1, 0, 0), r * .13, r * .13, GLINT);
   }

   /** A closed lid, or an eye with a lid of its own over it. */
   private void lid(double x, double y, double z, double w, int q, Sculpt.Mat skin) {
      s.bar(v(x - w / 2, y + .1, z + q * -.12), v(x + w / 2, y - .02, z - q * .12), v(0, 1, 0), w * .55, w * .42, skin);
      s.bar(v(x - w / 2, y - w * .25, z + .2 - q * .12), v(x + w / 2, y - w * .27, z + .2 + q * -.24), v(0, 1, 0), .16, .28, LASH);
   }

   // ---------------------------------------------------------------- the Page

   /** A child of them, 1.3 high, in sleeves far too long. */
   private void page(int pair) {
      s.bone("body", "root", v(0, 7, 0));
      s.bar(v(0, 6.2, .2), v(0, 10.4, 0), v(1, 0, 0), 3.6, 2.8, HIDE);
      s.bar(v(0, 6, .1), v(0, 8, .3), v(1, 0, 0), 4.2, 3.4, HIDED);
      // a little gown that was somebody else's
      for (int i = 0; i < 10; i++) {
         double a = PI * 2 * i / 10, c = Math.sin(a), n = Math.cos(a);
         s.bar(v(c * 2, 9.4, n * 1.6), v(c * 4, 3 - (i & 1) * .7, n * 3.7), v(n, 0, -c), 2.5, .4, (i & 1) == 0 ? WING : WINGD);
      }
      s.bone("chest", "body", v(0, 10, 0));
      s.bar(v(0, 9.8, 0), v(0, 14, -.2), v(1, 0, 0), 4.4, 3, HIDE);
      s.bar(v(0, 13, 0), v(0, 14.4, 0), v(1, 0, 0), 5.2, 2.6, HIDE);
      Floor17Statues.band(s, 0, 13.6, 0, 2.7, 1.9, 1, .4, 8, WINGD);
      s.limb(v(0, 14, 0), v(0, 16, .3), 1.5, HIDE);
      s.bone("head", "chest", v(0, 15.4, 0));
      // a big soft head on a thin neck
      s.box(-2.7, 15.6, -2.2, 2.7, 20.3, 2.4, HIDE);
      s.box(-2.3, 20, -1.8, 2.3, 21, 1.9, HIDE);
      s.box(-3, 16.6, -1.7, 3, 19.6, 1.6, HIDE);
      s.bar(v(0, 17.2, 2), v(0, 16.1, 3.6), v(1, 0, 0), 2.2, 1.5, HIDE);
      s.bar(v(-.5, 15.95, 3.4), v(.5, 15.95, 3.4), v(0, 1, 0), .16, .5, LASH);
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.65 - .95, 17.2, 2.1, q * 1.65 + .95, 19.3, 2.62, PUPIL);
         s.box(q * 1.65 - .55 + .3, 18.4, 2.6, q * 1.65 - .1 + .3, 18.9, 2.7, LID);
         s.bar(v(q * .7, 19.5, 2.5), v(q * 2.8, 19.3, 2.2), v(0, 1, 0), .5, .6, HIDE);
         s.bone("lid" + (q < 0 ? "R" : "L"), "head", v(q * 1.65, 19.35, 2.4));
         s.box(q * 1.65 - 1.02, 18.6, 2.2, q * 1.65 + 1.02, 19.5, 2.78, LID);
         s.bone("head", "", null);
         s.shard(v(q * 2.6, 19, -.6), v(q * 4.6, 20.2, -3.4), 1, HIDE);
      }
      s.bar(v(-2.2, 20.2, 2.36), v(2.2, 20.2, 2.36), v(0, 1, 0), .7, .3, LEAF);
      s.shard(v(0, 20.2, 2.4), v(0, 18.9, 2.9), .7, LEAF);
      this.fan("head", 0, 20, -1.2, 5, .8, 5, .5, false);
      for (int q = -1; q <= 1; q += 2) {
         String k = q < 0 ? "R" : "L";
         s.bone("arm" + k, "chest", v(q * 2.6, 13.4, 0));
         s.limb(v(q * 2.6, 13.4, 0), v(q * 3.4, 9.6, .3), 1.2, HIDE);
         s.bar(v(q * 2.7, 13.9, 0), v(q * 3.3, 10.4, .2), v(0, 0, 1), 2.4, 1.7, WING);
         s.bone("fore" + k, "arm" + k, v(q * 3.4, 9.6, .3));
         s.limb(v(q * 3.4, 9.6, .3), v(q * 3.5, 5.8, .8), 1, HIDE);
         s.box(q * 3.5 - .6, 4.7, .3, q * 3.5 + .6, 6, 1.4, HIDE);
         for (int j = 0; j < 3; j++) {
            s.limb(v(q * 3.5 + (j - 1) * .45, 4.8, 1), v(q * 3.5 + (j - 1) * .55, 3.7, 1.3), .34, HIDE);
         }
         // down over the hands and a yard further
         this.sleeve("slv" + k, "fore" + k, v(q * 3.7, 9, .5), 2.8, new double[] {3, 3, 3.2}, q);
         s.bone("leg" + k, "root", v(q * 1.2, 6.6, 0));
         s.limb(v(q * 1.2, 6.8, 0), v(q * 1.3, 3.6, .9), 1.4, HIDE);
         s.bone("shin" + k, "leg" + k, v(q * 1.3, 3.6, .9));
         s.limb(v(q * 1.3, 3.7, .9), v(q * 1.3, 1.2, -.5), 1, HIDE);
         s.limb(v(q * 1.3, 1.3, -.5), v(q * 1.3, .5, 1.1), .9, HIDE);
         for (int j = -1; j <= 1; j++) {
            s.limb(v(q * 1.3 + j * .3, .4, .9), v(q * 1.3 + j * .6, .25, 2.2), .42, HIDED);
         }
      }
      s.bone("tail", "body", v(0, 7, -1.2));
      s.limb(v(0, 7, -1), v(0, 4.4, -4), 1.2, HIDE);
      s.limb(v(0, 4.5, -3.9), v(0, 3.6, -7.4), .8, HIDE);
      s.shard(v(0, 3.7, -7), v(0, 4.4, -9.6), .9, LEAF);
      // a yoke: it is as wide as this child is
      s.bone("crown", "chest", v(0, 13.4, 0));
      Floor16Crown.draw(s, v(0, 12.2, .2), Floor16Crown.RADIUS, KINDS[pair], false);
      // what it has taken from a hunter: a knot of light in the end of a sleeve
      s.bone("prize", "chest", v(0, 11, 4.6));
      s.shard(v(0, 11, 4.6), v(0, 13.2, 4.6), 1.7, GLINT);
      s.shard(v(0, 11, 4.6), v(0, 8.8, 4.6), 1.7, GLINT);
      for (int i = 0; i < 5; i++) {
         double a = PI * 2 * i / 5, c = Math.sin(a), n = Math.cos(a);
         s.bar(v(c * 1.7, 9, 4.6 + n * 1.7), v(c * 1.1, 11.4, 4.6 + n * 1.1), v(n, 0, -c), 1.3, .3, (i & 1) == 0 ? WING : LEAF);
      }
      this.glint("glint", "chest", 0, 9.5, 8, 4.6);
   }

   // ---------------------------------------------------------------- the Cadet

   /** 2.7 high, narrow as a heron, one finger grown into a blade. {@code kind} 0 still has a face, 1 a long one, 2 a muzzle. */
   private void cadet(int kind) {
      s.bone("body", "root", v(0, 20, 0));
      s.bar(v(0, 19, 0), v(0, 24, 0), v(1, 0, 0), 4.6, 3.6, HIDE);
      s.bar(v(0, 18, .2), v(0, 21, 0), v(1, 0, 0), 5.4, 4, HIDED);
      Floor17Statues.band(s, 0, 23, 0, 2.9, 2.4, 1.1, .5, 8, LEAF);
      // a coat of skin, cut away in front, long behind
      for (int i = 0; i < 11; i++) {
         double a = -PI * .82 + PI * 1.64 * i / 10 + PI, c = Math.sin(a), n = Math.cos(a), len = 5 + 9 * Math.pow((1 - n) / 2, 1.2);
         s.bone(i < 4 ? "coatL" : i < 7 ? "coatM" : "coatR", "body", i < 4 ? v(2.4, 22, -.6) : i < 7 ? v(0, 22, -2) : v(-2.4, 22, -.6));
         double[] a0 = v(c * 2.6, 22.6, n * 2.1), a1 = v(c * 4.4, 22 - len * .6, n * 4), a2 = v(c * 5.2, 21.4 - len, n * 5);
         Sculpt.Mat m = (i & 1) == 0 ? WING : WINGD;
         s.bar(a0, a1, v(n, 0, -c), 2.4, .45, m);
         s.bar(a1, a2, v(n, 0, -c), 2.6 - (i & 1) * .6, .4, m);
         if ((i & 1) == 0) {
            s.limb(v(a0[0] * 1.06, a0[1], a0[2] * 1.06), v(a2[0] * 1.05, a2[1] + .5, a2[2] * 1.05), .4, HIDED);
            s.shard(a2, v(a2[0] * 1.04, a2[1] - 1.4, a2[2] * 1.04), .5, LEAF);
         }
      }
      s.bone("chest", "body", v(0, 24, 0));
      s.bar(v(0, 23.4, 0), v(0, 29, .1), v(1, 0, 0), 4.2, 3.2, HIDE);
      s.bar(v(0, 27, .2), v(0, 33.4, 0), v(1, 0, 0), 6, 3.9, HIDE);
      s.bar(v(0, 28, 1.6), v(0, 33, 1.8), v(1, 0, 0), 3, 1.2, HIDE);
      s.bar(v(-3.6, 33.2, -.1), v(3.6, 33.2, -.1), v(0, 1, 0), 1.8, 3, HIDE);
      for (int i = 0; i < 5; i++) {
         // the breast is buttoned, down to the last one
         s.disc(v(0, 25.4 + i * 1.6, 1.75 + i * .16), v(0, 0, 1), .36, .3, 4, LEAF);
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 1, 26.4 + i * 1.5, 1.9 + i * .1), v(q * 2.9, 27 + i * 1.5, .9), v(0, 1, 0), .4, .4, HIDED);
         }
      }
      this.leaf(v(0, 33.5, 0), v(0, 24, 0), 4.4, 16, kind + 3);
      Floor17Statues.band(s, 0, 33.8, -.1, 2.3, 1.9, 1.6, .5, 8, WINGD);
      double nk = kind == 0 ? 37.4 : kind == 1 ? 37.8 : 38.2;
      s.bone("neck", "chest", v(0, 33.6, 0));
      s.limb(v(0, 33.4, -.2), v(0, 36, .3), 2, HIDE);
      s.limb(v(0, 35.6, .3), v(0, nk + .6, .1), 1.7, HIDE);
      s.bar(v(0, 34, -1.1), v(0, nk, -.8), v(1, 0, 0), .8, .9, LEAF);
      s.bone("head", "neck", v(0, nk, 0));
      s.at(0, nk / 16, 0, 0, 1);
      this.head(kind);
      s.at(0, 0, 0, 0, 1);
      this.fan("head", 0, nk + 3, -1.8, 5, 1, kind == 0 ? 5.4 : kind == 1 ? 7 : 8.6, .55, false);
      s.bone("crown", "head", v(0, nk + 5, 0));
      Floor16Crown.draw(s, v(0, nk + 5.2, .2), Floor16Crown.RADIUS, KINDS[kind], false);

      // the right arm, and what its forefinger has become
      s.bone("armR", "chest", v(-3.9, 32.6, 0));
      s.limb(v(-3.9, 32.8, 0), v(-5, 26, -.4), 1.7, HIDE);
      s.bar(v(-3.8, 33.6, 0), v(-4.8, 28.4, -.2), v(0, 0, 1), 3, 2.2, WINGD);
      s.disc(v(-3.9, 33, 0), v(-1, .5, 0), 1.6, 1, 6, LEAF);
      s.bone("foreR", "armR", v(-5, 26, -.4));
      s.limb(v(-5, 26.4, -.4), v(-5.1, 19.4, .4), 1.35, HIDE);
      this.leaf(v(-5.1, 19.4, .4), v(-5, 26, -.4), 1.35, 9, kind + 9);
      this.sleeve("slvR", "foreR", v(-5.2, 25.2, -.8), 3.4, new double[] {5, 5, 5.4}, -1);
      s.bone("handR", "foreR", v(-5.1, 19.2, .4));
      s.box(-6, 17.4, -.6, -4.3, 19.6, 1.3, HIDE);
      for (int j = 0; j < 3; j++) {
         s.limb(v(-5.9 + .1 * j, 17.8, .5 - j * .7), v(-5.2, 16.6, .1 - j * .5), .5, HIDE);
         s.limb(v(-5.2, 16.7, .1 - j * .5), v(-4.5, 17.4, .1 - j * .4), .45, HIDE);
      }
      s.limb(v(-4.4, 18.6, 1), v(-4.7, 16.9, 1.7), .5, HIDE);
      // knuckle, a ring, and 1.7 blocks of finger
      s.bar(v(-5.2, 18.2, .9), v(-5.2, 14.4, 1.1), v(1, 0, 0), .9, 1.1, HIDE);
      s.ring(v(-5.2, 15.2, 1.05), v(0, 1, 0), .75, .3, .7, 8, LEAF, 0);
      s.bar(v(-5.2, 14.8, 1.1), v(-5.2, 3, 1.1), v(1, 0, 0), .5, 1.25, BLADE);
      s.bar(v(-5.2, 14.4, 1.1), v(-5.2, -6, 1.1), v(1, 0, 0), .3, .8, BLADE);
      s.bar(v(-5.2, 4, 1.1), v(-5.2, -5, 1.1), v(1, 0, 1), .52, .52, BLADE);
      s.shard(v(-5.2, -4, 1.1), v(-5.2, -10.6, 1.1), .62, BLADE);
      this.glint("glint", "handR", -5.2, -3, 1.1, 5);

      // the left is always behind the back
      s.bone("armL", "chest", v(3.9, 32.6, 0));
      s.limb(v(3.9, 32.8, 0), v(5, 26, -.4), 1.7, HIDE);
      s.bar(v(3.8, 33.6, 0), v(4.8, 28.4, -.2), v(0, 0, 1), 3, 2.2, WINGD);
      s.disc(v(3.9, 33, 0), v(1, .5, 0), 1.6, 1, 6, LEAF);
      s.bone("foreL", "armL", v(5, 26, -.4));
      s.limb(v(5, 26.4, -.4), v(5.1, 19.4, .4), 1.35, HIDE);
      this.leaf(v(5.1, 19.4, .4), v(5, 26, -.4), 1.35, 9, kind + 14);
      s.box(4.3, 17.4, -.4, 5.9, 19.6, 1.3, HIDE);
      for (int j = 0; j < 4; j++) {
         double[] m = v(5.3, 15.4, -.3 + j * .5);
         s.limb(v(5.3, 17.7, -.2 + j * .45), m, .45, HIDE);
         s.limb(m, v(5.1, 13.4 + (kind > 0 ? -1.2 : 0), -.1 + j * .55), .38, HIDE);
         if (kind > 0) {
            // one joint too many
            s.limb(v(5.1, 12.3, -.1 + j * .55), v(4.7, 10.6, j * .6), .32, HIDED);
         }
      }
      this.sleeve("slvL", "foreL", v(5.2, 25.2, -.8), 3.4, new double[] {5, 5, 5.4}, 1);

      for (int q = -1; q <= 1; q += 2) {
         String k = q < 0 ? "R" : "L";
         s.bone("leg" + k, "root", v(q * 1.7, 19.6, 0));
         s.limb(v(q * 1.7, 20, 0), v(q * 1.9, 12.4, 3), 2.5, HIDE);
         s.limb(v(q * 1.7, 19.4, -.4), v(q * 1.9, 14, 2), 2.9, HIDE);
         this.leaf(v(q * 1.7, 20, 0), v(q * 1.9, 12.6, 3), 2.6, 7, kind * 3 + q + 20);
         s.bone("shin" + k, "leg" + k, v(q * 1.9, 12.6, 3));
         s.limb(v(q * 1.9, 13, 3), v(q * 2, 6.8, -2.6), 1.6, HIDE);
         s.shard(v(q * 1.9, 13, 3.2), v(q * 1.9, 14.8, 4.6), 1.1, LEAF);
         s.bone("foot" + k, "shin" + k, v(q * 2, 6.8, -2.6));
         s.limb(v(q * 2, 7.2, -2.7), v(q * 2, .9, .1), 1.15, HIDE);
         s.shard(v(q * 2, 7, -2.8), v(q * 2, 7.8, -4.8), .8, LEAF);
         for (int j = -1; j <= 1; j++) {
            s.limb(v(q * 2, .7, 0), v(q * 2 + j * 1.1, .5, 2.6), .6, HIDE);
            s.shard(v(q * 2 + j * 1.05, .6, 2.4), v(q * 2 + j * 1.35, .15, 4), .5, LEAF);
         }
         s.shard(v(q * 2, .8, 0), v(q * 2, .3, -1.8), .55, LEAF);
      }
   }

   /** The head, from the top of the neck at 0. */
   private void head(int kind) {
      double l = kind == 1 ? 1.24 : 1;
      s.box(-1.9, .6, -2.2, 1.9, 5.2, 1.4, HIDE);
      s.box(-1.5, 5, -1.8, 1.5, 6, 1, HIDE);
      if (kind < 2) {
         // a person's face, a little too smooth, set on like a mask
         s.bar(v(0, 5.7, 1.6), v(0, 3.7, 2.35), v(1, 0, 0), 3.5, .8, LID);
         s.bar(v(0, 3.9, 2), v(0, 3.2 - 2.9 * l, 1.8), v(1, 0, 0), 2.9, 1.1, LID);
         s.bar(v(0, 1.6 - (l - 1) * 6, 1.8), v(0, .1 - (l - 1) * 9, 2.1), v(1, 0, 0), 1.7, 1.1, LID);
         s.bar(v(0, 4, 2.3), v(0, 2.4 - (l - 1) * 2, 3), v(1, 0, 0), .5, .6, LID);
         s.bar(v(-.75, 1.35 - (l - 1) * 5, 2.4), v(.75, 1.35 - (l - 1) * 5, 2.4), v(0, 1, 0), .16, .34, LASH);
         for (int q = -1; q <= 1; q += 2) {
            this.lid(q * .95, 3.75, 2.35, 1.15, q, LID);
            s.bar(v(q * 1.5, 3.3, 1.8), v(q * .9, .6 - (l - 1) * 8, 1.7), v(0, 0, 1), 1, .9, LID);
            s.bar(v(q * 1.75, 5.4, 1.3), v(q * 1.6, .9, .9), v(0, 0, 1), .5, .5, LEAF);
         }
         s.bar(v(-1.7, 5.75, 1.5), v(1.7, 5.75, 1.5), v(0, 1, 0), .5, .5, LEAF);
      } else {
         // drawn forward to a muzzle; only the eyelids are a person's
         s.bar(v(0, 4, 1), v(0, 1.8, 5.6), v(1, 0, 0), 2.6, 2, HIDE);
         s.bar(v(0, 2.4, 4.4), v(0, 1, 6.9), v(1, 0, 0), 1.7, 1.4, HIDE);
         s.bar(v(0, 5, 1.2), v(0, 1.7, 6.8), v(1, 0, 0), .7, .7, LEAF);
         s.bar(v(0, 1.4, .8), v(0, -.2, 5.6), v(1, 0, 0), 1.9, .9, HIDE);
         s.bar(v(0, 1.6, 1.4), v(0, .4, 6), v(1, 0, 0), 2, .16, LASH);
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * .8, 4.8, 2.1), v(q * 1.9, 4.4, .7), v(0, 1, 0), .6, .9, HIDE);
            s.bar(v(q * 1, 3.9, 2.4), v(q * 1.75, 3.7, 1.2), v(0, 1, 0), 1, .5, LID);
            s.bar(v(q * 1.05, 3.45, 2.6), v(q * 1.85, 3.25, 1.3), v(0, 1, 0), .18, .4, LASH);
            s.box(q * .5 - .16, 1.5, 6.4, q * .5 + .16, 1.8, 6.9, LASH);
            s.shard(v(q * 1.6, 1.6, 0), v(q * 2.7, .3, -2.4), .8, LEAF);
         }
      }
      for (int q = -1; q <= 1; q += 2) {
         // horns that go out and up like two hands: something is meant to lie on them
         double[] a = v(q * 1.5, 4.6, -.6), b = v(q * 4.6, 4.2, -.4), c = v(q * 7, 5.4, .1), d = v(q * 7.5, 8.2, .4);
         s.limb(a, Sculpt.mix(a, b, 1.05), 1.1, HIDE);
         s.limb(b, Sculpt.mix(b, c, 1.05), .85, HIDE);
         s.shard(c, d, .75, LEAF);
         s.ring(Sculpt.mix(a, b, .7), v(1, 0, 0), .7, .25, .5, 6, LEAF, 0);
         s.shard(v(q * 1.4, 4.4, -1.6), v(q * 3, 4.6, -5), .8, HIDE);
      }
   }

   // ---------------------------------------------------------------- the Pretender

   /** Ribs of the gown: sixteen, on eight bones of two pieces. */
   public static final int GORES = 8;

   private void pretender() {
      double[] prof = {4, 9.6, 17.6, 24, 28.4}, high = {36, 31, 22, 10, .6};
      s.bone("hips", "root", v(0, 34, 0));
      s.disc(v(0, 35.6, 0), v(0, 1, 0), 4.4, 2.4, 8, HIDED);
      Floor17Statues.band(s, 0, 36.8, 0, 3.7, 3.3, 1.8, .7, 10, LEAF);
      for (int g = 0; g < GORES; g++) {
         double mid = PI * 2 * (g + .5) / GORES;
         String top = "g" + g, low = "h" + g;
         for (int part = 0; part < 2; part++) {
            double r = part == 0 ? 4 : 17.6, y = part == 0 ? 35 : 22;
            s.bone(part == 0 ? top : low, part == 0 ? "hips" : top, v(Math.sin(mid) * r, y, Math.cos(mid) * r));
            int from = part == 0 ? 0 : 2;
            for (int i = 0; i < 2; i++) {
               double a = mid + (i - .5) * PI / GORES;
               double[] t = v(Math.cos(a), 0, -Math.sin(a));
               for (int j = from; j < from + 2; j++) {
                  double[] p = v(Math.sin(a) * prof[j], high[j], Math.cos(a) * prof[j]), n = v(Math.sin(a) * prof[j + 1], high[j + 1], Math.cos(a) * prof[j + 1]);
                  double w = (prof[j] + prof[j + 1]) / 2 * PI / GORES;
                  // skin between the ribs, in two tones, so the bell has folds
                  s.bar(p, Sculpt.mix(p, n, 1.04), t, w * (j == 0 ? 1.12 : j == 1 ? 1.28 : 1.46), .5 + (i + g % 2 * 2) * .05, i == 0 ? WING : WINGD);
                  double[] po = v(p[0] * 1.03, p[1], p[2] * 1.03), no = v(n[0] * 1.02, n[1], n[2] * 1.02);
                  s.limb(po, Sculpt.mix(po, no, 1.03), 1.2 - j * .16, HIDE);
                  if (j > 0) {
                     double m = .8;
                     double[] c = Sculpt.mix(po, no, .5);
                     s.bar(v(c[0] * 1.02 - t[0] * w * .3, c[1] + 1, c[2] * 1.02 - t[2] * w * .3), v(c[0] * 1.03 + t[0] * w * .1, c[1] - 1, c[2] * 1.03 + t[2] * w * .1), t, m, .3, LEAF);
                  }
               }
               if (part == 1) {
                  double[] f = v(Math.sin(a) * 28.6, .9, Math.cos(a) * 28.6);
                  s.bar(v(f[0] - t[0] * 7.8, f[1], f[2] - t[2] * 7.8), v(f[0] + t[0] * 7.8, f[1], f[2] + t[2] * 7.8), v(0, 1, 0), 1.5, .9, LEAF);
                  for (int j = -2; j <= 2; j++) {
                     s.shard(v(f[0] + t[0] * j * 2.2, 1.2, f[2] + t[2] * j * 2.2), v(f[0] * 1.05 + t[0] * j * 2.3, .1, f[2] * 1.05 + t[2] * j * 2.3), .8, SCALE);
                  }
               }
            }
         }
      }
      // what the gown hides, seen only when it lies flat: two thin legs, and the floor shows between them
      s.bone("legs", "root", v(0, 34, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 2, 35, 0), v(q * 2.6, 18, 3), 2.6, HIDED);
         s.limb(v(q * 2.6, 18.6, 3), v(q * 2.4, 6, -2.4), 1.8, HIDED);
         s.limb(v(q * 2.4, 6.4, -2.4), v(q * 2.6, .8, 1), 1.4, HIDED);
         s.shard(v(q * 2.6, .8, .6), v(q * 3, .3, 4.4), 1.4, LEAF);
      }
      s.bone("body", "root", v(0, 36, 0));
      s.bar(v(0, 35.4, 0), v(0, 44, .4), v(1, 0, 0), 4.6, 4, HIDE);
      s.bar(v(0, 42, .4), v(0, 50, -.2), v(1, 0, 0), 6.6, 4.6, HIDE);
      s.bar(v(-4.2, 49.4, -.4), v(4.2, 49.4, -.4), v(0, 1, 0), 2.2, 3.6, HIDE);
      for (int i = 0; i < 6; i++) {
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(0, 38 + i * 1.8, 2.7 - .08 * i), v(q * (2 + i * .24), 39.2 + i * 1.8, 1.7), v(0, 1, 0), .55, .5, (i & 1) == 0 ? LEAF : HIDED);
         }
      }
      this.leaf(v(0, 50, 0), v(0, 37, 0), 5.2, 20, 44);
      for (int i = 0; i < 9; i++) {
         // a collar that stands up behind
         double a = PI * (.62 + .76 * i / 8), c = Math.sin(a), n = Math.cos(a);
         s.bar(v(c * 3, 49.4, n * 2.6), v(c * 5.4, 54.6 - Math.abs(i - 4) * .7, n * 5), v(n, 0, -c), 2, .4, (i & 1) == 0 ? WING : WINGD);
         s.shard(v(c * 5.2, 54 - Math.abs(i - 4) * .7, n * 4.8), v(c * 6.2, 56.8 - Math.abs(i - 4) * .7, n * 5.8), .6, LEAF);
      }
      double[][] neck = {v(0, 49.6, -.2), v(0, 54.6, -1.8), v(0, 59.6, -1.6), v(0, 64.2, .4)};
      for (int i = 0; i < 3; i++) {
         s.bone("n" + (i + 1), i == 0 ? "body" : "n" + i, neck[i]);
         s.limb(neck[i], Sculpt.mix(neck[i], neck[i + 1], 1.12), 2.5 - i * .36, HIDE);
         for (int j = 0; j < 3; j++) {
            double[] c = Sculpt.mix(neck[i], neck[i + 1], .2 + j * .3);
            s.shard(v(c[0], c[1], c[2] - .8), v(c[0], c[1] - .3, c[2] - 2.6), .7, LEAF);
            s.bar(v(-.9 + .1 * i, c[1] - .5, c[2] + 1.15 - i * .16), v(.9 - .1 * i, c[1] - .5, c[2] + 1.15 - i * .16), v(0, 1, 0), .4, .4, HIDED);
         }
      }
      s.bone("head", "n3", v(0, 64.2, .4));
      s.box(-1.9, 63.6, -1.6, 1.9, 67, 2.4, HIDE);
      s.bar(v(0, 66, 1), v(0, 64, 6.2), v(1, 0, 0), 2.8, 2.1, HIDE);
      s.bar(v(0, 64.6, 5), v(0, 63.2, 8), v(1, 0, 0), 1.9, 1.5, HIDE);
      s.bar(v(0, 67, .6), v(0, 63.9, 7.8), v(1, 0, 0), .8, .8, LEAF);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * .9, 66.8, 2.8), v(q * 2.1, 66.2, .9), v(0, 1, 0), .8, 1, HIDE);
         s.bar(v(q * 1.2, 65.8, 3), v(q * 1.95, 65.5, 1.6), v(0, 1, 0), .9, .4, PUPIL);
         s.bar(v(q * 1.3, 65.85, 3), v(q * 1.75, 65.75, 2.3), v(0, 1, 0), .3, .5, GLINT);
         s.shard(v(q * 1.7, 65, -.6), v(q * 4.4, 64, -4.6), 1.1, HIDE);
         s.box(q * .55 - .2, 63.8, 7.4, q * .55 + .2, 64.1, 7.9, LASH);
      }
      s.bone("jaw", "head", v(0, 64, .6));
      s.bar(v(0, 63.8, .6), v(0, 62.2, 6.8), v(1, 0, 0), 2, .9, HIDE);
      for (int q = -1; q <= 1; q += 2) {
         for (int j = 0; j < 3; j++) {
            s.shard(v(q * .8, 62.8 - .28 * j + .5, 3.8 + j), v(q * .8, 63.7 - .28 * j + .3, 3.9 + j), .3, LID);
         }
      }
      this.fan("head", 0, 66.4, -.6, 9, 1.6, 19, .8, false);
      // threaded on the crest like a ring on a finger
      s.bone("crown", "head", v(0, 72, -2));
      Floor16Crown.draw(s, v(0, 70.6, -2), Floor16Crown.RADIUS, KINDS[3], false);
      for (int q = -1; q <= 1; q += 2) {
         String k = q < 0 ? "R" : "L";
         s.bone("arm" + k, "body", v(q * 4.4, 49, -.2));
         s.limb(v(q * 4.4, 49.4, -.2), v(q * 6.2, 40, .2), 1.6, HIDE);
         s.bar(v(q * 4.4, 50.2, -.2), v(q * 5.6, 43.4, 0), v(0, 0, 1), 3.4, 2.3, WINGD);
         s.shard(v(q * 5, 50.2, -.4), v(q * 7.2, 52.6, -1.4), 1.6, LEAF);
         s.bone("fore" + k, "arm" + k, v(q * 6.2, 40, .2));
         s.limb(v(q * 6.2, 40.4, .2), v(q * 6.4, 30.4, .6), 1.25, HIDE);
         this.leaf(v(q * 6.4, 30.4, .6), v(q * 6.2, 40, .2), 1.25, 8, 50 + q);
         this.sleeve("slv" + k, "fore" + k, v(q * 6.5, 39, 0), 4.2, new double[] {6, 6, 6.4}, q);
         s.bone("hand" + k, "fore" + k, v(q * 6.4, 30.2, .6));
         s.box(q * 6.4 - .75, 28, -.3, q * 6.4 + .75, 30.6, 1.5, HIDE);
         for (int j = 0; j < 4; j++) {
            double[] m = v(q * 6.4, 25.8, -.3 + j * .6);
            s.limb(v(q * 6.4, 28.2, -.1 + j * .5), m, .5, HIDE);
            s.shard(m, v(q * 6.2, 22.6, -.2 + j * .7), .5, LEAF);
         }
         s.limb(v(q * 5.8, 29.6, 1.4), v(q * 5.5, 27.6, 2.4), .5, HIDE);
      }
      this.glint("glint", "body", 0, 45, 14, 6);
   }

   // ---------------------------------------------------------------- the Ninth

   private void ninth() {
      s.bone("body", "root", v(0, 8, 0));
      // the front of him rises from the floor like a wave
      s.bar(v(0, 5, -8), v(0, 12, -2), v(1, 0, 0), 14, 7, SCALE);
      s.bar(v(0, 6, -4), v(0, 24, 1), v(1, 0, 0), 14, 9.6, HIDE);
      s.bar(v(0, 3.4, -10), v(0, 4, 3), v(1, 0, 0), 19, 6.4, SCALE);
      this.mail(1, 14, 7.6, 5.4, 5, 2, 22);
      s.bone("belly", "body", v(0, 23, 0));
      s.bar(v(0, 21, .6), v(0, 42, -.2), v(1, 0, 0), 11, 8.4, HIDE);
      this.mail(12.6, 41, 6.6, 4.9, 8, 1.6, 23);
      s.bone("chest", "belly", v(0, 41, 0));
      s.bar(v(0, 40, -.2), v(0, 57, -.6), v(1, 0, 0), 10.4, 7.6, HIDE);
      s.bar(v(-6.4, 56, -.8), v(6.4, 56, -.8), v(0, 1, 0), 3, 5.4, HIDE);
      this.mail(41, 54, 5.6, 4.4, 4, 0, 24);
      for (int i = 0; i < 9; i++) {
         // a king's collar, and no king in it
         double a = PI * 2 * (i + .5) / 9, c = Math.sin(a), n = Math.cos(a);
         s.bar(v(c * 3.4, 57, -.7 + n * 3), v(c * 7.2, 54.6 + (n < 0 ? 3 : 0), -.8 + n * 5.4), v(n, 0, -c), 4.4, .9, SCALE);
         s.shard(v(c * 6.8, 54.8 + (n < 0 ? 3 : 0), -.8 + n * 5.1), v(c * 8.8, 53 + (n < 0 ? 4 : 0), -.8 + n * 6.6), 1.2, LEAF);
      }
      s.bone("neck", "chest", v(0, 57, -.6));
      s.limb(v(0, 56, -.6), v(0, 65, -1.4), 3.8, HIDE);
      s.bone("neck2", "neck", v(0, 64.4, -1.4));
      s.limb(v(0, 64, -1.4), v(0, 73, 0), 3.1, HIDE);
      for (int i = 0; i < 6; i++) {
         s.bone(i < 3 ? "neck" : "neck2", "", null);
         double y = 58.4 + i * 2.5;
         s.ring(v(0, y, -.9 - .1 * i), v(0, 1, .1), 2.3 - i * .13, .5, .8, 8, (i & 1) == 0 ? SCALE : LEAF, 0);
      }
      s.bone("head", "neck2", v(0, 72.4, 0));
      s.box(-3, 72, -3, 3, 81, 2, HIDE);
      s.box(-2.4, 80.6, -2.4, 2.4, 82.2, 1.2, HIDE);
      // a smooth plate of gold with two closed lids, and nothing else
      s.bar(v(0, 81.6, 1.8), v(0, 78, 3.1), v(1, 0, 0), 5.6, 1, LEAF);
      s.bar(v(0, 78.4, 2.9), v(0, 74, 2.9), v(1, 0, 0), 5.2, 1.3, LEAF);
      s.bar(v(0, 74.4, 2.9), v(0, 70.8, 2.2), v(1, 0, 0), 3.7, 1.2, LEAF);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 2.7, 81, 1.4), v(q * 2.2, 72, 1.5), v(0, 0, 1), 2.3, 1, LEAF);
         s.bar(v(q * .6, 77.3, 3.6), v(q * 2.3, 77.1, 3.3), v(0, 1, 0), 1.2, .5, SCALE);
         s.bar(v(q * .55, 76.7, 3.8), v(q * 2.35, 76.45, 3.5), v(0, 1, 0), .24, .44, LASH);
         s.shard(v(q * 2.8, 78, -1), v(q * 8, 81, -5), 1.6, HIDE);
         s.shard(v(q * 2.8, 74.6, -1), v(q * 7, 73.6, -5), 1.3, HIDE);
      }
      this.fan("head", 0, 79.6, -1.4, 7, 2, 24, 1.1, true);
      for (int q = -1; q <= 1; q += 2) {
         String k = q < 0 ? "R" : "L";
         s.bone("arm" + k, "chest", v(q * 6.6, 55.4, -.8));
         s.limb(v(q * 6.4, 56, -.8), v(q * 9.4, 41, -1), 2.6, HIDE);
         for (int j = 0; j < 7; j++) {
            double[] a = Sculpt.mix(v(q * 6.4, 56, -.8), v(q * 9.4, 41, -1), j / 7.0);
            s.bar(v(a[0] + q * .7, a[1] + .6, a[2]), v(a[0] + q * 1.5, a[1] - 2.2, a[2]), v(0, 0, 1), 3.2, .5, (j & 1) == 0 ? SCALE : LEAF);
         }
         s.bone("fore" + k, "arm" + k, v(q * 9.4, 41, -1));
         s.limb(v(q * 9.4, 41.6, -1), v(q * 9.6, 27, 0), 1.9, HIDE);
         this.leaf(v(q * 9.4, 41.6, -1), v(q * 9.6, 28, 0), 1.9, 12, 60 + q);
         this.sleeve("slv" + k, "fore" + k, v(q * 9.8, 40, -1.4), 5, new double[] {7, 7, 7.4}, q);
         // where the scales end, a person begins
         s.ring(v(q * 9.6, 27.6, 0), v(0, 1, 0), 1.3, .5, 1, 8, LEAF, 0);
         s.bone("hand" + k, "fore" + k, v(q * 9.6, 27, 0));
         s.limb(v(q * 9.6, 27.6, 0), v(q * 9.6, 25, .1), 1.5, PERSON);
         s.box(q * 9.6 - .7, 21.8, -1.3, q * 9.6 + .7, 25.6, 1.5, PERSON);
         s.bone("fin" + k, "hand" + k, v(q * 9.6, 22, 0));
         for (int j = 0; j < 4; j++) {
            double z = 1.15 - j * .75, len = j == 1 ? 1.12 : j == 3 ? .8 : 1;
            double[] a = v(q * 9.6, 22.1, z), b = v(q * 9.55, 22 - 2 * len, z * 1.1), c = v(q * 9.4, 22 - 3.9 * len, z * 1.14);
            s.limb(a, Sculpt.mix(a, b, 1.05), .68, PERSON);
            s.limb(b, c, .58, PERSON);
            s.box(c[0] + q * .2 - .1, c[1], c[2] - .2, c[0] + q * .2 + .16, c[1] + .5, c[2] + .2, NAIL);
            if (j == 2 && q > 0) {
               s.ring(v(9.58, 21.2, z), v(0, 1, 0), .48, .2, .34, 6, LEAF, 0);
            }
         }
         s.limb(v(q * 9.3, 24.4, 1.5), v(q * 9, 22.6, 2.6), .7, PERSON);
         s.limb(v(q * 9, 22.7, 2.6), v(q * 8.9, 21.1, 2.9), .6, PERSON);
      }
      // held by its rim, only while he throws it
      s.bone("wreath", "handR", v(-9.6, 20, 0));
      this.wreath(-9.6, 11.4, 0, true);
      this.glint("glint", "handR", -9.6, 22, 2, 6.5);
      // his train: a robe of coins without an end. Each piece lies at the root and is put in its place by the art
      for (int i = 0; i < TRAIN; i++) {
         double t = i / (TRAIN - 1.0), w = 21 * (1 - .62 * t * t), h = 11 - 6.4 * t, l = PITCH * 16;
         s.bone("t" + i, "root", v(0, 0, 0));
         s.bar(v(0, h * .42, l * .56), v(0, h * .4, -l * .56), v(1, 0, 0), w * .72, h * .8, HIDED);
         for (int j = 0; j < 7; j++) {
            // three rows of scales, each over the next one's edge
            double a = PI * (j + .5) / 7, x = Math.cos(a) * w * .5, y = Math.sin(a) * h;
            for (int r = 0; r < 2; r++) {
               double z0 = l * (.5 - r * .5), k = Sculpt.hash(i * 7 + j, r, 91);
               s.bar(v(x * .98, y + .1, z0 + 1), v(x * 1.05, y + .7 + k * .5, z0 - l * .56), v(-Math.sin(a), Math.cos(a) * h / w * 2, 0), w * .235, .7 + k * .2, k < .3 ? LEAF : k < .9 ? SCALE : HIDE);
            }
         }
         for (int q = -1; q <= 1; q += 2) {
            // useless sleeves along both sides
            double o = q * w * .5;
            s.bar(v(o * .96, h * .5, 2), v(o * 1.24, .6, -3), v(0, 0, 1), 5 - t * 2, .5, WING);
            s.bar(v(o * .96, h * .46, -3), v(o * 1.2, .5, -8), v(0, 0, 1), 4 - t * 1.6, .5, WINGD);
            s.limb(v(o * .94, h * .54, 3), v(o * 1.27, .9, -2.6), .7, HIDE);
            s.shard(v(o * 1.24, .9, -2.4), v(o * 1.42, .3, -5), .7, LEAF);
         }
         if (i % 2 == 0) {
            s.shard(v(0, h * .9, 1), v(0, h * 1.3 + 2 * (1 - t), -7), 1.5, LEAF);
         }
      }
      s.shard(v(0, 2.4, -PITCH * 8), v(0, .8, -PITCH * 8 - 22), 5, SCALE);
   }

   /** Scales like coins down the front and the sides of a body. */
   private void mail(double y0, double y1, double rx, double rz, int rows, double cz, int seed) {
      for (int r = 0; r < rows; r++) {
         double y = y1 - (y1 - y0) * r / rows, h = (y1 - y0) / rows;
         for (int j = 0; j < 12; j++) {
            double a = PI * 2 * (j + (r & 1) * .5) / 12, c = Math.sin(a), n = Math.cos(a), k = Sculpt.hash(j, r, seed);
            s.bar(v(c * rx, y + .4, cz * (1 - (double)r / rows) - .5 + n * rz), v(c * (rx + .8), y - h * 1.06, cz * (1 - (double)(r + 1) / rows) - .5 + n * (rz + .8)), v(n * rx, 0, -c * rz), rx * .56, .6 + k * .3, k < .3 ? LEAF : k < .88 ? SCALE : HIDE);
         }
      }
   }

   // ---------------------------------------------------------------- things

   /** Rolls on its band: "way" is turned to where it goes, "crown" spins in it. */
   private void crown(int pair) {
      s.bone("way", "root", v(0, 4.5, 0));
      s.bone("crown", "way", v(0, 4.5, 0));
      Floor16Crown.draw(s, v(0, pair == 3 ? 2.4 : pair == 2 ? 1.1 : 0, 0), Floor16Crown.RADIUS, KINDS[pair], false);
   }

   /** Strips and pieces of a mourning cloth. */
   public static final int STRIPS = 12, PIECES = 9;
   /** The figure under it, by pair, in blocks. */
   public static final double[] FIGURE = {8, 13, 18, 23}, HOOP = {.06 * 31, .06 * 62, .06 * 92, .06 * 122};

   /** Half the width of the veiled outline, a share of the figure's height, {@code k} from its top to its foot. */
   public static double outline(double k) {
      double[] at = {.035, .088, .125, .19, .212, .228, .243, .257, .271, .285};
      double x = Math.clamp(k, 0, 1) * (at.length - 1);
      int i = Math.min(at.length - 2, (int)x);
      return at[i] + (at[i + 1] - at[i]) * (x - i);
   }

   /** Grey crepe. Drawn where it ends up, over the figure whose foot is at 0; the art hangs each piece on its hoop first. */
   private void cloth(int pair) {
      double h = FIGURE[pair];
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < STRIPS; i++) {
         double a = PI * 2 * i / STRIPS, b = PI * 2 * (i + .5) / STRIPS;
         for (int j = 0; j < PIECES; j++) {
            double k0 = (double)j / PIECES, k1 = (j + 1.0) / PIECES, r0 = outline(k0) * h, r1 = outline(k1) * h, top = h * 1.05, y0 = top * (1 - k0), y1 = top * (1 - k1) + (j == PIECES - 1 ? .1 : 0);
            s.bone("c" + i + "_" + j, "root", v(Math.sin(a) * r0, y0, Math.cos(a) * r0));
            for (int f = 0; f < 2; f++) {
               double c = f == 0 ? a : b, o = f == 0 ? 1 : .88, w = PI * 2 * r1 / STRIPS;
               double[] p = v(Math.sin(c) * r0 * o, y0 + h * .012, Math.cos(c) * r0 * o), q = v(Math.sin(c) * r1 * o, y1 - h * .012 - (j == PIECES - 1 ? 0 : 0), Math.cos(c) * r1 * o);
               s.bar(p, q, v(Math.cos(c), 0, -Math.sin(c)), w * (f == 0 ? .62 : .72), h * .008, f == 0 ? Floor17Fittings.CREPE : Floor17Fittings.CREPED);
            }
            if (j == PIECES - 1) {
               s.bar(v(Math.sin(a) * r1 * .99, .12, Math.cos(a) * r1 * .99), v(Math.sin(a + PI * 2 / STRIPS) * r1 * .99, .12, Math.cos(a + PI * 2 / STRIPS) * r1 * .99), v(0, 1, 0), h * .014, h * .012, Floor17Fittings.CREPED);
            }
         }
      }
   }

   /** The hook at 0 with the last crown under it, and a chain that has no end. */
   private void chain() {
      s.bone("all", "root", null);
      s.blocksAt(0, 0, 0, 0);
      s.bone("links", "all", null);
      for (int i = 0; i < LINKS; i++) {
         double y = .3 + i * .56;
         for (int q = -1; q <= 1; q += 2) {
            s.box((i & 1) == 0 ? q * .15 - .05 : -.05, y, (i & 1) == 0 ? -.05 : q * .15 - .05, (i & 1) == 0 ? q * .15 + .05 : .05, y + .66, (i & 1) == 0 ? .05 : q * .15 + .05, i < 60 ? Sculpt.OLDBRASS : Sculpt.IRON);
         }
         if (i < 60) {
            s.box((i & 1) == 0 ? -.19 : -.05, y, (i & 1) == 0 ? -.05 : -.19, (i & 1) == 0 ? .19 : .05, y + .1, (i & 1) == 0 ? .05 : .19, Sculpt.BRASS);
         }
      }
      s.bone("hang", "all", v(0, .3, 0));
      s.limb(v(0, .4, 0), v(0, 0, 0), .16, Sculpt.BRASS);
      for (int i = 0; i < 6; i++) {
         double a = PI * (.5 + i * .24), b = a + PI * .25;
         s.limb(v(Math.cos(a) * .2, -.2 + Math.sin(a) * .2, 0), v(Math.cos(b) * .2, -.2 + Math.sin(b) * .2, 0), .1, Sculpt.BRASS);
      }
      s.ring(v(0, -.42, 0), v(1, 0, 0), .13, .06, .06, 8, Sculpt.GOLD, 0);
      for (int i = 0; i < 4; i++) {
         double a = PI / 2 * i + PI / 8;
         s.limb(v(0, -.52, 0), v(Math.sin(a) * .46, -HANG + .18, Math.cos(a) * .46), .035, Sculpt.GOLD);
      }
      s.at(0, -HANG, 0, 0, 1);
      Floor16Crown.draw(s, v(0, 0, 0), Floor16Crown.RADIUS, Floor16Crown.PLAIN, false);
   }

   /** A brass iris in the last plinth's top, and the dark under it. */
   private void lid() {
      s.bone("dark", "root", null);
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, .02, 0), v(0, 1, 0), 1.02, .02, 8, ABYSS);
      s.bone("rim", "root", null);
      s.ring(v(0, .05, 0), v(0, 1, 0), 1.1, .14, .1, 16, Sculpt.OLDBRASS, 0);
      s.ring(v(0, .07, 0), v(0, 1, 0), 1.02, .05, .1, 16, Sculpt.GOLD, 0);
      for (int i = 0; i < 8; i++) {
         double a = PI * 2 * i / 8;
         double[] e = v(Math.sin(a) * 1.02, .05, Math.cos(a) * 1.02), t = v(Math.cos(a), 0, -Math.sin(a));
         s.bone("leaf" + i, "root", e);
         double y = .05 + i * .003;
         s.bar(v(e[0], y, e[2]), v(e[0] * .02, y, e[2] * .02), t, .5, .02, Sculpt.BRASS);
         s.bar(v(e[0], y + .004, e[2]), v(e[0] * .4, y + .004, e[2] * .4), t, .74, .02, Sculpt.OLDBRASS);
         s.bar(v(e[0] + t[0] * .12, y + .02, e[2] + t[2] * .12), v(e[0] * .1, y + .02, e[2] * .1), t, .04, .02, Sculpt.GOLD);
      }
   }

   /** Dust in the light over the last plinth: seven clouds that sink. */
   private void beam() {
      for (int c = 0; c < 7; c++) {
         s.bone("dust" + c, "root", null);
         s.blocksAt(0, 0, 0, 0);
         for (int i = 0; i < 14; i++) {
            double a = Sculpt.hash(i, c, 95) * PI * 2, r = 2.6 * Math.sqrt(Sculpt.hash(i, c, 96)), y = Sculpt.hash(i, c, 97) * 6, w = .018 + .028 * Sculpt.hash(i, c, 98);
            s.bar(v(Math.cos(a) * r, y, Math.sin(a) * r), v(Math.cos(a) * r + .02, y + w * 1.4, Math.sin(a) * r), v(1, 0, 0), w, w, Floor17Fittings.DUSK);
         }
      }
   }

   /** The crown he made himself, of his own scales: a ring of coins with twelve points that cut. Upright in his hand, flat in the air. */
   private void wreath(double x, double y, double z, boolean upright) {
      double[] axis = upright ? v(1, 0, 0) : v(0, 1, 0);
      s.ring(v(x, y, z), axis, 8.2, .9, 2, 14, HIDED, 0);
      for (int i = 0; i < 12; i++) {
         double a = PI * 2 * i / 12, b = a + PI / 7;
         double[] in = this.round(x, y, z, a, 7.7, 0, upright), out = this.round(x, y, z, b, 9.6, .5, upright), tip = this.round(x, y, z, b + .16, i % 3 == 0 ? 14.4 : 12.2, i % 3 == 0 ? 2.6 : 1.4, upright);
         // coins, each over the next one's edge, and every one drawn out to a point
         s.bar(in, out, axis, 1, 4.2, i % 3 == 0 ? LEAF : SCALE);
         s.shard(out, tip, i % 3 == 0 ? 2 : 1.5, i % 3 == 0 ? LEAF : SCALE);
      }
      s.ring(v(x, y, z), axis, 7.3, .4, 2.6, 14, LEAF, 0);
   }

   private double[] round(double x, double y, double z, double a, double r, double up, boolean upright) {
      return upright ? v(x + up, y + Math.cos(a) * r, z + Math.sin(a) * r) : v(x + Math.sin(a) * r, y + up, z + Math.cos(a) * r);
   }

   /** One quill of a Pretender's fan, its point to +z, its middle at 0. */
   private void quill() {
      s.bone("quill", "root", null);
      s.limb(v(0, 0, -11), v(0, 0, 6), .9, HIDE);
      s.shard(v(0, 0, 4), v(0, 0, 14), 1.5, LEAF);
      for (int q = -1; q <= 1; q += 2) {
         for (int j = 0; j < 4; j++) {
            s.bar(v(q * .3, 0, -9 + j * 3), v(q * 2.8, .3, -12.5 + j * 3), v(0, 0, 1), 2.4, .3, (j & 1) == 0 ? WING : WINGD);
         }
      }
   }

   private void candle() {
      s.bone("flame", "root", v(0, 0, 0));
      s.blocksAt(0, 0, 0, 0);
      s.shard(v(0, 0, 0), v(0, .34, 0), .1, Floor17Fittings.FLAME);
      s.shard(v(0, -.02, 0), v(.01, .18, 0), .14, Floor17Fittings.FLAMEB);
   }
}
