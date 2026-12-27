package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in The Glass Dunes besides its creatures (docs/gates/d4-glass-dunes.md): the waves of glass, the bolt that is still standing, the light under the floor, warnings, shards, sand. */
public final class GateD4Shapes {
   static final Mat WARN = mat(Sculpt.GLOW, 4, 0, GateD4Pan.WARNS), WAVE = mat(Sculpt.CRYSTAL, .08, 1, 0x4fa884, 0x449a78, 0x5cb692, 0x3a8c6c), WAVEL = mat(Sculpt.CRYSTAL, .2, 1, 0xb8ecd4, 0xa4e0c4, 0xccf6e2), CRUST = mat(Sculpt.CRYSTAL, .1, 1, 0x86c8a0, 0x7abc94, 0x94d4ac),
      SANDS = mat(Sculpt.ROCK, 0, .05, 0xdbc98f, 0xd0bd82, 0xe4d49c), SANDD = mat(Sculpt.ROCK, 0, .05, 0xb8a46c, 0xac9862);
   public static final int WAVES = 4, PARTS = 3, TONGUES = 22, SHARDS = 22, SPOKES = 12;
   static final List<String> NAMES = List.of("hall", "ring", "cracks", "strike", "shards", "kit", "vorrum", "fox", "skate", "oryx");
   /** x, z, turn, length, height; for arrangement 0. */
   private static final double[][] STAND = {{-28, -19, 62, 30, 15}, {30, -22, -66, 30, 17}, {-44, -54, 20, 40, 22}, {47, -58, -24, 44, 24}};

   private GateD4Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "ring" -> {
            s.blocksAt(0, 0, 0, 0);
            sector(s, "ring", 0, 1, 360);
         }
         case "cracks" -> cracks(s);
         case "strike" -> strike(s);
         case "shards" -> shards(s);
         case "kit" -> {
            s.at(0, 0, 0, 0, .62);
            GateD4Bodies.fox(s);
         }
         case "vorrum" -> {
            s.at(0, 0, 0, 0, 1);
            GateD4Bodies.vorrum(s, 0);
            below(s);
         }
         case "fox" -> {
            s.at(0, 0, 0, 0, 1.05);
            GateD4Bodies.fox(s);
            s.blocksAt(0, 0, 0, 0);
            lane(s, "wlane", GateD4Fox.HALF, 2);
            sector(s, "wring", 0, GateD4Fox.ROUND, 360);
         }
         case "skate" -> {
            s.at(0, 0, 0, 0, 1);
            GateD4Bodies.skate(s);
            s.blocksAt(0, 0, 0, 0);
            sector(s, "wtail", 0, GateD4Skate.SWEEP, 160);
            shade(s, 1.0);
         }
         default -> {
            s.at(0, 0, 0, 0, 1);
            GateD4Bodies.oryx(s);
            s.blocksAt(0, 0, 0, 0);
            lane(s, "wlane", GateD4Oryx.HALF, 3);
         }
      }
   }

   // ---------------------------------------------------------------- warnings

   /** The outline of a lane one block long to +z, drawn out by the art, and arrows that run along it by themselves. In blocks. */
   static void lane(Sculpt s, String bone, double half, int arrows) {
      s.bone(bone, "root", v(0, .06, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * half - .05, .05, 0, d * half + .05, .1, 1, WARN);
      }
      s.box(-half, .05, .992, half, .1, 1, WARN);
      for (int i = 0; i < arrows; i++) {
         s.bone(bone + i, "root", v(0, .06, 0));
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(0, .08, .34), v(d * half * .72, .08, -.2), v(0, 1, 0), .05, .16, WARN);
         }
      }
   }

   /** The outline of a part of a round that opens to +z, so many degrees wide; {@code bone + "g"} grows over it. In blocks. */
   static void sector(Sculpt s, String bone, double from, double to, double degrees) {
      for (int k = 0; k < 2; k++) {
         s.bone(k == 0 ? bone : bone + "g", "root", v(0, .06, 0));
         int parts = Math.max(to <= 1 ? 20 : 5, (int)Math.ceil(degrees * to / 95));
         double half = Math.toRadians(degrees / 2);
         for (int e = 0; e < (from > 0 && k == 0 ? 2 : 1); e++) {
            double r = e == 0 ? to : from;
            for (int i = 0; i < parts; i++) {
               double a = -half + 2 * half * (i + (k == 0 ? 0 : .22)) / parts, b = -half + 2 * half * (i + (k == 0 ? 1 : .78)) / parts;
               s.bar(v(Math.sin(a) * r, .08, Math.cos(a) * r), v(Math.sin(b) * r, .08, Math.cos(b) * r), v(0, 1, 0), .05, to <= 1 ? .05 : k == 0 ? .1 : .16, WARN);
            }
         }
         if (k == 0 && degrees < 359) {
            for (int d = -1; d <= 1; d += 2) {
               s.bar(v(Math.sin(d * half) * from, .08, Math.cos(half) * from), v(Math.sin(d * half) * to, .08, Math.cos(half) * to), v(0, 1, 0), .05, .1, WARN);
            }
         }
      }
   }

   /** A crooked line over the ground from the middle outwards, in pieces. */
   private static void crooked(Sculpt s, double angle, double from, double to, double y, double wide, int parts, int seed, Mat m) {
      double[] last = v(Math.sin(angle) * from, y, Math.cos(angle) * from);
      for (int i = 1; i <= parts; i++) {
         double r = from + (to - from) * i / parts, a = angle + (hash(seed, i, 4) - .5) * 1.1 / Math.sqrt(i + 1);
         double[] p = v(Math.sin(a) * r, y, Math.cos(a) * r);
         s.bar(last, p, v(0, 1, 0), .05, wide * (1.15 - .6 * i / parts), m);
         if (i > 1 && hash(seed, i, 5) > .45) {
            double b = a + (hash(seed, i, 6) - .5) * 1.4;
            s.bar(p, v(p[0] + Math.sin(b) * (to - from) / parts, y, p[2] + Math.cos(b) * (to - from) / parts), v(0, 1, 0), .05, wide * .6, m);
         }
         last = p;
      }
   }

   /** The glass gives: cracks a block long, drawn out by the art. */
   private static void cracks(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("cracks", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         crooked(s, i * .7 + .3 * hash(i, 1, 40), .1, 3.2, .04, .13, 4, 50 + i, GateD4Bodies.CLAW);
      }
   }

   // ---------------------------------------------------------------- Vorrum's own, besides its body

   /** Its light seen through the glass (shade), the lightning out of its mouth (beam), and that which runs through the floor (v0.. as a warning, b0.. as it goes). */
   private static void below(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      shade(s, 2.1);
      s.bone("beam", "root", v(0, 0, 0));
      for (int k = 0; k < 3; k++) {
         double[] last = v(0, 1.75, 4.6);
         for (int i = 1; i <= 12; i++) {
            double t = i / 12.0;
            double[] p = v((hash(i, k, 61) - .5) * 1.7, 1.75 * (1 - t) * (1 - t) + .3 + .9 * hash(i, k, 62), 4.6 + (GateD4Vorrum.LONG - 4.6) * t);
            s.limb(last, p, k == 0 ? .34 : .13, k == 0 ? GateD4Bodies.BOLT : GateD4Bodies.SPARK);
            last = p;
         }
      }
      lane(s, "wlane", GateD4Vorrum.HALF, 4);
      sector(s, "wclaw", 1.4, GateD4Vorrum.REACH, GateD4Vorrum.ARC);
      for (int i = 0; i < SPOKES; i++) {
         double a = Math.PI * 2 * (i + .5 * hash(i, 1, 63)) / SPOKES;
         s.bone("v" + i, "root", v(0, 0, 0));
         crooked(s, a, 2.2, GateD4Vorrum.WIDE, .06, .16, 8, 70 + i, WARN);
         s.bone("b" + i, "root", v(0, 0, 0));
         crooked(s, a, 1.6, GateD4Vorrum.WIDE, .16, .3, 8, 70 + i, GateD4Bodies.BOLT);
      }
   }

   /** What one sees of something under the glass: a body of light, long along z, in the hollow. k is its half width. */
   private static void shade(SculptProps s, double k) {
      s.bone("shade", "root", v(0, -1.6, 0));
      s.disc(v(0, -1.75, 0), v(0, 1, 0), k * .8, .12, 7, GateD4Bodies.SPARK);
      s.disc(v(0, -1.62, 0), v(0, 1, 0), k * .45, .14, 6, GateD4Bodies.BOLT);
      for (int i = 0; i < 6; i++) {
         double z = -k * .5 - i * k * .42;
         s.box(-k * (.42 - .06 * i), -1.72, z - k * .15, k * (.42 - .06 * i), -1.62, z + k * .1, GateD4Bodies.SPARK);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("paw" + (d < 0 ? "L" : "R"), "shade", v(d * k * .6, -1.6, k * .3));
         for (int f = 0; f < 4; f++) {
            s.shard(v(d * k * (.6 + .16 * f), -1.6, k * .3), v(d * k * (.62 + .24 * f), -1.6, k * (1.25 - .1 * Math.abs(f - 1.5))), .16 * k, GateD4Bodies.BOLT);
         }
      }
   }

   // ---------------------------------------------------------------- things that come and go

   private static void strike(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("strike", "root", v(0, 0, 0));
      double[] last = v(0, 0, 0);
      for (int i = 1; i <= 15; i++) {
         double[] p = v((hash(i, 1, 90) - .5) * 3 + i * .12, i * 2.6, (hash(i, 2, 90) - .5) * 3);
         s.limb(last, p, .3 + .012 * i, GateD4Bodies.BOLT);
         if (hash(i, 3, 90) > .5) {
            double[] q = v(p[0] + (hash(i, 4, 90) - .5) * 6, p[1] - 2.4, p[2] + (hash(i, 5, 90) - .5) * 6);
            s.limb(p, q, .14, GateD4Bodies.SPARK);
         }
         last = p;
      }
      for (int i = 0; i < 7; i++) {
         crooked(s, i * .9, .2, 2, .07, .14, 3, 95 + i, GateD4Bodies.SPARK);
      }
   }

   /** Plates of the floor in the air. */
   private static void shards(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < SHARDS; i++) {
         s.bone("s" + i, "root", v(0, 0, 0));
         double w = .22 + .5 * hash(i, 1, 100), l = .3 + .6 * hash(i, 2, 100);
         s.bar(v(0, 0, -l), v(0, 0, l * .5), v(1, 0, 0), w * 2, .12, i % 3 == 0 ? WAVEL : i % 3 == 1 ? WAVE : CRUST);
         s.bar(v(w * .4, 0, l * .3), v(-w * .3, 0, l * 1.1), v(1, 0, 0), w, .11, WAVEL);
      }
   }

   // ---------------------------------------------------------------- the place

   /** A wave of sand that was glass before it broke: up the back, over the top, and a lip that hangs. */
   private static void wave(SculptProps s, double len, double high, int seed) {
      int parts = (int)(len / 1.1);
      for (int i = 0; i < parts; i++) {
         double u = (i + .5) / parts, h = high * (Math.sin(Math.PI * Math.min(1, u * 1.15)) * .75 + .25) * (.9 + .2 * hash(i / 2, seed, 1)), px = -len / 2 + u * len;
         double[] last = null;
         for (int k = 0; k <= 11; k++) {
            double a = Math.PI * 1.3 * k / 11;
            double[] p = v(px + (hash(i, k, seed) - .5) * .3, h * .5 * (1 - Math.cos(a)), h * .42 * (-Math.sin(a) * .55 + (a > 1.2 ? (a - 1.2) * .52 : 0)));
            if (last != null) {
               s.bar(last, p, v(1, 0, 0), 1.25, Math.max(.3, 1.6 - k * .12), k > 8 ? WAVEL : (i + k) % 7 == 0 ? CRUST : WAVE);
            }
            last = p;
         }
         if (hash(i, 9, seed) > .35) {
            s.shard(last, v(last[0], last[1] - 1 - 2.4 * hash(i, 8, seed), last[2] + .3), .5, WAVEL);
         }
      }
   }

   /** Bones a0.. and b0.. (what differs by arrangement), bolt with boltfire, shade (it, before it is fought), t0.. (sand that comes home). */
   private static void hall(SculptProps s) {
      for (int arr = 0; arr < 2; arr++) {
         String of = arr == 0 ? "a" : "b";
         int side = GateD4Pan.side(arr);
         for (int i = 0; i < STAND.length; i++) {
            double[] w = STAND[i];
            s.blocksAt(side * w[0], Math.max(-1, GateD4Pan.dune(arr, side * w[0], w[1]) * .4 - 1.5), w[1], side * w[2]);
            s.bone(of + i, "root", v(0, 0, 0));
            wave(s, w[3], w[4], i + 1);
         }
         // the last bolt of the storm: sand that became stone all the way up
         double bx = side * GateD4Pan.BOLT[0], bz = GateD4Pan.BOLT[1];
         s.blocksAt(bx, 0, bz, 0);
         s.bone(of + "bolt", "root", v(0, 0, 0));
         double[][] p = {{0, 2}, {3, 11}, {-2, 19}, {3, 28}, {-1, 36}, {5, 45}, {1, 53}};
         for (int i = 0; i + 1 < p.length; i++) {
            int k = (i & 1) * 2 - 1;
            GateD4Bodies.tube(s, v(p[i][0], p[i][1], 0), v(p[i + 1][0], p[i + 1][1], 0), 5.4 - i * .55, 4, 2, 200 + i, GateD4Bodies.FULG, null);
            GateD4Bodies.tube(s, v(p[i + 1][0], p[i + 1][1], 0), v(p[i + 1][0] + k * (8 + 5 * hash(i, 3, 3)), p[i + 1][1] - 6 + 8 * hash(i, 4, 3), 1), 2.4, 5, 2.4, 220 + i, GateD4Bodies.FULG, null);
         }
         s.bone(of + "fire", "root", v(0, 0, 0));
         for (int i = 0; i + 1 < p.length; i++) {
            s.limb(v(p[i][0], p[i][1], 3), v(p[i + 1][0], p[i + 1][1], 2.8), .5, GateD4Bodies.SPARK);
         }
         // long tongues of sand at the foot of the dunes, for the end
         for (int i = 0; i < TONGUES; i++) {
            double a = Math.PI * 2 * (i + .5) / TONGUES, r = GateD4Pan.BIG + 2.5, x = Math.sin(a) * r, z = GateD4Pan.MZ + Math.cos(a) * r;
            if (GateD4Pan.out(arr, x, z) < .5) {
               continue;
            }
            s.blocksAt(x, 0, z, Math.toDegrees(a) + 180);
            s.bone(of + "t" + i, "root", v(0, 0, 0));
            for (int k = 0; k < 6; k++) {
               double w = 4.6 - Math.abs(k - 2.5) * .5, off = (hash(i, k, 110) - .5) * 1.2;
               s.bar(v(off, 3.4 - k * .72, -4 + k * 1.7), v(off * .6, 2.8 - k * .62, -2 + k * 1.9), v(1, 0, 0), w * 1.6, .8, k % 2 == 0 ? SANDS : SANDD);
            }
         }
      }
      s.blocksAt(0, 0, 0, 0);
      shade(s, 2.1);
   }
}
