import java.io.File;

/**
 * Concept art for gate b5, The Foundling Moon (docs/gates/b5-foundling-moon.md). The bodies are those of GateB5Bodies; the Moon Priest is the pack's and is not drawn.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptB5.java
 * java -cp <tmp> GateConceptB5 docs/shots/gates/worlds/b5-foundling-moon.png <scale> <samples>
 */
public class GateConceptB5 extends GateConcept {
   static final Mat GRASS = mat(ROCK, 0, .02, 0x4c6c62, 0x43625a, 0x56766c), EARTH = mat(ROCK, 0, .02, 0x4a4a54, 0x41414c, 0x55555f), DUST = mat(ROCK, .03, .05, 0xc8d0e0, 0xb8c0d2, 0xd6deec), SKIN = mat(ROCK, .20, .05, 0xdfe6f4, 0xcfd8ea, 0xeef3fc), SEA = mat(ROCK, .12, .05, 0xa4aec6, 0x98a2bc), INNER = mat(GLOW, 1.5, 0, 0xdcecff, 0xcadfff), DARKIN = mat(ROCK, .1, .1, 0x8d98b6, 0x7f8aa8), SLAT = mat(PLANK, 0, .1, 0xb8ab90, 0xa89c82), GAP = mat(PLANK, 0, .1, 0x2f2a30), ROPE = mat(CLOTH, .02, .05, 0xc6b894, 0xb4a684), ROOF = mat(TILE, 0, .2, 0x3a4256, 0x323a4c), WALL = mat(PLANK, 0, .05, 0xb9b4b4, 0xaaa6a8), WARM = mat(GLOW, 3, 0, 0xffc890), NEEDLE = mat(CLOTH, 0, 0, 0x2c4a4c, 0x254244, 0x345456), HILL = mat(ROCK, 0, 0, 0x3c4a68, 0x36435f), CORAL = mat(GLOW, 3, 0, 0xff6a3c);

   void bone(String n, String p, double[] at) {
   }

   static final Mat WOOL = mat(CLOTH, .10, 0, 0xe6edf8, 0xd6e0f0, 0xf4f8ff), WOOLD = mat(CLOTH, .06, 0, 0xb4c2dc, 0xa6b4d0, 0xc2cfe6), HIDE = mat(CLOTH, 0, .1, 0x3a4264, 0x323a5a, 0x444e72), HIDED = mat(CLOTH, 0, .1, 0x262c46, 0x20263e), HORN = mat(METAL, .3, .8, 0xd8e2f4, 0xc4d0e8, 0xeaf2ff), LID = mat(GLOW, 1.4, 0, 0xdce8ff),
      LEAD = mat(METAL, 0, .4, 0x545a68, 0x484e5c, 0x626878), LEADD = mat(METAL, 0, .3, 0x343946, 0x2c303c), SACK = mat(CLOTH, 0, .05, 0x9c8c6e, 0x8e7e62, 0xaa9a7c), SACKD = mat(CLOTH, 0, .05, 0x6c604c, 0x60543f), TWINE = mat(CLOTH, 0, .1, 0xcabd9a, 0xbaac8a), INK = mat(CLOTH, 0, .1, 0x1c2034, 0x161a2c),
      WOOD = mat(PLANK, 0, .2, 0xc9b894, 0xb9a884, 0xd6c6a4), WOODD = mat(PLANK, 0, .15, 0x5a4c42, 0x4e4138, 0x66574c), BLUE = mat(CLOTH, .02, .05, 0x5a74a8, 0x4e6698, 0x6884b8), BLUED = mat(CLOTH, 0, .05, 0x2e3d66, 0x26345a, 0x384872), LILAC = mat(CLOTH, .02, .05, 0x8a86b8, 0x7c78aa, 0x9a96c6), MIST = mat(CLOTH, .03, .05, 0x9fb4c8, 0x90a6bc, 0xb0c4d6), LINEN = mat(CLOTH, .05, .05, 0xe8ecf4, 0xd8dee8, 0xf4f7fc), LINEND = mat(CLOTH, .02, .05, 0xb0bacc, 0xa2acc0),
      CHINA = mat(TILE, .06, .7, 0xf2eef0, 0xe8e2e6), BLUSH = mat(CLOTH, .04, .2, 0xe2b8c0), SILVER = mat(METAL, .1, .9, 0xb8c4da, 0xa6b2ca, 0xcad6ea), STAR = mat(GLOW, 2.6, 0, 0xe6f0ff, 0xd4e4ff), MOONL = mat(GLOW, 3, 0, 0xeef4ff), VOID = mat(CLOTH, 0, 0, 0x0c0e18, 0x090b13);

   String side(int d) {
      return d < 0 ? "R" : "L";
   }

   /** A crescent in the plane across z, its back to the left as one looks at it from the south, tips to the right. */
   void crescent(double x, double y, double z, double r, double deep, Mat m) {
      double[] last = null;
      for (int i = 0; i <= 10; i++) {
         double q = Math.toRadians(-118 + 23.6 * i), fat = r * (.12 + .5 * Math.pow(Math.cos(q * .74), 2));
         double[] p = v(x - Math.cos(q) * (r - fat * .5), y + Math.sin(q) * (r - fat * .5), z);
         if (last != null) {
            bar(last, p, v(0, 0, 1), deep, fat, m);
         }
         last = p;
      }
   }

   /** Five points round a middle, facing south. */
   void star(double x, double y, double z, double r, Mat m) {
      for (int i = 0; i < 5; i++) {
         double q = Math.PI * (.5 + .4 * i), c = Math.cos(q), w = Math.sin(q);
         bar(v(x - c * r * .2, y - w * r * .2, z), v(x + c * r * .62, y + w * r * .62, z), v(-w, c, 0), r * .56, r * .34, m);
         bar(v(x + c * r * .5, y + w * r * .5, z), v(x + c * r, y + w * r, z), v(-w, c, 0), r * .26, r * .26, m);
      }
   }

   // ---------------------------------------------------------------- the Woolgather

   /** Out of somebody's counting: a cloud on four thin legs, asleep. 24 high. */
   void woolgather() {
      bone("body", "root", v(0, 12, 0));
      limb(v(0, 12, -7), v(0, 12.4, 7), 9, WOOLD);
      for (int layer = 0; layer < 3; layer++) {
         bone("wool" + layer, "body", v(0, 13, 0));
         for (int i = layer; i < 48; i += 3) {
            double y = 1 - 2 * (i + .5) / 48, q = i * 2.39996, r = Math.sqrt(1 - y * y), h = hash(i, 1, 81), a = 2.1 + 1.5 * h;
            double px = Math.cos(q) * r * 7.4, py = 13.6 + y * 6.2, pz = Math.sin(q) * r * 9.6;
            box(px - a, py - a * .8, pz - a, px + a, py + a * .85, pz + a, y < -.45 ? WOOLD : h > .84 ? WOOLD : WOOL);
            box(px * 1.13 - a * .55, py + y * 1.2 - a * .5, pz * 1.13 - a * .55, px * 1.13 + a * .55, py + y * 1.2 + a * .6, pz * 1.13 + a * .55, WOOL);
         }
      }
      bone("head", "body", v(0, 16, 8.6));
      box(-2.8, 12.6, 8.6, 2.8, 19, 13.4, HIDE);
      box(-2.2, 11.4, 11, 2.2, 15.4, 16.4, HIDE);
      box(-1.6, 11, 12.4, 1.6, 12, 16, HIDED);
      box(-1.1, 13.6, 16.2, 1.1, 14.6, 16.8, HIDED);
      for (int i = 0; i < 5; i++) {
         double h = hash(i, 2, 81);
         box(-3.4 + i * 1.4 - .6, 18 + h, 8 + h, -1.8 + i * 1.4 + .6, 20.8 + h * 1.4, 12.2, WOOL);
      }
      for (int d = -1; d <= 1; d += 2) {
         // shut eyes: a lash of light
         bar(v(d * 2.95, 16.9, 11), v(d * 2.95, 16.2, 12), v(1, 0, 0), .5, .55, LID);
         bar(v(d * 2.95, 16.2, 11.9), v(d * 2.95, 16.9, 13), v(1, 0, 0), .5, .55, LID);
         // horns like two new moons
         double[] last = null;
         for (int i = 0; i <= 7; i++) {
            double q = Math.toRadians(100 - 38 * i), fat = 1.9 * Math.sin(Math.PI * (i + 1.4) / 9.4);
            double[] p = v(d * (3.7 + .28 * i), 18.2 + Math.sin(q) * 2.7, 9.6 - Math.cos(q) * 2.7);
            if (last != null) {
               limb(last, p, fat, HORN);
            }
            last = p;
         }
         bone("ear" + side(d), "head", v(d * 2.8, 16.4, 9.4));
         bar(v(d * 2.8, 16.4, 9.8), v(d * 6.4, 14.8, 9.4), v(0, 0, 1), 2.2, .9, HIDE);
         if (d > 0) {
            // counted: a tag in one ear
            box(5.2, 12.8, 9.2, 7, 14.8, 9.7, WOOD);
         }
      }
      bone("tail", "body", v(0, 14, -9));
      box(-1.7, 12, -12.4, 1.7, 15.4, -9, WOOL);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         String q = (fore ? "fore" : "hind") + side(d);
         double z = fore ? 5 : -5;
         bone(q, "body", v(d * 3.6, 9, z));
         limb(v(d * 3.6, 9.6, z), v(d * 3.8, 1.6, z), 1.8, HIDE);
         box(d * 3.8 - 1.1, 0, z - 1.1, d * 3.8 + 1.1, 1.8, z + 1.4, HORN);
      }
   }

   // ---------------------------------------------------------------- the Leadfoot

   /** Sewn from sacking, so that something should stay down. 39 high. */
   void leadfoot() {
      bone("hips", "root", v(0, 16, 0));
      box(-4.4, 14, -3, 4.4, 18.6, 3, SACKD);
      ring(v(0, 18.2, 0), v(0, 1, 0), 5, 1.2, 1.6, 12, TWINE, 0);
      for (int d = -1; d <= 1; d += 2) {
         bone("leg" + side(d), "root", v(d * 3.6, 15, 0));
         limb(v(d * 3.2, 15.6, 0), v(d * 4.4, 8, 0), 3.4, SACK);
         for (int i = 0; i < 3; i++) {
            ring(v(d * (3.4 + .3 * i), 13.6 - 1.7 * i, 0), v(0, 1, 0), 2.1, .6, .6, 8, TWINE, 0);
         }
         // the boot: poured, not sewn
         bone("boot" + side(d), "leg" + side(d), v(d * 4.6, 7, 0));
         limb(v(d * 4.6, 4, -.4), v(d * 4.6, 10, -.4), 5.4, LEAD);
         ring(v(d * 4.6, 9.8, -.4), v(0, 1, 0), 3.3, 1.2, 1.5, 10, LEADD, 0);
         box(d * 4.6 - 3.8, 1.6, -4.4, d * 4.6 + 3.8, 5.6, 6.6, LEAD);
         box(d * 4.6 - 3.4, 3, 6, d * 4.6 + 3.4, 5, 8, LEAD);
         box(d * 4.6 - 4.4, 0, -5, d * 4.6 + 4.4, 2, 8.6, LEADD);
         for (int i = 0; i < 3; i++) {
            box(d * 4.6 + d * 3.6 - .5, 3, -3 + i * 3.4, d * 4.6 + d * 3.6 + .6, 4.1, -1.9 + i * 3.4, SILVER);
         }
      }
      bone("chest", "hips", v(0, 18, 0));
      for (int i = 0; i < 6; i++) {
         double w = 4.6 + 2.6 * Math.sin(Math.PI * (i + 1) / 7.6);
         box(-w, 18 + i * 2.2, -w * .66, w, 20.6 + i * 2.2, w * .7, i % 2 == 0 ? SACK : mat(CLOTH, 0, .05, 0x94836a, 0x86765c));
      }
      box(-3.4, 21, 4.4, 1, 26.4, 5.4, BLUED);
      for (int i = 0; i < 4; i++) {
         box(-3.9, 21.4 + i * 1.3, 5, -2.8, 21.9 + i * 1.3, 5.7, TWINE);
         box(.4, 21.4 + i * 1.3, 5, 1.5, 21.9 + i * 1.3, 5.7, TWINE);
      }
      // one long seam, closed in a hurry
      bar(v(2.6, 18.4, 5.2), v(3, 30.6, 4.4), v(1, 0, 0), .5, .8, INK);
      for (int i = 0; i < 6; i++) {
         bar(v(1.7, 19.4 + i * 1.9, 5.4), v(4, 20 + i * 1.9, 5.2), v(0, 1, 0), .45, .7, INK);
      }
      // weights on his shoulders, so that the rest of him stays too
      for (int d = -1; d <= 1; d += 2) {
         bar(v(d * 3, 31.4, 0), v(d * 8.6, 28.4, 0), v(0, 0, 1), 6, 2.6, SACKD);
         limb(v(d * 8.4, 28, 2.4), v(d * 8.8, 23.6, 2.8), 2.2, LEAD);
         limb(v(d * 8.4, 28, -2.4), v(d * 8.8, 23.6, -2.8), 2.2, LEAD);
      }
      bone("head", "chest", v(0, 31, 0));
      box(-3.2, 31.6, -2.8, 3.2, 38, 3, SACK);
      box(-2.6, 37.4, -2.2, 2.6, 39.2, 2.4, SACK);
      ring(v(0, 31.8, 0), v(0, 1, 0), 3, 1.1, 1.3, 10, TWINE, 0);
      bar(v(0, 39, 0), v(1.6, 42, -1.4), v(1, 0, 0), 2.2, 1.2, SACKD);
      disc(v(1.5, 35.4, 3.2), v(0, 0, 1), 1.15, .7, 5, LID);
      box(1.2, 35.1, 3.4, 1.8, 35.7, 3.8, INK);
      bar(v(-2.4, 36.3, 3.2), v(-.8, 34.6, 3.2), v(0, 0, 1), .4, .5, INK);
      bar(v(-.8, 36.3, 3.2), v(-2.4, 34.6, 3.2), v(0, 0, 1), .4, .5, INK);
      for (int i = 0; i < 5; i++) {
         box(-1.8 + i * .85, 32.6 + (i % 2) * .3, 3, -1.4 + i * .85, 33.8, 3.4, INK);
      }
      for (int d = -1; d <= 1; d += 2) {
         bone("arm" + side(d), "chest", v(d * 7, 28.6, 0));
         limb(v(d * 6.6, 28.8, 0), v(d * 9.6, 21.6, 0), 3.4, SACK);
         bone("fore" + side(d), "arm" + side(d), v(d * 9.6, 21.6, 0));
         limb(v(d * 9.6, 22, 0), v(d * 9.8, 15.4, 2), 3, SACK);
         ring(v(d * 9.8, 17, 1.4), v(0, 1, -.3), 1.9, .7, .8, 8, TWINE, 0);
         box(d * 9.8 - 2, 11.8, .6, d * 9.8 + 2, 15.8, 4.2, SACKD);
      }
      // a coil of line in one hand
      bone("coil", "foreL", v(9.8, 13, 2.6));
      for (int i = 0; i < 3; i++) {
         ring(v(9.8 + (i - 1) * 1.1, 10.4, 2.8), v(1, 0, .15 * (i - 1)), 3.2, .8, .8, 12, TWINE, 0);
      }
      // and the plummet that is on it in the other
      bone("line", "foreR", v(-9.8, 12.6, 2.6));
      limb(v(-9.8, 13, 2.6), v(-9.8, 7.4, 2.6), .6, TWINE);
      bone("plummet", "foreR", v(-9.8, 12.6, 2.6));
      ring(v(-9.8, 7.2, 2.6), v(0, 0, 1), .9, .5, .5, 7, SILVER, 0);
      for (int i = 0; i < 5; i++) {
         double w = new double[] {1.2, 2.3, 2.5, 1.7, .8}[i];
         box(-9.8 - w, 5.2 - i * 1.3, 2.6 - w, -9.8 + w, 6.6 - i * 1.3, 2.6 + w, i == 1 ? SILVER : LEAD);
      }
   }

   // ---------------------------------------------------------------- the Hushabye

   /** It hung over the crib, and turned, and sang. 30 high; it flies. */
   void hushabye() {
      bone("canopy", "root", v(0, 20, 0));
      for (int i = 0; i < 4; i++) {
         double r = new double[] {9.6, 8.2, 5.8, 3}[i];
         disc(v(0, 20 + i * 1.7, 0), v(0, 1, 0), r, 1.9, 8, i % 2 == 0 ? BLUED : BLUE);
      }
      ring(v(0, 19.6, 0), v(0, 1, 0), 9.8, 1, 1.6, 22, WOOD, 0);
      for (int i = 0; i < 16; i++) {
         double q = Math.PI * i / 8, c = Math.cos(q), w = Math.sin(q);
         bar(v(c * 9.7, 19.4, w * 9.7), v(c * 10.3, 16.8 - .7 * (i % 2), w * 10.3), v(-w, 0, c), 3.7, .5, i % 2 == 0 ? LINEN : MIST);
         if (i % 2 == 0) {
            double r = i % 4 == 0 ? 6.2 : 7.6;
            box(c * r - .5, 22.4 - (r - 6) * .8, w * r - .5, c * r + .5, 23.5 - (r - 6) * .8, w * r + .5, STAR);
         }
      }
      // the key that winds it
      bone("key", "canopy", v(0, 26, 0));
      limb(v(0, 26, 0), v(0, 29, 0), 1.1, SILVER);
      for (int d = -1; d <= 1; d += 2) {
         ring(v(d * 1.9, 30.2, 0), v(0, 0, 1), 1.5, .8, .8, 8, SILVER, 0);
      }
      // the face: china, asleep, in the bend of a moon
      bone("face", "canopy", v(0, 19, 0));
      limb(v(0, 19.4, 0), v(0, 15.6, 0), .5, TWINE);
      disc(v(0, 10.4, 0), v(0, 0, 1), 5, 2.8, 9, CHINA);
      disc(v(0, 10.4, .9), v(0, 0, 1), 4.2, 2.2, 8, CHINA);
      crescent(-.4, 10.4, 0, 7.4, 2.6, MOONL);
      for (int d = -1; d <= 1; d += 2) {
         bar(v(d * 1 + .4, 11.4, 2.2), v(d * 2 + .4, 10.7, 2.2), v(0, 0, 1), .5, .5, INK);
         bar(v(d * 2 + .4, 10.7, 2.2), v(d * 3 + .4, 11.4, 2), v(0, 0, 1), .5, .5, INK);
         disc(v(d * 2.7 + .4, 9, 2), v(0, 0, 1), .8, .4, 4, BLUSH);
      }
      box(-.1, 8, 2, .9, 8.7, 2.5, BLUSH);
      box(0, 9.4, 2, .8, 10.4, 2.8, CHINA);
      // three wooden stars on strings, and two lambs' bells
      for (int i = 0; i < 5; i++) {
         double q = Math.PI * 2 * (i + .5) / 5, x = Math.sin(q) * 8.4, z = Math.cos(q) * 8.4, l = 8 + 3 * hash(i, 3, 82);
         bone("star" + i, "canopy", v(x, 19, z));
         limb(v(x, 19.4, z), v(x, 19 - l, z), .35, TWINE);
         if (i < 3) {
            star(x, 16.6 - l, z, 3, STAR);
         } else {
            limb(v(x, 19 - l, z), v(x, 16.6 - l, z), 2, SILVER);
            disc(v(x, 16.4 - l, z), v(0, 1, 0), 1.7, .8, 5, SILVER);
         }
      }
   }

   // ---------------------------------------------------------------- the Night Nurse

   /** A bell of quilts, a bonnet, and what puts lights out. 62 high. */
   void nurse() {
      Mat[] quilt = {BLUE, BLUED, LILAC, MIST, BLUED, LINEND, BLUE};
      bone("skirt", "root", v(0, 32, 0));
      limb(v(0, 3, 0), v(0, 32, 0), 11, VOID);
      for (int layer = 0; layer < 3; layer++) {
         bone("quilt" + layer, "skirt", v(0, 33 - layer * 3, 0));
         int n = 15 + layer * 2;
         double y0 = 33.6 - layer * 8.6, y1 = layer == 2 ? 1 : y0 - 11.6, r0 = 5 + layer * 4, r1 = r0 + 5.2;
         for (int i = 0; i < n; i++) {
            double q = Math.PI * 2 * (i + .5 * (layer & 1)) / n, c = Math.cos(q), w = Math.sin(q), wide = 2.3 * Math.PI * r1 / n;
            double[] a = v(c * r0, y0, w * r0 * .92), b = v(c * r1, y1 + (layer == 2 ? hash(i, 6, 83) : 0), w * r1 * .92), side = v(-w, 0, c);
            // each strip in two patches, a stitched hem under them
            double[] m = mix(a, b, .5);
            bar(a, mix(a, b, .53), side, wide * .92, 1.5, quilt[(i * 3 + layer * 2) % 7]);
            bar(m, b, side, wide, 1.7, quilt[(i * 5 + layer + 3) % 7]);
            bar(mix(a, b, .94), mix(a, b, 1.05), side, wide * 1.02, 2.3, LINEND);
            if ((i + layer) % 4 == 0) {
               double[] p = mix(a, b, .3);
               box(p[0] + c * .9 - .6, p[1] - .6, p[2] + w * .9 - .6, p[0] + c * .9 + .6, p[1] + .6, p[2] + w * .9 + .6, STAR);
            }
         }
      }
      // an apron, starched
      bone("apron", "skirt", v(0, 34, 5));
      bar(v(0, 34, 5.6), v(0, 21, 12.4), v(1, 0, 0), 9.4, .9, LINEN);
      bar(v(0, 21.6, 12.3), v(0, 9, 17.2), v(1, 0, 0), 11, .9, LINEN);
      bar(v(0, 10, 16.9), v(0, 7.4, 18), v(1, 0, 0), 12, 1.3, LINEND);
      bone("chest", "root", v(0, 33, 0));
      limb(v(0, 32, 0), v(0, 47, 0), 8.4, BLUED);
      box(-5.2, 40, -3.6, 5.2, 47, 3.8, BLUED);
      bar(v(0, 34, 4.6), v(0, 45.6, 4.4), v(1, 0, 0), 6.4, .8, LINEN);
      ring(v(0, 33.8, 0), v(0, 1, 0), 5, 1.4, 2.2, 14, LINEN, 0);
      ring(v(0, 47.2, 0), v(0, 1, 0), 3.6, 2, 1.6, 12, LINEN, 0);
      // keys to every nursery she had
      ring(v(5.4, 31.4, 3), v(1, 0, .4), 1.7, .5, .5, 9, SILVER, 0);
      for (int i = 0; i < 3; i++) {
         limb(v(5.7, 30, 2 + i), v(6.4 + .2 * i, 25.6 - i, 1.4 + i * 1.4), .7, SILVER);
      }
      bone("head", "chest", v(0, 48, 0));
      limb(v(0, 46.6, 0), v(0, 50, 0), 3, VOID);
      box(-4.4, 49, -3.6, 4.4, 58, 2.4, VOID);
      // the bonnet: a cap, a wide frill, ribbons
      for (int i = 0; i < 9; i++) {
         double q = Math.PI * (i + .5) / 9, c = Math.cos(q), w = Math.sin(q);
         bar(v(c * 5.6, 53 + w * 6, -5.6), v(c * 5.8, 53 + w * 6.2, 3), v(-w, c, 0), 2.7, 1.2, LINEN);
         bar(v(c * 3, 53 + w * 3.4, -7.4), v(c * 5.6, 53 + w * 6, -5.2), v(-w, c, 0), 2.4, 1.2, LINEN);
      }
      box(-3.4, 50, -7.8, 3.4, 56.6, -6.4, LINEND);
      for (int i = 0; i < 21; i++) {
         double q = Math.toRadians(-52 + 284.0 * i / 20), c = Math.cos(q), w = Math.sin(q);
         bar(v(c * 5.6, 53.4 + w * 5.8, 2.6), v(c * 9.2, 53.4 + w * 8.8, 4.6 + 1.6 * (i % 2)), v(-w, c, 0), 2.6, .6, i % 2 == 0 ? LINEN : LINEND);
      }
      for (int d = -1; d <= 1; d += 2) {
         bar(v(d * 1, 47.4, 4.4), v(d * 5, 49, 4.8), v(0, 1, 0), 2.4, .8, BLUE);
         bar(v(d * 1, 47.4, 4.6), v(d * 2.6, 39.6, 5.2), v(1, 0, 0), 1.7, .6, BLUE);
      }
      // where a face would be: a thin moon, and nothing round it
      bone("moon", "head", v(0, 53.4, 2));
      crescent(.8, 53.4, 2.6, 4.3, 1, MOONL);
      box(.9, 54.4, 2.4, 2.4, 54.9, 3, STAR);
      box(1.3, 51.6, 2.4, 2.3, 52.1, 3, STAR);
      for (int d = -1; d <= 1; d += 2) {
         bone("arm" + side(d), "chest", v(d * 6, 45, 0));
         for (int i = 0; i < 3; i++) {
            double[] a = v(d * (6.6 + i * 1.4), 45 - i * 2.6, 0);
            double r = new double[] {3.1, 3.4, 2.5}[i];
            box(a[0] - r, a[1] - r * .85, -r, a[0] + r, a[1] + r * .85, r, i % 2 == 0 ? BLUE : BLUED);
         }
         limb(v(d * 9.6, 40, 0), v(d * 11.2, 33.6, 0), 2.6, BLUED);
         bone("fore" + side(d), "arm" + side(d), v(d * 11.2, 33.6, 0));
         limb(v(d * 11.2, 34, 0), v(d * 11.4, 24.6, 3), 2.2, BLUED);
         ring(v(d * 11.4, 26, 2.6), v(0, 1, -.3), 1.9, .8, 1.6, 8, LINEN, 0);
         for (int i = 0; i < 4; i++) {
            limb(v(d * 11.4 + (i - 1.5) * .8, 24.6, 3.2), v(d * 11.4 + (i - 1.5) * .9, 20.8, 4.4), .8, VOID);
         }
      }
      // the snuffer: a pole as long as she is, a bell at its end
      bone("snuffer", "foreR", v(-11.4, 22.4, 4));
      limb(v(-11.4, 22.4, -22), v(-11.4, 22.4, 33), 1.3, SILVER);
      ring(v(-11.4, 22.4, -23.4), v(1, 0, 0), 1.6, .8, .8, 9, SILVER, 0);
      for (int i = 0; i < 4; i++) {
         ring(v(-11.4, 22.4, 5 + i * 1.2), v(0, 0, 1), .9, .6, .8, 7, i % 2 == 0 ? BLUE : LINEN, 0);
      }
      limb(v(-11.4, 23, 33), v(-11.4, 19.6, 34), 1.4, SILVER);
      for (int i = 0; i < 4; i++) {
         disc(v(-11.4, 19.4 - i * 1.7, 34), v(0, 1, 0), 1.8 + i * 1.1, 1.8, 7, i == 3 ? LEAD : SILVER);
      }
      disc(v(-11.4, 13.3, 34), v(0, 1, 0), 4, .5, 7, VOID);
      // the cradle on her other arm, with somebody's place in it
      bone("cradle", "foreL", v(11.4, 22, 4));
      ring(v(11.4, 17.4, 4), v(1, 0, 0), 5, .9, .9, 14, WOODD, 0);
      box(7.6, 9, -3.6, 15.2, 10.6, 11.6, WOOD);
      for (int d = -1; d <= 1; d += 2) {
         bar(v(11.4 + d * 3.8, 9.4, 4), v(11.4 + d * 5, 15.4, 4), v(0, 0, 1), 15.4, 1.1, WOOD);
         bar(v(11.4 + d * 4.6, 13.6, 4), v(11.4 + d * 5.1, 15.8, 4), v(0, 0, 1), 16, 1.6, WOODD);
         double z = 4 + d * 5.4;
         double[] last = null;
         for (int i = 0; i <= 6; i++) {
            double q = Math.toRadians(-60 + 20 * i);
            double[] p = v(11.4 + Math.sin(q) * 8, 16.4 - Math.cos(q) * 8.6, z);
            if (last != null) {
               limb(last, p, 1.2, WOODD);
            }
            last = p;
         }
      }
      box(7, 9.4, -4.6, 15.8, 17.6, -3.4, WOOD);
      box(7, 9.4, 11.4, 15.8, 14.6, 12.4, WOOD);
      box(8, 10.4, -3, 14.8, 13.4, 11.2, WOOL);
      box(7.8, 12.8, 1, 15, 14.2, 11.4, LILAC);
   }

   static double[] BREAK = {.60, .72, -.35};

   static double deep(double x, double y, double z) {
      double l = Math.sqrt(x * x + y * y + z * z);
      if (l > 11.5 || l < .01) return l < .01 ? 11.5 : -1;
      double r = 11.5 - .5 * n2(x + y * .7 + 40, z - y * .6 + 40, 4, 3);
      double[][] cr = {{0.30, 0.55, 0.78, 0.34, 1.5}, {0.86, 0.10, 0.50, 0.27, 1.3}, {-0.35, 0.90, 0.26, 0.30, 1.4}, {0.70, -0.30, 0.65, 0.22, 1.1}, {-0.10, 0.36, 0.93, 0.17, 1.0}};
      for (double[] c : cr) { double n = Math.sqrt(c[0] * c[0] + c[1] * c[1] + c[2] * c[2]), off = Math.acos(Math.max(-1, Math.min(1, (x * c[0] + y * c[1] + z * c[2]) / l / n))); if (off < c[3]) r -= c[4] * (1 - Math.pow(off / c[3], 3)); }
      double jag = 5.5 * (n2(x * 1.1 + z * .4 + 40, y * 1.1 - z * .5 + 40, 4, 4) - .5) + 2.2 * (hash((int) Math.floor(x / 2 + 20), (int) Math.floor(z / 2 + 20), 5) - .5);
      return l > r || x * BREAK[0] + y * BREAK[1] + z * BREAK[2] < -4.6 + jag ? -1 : r - l;
   }

   void pine(double x, double y, double z, double h, int seed) {
      blocksAt(x, y, z, 60 * hash(seed, 1, 9));
      limb(v(0, -1, 0), v(0, h, 0), .7, WOODD);
      for (int i = 0; i < 9; i++) { double r = (h * .27) * (1 - i / 9.6) * (i % 2 == 0 ? 1 : .72), yy = h * (.2 + .09 * i); box(-r, yy, -r, r, yy + h * .07, r, NEEDLE); box(-r * 1.25, yy - .3, -r * .6, r * 1.25, yy + h * .03, r * .6, NEEDLE); box(-r * .6, yy - .3, -r * 1.25, r * .6, yy + h * .03, r * 1.25, NEEDLE); }
   }

   void cottage(double x, double y, double z, double turn) {
      blocksAt(x, y, z, turn);
      box(-4.5, -1, -3.5, 4.5, 3.6, 3.5, WALL);
      for (int d = -1; d <= 1; d += 2) { for (int e = -1; e <= 1; e += 2) box(d * 4.4 - .5, -1, e * 3.4 - .5, d * 4.4 + .5, 3.7, e * 3.4 + .5, WOODD); box(d * 2.6 - .8, 1, 3.3, d * 2.6 + .8, 2.6, 3.7, WARM); }
      box(-.7, -.2, 3.3, .7, 2, 3.7, WOODD);
      for (int i = 0; i < 5; i++) for (int d = -1; d <= 1; d += 2) box(-5.4, 3.4 + i, d < 0 ? -4.6 + i : 3.6 - i, 5.4, 4.4 + i, d < 0 ? -3.4 + i : 4.6 - i, ROOF);
      box(-5.4, 8, -.6, 5.4, 8.7, .6, ROOF); box(2, 5, -2.8, 3.2, 9.4, -1.6, EARTH);
   }

   void isleAt(double x, double y, double z, double r, int seed) {
      blocksAt(x, y, z, 0);
      int w = (int) Math.ceil(r);
      for (int i = -w; i <= w; i++) for (int k = -w; k <= w; k++) { double d = Math.hypot(i, k); if (d > r * (.86 + .3 * hash(i + seed * 7, k, 20))) continue; double q = 1 + (1 - d / (r + .4)) * (r * .95 + 1.4 * hash(i, k + seed, 21)); box(i - .5, -1, k - .5, i + .5, 0, k + .5, GRASS); box(i - .5, -1 - Math.floor(q), k - .5, i + .5, -1, k + .5, EARTH); }
   }

   void rope(double[] a, double[] b, double sag) {
      double[] last = a;
      for (int i = 1; i <= 34; i++) { double t = i / 34.0; double[] p = mix(a, b, t); p[1] -= sag * 4 * t * (1 - t); double[] m = mix(last, p, .5); limb(last, p, .62, ROPE); bar(v(m[0] - .1, m[1] - .36, m[2]), v(m[0] + .1, m[1] + .36, m[2]), v(1, 0, 0), .3, .74, ROPE); last = p; }
   }

   void scene() {
      blocksAt(0, 0, 0, 0);
      // the crater: middle at 0, floor at 0, terrace at 6, rim at 12
      for (int x = -66; x < 66; x++) for (int z = -62; z < 40; z++) {
         double d = Math.hypot(x + .5, z + .5), wv = 3 * (n2(x + 90, z + 90, 9, 1) - .5);
         double top = d <= 24 ? 0 : d + wv <= 41 ? 6 : 12 + Math.floor(Math.max(0, (d - 54) * .5));
         if (d > 24 && d < 25.6) { box(x, -1, z, x + 1, 6, z + 1, ((int) Math.floor(Math.toDegrees(Math.atan2(x, z)) / 2.45) % 3 + 3) % 3 == 0 ? SLAT : GAP); box(x, 5.2, z, x + 1, 6.3, z + 1, SLAT); continue; }
         double hole = 0;
         if (d < 24) for (int i = 0; i < 9; i++) { double a = i * 2.4, r = 5 + 16 * hash(i, 1, 13), w = 1.4 + 1.8 * hash(i, 2, 13), q = Math.hypot(x - Math.sin(a) * r, z - Math.cos(a) * r); if (q < w) hole = q > w - .9 ? .25 : -.3; }
         box(x, top - 7, z, x + 1, top + hole, z + 1, d <= 24 ? DUST : EARTH);
         if (d > 24) { box(x, top - .1, z, x + 1, top + .06, z + 1, GRASS); if (hash(x, z, 26) < .3) box(x + .3, top, z + .3, x + .5, top + .3 + .5 * hash(x, z, 27), z + .5, GRASS); }
      }
      // the moon
      double my = 24 - 1.5;
      for (int x = -12; x <= 12; x++) for (int y = -12; y <= 12; y++) for (int z = -12; z <= 12; z++) {
         double in = deep(x, y, z); if (in < 0) continue;
         if (deep(x + 1, y, z) >= 0 && deep(x - 1, y, z) >= 0 && deep(x, y + 1, z) >= 0 && deep(x, y - 1, z) >= 0 && deep(x, y, z + 1) >= 0 && deep(x, y, z - 1) >= 0) continue;
         double n = n2(x + y * .8 + 40, z - y * .7 + 40, 5, 6), h = hash(x * 31 + y, z, 7);
         box(x - .5, my + y - .5, z - .5, x + .5, my + y + .5, z + .5, in < 1.5 ? n > .64 ? SEA : SKIN : in < 4 ? h > .6 ? DARKIN : SEA : n > .42 || h > .82 ? INNER : DARKIN);
      }
      for (int i = 0; i < 8; i++) { double a = Math.PI * 2 * (i + .5) / 8, s = Math.sin(a), c = Math.cos(a); rope(v(s * 9.6, my - 4, c * 9.6), v(s * 33, 11.4, c * 33), 1.6); blocksAt(0, 0, 0, 0); box(s * 33 - 1, 5, c * 33 - 1, s * 33 + 1, 12, c * 33 + 1, WOODD); box(s * 33 - 1.2, 9.6, c * 33 - 1.2, s * 33 + 1.2, 10.8, c * 33 + 1.2, LEADD); }
      for (int i = 0; i < 4; i++) { double a = Math.PI * (.35 + .5 * i); double x = Math.round(Math.sin(a) * 15.5), z = Math.round(Math.cos(a) * 15.5); for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) for (int y = 0; y < 3; y++) if (Math.hypot(dx, dz) < 2.6 + (y == 1 ? .7 : 0) + .6 * (hash(dx, dz + i, 17) - .5)) box(x + dx - .5, y, z + dz - .5, x + dx + .5, y + 1, z + dz + .5, SKIN); }
      cottage(-34, 12, -34, 40); cottage(36, 12, -31, -42); cottage(-46, 12, -14, 70);
      isleAt(26, 23, -20, 6.4, 3); cottage(26, 23, -20, -20);
      isleAt(-24, 21, -12, 4.4, 5); pine(-23, 21, -13, 8, 5); isleAt(-34, 29, -30, 4, 6); pine(-34, 29, -30, 7, 6); isleAt(13, 15, -30, 2.3, 7); isleAt(-13, 12, 12, 2, 8); isleAt(40, 33, -46, 4, 9); pine(40, 33, -46, 9, 9); isleAt(17.5, 14, 6, 2.2, 10);
      for (int i = 0; i < 70; i++) { double a = Math.PI + (hash(i, 1, 31) - .5) * 2.9, r = 50 + 12 * hash(i, 2, 31); pine(Math.sin(a) * r, 12 + Math.max(0, (r - 54) * .5), Math.cos(a) * r, 9 + 7 * hash(i, 3, 31), i); }
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 70; i++) { double x = -330 + i * 9.6 + 6 * hash(i, 1, 33), h = 24 + 26 * n2(i + 5, 3, 7, 34); box(x - 9, -10, -190 - 20 * hash(i, 2, 33), x + 9, h, -170, HILL); }
      // the shaft she stands in is off; coral rings where stones will fall
      ring(v(5.6, .1, 14.6), v(0, 1, 0), 2, .16, .1, 30, CORAL, 0); ring(v(5.6, .1, 14.6), v(0, 1, 0), 1.1, .12, .1, 24, CORAL, 0);
      box(4.9, 6.2, 13.9, 6.3, 7.5, 15.3, SKIN); box(5.2, 7.4, 14.2, 6.1, 8, 15, SEA);
      at(-3.4, 0, 9.4, 26, 1.5); nurse();
      at(6.6, 1.9, 8.6, -34, 1.15); woolgather(); at(9.8, 0, 11.6, -60, 1.15); woolgather();
      at(-10.6, 0, 13.4, 58, 1.15); leadfoot();
      at(.8, 4.6, 13.6, -18, 1.1); hushabye();
      hunterAt(1.6, 2.1, 18.4, 14);
      double m = 190; sun(.25 * m, .62 * m, -.62 * m, 0xbcd2ff, 1.5); sun(-.45 * m, .5 * m, .6 * m, 0x7f96d8, .75);
      light(0, 9.6, 4, 0xdcebff, 620, 6); light(0, 15, 14, 0xdcebff, 420, 5);
   }

   static double[] heavenOf(double[] d) {
      double y = Math.max(0, d[1]), c = cloud(d, 1.3, 9);
      double[] low = rgb(0x6d84b4), mid = rgb(0x36487a), high = rgb(0x121a38), o = y < .2 ? mix(low, mid, y / .2) : mix(mid, high, Math.min(1, (y - .2) / .45));
      double k = .85 + .25 * c;
      int sx = (int) Math.floor(d[0] / Math.max(.1, Math.abs(d[2])) * 170), sy = (int) Math.floor(d[1] / Math.max(.1, Math.abs(d[2])) * 170);
      double st = hash(sx, sy, 77) > .9955 ? 1.2 * hash(sx, sy, 78) : 0;
      // the moon in the sky, with the piece missing
      double mx = -.34, mz = -.80, myy = .60, l = Math.sqrt(mx * mx + mz * mz + myy * myy), e = Math.acos(Math.min(1, (d[0] * mx + d[1] * myy + d[2] * mz) / l));
      double u = d[0] - mx / l, w = d[1] - myy / l, bite = Math.hypot(u - .045, w + .075) + .008 * Math.sin(Math.atan2(w + .075, u - .045) * 11);
      if (e < .098 && bite > .058) { double n = n2(u * 60 + 40, w * 60 + 40, 1.4, 5); return v(1.05 - .25 * n, 1.12 - .22 * n, 1.3 - .16 * n); }
      double g = Math.max(0, 1 - e / .34); g = g * g * .32;
      return v(o[0] * k + st + g * .8, o[1] * k + st + g * .92, o[2] * k + st + g * 1.15);
   }

   public static void main(String[] a) throws Exception {
      double k = Double.parseDouble(a[1]);
      GateConceptB5 c = new GateConceptB5();
      c.scene();
      c.heaven = GateConceptB5::heavenOf;
      c.eye = v(3.4, 3.0, 23.2); c.look = v(-1.2, 11.4, 0); c.fov = 76;
      c.ambient = rgb(0x7088bc); for (int i = 0; i < 3; i++) c.ambient[i] *= .55;
      c.fog = v(.15, .21, .38); c.fogDepth = 260; c.exposure = 1.0; c.gloss = .12;
      c.render(new File(a[0]), (int) (1600 * k), (int) (1000 * k), Integer.parseInt(a[2]));
   }
}
