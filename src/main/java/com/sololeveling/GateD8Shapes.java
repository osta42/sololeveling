package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Cloud Moorings: the sea of cloud, the storm that stands there, boats and what holds them, lightning. Who lives there is in {@link GateD8Bodies}. */
final class GateD8Shapes {
   static final Mat PUFF = mat(Sculpt.GLOW, .82, 0, 0xf6eae6, 0xf3e6e3), PUFFW = mat(Sculpt.GLOW, .9, 0, 0xffe6cc, 0xffe2c4), PUFFD = mat(Sculpt.GLOW, .7, 0, 0xc2c8e0, 0xbcc2dc),
      GREY = mat(Sculpt.GLOW, .5, 0, 0x8088aa, 0x7a82a4), DARK = mat(Sculpt.GLOW, .4, 0, 0x4a5274, 0x454d6e), FLASH = mat(Sculpt.GLOW, 3, 0, 0xe4f0ff),
      HULL = mat(Sculpt.PLANK, .04, .1, 0xa8764a, 0x9a6a42, 0xb68354), HULLD = mat(Sculpt.PLANK, 0, .1, 0x5e4029, 0x523723, 0x6a4a30), RED = mat(Sculpt.PLANK, .05, .15, 0xb8443a, 0xa83c34, 0xc65046), GREEN = mat(Sculpt.PLANK, .05, .15, 0x3f8a78, 0x387c6c, 0x4a9a86), BLUE = mat(Sculpt.PLANK, .05, .15, 0x3e6aa8, 0x366098, 0x4a78b8), CREAM = mat(Sculpt.PLANK, .08, .1, 0xeee2c6, 0xe2d6ba, 0xf6ecd4),
      SAIL = mat(Sculpt.CLOTH, .16, .05, 0xf2e8d2, 0xe8dcc4, 0xf8f0de), ROPE = mat(Sculpt.CLOTH, .04, .05, 0xb09a70, 0xa08c64, 0xc0aa80), CANVAS = mat(Sculpt.CLOTH, 0, .05, 0x15161c, 0x101117, 0x1c1d25), BRASS = mat(Sculpt.METAL, .05, .8, 0xc99a48, 0xb88a3c, 0xdaac58), LAMP = mat(Sculpt.GLOW, 4, 0, 0xffc870), WINDOW = mat(Sculpt.GLOW, 2.4, 0, 0xffd08a),
      MAGENTA = mat(Sculpt.GLOW, 3, 0, 0xff3ca0), BOLT = mat(Sculpt.GLOW, 5, 0, 0xf4f8ff), BOLTB = mat(Sculpt.GLOW, 4, 0, 0xa8d4ff), ICE = mat(Sculpt.CRYSTAL, .5, .9, 0xcfe8f8, 0xb8dcf2, 0xe6f4fc);
   static final List<String> NAMES = List.of("sea", "storm", "boat", "ferry", "ropes0", "ropes1", "cones", "bolt", "swell", "hail", "case", "fender", "oilskin", "warning");
   /** How high a bolt comes from. */
   static final double HIGH = 64;

   private GateD8Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "sea" -> sea(s);
         case "storm" -> storm(s);
         case "boat" -> boat(s);
         case "ferry" -> ferry(s);
         case "ropes0" -> ropes(s, GateD8Place.of(0));
         case "ropes1" -> ropes(s, GateD8Place.of(1));
         case "cones" -> cones(s);
         case "bolt" -> bolt(s);
         case "swell" -> swell(s);
         case "hail" -> hail(s);
         case "case" -> suitcase(s);
         default -> GateD8Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- cloud

   /** One heap of cloud: a wide foot, a round middle, a lit crown, and a few smaller heaps on it. */
   static void puff(SculptProps s, double x, double y, double z, double r, double tall, int seed, Mat foot, Mat body, Mat crown) {
      Mat[] of = {foot, foot, body, body, crown};
      double[] at = {-.42, -.08, .28, .60, .86};
      double up = y + r * .34 * tall, high = r * .66 * tall;
      for (int i = 0; i < 5; i++) {
         s.disc(v(x + (i % 2) * r * .03, up + at[i] * high, z), v(0, 1, 0), r * Math.sqrt(1 - at[i] * at[i] * .92), high * .42, 4, of[i]);
      }
      // two smaller ones grow out of it
      for (int k = 0; k < 2; k++) {
         double a = k * 2.6 + hash(seed, k, 380) * 2.4, q = r * (.46 + .14 * hash(seed, k, 381)), d = r * .66, h = up + high * (.05 + .3 * hash(seed, k, 382));
         for (int i = 0; i < 3; i++) {
            double e = -.35 + .55 * i;
            s.disc(v(x + Math.cos(a) * d, h + e * q * .7 * tall, z + Math.sin(a) * d), v(0, 1, 0), q * Math.sqrt(1 - e * e), q * .46 * tall, 3, i == 0 ? foot : i == 1 ? body : crown);
         }
      }
   }

   /** Under everything: heaps of cloud in the evening light. Bones c0 to c5, each drifts for itself. */
   private static void sea(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 6; k++) {
         s.bone("c" + k, "root", v(0, -12, GateD8Place.MID));
         for (int i = k; i < 114; i += 6) {
            double a = i * 2.39996, d = 8 + 120 * Math.pow((i + .5) / 114, .62), r = 6.5 + 7.5 * hash(i, 1, 383) + d * .045, x = Math.cos(a) * d, z = -8 + Math.sin(a) * d;
            // near the decks it lies lower; far off there are hills in it
            double y = d < 46 ? -14.5 - 1.5 * hash(i, 2, 383) - r * .18 : -13 + (d - 46) * .03 * hash(i, 2, 383);
            boolean sun = x < -10;
            puff(s, x, y, z, r, d < 46 ? .75 : .8 + .7 * hash(i, 3, 383), i, PUFFD, hash(i, 4, 383) > .5 ? PUFF : PUFFD, sun ? PUFFW : PUFF);
         }
      }
      // one floor under them all
      s.bone("floor", "root", v(0, -18, GateD8Place.MID));
      s.disc(v(0, -19, -8), v(0, 1, 0), 150, 1.2, 9, PUFFD);
   }

   /** Far in the north: the storm that was warned of. Bones foot, tower, anvil, dark (the same, gone black, over it), f0 to f4 its light. */
   private static void storm(SculptProps s) {
      s.blocksAt(-14, -4, -150, 0);
      for (int turn = 0; turn < 2; turn++) {
         boolean black = turn == 1;
         Mat low = black ? DARK : GREY, mid = black ? DARK : PUFFD, lit = black ? GREY : PUFF, sun = black ? GREY : PUFFW;
         String to = black ? "black" : "white";
         s.bone(to, "root", v(0, 0, 0));
         for (int i = 0; i < 15; i++) {
            double a = i * 2.39996, d = 40 * Math.sqrt((i + .5) / 15);
            puff(s, Math.cos(a) * d, -8 + 5 * hash(i, 1, 384), Math.sin(a) * d * .6, 14 + 5 * hash(i, 2, 384), .9, i + 200, low, low, mid);
         }
         for (int row = 0; row < 6; row++) {
            for (int i = 0; i < 6; i++) {
               double a = Math.PI * 2 * i / 6 + row * .9, d = 17 - 1.2 * row + 5 * hash(row, i, 385), x = Math.cos(a) * d + row * 1.4, z = Math.sin(a) * d * .8;
               puff(s, x, 6 + row * 11 + 4 * hash(row, i, 386), z, 10 + 4 * hash(row, i, 387) - row * .3, 1.1, row * 9 + i + 300, low, x < -3 ? lit : mid, x < -3 ? sun : lit);
            }
         }
         // its anvil: wide, flat, blown to the east
         for (int i = 0; i < 20; i++) {
            double a = i * 2.39996, d = 46 * Math.sqrt((i + .5) / 20), x = 16 + Math.cos(a) * d * 1.25, z = Math.sin(a) * d * .55;
            puff(s, x, 74 + 3 * hash(i, 3, 384), z, 15 - d * .1 + 4 * hash(i, 4, 384), .42, i + 400, mid, lit, x < 6 ? sun : lit);
         }
         // rain under it
         for (int i = 0; i < 34; i++) {
            double x = -34 + 68 * hash(i, 5, 384), z = -12 + 24 * hash(i, 6, 384);
            s.limb(v(x, -8, z), v(x + 5, -40, z), .5, low);
         }
      }
      for (int k = 0; k < 5; k++) {
         double y = 12 + 14 * k, x = -6 + 15 * hash(k, 1, 388) + k * 1.4;
         s.bone("f" + k, "root", v(x, y, 14));
         double px = x, py = y + 9;
         for (int i = 0; i < 5; i++) {
            double nx = px + 7 * (hash(k, i, 389) - .5), ny = py - 5;
            s.limb(v(px, py, 24), v(nx, ny, 24), .8, FLASH);
            px = nx;
            py = ny;
         }
         for (int i = 0; i < 5; i++) {
            double a = i * 1.3 + k;
            s.disc(v(x + Math.cos(a) * 8, y + Math.sin(a) * 6, 15), v(0, 0, 1), 5, 3, 4, FLASH);
         }
      }
   }

   /** Round the low step: bone cloud. At rest its crowns are a little over the deck. */
   private static void swell(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("cloud", "root", v(0, 0, 0));
      for (int i = 0; i < 34; i++) {
         double a = Math.PI * 2 * i / 34, r = i % 2 == 0 ? 16.6 : 18.8;
         puff(s, Math.cos(a) * r, -2.4 + .3 * hash(i, 1, 390), Math.sin(a) * r, 2.0 + .5 * hash(i, 2, 390), 1.15, i + 500, GREY, PUFFD, PUFF);
      }
      s.bone("rim", "root", v(0, 0, 0));
      for (int i = 0; i < 60; i++) {
         double a = Math.PI * i / 30, b = Math.PI * (i + 1) / 30;
         for (double r : new double[] {GateD8Place.STEP + .3, GateD8Place.EDGE - .7}) {
            s.limb(v(Math.cos(a) * r, -1.9, Math.sin(a) * r), v(Math.cos(b) * r, -1.9, Math.sin(b) * r), .16, MAGENTA);
         }
      }
   }

   // ---------------------------------------------------------------- boats

   /** A point on a hull: {@code t} from -1 (stern) to 1 (bow), {@code f} from 0 (keel) to 1 (rail). */
   private static double[] at(double t, double f, int d, double half, double beam, double deep) {
      double w = beam * (1 - .92 * Math.pow(Math.abs(t), t > 0 ? 2.3 : 4.5)) * (.30 + .70 * Math.pow(f, .55)), keel = deep * .5 * Math.pow(Math.abs(t), 5), top = deep + deep * .42 * t * t;
      return v(d * w, keel + (top - keel) * f, half * t * (.86 + .14 * f));
   }

   private static void hull(SculptProps s, double half, double beam, double deep, int parts, int rows, double thick, Mat wood, Mat low) {
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < parts; i++) {
            double t0 = -1 + 2.0 * i / parts, t1 = -1 + 2.0 * (i + 1) / parts;
            for (int k = 0; k < rows; k++) {
               double f = (k + .5) / rows;
               double[] a = at(t0, f, d, half, beam, deep), b = at(t1, f, d, half, beam, deep), u = at((t0 + t1) / 2, k / (double)rows, d, half, beam, deep), o = at((t0 + t1) / 2, (k + 1) / (double)rows, d, half, beam, deep);
               double[] up = Sculpt.sub(o, u);
               s.bar(a, b, up, Math.sqrt(Sculpt.dot(up, up)) * 1.12, thick * (1 + .25 * (k % 2)), k == 0 ? low : wood);
            }
            double[] a = at(t0, 1, d, half, beam, deep), b = at(t1, 1, d, half, beam, deep);
            s.limb(a, b, thick * 1.9, HULLD);
         }
      }
      // deck and keel
      for (int i = 0; i < parts; i++) {
         double t = -1 + 2.0 * (i + .5) / parts, w = at(t, .55, 1, half, beam, deep)[0], y = at(t, .55, 1, half, beam, deep)[1];
         s.box(-w, y - thick * .5, half * (t - 1.0 / parts) * .95, w, y + thick * .5, half * (t + 1.0 / parts) * .95, i % 2 == 0 ? HULL : HULLD);
         double[] a = at(-1 + 2.0 * i / parts, 0, 1, half, beam, deep), b = at(-1 + 2.0 * (i + 1) / parts, 0, 1, half, beam, deep);
         s.limb(v(0, a[1] - .05, a[2]), v(0, b[1] - .05, b[2]), thick * 2.4, HULLD);
      }
      s.limb(at(1, 0, 1, half, beam, deep), v(0, deep * 1.75, half * 1.06), thick * 2.2, HULLD);
      s.limb(at(-1, 0, 1, half, beam, deep), v(0, deep * 1.6, -half * 1.02), thick * 2.2, HULLD);
   }

   /** A mast with its yard; the sail in two ways: rolled up, and filled. Bones furl{n} and sail{n}, the latter hangs from the yard. */
   private static void rig(SculptProps s, int n, double y, double z, double high, double wide, double drop) {
      s.bone("mast" + n, "boat", v(0, y, z));
      s.limb(v(0, y, z), v(0, y + high * .6, z), wide * .06, HULLD);
      s.limb(v(0, y + high * .55, z), v(0, y + high, z), wide * .042, HULLD);
      double at = y + high * .88;
      s.limb(v(-wide, at, z), v(wide, at, z), wide * .05, HULLD);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(0, y + high * .96, z), v(d * wide * .8, y + .1, z - wide * .45), wide * .014, ROPE);
         s.limb(v(0, y + high * .96, z), v(d * wide * .8, y + .1, z + wide * .35), wide * .014, ROPE);
      }
      s.bone("flag" + n, "mast" + n, v(0, y + high, z));
      s.bar(v(0, y + high * .99, z), v(0, y + high * .95, z - wide * .55), v(0, 1, 0), wide * .14, .03, RED);
      s.bone("furl" + n, "mast" + n, v(0, at, z));
      for (int i = 0; i < 6; i++) {
         double a = -wide * .92 + wide * 1.84 * i / 6, b = -wide * .92 + wide * 1.84 * (i + 1) / 6;
         s.limb(v(a, at - wide * .09, z + .02), v(b, at - wide * .09, z + .02), wide * (.13 + .03 * (i % 2)), SAIL);
         s.ring(v(b, at - wide * .06, z), v(1, 0, 0), wide * .10, wide * .025, wide * .03, 6, ROPE, 0);
      }
      s.bone("sail" + n, "mast" + n, v(0, at, z));
      for (int row = 0; row < 6; row++) {
         double q0 = Math.sin(Math.PI * row / 6) * wide * .32, q1 = Math.sin(Math.PI * (row + 1) / 6) * wide * .32;
         for (int i = 0; i < 6; i++) {
            double x = -wide * .86 + wide * 1.72 * (i + .5) / 6, belly = 1 - Math.pow(x / wide, 2) * .7;
            s.bar(v(x, at - drop * row / 6, z + q0 * belly), v(x, at - drop * (row + 1) / 6, z + q1 * belly), v(1, 0, 0), wide * 1.72 / 6 * 1.04, .06, row == 2 && n == 0 ? RED : SAIL);
         }
      }
   }

   private static void lamp(SculptProps s, double x, double y, double z, double k) {
      s.limb(v(x, y - k * 2.2, z), v(x, y + k * .2, z), k * .3, HULLD);
      s.box(x - k * .5, y, z - k * .5, x + k * .5, y + k * .2, z + k * .5, BRASS);
      s.box(x - k * .36, y + k * .2, z - k * .36, x + k * .36, y + k * 1.1, z + k * .36, LAMP);
      s.shard(v(x, y + k * 1.05, z), v(x, y + k * 1.8, z), k * 1.1, BRASS);
   }

   /** For three or four people, bow to the south. State: ten times its paint, and 1 when it has sailed. */
   private static void boat(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("boat", "root", v(0, .5, 0));
      hull(s, 4.0, 1.55, 1.25, 9, 4, .1, HULL, HULLD);
      Mat[] paint = {RED, GREEN, BLUE};
      for (int n = 0; n < 3; n++) {
         s.bone("paint" + n, "boat", v(0, .5, 0));
         for (int d = -1; d <= 1; d += 2) {
            for (int i = 0; i < 9; i++) {
               double[] a = at(-1 + 2.0 * i / 9, .86, d, 4.05, 1.62, 1.25), b = at(-1 + 2.0 * (i + 1) / 9, .86, d, 4.05, 1.62, 1.25);
               s.bar(a, b, v(0, 1, 0), .32, .1, paint[n]);
            }
            // an eye at the bow, so that it finds its way
            double[] e = at(.74, .72, d, 4.05, 1.72, 1.25);
            s.disc(e, v(d, 0, .5), .19, .1, 5, CREAM);
            s.disc(v(e[0] + d * .03, e[1], e[2] + .02), v(d, 0, .5), .09, .12, 4, CANVAS);
         }
      }
      s.bone("boat", "root", null);
      for (double z : new double[] {-1.9, 1.7}) {
         s.box(-1.2, 1.0, z - .22, 1.2, 1.1, z + .22, HULL);
      }
      lamp(s, 0, 2.7, -3.9, .34);
      // a coil, a bucket
      for (int i = 0; i < 3; i++) {
         s.ring(v(.5, .86 + i * .09, 2.5), v(0, 1, 0), .34, .1, .1, 9, ROPE, 0);
      }
      s.disc(v(-.6, 1.0, -2.7), v(0, 1, 0), .24, .5, 5, GREEN);
      rig(s, 0, .7, .4, 6.2, 2.1, 4.2);
   }

   /** The last ferry: twenty long, bow to the south, its cabin lit. */
   private static void ferry(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("boat", "root", v(0, 1, 0));
      hull(s, 11, 3.3, 3.2, 12, 6, .18, CREAM, HULLD);
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 12; i++) {
            double[] a = at(-1 + 2.0 * i / 12, .9, d, 11.1, 3.42, 3.2), b = at(-1 + 2.0 * (i + 1) / 12, .9, d, 11.1, 3.42, 3.2);
            s.bar(a, b, v(0, 1, 0), .5, .16, BLUE);
         }
         // round windows in her side, all lit
         for (int i = 0; i < 7; i++) {
            double[] e = at(-.62 + i * .19, .66, d, 11, 3.42, 3.2);
            s.ring(e, v(d, 0, 0), .3, .1, .12, 9, BRASS, 0);
            s.disc(e, v(d, 0, 0), .27, .08, 5, WINDOW);
         }
      }
      // the cabin
      s.box(-2, 1.8, -6.4, 2, 5.0, 1.2, CREAM);
      s.box(-2.35, 5.0, -6.8, 2.35, 5.24, 1.6, BLUE);
      s.box(-1.5, 5.2, -5.6, 1.5, 7.1, -2.6, CREAM);
      s.box(-1.8, 7.1, -5.9, 1.8, 7.32, -2.3, RED);
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 5; i++) {
            double z = -5.6 + i * 1.45;
            s.box(d * 2.02 - .05, 3.3, z - .42, d * 2.02 + .05, 4.3, z + .42, WINDOW);
            s.box(d * 2.06 - .05, 3.18, z - .5, d * 2.06 + .05, 3.3, z + .5, HULLD);
            s.box(d * 2.06 - .05, 3.3, z - .04, d * 2.06 + .05, 4.3, z + .04, HULLD);
         }
         s.box(d * 1.52 - .05, 5.9, -5.2, d * 1.52 + .05, 6.7, -3, WINDOW);
         s.box(d * 1.0 - .5, 5.9, -2.66, d * 1.0 + .3, 6.7, -2.54, WINDOW);
      }
      lamp(s, 0, 5.8, -10.6, .55);
      lamp(s, 0, 6.6, 9.6, .5);
      // her bell
      s.bone("bell", "boat", v(0, 4.7, 5.2));
      s.disc(v(0, 4.2, 5.2), v(0, 1, 0), .34, .7, 6, BRASS);
      s.disc(v(0, 3.86, 5.2), v(0, 1, 0), .48, .16, 6, BRASS);
      s.bone("boat", "root", null);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * .7, 2.4, 5.2), v(d * .7, 4.9, 5.2), .16, HULLD);
      }
      s.limb(v(-.8, 4.85, 5.2), v(.8, 4.85, 5.2), .2, HULLD);
      rig(s, 0, 2.2, 3.4, 13, 4.6, 8.2);
      rig(s, 1, 5.0, -7.6, 8.6, 3.2, 5.0);
   }

   /** What holds them: two ropes to each boat, from the nearest edge. Bones r0 to r8. */
   private static void ropes(SculptProps s, GateD8Place place) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < place.boats.length; i++) {
         double[] b = place.boats[i];
         boolean ferry = i == place.boats.length - 1;
         double yaw = Math.toRadians(b[3]), dx = -Math.sin(yaw), dz = Math.cos(yaw), far = ferry ? 8 : 2.7;
         s.bone("r" + i, "root", v(b[0], b[2], b[1]));
         for (int d = -1; d <= 1; d += 2) {
            double x = b[0] + dx * far * d, z = b[1] + dz * far * d, best = 99;
            double[] to = null;
            for (int px = (int)x - 12; px <= x + 12; px++) {
               for (int pz = (int)z - 12; pz <= z + 12; pz++) {
                  if (place.half(px, pz) != GateD8Place.NONE && Math.hypot(px - x, pz - z) < best) {
                     best = Math.hypot(px - x, pz - z);
                     to = v(px, place.half(px, pz) / 2.0 + .55, pz);
                  }
               }
            }
            if (to == null) {
               continue;
            }
            double[] way = Sculpt.norm(v(to[0] - x, 0, to[2] - z));
            double beam = ferry ? 2.6 : 1.2;
            double[] from = v(x + way[0] * beam, b[2] + (ferry ? 3.4 : 1.35), z + way[2] * beam);
            s.tube(from, to, .12, ferry ? .2 : .11, ROPE);
            for (int k = 0; k < 3; k++) {
               s.ring(v(to[0], to[1] - .3 + k * .14, to[2]), v(0, 1, 0), .36, .13, .13, 9, ROPE, 0);
            }
         }
      }
   }

   /** The warning: two black cones on the yard, points up. The prop stands at the signal mast's foot. Bones coneL, coneR. */
   private static void cones(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int d = -1; d <= 1; d += 2) {
         double x = d * 4.2, y = 13.4;
         s.bone("cone" + (d < 0 ? "R" : "L"), "root", v(x, 14, 0));
         s.limb(v(x, 14, 0), v(x, y, 0), .08, ROPE);
         for (int i = 0; i < 9; i++) {
            double r = .16 + 1.5 * i / 8;
            s.disc(v(x, y - .2 - i * .38, 0), v(0, 1, 0), r, .42, 5, CANVAS);
         }
         s.ring(v(x, y - 3.5, 0), v(0, 1, 0), 1.72, .14, .2, 14, HULLD, 0);
         s.limb(v(x, y - 3.4, 0), v(x, y - 5, 0), .06, ROPE);
      }
   }

   // ---------------------------------------------------------------- what falls

   /** Bones lead (a thin crooked line first), foot, bolt, flare. */
   private static void bolt(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int n = 0; n < 2; n++) {
         s.bone(n == 0 ? "lead" : "bolt", "root", v(0, 0, 0));
         double[] last = v(0, 0, 0);
         for (int i = 1; i <= 16; i++) {
            double y = HIGH * i / 16, w = 2.6 * Math.sin(Math.PI * Math.min(1, i / 9.0) / 2);
            double[] p = v(w * (hash(i, 1, 391) - .5) * 2, y, w * (hash(i, 2, 391) - .5) * 2);
            s.limb(last, p, n == 0 ? .07 : .52, n == 0 ? MAGENTA : BOLT);
            if (n == 1) {
               s.limb(v(last[0] + .2, last[1], last[2] + .1), v(p[0] - .2, p[1], p[2] - .1), .34, BOLTB);
               if (i % 3 == 1) {
                  double[] b = p;
                  for (int k = 0; k < 4; k++) {
                     double[] q = v(b[0] + 2.2 * (hash(i, k, 392) - .5 + (i % 2 == 0 ? .5 : -.5)), b[1] - 1.8, b[2] + 2.2 * (hash(i, k, 393) - .5));
                     s.limb(b, q, .22 - .04 * k, BOLTB);
                     b = q;
                  }
               }
            }
            last = p;
         }
      }
      s.bone("foot", "root", v(0, 0, 0));
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * i / 12, b = a + Math.PI / 15, r = GateD8Storm.WIDE;
         s.limb(v(Math.cos(a) * r, .1, Math.sin(a) * r), v(Math.cos(b) * r, .1, Math.sin(b) * r), .16, MAGENTA);
         if (i % 6 == 0) {
            s.shard(v(Math.cos(a) * r, .1, Math.sin(a) * r), v(Math.cos(a) * r * .45, .1, Math.sin(a) * r * .45), .24, MAGENTA);
         }
      }
      s.bone("flare", "root", v(0, 0, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * i / 7, r = 2.4 + 1.2 * hash(i, 3, 391);
         double[] mid = v(Math.cos(a + .25) * r * .5, .5, Math.sin(a + .25) * r * .5);
         s.limb(v(0, .2, 0), mid, .24, BOLT);
         s.shard(mid, v(Math.cos(a) * r, .1 + .9 * hash(i, 4, 391), Math.sin(a) * r), .2, BOLTB);
      }
   }

   /** Seven stones of ice, one large. Bones i0 to i6, and bits. */
   private static void hail(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 7; i++) {
         double a = i * 2.4, d = i == 0 ? 0 : .7 + .8 * hash(i, 1, 394), r = i == 0 ? .5 : .2 + .16 * hash(i, 2, 394), x = Math.cos(a) * d, z = Math.sin(a) * d;
         s.bone("i" + i, "root", v(x, r, z));
         s.disc(v(x, r, z), v(.2, 1, .1), r, r * 1.5, 4, ICE);
         s.disc(v(x, r, z), v(1, .2, .3), r * .9, r * 1.3, 4, ICE);
         for (int k = 0; k < 4; k++) {
            double b = k * 1.7 + i;
            s.shard(v(x, r, z), v(x + Math.cos(b) * r * 1.5, r + r * (hash(i, k, 395) - .3) * 1.6, z + Math.sin(b) * r * 1.5), r * .6, ICE);
         }
      }
      s.bone("bits", "root", v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         double a = i * 2.4, d = .5 + 1.5 * hash(i, 3, 394), k = .05 + .1 * hash(i, 4, 394);
         s.box(Math.cos(a) * d - k, 0, Math.sin(a) * d - k, Math.cos(a) * d + k, k * 1.6, Math.sin(a) * d + k, ICE);
      }
   }

   /** Packed for one night, on the bench; a ticket stuck under its strap. Sixteenths; the bones lid and ticket. */
   private static void suitcase(SculptProps s) {
      Mat skin = mat(Sculpt.CLOTH, .03, .2, 0x8a4a34, 0x7c422e, 0x96543c), strap = mat(Sculpt.CLOTH, 0, .1, 0x4a2c20, 0x40261c);
      s.bone("case", "root", v(0, 0, 3));
      s.box(-6.5, 0, .5, 6.5, 7.6, 5, skin);
      s.box(-6.7, 3.6, .3, 6.7, 4.1, 5.2, strap);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 3.8 - .7, -.1, .2, d * 3.8 + .7, 7.8, 5.3, strap);
         s.box(d * 3.8 - .5, 4.6, 5.2, d * 3.8 + .5, 5.8, 5.7, BRASS);
         for (int e = 0; e < 2; e++) {
            s.box(d * 6 - .8, e * 6.4 - .1, .2, d * 6 + .8, e * 6.4 + 1.3, 5.3, BRASS);
         }
      }
      s.box(-1.8, 8.6, 2.2, 1.8, 9.2, 3.2, strap);
      s.box(-1.9, 7.6, 2.2, -1.3, 9, 3.2, BRASS);
      s.box(1.3, 7.6, 2.2, 1.9, 9, 3.2, BRASS);
      s.bone("ticket", "case", v(-1, 5, 5.4));
      s.bar(v(-2.2, 2, 5.5), v(-1.2, 7, 5.9), v(1, 0, 0), 2.9, .18, CREAM);
      s.bar(v(-2, 3, 5.7), v(-1.4, 6, 6.05), v(1, 0, 0), .4, .12, RED);
      // and somebody's hat
      s.bone("hat", "root", v(11, 0, 3));
      s.disc(v(11.5, .5, 3), v(0, 1, 0), 4.2, .7, 8, GateD8Bodies.FELT);
      s.disc(v(11.5, 2.4, 3), v(0, 1, 0), 2.5, 3.2, 7, GateD8Bodies.FELT);
      s.ring(v(11.5, 1.5, 3), v(0, 1, 0), 2.6, .3, .9, 12, RED, 0);
   }
}
