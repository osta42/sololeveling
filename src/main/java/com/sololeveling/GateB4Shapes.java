package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in Thornkeep besides its people: the great briars with their roses, thickets, the hedge, tables, candles. */
final class GateB4Shapes extends GateB4Bodies {
   static final List<String> NAMES = List.of("briar0", "briar1", "briar2", "briar3", "briar4", "briar5", "briar6", "briar7", "briar8", "briar9", "thicket", "hedge", "board", "sitter", "stand", "taper", "wheel", "crown", "dish", "trencherman", "pricket", "rambler", "marshal", "seneschal");
   private static final Mat COALS = mat(Sculpt.GLOW, 1.2, 0, 0xe05a20), GILTC = mat(Sculpt.CLOTH, .3, .1, 0xf2d060, 0xe8c24c);

   private GateB4Shapes(SculptProps to) {
      super(to);
   }

   static void carve(String name, SculptProps s) {
      GateB4Shapes b = new GateB4Shapes(s);
      switch (name) {
         case "thicket" -> b.thicket();
         case "hedge" -> b.hedge();
         case "board" -> b.board();
         case "sitter" -> b.sitter();
         case "stand" -> b.stand();
         case "taper" -> b.tallow();
         case "wheel" -> b.wheel();
         case "crown" -> b.crown();
         case "dish" -> b.dish();
         case "trencherman" -> {
            b.trencherman(true);
            b.stool();
         }
         case "pricket" -> b.pricket();
         case "rambler" -> b.rambler();
         case "marshal" -> b.marshal();
         case "seneschal" -> b.seneschal();
         default -> b.briar(name.charAt(name.length() - 1) - '0');
      }
   }

   private void rose(String bone, String on, double[] p, double r, int seed) {
      this.rose(bone, on, p, v(0, 1, 0), r, seed);
   }

   /** An open rose that looks along d. */
   private void rose(String bone, String on, double[] p, double[] d, double r, int seed) {
      double l = Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]), dx = d[0] / l, dy = d[1] / l, dz = d[2] / l;
      // two ways across it: e, and f = d x e
      double h = Math.sqrt(dx * dx + dz * dz), ex = h < .01 ? 1 : -dz / h, ez = h < .01 ? 0 : dx / h, fx = dy * ez, fy = dz * ex - dx * ez, fz = -dy * ex;
      this.bone(bone, on, p);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5 + seed, c = Math.cos(a), s = Math.sin(a);
         this.bar(p, v(p[0] + (c * ex + s * fx + .45 * dx) * r, p[1] + (s * fy + .45 * dy) * r, p[2] + (c * ez + s * fz + .45 * dz) * r), v(c * fx - s * ex, c * fy, c * fz - s * ez), r * 1.05, r * .16, (i + seed) % 3 == 0 ? PETALR : PETALM);
      }
      double x = p[0] + dx * r * .3, y = p[1] + dy * r * .3, z = p[2] + dz * r * .3;
      this.box(x - r * .2, y - r * .2, z - r * .2, x + r * .2, y + r * .2, z + r * .2, GILTC);
   }

   /** One of the ten great briars, where it grows (its shape's middle is the place's). Bones r0 to r7 are its roses. */
   private void briar(int which) {
      double[][] path = GateB4Place.BRIARS[which];
      double[][] q = GateB4Place.line(path);
      this.blocksAt(0, 0, 0, 0);
      this.bone("cane", "root", v(0, 0, 0));
      for (int i = 0; i + 1 < q.length; i++) {
         double k = GateB4Place.thick(path, i, q.length);
         double[] b = Sculpt.mix(q[i], q[i + 1], 1.06);
         this.limb(q[i], b, k, i % 3 == 0 ? CANED : CANE);
         // a ridge along it, so that it is no beam
         double g0 = hash(i, which, 40) * 6.28;
         this.limb(v(q[i][0] + Math.cos(g0) * k * .3, q[i][1] + k * .3, q[i][2] + Math.sin(g0) * k * .3), v(b[0] + Math.cos(g0) * k * .3, b[1] + k * .3, b[2] + Math.sin(g0) * k * .3), k * .62, i % 3 == 1 ? CANED : CANE);
         for (int n = 0; n < 2; n++) {
            double g = hash(i, which, n) * 6.28;
            double[] m = q[i];
            this.taper(m, v(m[0] + Math.cos(g) * k * 1.05, m[1] + k * (n == 0 ? .8 : .2), m[2] + Math.sin(g) * k * 1.05), k * .26, k * .07, 2, THORNM);
         }
         for (int n = 0; n < 4; n++) {
            double g = hash(i, which, n + 5) * 6.28, l = k * .75 + 1.0 * hash(i, which, n + 11);
            double[] m = q[i];
            this.bar(m, v(m[0] + Math.cos(g) * l, m[1] + .55 * l, m[2] + Math.sin(g) * l), v(-Math.sin(g), .3, Math.cos(g)), .9, .12, LEAFB[n % 3]);
         }
      }
      for (int i = 0; i < 8; i++) {
         int at = 2 + (int)((q.length - 3) * (i + .5) / 8);
         // they look out to the side and a little down, five to the south, whence one comes, and three to the north
         double k = GateB4Place.thick(path, at, q.length), dx = 1.2 * hash(i, which, 77) - .6, dz = i % 3 == 1 ? -1 : 1, far = k * .66 / Math.sqrt(1 + dx * dx);
         this.rose("r" + i, "root", v(q[at][0] + dx * far, q[at][1] - k * .06, q[at][2] + dz * far), v(dx, -.22, dz), .8 + k * .42, i);
      }
   }

   /** What grows where one stands too long: bones c0 to c6, and roses for the end. */
   private void thicket() {
      this.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7 + .4, c = Math.cos(a), s = Math.sin(a), h = 1.5 + 1.1 * hash(i, 1, 21);
         this.bone("c" + i, "root", v(c * 1.5, 0, s * 1.5));
         this.cane(.26, i, v(c * 1.6, -.1, s * 1.6), v(c * 1.5 - s * .4, h * .6, s * 1.5 + c * .4), v(c * .7 - s * .9, h, s * .7 + c * .9), v(-c * .5 - s * .6, h * .8, -s * .5 + c * .6), v(-c * 1.2, h * .3, -s * 1.2));
         this.bar(v(c * 1.4, h * .5, s * 1.4), v(c * 2.0, h * .7, s * 2.0), v(-s, 0, c), .7, .08, LEAFB[i % 3]);
      }
      this.bone("coals", "root", v(0, 0, 0));
      for (int i = 0; i < 8; i++) {
         double a = i * 2.4, r = .3 + .17 * i;
         this.box(Math.cos(a) * r - .15, .02, Math.sin(a) * r - .15, Math.cos(a) * r + .15, .14, Math.sin(a) * r + .15, COALS);
      }
      this.rose("r0", "root", v(.2, 1.7, .3), .55, 1);
      this.rose("r1", "root", v(-.9, 1.3, -.6), .45, 2);
      this.rose("r2", "root", v(.9, 1.0, -.8), .5, 3);
   }

   /** The hedge in the north door, seven wide and eight high; bones h0 to h6 from side to side. */
   private void hedge() {
      this.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 7; i++) {
         double x = -3 + i, high = Math.abs(x) > 2.5 ? 6 : Math.abs(x) > 1.5 ? 7 : 8;
         this.bone("h" + i, "root", v(x < 0 ? -3.5 : x > 0 ? 3.5 : 0, 0, 0));
         for (int k = 0; k < 2; k++) {
            double z = k == 0 ? .3 : -.3, l = (hash(i, k, 5) - .5) * 1.6;
            this.cane(.42, i * 2 + k, v(x, -.2, z), v(x + l, high * .25, -z), v(x - l, high * .5, z), v(x + l * .7, high * .75, -z), v(x - l * .3, high, z));
         }
         for (int n = 0; n < 4; n++) {
            double y = .8 + n * high / 4.4;
            this.bar(v(x, y, .3), v(x + (hash(i, n, 7) - .5) * 1.4, y + .7, .8), v(1, .3, 0), .9, .1, LEAFB[(n + i) % 3]);
            this.bar(v(x, y + .5, -.3), v(x + (hash(i, n, 8) - .5) * 1.4, y + 1.1, -.8), v(1, .3, 0), .9, .1, LEAFB[(n + i + 1) % 3]);
         }
      }
   }

   /** A table seventeen long, laid for a feast; it runs along z about the shape's middle. */
   private void board() {
      this.blocksAt(0, 0, 0, 0);
      this.bone("board", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         double z = -8.5 + i * 2.84;
         this.box(-1.5, .86, z, 1.5, 1.02, z + 2.8, i % 2 == 0 ? OAKY : mat(Sculpt.PLANK, 0, .1, 0x6a4c2e, 0x5e4328));
         for (int s = -1; s <= 1; s += 2) {
            this.limb(v(s * 1.1, 0, z + 1.4), v(s * .7, .9, z + 1.4), .2, OAKY);
         }
      }
      this.bar(v(0, 1.04, -8.4), v(0, 1.04, 8.4), v(1, 0, 0), 1.3, .03, LINEN);
      this.bar(v(0, 1.04, 8.4), v(0, .4, 8.6), v(1, 0, 0), 1.3, .03, LINEN);
      this.bar(v(0, 1.04, -8.4), v(0, .4, -8.6), v(1, 0, 0), 1.3, .03, LINEN);
      for (int i = 0; i < 10; i++) {
         double z = -7.2 + (i / 2) * 3.2 + .8, x = i % 2 == 0 ? -1.05 : 1.05;
         this.disc(v(x, 1.06, z), v(0, 1, 0), .32, .05, 6, PEWTER);
         this.disc(v(x, 1.1, z), v(0, 1, 0), .17, .09, 5, i % 3 == 0 ? CROSTATA : MOSSB[i % 2]);
         this.limb(v(x * .8, 1.03, z + .55), v(x * .8, 1.3, z + .55), .14, i % 2 == 0 ? BRASSY : PEWTERD);
      }
      // the roasts: what is left has moss on it
      for (int i = 0; i < 3; i++) {
         double z = -5.6 + i * 5.4;
         this.disc(v(0, 1.08, z), v(0, 1, 0), .62, .07, 8, SILVER);
         this.box(-.3, 1.1, z - .42, .3, 1.42, z + .42, CROSTATA);
         this.box(-.22, 1.4, z - .3, .2, 1.52, z + .24, MOSSB[i % 2]);
      }
      this.cane(.14, 4, v(.4, 1.1, -7.6), v(-.3, 1.25, -5), v(.35, 1.2, -2.6), v(-.3, 1.3, 0), v(.4, 1.2, 2.6), v(-.2, 1.25, 5.4), v(.3, 1.1, 7.8), v(1.4, .5, 8.8));
      this.bone("candles", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         double z = -7.4 + i * 2.9;
         this.limb(v(.12 * (i % 2 * 2 - 1), 1.04, z), v(.12 * (i % 2 * 2 - 1), 1.42 - .16 * hash(i, 1, 3), z), .12, WAX);
         this.flameAt(.12 * (i % 2 * 2 - 1), 1.44 - .16 * hash(i, 1, 3), z, .09);
      }
   }

   /** One who sleeps on: the Trencherman without arms, on his stool. */
   private void sitter() {
      this.trencherman(false);
      this.stool();
      this.at(0, 0, 0, 0, 1);
      this.rose("bloom", "body", v(-3, 30.5, 3.5), 3.4, 2);
   }

   /** A candelabrum as tall as two men. Bones: stem (falls to +z), fire. */
   private void stand() {
      this.blocksAt(0, 0, 0, 0);
      this.bone("stem", "root", v(0, .1, 0));
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + .5, c = Math.cos(a), s = Math.sin(a);
         this.limb(v(0, .7, 0), v(c * .5, .35, s * .5), .14, IRONB);
         this.limb(v(c * .5, .4, s * .5), v(c * .72, 0, s * .72), .13, IRONB);
      }
      this.taper(v(0, .4, 0), v(0, 3, 0), .24, .16, 3, IRONB, BRASSY, IRONB);
      this.disc(v(0, 1.5, 0), v(0, 1, 0), .24, .16, 6, BRASSY);
      this.cane(.09, 3, v(.3, 0, .2), v(-.2, .7, .2), v(.2, 1.4, -.2), v(-.15, 2.1, .15), v(.1, 2.8, 0));
      this.ring(v(0, 2.9, 0), v(0, 1, 0), .82, .1, .12, 14, BRASSY, 0);
      this.limb(v(-.82, 2.9, 0), v(.82, 2.9, 0), .1, BRASSY);
      this.limb(v(0, 2.9, -.82), v(0, 2.9, .82), .1, BRASSY);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 6, r = i == 6 ? 0 : .82, y = i == 6 ? 3.2 : 2.95, x = Math.cos(a) * r, z = Math.sin(a) * r, h = .5 + .25 * hash(i, 1, 9);
         this.bone("stem", "root", null);
         this.disc(v(x, y, z), v(0, 1, 0), .15, .06, 5, BRASSY);
         this.taper(v(x, y, z), v(x, y + h, z), .19, .16, 2, WAX, WAXD);
         this.limb(v(x + .07, y + .1, z), v(x + .08, y - .3, z + .02), .07, WAX);
         this.bone("fire", "stem", v(0, 3.4, 0));
         this.flameAt(x, y + h + .02, z, .13);
      }
      this.bone("pool", "root", v(0, 0, 3.4));
      for (int i = 0; i < 22; i++) {
         double a = i * 2.4, r = .75 * Math.sqrt(i);
         this.limb(v(Math.cos(a) * r, 0, 3.4 + Math.sin(a) * r), v(Math.cos(a) * r, .7 + .8 * hash(i, 2, 2), 3.4 + Math.sin(a) * r), .3, i % 3 == 0 ? FLAMEC : i % 3 == 1 ? FLAME : COALS);
      }
   }

   /** What a hold keeps burning: a candle as thick as a tree. Its art shortens "wax" and lowers "fire". */
   private void tallow() {
      this.blocksAt(0, 0, 0, 0);
      this.bone("foot", "root", v(0, 0, 0));
      this.disc(v(0, .15, 0), v(0, 1, 0), 1.5, .3, 9, IRONB);
      this.ring(v(0, .4, 0), v(0, 1, 0), 1.4, .16, .3, 16, BRASSY, 0);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5, c = Math.cos(a), s = Math.sin(a);
         this.limb(v(c * 1.2, .2, s * 1.2), v(c * 1.9, .1, s * 1.9), .3, BRASSY);
      }
      this.bone("wax", "root", v(0, .3, 0));
      for (int i = 0; i < 4; i++) {
         this.disc(v(0, .8 + i, 0), v(0, 1, 0), .86 - .05 * i, 1.04, 8, i % 2 == 0 ? WAX : WAXD);
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), s = Math.sin(a), l = 4.3 - 3.6 * hash(i, 1, 2);
         this.taper(v(c * .72, 4.3, s * .72), v(c * .92, l, s * .92), .2, .34, 2, WAX);
      }
      this.bone("fire", "root", v(0, 4.3, 0));
      this.limb(v(0, 4.2, 0), v(0, 4.7, 0), .12, DARKV);
      this.flameAt(0, 4.5, 0, .5);
   }

   /** A spinning wheel, and it turns. Bones: turn, thread. */
   private void wheel() {
      this.blocksAt(0, 0, 0, 0);
      this.bone("frame", "root", v(0, 0, 0));
      this.limb(v(-.7, .55, 0), v(.7, .4, 0), .2, OAKY);
      this.limb(v(-.55, .5, 0), v(-.7, 0, .3), .1, OAKY);
      this.limb(v(-.55, .5, 0), v(-.7, 0, -.3), .1, OAKY);
      this.limb(v(.55, .4, 0), v(.75, 0, 0), .1, OAKY);
      for (int s = -1; s <= 1; s += 2) {
         this.limb(v(-.3, .5, s * .12), v(-.3, 1.1, s * .12), .08, OAKY);
      }
      this.limb(v(.55, .4, 0), v(.6, 1.35, 0), .08, OAKY);
      this.disc(v(.6, 1.25, 0), v(0, 1, 0), .15, .3, 6, LINEN);
      this.shard(v(.6, 1.35, 0), v(.6, 1.72, 0), .07, SILVER);
      this.box(.57, 1.58, -.03, .63, 1.7, .03, HIPM);
      this.bone("turn", "root", v(-.3, 1.1, 0));
      this.ring(v(-.3, 1.1, 0), v(0, 0, 1), .62, .08, .1, 18, OAKY, 0);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * i / 5;
         this.limb(v(-.3 - Math.cos(a) * .6, 1.1 - Math.sin(a) * .6, 0), v(-.3 + Math.cos(a) * .6, 1.1 + Math.sin(a) * .6, 0), .05, OAKY);
      }
      this.bone("thread", "root", v(0, 0, 0));
      this.limb(v(-.25, 1.7, 0), v(.6, 1.3, 0), .025, LINEN);
      this.limb(v(-.25, .5, 0), v(.6, 1.15, 0), .025, LINEN);
   }

   private void shard(double[] a, double[] b, double w, Mat m) {
      this.to.shard(a, b, w, m);
   }

   /** The lid of the great dish where it came down: state 1 falls and is gone again. */
   private void dish() {
      this.blocksAt(0, 0, 0, 0);
      this.bone("lid", "root", v(0, 0, 0));
      double[][] d = {{2.7, 0}, {2.55, .7}, {2.0, 1.4}, {1.15, 1.95}, {.2, 2.2}};
      for (int i = 0; i + 1 < d.length; i++) {
         for (int n = 0; n < 14; n++) {
            double a = Math.PI * 2 * n / 14, c = Math.cos(a), s = Math.sin(a);
            this.bar(v(c * d[i][0], d[i][1], s * d[i][0]), v(c * d[i + 1][0], d[i + 1][1], s * d[i + 1][0]), v(-s, 0, c), Math.PI * 2 * d[i][0] / 14 * 1.03, .1, n % 4 == 0 ? PEWTER : SILVER);
         }
      }
      this.ring(v(0, .1, 0), v(0, 1, 0), 2.75, .2, .22, 20, BRASSY, 0);
      this.ring(v(0, 2.5, 0), v(0, 0, 1), .35, .12, .14, 9, BRASSY, 0);
   }

   /** A crown of candles over the tables, hung from its own middle. */
   private void crown() {
      this.blocksAt(0, 0, 0, 0);
      this.bone("hang", "root", v(0, 4, 0));
      this.limb(v(0, .9, 0), v(0, 5, 0), .1, IRONB);
      this.ring(v(0, 0, 0), v(0, 1, 0), 1.7, .16, .26, 18, IRONB, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6, c = Math.cos(a) * 1.7, s = Math.sin(a) * 1.7;
         this.limb(v(c, 0, s), v(0, 1.2, 0), .07, IRONB);
         this.taper(v(c, .1, s), v(c, .55, s), .2, .17, 2, WAX, WAXD);
         this.limb(v(c + .1, .1, s), v(c + .1, -.4 * hash(i, 3, 3), s), .07, WAX);
      }
      this.cane(.12, 6, v(1.7, .1, 0), v(.4, -.5, 1.6), v(-1.5, .1, .9), v(-1.2, -.6, -1.1), v(.8, .1, -1.6));
      this.bone("fire", "hang", v(0, .6, 0));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         this.flameAt(Math.cos(a) * 1.7, .58, Math.sin(a) * 1.7, .11);
      }
   }

   /** The Marshal of the Feast: his chair has grown to his back, and he carries what was on the fire. Bones: those of a Trencherman, chair, spit. */
   private void marshal() {
      this.trencherman(false);
      this.at(0, 0, 0, 0, 1);
      this.bone("chair", "body", v(0, 22, -5));
      this.bar(v(0, 15, -7.4), v(0, 45, -9.4), v(1, 0, 0), 13, 1.4, OAKY);
      for (int s = -1; s <= 1; s += 2) {
         this.limb(v(s * 7, 6, -6.6), v(s * 7, 48, -9.8), 2.2, HIDEB);
         this.disc(v(s * 7, 49, -9.9), v(0, 1, 0), 2, 2.4, 6, BRASSY);
         this.limb(v(s * 7.4, 21, -8), v(s * 9.4, 20.4, 1), 1.8, HIDEB);
         this.limb(v(s * 7, 14, -7), v(s * 7.4, 7, 1), 1.8, OAKY);
      }
      this.bar(v(-7, 46, -9.6), v(7, 46, -9.6), v(0, 1, 0), 4.4, 1.8, HIDEB);
      this.bar(v(0, 22, -6.4), v(0, 42, -8), v(1, 0, 0), 8.6, .8, ROSED);
      this.box(-1.6, 43.6, -8.6, 1.6, 47, -7.8, BRASSY);
      this.cane(1.4, 11, v(-7, 14, -6), v(-9, 20, 2), v(-4, 24, 7), v(4, 21, 7), v(9, 25, 2), v(8, 32, -6), v(2, 40, -8), v(-6, 45, -9));
      this.bone("spit", "foreR", v(-7.8, 12, 1));
      this.limb(v(-7.8, 12, -16), v(-7.8, 12, 40), 1.5, IRONB);
      this.limb(v(-7.8, 12, -16), v(-7.8, 7.4, -16), 1.3, IRONB);
      this.limb(v(-7.8, 7.4, -15.6), v(-7.8, 7.4, -20), 1.7, OAKY);
      this.shard(v(-7.8, 12, 39), v(-7.8, 12, 50), 2.6, PLATE);
      this.disc(v(-7.8, 12, 16), v(0, 0, 1), 3.4, 9, 7, CROSTATA);
      this.disc(v(-7.8, 12, 22), v(0, 0, 1), 2.6, 5, 6, CROSTATA);
      for (int i = 0; i < 4; i++) {
         double a = i * 1.57 + .5;
         this.limb(v(-7.8 + Math.cos(a) * 2.4, 12 + Math.sin(a) * 2.4, 13 + i * 2), v(-7.8 + Math.cos(a) * 6, 12 + Math.sin(a) * 6, 12 + i * 3), 1.4, i % 2 == 0 ? CROSTATA : LINEN);
      }
      this.disc(v(-7.8, 12, 29), v(0, 0, 1), 2, 3, 6, HIPM);
      this.disc(v(-7.8, 12, 33), v(0, 0, 1), 1.7, 2.4, 6, MOSSB[0]);
   }
}
