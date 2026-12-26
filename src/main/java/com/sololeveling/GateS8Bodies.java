package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Who lives where gates go, carved: what belongs to doors and was never let in, and the Ostiary. Feet at 0, faces to +z, sixteen units to a block. */
final class GateS8Bodies {
   static final Mat ROBE = mat(Sculpt.CLOTH, 0, .04, 0x2a2342, 0x231d38, 0x332b4f), ROBED = mat(Sculpt.CLOTH, 0, .03, 0x1b1628, 0x161221, 0x211b31), HEM = mat(Sculpt.CLOTH, .14, .1, 0x7a62b8, 0x6b55a4, 0x8a72c8),
      GSTONE = mat(Sculpt.BRICK, 0, .2, 0x625a78, 0x564f6b, 0x70678a), GSTONED = mat(Sculpt.BRICK, 0, .2, 0x413b51, 0x383346, 0x4b455e), KEYG = mat(Sculpt.METAL, .1, 1, 0xc9a24e, 0xb88f40, 0xdcb765), KEYD = mat(Sculpt.METAL, 0, .6, 0x7c6230, 0x6b5428, 0x8d713a),
      SHEET = mat(Sculpt.GLOW, 2.6, 0, 0xa888ff, 0xb79cff, 0x9a78f4), INK = mat(Sculpt.CLOTH, 0, .5, 0x111118, 0x0c0c12), IRON = mat(Sculpt.METAL, 0, .4, 0x4a4d55, 0x40434a, 0x565a63), IROND = mat(Sculpt.METAL, 0, .3, 0x2c2e35, 0x25272d, 0x34363e), RUST = mat(Sculpt.METAL, 0, .3, 0x6e4632, 0x5e3a2a, 0x80543c),
      WHITEP = mat(Sculpt.PLANK, 0, .2, 0xc9c4b8, 0xb9b4a8, 0xd7d2c6), OAKP = mat(Sculpt.PLANK, 0, .1, 0x7a5a34, 0x6b4e2c, 0x89673e), BLUEP = mat(Sculpt.PLANK, 0, .2, 0x3c6f96, 0x336284, 0x487da6), PINKP = mat(Sculpt.PLANK, 0, .1, 0xd898b0, 0xc888a1, 0xe6a9bf), REDLAC = mat(Sculpt.PLANK, 0, .5, 0x9a2420, 0x861d1a, 0xad2e28),
      TEALP = mat(Sculpt.PLANK, 0, .2, 0x2c7a74, 0x246a65, 0x368a83), IRONP = mat(Sculpt.METAL, 0, .5, 0x4a4d55, 0x40434a, 0x565a63), SANDP = mat(Sculpt.PLANK, 0, .2, 0xc09a5c, 0xae8a50, 0xd0aa6c), DARKW = mat(Sculpt.PLANK, 0, .1, 0x3d2c22, 0x33251c, 0x483528), RAG = mat(Sculpt.CLOTH, 0, .02, 0x6f7480, 0x606570, 0x7f8592),
      RAGD = mat(Sculpt.CLOTH, 0, .02, 0x474b57, 0x3d414c, 0x525763), COLD = mat(Sculpt.GLOW, 2.2, 0, 0xc4d4ff, 0xb4c6fa), BRONZE = mat(Sculpt.METAL, .05, .8, 0xa8763a, 0x94662f, 0xbc8948), BRONZED = mat(Sculpt.METAL, 0, .5, 0x64482a, 0x553c22, 0x735434), HIDE = mat(Sculpt.CLOTH, 0, .1, 0x4c4238, 0x40372f, 0x594e43),
      GOLDL = mat(Sculpt.GLOW, 4, 0, 0xffd080), COATS = mat(Sculpt.CLOTH, 0, .04, 0x57483a, 0x4a3d31, 0x655546), SCARF = mat(Sculpt.CLOTH, 0, .04, 0x8a3a34, 0x78312c, 0x9b453e);
   /** The boards and the bands of the eight doors, and the light that comes through each. */
   static final Mat[] BOARDS = {WHITEP, OAKP, BLUEP, PINKP, REDLAC, TEALP, IRONP, SANDP}, BANDS = {KEYD, IRON, WHITEP, WHITEP, KEYG, KEYG, RUST, KEYD};
   static final int[] LIGHTS = {0xFFD070, 0xF0B040, 0x8CD0FF, 0xFFA8C8, 0xFF6A48, 0x48E0D0, 0xFF8030, 0xFFE9B0, 0xA888FF};

   private GateS8Bodies() {
   }

   static boolean carve(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "hasp" -> hasp(s);
         case "draught" -> draught(s);
         case "doorbearer" -> doorbearer(s);
         case "casement" -> casement(s);
         case "portcullis" -> portcullis(s);
         case "knocker" -> knocker(s);
         case "ostiary" -> ostiary(s);
         default -> {
            return false;
         }
      }
      return true;
   }

   static String side(int d) {
      return d > 0 ? "L" : "R";
   }

   static Mat shine(int colour, double glow) {
      return mat(Sculpt.GLOW, glow, 0, colour);
   }

   /** Light in an arch: from its foot to the spring, then its round. */
   static void sheet(Sculpt s, double half, double foot, double spring, double round, double z, double thick, Mat m) {
      s.box(-half, foot, z - thick, half, spring, z + thick, m);
      for (int i = 0; i < 5; i++) {
         double w = half * Math.cos(Math.asin((i + .5) / 5));
         s.box(-w, spring + i * round / 5, z - thick, w, spring + (i + 1) * round / 5, z + thick, m);
      }
   }

   /** A leaf that hangs down from (x, y, z), w wide and h high; its front looks to +z. */
   static void leaf(Sculpt s, double x, double y, double z, double w, double h, double t, int kind) {
      Mat board = BOARDS[kind], band = BANDS[kind];
      s.box(x - w / 2, y - h, z - t, x + w / 2, y, z + t, board);
      for (double[] q : new double[][] {{.05, .12}, {.88, .95}}) {
         s.box(x - w / 2 - w * .03, y - h * q[1], z - t * 1.5, x + w / 2 + w * .03, y - h * q[0], z + t * 1.5, band);
      }
      if (kind % 2 == 0) {
         for (double[] q : new double[][] {{.18, .48}, {.54, .82}}) {
            s.box(x - w * .35, y - h * q[1], z - t * 1.35, x + w * .35, y - h * q[0], z + t * 1.35, band);
            s.box(x - w * .27, y - h * (q[1] - .025), z - t * 1.7, x + w * .27, y - h * (q[0] + .025), z + t * 1.7, board);
         }
      } else {
         for (int i = -1; i <= 1; i++) {
            s.box(x + i * w * .3 - w * .04, y - h * .84, z - t * 1.4, x + i * w * .3 + w * .04, y - h * .16, z + t * 1.4, band);
         }
      }
   }

   // ---------------------------------------------------------------- the Ostiary

   /** Nearly ten blocks: a robe over two pillars, a lintel over the shoulders, wings of doors, and an arch with light in it for a head. */
   static void ostiary(SculptProps s) {
      s.bone("hips", "root", v(0, 84, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 8, 82, 0));
         s.box(d * 9 - 5, 0, -5, d * 9 + 5, 5, 7, GSTONED);
         s.box(d * 9 - 5.6, 0, -5.6, d * 9 + 5.6, 1.6, 7.6, GSTONE);
         s.box(d * 9 - 3.6, 5, -3.6, d * 9 + 3.6, 80, 3.6, GSTONE);
         s.box(d * 9 - 4.4, 24, -4.4, d * 9 + 4.4, 27, 4.4, GSTONED);
         s.bone("front" + side(d), "hips", v(d * 7, 83, 6));
         s.bar(v(d * 7, 84, 7), v(d * 13, 7, 14), v(1, 0, 0), 12, 1.6, ROBE);
         s.bar(v(d * 5, 82, 8.6), v(d * 10, 20, 14), v(1, 0, 0), 2.2, 1.4, ROBED);
         s.bar(v(d * 13, 7.6, 14.3), v(d * 13.3, 3.6, 14.7), v(1, 0, 0), 12.6, 2.2, HEM);
         s.bone("skirt" + side(d), "hips", v(d * 11, 83, 0));
         s.bar(v(d * 11, 84, 0), v(d * 21, 5, 2), v(0, 0, 1), 17, 1.6, ROBED);
         s.bar(v(d * 12, 84, 3), v(d * 22, 5, 7), v(0, 0, 1), 5, 2.4, ROBE);
         s.bar(v(d * 12, 84, -7), v(d * 19, 4, -12), v(1, 0, 0), 15, 1.6, ROBE);
         s.bar(v(d * 20.6, 8, 2), v(d * 21.2, 4, 2), v(0, 0, 1), 17.6, 2.2, HEM);
      }
      s.bone("train", "hips", v(0, 83, -8));
      s.bar(v(0, 84, -9), v(0, 4, -17), v(1, 0, 0), 24, 1.6, ROBED);
      s.bar(v(0, 5, -16.8), v(0, 1.4, -26), v(1, 0, 0), 22, 1.4, ROBE);
      s.bar(v(0, 2, -25), v(0, 1.2, -28), v(1, 0, 0), 22.6, 2, HEM);
      s.bone("body", "hips", v(0, 83, 0));
      s.box(-11, 80, -7, 11, 112, 7, ROBE);
      s.box(-13, 98, -8, 13, 114, 8, ROBED);
      for (int i = 0; i < 4; i++) {
         s.box(-11.6 + i * .3, 86 + i * 3, -7.6, 11.6 - i * .3, 87 + i * 3, 7.6, ROBED);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 6.6, 113, 8.6), v(d * 5, 82, 8.4), v(1, 0, 0), 4, 1, HEM);
         for (int i = 0; i < 4; i++) {
            s.box(d * 5.8 - 1, 87 + i * 6, 8.6, d * 5.8 + 1, 89 + i * 6, 9.6, KEYG);
         }
         s.bone("stole" + side(d), "body", v(d * 5, 82, 8.6));
         s.bar(v(d * 5, 82, 8.8), v(d * 5.4, 42, 13), v(1, 0, 0), 4, 1, HEM);
         s.box(d * 5.4 - 2.6, 38, 12, d * 5.4 + 2.6, 42, 14, KEYG);
      }
      s.disc(v(0, 102, 8.4), v(0, 0, 1), 2.7, 1.2, 8, SHEET);
      s.bar(v(0, 101, 8.4), v(0, 92, 8.4), v(1, 0, 0), 2.6, 1.2, SHEET);
      s.box(-12, 78, -8, 12, 83, 8.6, KEYD);
      s.disc(v(0, 80.5, 9), v(0, 0, 1), 3.4, 1.4, 8, KEYG);
      // the lintel he carries
      s.bone("yoke", "body", v(0, 113, 0));
      s.box(-31, 112, -7, 31, 119, 7, GSTONE);
      s.box(-33, 118, -8, 33, 121, 8, GSTONED);
      for (int i = -4; i <= 4; i++) {
         s.box(i * 6 - 1.2, 110.8, -7.4, i * 6 + 1.2, 112.4, 7.4, GSTONED);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 30 - 4, 107, -8, d * 30 + 4, 121.6, 8, GSTONED);
         s.box(d * 30 - 4.6, 106, -8.6, d * 30 + 4.6, 108, 8.6, GSTONE);
         s.disc(v(d * 30, 114, 8.4), v(0, 0, 1), 2.6, 1, 6, KEYG);
      }
      // the head: an arch with nothing behind it but light
      s.bone("head", "yoke", v(0, 121, 0));
      s.box(-8, 119, -6, 8, 124, 6, ROBED);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 11.8 - 2.6, 121, -3.6, d * 11.8 + 2.6, 137, 3.6, GSTONE);
         s.box(d * 11.8 - 3.4, 120, -4.2, d * 11.8 + 3.4, 123, 4.2, GSTONED);
         s.box(d * 11.8 - 3.2, 135.6, -4, d * 11.8 + 3.2, 138, 4, GSTONED);
         s.box(d * 11.8 - 1, 125, 3.4, d * 11.8 + 1, 133, 4, KEYG);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * i / 9, b = Math.PI * (i + 1) / 9;
         s.bar(v(12 * Math.cos(a), 137.6 + 13.4 * Math.sin(a), 0), v(12 * Math.cos(b), 137.6 + 13.4 * Math.sin(b), 0), v(0, 0, 1), i == 4 ? 9.4 : 7.4, i == 4 ? 6.4 : 4.8, i % 2 == 0 ? GSTONE : GSTONED);
      }
      for (int k = 0; k <= 8; k++) {
         s.bone("face" + k, "head", v(0, 130, 0));
         sheet(s, 9.6, 122, 138, 10.5, 0, .8, shine(LIGHTS[k], 2.6));
      }
      s.bone("dark", "head", v(0, 130, 0));
      sheet(s, 9.6, 122, 138, 10.5, 0, .7, INK);
      s.bone("eye", "head", v(0, 134, 0));
      s.disc(v(0, 136, 1.2), v(0, 0, 1), 2.7, .9, 8, INK);
      s.bar(v(0, 135.4, 1.2), v(0, 127, 1.2), v(1, 0, 0), 2.4, .9, INK);
      // wings: door leaves on hinges. Carved hanging down; the art spreads them
      int[][] kinds = {{2, 7, 6, 4, 1}, {1, 4, 0, 5, 3}};
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 5; i++) {
            double x = d * (20 + 3.4 * i), y = 116 + i * .8, z = -10 - 2.4 * i, l = 62 + 5 * i;
            s.bone("wing" + side(d) + i, "yoke", v(x, y, z));
            s.limb(v(x, y, z), v(x, y - 5, z), 3, KEYD);
            s.disc(v(x, y, z), v(0, 0, 1), 3.2, 3.4, 7, KEYG);
            leaf(s, x, y - 4, z, 15 + i, l - 4, .9, kinds[d > 0 ? 0 : 1][i]);
            s.disc(v(x - d * (5.6 + i * .4), y - l * .5, z + 1.7), v(0, 0, 1), 1.4, 1, 6, KEYG);
         }
      }
      // arms: wide sleeves, and stone hands
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         double[] sh = v(d * 27, 112, 2), el = v(d * 31, 90, 1), ha = v(d * 31, 69, 3);
         s.bone("arm" + q, "yoke", sh);
         s.limb(sh, el, 7.4, ROBE);
         s.limb(mix(sh, el, .1), mix(sh, el, .3), 8.4, ROBED);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, mix(el, ha, .8), 6.2, ROBED);
         s.limb(mix(el, ha, .4), mix(el, ha, .84), 9, ROBE);
         s.limb(mix(el, ha, .8), mix(el, ha, .87), 9.6, HEM);
         s.bar(mix(el, ha, .45), v(ha[0], ha[1] - 5, ha[2] - 9), v(1, 0, 0), 6, 1.4, ROBE);
         s.limb(mix(el, ha, .84), ha, 5, GSTONE);
         s.bone("hand" + q, "fore" + q, ha);
         for (int i = 0; i < 4; i++) {
            s.limb(v(ha[0] - 3 + i * 2, ha[1] + 1, ha[2] + 1), v(ha[0] - 3 + i * 2, ha[1] - 4.6, ha[2] + 3.6), 1.7, GSTONED);
         }
         s.limb(v(ha[0] - d * 3, ha[1] + 1, ha[2]), v(ha[0] - d * 4, ha[1] - 3, ha[2] + 3), 1.8, GSTONED);
      }
      s.bone("key", "handR", v(-31, 68, 6));
      key(s, -31, 0, 6);
      s.bone("keys", "handL", v(31, 66, 6));
      s.ring(v(31, 57, 6), v(0, 0, 1), 9, 1.4, 1.4, 14, KEYG, 0);
      for (int i = 0; i < 8; i++) {
         double a = Math.toRadians(-190 + 200 * i / 7.0), x = 31 + 9 * Math.cos(a), y = 57 + 9 * Math.sin(a);
         s.limb(v(x, y, 6), v(x + (i - 3.5) * .5, y - 9, 6 + i % 2), 1.1, KEYD);
         s.box(x + (i - 3.5) * .5 - .4, y - 9.6, 5, x + (i - 3.5) * .5 + 2.6, y - 6.6, 6.6, BOARDS[i]);
      }
   }

   /** The great key, bit downwards: (x, z) is where its shaft stands. */
   static void key(Sculpt s, double x, double y, double z) {
      s.limb(v(x, y + 4, z), v(x, y + 122, z), 3.2, KEYG);
      for (double h : new double[] {34, 76, 92, 118}) {
         s.limb(v(x, y + h, z), v(x, y + h + 2.6, z), 5, KEYD);
      }
      s.limb(v(x, y, z), v(x, y + 5, z), 4.6, KEYD);
      s.box(x - 1.3, y + 6, z, x + 1.3, y + 30, z + 7, KEYG);
      s.box(x - 1.5, y + 6, z + 6, x + 1.5, y + 12, z + 19, KEYG);
      s.box(x - 1.5, y + 15, z + 6, x + 1.5, y + 21, z + 15, KEYG);
      s.box(x - 1.5, y + 24, z + 6, x + 1.5, y + 30, z + 19, KEYG);
      s.box(x - 1.7, y + 5.4, z + 17, x + 1.7, y + 12.6, z + 19.6, KEYD);
      s.box(x - 1.7, y + 23.4, z + 17, x + 1.7, y + 30.6, z + 19.6, KEYD);
      s.ring(v(x, y + 141, z), v(0, 0, 1), 7.6, 2.4, 2.6, 14, KEYG, 0);
      for (int d = -1; d <= 1; d += 2) {
         s.ring(v(x + d * 9.6, y + 128.6, z), v(0, 0, 1), 6, 2.2, 2.4, 12, KEYG, 0);
      }
      s.disc(v(x, y + 131, z), v(0, 0, 1), 4.4, 3, 8, KEYD);
      s.disc(v(x, y + 131, z + 1.4), v(0, 0, 1), 2, 1.4, 6, SHEET);
   }

   // ---------------------------------------------------------------- the Hasp

   /** A padlock as big as a dog, on four old keys. Its shackle is its jaw. */
   private static void hasp(SculptProps s) {
      s.bone("body", "root", v(0, 7, 0));
      s.box(-5, 5, -5, 5, 13, 5, KEYD);
      s.box(-5.6, 6.4, -4.4, 5.6, 11.6, 4.4, KEYG);
      s.box(-4.4, 5.6, -5.6, 4.4, 12.4, 5.6, KEYG);
      s.box(-5.4, 4.6, -5.4, 5.4, 5.8, 5.4, IROND);
      s.box(-3.6, 12.6, -4.2, 3.6, 13.8, 4.2, KEYD);
      s.disc(v(0, 9.6, 5.9), v(0, 0, 1), 1.7, .7, 7, SHEET);
      s.bar(v(0, 9.4, 5.9), v(0, 6.4, 5.9), v(1, 0, 0), 1.4, .7, SHEET);
      for (int a = -1; a <= 1; a += 2) {
         for (int b = -1; b <= 1; b += 2) {
            s.disc(v(a * 3.8, 8.8 + b * 2.6, 5.7), v(0, 0, 1), .6, .6, 5, IRON);
         }
      }
      // the shackle, over its back and down before its face, with teeth
      s.bone("jaw", "body", v(0, 12, -3));
      for (int d = -1; d <= 1; d += 2) {
         double[] last = v(d * 3, 12, -3);
         for (int i = 1; i <= 6; i++) {
            double a = Math.PI * i / 6;
            double[] to = v(d * 3, 13 + 6 * Math.sin(a), -3 + 6.4 * (1 - Math.cos(a)));
            s.limb(last, to, 1.8, IRON);
            last = to;
         }
         s.shard(last, v(d * 2.6, 8.4, 10.4), 1.7, IRON);
      }
      s.limb(v(-3, 18.6, 3.4), v(3, 18.6, 3.4), 1.6, IRON);
      for (int i = -1; i <= 1; i++) {
         s.shard(v(i * 1.7, 13.4, 9.4), v(i * 1.6, 10.6, 10), 1, IRON);
      }
      s.limb(v(-3, 13.6, 9.6), v(3, 13.6, 9.6), 1.3, IRON);
      for (int i = 0; i < 4; i++) {
         int d = i % 2 == 0 ? -1 : 1, f = i < 2 ? 1 : -1;
         s.bone("leg" + i, "body", v(d * 4.4, 6, f * 3.6));
         s.limb(v(d * 4.4, 6.4, f * 3.6), v(d * 6.8, 1, f * 5), 1.2, KEYD);
         s.ring(v(d * 4.8, 6.6, f * 3.8), v(d, .3, 0), 1.7, .7, .7, 7, KEYD, 0);
         s.box(d * 6.8 - (d > 0 ? 0 : 2.6), 0, f * 5 - .5, d * 6.8 + (d > 0 ? 2.6 : 0), 1, f * 5 + .5, KEYG);
         s.box(d * 6.4 - (d > 0 ? 0 : 1.8), 1.7, f * 4.8 - .5, d * 6.4 + (d > 0 ? 1.8 : 0), 2.5, f * 4.8 + .5, KEYG);
      }
   }

   // ---------------------------------------------------------------- the Draught

   /** What comes in under the door: strips of grey stuff that hang from nothing, and a cold light behind them. */
   private static void draught(SculptProps s) {
      s.bone("body", "root", v(0, 18, 0));
      s.box(-2.4, 14, -1, 2.4, 25, .4, COLD);
      s.box(-1.4, 6, -.8, 1.4, 14, .2, COLD);
      for (int i = 0; i < 7; i++) {
         double x = -6 + i * 2, low = 1 + 5 * hash(i, 1, 41);
         s.bone("rag" + i, "body", v(x, 26, 0));
         double[] a = v(x, 27, 1.2 - Math.abs(i - 3) * .5), b = v(x * 1.12, 16, 2 - Math.abs(i - 3) * .6), c = v(x * 1.3, low, 1 + 1.4 * hash(i, 2, 41));
         s.bar(a, b, v(1, 0, 0), 2.7, .7, i % 2 == 0 ? RAG : RAGD);
         s.bar(b, c, v(1, 0, 0), 2.4, .6, i % 2 == 0 ? RAG : RAGD);
         s.shard(c, v(c[0], c[1] - 1.6, c[2] + .4), 1.6, RAGD);
      }
      for (int i = 0; i < 5; i++) {
         double x = -4.6 + i * 2.3;
         s.bar(v(x, 27, -1.6), v(x * 1.3, 4 + 4 * hash(i, 3, 41), -3.4), v(1, 0, 0), 2.6, .6, i % 2 == 0 ? RAGD : RAG);
      }
      s.bone("head", "body", v(0, 26, 0));
      s.box(-4.4, 25, -3, 4.4, 27.4, 2.4, RAGD);
      s.bar(v(0, 26, -2.6), v(0, 34, -1), v(1, 0, 0), 9, 1.4, RAG);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 4.4, 26, -.6), v(d * 3.4, 34, .2), v(0, 0, 1), 5, 1.2, RAG);
         s.bar(v(d * 3.2, 33.6, 1), v(d * 4.6, 27, 3.6), v(1, 0, 0), 2, 1, RAGD);
      }
      s.box(-3.4, 33.4, -2.4, 3.4, 35, 3, RAG);
      s.bar(v(0, 34.4, -1), v(0, 36.6, -6), v(1, 0, 0), 4, 1.2, RAGD);
      s.box(-2.8, 27.4, -.8, 2.8, 33, -.2, INK);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.5 - .6, 30, -.3, d * 1.5 + .6, 30.7, .3, COLD);
         s.bone("arm" + side(d), "body", v(d * 6, 24.6, 0));
         s.bar(v(d * 6, 25, 0), v(d * 9, 14, 2), v(0, 0, 1), 3, 1, RAG);
         s.bar(v(d * 7, 22, -.6), v(d * 10, 10, -.6), v(0, 0, 1), 2.4, .8, RAGD);
         for (int i = -1; i <= 1; i++) {
            s.shard(v(d * 9, 14.4, 2 + i * 1.1), v(d * 10, 6 + Math.abs(i), 3.4 + i * 1.7), 1, COLD);
         }
      }
   }

   // ---------------------------------------------------------------- the Doorbearer

   /** A traveller bent under everything, who holds their own front door before them. Something lives behind it. */
   private static void doorbearer(SculptProps s) {
      s.bone("hips", "root", v(0, 15, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 3.4, 15, 0));
         s.limb(v(d * 3.4, 15.6, 0), v(d * 3.8, 8, 1), 4, COATS);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 3.8, 8, 1));
         s.limb(v(d * 3.8, 8.4, 1), v(d * 3.8, 1, 0), 3.4, HIDE);
         s.box(d * 3.8 - 2, 0, -2, d * 3.8 + 2, 2.4, 4, DARKW);
      }
      s.bone("body", "hips", v(0, 15, 0));
      s.bar(v(0, 14, -.6), v(0, 30, 1.6), v(1, 0, 0), 12, 8, COATS);
      s.bar(v(0, 24, -1), v(0, 32, 1.6), v(1, 0, 0), 14.4, 9.4, HIDE);
      s.box(-6.4, 14.4, -4.6, 6.4, 16.4, 4, DARKW);
      for (int i = 0; i < 6; i++) {
         double x = -5.5 + i * 2.2;
         s.bar(v(x, 15, i % 2 == 0 ? 3.6 : -4), v(x * 1.2, 8 - 2 * hash(i, 1, 9), i % 2 == 0 ? 4.6 : -5), v(1, 0, 0), 2.5, .8, i % 2 == 0 ? COATS : HIDE);
      }
      // the bundle on the back: a rolled rug, a chair, a pot
      s.bone("pack", "body", v(0, 28, -4));
      s.limb(v(-9, 34, -7), v(9, 34, -7), 5, SCARF);
      s.disc(v(-9.2, 34, -7), v(1, 0, 0), 2, .8, 7, WHITEP);
      s.disc(v(9.2, 34, -7), v(1, 0, 0), 2, .8, 7, WHITEP);
      s.box(-5.4, 20, -9.6, 5.4, 31, -4.6, HIDE);
      s.box(-5.8, 24, -10, 5.8, 25.4, -4.4, DARKW);
      for (int a = -1; a <= 1; a += 2) {
         s.limb(v(a * 4, 36, -9), v(a * 4.6, 46, -10.4), 1, OAKP);
         s.limb(v(a * 4, 36, -4.6), v(a * 4.4, 42, -3.6), 1, OAKP);
      }
      s.box(-4.8, 41, -11, 4.8, 42.2, -4, OAKP);
      s.box(-4.8, 44.4, -11, 4.8, 46.4, -10, OAKP);
      s.disc(v(8, 24, -7), v(1, .2, 0), 2.8, 3, 7, IRON);
      s.bone("head", "body", v(0, 31, 2));
      s.box(-3.6, 30, 0, 3.6, 38, 7, COATS);
      s.bar(v(0, 38.6, 6.8), v(0, 36.4, 9), v(1, 0, 0), 8, 1.4, HIDE);
      s.box(-4.2, 36.6, -1, 4.2, 40, 6.6, HIDE);
      s.box(-2.6, 31.6, 6.6, 2.6, 36.4, 7.3, INK);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.3 - .5, 34, 7, d * 1.3 + .5, 34.8, 7.6, SHEET);
      }
      s.box(-4.6, 28.8, -.6, 4.6, 31.4, 7.4, SCARF);
      s.bar(v(-3, 30, 7), v(-4.4, 22, 8), v(1, 0, 0), 2.4, .9, SCARF);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "body", v(d * 7.4, 29, 2));
         s.limb(v(d * 7.4, 29.4, 2), v(d * 8.6, 22, 6), 3.6, COATS);
         s.limb(v(d * 8.6, 22.4, 6), v(d * 7.4, 22, 12), 3, HIDE);
         s.box(d * 7.4 - 1.4, 20.6, 11, d * 7.4 + 1.4, 23.6, 14, COATS);
      }
      // the door, in its frame, with its number and its letter box
      s.bone("door", "body", v(0, 22, 13));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 9 - 1.1, 3, 13, d * 9 + 1.1, 40, 16, GSTONE);
         s.box(d * 9 - 1.6, 3, 12.6, d * 9 + 1.6, 5, 16.4, GSTONED);
      }
      s.box(-10.6, 39.4, 12.6, 10.6, 42.6, 16.4, GSTONED);
      s.box(-8, 2, 13, 8, 3.4, 16, GSTONED);
      s.bone("within", "door", v(0, 22, 14));
      s.box(-7.6, 3.6, 13.6, 7.6, 39, 14, SHEET);
      s.bone("leaf", "door", v(-7.8, 22, 15));
      leaf(s, 0, 39.2, 15.2, 15.6, 35.6, .9, 5);
      s.disc(v(5.6, 20, 16.9), v(0, 0, 1), 1.2, 1.2, 6, KEYG);
      s.box(-2.4, 16, 16.2, 2.4, 17.4, 17, KEYG);
      s.bone("reach", "door", v(0, 20, 13));
      for (int i = 0; i < 5; i++) {
         s.limb(v(0, 20 - i * .3, 13 - i * 7), v(0, 20 - (i + 1) * .3, 6 - i * 7), 4.2 - i * .3, i % 2 == 0 ? ROBED : ROBE);
      }
      for (int i = 0; i < 4; i++) {
         s.limb(v(-2.7 + i * 1.8, 20, 13), v(-4.2 + i * 2.8, 19 - Math.abs(i - 1.5), 20), 1.4, GSTONED);
      }
      s.limb(v(3, 20, 13), v(5, 22, 16), 1.5, GSTONED);
   }

   // ---------------------------------------------------------------- the Casement

   /** A tall window that walks. Its shutters are its arms; what looks out is not in the room behind it. */
   private static void casement(SculptProps s) {
      s.bone("hips", "root", v(0, 16, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 5, 16, 0));
         s.limb(v(d * 5, 16.6, 0), v(d * 6, 8.6, 2.4), 1.8, DARKW);
         s.disc(v(d * 6, 8.6, 2.4), v(1, 0, 0), 1.4, 1.8, 6, KEYD);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 6, 8.6, 2.4));
         s.limb(v(d * 6, 8.8, 2.4), v(d * 6, .6, -.6), 1.5, DARKW);
         s.box(d * 6 - 1, 0, -2, d * 6 + 1, 1, 2.6, KEYD);
      }
      s.bone("body", "hips", v(0, 17, 0));
      s.box(-9, 15, -2.4, 9, 17.6, 3.4, WHITEP);
      s.box(-9.8, 14, -1.6, 9.8, 15.4, 4.4, GSTONE);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 8 - 1.3, 17, -2, d * 8 + 1.3, 40, 2, WHITEP);
      }
      s.box(-9.6, 39.6, -2.4, 9.6, 42.4, 2.6, WHITEP);
      s.bar(v(-9, 42, 0), v(0, 46.4, 0), v(0, 0, 1), 4.6, 1.8, GSTONE);
      s.bar(v(9, 42, 0), v(0, 46.4, 0), v(0, 0, 1), 4.6, 1.8, GSTONE);
      s.disc(v(0, 43.4, 1.8), v(0, 0, 1), 1.5, 1, 7, KEYG);
      s.box(-6.8, 17.4, -1.6, 6.8, 39.8, -1, IROND);
      s.bone("light", "body", v(0, 28, 0));
      s.box(-6.7, 17.6, -.8, 6.7, 39.6, -.2, SHEET);
      s.bone("bars", "body", v(0, 28, 0));
      s.box(-.5, 17.4, -.2, .5, 39.8, .8, WHITEP);
      for (int i = 0; i < 2; i++) {
         s.box(-6.8, 24 + i * 8, -.2, 6.8, 25 + i * 8, .8, WHITEP);
      }
      // curtains, a flower box that has long been dead
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 2; i++) {
            s.bar(v(d * (6 - i * 1.6), 39.6, .6 - i * .3), v(d * (6.6 - i), 20 + i * 5, .8), v(1, 0, 0), 1.9, .6, i == 0 ? HEM : ROBE);
         }
      }
      s.box(-7, 15.6, 3.4, 7, 18.2, 6, DARKW);
      for (int i = 0; i < 6; i++) {
         s.limb(v(-5.5 + i * 2.2, 18, 4.6), v(-6 + i * 2.3 + hash(i, 1, 3), 20.4 + 2 * hash(i, 2, 3), 5.6 + hash(i, 3, 3)), .5, HIDE);
      }
      s.bone("eye", "body", v(0, 30, 0));
      s.disc(v(0, 30, .2), v(0, 0, 1), 2.4, .8, 8, INK);
      s.disc(v(0, 30, .7), v(0, 0, 1), 1, .8, 6, COLD);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("shut" + side(d), "body", v(d * 9.2, 28, 2.4));
         s.box(Math.min(d * 9.2, d * 1.2), 17.6, 2.2, Math.max(d * 9.2, d * 1.2), 39.4, 3.4, BLUEP);
         for (int i = 0; i < 6; i++) {
            s.box(Math.min(d * 8.2, d * 2.2), 19 + i * 3.4, 3.3, Math.max(d * 8.2, d * 2.2), 20.8 + i * 3.4, 4, WHITEP);
         }
         s.box(d * 2.2 - .5, 27, 3.8, d * 2.2 + .5, 30, 4.8, KEYG);
      }
   }

   // ---------------------------------------------------------------- the Portcullis

   /** A bull that is a gatehouse in front: two towers for shoulders, a grille for a chest, horns of drawbar. */
   private static void portcullis(SculptProps s) {
      s.bone("body", "root", v(0, 24, 0));
      s.bar(v(0, 26, -26), v(0, 30, 4), v(1, 0, 0), 20, 17, HIDE);
      s.bar(v(0, 33, -24), v(0, 38, 4), v(1, 0, 0), 14, 8, GSTONED);
      for (int i = 0; i < 6; i++) {
         s.box(-8 + i % 2, 37 + i * .9, -22 + i * 4.4, 8 - i % 2, 41 + i * .9, -19.4 + i * 4.4, i % 2 == 0 ? GSTONE : GSTONED);
      }
      for (int i = 0; i < 5; i++) {
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * 10.4, 34, -20 + i * 5), v(d * 9.4, 19, -19 + i * 5), v(0, 0, 1), 1.6, 1.4, IRON);
         }
      }
      // the gatehouse
      s.bone("house", "body", v(0, 28, 4));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 13 - 4.6, 14, 2, d * 13 + 4.6, 48, 14, GSTONE);
         s.box(d * 13 - 5.2, 12.6, 1.4, d * 13 + 5.2, 15, 14.6, GSTONED);
         s.box(d * 13 - 5.4, 46, 1, d * 13 + 5.4, 49, 15, GSTONED);
         for (int i = 0; i < 4; i++) {
            s.box(d * 13 + (i % 2 == 0 ? -5 : 2), 49, i < 2 ? 1.4 : 11.4, d * 13 + (i % 2 == 0 ? -2 : 5), 52.4, i < 2 ? 4.4 : 14.4, GSTONE);
         }
         s.box(d * 13 - .9, 33, 13.6, d * 13 + .9, 40, 14.5, SHEET);
         s.box(d * 13 - 1.6, 32, 13.4, d * 13 + 1.6, 33.2, 14.8, GSTONED);
      }
      s.box(-9, 40, 2, 9, 47, 13, GSTONE);
      s.box(-9.4, 38.6, 1.6, 9.4, 40.6, 13.6, GSTONED);
      s.box(-8.6, 15, 4, 8.6, 39, 5.4, INK);
      s.bone("inside", "house", v(0, 26, 6));
      s.box(-6, 17, 5.2, 6, 37, 6, SHEET);
      // horns: the bar that ought to lie across it
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 8, 44, 13), v(d * 15, 45, 20), 4.4, OAKP);
         s.limb(v(d * 15, 45, 20), v(d * 14, 48, 30), 3.6, OAKP);
         s.limb(v(d * 14.6, 45.4, 21), v(d * 14.4, 46.2, 24), 4.6, IRON);
         s.shard(v(d * 14, 48, 29), v(d * 11, 52, 37), 4, IRON);
      }
      s.disc(v(0, 43.4, 13.4), v(0, 0, 1), 3, 1.4, 8, BRONZE);
      s.ring(v(0, 40.6, 15), v(0, .2, 1), 2.8, .8, .8, 9, BRONZE, 0);
      s.bone("grille", "house", v(0, 38, 10));
      for (int i = 0; i < 6; i++) {
         double x = -7 + i * 2.8;
         s.limb(v(x, 39, 10), v(x, 15, 10), 1.5, IRON);
         s.shard(v(x, 15.6, 10), v(x, 9.6, 10), 2, IRON);
      }
      for (int i = 0; i < 4; i++) {
         s.limb(v(-8.4, 19 + i * 5.4, 10.6), v(8.4, 19 + i * 5.4, 10.6), 1.3, IROND);
      }
      for (int i = 0; i < 4; i++) {
         int d = i % 2 == 0 ? -1 : 1;
         boolean fore = i < 2;
         double z = fore ? 6 : -20;
         s.bone("leg" + i, "body", v(d * 9, fore ? 20 : 24, z));
         s.limb(v(d * 9, fore ? 21 : 27, z), v(d * 10, 10, z + (fore ? 1 : 3)), fore ? 7 : 7.6, HIDE);
         s.box(d * 10 - 4, 12, z - 4 + (fore ? 1 : 3), d * 10 + 4, 15, z + 4 + (fore ? 1 : 3), IRON);
         s.bone("shank" + i, "leg" + i, v(d * 10, 10, z + (fore ? 1 : 3)));
         s.limb(v(d * 10, 11, z + (fore ? 1 : 3)), v(d * 10, 2, z), 5.4, GSTONED);
         s.box(d * 10 - 4, 0, z - 4, d * 10 + 4, 3.4, z + 5, IROND);
      }
      s.bone("tail", "body", v(0, 30, -26));
      double[] at = v(0, 31, -26);
      for (int i = 0; i < 6; i++) {
         double[] to = v(0, 29 - i * 3.6, -28 - i * 1.3);
         s.ring(mix(at, to, .5), i % 2 == 0 ? v(1, 0, 0) : v(0, 0, 1), 1.9, .8, .8, 7, IRON, 0);
         at = to;
      }
      s.box(-2.4, 3.6, -37.4, 2.4, 8.6, -33, IROND);
   }

   // ---------------------------------------------------------------- the Knocker

   /** A door that walks, and on it a face of bronze with a ring in its mouth as big as a wheel. */
   private static void knocker(SculptProps s) {
      s.bone("hips", "root", v(0, 16, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 8, 16, 0));
         s.box(d * 8 - 4, 6, -4.4, d * 8 + 4, 17, 4.4, GSTONE);
         s.box(d * 8 - 4.6, 10, -5, d * 8 + 4.6, 12, 5, GSTONED);
         s.box(d * 8 - 5.2, 0, -5.6, d * 8 + 5.2, 6.4, 8, GSTONED);
         for (int i = -1; i <= 1; i++) {
            s.box(d * 8 + i * 3.4 - 1.3, 0, 7.4, d * 8 + i * 3.4 + 1.3, 3, 10.4, GSTONE);
         }
      }
      s.bone("body", "hips", v(0, 17, 0));
      s.box(-15, 15, -4, 15, 54, 3, DARKW);
      for (int i = -3; i <= 3; i++) {
         s.box(i * 4.2 - 1.9, 16, 2.6, i * 4.2 + 1.9, 54, 4, i % 2 == 0 ? OAKP : DARKW);
      }
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * i / 5, b = Math.PI * (i + 1) / 5;
         s.bar(v(15 * Math.cos(a), 54 + 7 * Math.sin(a), 0), v(15 * Math.cos(b), 54 + 7 * Math.sin(b), 0), v(0, 0, 1), 8.6, 3, i % 2 == 0 ? GSTONE : GSTONED);
      }
      s.box(-13, 54, -3, 13, 57, 3, DARKW);
      s.box(-9, 56.6, -3, 9, 60, 3, DARKW);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 16 - 1.8, 14, -5, d * 16 + 1.8, 55, 5, GSTONE);
         s.box(d * 16 - 2.4, 32, -5.6, d * 16 + 2.4, 35, 5.6, GSTONED);
      }
      for (double y : new double[] {20, 48}) {
         s.box(-14.6, y, 3.6, 14.6, y + 3.6, 5, IRON);
         for (int i = -3; i <= 3; i++) {
            s.disc(v(i * 4.2, y + 1.8, 5.2), v(0, 0, 1), .9, .9, 6, IROND);
         }
      }
      // the face
      s.bone("face", "body", v(0, 37, 4));
      s.disc(v(0, 38, 5.6), v(0, 0, 1), 10.4, 2.4, 12, BRONZED);
      s.disc(v(0, 38, 7), v(0, 0, 1), 8.8, 2.4, 12, BRONZE);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14;
         s.shard(v(8.6 * Math.cos(a), 38 + 8.6 * Math.sin(a), 6.6), v(13.4 * Math.cos(a + .16), 38 + 13.4 * Math.sin(a + .16), 5.4), 3, i % 2 == 0 ? BRONZE : BRONZED);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 1.4, 42.6, 8.8), v(d * 6.4, 44.6, 8), v(0, 0, 1), 2.2, 1.6, BRONZED);
         s.box(d * 3.8 - 1.3, 39.8, 8, d * 3.8 + 1.3, 41.2, 8.8, GOLDL);
         s.disc(v(d * 4.6, 35, 8.2), v(0, 0, 1), 2.6, 2, 7, BRONZE);
      }
      s.bar(v(0, 42.4, 8.6), v(0, 36.6, 11), v(1, 0, 0), 2.8, 2.6, BRONZE);
      s.box(-3.6, 30.6, 7, 3.6, 34, 10.6, INK);
      s.box(-4.2, 33.6, 7, 4.2, 35.2, 11.4, BRONZED);
      s.bone("jaw", "face", v(0, 31.6, 7));
      s.box(-3.8, 28.4, 7, 3.8, 31, 11, BRONZE);
      s.bone("ring", "face", v(0, 32.6, 11));
      s.ring(v(0, 23.4, 12), v(0, 0, 1), 9.4, 2.8, 2.8, 16, BRONZE, 0);
      s.box(-3.4, 11.8, 9.8, 3.4, 16.4, 14.6, BRONZED);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "body", v(d * 17.4, 47, 0));
         s.limb(v(d * 17.4, 48, 0), v(d * 21, 34, 2), 5.4, GSTONE);
         s.box(d * 21 - 3.4, 32, -1.4, d * 21 + 3.4, 35.4, 5.4, IRON);
         s.limb(v(d * 21, 33, 2), v(d * 20.4, 20, 7), 6.4, GSTONED);
         s.box(d * 20.4 - 4.4, 12, 3.6, d * 20.4 + 4.4, 20.6, 11.4, GSTONE);
         for (int i = -1; i <= 1; i++) {
            s.box(d * 20.4 + i * 3 - 1.2, 11, 10, d * 20.4 + i * 3 + 1.2, 17, 13, GSTONED);
         }
      }
      // its own little door, low down, out of which others come
      s.bone("hatch", "body", v(-4.6, 24, 4.4));
      s.box(-4.4, 16.4, 4.2, 4.4, 30, 5, INK);
      s.box(-4.6, 16.2, 4.8, 4.6, 30.2, 6, REDLAC);
      s.box(-3.4, 18, 5.6, 3.4, 23, 6.5, OAKP);
      s.box(-3.4, 24, 5.6, 3.4, 29, 6.5, OAKP);
   }
}
