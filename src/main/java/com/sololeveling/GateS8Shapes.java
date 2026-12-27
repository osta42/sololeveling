package com.sololeveling;

import static com.sololeveling.GateS8Bodies.BANDS;
import static com.sololeveling.GateS8Bodies.BOARDS;
import static com.sololeveling.GateS8Bodies.GSTONE;
import static com.sololeveling.GateS8Bodies.GSTONED;
import static com.sololeveling.GateS8Bodies.IRON;
import static com.sololeveling.GateS8Bodies.IROND;
import static com.sololeveling.GateS8Bodies.KEYD;
import static com.sololeveling.GateS8Bodies.KEYG;
import static com.sololeveling.GateS8Bodies.LIGHTS;
import static com.sololeveling.GateS8Bodies.OAKP;
import static com.sololeveling.GateS8Bodies.ROBE;
import static com.sololeveling.GateS8Bodies.ROBED;
import static com.sololeveling.GateS8Bodies.SHEET;
import static com.sololeveling.GateS8Bodies.WHITEP;
import static com.sololeveling.GateS8Bodies.shine;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** What is carved where gates go: the eight doors, what comes out of them, the ring of the first gate. In blocks, from the middle block's middle. */
final class GateS8Shapes {
   static final int KITES = 5, SEGMENTS = 16, LEAVES = 11, DRIFT = 9, PIECES = 40, INNER = 5, OUTER = 9;
   /** Width of one stretch of a wave. */
   static final double SEGMENT = 3.7;
   private static final Mat HULL = mat(Sculpt.PLANK, 0, .1, 0x5a4434, 0x4c392b, 0x67503e), LACQ = mat(Sculpt.METAL, 0, .6, 0x92211f, 0x7e1b1a, 0xa52a27), SEAM = mat(Sculpt.TILE, 0, .5, 0x2d6f70, 0x265f61, 0x357f80), SPRUCE = mat(Sculpt.PLANK, 0, .1, 0x7d5c38, 0x6e5030, 0x8c6942),
      CHERRY = mat(Sculpt.PLANK, 0, .05, 0x5a3a40, 0x4d3137, 0x68454c), FORGE = mat(Sculpt.METAL, 0, .6, 0x3a393f, 0x313036, 0x45444b), SANDS = mat(Sculpt.BRICK, 0, .1, 0xd0aa74, 0xc09b66, 0xdeb984), ASHLAR = mat(Sculpt.BRICK, 0, .1, 0x7f8088, 0x73747c, 0x8d8e96),
      WAVED = mat(Sculpt.CRYSTAL, .18, .9, 0x1c8a90, 0x157a82, 0x2a9ca0), WAVEL = mat(Sculpt.CRYSTAL, .3, 1, 0x4cc4c4, 0x3cb2b4, 0x66d6d2), FOAM = mat(Sculpt.CLOTH, .3, .3, 0xd8f4ee, 0xc0e8e0), HOT = mat(Sculpt.GLOW, 3, 0, 0xff8a30, 0xff7420), STEEL = mat(Sculpt.METAL, .05, 1, 0xb4bac2, 0xa4aab4, 0xc6ccd3),
      PETAL = mat(Sculpt.CLOTH, .15, .05, 0xf2a8c4, 0xe894b4, 0xf9c4d6), LEAFG = mat(Sculpt.CLOTH, 0, .05, 0x5f8a4a, 0x527a40, 0x6e9a56), KITER = mat(Sculpt.CLOTH, .1, 0, 0xe05040, 0xd04436), KITEY = mat(Sculpt.CLOTH, .1, 0, 0xf0c040, 0xe0b034), KITEB = mat(Sculpt.CLOTH, .1, 0, 0x3a8ad0, 0x327cc0),
      GOLDL = mat(Sculpt.GLOW, 4, 0, 0xffd9a0, 0xffe2b4), STRIP = mat(Sculpt.GLOW, 1.6, 0, 0xffe0a0, 0xffd890), CREAM = mat(Sculpt.PLANK, .04, .3, 0xe6dcc6, 0xd8ceb8, 0xf0e8d4), MANE = mat(Sculpt.CLOTH, 0, .05, 0x8a5a34, 0x7a4e2c, 0x9a683e), DARK = mat(Sculpt.CLOTH, 0, 0, 0x120e1a, 0x0f0b16), ROCK = mat(Sculpt.ROCK, 0, .05, 0x4a4754, 0x403d49, 0x55525f),
      STRAW = mat(Sculpt.CLOTH, .02, .02, 0xc99a3c, 0xb78930, 0xdaab4a);
   private static final Mat[] POSTS = {SPRUCE, HULL, ASHLAR, CHERRY, LACQ, SEAM, FORGE, SANDS};
   private static final Mat[] WEDGES = {WHITEP, HULL, LEAFG, PETAL, LACQ, SEAM, FORGE, SANDS};

   private GateS8Shapes() {
   }

   static void carve(String name, SculptProps s) {
      if (GateS8Bodies.carve(name, s)) {
         return;
      }
      s.blocksAt(0, 0, 0, 0);
      switch (name) {
         case "hall" -> hall(s);
         case "ring" -> ring(s);
         case "arch" -> arch(s);
         case "yours" -> yours(s);
         case "little" -> little(s);
         case "rise" -> rise(s);
         case "hammer" -> hammer(s, false);
         case "fall" -> hammer(s, true);
         case "jaws" -> jaws(s);
         case "pane" -> pane(s);
         case "kite" -> kite(s, 1.25, KITER, KITEY, "k");
         case "shears" -> shears(s);
         case "horses" -> horses(s);
         case "sea" -> sea(s);
         case "bud" -> bud(s);
         case "sword" -> sword(s);
         case "beam" -> beam(s);
         case "grip" -> grip(s);
         case "chunk" -> chunk(s);
         case "last" -> last(s);
         default -> {
            if (name.startsWith("door")) {
               door(s, name.charAt(4) - '0');
            }
         }
      }
   }

   private static double w(double x) {
      return x * 16;
   }

   // ---------------------------------------------------------------- what is simply there

   private static void hall(SculptProps s) {
      // horses on both merry-go-rounds, asleep on their poles
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * 2 * k / 4 + .5;
         horse(s, 39 + 3.4 * Math.sin(a), GateS8Place.MID + 1.2 + .6 * (k % 2), 33 + 3.4 * Math.cos(a), 90 + Math.toDegrees(a), .8, k);
      }
      s.blocksAt(0, 0, 0, 0);
      s.bone("far4", "root", v(0, 0, 0));
      for (int k = 0; k < 7; k++) {
         double a = Math.PI * 2 * k / 7;
         horse(s, -23 + 5 * Math.sin(a), 2 + 1.2 + .7 * (k % 2), -86 + 5 * Math.cos(a), 90 + Math.toDegrees(a), 1, k);
      }
      s.bone("near", "root", v(0, 0, 0));
      // the sword that stands on the crossing, and swords in the last wedge
      blade(s, 13, GateS8Place.HIGH, 21, 11, 200, -7);
      s.blocksAt(0, 0, 0, 0);
      s.bone("far7", "root", v(0, 0, 0));
      int put = 0;
      for (int i = 0; put < 26 && i < 200; i++) {
         double x = -26 * hash(i, 1, 71), z = GateS8Place.CZ + 26 * hash(i, 2, 71), r = Math.hypot(x, z - GateS8Place.CZ);
         if (r < 22.6 || r > 27 || GateS8Place.wedge(x, z) != GateS8Place.SWORDS || Math.abs(Math.toDegrees(Math.atan2(-x, z - GateS8Place.CZ)) - 22.5) < 13) {
            continue;
         }
         put++;
         blade(s, x, 0, z, 1.1 + hash(i, 3, 71), 360 * hash(i, 4, 71), 16 * (hash(i, 5, 71) - .5));
      }
      s.bone("near2", "root", v(0, 0, 0));
      // rings of the great clockwork, round nothing any more
      s.blocksAt(-11, GateS8Place.HIGH + 4.5, 30, 0);
      s.ring(v(0, 0, 0), v(.3, 1, .1), 5.6, .3, .3, 22, KEYG, 0);
      s.ring(v(0, 0, 0), v(-.5, 1, .4), 6.6, .2, .2, 22, KEYD, 0);
      // the glass there is left of the hourglass: its ribs
      s.blocksAt(60, GateS8Place.HIGH, -3, 0);
      for (int k = 0; k < 12; k++) {
         double a = Math.PI * 2 * k / 12 + .26;
         double[] last = null;
         for (int i = 0; i <= 8; i++) {
            double t = i / 8.0, r = 5.4 * Math.pow(Math.cos(t * Math.PI / 2 * .92), .6);
            double[] p = v(r * Math.cos(a), .5 + 12.5 * t, r * Math.sin(a));
            if (last != null) {
               s.limb(last, p, .13, mat(Sculpt.GLOW, .5, 0, 0xcfe4ea));
            }
            last = p;
         }
      }
      // a hat on a stake in the wheat
      for (double[] at : new double[][] {{-9, GateS8Place.LOW, 53, 20}, {53, 3, -26, 60}}) {
         if (at[1] > 0) {
            s.blocksAt(0, 0, 0, 0);
            s.bone("far1", "root", v(0, 0, 0));
         }
         s.blocksAt(at[0], at[1], at[2], at[3]);
         s.limb(v(0, -.4, 0), v(.1, 4.6, 0), .28, HULL);
         s.limb(v(-2, 3.4, 0), v(2, 3.6, 0), .22, HULL);
         s.bar(v(0, 3.9, .14), v(0, 1.4, .24), v(1, 0, 0), 1.7, .16, ROBE);
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * .7, 3.6, .05), v(d * 2, 3.2, .08), v(0, 1, 0), .7, .2, ROBED);
            for (int i = 0; i < 3; i++) {
               s.shard(v(d * 1.9, 3.3, .05), v(d * 2.6, 2.9 + i * .3, .1), .16, STRAW);
            }
         }
         s.disc(v(0, 4.6, .1), v(0, .2, 1), .5, .7, 8, STRAW);
         s.disc(v(0, 5, 0), v(.1, 1, 0), 1, .14, 10, HULL);
         s.disc(v(0, 5.3, 0), v(.1, 1, 0), .5, .6, 8, HULL);
      }
      // kites over their hill
      for (int i = 0; i < KITES; i++) {
         s.blocksAt(50 + i * 3.6, 15 + 4 * hash(i, 4, 4), -56 - 5 * hash(i, 5, 4), 0);
         kite(s, 1.7, i % 2 == 0 ? KITER : KITEY, i % 2 == 0 ? KITEY : KITEB, "kite" + i);
         s.tube(v(0, -2.4, .6), v(55 - 50 - i * 3.6 + 1, -11 - 4 * hash(i, 4, 4), 2), 1.2, .09, WHITEP);
      }
      // what drifts past and belongs to nothing
      for (int i = 0; i < DRIFT; i++) {
         double a = Math.PI * 2 * i / DRIFT + .35, r = 44 + 22 * hash(i, 1, 81), x = r * Math.sin(a), y = 8 + 26 * hash(i, 2, 81), z = GateS8Place.CZ + r * Math.cos(a);
         s.blocksAt(0, 0, 0, 0);
         s.bone("drift" + i, "root", v(x, y, z));
         s.blocksAt(x, y, z, 360 * hash(i, 3, 81));
         if (i % 3 == 0) {
            GateS8Bodies.leaf(s, 0, 4, 0, 4, 8, .25, i % 8);
         } else if (i % 3 == 1) {
            for (int k = 0; k < 6; k++) {
               double b = Math.PI * (k + .4) / 7, c = Math.PI * (k + 1.4) / 7;
               s.bar(v(3.6 * Math.cos(b), 3.6 * Math.sin(b), 0), v(3.6 * Math.cos(c), 3.6 * Math.sin(c), 0), v(0, 0, 1), 1.3, 1, k % 2 == 0 ? GSTONE : GSTONED);
            }
         } else {
            for (int k = 0; k < 5; k++) {
               s.box(-2.4 + k * .9, -1 + k * .9, -1.4, -1.2 + k * .9, -.1 + k * .9, 1.4, ASHLAR);
            }
         }
      }
      s.blocksAt(0, 0, 0, 0);
   }

   static void horse(SculptProps s, double x, double y, double z, double turn, double size, int k) {
      s.at(x, y, z, turn, size);
      Mat coat = k % 3 == 0 ? CREAM : k % 3 == 1 ? KEYG : WHITEP, cloth = k % 2 == 0 ? LACQ : GateS8Bodies.BLUEP;
      s.limb(v(0, -20, 0), v(0, 62, 0), 1.6, KEYG);
      s.bar(v(0, 17, -11), v(0, 19, 11), v(1, 0, 0), 8, 9, coat);
      s.box(-4.6, 17, -5, 4.6, 23.6, 5, cloth);
      s.box(-3.4, 23, -4, 3.4, 25, 3, HULL);
      s.limb(v(0, 20, 9), v(0, 31, 15), 5, coat);
      s.bar(v(0, 32, 13), v(0, 27, 23), v(1, 0, 0), 4, 5, coat);
      for (int i = 0; i < 4; i++) {
         s.bar(v(0, 25 + i * 2.6, 9 + i * 1.6), v(0, 23 + i * 2.6, 5.4 + i * 1.6), v(1, 0, 0), 1.6, 2.6, MANE);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.shard(v(d * 1.3, 33, 13), v(d * 1.6, 36.6, 12.4), 1.2, coat);
         s.limb(v(d * 2.6, 15, 9), v(d * 2.6, 10, 16), 2.4, coat);
         s.limb(v(d * 2.6, 10, 16), v(d * 2.6, 5, 12), 1.8, coat);
         s.limb(v(d * 2.6, 15, -9), v(d * 2.6, 8, -13), 2.6, coat);
         s.limb(v(d * 2.6, 8, -13), v(d * 2.6, 3, -19), 1.8, coat);
      }
      s.bar(v(0, 21, -11), v(0, 12, -19), v(1, 0, 0), 2.6, 2, MANE);
   }

   private static void blade(SculptProps s, double x, double y, double z, double high, double turn, double lean) {
      double k = Math.sin(Math.toRadians(lean)), w = high * .09;
      s.blocksAt(x, y, z, turn);
      double[] a = v(-k * .3, -.3, 0), b = v(k * high * .74, high * .74, 0), c = v(k * high, high, 0);
      s.bar(a, b, v(1, 0, 0), w * 1.6, w * .45, STEEL);
      s.bar(v(b[0] - w * 3.2, b[1] + w * 3.2 * k, 0), v(b[0] + w * 3.2, b[1] - w * 3.2 * k, 0), v(0, 0, 1), w * 1.2, w * 1.1, KEYD);
      s.limb(b, c, w * .9, HULL);
      s.disc(c, v(0, 0, 1), w * 1.1, w * 1.2, 7, KEYG);
   }

   private static void kite(SculptProps s, double k, Mat a, Mat b, String bone) {
      s.bone(bone, "root", v(0, 0, 0));
      s.bar(v(0, k * 1.5, 0), v(0, 0, .25 * k), v(1, 0, 0), k * 1.1, .1, a);
      s.bar(v(0, 0, .25 * k), v(0, -k * 1.5, 0), v(1, 0, 0), k * 1.1, .1, b);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * k * .55, k * .8, 0), v(d * k * 1.15, .1 * k, .05), v(0, 1, 0), k * .9, .1, b);
         s.bar(v(d * k * .55, -k * .7, 0), v(d * k * 1.15, .1 * k, .05), v(0, 1, 0), k * .9, .1, a);
      }
      s.limb(v(0, k * 1.6, .1), v(0, -k * 1.6, .1), .12, HULL);
      s.limb(v(-k * 1.2, .1 * k, .1), v(k * 1.2, .1 * k, .1), .12, HULL);
      for (int i = 0; i < 4; i++) {
         s.limb(v((i % 2) * .4 * k, -k * (1.5 + i * .5), 0), v(((i + 1) % 2) * .4 * k, -k * (2 + i * .5), 0), .1, HULL);
         s.box((i % 2) * .4 * k - .3 * k, -k * (1.6 + i * .5), -.06, (i % 2) * .4 * k + .3 * k, -k * (1.45 + i * .5), .06, i % 2 == 0 ? a : b);
      }
   }

   // ---------------------------------------------------------------- doors

   private static void vault(SculptProps s, double half, double spring, double round, double deep, Mat m) {
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * i / 9, b = Math.PI * (i + 1) / 9;
         s.bar(v(half * Math.cos(a), spring + round * Math.sin(a), 0), v(half * Math.cos(b), spring + round * Math.sin(b), 0), v(0, 0, 1), deep * (i == 4 ? 1.35 : 1), deep * (i == 4 ? 1.15 : .82), i % 2 == 0 ? m : GSTONED);
      }
   }

   /** One of the eight: a frame of its own gate's stuff, two leaves that open inwards, and the light behind them. It looks to +z. */
   private static void door(SculptProps s, int kind) {
      Mat m = POSTS[kind];
      s.bone("frame", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 4.8 - .9, -.2, -1, d * 4.8 + .9, 10.5, 1, m);
         s.box(d * 4.8 - 1.3, -.1, -1.4, d * 4.8 + 1.3, 1.4, 1.4, GSTONED);
         s.box(d * 4.8 - 1.1, 5, -1.2, d * 4.8 + 1.1, 5.7, 1.2, GSTONED);
         s.box(d * 4.8 - 1.2, 9.6, -1.3, d * 4.8 + 1.2, 10.8, 1.3, GSTONED);
      }
      vault(s, 4.8, 10.6, 4.3, 2, m);
      s.box(-3.9, 10.5, -.7, 3.9, 11.2, .7, m);
      for (int i = 0; i < 4; i++) {
         double w = 3.9 * Math.cos(Math.asin((i + .5) / 4));
         s.box(-w, 11.2 + i * .85, -.35, w, 12.05 + i * .85, .35, BOARDS[kind]);
      }
      emblem(s, kind);
      s.box(-3.9, -.15, -1.2, 3.9, .1, 1.2, GSTONED);
      s.bone("sheet", "root", v(0, 0, 0));
      s.box(-3.9, .1, -.5, 3.9, 10.5, -.4, shine(LIGHTS[kind], 2.2));
      s.bone("edge", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 3.9 - .1, .1, -.6, d * 3.9 + .1, 10.5, .8, shine(LIGHTS[kind], 4));
      }
      s.box(-3.9, 10.3, -.6, 3.9, 10.5, .8, shine(LIGHTS[kind], 4));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leaf" + GateS8Bodies.side(d), "root", v(d * 3.85, 5, .4));
         GateS8Bodies.leaf(s, d * 1.94, 10.45, .4, 3.8, 10.3, .2, kind);
         s.disc(v(d * .6, 5.2, .85), v(0, 0, 1), .3, .3, 7, KEYG);
         for (double y : new double[] {2, 8.4}) {
            s.limb(v(d * 3.9, y, .6), v(d * 3.9, y + .9, .6), .3, IROND);
         }
      }
      // what is laid over it when a hunter has shut it
      s.bone("bolt", "root", v(0, 5, 1));
      s.box(-4.2, 4.5, .9, 4.2, 5.4, 1.5, IRON);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.6 - .4, 4.2, .8, d * 2.6 + .4, 5.7, 1.7, IROND);
      }
      s.box(-.7, 3.7, 1.1, .7, 5.1, 1.9, KEYG);
   }

   /** The sign over the door: which place it was. */
   private static void emblem(SculptProps s, int kind) {
      double y = 12.6, z = .5;
      switch (kind) {
         case GateS8Place.LAMP -> {
            s.disc(v(0, y, z), v(0, 0, 1), .8, .4, 8, GOLDL);
            for (int i = 0; i < 6; i++) {
               double a = Math.PI * i / 3;
               s.shard(v(Math.cos(a), y + Math.sin(a), z), v(1.7 * Math.cos(a), y + 1.5 * Math.sin(a), z), .3, KEYG);
            }
         }
         case GateS8Place.FIELD -> {
            for (int i = -2; i <= 2; i++) {
               s.limb(v(0, y - 1.3, z), v(i * .7, y + 1 - Math.abs(i) * .3, z), .14, STRAW);
               s.shard(v(i * .6, y + .5 - Math.abs(i) * .3, z), v(i * .9, y + 1.7 - Math.abs(i) * .4, z), .4, STRAW);
            }
         }
         case GateS8Place.WIND -> {
            s.bar(v(0, y + 1.3, z), v(0, y - 1.3, z), v(1, 0, 0), 1, .2, KITER);
            s.bar(v(-1.2, y + .2, z), v(1.2, y + .2, z), v(0, 1, 0), 1, .25, KITEY);
         }
         case GateS8Place.BLOSSOM -> {
            for (int i = 0; i < 5; i++) {
               double a = Math.PI * 2 * i / 5 + .3;
               s.disc(v(.8 * Math.cos(a), y + .8 * Math.sin(a), z), v(0, 0, 1), .55, .25, 7, PETAL);
            }
            s.disc(v(0, y, z + .2), v(0, 0, 1), .4, .3, 6, KEYG);
         }
         case GateS8Place.RIDE -> {
            s.ring(v(0, y, z), v(0, 0, 1), 1.2, .25, .3, 12, KEYG, 0);
            for (int i = 0; i < 4; i++) {
               double a = Math.PI * i / 4;
               s.limb(v(1.2 * Math.cos(a), y + 1.2 * Math.sin(a), z), v(-1.2 * Math.cos(a), y - 1.2 * Math.sin(a), z), .14, CREAM);
            }
         }
         case GateS8Place.SEA -> {
            for (int i = 0; i < 3; i++) {
               s.ring(v(-1.2 + i * 1.2, y - .2, z), v(0, 0, 1), .6, .22, .3, 8, WAVEL, 0);
            }
         }
         case GateS8Place.ANVIL -> {
            s.box(-1.1, y + .1, z - .2, 1.1, y + 1.2, z + .3, FORGE);
            s.box(-.2, y - 1.4, z - .15, .2, y + .2, z + .2, HULL);
            s.box(-1.2, y, z - .1, 1.2, y + .2, z + .4, HOT);
         }
         default -> {
            for (int d = -1; d <= 1; d += 2) {
               s.limb(v(d * 1.3, y - 1.2, z), v(-d * 1, y + 1.3, z + d * .1), .24, STEEL);
               s.limb(v(d * .5 + .4, y - .8 + d * .2, z + .1), v(d * 1.1 - .4, y - .3 - d * .2, z + .1), .2, KEYG);
            }
         }
      }
   }

   /** A frame that stands by itself on a way. One goes through it and is somewhere else. */
   private static void arch(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 3.6 - .6, -1.6, -.7, d * 3.6 + .6, 5.6, .7, GSTONE);
         s.box(d * 3.6 - .9, -1, -1, d * 3.6 + .9, 1, 1, GSTONED);
         s.box(d * 3.6 - .85, 5, -.95, d * 3.6 + .85, 5.8, .95, GSTONED);
         s.box(d * 3 - .06, 0, -.3, d * 3 + .06, 5.6, .3, SHEET);
      }
      vault(s, 3.6, 5.6, 3.4, 1.4, GSTONE);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * i / 9, b = Math.PI * (i + 1) / 9;
         s.bar(v(2.98 * Math.cos(a), 5.6 + 2.78 * Math.sin(a), 0), v(2.98 * Math.cos(b), 5.6 + 2.78 * Math.sin(b), 0), v(0, 0, 1), .6, .1, SHEET);
      }
      s.disc(v(0, 9.1, .9), v(0, 0, 1), .5, .3, 7, KEYG);
      // motes in the opening, which part before whoever comes
      for (int i = 0; i < 10; i++) {
         s.blocksAt(0, 0, 0, 0);
         s.bone("mote" + i, "root", v(-2.4 + .53 * i, 1 + 6 * hash(i, 1, 61), 0));
         double x = -2.4 + .53 * i, y = 1 + 6 * hash(i, 1, 61), q = .07 + .08 * hash(i, 2, 61);
         s.box(x - q, y - q * 3, -q, x + q, y + q * 3, q, SHEET);
      }
   }

   /** The hunters' own door: old wood, and on the other side of it morning. */
   private static void yours(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.1 - .3, 0, -.4, d * 2.1 + .3, 5.2, .4, OAKP);
         s.box(d * 2.1 - .42, 0, -.5, d * 2.1 + .42, .5, .5, HULL);
      }
      s.box(-2.6, 5, -.45, 2.6, 5.7, .45, OAKP);
      s.box(-2.9, 5.6, -.6, 2.9, 5.9, .6, HULL);
      s.box(-2.1, -.12, -.6, 2.1, .06, .6, HULL);
      s.bone("day", "root", v(0, 0, 0));
      s.box(-1.8, .06, -.16, 1.8, 5, -.06, GOLDL);
      s.bone("line", "root", v(0, 0, 0));
      s.box(-1.9, .02, -.2, 1.9, .12, .7, GOLDL);
      s.bone("leaf", "root", v(-1.8, 2.5, .1));
      GateS8Bodies.leaf(s, 0, 5, .1, 3.56, 4.9, .12, 1);
      s.disc(v(1.35, 2.5, .36), v(0, 0, 1), .16, .2, 7, KEYG);
      s.bone("lamp", "root", v(2.6, 3.8, .7));
      s.limb(v(2.2, 4.3, .3), v(2.7, 4.3, .8), .1, IRON);
      s.box(2.45, 3.4, .55, 2.95, 4, 1.05, GOLDL);
      s.box(2.38, 3.95, .48, 3.02, 4.1, 1.12, IRON);
      s.box(2.38, 3.3, .48, 3.02, 3.42, 1.12, IRON);
      // the light it throws before it
      s.bone("floor", "root", v(0, 0, 0));
      for (int i = 0; i < 8; i++) {
         double z = .72 + i * .62, w = 1.75 + i * .1;
         s.box(-w, .015, z, w, .03, z + .5 - i * .055, mat(Sculpt.GLOW, 1.2 - i * .1, 0, i < 3 ? 0xe8b878 : i < 6 ? 0xb88c70 : 0x86686c));
      }
   }

   /** The smallest door here. */
   private static void little(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .62 - .08, 0, -.14, d * .62 + .08, 1.86, .14, WHITEP);
      }
      s.box(-.76, 1.8, -.16, .76, 2, .16, WHITEP);
      s.bone("leaf", "root", v(-.54, .9, 0));
      GateS8Bodies.leaf(s, 0, 1.8, 0, 1.08, 1.8, .06, 2);
      s.disc(v(.36, .86, .12), v(0, 0, 1), .06, .1, 6, KEYG);
      s.bone("within", "root", v(0, 0, 0));
      s.box(-.54, .02, -.1, .54, 1.8, -.07, GOLDL);
      s.bone("mat", "root", v(0, 0, 0));
      s.box(-.6, 0, .4, .6, .05, 1.1, MANE);
      s.box(-.5, .04, .5, .5, .07, 1, STRAW);
      s.box(.95, 0, .1, 1.3, .06, .45, IRON);
      s.box(1, .05, .15, 1.25, .42, .4, GOLDL);
      s.box(.95, .4, .1, 1.3, .48, .45, IRON);
   }

   // ---------------------------------------------------------------- the first gate, and what goes

   /** The ring in the north, a hundred and fifty blocks wide, that was never lit. */
   private static void ring(SculptProps s) {
      for (int i = 0; i < PIECES; i++) {
         if (i == 9 || i == 10 || i == 27) {
            continue;
         }
         double a = Math.PI * 2 * i / PIECES, b = Math.PI * 2 * (i + 1) / PIECES, o = 72 + i % 3 * .8, m = (a + b) / 2;
         s.bone("p" + i, "root", v(o * Math.cos(m), o * Math.sin(m), 0));
         s.bar(v(o * Math.cos(a), o * Math.sin(a), 0), v(o * Math.cos(b), o * Math.sin(b), 0), v(0, 0, 1), 12, 9 + i % 2 * 2, i % 2 == 0 ? GSTONE : GSTONED);
         s.bar(v((o - 5) * Math.cos(a + .03), (o - 5) * Math.sin(a + .03), 0), v((o - 5) * Math.cos(b - .03), (o - 5) * Math.sin(b - .03), 0), v(0, 0, 1), 14, 2, GSTONED);
         if (i % 5 == 0) {
            s.box(o * Math.cos(m) - 2.6, o * Math.sin(m) - 2.6, 5.4, o * Math.cos(m) + 2.6, o * Math.sin(m) + 2.6, 8, SHEET);
         }
      }
   }

   /** The leaves that make the bridge: carved lying where they will lie. */
   private static void rise(SculptProps s) {
      for (int i = 0; i < LEAVES; i++) {
         double z = 13.0 - i * 2 - .5, t = Math.clamp((12.0 - z) / 17.0, 0, 1), y = GateS8Place.HIGH + -GateS8Place.HIGH * t;
         s.bone("leaf" + i, "root", v(0, y, z));
         s.box(-2.5, y - .5, z - 1, 2.5, y - .1, z + 1, BOARDS[i % 8]);
         for (int d = -1; d <= 1; d += 2) {
            s.box(d * 1.9 - .22, y - .55, z - 1.05, d * 1.9 + .22, y - .02, z + 1.05, BANDS[i % 8]);
         }
      }
   }

   private static void chunk(SculptProps s) {
      for (int w = 0; w < 8; w++) {
         s.bone("w" + w, "root", v(0, 0, 0));
         for (int r = 0; r < 3; r++) {
            for (int k = 0; k < 3; k++) {
               double a = Math.toRadians(45 * w + 7.5 + 15 * k), far = 16.6 + r * 4.6, wide = far * Math.toRadians(15) * 1.02;
               double[] at = v(far * Math.sin(a), 0, far * Math.cos(a)), out = v(Math.sin(a), 0, Math.cos(a));
               s.bar(v(at[0] - out[0] * 2.3, -.5, at[2] - out[2] * 2.3), v(at[0] + out[0] * 2.3, -.5, at[2] + out[2] * 2.3), v(Math.cos(a), 0, -Math.sin(a)), wide, 1, WEDGES[w]);
               double h = 2 + 3 * hash(w, r, k);
               s.bar(v(at[0], -1, at[2]), v(at[0], -1 - h, at[2]), v(Math.cos(a), 0, -Math.sin(a)), wide * .86, 3.6, ROCK);
            }
         }
      }
   }

   /** What is left of him: his arch, with the key in it. */
   private static void last(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 11.8 - 2.6, 0, -3.6, d * 11.8 + 2.6, 24, 3.6, GSTONE);
         s.box(d * 11.8 - 3.4, 0, -4.2, d * 11.8 + 3.4, 3, 4.2, GSTONED);
         s.box(d * 11.8 - 3.2, 22.6, -4, d * 11.8 + 3.2, 25, 4, GSTONED);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * i / 9, b = Math.PI * (i + 1) / 9;
         s.bar(v(12 * Math.cos(a), 24.6 + 13.4 * Math.sin(a), 0), v(12 * Math.cos(b), 24.6 + 13.4 * Math.sin(b), 0), v(0, 0, 1), i == 4 ? 9.4 : 7.4, i == 4 ? 6.4 : 4.8, i % 2 == 0 ? GSTONE : GSTONED);
      }
      // the lintel, down now, and the robe round it
      s.bar(v(-34, 3, -9), v(28, 4.4, -13), v(0, 0, 1), 14, 8, GSTONE);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, r = 12 + 7 * hash(i, 1, 91);
         s.bar(v(r * .3 * Math.cos(a), 3 + 4 * hash(i, 2, 91), -4 + r * .2 * Math.sin(a)), v(r * 1.3 * Math.cos(a), .7, r * Math.sin(a)), v(-Math.sin(a), 0, Math.cos(a)), 9, 1.6, i % 2 == 0 ? ROBE : ROBED);
      }
      s.bone("key", "root", v(0, 22, 0));
      s.limb(v(0, 22, -8), v(0, 22, 48), 3, KEYG);
      s.box(-1.4, 13, -7, 1.4, 22, 2, KEYG);
      s.ring(v(0, 22, 55), v(1, 0, 0), 6.6, 2.2, 2.4, 14, KEYG, 0);
      for (int d = -1; d <= 1; d += 2) {
         s.ring(v(0, 22 + d * 8, 46), v(1, 0, 0), 5, 2, 2.2, 12, KEYG, 0);
      }
   }

   // ---------------------------------------------------------------- what comes out of the doors

   /** The great hammer. It hangs; or it is what falls: then its foot is where it strikes, and its shadow lies there before it. */
   private static void hammer(SculptProps s, boolean falls) {
      double k = falls ? .62 : 1;
      s.bone("hammer", "root", v(0, 0, 0));
      s.box(-9 * k, 0, -5.5 * k, 9 * k, 10 * k, 5.5 * k, FORGE);
      for (int d = -1; d <= 1; d += 2) {
         s.box(Math.min(d * 6.4, d * 9.8) * k, 1.2 * k, -6.2 * k, Math.max(d * 6.4, d * 9.8) * k, 9 * k, 6.2 * k, IRON);
         s.box(Math.min(d * 9.4, d * 10.6) * k, 2.2 * k, -4.4 * k, Math.max(d * 9.4, d * 10.6) * k, 8 * k, 4.4 * k, IROND);
      }
      s.box(-9.2 * k, -.35 * k, -5 * k, 9.2 * k, .4 * k, 5 * k, HOT);
      s.box(-2.6 * k, 9.6 * k, -2.6 * k, 2.6 * k, 12 * k, 2.6 * k, IRON);
      s.limb(v(0, 11 * k, 0), v(2 * k, 52 * k, -5 * k), 3.4 * k, HULL);
      for (int i = 0; i < 4; i++) {
         s.limb(v((.3 + i * .36) * k, (16 + i * 8) * k, -(.6 + i) * k), v((.4 + i * .36) * k, (17.6 + i * 8) * k, -(.8 + i) * k), 4 * k, i % 2 == 0 ? IRON : KEYD);
      }
      if (falls) {
         s.bone("shadow", "root", v(0, 0, 0));
         s.disc(v(0, .06, 0), v(0, 1, 0), 5, .05, 14, DARK);
         s.bone("rim", "root", v(0, 0, 0));
         s.ring(v(0, .1, 0), v(0, 1, 0), 5, .3, .08, 26, HOT, 0);
      }
   }

   /** What a hunter takes hold of to shut a great door: a ring that hangs in its light. */
   private static void grip(SculptProps s) {
      s.bone("ring", "root", v(0, 2.1, 0));
      s.ring(v(0, 1.4, 0), v(0, 0, 1), .72, .2, .22, 14, KEYG, 0);
      s.disc(v(0, 2.15, 0), v(0, 0, 1), .34, .34, 8, KEYD);
      s.disc(v(0, 2.15, .16), v(0, 0, 1), .16, .1, 6, SHEET);
      s.bone("glow", "root", v(0, 1.4, 0));
      s.ring(v(0, 1.4, 0), v(0, 0, 1), 1.02, .06, .06, 18, SHEET, 0);
   }

   /** Two door leaves that stand up beside a hunter. */
   private static void jaws(SculptProps s) {
      s.box(-3, -.05, -1.6, 3, .06, 1.6, GSTONED);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("jaw" + GateS8Bodies.side(d), "root", v(d * 2.8, 0, 0));
         s.box(d * 2.8 - .2, -.2, -1.7, d * 2.8 + .2, 4.4, 1.7, BOARDS[d > 0 ? 4 : 2]);
         for (double y : new double[] {.5, 3.4}) {
            s.box(d * 2.8 - .3, y, -1.8, d * 2.8 + .3, y + .5, 1.8, BANDS[d > 0 ? 4 : 2]);
         }
         for (int i = 0; i < 5; i++) {
            s.shard(v(d * 2.6, .9 + i * .7, (i % 2 - .5) * 1.7), v(d * 2.05, .9 + i * .7, (i % 2 - .5) * 1.7), .3, IRON);
         }
         s.disc(v(d * 2.6, 2.2, 1.2), v(1, 0, 0), .2, .4, 6, KEYG);
      }
   }

   /** A window without a wall. */
   private static void pane(SculptProps s) {
      s.bone("window", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .5 - .09, .2, -.12, d * .5 + .09, 1.9, .12, WHITEP);
         s.box(-.62, d > 0 ? 1.85 : .1, -.15, .62, d > 0 ? 2.06 : .3, .18, WHITEP);
      }
      s.box(-.42, .3, -.06, .42, 1.86, -.02, SHEET);
      s.box(-.03, .3, -.03, .03, 1.86, .05, WHITEP);
      s.box(-.42, 1.05, -.03, .42, 1.11, .05, WHITEP);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("shut" + GateS8Bodies.side(d), "root", v(d * .58, 1, .14));
         s.box(Math.min(d * .58, d * .04), .3, .12, Math.max(d * .58, d * .04), 1.86, .2, GateS8Bodies.BLUEP);
      }
   }

   /** Two blades as long as the ground is wide, held at the rim. Closed they lie along +z. */
   private static void shears(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         s.bone("blade" + GateS8Bodies.side(d), "root", v(0, 0, 0));
         s.bar(v(d * .3, .9 + d * .16, -1), v(d * .5, .9 + d * .16, 34), v(1, 0, 0), 1.5, .22, STEEL);
         s.bar(v(d * .5, .9 + d * .16, 34), v(0, .9 + d * .16, 53), v(1, 0, 0), 1.1, .2, STEEL);
         s.bar(v(-d * .32, .9 + d * .16, 0), v(-d * .2, .9 + d * .16, 50), v(1, 0, 0), .2, .3, WHITEP);
         s.limb(v(-d * .2, 1, -.6), v(-d * 1.4, 1, -5), .7, FORGE);
         s.ring(v(-d * 2.2, 1, -7.4), v(0, 1, 0), 2.3, .5, .6, 12, FORGE, 0);
      }
      s.bone("pin", "root", v(0, 0, 0));
      s.disc(v(0, 1.2, 0), v(0, 1, 0), .8, .5, 8, KEYG);
   }

   private static void horses(SculptProps s) {
      for (int ring = 0; ring < 2; ring++) {
         int n = ring == 0 ? INNER : OUTER;
         s.blocksAt(0, 0, 0, 0);
         s.bone("ring" + ring, "root", v(0, 0, 0));
         for (int k = 0; k < n; k++) {
            double a = Math.PI * 2 * k / n, r = ring == 0 ? GateS8Run.NEAR : GateS8Run.WIDE;
            s.blocksAt(0, 0, 0, 0);
            s.bone("h" + ring + k, "ring" + ring, v(r * Math.sin(a), 0, r * Math.cos(a)));
            horse(s, r * Math.sin(a), .55, r * Math.cos(a), Math.toDegrees(a) + (ring == 0 ? 90 : -90), 1.15, k + ring);
         }
      }
   }

   /** A wave as wide as the ground, in stretches; two of them are left out where it lets one through. */
   private static void sea(SculptProps s) {
      for (int i = 0; i < SEGMENTS; i++) {
         double x = (i - (SEGMENTS - 1) / 2.0) * SEGMENT;
         s.bone("s" + i, "root", v(x, 0, 0));
         for (int k = 0; k < 3; k++) {
            double q = x - SEGMENT / 2 + SEGMENT * (k + .5) / 3, h = 3.2 + 1.4 * hash(i, k, 101);
            s.bar(v(q, -.2, -2.6), v(q, h * .7, -.6), v(1, 0, 0), SEGMENT / 3 * 1.08, 1.4, WAVED);
            s.bar(v(q, h * .55, -1), v(q, h, .7), v(1, 0, 0), SEGMENT / 3 * 1.04, .9, WAVEL);
            s.shard(v(q, h - .1, .5), v(q + .4 * (hash(i, k, 102) - .5), h - .6, 1.9), SEGMENT / 3, FOAM);
            s.box(q - .5, -.1, 0, q + .5, .35 + .3 * hash(i, k, 103), 1.2 + hash(i, k, 104), FOAM);
         }
      }
   }

   private static void bud(SculptProps s) {
      s.limb(v(0, -.2, 0), v(.1, 1.1, 0), .26, LEAFG);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i + .4;
         s.bar(v(.2 * Math.cos(a), .1, .2 * Math.sin(a)), v(1.3 * Math.cos(a), .5, 1.3 * Math.sin(a)), v(-Math.sin(a), 0, Math.cos(a)), .6, .1, LEAFG);
      }
      s.bone("bulb", "root", v(.1, 1.1, 0));
      s.box(-.35, 1.2, -.45, .55, 2.2, .45, shine(0xFFC8DC, 2));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.bone("p" + i, "bulb", v(.1 + .3 * Math.cos(a), 1.1, .3 * Math.sin(a)));
         s.bar(v(.1 + .4 * Math.cos(a), 1.1, .4 * Math.sin(a)), v(.1 + .75 * Math.cos(a), 1.9, .75 * Math.sin(a)), v(-Math.sin(a), 0, Math.cos(a)), .85, .14, PETAL);
         s.bar(v(.1 + .75 * Math.cos(a), 1.85, .75 * Math.sin(a)), v(.1 + .2 * Math.cos(a), 2.7, .2 * Math.sin(a)), v(-Math.sin(a), 0, Math.cos(a)), .7, .12, PETAL);
      }
   }

   /** A sword that flies along +z. */
   private static void sword(SculptProps s) {
      s.bone("sword", "root", v(0, 0, 0));
      s.bar(v(0, 0, -.5), v(0, 0, 1.2), v(1, 0, 0), .26, .07, STEEL);
      s.shard(v(0, 0, 1.1), v(0, 0, 1.6), .24, STEEL);
      s.bar(v(-.42, 0, -.5), v(.42, 0, -.5), v(0, 0, 1), .14, .12, KEYG);
      s.limb(v(0, 0, -.5), v(0, 0, -1), .1, HULL);
      s.disc(v(0, 0, -1.05), v(0, 0, 1), .1, .12, 6, KEYG);
      s.box(-.05, .03, -.4, .05, .06, 1.2, shine(0xFFE9B0, 4));
   }

   /** The light of the lamp on the ground, from its door along +z, and a few rays over it. */
   private static void beam(SculptProps s) {
      s.bone("beam", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double z = 1 + i * 6, half = 1.5 + i * .24;
         s.box(-half, .012, z, half, .03, z + 6, STRIP);
      }
      for (int i = 0; i < 6; i++) {
         double x = (i - 2.5) * .28;
         s.limb(v(x * .4, 8 - (i % 2) * .5, .8), v(x * 4.6, .1, 30 + i * 4), .05, STRIP);
      }
      s.disc(v(0, 7.8, .7), v(0, -.2, 1), 1.1, .5, 9, GOLDL);
   }
}
