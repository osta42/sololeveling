package com.sololeveling;

import static com.sololeveling.GateA2Shapes.BARK;
import static com.sololeveling.GateA2Shapes.BIRCH;
import static com.sololeveling.GateA2Shapes.CHERRY;
import static com.sololeveling.GateA2Shapes.CLIPPED;
import static com.sololeveling.GateA2Shapes.EARTH;
import static com.sololeveling.GateA2Shapes.IRONWORK;
import static com.sololeveling.GateA2Shapes.LEAF;
import static com.sololeveling.GateA2Shapes.MOSS;
import static com.sololeveling.GateA2Shapes.PETAL;
import static com.sololeveling.GateA2Shapes.PETALD;
import static com.sololeveling.GateA2Shapes.PETALW;
import static com.sololeveling.GateA2Shapes.ROPE;
import static com.sololeveling.GateA2Shapes.WATER;
import static com.sololeveling.Sculpt.BRASS;
import static com.sololeveling.Sculpt.STEEL;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The gardeners of the Held Blossom, carved, in sixteenths of a block, facing south. Arms that hold something hang straight down here; {@code client.GateA2Moves} lays them on what they hold. */
final class GateA2Bodies {
   private static final Mat SKULL = mat(Sculpt.CLOTH, 0, 0, 0xcfc3a8, 0xbdb196, 0xddd2b8), INK = mat(Sculpt.CLOTH, 0, 0, 0x18141a, 0x120f14), DEEPLIGHT = mat(Sculpt.GLOW, 5, 0, 0xffd890), BANDAGE = mat(Sculpt.CLOTH, 0, 0, 0xf0ece0, 0xe2dccc, 0xfaf7ee),
      HEARTWOOD = mat(Sculpt.PLANK, 0, 0, 0xc49468, 0xb38458, 0xd2a478), RINGS = mat(Sculpt.PLANK, 0, 0, 0x8c5f40, 0x7e5438), VERDIGRIS = mat(Sculpt.METAL, 0, 0, 0x5f9a84, 0x528873, 0x6eaa92), COPPER = mat(Sculpt.METAL, 0, 0, 0xb06a44, 0xa05d3a, 0xc07a52),
      KOIW = mat(Sculpt.CLOTH, 0, 0, 0xf8f4f0, 0xeee8e2, 0xffffff), KOIR = mat(Sculpt.CLOTH, 0.05, 0, 0xe0442c, 0xd03a24, 0xec5638), KOIG = mat(Sculpt.CLOTH, 0.05, 0, 0xf0a83c, 0xe49a30, 0xf8b84e), SILK = mat(Sculpt.CLOTH, 0.15, 0, 0xffe0e0, 0xffd2d6, 0xfff0f0),
      WIRE = mat(Sculpt.METAL, 0, 0, 0x3a3d44, 0x32353b, 0x454850), TUSK = mat(Sculpt.PLANK, 0, 0, 0xd8c49c, 0xc9b48b, 0xe4d2ae), CLIPDARK = mat(Sculpt.CLOTH, 0, 0, 0x33551f, 0x2c4a1a, 0x3b6026), RAG = mat(Sculpt.CLOTH, 0, 0, 0xb8605c, 0xa85450, 0xc66e68);

   private GateA2Bodies() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "orrin" -> orrin(s);
         case "shears" -> shears(s, 0, 0, 0, 1);
         case "grafter" -> grafter(s);
         case "shoot" -> shoot(s);
         case "koi" -> koi(s);
         case "ewer" -> ewer(s);
         case "topiary" -> topiary(s);
         case "espalier" -> espalier(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- Orrin

   /** His arms from the shoulder: how long the upper and the lower are, and where the shoulders are. */
   static final double UPPER = 16, LOWER = 17, SHOULDER_X = 10, SHOULDER_Y = 59, SHOULDER_Z = 1;
   /** The shears: from the brass to the points, and from the brass to the grips. */
   static final double BLADE = 47, GRIP = 15;

   private static void orrin(SculptProps s) {
      s.bone("hip", "root", v(0, 42, 0));
      s.box(-5.6, 38, -4.4, 5.6, 45, 4.4, BARK);
      // the coat: sixteen strips of bark, moss and earth that spread into roots
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, low = 3 * hash(i, 1, 1), rr = 14 + 3 * hash(i, 2, 1), c = Math.cos(a), n = Math.sin(a);
         s.bone("coat" + i / 4, "hip", v(0, 42, 0));
         double[] t = v(c * 5, 43, n * 4), m = v(c * rr * 0.62, 21, n * rr * 0.56), b = v(c * rr, low, n * rr * 0.9), side = v(-n, 0, c);
         Mat one = i % 4 == 0 ? BARK : i % 2 == 0 ? MOSS : EARTH;
         s.bar(t, m, side, 4.4, 1.5, one);
         s.bar(mix(t, m, 0.94), b, side, 5.7, 1.4, one);
         // grass and small leaves on it, a hem of roots under it
         for (int k = 0; k < 3; k++) {
            double[] p = mix(m, b, 0.1 + 0.3 * k + 0.1 * hash(i, k, 7));
            s.bar(v(p[0] * 1.05, p[1] + 1.6, p[2] * 1.05), v(p[0] * 1.2, p[1] - 2.2, p[2] * 1.2), side, 2 + 1.6 * hash(i, k, 8), 0.7, k == 1 && i % 3 == 0 ? PETALD : hash(i, k, 9) > 0.5 ? MOSS : LEAF);
         }
         s.limb(v(c * rr * 0.8, 9, n * rr * 0.72), v(c * (rr + 4), 1.4, n * (rr + 3.4)), 1.7, BARK);
         s.limb(v(c * (rr + 4), 1.4, n * (rr + 3.4)), v(c * (rr + 8), 0.2, n * (rr + 7)), 1.1, BARK);
      }
      s.bone("chest", "hip", v(0, 44, 0));
      s.box(-6, 41, -4.4, 6, 50, 4.4, BARK);
      s.box(-8, 49, -5, 8, 61, 5, EARTH);
      for (int i = 0; i < 9; i++) {
         // roots bind him
         double x = -7 + i * 1.75;
         s.limb(v(x, 62, 4.6), v(x * 0.62, 52, 6.3), 1.5, BARK);
         s.limb(v(x * 0.62, 52, 6.3), v(x * 0.5 + 0.6, 41, 5), 1.3, BARK);
         s.limb(v(x, 62, -4.6), v(x * 0.7, 42, -5.4), 1.5, i % 2 == 0 ? BARK : CHERRY);
      }
      for (int i = 0; i < 4; i++) {
         s.bar(v(-8.4, 45 + i * 4.3, 1), v(8.4, 47 + i * 4.1, 5.8 - 1.6 * (i % 2)), v(0, 1, 0), 1.3, 1.1, i % 2 == 0 ? CHERRY : BARK);
      }
      // one flower behind them
      s.box(-1.2, 53.8, 5.2, 1.2, 56.2, 7.6, BRASS);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5 + 0.3;
         s.bar(v(Math.cos(a) * 0.8, 55 + Math.sin(a) * 0.8, 6.8), v(Math.cos(a) * 3.9, 55 + Math.sin(a) * 3.9, 7.4), v(-Math.sin(a), Math.cos(a), 0), 2.9, 0.6, i % 2 == 0 ? PETAL : PETALW);
      }
      // shoulders of moss leaves
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 7; i++) {
            s.bar(v(side * 4, 64.5 - i * 0.9, -3 + i * 1.2), v(side * (18 - i * 0.9), 56.5 - i * 2.4, -4.5 + i * 1.7), v(0, 0, 1), 5.4, 1.2, i % 3 == 1 ? LEAF : i % 3 == 2 ? PETALD : MOSS);
         }
         for (int i = 0; i < 6; i++) {
            s.limb(v(side * (12 + i), 57 - i * 0.6, -3 + i * 1.3), v(side * (13.5 + i * 1.1), 46 - 3 * hash(i, side, 2), -4 + i * 1.8), 0.7, i % 2 == 0 ? MOSS : LEAF);
         }
      }
      // a cape of twigs down his back
      for (int i = 0; i < 9; i++) {
         double x = -8 + i * 2;
         s.bar(v(x, 62, -5), v(x * 1.35, 34 - 6 * hash(i, 5, 5), -9.4 - 1.6 * hash(i, 6, 5)), v(1, 0, 0), 2.6, 0.9, i % 3 == 0 ? BARK : i % 3 == 1 ? MOSS : EARTH);
      }
      s.bone("neck", "chest", v(0, 60, 0));
      s.limb(v(0, 58, 0), v(0, 66, 1), 5.4, BARK);
      s.limb(v(0, 65, 0.6), v(0, 73, 3), 4.6, CHERRY);
      for (int i = 0; i < 4; i++) {
         double a = i * 1.57 + 0.6;
         s.limb(v(Math.cos(a) * 3, 59, Math.sin(a) * 3), v(Math.cos(a + 1) * 2.4, 72, 2.4 + Math.sin(a + 1) * 2.4), 1.1, BARK);
      }
      // a deer's skull
      s.bone("skull", "neck", v(0, 73, 3));
      s.box(-4.4, 72, -1, 4.4, 79, 6, SKULL);
      s.box(-3.6, 78.4, -0.4, 3.6, 80.4, 5, SKULL);
      s.bar(v(0, 77.6, 3), v(0, 66.6, 17.4), v(1, 0, 0), 5.8, 4.6, SKULL);
      s.bar(v(0, 72.4, 11), v(0, 65, 20), v(1, 0, 0), 3.6, 3.2, SKULL);
      s.bar(v(0, 75.8, 8.6), v(0, 68.4, 18.4), v(1, 0, 0), 1.4, 3, INK);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 3.7 - 1.3, 73.2, 4.6, side * 3.7 + 1.3, 76.8, 8, INK);
         s.box(side * 4 - 0.9, 74.4, 6.2, side * 4 + 1.0 * 0.9, 75.7, 8.2, DEEPLIGHT);
         s.bar(v(side * 3, 78.2, 5.4), v(side * 5.2, 77, 8.4), v(0, 1, 0), 1.2, 1.6, SKULL);
         s.bar(v(side * 1.2, 68, 17.6), v(side * 1.2, 66.6, 19.8), v(1, 0, 0), 0.9, 0.8, INK);
         s.bar(v(side * 4, 78, 0), v(side * 11, 75, -3.4), v(0, 1, 0), 3, 1.1, MOSS);
         for (int i = 0; i < 4; i++) {
            double[] p = mix(v(side * 2.7, 71.6, 8), v(side * 1.7, 66.6, 16.4), i / 3.0);
            s.box(p[0] - 0.4, p[1] - 1.7, p[2] - 0.5, p[0] + 0.4, p[1], p[2] + 0.5, SKULL);
         }
      }
      s.bone("jaw", "skull", v(0, 71.6, 3));
      s.bar(v(0, 71, 3), v(0, 63.8, 15), v(1, 0, 0), 4.4, 1.6, SKULL);
      for (int i = 0; i < 5; i++) {
         s.limb(v(-1.6 + i * 0.8, 66, 11.6), v(-2 + i, 58.5 - 3 * hash(i, 1, 14), 12), 0.7, i % 2 == 0 ? MOSS : LEAF);
      }
      // antlers in flower, wider than his shoulders
      for (int side = -1; side <= 1; side += 2) {
         String mark = side < 0 ? "A" : "B";
         double[][] p = {{3, 79.5, 1}, {10, 90, -3}, {20, 97, -4}, {27, 108, 0}, {25, 121, 4}};
         for (int i = 0; i < 4; i++) {
            double[] a = v(side * p[i][0], p[i][1], p[i][2]), b = v(side * p[i + 1][0], p[i + 1][1], p[i + 1][2]), t = v(b[0] + side * (i % 2 == 0 ? -4 : 9), b[1] + 12 - i, b[2] + 4);
            int joint = Math.max(0, i - 1);
            if (i != 1) {
               s.bone("ant" + mark + joint, joint == 0 ? "skull" : "ant" + mark + (joint - 1), a);
            }
            s.limb(a, b, 3.1 - i * 0.45, BARK);
            s.limb(b, t, 1.7, BARK);
            s.limb(mix(a, b, 0.5), v((a[0] + b[0]) / 2 - side * 3, (a[1] + b[1]) / 2 + 5, b[2] + 5), 1.1, BARK);
            s.bone("bloom" + mark + i, "ant" + mark + joint, b);
            for (int k = 0; k < 30; k++) {
               double[] c = k % 3 == 0 ? b : t;
               double q = 1.4 + 2.2 * hash(k, i, 5), x = c[0] + (hash(k, i, 1) - 0.5) * 12, y = c[1] + (hash(k, i, 2) - 0.4) * 9, z = c[2] + (hash(k, i, 3) - 0.5) * 10;
               s.box(x - q / 2, y - q / 2, z - q / 2, x + q / 2, y + q / 2, z + q / 2, k % 4 == 0 ? PETALD : k % 5 == 0 ? PETALW : PETAL);
            }
            s.bone("ant" + mark + joint, "", null);
         }
      }
      // arms, hanging
      for (int side = -1; side <= 1; side += 2) {
         String mark = side < 0 ? "A" : "B";
         double x = side * SHOULDER_X, y = SHOULDER_Y, z = SHOULDER_Z, e = y - UPPER, w = e - LOWER;
         s.bone("arm" + mark, "chest", v(x, y, z));
         s.limb(v(x, y + 1, z), v(x, e, z), 3.8, BARK);
         s.limb(v(x + 1.4, y, z + 0.8), v(x - 0.8, e + 1, z + 1.6), 1.5, CHERRY);
         s.limb(v(x - 1.3, y - 2, z - 1), v(x + 1, e, z - 1.2), 1.4, MOSS);
         s.bone("fore" + mark, "arm" + mark, v(x, e, z));
         s.disc(v(x, e, z), v(1, 0, 0), 2.6, 3.8, 5, CHERRY);
         s.limb(v(x, e, z), v(x, w + 2, z), 3.1, BARK);
         s.limb(v(x + 1.2, e - 1, z + 1), v(x - 0.4, w + 3, z + 1.2), 1.2, CHERRY);
         for (int i = 0; i < 4; i++) {
            s.bar(v(x + (i - 1.5) * 1.1, e - 1 - i, z - 1.4), v(x + (i - 1.5) * 1.5, e - 9 - 3 * hash(i, side, 3), z - 2.4), v(1, 0, 0), 1.5, 0.5, i % 2 == 0 ? MOSS : LEAF);
         }
         s.bone("hand" + mark, "fore" + mark, v(x, w + 2, z));
         s.box(x - 1.7, w - 0.6, z - 1.5, x + 1.7, w + 2.6, z + 1.5, BARK);
         for (int i = 0; i < 4; i++) {
            double fx = x - 1.6 + i * 1.07;
            s.limb(v(fx, w, z + 1), v(fx + 0.1, w - 2.6, z + 2.2), 0.9, CHERRY);
            s.limb(v(fx + 0.1, w - 2.6, z + 2.2), v(fx, w - 3.8, z + 0.6), 0.8, BARK);
         }
         s.limb(v(x - side * 1.7, w + 1, z), v(x - side * 2.8, w - 1.6, z + 1.8), 0.9, CHERRY);
      }
      // the shears hang from their brass, points down; each blade can go its own way
      s.bone("bladeA", "chest", v(0, 0, 0));
      blade(s, -1);
      s.bone("bladeB", "chest", v(0, 0, 0));
      blade(s, 1);
      s.bone("pivot", "chest", v(0, 0, 0));
      s.disc(v(0, 0, 0), v(0, 0, 1), 3, 3.4, 6, BRASS);
      s.disc(v(0, 0, 1.4), v(0, 0, 1), 1.6, 1.6, 4, Sculpt.OLDBRASS);
      s.bone("splash", "chest", v(0, 0, 0));
      s.shard(v(0, 0, 0), v(0, 2, 0), 0.4, BARK);
   }

   /** One blade with its handle: brass at the origin, its point {@link #BLADE} below, its grip {@link #GRIP} above and to its own side. */
   private static void blade(SculptProps s, int side) {
      double z = side * 0.55;
      // the grip crosses over: the blade that cuts on the one side is held on the other
      s.limb(v(0, 0, z), v(-side * 2.4, GRIP * 0.55, z), 2, BARK);
      s.limb(v(-side * 2.4, GRIP * 0.55, z), v(-side * 4.2, GRIP + 3, z), 2.1, HEARTWOOD);
      s.disc(v(-side * 4.3, GRIP + 3.4, z), v(-side * 0.25, 1, 0), 1.5, 1.2, 4, BRASS);
      for (int k = 0; k < 3; k++) {
         s.disc(v(-side * (2.7 + k * 0.5), GRIP * 0.62 + k * 2.6, z), v(-side * 0.22, 1, 0), 1.35, 0.8, 4, ROPE);
      }
      s.box(-1.9, -4, z - 0.8, 1.9, 2, z + 0.8, STEEL);
      s.bar(v(side * 0.4, -2, z), v(side * 1.5, -BLADE * 0.5, z), v(1, 0, 0), 4.9, 0.8, STEEL);
      s.bar(v(side * 1.5, -BLADE * 0.48, z), v(side * 0.9, -BLADE * 0.8, z), v(1, 0, 0), 4, 0.72, STEEL);
      s.bar(v(side * 0.9, -BLADE * 0.78, z), v(0, -BLADE, z), v(1, 0, 0), 2.2, 0.64, STEEL);
      s.bar(v(side * 3, -4, z), v(side * 3.6, -BLADE * 0.52, z), v(1, 0, 0), 0.7, 1.2, IRONWORK);
      s.bar(v(side * 3.3, -BLADE * 0.5, z), v(side * 1.2, -BLADE * 0.95, z), v(1, 0, 0), 0.6, 1.1, IRONWORK);
   }

   /** The shears alone, closed, lying flat: {@code x, y, z} is their brass. */
   static void shears(SculptProps s, double x, double y, double z, double size) {
      double ox = s.ox, oy = s.oy, oz = s.oz, unit = s.unit;
      if (size == 1) {
         // thrown: open wide, flat in the air, turning about the brass
         for (int side = -1; side <= 1; side += 2) {
            s.bone(side < 0 ? "one" : "two", "root", v(0, 0, 0));
            for (int k = -1; k <= 1; k += 2) {
               double c = Math.cos(0.62) * k, n = Math.sin(0.62) * side * k;
               if (k > 0) {
                  s.bar(v(0, side * 0.5, 0), v(n * 24, side * 0.5, c * 24), v(c, 0, -n), 5, 0.9, STEEL);
                  s.bar(v(n * 23, side * 0.5, c * 23), v(n * 38, side * 0.5, c * 38), v(c, 0, -n), 4, 0.8, STEEL);
                  s.bar(v(n * 37, side * 0.5, c * 37), v(n * BLADE, side * 0.5, c * BLADE), v(c, 0, -n), 2.2, 0.7, STEEL);
               } else {
                  s.limb(v(0, side * 0.5, 0), v(n * (GRIP + 3), side * 0.5, c * (GRIP + 3)), 2.1, HEARTWOOD);
                  s.disc(v(n * (GRIP + 3.4), side * 0.5, c * (GRIP + 3.4)), v(n, 0, c), 1.5, 1.2, 4, BRASS);
               }
            }
         }
         s.bone("brass", "root", v(0, 0, 0));
         s.disc(v(0, 0, 0), v(0, 1, 0), 3, 3.4, 6, BRASS);
      } else {
         for (int side = -1; side <= 1; side += 2) {
            double k = size, t = 0.1 * side;
            s.bar(v(x, y + side * 0.5 * k, z), v(x + t * 40 * k, y + side * 0.5 * k, z + 40 * k), v(1, 0, 0), 4.6 * k, 0.8 * k, STEEL);
            s.bar(v(x + t * 39 * k, y + side * 0.5 * k, z + 39 * k), v(x + t * 40 * k, y + side * 0.5 * k, z + BLADE * k), v(1, 0, 0), 2.4 * k, 0.7 * k, STEEL);
            s.limb(v(x, y + side * 0.5 * k, z), v(x - side * 5 * k, y + side * 0.5 * k, z - (GRIP + 3) * k), 2.1 * k, HEARTWOOD);
         }
         s.disc(v(x, y, z), v(0, 1, 0), 3 * size, 3 * size, 6, BRASS);
      }
      s.ox = ox;
      s.oy = oy;
      s.oz = oz;
      s.unit = unit;
   }

   // ---------------------------------------------------------------- the Grafter

   private static void grafter(SculptProps s) {
      // below, a pale birch
      s.bone("low", "root", v(0, 16, 0));
      s.limb(v(0, 14, 0), v(0.2, 20, 0), 4.6, BIRCH);
      for (int side = -1; side <= 1; side += 2) {
         String mark = side < 0 ? "A" : "B";
         s.bone("leg" + mark, "low", v(side * 1.7, 15, 0));
         s.limb(v(side * 1.5, 16, 0), v(side * 2.6, 8, 1), 2.6, BIRCH);
         s.bone("shin" + mark, "leg" + mark, v(side * 2.6, 8, 1));
         s.limb(v(side * 2.6, 8.4, 1), v(side * 2.4, 0.6, -0.2), 2.1, BIRCH);
         for (int k = 0; k < 4; k++) {
            double a = 0.5 + k * 1.1 - (side < 0 ? 0 : 0.6);
            s.limb(v(side * 2.4, 1, 0), v(side * 2.4 + Math.cos(a) * 3.4, 0.2, Math.sin(a) * 3.8), 0.9, k % 2 == 0 ? BIRCH : BARK);
         }
         s.box(side * 2.6 - 1.4, 4.4, 0.6, side * 2.6 + 1.4, 5, 1.8, INK);
      }
      for (int k = 0; k < 5; k++) {
         s.box(-2.5 + 2.4 * hash(k, 1, 3), 14.6 + k, 2.1, -1 + 2.4 * hash(k, 1, 3), 15 + k, 2.5, INK);
      }
      // the graft: a white bandage, and above it another tree, set on crooked
      s.bone("up", "low", v(0.6, 20, 0));
      for (int k = 0; k < 4; k++) {
         s.disc(v(0.3 + k * 0.12, 19 + k * 0.95, 0), v(0.08 * (k % 2 == 0 ? 1 : -1), 1, 0.06), 3.2, 1.1, 5, BANDAGE);
      }
      s.bar(v(2.8, 21, 1.8), v(4.8, 15.4, 2.8), v(0, 0, 1), 1.3, 0.3, BANDAGE);
      s.limb(v(0.8, 21, 0), v(1.6, 27, -0.6), 4.4, CHERRY);
      s.limb(v(1.6, 26.4, -0.6), v(0.6, 31.6, 0), 5.2, CHERRY);
      s.limb(v(-1.4, 23, 1.6), v(2.4, 30.4, 1.9), 1.1, BARK);
      s.limb(v(2.6, 22.6, -1.4), v(-1.2, 30.8, -1.8), 1.1, BARK);
      // no face: a sawn round with rings
      s.bone("head", "up", v(0.6, 31.4, 0));
      s.limb(v(0.6, 31, 0), v(0.6, 33, 0.5), 2.4, CHERRY);
      s.disc(v(0.6, 35.4, 0.6), v(0, 0.12, 1), 3.4, 3.2, 7, CHERRY);
      s.disc(v(0.6, 35.6, 2.3), v(0, 0.12, 1), 2.8, 0.4, 7, HEARTWOOD);
      s.ring(v(0.6, 35.6, 2.56), v(0, 0.12, 1), 2, 0.3, 0.24, 12, RINGS, 0);
      s.ring(v(0.75, 35.7, 2.56), v(0, 0.12, 1), 1.15, 0.26, 0.24, 10, RINGS, 0);
      s.box(0.55, 35.5, 2.4, 1.0, 35.95, 2.72, RINGS);
      // one twig in flower at the shoulder
      s.bone("twig", "up", v(-3, 30.6, 0));
      s.limb(v(-2, 30, -0.4), v(-5, 35, -1.4), 0.8, BARK);
      s.limb(v(-4, 33.4, -1), v(-6.4, 33.8, 0.4), 0.6, BARK);
      for (int k = 0; k < 9; k++) {
         double x = -5.2 + 3 * (hash(k, 1, 6) - 0.5), y = 35 + 3.6 * (hash(k, 2, 6) - 0.5), z = -0.9 + 3 * (hash(k, 3, 6) - 0.5), q = 0.6 + 0.5 * hash(k, 4, 6);
         s.box(x - q, y - q, z - q, x + q, y + q, z + q, k % 3 == 0 ? PETALD : k % 4 == 0 ? PETALW : PETAL);
      }
      // a hand of twigs, and a billhook
      for (int side = -1; side <= 1; side += 2) {
         String mark = side < 0 ? "A" : "B";
         double x = 0.6 + side * 3.6;
         s.bone("arm" + mark, "up", v(x, 30, 0));
         s.limb(v(x - side, 30.4, 0), v(x + side * 0.9, 23, 0), 1.9, CHERRY);
         s.bone("fore" + mark, "arm" + mark, v(x + side * 0.9, 23, 0));
         s.limb(v(x + side * 0.9, 23.4, 0), v(x + side * 0.7, 15.4, 0.8), 1.6, CHERRY);
         if (side < 0) {
            for (int k = 0; k < 4; k++) {
               s.limb(v(x - 0.7, 15.6, 0.8), v(x - 2 + k * 0.9, 11.4 - 0.7 * (k % 2), 1.6 + 0.4 * k), 0.6, k % 2 == 0 ? CHERRY : BARK);
            }
         } else {
            double hx = x + 0.7;
            s.limb(v(hx, 17.4, 0.8), v(hx, 10, 0.8), 1.5, HEARTWOOD);
            s.disc(v(hx, 10, 0.8), v(0, 1, 0), 1.3, 1.1, 4, Sculpt.OLDBRASS);
            s.bar(v(hx, 10, 0.8), v(hx, 0.6, 1.4), v(0, 0, 1), 3.4, 0.6, STEEL);
            s.bar(v(hx, 1.4, 1.6), v(hx, -2.4, 4.4), v(0, 0, 1), 3, 0.56, STEEL);
            s.bar(v(hx, -2, 4), v(hx, -0.8, 7), v(0, 1, 0), 1.9, 0.5, STEEL);
            s.bar(v(hx, 9, -1), v(hx, 2, -0.6), v(0, 0, 1), 0.6, 0.9, IRONWORK);
         }
      }
   }

   private static void shoot(SculptProps s) {
      s.bone("shoot", "root", v(0, 0, 0));
      s.disc(v(0, 0.4, 0), v(0, 1, 0), 4.4, 1, 6, EARTH);
      double[] a = v(0, 0, 0);
      for (int k = 0; k < 4; k++) {
         double[] b = v(1.4 * Math.sin(k * 1.8 + 1), 3 * (k + 1), 1.2 * Math.cos(k * 1.4));
         s.limb(a, b, 1.5 - k * 0.24, LEAF);
         if (k > 0) {
            for (int side = -1; side <= 1; side += 2) {
               double g = k * 1.3 + (side < 0 ? Math.PI : 0);
               s.bar(b, v(b[0] + Math.cos(g) * 4.6, b[1] + 2.4, b[2] + Math.sin(g) * 4.6), v(-Math.sin(g), 0, Math.cos(g)), 2.6, 0.4, side < 0 ? LEAF : MOSS);
            }
         }
         a = b;
      }
      s.box(a[0] - 1.1, a[1] - 0.4, a[2] - 1.1, a[0] + 1.1, a[1] + 1.9, a[2] + 1.1, PETAL);
      s.box(a[0] - 0.6, a[1] + 1.7, a[2] - 0.6, a[0] + 0.6, a[1] + 2.8, a[2] + 0.6, PETALD);
   }

   // ---------------------------------------------------------------- the Drift Koi

   private static Mat scale(int k, int side) {
      double p = GateA2Garden.noise(k * 1.1, side * 1.7, 2.2, 9);
      return p > 0.62 ? KOIR : p < 0.2 ? KOIG : KOIW;
   }

   private static void koi(SculptProps s) {
      double y = 9;
      s.bone("body", "root", v(0, y, 2));
      double[] half = {2.6, 3.9, 4.6, 4.9, 4.7, 4.1}, tall = {2.8, 4.2, 5, 5.3, 5.1, 4.4};
      for (int k = 0; k < 6; k++) {
         double z = 9.5 - k * 3.3;
         for (int side = -1; side <= 1; side += 2) {
            s.box(side < 0 ? -half[k] : 0, y - tall[k] * 0.55, z - 1.8, side < 0 ? 0 : half[k], y + tall[k] * 0.45, z + 1.8, scale(k, side));
         }
         s.box(-half[k] * 0.62, y + tall[k] * 0.4, z - 1.7, half[k] * 0.62, y + tall[k] * 0.72, z + 1.7, scale(k, 2));
         s.box(-half[k] * 0.62, y - tall[k] * 0.8, z - 1.7, half[k] * 0.62, y - tall[k] * 0.5, z + 1.7, KOIW);
      }
      s.bone("head", "body", v(0, y, 9));
      s.box(-3, y - 2.2, 10, 3, y + 2.3, 14, KOIR);
      s.box(-2.3, y - 2, 13.6, 2.3, y + 1.4, 16.4, KOIW);
      s.box(-1.5, y - 1.7, 16, 1.5, y - 0.2, 17.4, KOIW);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 2.9 - 0.5, y + 0.2, 11.8, side * 2.9 + 0.5, y + 1.6, 13.2, INK);
         s.limb(v(side * 1.4, y - 1.4, 16.4), v(side * 3.4, y - 3.6, 17.6), 0.4, KOIG);
         String mark = side < 0 ? "A" : "B";
         s.bone("fin" + mark, "body", v(side * 3.6, y - 1.6, 6));
         for (int k = 0; k < 5; k++) {
            s.bar(v(side * 3.4, y - 1.8, 6.4 - k * 0.7), v(side * (11 - k * 0.6), y - 3.4 - k * 0.7, 3 - k * 2.9), v(0, 1, 0.2), 0.3, 2.4, k % 2 == 0 ? SILK : KOIW);
         }
      }
      s.bone("dorsal", "body", v(0, y + 3.6, 0));
      for (int k = 0; k < 6; k++) {
         s.bar(v(0, y + 3.2, 5 - k * 2.2), v(0, y + 8.4 - k * 0.7, 1.4 - k * 3.1), v(0, 0, 1), 2.5, 0.35, k % 2 == 0 ? SILK : KOIR);
      }
      // the tail, link by link, and silk behind it
      double z = -8.6;
      for (int k = 0; k < 3; k++) {
         s.bone("tail" + k, k == 0 ? "body" : "tail" + (k - 1), v(0, y, z));
         double w = 3.5 - k * 0.85, h = 3.8 - k * 0.8;
         s.box(-w, y - h * 0.9, z - 4, w, y + h * 0.8, z + 0.5, scale(7 + k, 1));
         s.box(-w * 0.6, y + h * 0.7, z - 3.9, w * 0.6, y + h * 1.05, z + 0.4, scale(7 + k, 2));
         z -= 3.8;
      }
      for (int j = 0; j < 3; j++) {
         s.bone("silk" + j, j == 0 ? "tail2" : "silk" + (j - 1), v(0, y, z - j * 7.4));
         for (int k = 0; k < 7; k++) {
            double t = (k - 3) / 3.0, spread = 3 + j * 3.4, next = 3 + (j + 1) * 3.4;
            if (k == 3 && j > 0) {
               continue;
            }
            s.bar(v(0.4 * t, y + t * spread, z - j * 7.4 + 0.6), v(0.9 * t, y + t * next + 0.6, z - (j + 1) * 7.4 + 1.6 * Math.abs(t)), v(0, 1, 0), 2.3 + j * 0.5, 0.35, k % 3 == 0 ? KOIR : k % 2 == 0 ? SILK : KOIW);
         }
      }
   }

   // ---------------------------------------------------------------- the Ewer

   private static void ewer(SculptProps s) {
      s.bone("body", "root", v(0, 14, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), n = Math.sin(a), low = 0.6 + 1.8 * hash(i, 1, 21);
         s.bone("cape" + i % 3, "body", v(0, 25, 0));
         double[] t = v(c * 3.4, 26, n * 3 - 1), m = v(c * 6, 14, n * 5.6 - 1), b = v(c * 7.6, low, n * 7);
         Mat one = i % 3 == 0 ? CLIPPED : i % 3 == 1 ? MOSS : LEAF;
         s.bar(t, m, v(-n, 0, c), 3.6, 0.9, one);
         s.bar(mix(t, m, 0.94), b, v(-n, 0, c), 4.4, 0.8, one);
         s.bar(v(m[0] * 1.06, m[1] + 1, m[2] * 1.06), v(m[0] * 1.2, m[1] - 3, m[2] * 1.2), v(-n, 0, c), 2.4, 0.5, i % 2 == 0 ? MOSS : LEAF);
      }
      s.bone("back", "body", v(0, 20, -1));
      s.box(-3.4, 14, -3.4, 3.4, 26, 2.6, BARK);
      s.bar(v(0, 22, -4), v(0, 29, 1), v(1, 0, 0), 8.4, 4.6, MOSS);
      for (int side = -1; side <= 1; side += 2) {
         String mark = side < 0 ? "A" : "B";
         s.bone("arm" + mark, "back", v(side * 4, 26, 1));
         s.limb(v(side * 4, 26, 1), v(side * 6.4, 20, 4), 1.8, BARK);
         s.limb(v(side * 6.4, 20, 4), v(side * 3.6, 17.4, 8.4), 1.5, BIRCH);
         for (int k = 0; k < 3; k++) {
            s.limb(v(side * 3.6, 17.4, 8.4), v(side * (2.2 + k * 0.7), 16.2 + 0.5 * k, 10.6), 0.6, BIRCH);
         }
      }
      // for a head a tall can, green with age
      s.bone("can", "back", v(0, 27, 1.6));
      s.limb(v(0, 25.6, 1), v(0, 29, 2.4), 2.6, BARK);
      s.disc(v(0, 32.6, 3), v(0, 1, 0.14), 4.2, 7.4, 7, VERDIGRIS);
      s.disc(v(0, 36.6, 3.5), v(0, 1, 0.14), 4.7, 0.9, 7, COPPER);
      s.disc(v(0, 29, 2.5), v(0, 1, 0.14), 4.6, 0.9, 7, COPPER);
      s.disc(v(0, 36.9, 3.5), v(0, 1, 0.14), 3.7, 0.5, 6, INK);
      s.disc(v(0, 32.4, 3), v(0, 1, 0.14), 4.4, 0.7, 7, COPPER);
      s.limb(v(0, 30.6, 6.2), v(0, 34.6, 13), 1.9, VERDIGRIS);
      s.limb(v(0, 34.6, 13), v(0, 36.6, 17), 1.5, VERDIGRIS);
      s.disc(v(0, 37, 17.8), v(0, 0.35, 1), 2.3, 0.9, 6, COPPER);
      s.disc(v(0, 37.2, 18.3), v(0, 0.35, 1), 1.8, 0.4, 6, INK);
      s.ring(v(0, 34, -3), v(1, 0, 0), 3.8, 0.9, 1.1, 12, COPPER, 0);
      s.limb(v(-3.6, 36.8, 3.4), v(0, 40.4, 3.2), 0.9, COPPER);
      s.limb(v(0, 40.4, 3.2), v(3.6, 36.8, 3.4), 0.9, COPPER);
      for (int k = 0; k < 4; k++) {
         // moss has grown over one shoulder of the can
         s.box(-4.6 + k * 0.7, 30 + k * 1.5, 0.4 + 0.8 * hash(k, 1, 2), -3 + k * 0.7, 31.8 + k * 1.4, 2.8, MOSS);
      }
      // water that stands in the air
      for (int k = 0; k < 8; k++) {
         s.bone("bead" + k, "can", v(0, 37.6 + k * 0.2, 20 + k * 2.4));
         double q = 0.75 - k * 0.05, x = 0.5 * Math.sin(k * 2.2), y = 37.4 - 0.05 * k * k, z = 20 + k * 2.4;
         s.box(x - q, y - q, z - q, x + q, y + q, z + q, WATER);
      }
   }

   // ---------------------------------------------------------------- the Topiary

   private static void topiary(SculptProps s) {
      s.bone("body", "root", v(0, 28, 0));
      // the wire it grew on
      for (int k = 0; k < 6; k++) {
         double z = 18 - k * 8.6, r = k == 0 ? 11 : k == 5 ? 9 : 14;
         s.ring(v(0, 29, z), v(0, 0, 1), r, 0.7, 0.7, 12, WIRE, 0);
      }
      for (int k = 0; k < 6; k++) {
         double a = Math.PI * k / 3 + 0.5;
         s.limb(v(Math.cos(a) * 11, 29 + Math.sin(a) * 11, 18), v(Math.cos(a) * 14, 29 + Math.sin(a) * 14, 0), 0.7, WIRE);
         s.limb(v(Math.cos(a) * 14, 29 + Math.sin(a) * 14, 0), v(Math.cos(a) * 9, 29 + Math.sin(a) * 9, -25), 0.7, WIRE);
      }
      // the leaves: flat sides, every one in line
      int n = 0;
      for (int gx = -3; gx <= 3; gx++) {
         for (int gy = 0; gy < 6; gy++) {
            for (int gz = 0; gz < 10; gz++) {
               double x = gx * 5, y = 16.5 + gy * 5, z = -25 + gz * 5;
               double hx = 18 - (gz == 0 || gz == 9 ? 5 : 0), hy = gz > 6 ? 30 : gz < 2 ? 25 : 28;
               boolean out = Math.abs(x) > hx - 3 || y > 16.5 + hy - (gz > 6 ? 0 : 3) || Math.abs(x) > 12 && (gy == 0 || gy == 5);
               boolean skin = Math.abs(gx) == 3 || gy == 0 || gy == 5 || gz == 0 || gz == 9;
               if (out || !skin || Math.abs(gx) == 3 && (gz == 0 || gz == 9)) {
                  continue;
               }
               if (hash(gx, gy, gz + 40) < 0.07 && Math.abs(gx) == 3) {
                  // a gap: the wire shows
                  continue;
               }
               s.bone(gx > 2 ? "leavesB" : "leaves", "body", null);
               double q = 2.62;
               s.box(x - q, y - q, z - q, x + q, y + q, z + q, hash(gx, gy, gz) > 0.66 ? CLIPDARK : hash(gx, gy, gz) > 0.33 ? CLIPPED : LEAF);
               n++;
            }
         }
      }
      // a crest along his back, clipped like a comb
      s.bone("leaves", "", null);
      for (int k = 0; k < 9; k++) {
         s.box(-1.9, 43, -22 + k * 5, 1.9, 47.6 + (k > 5 ? 2.4 : 0), -18.4 + k * 5, k % 2 == 0 ? CLIPDARK : CLIPPED);
      }
      s.bone("head", "body", v(0, 30, 22));
      s.ring(v(0, 28, 27), v(0, 0, 1), 8, 0.7, 0.7, 10, WIRE, 0);
      s.ring(v(0, 24, 40), v(0, 0, 1), 4.6, 0.7, 0.7, 8, WIRE, 0);
      s.limb(v(6, 28, 24), v(3.6, 24, 41), 0.7, WIRE);
      s.limb(v(-6, 28, 24), v(-3.6, 24, 41), 0.7, WIRE);
      s.bone("mask", "head", v(0, 30, 22));
      for (int gx = -2; gx <= 2; gx++) {
         for (int gy = 0; gy < 4; gy++) {
            for (int gz = 0; gz < 3; gz++) {
               if (Math.abs(gx) != 2 && gy != 0 && gy != 3 && gz != 2) {
                  continue;
               }
               double x = gx * 4.6, y = 20 + gy * 5, z = 25 + gz * 4.6, q = 2.4;
               s.box(x - q, y - q, z - q, x + q, y + q, z + q, hash(gx, gy, gz + 9) > 0.5 ? CLIPPED : CLIPDARK);
            }
         }
      }
      s.box(-6, 18, 35, 6, 29, 41, CLIPPED);
      s.box(-4.6, 18.6, 41, 4.6, 26.6, 46, LEAF);
      s.box(-4.9, 20, 45.6, 4.9, 26, 47.2, CLIPDARK);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 2.2 - 1, 21.6, 47, side * 2.2 + 1, 24, 47.6, INK);
         s.box(side * 7 - 1.4, 30, 37, side * 7 + 1.4, 33, 39.6, INK);
         s.bar(v(side * 8, 38, 26), v(side * 11.4, 46, 22), v(0, 0, 1), 4.4, 2, CLIPDARK);
         // tusks of bare wood
         s.bone("mask", "", null);
         s.limb(v(side * 5, 20, 41), v(side * 9.4, 19, 47), 2.4, TUSK);
         s.limb(v(side * 9.4, 19, 47), v(side * 11, 25, 51), 2, TUSK);
         s.shard(v(side * 11, 24.6, 50.8), v(side * 9.4, 33, 52), 1.7, TUSK);
      }
      for (int i = 0; i < 4; i++) {
         int side = i % 2 == 0 ? -1 : 1;
         double z = i < 2 ? 15 : -18;
         s.bone("leg" + i, "body", v(side * 10, 20, z));
         s.limb(v(side * 10, 20, z), v(side * 10, 0.4, z), 1, WIRE);
         s.limb(v(side * 8, 20, z + 2), v(side * 9, 0.4, z + 1), 0.7, WIRE);
         s.box(side * 10 - 3, 0, z - 3, side * 10 + 3, 2.6, z + 3.6, TUSK);
         s.bone("hoof" + i, "leg" + i, v(side * 10, 20, z));
         for (int k = 0; k < 3; k++) {
            double q = 4 - k * 0.6;
            s.box(side * 10 - q, 13 - k * 5.2, z - q, side * 10 + q, 18.4 - k * 5.2, z + q, k % 2 == 0 ? CLIPPED : CLIPDARK);
         }
      }
      s.bone("tail", "body", v(0, 36, -27));
      s.limb(v(0, 36, -27), v(0, 34, -33), 1, WIRE);
      s.box(-2.6, 30, -37, 2.6, 36, -32, LEAF);
   }

   // ---------------------------------------------------------------- the Espalier

   /** Its arms' heights. */
   static final double[] RAILS = {22, 38, 53, 67};

   private static void espalier(SculptProps s) {
      s.bone("trunk", "root", v(0, 4, 0));
      double[] a = v(0, 0, 0);
      for (int k = 0; k < 6; k++) {
         double[] b = v(0.9 * Math.sin(k * 1.9 + 1), 12.6 * (k + 1), 0.5 * Math.cos(k * 2.3));
         s.limb(a, b, 5.4 - k * 0.55, BARK);
         s.limb(v(a[0] + 1.6, a[1], a[2] + 1), v(b[0] - 1.2, b[1], b[2] + 1.2), 1.2, CHERRY);
         a = b;
      }
      // it walks on four roots, sideways
      for (int i = 0; i < 4; i++) {
         double x = i < 2 ? -1 : 1, z = i % 2 == 0 ? -1 : 1;
         s.bone("root" + i, "trunk", v(x * 1.5, 8, z));
         s.limb(v(x * 1.5, 9, z), v(x * 8, 7, z * 2.6), 2.4, BARK);
         s.limb(v(x * 8, 7, z * 2.6), v(x * 12, 0.4, z * 3.4), 1.9, BARK);
         s.limb(v(x * 12, 0.4, z * 3.4), v(x * 15.4, 0.3, z * 4.4), 1.1, CHERRY);
      }
      // a crown of a knot, with a face nobody carved
      s.bone("top", "trunk", v(0, 70, 0));
      s.disc(v(0, 75, 0.4), v(0, 0, 1), 4.2, 5, 6, BARK);
      s.box(-2.6, 74.4, 2.4, -0.9, 76, 3.3, INK);
      s.box(0.9, 74.6, 2.4, 2.4, 76.2, 3.3, INK);
      s.bar(v(-1.6, 71.8, 2.7), v(1.8, 72.2, 2.7), v(0, 1, 0), 0.8, 0.7, INK);
      for (int k = 0; k < 4; k++) {
         s.shard(v(-3 + k * 2, 78, 0), v(-4.6 + k * 3, 85 - 2 * Math.abs(k - 1.5), 0), 1.2, BARK);
      }
      for (int k = 0; k < 4; k++) {
         double y = RAILS[k], w = 33 - k * 1.8;
         for (int side = -1; side <= 1; side += 2) {
            String mark = (side < 0 ? "A" : "B") + k;
            s.bone("arm" + mark, "trunk", v(side * 2, y, 0));
            s.limb(v(side * 1, y - 1, 0), v(side * 11, y, 0), 3, BARK);
            s.limb(v(side * 11, y, 0), v(side * (w - 12), y + 0.4, 0), 2.6, BARK);
            s.bone("fore" + mark, "arm" + mark, v(side * (w - 12), y, 0));
            s.limb(v(side * (w - 12), y + 0.4, 0), v(side * w, y, 0), 2.3, BARK);
            s.limb(v(side * w, y - 0.6, 0), v(side * w, y + 8.6, 0), 2, BARK);
            s.shard(v(side * w, y + 8, 0), v(side * (w + 0.6), y + 13, 0), 1.6, CHERRY);
            for (int j = 0; j < 2; j++) {
               s.limb(v(side * (w - 5 - j * 4.4), y, 0.4), v(side * (w - 3.4 - j * 4.4), y - 4.4, 1.8), 0.9, CHERRY);
            }
            // the lath it is tied to, still, and the rag
            s.bone("lath" + mark, "arm" + mark, v(side * 14, y, -1.6));
            s.bar(v(side * 3, y + 1.7, -1.8), v(side * (w + 2), y + 1.7, -1.8), v(0, 1, 0), 1.3, 0.7, BIRCH);
            for (int j = 0; j < 2; j++) {
               double x = side * (9 + j * 13);
               s.box(x - 1.2, y - 2, -2.4, x + 1.2, y + 2.6, 2, j == 0 ? RAG : ROPE);
               s.bar(v(x, y - 1.6, 1.8), v(x + side * 1.2, y - 6.4 - 2 * hash(j, k, side), 2.6), v(1, 0, 0), 1.5, 0.35, j == 0 ? RAG : ROPE);
            }
            // the only one in flower
            s.bone("bloom" + mark, "arm" + mark, v(side * 18, y, 0));
            for (int j = 0; j < 11; j++) {
               double x = side * (6 + (w - 6) * hash(j, k, 30 + side)), q = 1.1 + 1.2 * hash(j, k, 31), py = y + 1.6 + 3 * hash(j, k, 32), pz = 2 * (hash(j, k, 33) - 0.4);
               s.box(x - q, py - q * 0.8, pz - q, x + q, py + q * 0.8, pz + q, j % 4 == 0 ? PETALD : j % 3 == 0 ? PETAL : PETALW);
               if (j % 3 == 0) {
                  s.box(x + q * 0.6, py - 1.6, pz - 0.8, x + q * 0.6 + 2, py - 0.8, pz + 0.8, LEAF);
               }
            }
         }
      }
   }
}
