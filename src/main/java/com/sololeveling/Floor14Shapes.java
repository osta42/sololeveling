package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.dot;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * What is carved for floor 14, the Incinerator (docs/floors/14-incinerator.md, sections 5 and 6): the fire, the names, the
 * four that a fire leaves, the dead of ash. {@code client.Floor14Art} turns the bones.
 */
final class Floor14Shapes {
   /** How far apart the parts of a lane's fire are, and where the first begins: behind the mouth. The burning keeps to the same. */
   static final int RANKS = 8;
   static final double RANK = 50.5 / RANKS, THROAT = -4.0;
   static final int ROWS = 72;
   static final double ROW = 46.0 / ROWS;
   /** The numbers on the tags in the tunnel, tray by tray; the sixth holds two. */
   static final String[] TAGS = {"00412", "00871", "01360", "02945", "04077", "05518", "07203", "09626", "11840", "12291", "13002"};
   private static final String[] NAMES = {"Oda Marrin", "08164", "Pell Ansgar", "08165", "Wyn Tarrow", "08166", "Ilse Corvane", "08167", "Bram Hollis", "08168", "Nessa Quill", "08169",
      "Joss Arden", "08170", "Mira Tolland", "08171", "Edda Fenn", "08172", "Corin Vale", "08173", "Tilda Roe", "08174", "Hob Lister", "08175"};

   private static final Mat SLAG = mat(Sculpt.CRYSTAL, 0, .9, 0x1c1a20, 0x26232c, 0x141318, 0x332e36), SLAGL = mat(Sculpt.CRYSTAL, 0, .9, 0x3a343c, 0x2c282f, 0x48414a),
      CHAR = mat(Sculpt.ROCK, 0, .05, 0x211b18, 0x181412, 0x2c2420), CHARL = mat(Sculpt.ROCK, 0, .05, 0x3b332d, 0x2e2723, 0x4a4039), BAKED = mat(Sculpt.CLOTH, 0, .1, 0x4a2b1b, 0x3a2115, 0x573422),
      EMBER = mat(Sculpt.GLOW, 1.2, 0, 0xb42c14), HOT = mat(Sculpt.GLOW, 3, 0, 0xff8a26), BRIGHT = mat(Sculpt.GLOW, 5, 0, 0xffd25a), WHITE = mat(Sculpt.GLOW, 6, 0, 0xfff0c2),
      ASH = mat(Sculpt.CLOTH, 0, .02, 0xb7b2aa, 0xa8a39b, 0xc4c0b8), ASHM = mat(Sculpt.CLOTH, 0, .02, 0x938e87, 0x86817a, 0xa19c95), ASHD = mat(Sculpt.CLOTH, 0, .02, 0x6f6a65, 0x625e59, 0x7c7771),
      ASHIN = mat(Sculpt.CLOTH, .2, 0, 0xcfc6b8, 0xc4bbad, 0xd8d0c3), SHADE = mat(Sculpt.CLOTH, 0, 0, 0x3a3633, 0x322f2c),
      KILN = mat(Sculpt.ROCK, 0, .1, 0x9a4527, 0x85381f, 0xae5530), KILND = mat(Sculpt.ROCK, 0, .1, 0x6e2c1a, 0x5d2415, 0x7f3620),
      SOOT = mat(Sculpt.METAL, 0, .3, 0x191719, 0x151315, 0x1f1c1e), RUST = mat(Sculpt.METAL, 0, .4, 0x3d3632, 0x463c35, 0x332e2c), RUSTR = mat(Sculpt.METAL, 0, .4, 0x5b3a28, 0x4d3122, 0x68442f),
      TARN = mat(Sculpt.METAL, 0, .5, 0x4a3a22, 0x40321d, 0x564429), GLAZE = mat(Sculpt.TILE, 0, .8, 0x0d0c0f, 0x110f13, 0x0a090b), COLDINK = mat(Sculpt.TILE, 0, .4, 0x1d1a20, 0x1a171d),
      PORCELAIN = mat(Sculpt.TILE, 0, .8, 0xd8d4cb, 0xccc8bf), CHERRY = mat(Sculpt.GLOW, 1.2, 0, 0x8c2210), INK = mat(Sculpt.GLOW, 4, 0, 0xffa03a), INKY = mat(Sculpt.GLOW, 5, 0, 0xffd873),
      INKASH = mat(Sculpt.CLOTH, .2, 0, 0xb4afa8, 0xa6a19a, 0xc0bbb4), YELLOW = mat(Sculpt.GLOW, 5, 0, 0xffc24a), SLIT = mat(Sculpt.CLOTH, 0, 0, 0x060506);
   private static final Mat[] FLAME = {mat(Sculpt.GLOW, 6, 0, 0xffeaa6), mat(Sculpt.GLOW, 5, 0, 0xffbe42), mat(Sculpt.GLOW, 4, 0, 0xff841e), mat(Sculpt.GLOW, 3, 0, 0xdc4710), mat(Sculpt.GLOW, 2, 0, 0x90200c)};

   private Floor14Shapes() {
   }

   static void draw(String name, SculptProps s) {
      if (name.startsWith("sleeper")) {
         sleeper(s, Integer.parseInt(name.substring(7)));
      } else if (name.startsWith("reader")) {
         reader(s, name.charAt(6) - '0');
      } else {
         switch (name) {
            case "hall" -> hall(s);
            case "fire" -> fire(s);
            case "hearth" -> hearth(s);
            case "door" -> door(s);
            case "names" -> names(s, false);
            case "inked" -> names(s, true);
            case "tag" -> tag(s, 0, 0, 0, 1, "08164");
            case "clinker" -> clinker(s);
            case "raker" -> raker(s);
            case "pall" -> pall(s, false);
            case "pallhot" -> pall(s, true);
            case "tally" -> tally(s);
            default -> {
            }
         }
      }
   }

   private static double h(int a, int b, int c) {
      return hash(a * 7 + 3, b * 13 + 5, c * 5 + 1);
   }

   private static double span(double at, double from, double to) {
      return from + (to - from) * at;
   }

   private static double[] add(double[] a, double[] d, double k) {
      return v(a[0] + d[0] * k, a[1] + d[1] * k, a[2] + d[2] * k);
   }

   // ---------------------------------------------------------------- fire

   /** One torn sheet of flame: wide and pale at its foot, thin and dark at its tip, bent the way it runs. */
   private static void tongue(SculptProps s, double x, double y, double z, double high, double lean, double side, double wide, double turn, int hue) {
      double[] last = v(x, y, z), across = v(Math.cos(turn), 0, Math.sin(turn));
      double[] w = {1, .84, .54, .2};
      for (int i = 0; i < 4; i++) {
         double t = (i + 1) / 4.0;
         double[] p = v(x + side * Math.sin(t * 2.6) * (.6 + t), y + high * (t * .9 + .1 * t * t), z + lean * Math.pow(t, 1.5));
         s.bar(last, add(p, sub(p, last), .12), across, wide * w[i], .11 - i * .02, FLAME[Math.min(4, hue + i)]);
         last = p;
      }
   }

   /**
    * One flame: slim, thick as well as wide, fullest a little above its foot, narrowing to a thread. It stands nearly
    * upright and curls more the higher it is ({@code lean} along z, {@code side} along x, as shares of its height), and
    * each piece is turned a little further round than the one below, so no side of it is a flat board.
    */
   private static void flame(SculptProps s, double x, double y, double z, double high, double wide, int pieces, double lean, double side, double turn, int hue) {
      double[] last = v(x, y, z);
      for (int i = 0; i < pieces; i++) {
         double t = (i + 1.0) / pieces, mid = (i + .5) / pieces, bend = Math.pow(t, 2.1), sway = Math.sin(t * 4 + turn) * .035 * high * t;
         double[] p = v(x + side * high * bend + sway, y + high * t * (1.06 - .06 * t), z + lean * high * bend + sway * .6);
         double full = mid < .25 ? .74 + mid * 1.04 : Math.pow((1 - mid) / .75, 1.15), a = turn + i * .55, w = Math.max(.035, wide * full);
         s.bar(last, add(p, sub(p, last), .1), v(Math.cos(a), 0, Math.sin(a)), w, w * .72, FLAME[Math.min(4, hue + (int)(mid * (4.9 - hue)))]);
         last = p;
      }
   }

   /** A low bed of embers: small crusted lumps, more dark than bright. */
   private static void embers(SculptProps s, double x, double z, double wide, double deep, int count, int seed) {
      // first the glow itself, thin and dull red over most of the ground, each a hair higher than the last
      int glow = count * 9 / 20;
      for (int j = 0; j < glow; j++) {
         double px = x + (wide - 1.1) * ((j * 5 % glow + h(seed, j, 66)) / glow - .5), pz = z + .4 + (deep - .8) * (j + h(seed, j, 67)) / glow, a = 3.1 * h(seed, j, 68), l = .5 + .35 * h(seed, j, 69), y = .012 + .002 * j;
         s.bar(v(px - l * Math.cos(a), y, pz - l * Math.sin(a)), v(px + l * Math.cos(a), y, pz + l * Math.sin(a)), v(-Math.sin(a), 0, Math.cos(a)), .6 + .5 * h(seed, j, 70), .02, j % 3 == 0 ? EMBER : CHERRY);
      }
      for (int j = glow; j < count; j++) {
         double px = x + wide * (h(seed, j, 60) - .5), pz = z + deep * (j + h(seed, j, 61)) / count, l = .12 + .16 * h(seed, j, 62), a = 6.3 * h(seed, j, 63);
         s.bar(v(px, .035, pz), v(px + l * Math.cos(a), .06, pz + l * Math.sin(a)), v(-Math.sin(a), 0, Math.cos(a)), .1 + .14 * h(seed, j, 64), .07 + .05 * h(seed, j, 65), j % 4 == 0 ? HOT : j % 4 == 2 ? CHAR : EMBER);
      }
   }

   /** Half a lane alight. From the mouth of its furnace (z 0, and its throat behind) to the middle of the hall, z 46.5. */
   private static void fire(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      String[] parts = {"a", "b", "c"};
      for (int i = 0; i < RANKS; i++) {
         double z0 = THROAT + i * RANK;
         String k = "k" + i;
         s.bone(k, "root", v(0, 0, z0));
         for (String p : parts) {
            s.bone(k + p, k, v(0, 0, z0 + RANK / 2));
         }
         embers(s, 0, z0, 7.2, RANK, 44, 100 + i);
         // flames stand in clumps: a tall one, and two that lean on it
         for (int j = 0; j < 10; j++) {
            double x = -3.1 + 6.2 * ((j * 3 % 10) + .8 * h(i, j, 1)) / 9.8, z = z0 + RANK * (j + h(i, j, 2)) / 10, high = 2.3 + 1.1 * h(i, j, 3), turn = 6.3 * h(i, j, 4);
            s.bone(k + parts[j % 3], k, null);
            flame(s, x, 0, z, high, .44 + .16 * h(i, j, 5), 6, .12 + .16 * h(i, j, 6), .2 * (h(i, j, 7) - .5), turn, 0);
            for (int q = 0; q < 2; q++) {
               double a = turn + q * 2.6, r = .24 + .1 * h(i, j, 8 + q);
               s.bone(k + parts[(j + 1 + q) % 3], k, null);
               flame(s, x + r * Math.cos(a), 0, z + r * Math.sin(a), high * (.42 + .26 * h(i, j, 10 + q)), .26 + .1 * h(i, j, 12 + q), 4, .1 + .2 * h(i, j, 14 + q), .2 * Math.cos(a), a, 1);
            }
         }
         for (int j = 0; j < 11; j++) {
            s.bone(k + parts[j % 3], k, null);
            flame(s, -3.5 + 7 * ((j * 4 % 11) + h(i, j, 16)) / 11.5, 0, z0 + RANK * (j + h(i, j, 17)) / 11, .45 + .6 * h(i, j, 18), .2 + .1 * h(i, j, 19), 3, .2, .2 * (h(i, j, 20) - .5), 6.3 * h(i, j, 21), 1);
         }
         // loose sparks, above the rest
         s.bone(k + "s", k, v(0, 0, z0));
         for (int j = 0; j < 7; j++) {
            double x = -3.2 + 6.4 * h(i, j, 22), y = 1.5 + 1.5 * h(i, j, 23), z = z0 + RANK * h(i, j, 24), r = .025 + .025 * h(i, j, 25);
            s.bar(v(x, y, z), v(x + r, y + r * 4, z + r), v(1, 0, .5), r * 2, r * 2, FLAME[1 + j % 3]);
         }
      }
      // the furnace's own breath, behind its bars: resting, drawing in, about to burn
      for (int heat = 0; heat < 3; heat++) {
         s.bone("maw" + heat, "root", v(0, 0, -5));
         for (int j = 0; j < 11; j++) {
            double x = -3.4 + j * .68, high = 1.5 + heat * 1.3 + (2.2 + heat) * h(heat, j, 20) * (1 - Math.abs(x) / 6);
            flame(s, x, 0, -5.4 + .5 * h(heat, j, 21), Math.min(7, high), .62, 4, .03, .1 * (h(heat, j, 22) - .5), 6.3 * h(heat, j, 23), 2 - heat);
         }
      }
      // the warning along both kerbs, and the ash that runs home to the fire
      for (int j = 0; j < RANKS; j++) {
         double z0 = Math.max(0, THROAT + j * RANK), z1 = THROAT + (j + 1) * RANK;
         s.bone("kerb" + j, "root", v(0, .02, z0));
         for (int side = -1; side <= 1; side += 2) {
            int n = (int)Math.round((z1 - z0) / 1.1);
            for (int q = 0; q < n; q++) {
               double z = z0 + (z1 - z0) * q / n;
               s.box(side * 3.86 - .09, .01, z + .08, side * 3.86 + .09, .09, z + (z1 - z0) / n - .14, YELLOW);
               s.box(side * 3.86 - .17, .005, z + .02, side * 3.86 + .17, .05, z + (z1 - z0) / n - .08, SOOT);
            }
         }
      }
      for (int j = 0; j < 6; j++) {
         s.bone("run" + j, "root", v(0, 0, 0));
         for (int q = 0; q < 14; q++) {
            double x = -3.5 + 7 * h(j, q, 30), z = 3 + 43 * (q + h(j, q, 31)) / 14, y = .06 + .22 * h(j, q, 32), l = .7 + 1.3 * h(j, q, 33);
            s.bar(v(x, y, z), v(x + .3 * (h(j, q, 34) - .5), y + .05, z + l), v(1, 0, 0), .07 + .09 * h(j, q, 35), .03, q % 3 == 0 ? ASH : ASHM);
         }
      }
   }

   /** The last hearth, along the foot of the wall. The wall's face is z 0, hunters are to the south; it burns five deep. */
   private static void hearth(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 16; i++) {
         double x0 = -32.3 + i * 4.04;
         for (int part = 0; part < 2; part++) {
            s.bone("h" + i + (part == 0 ? "a" : "b"), "root", v(x0 + 2, 0, 1));
            for (int j = part; j < 11; j += 2) {
               double x = x0 + .4 + 3.3 * (j * 4 % 11 + h(i, j, 1)) / 11.6;
               boolean tall = j < 3, mid = j < 7;
               double high = tall ? 7.5 + 4 * h(i, j, 2) : mid ? 2.6 + 2.6 * h(i, j, 2) : .8 + 1.2 * h(i, j, 2);
               double z = tall ? .9 + .5 * h(i, j, 3) : mid ? 1.4 + 1.8 * h(i, j, 3) : 3.1 + 1.6 * h(i, j, 3);
               flame(s, x, 0, z, high, (tall ? .76 : mid ? .54 : .32) * (.8 + .4 * h(i, j, 5)), 5, tall ? -.05 : mid ? -.12 : -.18, .14 * (h(i, j, 4) - .5), 6.3 * h(i, j, 6), j % 2);
            }
         }
         s.bone("line" + i, "root", v(x0 + 2, 0, 5));
         s.box(x0, .01, 4.76, x0 + 3.8, .09, 4.96, YELLOW);
         s.box(x0 - .04, .005, 4.68, x0 + 3.86, .05, 5.0, SOOT);
         s.bone("coal" + i, "root", v(x0 + 2, 0, 2));
         embers(s, x0 + 2, .5, 3.9, 4.1, 8, 200 + i);
         for (int j = 0; j < 4; j++) {
            double x = x0 + j + .3;
            s.bar(v(x, .06, .6 + 3 * h(i, j, 8)), v(x + .5, .22, 1.2 + 3 * h(i, j, 8)), v(1, 0, .4), .4, .25, j % 2 == 0 ? EMBER : HOT);
         }
      }
      for (int j = 0; j < 6; j++) {
         s.bone("run" + j, "root", v(0, 0, 0));
         for (int q = 0; q < 26; q++) {
            double x = -31 + 62 * (q + h(j, q, 40)) / 26, z = 3 + 15 * h(j, q, 41), y = .06 + .25 * h(j, q, 42);
            s.bar(v(x, y, z), v(x + .4 * (h(j, q, 43) - .5), y + .05, z + .8 + 1.2 * h(j, q, 44)), v(1, 0, 0), .07 + .1 * h(j, q, 45), .03, q % 3 == 0 ? ASH : ASHM);
         }
      }
   }

   // ---------------------------------------------------------------- writing

   /** Strokes of the letters in use: x and y of both ends, one figure each; writing stands on 2, small letters reach 6, tall ones 8. */
   private static String strokes(char c) {
      return switch (c) {
         case 'A' -> "022828421535";
         case 'B' -> "020808383835054545420242";
         case 'C' -> "48282806060404222242";
         case 'E' -> "0208084805350242";
         case 'F' -> "020808480535";
         case 'H' -> "020842480545";
         case 'I' -> "222818381232";
         case 'J' -> "383333222213";
         case 'L' -> "02080242";
         case 'M' -> "0208082525484842";
         case 'N' -> "020808424248";
         case 'O' -> "183838454532321212050518";
         case 'P' -> "02080838384646353505";
         case 'Q' -> "1838384545323212120505182341";
         case 'R' -> "020808383846463535052542";
         case 'T' -> "08482228";
         case 'V' -> "08222248";
         case 'W' -> "0812122626323248";
         case 'a' -> "06363632043404020232";
         case 'b' -> "0208063636320232";
         case 'd' -> "3238063606020232";
         case 'e' -> "04343436063606020232";
         case 'g' -> "06360603033336300030";
         case 'i' -> "12161718";
         case 'l' -> "1218";
         case 'm' -> "0206064626224642";
         case 'n' -> "020606363632";
         case 'o' -> "0636363202320602";
         case 'r' -> "020604262636";
         case 's' -> "36060604043434320232";
         case 't' -> "181206361232";
         case 'u' -> "060202323632";
         case 'v' -> "06121236";
         case 'w' -> "0612122525323246";
         case 'y' -> "06224610";
         case '0' -> "0838383202320802";
         case '1' -> "22282806";
         case '2' -> "08383835053505020232";
         case '3' -> "0838383205350232";
         case '4' -> "080505353832";
         case '5' -> "38080805053535320232";
         case '6' -> "38080802023232350535";
         case '7' -> "08383812";
         case '8' -> "08383832023208020535";
         case '9' -> "08050838383205350232";
         default -> "";
      };
   }

   private static double wide(char c) {
      return switch (c) {
         case 'i', 'l' -> 3.2;
         case ' ' -> 3.4;
         case 'm', 'w', 'y', 'M', 'W', 'O', 'Q', 'A', 'V', 'N', 'H', 'T', 'R', 'B', 'E', 'F', 'P', 'C' -> 5.4;
         default -> 4.6;
      };
   }

   /** Writes on a plane that looks south, from the left end of its first letter. Returns where it ended. */
   private static double write(SculptProps s, String text, double x, double y, double z, double size, double deep, Mat m) {
      for (char c : text.toCharArray()) {
         String g = strokes(c);
         for (int i = 0; i + 3 < g.length(); i += 4) {
            double[] a = v(x + (g.charAt(i) - '0') * size, y + (g.charAt(i + 1) - '2') * size, z), b = v(x + (g.charAt(i + 2) - '0') * size, y + (g.charAt(i + 3) - '2') * size, z);
            double[] d = norm(sub(b, a));
            // each stroke a hair deeper than the last: where two meet, neither flickers
            s.bar(add(a, d, -size * .35), add(b, d, size * .35), v(-d[1], d[0], 0), size * .8, deep * (1 + i * .02), m);
         }
         x += wide(c) * size;
      }
      return x;
   }

   private static void twelve(SculptProps s, double z, double deep, Mat ink, Mat number) {
      for (int i = 0; i < 12; i++) {
         double x = i < 6 ? -5.9 : .8, y = 3.3 - i % 6 * .42;
         write(s, NAMES[i * 2], x, y, z, .048, deep, ink);
         write(s, NAMES[i * 2 + 1], x + 3.9, y, z, .044, deep, number);
      }
   }

   private static void last(SculptProps s, double z, double deep, Mat ink) {
      double x = write(s, "Anselm Ho", 23.6, 5, z, .07, deep, ink);
      s.bar(v(x + .06, 5.26, z), v(x + .13, 4.4, z), v(1, 0, 0), .05, deep, ink);
      s.bar(v(x + .13, 4.44, z), v(x + .1, 3.5, z), v(1, 0, 0), .035, deep * 1.1, ink);
      s.bar(v(x + .1, 3.54, z), v(x + .15, 2.9, z), v(1, 0, 0), .02, deep * 1.2, ink);
   }

   /** Thousands of names in {@link #ROWS} rows; the wall's face is z 0. Glowing, or filled with ash. */
   private static void names(SculptProps s, boolean ash) {
      s.blocksAt(0, 0, 0, 0);
      for (int r = 0; r < ROWS; r++) {
         double y = .35 + r * ROW;
         String row = "r" + r;
         for (int layer = ash ? 1 : 0; layer < 2; layer++) {
            s.bone(layer == 0 ? "c" + r : row, "root", v(0, y, 0));
            for (int n = 0; n < 18; n++) {
               double x = -31.7 + n * 3.54 + .3 * h(r, n, 1);
               if (r < 6 && x > -9.2 && x < 6.2 || r > 5 && r < 9 && x > 21 && x < 27.5 || r < 5 && Math.abs(x + 20.6) < 2.6) {
                  continue; // the twelve, the last line, the one that is wiped
               }
               double first = .6 + .6 * h(r, n, 2), second = .7 + .7 * h(r, n, 3), tilt = .05 * (h(r, n, 4) - .5);
               if (layer == 0) {
                  s.box(x - .1, y - .2, .165, x + first + second + 1.08, y + .2, .185, CHERRY);
                  continue;
               }
               Mat m = ash ? INKASH : (r + n) % 5 == 0 ? INKY : INK;
               s.bar(v(x, y - tilt, .21), v(x + first, y + tilt, .21), v(0, 1, 0), .17 + .09 * h(r, n, 5), .05, m);
               s.bar(v(x + first + .16, y + tilt, .21), v(x + first + .16 + second, y - tilt, .21), v(0, 1, 0), .16 + .1 * h(r, n, 6), .05, m);
               s.box(x + first + second + .44, y - .09, .18, x + first + second + .98, y + .09, .23, m);
            }
         }
      }
      // black slats, too thin to be seen on the black, cut the words into letters
      for (int band = 0; band < 4; band++) {
         s.bone("cut" + band, "root", v(0, band * 11.5, 0));
         for (double x = -31.8 + .06 * band; x < 32; x += .2 + .09 * h(band, (int)Math.round(x * 20), 9)) {
            double low = band > 0 ? .06 + band * 18 * ROW : x > -6.2 && x < 6.3 ? 6 * ROW + .06 : x > 23.3 && x < 27.6 ? 9 * ROW + .06 : Math.abs(x + 19.9) < 0.9 ? 5 * ROW + .06 : .06;
            s.box(x - .028, low, .238, x + .028, .06 + (band + 1) * 18 * ROW, .25, SLIT);
         }
      }
      s.bone("twelve", "root", v(0, 2, 0));
      twelve(s, .2, .06, ash ? INKASH : INKY, ash ? INKASH : INK);
      s.bone("last", "root", v(26, 5, 0));
      last(s, .2, .06, ash ? INKASH : INKY);
      s.bone("third", "root", v(-20, 2, 0));
      write(s, "00003", -20.5, 1.1, .2, .055, .06, ash ? INKASH : INK);
   }

   /** The brass toe tag of floor 5: two corners off, a hole, a loop of string, five figures and a flame. 10 wide, 15 high. */
   private static void tag(SculptProps s, double x, double y, double z, double size, String number) {
      double[] n = v(0, 0, 1);
      s.box(x - 5 * size, y, z - .45 * size, x + 5 * size, y + 11.6 * size, z + .45 * size, Sculpt.BRASS);
      s.box(x - 4.1 * size, y + 11.5 * size, z - .43 * size, x + 4.1 * size, y + 13 * size, z + .43 * size, Sculpt.BRASS);
      s.box(x - 2.9 * size, y + 12.9 * size, z - .41 * size, x + 2.9 * size, y + 14.6 * size, z + .41 * size, Sculpt.BRASS);
      for (int side = -1; side <= 1; side += 2) {
         s.box(x + side * 4.9 * size - .35 * size, y + .1 * size, z - .6 * size, x + side * 4.9 * size + .35 * size, y + 11.6 * size, z + .6 * size, Sculpt.GOLD);
         s.bar(v(x + side * 4.9 * size, y + 11.4 * size, z), v(x + side * 2.7 * size, y + 14.7 * size, z), v(1, 0, 0), .7 * size, 1.2 * size, Sculpt.GOLD);
      }
      s.box(x - 5.2 * size, y - .3 * size, z - .62 * size, x + 5.2 * size, y + .4 * size, z + .62 * size, Sculpt.GOLD);
      s.box(x - 2.8 * size, y + 14.3 * size, z - .62 * size, x + 2.8 * size, y + 15 * size, z + .62 * size, Sculpt.GOLD);
      s.disc(v(x, y + 12.2 * size, z), n, 1.1 * size, 1.1 * size, 3, SOOT);
      write(s, number, x - 4.1 * size, y + 6.2 * size, z + .5 * size, .37 * size * 1.0, .3 * size, SOOT);
      s.bar(v(x - 1.1 * size, y + 1.4 * size, z + .5 * size), v(x - .5 * size, y + 4 * size, z + .5 * size), v(1, 0, 0), 1.1 * size, .3 * size, SOOT);
      s.bar(v(x + 1 * size, y + 1.4 * size, z + .5 * size), v(x + .1 * size, y + 5.3 * size, z + .5 * size), v(1, 0, 0), 1.1 * size, .34 * size, SOOT);
      s.box(x - 1.3 * size, y + 1 * size, z + .36 * size, x + 1.3 * size, y + 2 * size, z + .69 * size, SOOT);
      s.ring(v(x, y + 16 * size, z), v(1, 0, .3), 3.6 * size, .35 * size, .35 * size, 8, Sculpt.LINEN, 0);
   }

   // ---------------------------------------------------------------- the clinker

   private static final double[] LUMP = v(0, 9, 0);

   /** A slab of slag with a crack over the two faces that look outward. */
   private static void slab(SculptProps s, String piece, double[] c, double[] along, double[] side, double l, double w, double t, int seed) {
      double[] d = norm(along), n = norm(cross(side, d)), q = norm(cross(d, n));
      s.bone(piece, "body", null);
      s.bar(add(c, d, -l / 2), add(c, d, l / 2), side, w, t, seed % 3 == 2 ? SLAGL : SLAG);
      double[] out = sub(c, LUMP);
      double[][] normal = {n, q}, across = {q, n};
      double[] half = {t / 2, w / 2}, broad = {w, t};
      for (int f = 0; f < 2; f++) {
         double sign = dot(normal[f], out) >= 0 ? 1 : -1;
         double[] face = add(c, normal[f], sign * (half[f] + .02));
         double[] last = null;
         for (int i = 0; i < 4; i++) {
            double a = (i / 3.0 - .5) * l * .92, b = ((i & 1) == 0 ? -1 : 1) * broad[f] * (.1 + .24 * h(seed, i, f));
            double[] p = add(add(face, d, a), across[f], b);
            if (last != null) {
               Mat[] heat = {EMBER, HOT, BRIGHT};
               for (int k = 0; k < 3; k++) {
                  s.bone(piece + "wky".charAt(k), piece, null);
                  s.bar(last, add(p, sub(p, last), .05), across[f], .55 + k * .3, .22 + k * .14, heat[k]);
               }
            }
            last = p;
         }
      }
   }

   private static void clinker(SculptProps s) {
      s.bone("body", "root", LUMP);
      double[][] at = {v(-4.6, 7.4, 3.6), v(4.8, 8.6, 3), v(-3.8, 9.6, -4.4), v(4.4, 7.6, -4.2)};
      double[][] along = {v(1, .3, .2), v(.2, 1, -.35), v(-.4, .9, .3), v(.8, -.25, .6)}, side = {v(0, .3, 1), v(1, 0, .4), v(.8, .3, -.6), v(0, 1, .3)};
      for (int i = 0; i < 4; i++) {
         String p = "p" + i;
         s.bone(p, "body", at[i]);
         for (String heat : new String[] {"w", "k", "y"}) {
            s.bone(p + heat, p, at[i]);
         }
         slab(s, p, at[i], along[i], side[i], 11.5, 9, 7.6, i * 3);
         double[] out = norm(sub(at[i], LUMP));
         double[] hi = add(at[i], v(out[0] * .4, .9, out[2] * .4), 3.2);
         slab(s, p, hi, v(along[i][2], along[i][0] * .5, along[i][1]), v(out[2], .4, -out[0]), 7.4, 6, 5.2, i * 3 + 1);
         s.bone(p, "body", null);
         // sharp corners
         for (int k = 0; k < 4; k++) {
            double a = Math.atan2(out[2], out[0]) + (k - 1.5) * .55, up = -.25 + .5 * h(i, k, 3);
            double[] dir = norm(v(Math.cos(a), up, Math.sin(a)));
            s.shard(add(at[i], dir, 2), add(at[i], dir, 6.4 + 2.6 * h(i, k, 4)), 3.6 - k * .4, k % 2 == 0 ? SLAGL : SLAG);
         }
         s.shard(hi, add(hi, norm(v(out[0] * .5, 1, out[2] * .5)), 5 + 2 * h(i, 9, 9)), 3, SLAGL);
      }
      // the heart that shows between the pieces
      Mat[] heat = {EMBER, HOT, BRIGHT};
      for (int k = 0; k < 3; k++) {
         s.bone("core" + k, "body", LUMP);
         s.disc(v(0, 8.6, 0), v(.2, 1, .1), 6 + k * .5, 8, 3, heat[k]);
      }
      // what did not burn
      s.bone("p0", "body", null);
      s.bar(v(-8, 10.4, 7.4), v(-6.4, 13.4, 5.8), v(1, 0, .4), 2.6, .5, Sculpt.BRASS);
      s.bar(v(-7.6, 11, 7.7), v(-6.8, 12.2, 7), v(1, 0, .4), 1.5, .5, SOOT);
      s.bone("p1", "body", null);
      s.bar(v(8.8, 8, 6.4), v(10, 5, 5), v(.5, 0, -1), 2.6, .5, Sculpt.OLDBRASS);
      s.ring(v(6, 12.8, 7), v(.3, .4, 1), 1.7, .5, .6, 5, Sculpt.STEEL, 0);
      s.limb(v(4.6, 12.6, 7.4), v(7.4, 13, 7), .45, Sculpt.STEEL);
      s.bone("p3", "body", null);
      s.bar(v(6.6, 12, -7.4), v(8.4, 9.4, -8), v(1, .6, 0), 2.6, .5, Sculpt.BRASS);
   }

   // ---------------------------------------------------------------- the raker

   /** A charred beam: squares of black wood round a light that shows in the splits; "e" is that light at rest, "h" the fire's own. */
   private static void beam(SculptProps s, String bone, double[] a, double[] b, double wide, int seed) {
      s.bone(bone, "", null);
      double[] l = sub(b, a), d = norm(l), q = norm(cross(Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), d)), o = cross(d, q);
      int n = Math.max(2, (int)Math.round(Math.sqrt(dot(l, l)) / 3.1));
      for (int i = 0; i < n; i++) {
         for (int k = 0; k < 4; k++) {
            double x = ((k & 1) == 0 ? -1 : 1) * wide * .27, y = (k < 2 ? -1 : 1) * wide * .27, r = .9 + .22 * h(seed, i, k), slip = .1 * (h(seed, i, k + 7) - .5);
            double[] p0 = add(add(mix(a, b, (i + .07 + slip) / n), q, x), o, y), p1 = add(add(mix(a, b, (i + .93 + slip) / n), q, x * .97), o, y * .97);
            s.bar(p0, p1, q, wide * .46 * r, wide * .46 * r, h(seed, i, k + 3) > .78 ? CHARL : CHAR);
         }
      }
      s.bone(bone + "e", bone, null);
      s.limb(mix(a, b, .02), mix(a, b, .98), wide * .66, EMBER);
      s.bone(bone + "h", bone, null);
      s.limb(mix(a, b, .01), mix(a, b, .99), wide * .84, HOT);
   }

   private static void joint(SculptProps s, String bone, String parent, double[] at) {
      s.bone(bone, parent, at);
      s.bone(bone + "e", bone, at);
      s.bone(bone + "h", bone, at);
   }

   static final double[] GRIP = v(0, 25, 9), POLE = norm(v(-.30, -.46, .84));

   private static void raker(SculptProps s) {
      joint(s, "body", "root", v(0, 21, 0));
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "L" : "R";
         double[] hip = v(side * 3.3, 21, 0), knee = v(side * 4.4, 11.4, 2.4), foot = v(side * 4.6, 1.6, -.6);
         joint(s, "leg" + q, "root", hip);
         joint(s, "shin" + q, "leg" + q, knee);
         beam(s, "leg" + q, hip, knee, 4.6, side + 3);
         beam(s, "shin" + q, knee, foot, 3.7, side + 7);
         s.bone("shin" + q, "", null);
         for (int i = 0; i < 3; i++) {
            s.bar(v(side * 4.6 + (i - 1) * 1.5, 1.3, -2), v(side * 4.8 + (i - 1) * 2, .7, 4.4 - Math.abs(i - 1)), v(1, 0, 0), 1.3, 1.6, i == 1 ? CHAR : CHARL);
         }
      }
      // the trunk: staves round a fire that has nearly gone
      for (int i = 0; i < 5; i++) {
         double y = 20.6 + i * 3.4, w = 4.9 + (i > 2 ? 1.7 : 0) + (i == 3 ? .4 : 0), z = 3.1 + (i > 2 ? .5 : 0);
         s.bone("body", "", null);
         for (int k = 0; k < 4; k++) {
            double x = (k - 1.5) * w * .52;
            for (int f = -1; f <= 1; f += 2) {
               if (h(i, k, f + 2) < .07) {
                  continue;
               }
               double r = .4 * h(i, k, f + 9);
               s.box(x - w * .235, y + .2 * h(k, i, 1), f * (z - .9) - 1.1 - (f < 0 ? r : 0), x + w * .235, y + 3.05, f * (z - .9) + 1.1 + (f > 0 ? r : 0), h(i, k, f + 5) > .75 ? CHARL : CHAR);
            }
         }
         for (int f = -1; f <= 1; f += 2) {
            s.box(f * w - 1, y + .1, -1.7, f * w + 1, y + 3.1, 1.7, CHAR);
         }
         s.bone("bodye", "", null);
         s.box(-w + .7, y - .2, -z + 1, w - .7, y + 3.3, z - 1, EMBER);
         s.bone("bodyh", "", null);
         s.box(-w + .2, y - .25, -z + .5, w - .2, y + 3.35, z - .5, HOT);
      }
      s.bone("body", "", null);
      for (int side = -1; side <= 1; side += 2) {
         // the ends of a broken yoke for shoulders
         s.bar(v(side * 4, 37.4, -.4), v(side * 10.4, 38.6 + side * .5, -.8), v(0, 0, 1), 5.4, 2.6, CHAR);
         s.shard(v(side * 8.6, 38.4, -1), v(side * 13.2, 41.4 + side, -2.6), 2.4, CHARL);
         s.bar(v(side * 3.4, 38.6, -3), v(side * 3, 33, 4.9), v(1, 0, 0), 1.7, .6, BAKED);
      }
      s.box(-7, 20.4, -4.2, 7, 22, 4.6, BAKED);
      s.box(-1.5, 20, 4.4, 1.5, 22.4, 5.4, RUSTR);
      s.bone("apron", "body", v(0, 33.5, 4.8));
      for (int i = 0; i < 5; i++) {
         double x = (i - 2) * 2.5, low = 7 + 4.4 * h(i, 2, 2), out = 1.1 * Math.abs(i - 2);
         s.bar(v(x * .8, 34 - out, 5 - out * .5), v(x, 22, 6.3 - out * .4), v(1, 0, 0), 2.7, .8, BAKED);
         s.bar(v(x, 22.6, 6.3 - out * .4), v(x * 1.18, low, 7.8 - out), v(1, 0, (i - 2) * -.12), 2.8, .7, BAKED);
         s.bar(v(x * 1.1, low + 3, 7.6 - out), v(x * 1.24, low - 1.6 - 1.6 * h(i, 3, 3), 8.6 - out), v(1, 0, .2), 1.5, .5, CHAR);
      }
      double[] low = add(GRIP, POLE, 9), high = add(GRIP, POLE, -9);
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "L" : "R";
         double[] shoulder = v(side * 9, 36.4, -.4), hand = side < 0 ? low : high, elbow = v(side * 12.2, 27.6, side < 0 ? 5 : -2.4);
         joint(s, "arm" + q, "body", shoulder);
         joint(s, "fore" + q, "arm" + q, elbow);
         beam(s, "arm" + q, shoulder, elbow, 3.9, side + 11);
         beam(s, "fore" + q, elbow, hand, 3, side + 17);
         s.bone("fore" + q, "", null);
         for (int i = 0; i < 4; i++) {
            double[] k = add(hand, POLE, (i - 1.5) * 1.1);
            s.bar(add(k, v(side, .6, -.4), 1.3), add(k, v(-side, -.5, .6), 1.3), POLE, .8, 1.1, CHARL);
         }
      }
      // the rake: a pole as long as two hunters, seven bent teeth, loose rings
      s.bone("rake", "body", GRIP);
      double[] end = add(GRIP, POLE, 38), butt = add(GRIP, POLE, -26), wide = norm(cross(POLE, v(0, 1, 0))), down = norm(cross(wide, POLE));
      if (down[1] > 0) {
         down = v(-down[0], -down[1], -down[2]);
      }
      s.limb(butt, mix(butt, end, .55), 1.5, CHARL);
      s.limb(mix(butt, end, .53), end, 1.25, RUST);
      for (double t : new double[] {.02, .3, .54, .57, .96}) {
         s.limb(mix(butt, end, t), mix(butt, end, t + .025), 2.1, RUSTR);
      }
      for (int i = 0; i < 3; i++) {
         s.ring(mix(butt, end, .8 + i * .035), add(POLE, wide, .3 * (i - 1)), 1.7, .4, .4, 6, Sculpt.STEEL, 0);
      }
      s.bar(add(end, wide, -8), add(end, wide, 8), down, 1.8, 1.3, RUST);
      for (int i = 0; i < 7; i++) {
         double[] a = add(end, wide, (i - 3) * 2.5), b = add(add(a, down, 4.2), POLE, .8), c = add(add(b, down, 3), POLE, -1.6);
         s.limb(a, b, 1, RUST);
         s.limb(b, c, .7, i % 3 == 1 ? RUSTR : Sculpt.STEEL);
      }
      // where a head would be: a chimney's cowl
      s.bone("neck", "body", v(0, 37, 0));
      s.disc(v(0, 38.6, 0), v(0, 1, 0), 2.7, 4.4, 4, SOOT);
      s.disc(v(0, 38, 0), v(0, 1, 0), 3.4, 1, 4, RUSTR);
      s.bone("cowl", "neck", v(0, 40.4, 0));
      s.disc(v(0, 41.2, 0), v(0, 1, 0), 5.5, 1.1, 6, RUST);
      for (int i = 0; i < 9; i++) {
         double a = Math.toRadians(-124 + i * 31), x = Math.sin(a), z = -Math.cos(a), dent = i == 6 ? .8 : 1;
         double[] p0 = v(x * 5.4, 41.4, z * 5.4), p1 = v(x * 6.3 * dent, 45.6, z * 6.3 * dent), p2 = v(x * 5.2, 49.6, z * 4.6 + .4), p3 = v(x * 1.4, 51.7, z * 1.2 + 1.4);
         double[] t = v(Math.cos(a), 0, Math.sin(a));
         s.bar(p0, add(p1, sub(p1, p0), .05), t, 3.5, .7, i % 3 == 1 ? RUSTR : RUST);
         s.bar(p1, add(p2, sub(p2, p1), .05), t, 3.4, .66, i % 4 == 2 ? RUSTR : RUST);
         s.bar(p2, p3, t, 2.5, .62, RUST);
         s.box(p1[0] * 1.05 - .3, p1[1] - .3, p1[2] * 1.05 - .3, p1[0] * 1.05 + .3, p1[1] + .3, p1[2] * 1.05 + .3, Sculpt.STEEL);
      }
      // a lip over the opening, a vane behind to turn it by
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * i / 5, b = Math.PI * (i + 1) / 5;
         s.bar(v(Math.cos(a) * 5.4, 44.6 + Math.sin(a) * 6.4, 3.4), v(Math.cos(b) * 5.4, 44.6 + Math.sin(b) * 6.4, 3.4), v(0, 0, 1), 2, .7, RUSTR);
      }
      s.bar(v(0, 50.6, -3), v(0, 47, -14.4), v(0, 1, 0), 3.4, .5, RUST);
      s.bar(v(0, 47.4, -8), v(0, 44.6, -15), v(0, 1, 0), 3, .46, RUSTR);
      s.limb(v(0, 51.4, 0), v(0, 54, 0), .8, Sculpt.STEEL);
      s.box(-4.7, 41.6, -1.6, 4.7, 49.4, -.6, SOOT);
      s.bone("eye", "cowl", v(0, 45.8, 0));
      s.box(-3.3, 45.3, -.7, 3.3, 46.4, 0, BRIGHT);
      s.bone("eyeh", "cowl", v(0, 45.8, 0));
      s.box(-3.6, 43.8, -.75, 3.6, 47.6, .1, HOT);
   }

   // ---------------------------------------------------------------- the pall

   private static final double[] FALL = {41.6, 39.6, 35.6, 31, 27.6, 20, 12, 5}, ROUND = {1.6, 4.4, 5.7, 5.9, 8.4, 9, 10, 11.6};

   private static double[] fold(int j, double level) {
      int i = (int)Math.min(6, level);
      double t = level - i, r = ROUND[i] + (ROUND[i + 1] - ROUND[i]) * t, y = FALL[i] + (FALL[i + 1] - FALL[i]) * t, a = Math.toRadians(43 + j * 18.27);
      r *= 1 + ((j & 1) == 0 ? .09 : -.09) * Math.min(1, level / 4);
      return v(Math.sin(a) * r, y, Math.cos(a) * r * .86 - .6);
   }

   /** A sheet of ash over nobody. Baked, it is the colour of brick and has cracks with light in them. */
   private static void pall(SculptProps s, boolean hot) {
      Mat[] cloth = hot ? new Mat[] {KILN, KILND, KILN} : new Mat[] {ASH, ASHM, ASHD};
      s.bone("sheet", "root", v(0, 27, 0));
      s.bone("hood", "sheet", v(0, 30, 0));
      s.disc(v(0, 41.7, -.6), v(0, 1, .1), 2.4, .8, 4, cloth[0]);
      for (int j = 0; j < 16; j++) {
         double a = Math.toRadians(43 + j * 18.27);
         double[] t = v(Math.cos(a), 0, -Math.sin(a));
         String f = "f" + j / 2, g = "g" + j / 2;
         s.bone("hood", "", null);
         for (int i = 0; i < 3; i++) {
            s.bar(fold(j, i), add(fold(j, i + 1), v(0, -1, 0), .5), t, 2.4 - (i == 0 ? .7 : 0), .7, cloth[(j + i) % 5 == 0 ? 1 : 0]);
         }
         if (j % 2 == 0) {
            s.bone(f, "sheet", fold(j, 3));
            s.bone(g, f, fold(j, 6));
         }
         s.bone(f, "", null);
         for (int i = 3; i < 6; i++) {
            s.bar(fold(j, i), add(fold(j, i + 1), v(0, -1, 0), .6), t, 3.4 + (i - 3) * .4, .75, cloth[(j & 1) == 0 ? 0 : i == 5 ? 2 : 1]);
         }
         s.bone(g, "", null);
         for (int k = 0; k < 3; k++) {
            double[] top = add(fold(j, 6), t, (k - 1) * 1.35), low = add(fold(j, 7), t, (k - 1) * 1.6);
            low[1] += 4.4 * h(j, k, 1) - 1.6;
            s.bar(top, low, t, 1.6, .55, cloth[h(j, k, 2) > .6 ? 2 : (j & 1)]);
         }
         if (hot) {
            for (int i = 2; i < 6; i++) {
               s.bone(i < 3 ? "hood" : f, "", null);
               double[] c = fold(j, i + .1), d = fold(j, i + .9), out = v(Math.sin(a), 0, Math.cos(a));
               double[] m = add(add(mix(c, d, .5), out, .42), t, (h(j, i, 3) - .5) * 3);
               s.bar(add(c, out, .4), m, t, .5, .3, HOT);
               s.bar(m, add(d, out, .42), t, .4, .3, h(j, i, 4) > .5 ? BRIGHT : HOT);
            }
         }
      }
      // the brow, and the two edges it stands open between
      s.bone("hood", "", null);
      for (int j = 0; j < 4; j++) {
         double x = (j - 1.5) * 1.7;
         s.bar(v(x * .7, 41.4, .4), v(x * 1.3, 39, 4.6 - Math.abs(j - 1.5) * .5), v(1, 0, 0), 2, .8, cloth[j % 2]);
         s.bar(v(x * 1.3, 39.4, 4.6 - Math.abs(j - 1.5) * .5), v(x * 1.42, 38 - .7 * h(j, 1, 1), 5 - Math.abs(j - 1.5) * .5), v(1, 0, 0), 1.9, .9, cloth[1]);
      }
      for (int e = 0; e < 2; e++) {
         int j = e * 15;
         for (int i = 1; i < 6; i++) {
            s.bone(i < 3 ? "hood" : "f" + j / 2, "", null);
            s.limb(fold(j, i), fold(j, i + 1), 1.5, cloth[i % 2]);
         }
      }
      // pressed in from behind: what is nearest in a face is farthest here
      s.bone("face", "root", v(0, 36, -3));
      Mat in = hot ? KILN : ASHIN;
      for (int i = 0; i < 9; i++) {
         for (int k = 0; k < 11; k++) {
            double x = (i - 4) / 4.4, y = (k - 5) / 5.4, r = x * x + y * y;
            if (r > 1.02) {
               continue;
            }
            double high = 1.5 * Math.sqrt(Math.max(0, 1.05 - r));
            high += Math.abs(x) < .15 && y > -.4 && y < .3 ? 1.5 - (y + .4) * 1.1 : Math.abs(x) < .3 && y > -.42 && y < -.15 ? .5 : 0;
            high += y > .26 && y < .5 ? .4 : 0;
            high -= Math.abs(Math.abs(x) - .45) < .2 && Math.abs(y - .08) < .14 ? .5 : 0;
            high += Math.abs(x) < .3 && Math.abs(y + .58) < .1 ? .45 : 0;
            double cx = x * 3.7, cy = 36 + y * 5, z = -.6 - high * 1.15;
            s.box(cx - .46, cy - .5, -5.4, cx + .46, cy + .5, z, in);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 3; k++) {
            s.limb(v(side * (.95 + k * .5), 36.5 - (k == 0 || k == 2 ? 0 : .22), -1.35), v(side * (1.45 + k * .5), 36.5 - (k == 1 ? 0 : .2), -1.3), .3, hot ? BRIGHT : SHADE);
         }
      }
      s.limb(v(-1, 33, -1.55), v(1, 33, -1.55), .26, hot ? BRIGHT : SHADE);
      s.bone("back", "sheet", v(0, 20, -6));
      for (int i = 0; i < 4; i++) {
         s.bar(v((i - 1.5) * 3.6, 30, -5.4), v((i - 1.5) * 4.2, 9 + 3 * h(i, 5, 5), -6.6), v(1, 0, 0), 4, .5, hot ? KILND : ASHD);
      }
      // ash that trickles from the hem, and is drawn up again
      for (int k = 0; k < 3; k++) {
         s.bone("dust" + k, "root", v(0, 3, 0));
         for (int i = 0; i < 9; i++) {
            double a = Math.PI * 2 * (i + h(i, k, 6)) / 9, r = 6 + 5 * h(i, k, 7), y = 6 * h(i, k, 8);
            s.box(Math.cos(a) * r - .3, y, Math.sin(a) * r - .3, Math.cos(a) * r + .3, y + .9, Math.sin(a) * r + .3, hot ? HOT : ASHM);
         }
      }
   }

   // ---------------------------------------------------------------- the Tally

   private static double coat(double y) {
      double[] ys = {0, 14, 30, 42, 53, 60, 66}, rs = {18, 15.6, 13, 12.2, 14.2, 14.4, 9};
      for (int i = 0; i < 6; i++) {
         if (y <= ys[i + 1]) {
            return rs[i] + (rs[i + 1] - rs[i]) * (y - ys[i]) / (ys[i + 1] - ys[i]);
         }
      }
      return 9;
   }

   private static double stoop(double y) {
      return Math.max(0, y - 38) * .17;
   }

   /** One tag of the coat: it hangs from its top edge, a little off from its neighbours. Some can be read. */
   private static void scale(SculptProps s, double[] p, double[] out, double drop, double wide, int seed) {
      double[] t = norm(cross(v(0, 1, 0), out));
      double tilt = .5 * (h(seed, 1, 1) - .5), flare = .22 + .3 * h(seed, 2, 2);
      double[] low = add(add(add(p, v(0, -1, 0), drop), out, flare * drop * .5), t, tilt);
      double q = h(seed, 3, 3);
      s.bar(p, low, t, wide, .32, q < .45 ? Sculpt.BRASS : q < .72 ? Sculpt.OLDBRASS : q < .9 ? TARN : Sculpt.GOLD);
      if (seed % 5 == 0) {
         double[] c = add(mix(p, low, .5), out, .2), hole = add(mix(p, low, .16), out, .2);
         s.bar(add(c, t, -wide * .33), add(c, t, wide * .33), v(0, 1, 0), .55, .22, SOOT);
         s.bar(add(hole, t, -.28), add(hole, t, .28), v(0, 1, 0), .56, .22, SOOT);
      }
   }

   private static void tally(SculptProps s) {
      s.bone("body", "root", v(0, 30, 0));
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * 2 * (k + .5) / 8;
         s.bone("u" + k, "body", v(Math.sin(a) * 12, 63, Math.cos(a) * 10 + 4));
         s.bone("l" + k, "body", v(Math.sin(a) * 11, 37, Math.cos(a) * 9));
      }
      int seed = 0;
      for (double y = 5; y < 66; y += 3.25) {
         double r = coat(y);
         int n = (int)(Math.PI * 2 * r * .92 / 3.1);
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + ((int)(y / 3.25) & 1) * .5 + .3 * (h(i, (int)y, 1) - .5)) / n;
            seed++;
            // it gapes at the back
            boolean behind = Math.cos(a) < -.9 && y < 56;
            if (h(i, (int)y, 2) < (y < 12 ? .3 : .1) || behind && h(i, (int)y, 3) < .72) {
               continue;
            }
            int k = Math.floorMod((int)Math.floor(a / (Math.PI / 4)), 8);
            s.bone((y > 38 ? "u" : "l") + k, "", null);
            double[] out = norm(v(Math.sin(a), 0, Math.cos(a) * 1.15));
            scale(s, v(Math.sin(a) * r * 1.05, y + 2.2, Math.cos(a) * r * .84 + stoop(y)), out, 4 + .8 * h(i, (int)y, 4), 2.7, seed);
         }
      }
      // a hood, deep and bright; no face
      s.bone("hood", "body", v(0, 64, 6));
      double[] hy = {65, 68.2, 71.4, 74.6, 77.6, 80.2, 82}, hr = {8.6, 9, 9, 8.4, 7, 4.8, 2.2};
      for (int ring = 0; ring < 7; ring++) {
         int n = Math.max(4, (int)(Math.PI * 2 * hr[ring] / 2.9));
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + (ring & 1) * .5) / n;
            seed++;
            if (ring < 5 && Math.cos(a) > .74) {
               continue;
            }
            scale(s, v(Math.sin(a) * hr[ring], hy[ring] + 2, Math.cos(a) * hr[ring] * .95 + 6 + ring * .35), norm(v(Math.sin(a), .1, Math.cos(a))), 4, 2.7, seed);
         }
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * (i + .5) / 6;
         seed++;
         scale(s, v(Math.cos(a) * 7, 72 + Math.sin(a) * 9, 14.6), v(0, .1, 1), 3.4, 2.6, seed);
      }
      // long arms, each a sleeve of tags with nothing in it but light
      double[][] joints = {v(15, 60, 5), v(22.5, 41, 7), v(22, 20, 13)};
      Mat[] heat = {EMBER, HOT, WHITE};
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "L" : "R";
         double[][] j = {v(side * joints[0][0], 60, 5), v(side * joints[1][0], 41, 7), v(side * joints[2][0], 20, 13)};
         s.bone("arm" + q, "body", j[0]);
         s.bone("fore" + q, "arm" + q, j[1]);
         for (int part = 0; part < 2; part++) {
            String bone = (part == 0 ? "arm" : "fore") + q;
            double[] d = norm(sub(j[part + 1], j[part])), u = norm(cross(v(0, 0, 1), d)), w = cross(d, u);
            for (int ring = 0; ring < 7; ring++) {
               double[] c = mix(j[part], j[part + 1], (ring + .1) / 7);
               double r = part == 0 ? 4.4 - ring * .16 : 3.4 + ring * .22;
               for (int i = 0; i < 7; i++) {
                  double a = Math.PI * 2 * (i + (ring & 1) * .5) / 7;
                  double[] out = v(u[0] * Math.cos(a) + w[0] * Math.sin(a), u[1] * Math.cos(a) + w[1] * Math.sin(a), u[2] * Math.cos(a) + w[2] * Math.sin(a));
                  seed++;
                  if (h(seed, 7, 7) < .1) {
                     continue;
                  }
                  s.bone(bone, "", null);
                  double[] top = add(c, out, r), low = add(add(top, d, 3.9), out, .9);
                  s.bar(top, low, norm(cross(out, d)), 2.7, .32, h(seed, 3, 3) < .5 ? Sculpt.BRASS : h(seed, 3, 3) < .8 ? Sculpt.OLDBRASS : TARN);
               }
            }
            for (int k = 0; k < 3; k++) {
               s.bone(bone + "c" + k, bone, j[part]);
               s.limb(j[part], j[part + 1], 3 + k * .8, heat[k]);
            }
         }
         s.bone("fore" + q, "", null);
         for (int f = 0; f < 5; f++) {
            double[] last = add(j[2], v((f - 2) * 1.5, 0, 0), 1);
            for (int i = 0; i < 3; i++) {
               double[] p = add(last, v((f - 2) * .28, -1, .25 + i * .2), 3);
               seed++;
               s.bar(last, p, v(1, 0, 0), 1.9 - i * .4, .32, i == 1 ? Sculpt.OLDBRASS : Sculpt.BRASS);
               last = add(last, sub(p, last), .92);
            }
         }
      }
      // the fire that wears it
      for (int k = 0; k < 3; k++) {
         s.bone("c" + k, "body", v(0, 30, 0));
         for (int i = 0; i < 6; i++) {
            double y = 8 + i * 10;
            s.disc(v(0, y, stoop(y)), v(0, 1, .1), coat(y) * (.56 + k * .07), 10.6, 4, heat[k]);
         }
         s.bone("hc" + k, "hood", v(0, 70, 5));
         s.disc(v(0, 73, 5.4), v(0, .1, 1), 5.6 + k * .4, 4, 5, heat[k]);
      }
      s.bone("lick", "body", v(0, 6, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         double[] p = v(Math.sin(a) * 13, 7, Math.cos(a) * 11);
         s.bar(p, v(p[0] * 1.06, 2.6, p[2] * 1.06), v(Math.cos(a), 0, -Math.sin(a)), 2.4, .5, FLAME[1]);
         s.bar(v(p[0] * 1.05, 3, p[2] * 1.05), v(p[0] * 1.2, .2 - .1 * (i % 3), p[2] * 1.2), v(Math.cos(a), 0, -Math.sin(a)), 1.2, .4, FLAME[2]);
      }
      s.bone("plume", "hood", v(0, 82, 6));
      for (int i = 0; i < 6; i++) {
         tongue(s, (i - 2.5) * 1.3, 80, 6 + (i % 2) * 1.6, 6 + 7 * h(i, 8, 8), -3, 1.2 * (h(i, 9, 9) - .5), 2.4, .4 * (i % 3), 1);
      }
   }

   // ---------------------------------------------------------------- the dead

   /** Someone seen only by the ash that lies on them, as snow lies on a statue: 0 and 1 grown, 2 a child, 3 on a ladder with one arm up. */
   private static void reader(SculptProps s, int kind) {
      double k = kind == 2 ? .62 : kind == 1 ? .95 : 1;
      s.at(0, 0, 0, 0, k);
      s.bone("top", "root", v(0, 24, 0));
      s.disc(v(0, 30.4, -.3), v(0, 1, -.12), 2.9, .7, 5, ASH);
      s.disc(v(0, 29.6, -.4), v(0, 1, -.12), 3.7, .8, 5, ASH);
      s.disc(v(0, 28.6, -.5), v(0, 1, -.12), 4.1, .8, 5, ASHM);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (.95 + 1.1 * i / 8), low = kind == 1 ? 22 : 25.6;
         s.bar(v(Math.cos(a) * 3.9, 28.6, Math.sin(a) * 3.9 - .4), v(Math.cos(a) * 3.6, low + 1.6 * h(i, kind, 1), Math.sin(a) * 3.4 - .4), v(-Math.sin(a), 0, Math.cos(a)), 1.5, .5, i % 2 == 0 ? ASH : ASHM);
      }
      s.box(-.6, 26.8, 3.3, .6, 27.6, 4.4, ASH);
      s.bone("mid", "root", v(0, 14, 0));
      for (int side = -1; side <= 1; side += 2) {
         boolean up = kind == 3 && side > 0;
         s.bar(v(side * 1.6, 24.6, -.4), v(side * 7.4, 22.8, -.4), v(0, 0, 1), 5, .9, ASH);
         s.bar(v(side * 1.8, 25, -.6), v(side * 5.6, 24, -.6), v(0, 0, 1), 3.4, .8, ASH);
         s.bar(v(side * 6.6, 23.2, -.4), v(side * 8.8, 20.6, -.2), v(0, 0, 1), 4.2, .8, ASHM);
         if (up) {
            s.bar(v(7.4, 23, 0), v(9.4, 30, 4), v(1, 0, .4), 2.4, .8, ASH);
            s.bar(v(9.4, 29.8, 4), v(8.4, 38, 7), v(1, 0, .4), 1.9, .7, ASH);
            s.bar(v(8.4, 38, 7), v(8, 40.6, 7.6), v(1, 0, 0), 2.2, .7, ASH);
            continue;
         }
         s.bar(v(side * 8.8, 20.8, -.6), v(side * 9.4, 14.4, .4), v(0, 0, 1), 1.6, .6, ASHM);
         s.bar(v(side * 9.3, 14.8, .4), v(side * 5.6, 12.6, 4.6), v(0, 1, .5), 1.7, .7, ASH);
         s.bar(v(side * 5.8, 12.8, 4.4), v(side * 1, 12.2, 5.6), v(0, 1, .5), 1.4, .6, ASH);
      }
      // the folds down the back
      for (int i = 0; i < 7; i++) {
         double x = (i - 3) * 1.9, low = 9 + 6 * h(i, kind, 2);
         s.bar(v(x, 22 - Math.abs(i - 3) * .3, -3 + Math.abs(i - 3) * .3), v(x * 1.08, low, -3.6 + Math.abs(i - 3) * .3), v(1, 0, 0), .8, .5, i % 2 == 0 ? ASHM : ASH);
      }
      if (kind == 1) {
         for (int i = 0; i < 7; i++) {
            double x = (i - 3) * 2.5;
            s.bar(v(x * .8, 24, -2.6), v(x, 15 + Math.abs(i - 3) * 1.4, -4.4 + Math.abs(i - 3) * .4), v(1, 0, 0), 2.1, .6, i % 2 == 0 ? ASH : ASHM);
         }
      }
      s.bone("low", "root", v(0, 4, 0));
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, r = kind == 1 ? 6.4 : 5;
         if (h(i, kind, 3) < .25) {
            continue;
         }
         double y = kind == 1 ? 3 : 7;
         s.bar(v(Math.cos(a) * r, y + 1.4 * h(i, 1, 4), Math.sin(a) * r * .7), v(Math.cos(a) * (r + .5), y - 1.6, Math.sin(a) * (r + .5) * .7), v(-Math.sin(a), 0, Math.cos(a)), 1.8, .5, ASHM);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 2.6 - 1.3, 1.5, 0, side * 2.6 + 1.3, 2.1, 5, ASH);
         s.box(side * 2.6 - 1.1, 2, 3, side * 2.6 + 1.1, 2.5, 4.4, ASHM);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.box(Math.cos(a) * 6 - .5, .02, Math.sin(a) * 5 - .5, Math.cos(a) * 6 + .6, .34, Math.sin(a) * 5 + .5, ASHD);
      }
   }

   /** An iron tray and whoever has lain on it since. The ash falls in; the tray and the tag stay. Head to the north. */
   private static void sleeper(SculptProps s, int n) {
      s.at(0, 0, 0, 0, 1);
      s.bone("tray", "root", v(0, 0, 0));
      s.box(-9.5, 5, -21, 9.5, 6, 21, RUST);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 9.4 - .5, 5.4, -21.4, side * 9.4 + .5, 7.6, 21.4, RUSTR);
         s.box(-9.8, 5.4, side * 21 - .5, 9.8, 7.4, side * 21 + .5, RUSTR);
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(side * 8, 0, e * 16), v(side * 8, 5.2, e * 17), 1.3, SOOT);
         }
         s.limb(v(side * 8, 1.6, -16), v(side * 8, 1.6, 16), .7, SOOT);
      }
      s.limb(v(-3, 6.8, 22), v(3, 6.8, 22), .8, Sculpt.STEEL);
      tag(s, 5.4, -1, 22.4, .36, TAGS[n]);
      if (n == 5) {
         tag(s, -5.4, -1, 22.4, .36, "05519");
      }
      s.bone("a0", "root", v(0, 6, -14));
      s.bone("a1", "root", v(0, 6, -4));
      s.bone("a2", "root", v(0, 6, 10));
      if (n == 5) {
         body(s, -4.4, .74, 0, n);
         body(s, 4.4, .7, 0, n + 1);
         s.bone("a1", "", null);
         s.limb(v(-2.6, 8.4, -2), v(-.2, 7.6, 2), 1.4, ASHM);
         s.limb(v(2.6, 8.2, -2), v(.2, 7.8, 2), 1.3, ASH);
         s.box(-.9, 7.2, 1.4, .9, 8.8, 3.6, ASH);
      } else {
         body(s, 0, n == 3 ? .66 : .96 + .08 * h(n, 1, 1), n % 4 == 2 ? 1 : 0, n);
      }
      if (n == 7) {
         // a small dog, curled up at the feet
         s.bone("a2", "", null);
         s.at(.1, .02, .92, 30, 1);
         s.disc(v(0, 8, 0), v(0, 1, 0), 4, 3.4, 5, ASHM);
         s.disc(v(0, 9.2, 0), v(0, 1, 0), 2.8, 2.4, 4, ASH);
         s.limb(v(3, 8, 1), v(1.4, 8.4, 4.6), 2.6, ASH);
         s.shard(v(3.6, 9.4, .6), v(4.4, 11.4, .2), 1, ASHM);
         s.shard(v(2, 9.4, .8), v(1.8, 11.4, .2), 1, ASHM);
         s.limb(v(-3.6, 7.6, 1), v(-1, 7.4, 4.4), 1.1, ASH);
         s.at(0, 0, 0, 0, 1);
      }
   }

   /** Whole, as they lay: a face, folded hands, the fold of a sleeve; or on their side, knees drawn up. */
   private static void body(SculptProps s, double x, double k, int curled, int seed) {
      double y = 6;
      s.bone("a0", "", null);
      s.disc(v(x, y + 2.6 * k, -14.4 * k), v(0, 1, 0), 3.2 * k, 4 * k, 5, ASH);
      s.disc(v(x, y + 4.6 * k, -14 * k), v(0, 1, 0), 2.3 * k, 1.6 * k, 4, ASH);
      s.box(x - .45 * k, y + 5 * k, -14.2 * k, x + .45 * k, y + 6.1 * k, -12.6 * k, ASH);
      s.box(x - 2 * k, y + 5.1 * k, -15.4 * k, x - .7 * k, y + 5.5 * k, -14.8 * k, ASHD);
      s.box(x + .7 * k, y + 5.1 * k, -15.4 * k, x + 2 * k, y + 5.5 * k, -14.8 * k, ASHD);
      s.limb(v(x, y + 2 * k, -11.6 * k), v(x, y + 2 * k, -9 * k), 2.6 * k, ASHM);
      s.bone("a1", "", null);
      double lean = curled == 1 ? 2.4 : 0;
      s.box(x - 4.6 * k, y, -10 * k, x + 4.6 * k, y + 3 * k, 2 * k, ASHM);
      s.box(x - 3.7 * k, y + 2.8 * k, -9.4 * k, x + 3.7 * k, y + 4.5 * k, 1 * k, ASH);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(x + side * 4.9 * k, y + 2.6 * k, -9 * k), v(x + side * 5.4 * k, y + 2 * k, -2.4 * k), 2.5 * k, ASH);
         s.limb(v(x + side * 5.4 * k, y + 2.2 * k, -2.6 * k), v(x + side * .8 * k, y + 5 * k, -3.6 * k - side * .6), 1.9 * k, ASHM);
         s.box(x + side * 1.2 * k - 1.3 * k, y + 4.7 * k, -5 * k, x + side * 1.2 * k + 1.3 * k, y + 5.7 * k + side * .15, -2.9 * k, ASH);
         for (int i = 0; i < 3; i++) {
            s.bar(v(x + side * (4.2 - i) * k, y + 4.6 * k, -8.6 * k + i * 2.8), v(x + side * (3 - i * .7) * k, y + 4.7 * k, -6.4 * k + i * 2.8), v(1, 0, 0), .5 * k, .5 * k, ASHD);
         }
      }
      s.bone("a2", "", null);
      for (int side = -1; side <= 1; side += 2) {
         double[] hip = v(x + side * 2.2 * k, y + 2.2 * k, 1 * k), knee = v(x + side * 2.3 * k + lean * 1.6, y + (3.1 + lean * .4) * k, 8.6 * k - lean), foot = v(x + side * 2.2 * k - lean, y + 1.7 * k, (17 - lean * 1.6) * k);
         s.limb(hip, knee, 3.4 * k, side < 0 ? ASH : ASHM);
         s.limb(knee, foot, 2.7 * k, ASHM);
         s.bar(foot, v(foot[0] + side * .8, y + 4.4 * k, foot[2] + .8), v(1, 0, 0), 2 * k, 2 * k, ASH);
      }
      // the cloth between
      s.box(x - 3.4 * k, y, 1.4 * k, x + 3.4 * k, y + 2.4 * k, 14 * k, ASHD);
      for (int i = 0; i < 4; i++) {
         s.bar(v(x + (i - 1.5) * 1.7 * k, y + 2.5 * k, 2 * k), v(x + (i - 1.5) * 2 * k, y + 2.3 * k, (11 + 3 * h(seed, i, 4)) * k), v(1, 0, 0), .8 * k, .7 * k, i % 2 == 0 ? ASH : ASHM);
      }
   }

   // ---------------------------------------------------------------- iron

   /** A furnace's door, eight wide and nine high, seen from the hall; it hangs over its mouth until its fires go out. */
   private static void door(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("door", "root", v(0, 0, 1.3));
      double[] tall = {7.1, 8.3, 8.9, 9.1, 9.1, 8.9, 8.3, 7.1};
      for (int i = 0; i < 8; i++) {
         double x = i - 3.5;
         s.box(x - .49, .04, 1.16 + (i & 1) * .05, x + .49, tall[i], 1.42 + (i & 1) * .05, i % 3 == 1 ? RUSTR : RUST);
         for (double y : new double[] {.7, 3.4, 6.2}) {
            s.box(x - .1, y - .1, 1.5, x + .1, y + .1, 1.74, Sculpt.IRON);
         }
         if (i < 7) {
            double a = tall[i], b = tall[i + 1];
            s.limb(v(x, a, 1.32), v(x + 1, b, 1.32), .36, SOOT);
         }
      }
      for (double y : new double[] {.7, 3.4, 6.2}) {
         s.box(-4.05, y - .26, 1.44, 4.05, y + .26, 1.62, SOOT);
      }
      s.box(-4.1, 0, 1.1, 4.1, .34, 1.58, SOOT);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 3.95 - .16, 0, 1.1, side * 3.95 + .16, 7.1, 1.6, SOOT);
         s.ring(v(side * 1.6, 4.8, 1.75), v(0, 0, 1), .42, .13, .13, 8, Sculpt.IRON, 0);
         s.box(side * 1.6 - .16, 5.1, 1.5, side * 1.6 + .16, 5.4, 1.86, Sculpt.IRON);
         for (int i = 0; i < 26; i++) {
            s.bar(v(side * 2.4, 8.7 + i * .52, 1.3), v(side * 2.4, 9.25 + i * .52, 1.3), (i & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .3, .1, SOOT);
         }
      }
      // a small barred eye to look in by
      s.box(-.6, 7.0, 1.4, .6, 7.7, 1.52, SOOT);
      for (int i = 0; i < 3; i++) {
         s.box(-.4 + i * .36, 7.02, 1.5, -.3 + i * .36, 7.68, 1.6, Sculpt.IRON);
      }
   }

   private static void cart(SculptProps s, String bone, double x, double z, double turn) {
      s.blocksAt(x, 0, z, turn);
      s.bone(bone, "root", v(0, 0, 0));
      s.box(-.62, .82, -1.4, .62, .9, 1.4, Sculpt.IRON);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * .64 - .05, .8, -1.46, side * .64 + .05, 1.04, 1.46, RUST);
         s.box(-.68, .8, side * 1.42 - .05, .68, 1.02, side * 1.42 + .05, RUST);
         s.limb(v(side * .5, .3, -1.1), v(side * .5, .3, 1.1), .07, RUSTR);
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(side * .55, .16, e * 1.15), v(side * .55, .84, e * 1.2), .09, RUST);
            s.disc(v(side * .55, .15, e * 1.15), v(1, 0, 0), .15, .08, 4, SOOT);
         }
         s.limb(v(side * .5, .9, 1.42), v(side * .5, 1.3, 1.72), .06, Sculpt.STEEL);
      }
      s.limb(v(-.5, 1.3, 1.72), v(.5, 1.3, 1.72), .08, Sculpt.STEEL);
      s.bar(v(-.2, .93, -1.3), v(-.1, .94, 1.0), v(1, 0, 0), .5, .03, Sculpt.LINEN);
      for (int i = 0; i < 3; i++) {
         s.box(.18, .96 + i * .06, -1.2 + i * .04, .54, 1.01 + i * .06, -.6 - i * .04, i % 2 == 0 ? Sculpt.LINEN : Sculpt.APRON);
      }
   }

   /** All that is drawn and does not move alone, from the hall's middle, in blocks. */
   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      // two flues, riveted, hung from the vault
      for (int side = -1; side <= 1; side += 2) {
         double x = side * 12;
         for (int i = 0; i < 14; i++) {
            double z1 = 41 - i * 6, z0 = z1 - 6;
            s.bone("flue" + side + "_" + i, "root", v(x, 43, z0));
            for (int k = 0; k < 8; k++) {
               double a = Math.PI * (k + .5) / 4;
               s.bar(v(x + Math.cos(a) * 3.7, 43 + Math.sin(a) * 3.7, z1), v(x + Math.cos(a) * 3.7, 43 + Math.sin(a) * 3.7, z0), v(-Math.sin(a), Math.cos(a), 0), 3.1, .3, h(i, k, side) > .7 ? RUSTR : RUST);
            }
            s.ring(v(x, 43, z0 + .4), v(0, 0, 1), 3.98, .34, .8, 8, i % 3 == 0 ? RUSTR : SOOT, 0);
            for (int k = 0; k < 8; k++) {
               double a = Math.PI * k / 4;
               s.box(x + Math.cos(a) * 4.3 - .12, 43 + Math.sin(a) * 4.3 - .12, z0 + .28, x + Math.cos(a) * 4.3 + .12, 43 + Math.sin(a) * 4.3 + .12, z0 + .52, Sculpt.IRON);
            }
            s.limb(v(x - 2.4, 46.2, z0 + .4), v(x - 3, 50.4, z0 + .4), .16, SOOT);
            s.limb(v(x + 2.4, 46.2, z0 + .4), v(x + 3, 50.4, z0 + .4), .16, SOOT);
         }
         s.disc(v(x, 43, 41), v(0, 0, 1), 3.9, .5, 6, SOOT);
         s.bone("rise" + side, "root", v(x, 47, -43));
         for (int k = 0; k < 8; k++) {
            double a = Math.PI * (k + .5) / 4;
            s.bar(v(x + Math.cos(a) * 3.7, 39.4, -43 + Math.sin(a) * 3.7), v(x + Math.cos(a) * 3.7, 54, -43 + Math.sin(a) * 3.7), v(-Math.sin(a), 0, Math.cos(a)), 3.1, .3, k % 3 == 0 ? RUSTR : RUST);
         }
         s.ring(v(x, 48.4, -43), v(0, 1, 0), 4, .34, .8, 8, SOOT, 0);
         s.disc(v(x, 39.4, -43), v(0, 1, 0), 3.9, .5, 6, SOOT);
      }
      for (int lane = 0; lane < 6; lane++) {
         double z = Floor14.middle(lane);
         for (int side = -1; side <= 1; side += 2) {
            // each furnace's pipe: out of the wall over its door, up, and across into the flue
            s.bone("pipe" + lane + side, "root", v(side * 45, 26, z));
            double x = side * 44.6;
            s.disc(v(side * 45.6, 21, z), v(1, 0, 0), 1.7, 1.8, 4, SOOT);
            s.disc(v(x, 27.4, z), v(0, 1, 0), 1.15, 13.4, 4, RUST);
            for (double y : new double[] {22.6, 27, 31.4}) {
               s.disc(v(x, y, z), v(0, 1, 0), 1.42, .5, 4, RUSTR);
            }
            s.box(side * 45.4 - .7, 26.4, z - .25, side * 45.4 + .7, 27.6, z + .25, SOOT);
            s.disc(v(x, 34.2, z), v(side, -.6, 0), 1.35, 1.9, 4, SOOT);
            double[] a = v(x - side * .4, 34.4, z), b = v(side * 15.4, 42.4, z);
            s.bone("over" + lane + side, "root", v(side * 30, 38, z));
            for (int i = 0; i < 4; i++) {
               double[] p = mix(a, b, i / 4.0), q = mix(a, b, (i + 1) / 4.0), d = sub(q, p);
               s.disc(mix(p, q, .5), d, 1.1, Math.sqrt(dot(d, d)), 4, i % 2 == 0 ? RUST : RUSTR);
               s.disc(q, d, 1.4, .5, 4, SOOT);
            }
            // the mouth: an iron lip, bars far in, rails for the door
            s.bone("mouth" + lane + side, "root", v(side * 46, 4, z));
            for (int i = 0; i < 9; i++) {
               double p = Math.PI * i / 9, q = Math.PI * (i + 1) / 9;
               s.bar(v(side * 45.3, 5.4 + Math.sin(p) * 3.9, z + Math.cos(p) * 4.3), v(side * 45.3, 5.4 + Math.sin(q) * 3.9, z + Math.cos(q) * 4.3), v(1, 0, 0), .7, .5, i % 2 == 0 ? SOOT : RUSTR);
            }
            for (int e = -1; e <= 1; e += 2) {
               s.box(side * 45.3 - .3, 0, z + e * 4.3 - .22, side * 45.3 + .3, 5.6, z + e * 4.3 + .22, SOOT);
               s.box(side * 45.1 - .16, 5.6, z + e * 4.35 - .12, side * 45.1 + .16, 19.4, z + e * 4.35 + .12, RUST);
               s.disc(v(side * 45.1, 20.4, z + e * 2.4), v(0, 0, 1), .8, .4, 5, RUSTR);
            }
            s.box(side * 45.4 - .5, 20.9, z - 4.8, side * 45.4 + .5, 21.5, z + 4.8, SOOT);
            s.bone("bars" + lane + side, "root", v(side * 50.6, 4, z));
            for (int i = 0; i < 8; i++) {
               s.limb(v(side * 50.6, 0, z - 3.5 + i), v(side * 50.6, 8.8, z - 3.5 + i), .28, SOOT);
            }
            for (double y : new double[] {1.6, 4.8, 7.6}) {
               s.limb(v(side * 50.45, y, z - 4), v(side * 50.45, y, z + 4), .24, RUST);
            }
         }
      }
      // brick lamps: a coal in an iron cage on every pier
      int lamp = 0;
      for (int[] pier : Floor14.piers()) {
         double x = pier[0] + 1.5, z = pier[1] + 4.0;
         s.bone("lamp" + lamp++, "root", v(x, 5, z));
         s.box(x - .1, 5.9, z - .5, x + .1, 6.1, z + .1, SOOT);
         s.box(x - .34, 5.55, z - .24, x + .34, 5.7, z + .44, RUSTR);
         s.box(x - .3, 4.45, z - .2, x + .3, 4.58, z + .4, RUSTR);
         s.box(x - .2, 4.58, z - .1, x + .2, 5.1, z + .3, EMBER);
         s.bar(v(x - .05, 5, z + .1), v(x + .05, 5.4, z + .12), v(1, 0, .4), .2, .2, HOT);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3;
            s.limb(v(x + Math.cos(a) * .28, 4.5, z + .1 + Math.sin(a) * .28), v(x + Math.cos(a) * .3, 5.6, z + .1 + Math.sin(a) * .3), .05, SOOT);
         }
         s.limb(v(x, 5.68, z + .1), v(x, 6, z), .08, SOOT);
      }
      chute(s, 0, 0, -3, 3, 53, 13.4);
      chute(s, 1, 30, 11, 1.3, 47, 10);
      chute(s, 2, 30, -17, 1.3, 47, 10);
      // iron ties from pier to pier, and chains nobody has taken down
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 4; i++) {
            double z = 18 - i * 14 - .5;
            s.bone("tie" + side + i, "root", v(side * 20.5, 24, z));
            s.limb(v(side * 20.5, 24, z + 5.2), v(side * 20.5, 24, z - 5.2), .22, RUST);
            s.limb(v(side * 20.5, 24, z + .8), v(side * 20.5, 24, z - .8), .5, RUSTR);
            s.bone("chain" + side + i, "root", v(side * 26, 24, z + 3));
            double cx = side * (25 + 3 * h(i, side, 1)), cz = z + 6 * h(i, side, 2) - 3, low = 13 + 9 * h(i, side, 3);
            for (double y = low; y < 44; y += .84) {
               s.bar(v(cx, y, cz), v(cx, y + .92, cz), ((int)(y / .84) & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .42, .14, SOOT);
            }
            s.limb(v(cx, low, cz), v(cx + .3, low - .8, cz), .2, RUST);
            s.limb(v(cx + .3, low - .8, cz), v(cx - .3, low - 1.2, cz), .2, RUST);
            s.limb(v(cx - .3, low - 1.2, cz), v(cx - .45, low - .7, cz), .16, RUST);
         }
      }
      wall(s);
      for (int i = 0; i < 6; i++) {
         cart(s, "cart" + i, i < 3 ? -11.5 : 11.5, 50.5 + i % 3 * 4, 0);
      }
      for (int i = 0; i < Floor14.CARTS.length; i++) {
         cart(s, "stray" + i, Floor14.CARTS[i][0], Floor14.CARTS[i][1], Floor14.CARTS[i][2]);
      }
      s.blocksAt(0, 0, 0, 0);
      // lamps of the tunnel
      for (int i = 0; i < 10; i++) {
         double z = 40.5 - i * 9;
         s.bone("under" + i, "root", v(-30, -4, z));
         s.box(-29.9, -3.6, z - .14, -29.4, -3.4, z + .14, SOOT);
         s.box(-30.1, -4.3, z - .2, -29.7, -3.8, z + .2, EMBER);
         for (int e = -1; e <= 1; e += 2) {
            s.box(-30.2, -4.4, z + e * .26 - .03, -29.6, -3.5, z + e * .26 + .03, RUST);
            s.box(-30.2, -4.4 + (e + 1) * .42, z - .28, -29.6, -4.32 + (e + 1) * .42, z + .28, RUST);
         }
      }
   }

   private static void chute(SculptProps s, int n, double x, double z, double r, double top, double low) {
      int sides = n == 0 ? 12 : 8;
      double wide = 2 * r * Math.tan(Math.PI / sides) * 1.03;
      for (int i = 0; i < 6; i++) {
         double y0 = low + (top - low) * i / 6, y1 = low + (top - low) * (i + 1) / 6;
         s.bone("chute" + n + "_" + i, "root", v(x, y0, z));
         for (int k = 0; k < sides; k++) {
            double a = Math.PI * 2 * k / sides;
            s.bar(v(x + Math.cos(a) * r, y0, z + Math.sin(a) * r), v(x + Math.cos(a) * r, y1, z + Math.sin(a) * r), v(-Math.sin(a), 0, Math.cos(a)), wide, .24, h(i, k, n) > .72 ? RUSTR : RUST);
         }
         s.ring(v(x, y1 - .3, z), v(0, 1, 0), r + .2, .26, .7, sides, SOOT, 0);
      }
      s.bone("chute" + n + "_0", "", null);
      // its brass rim, from floor 5's round hatch
      for (int k = 0; k < sides; k++) {
         double a = Math.PI * 2 * k / sides;
         s.bar(v(x + Math.cos(a) * (r + .1), low + 1.3 * r / 3, z + Math.sin(a) * (r + .1)), v(x + Math.cos(a) * r * 1.34, low - 1.3 * r / 3, z + Math.sin(a) * r * 1.34), v(-Math.sin(a), 0, Math.cos(a)), wide * 1.3, .26,
            k % 4 == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
      }
      s.ring(v(x, low - 1.3 * r / 3, z), v(0, 1, 0), r * 1.36, .3, .34, sides, Sculpt.BRASS, 0);
      double edge = x - r * 1.36, y = low - 1.4 * r / 3;
      s.bone("lid" + n, "root", v(edge, y, z));
      s.disc(v(edge + r * 1.3, y - .12, z), v(0, 1, 0), r * 1.26, .22, 7, Sculpt.OLDBRASS);
      s.ring(v(edge + r * 1.3, y - .16, z), v(0, 1, 0), r * 1.22, .3, .4, sides, Sculpt.BRASS, 0);
      s.limb(v(edge + r * .2, y - .3, z), v(edge + r * 2.4, y - .3, z), .22, Sculpt.BRASS);
      s.limb(v(edge + r * 1.3, y - .3, z - r * 1.1), v(edge + r * 1.3, y - .3, z + r * 1.1), .22, Sculpt.BRASS);
      s.disc(v(edge + r * 1.3, y - .34, z), v(0, 1, 0), r * .24, .3, 5, Sculpt.GOLD);
   }

   /** The wall of names, cold: black glazed tiles, and writing as black as they are. */
   private static void wall(SculptProps s) {
      double z = -60.5;
      for (int i = 0; i < 20; i++) {
         for (int k = 0; k < 20; k++) {
            if (k % 5 == 0) {
               s.bone("tiles" + i / 5 + "_" + k / 5, "root", v(-24 + i / 5 * 16, 5 + k / 5 * 11, z));
            }
            double x = -32.5 + i * 3.25, y = k * 2.3;
            s.box(x + .02, y + .02, z, x + 3.23, y + 2.28, z + .11 + .03 * h(i, k, 1), GLAZE);
         }
      }
      s.bone("cold", "root", v(0, 2, z));
      twelve(s, z + .15, .03, COLDINK, COLDINK);
      s.bone("coldlast", "root", v(26, 5, z));
      last(s, z + .15, .03, COLDINK);
      // the one that is wiped: clean, white, hollow as a step is
      s.bone("wiped", "root", v(-20, 2, z));
      s.box(-20.75, 1.45, z + .1, -19.25, 2.75, z + .155, PORCELAIN);
      s.disc(v(-20, 2.1, z + .16), v(0, 0, 1), .42, .012, 6, mat(Sculpt.TILE, 0, .8, 0xb9b5ac));
      s.disc(v(-19.97, 2.12, z + .168), v(0, 0, 1), .24, .012, 5, mat(Sculpt.TILE, 0, .8, 0xa29e96));
      write(s, "00003", -20.5, 1.1, z + .15, .055, .04, INKASH);
      // the ladder, a pot, a brush
      s.bone("ladder", "root", v(25.4, 4, z + 1));
      for (int e = 0; e < 2; e++) {
         s.limb(v(24.7 + e * 1.4, 0, z + 3.4), v(24.7 + e * 1.4, 9.4, z + .3), .16, RUST);
      }
      for (int i = 0; i < 17; i++) {
         double t = (i + .7) / 17.4;
         s.limb(v(24.7, 9.4 * t, z + 3.4 - 3.1 * t), v(26.1, 9.4 * t, z + 3.4 - 3.1 * t), .1, i == 9 ? RUSTR : RUST);
      }
      s.bone("pot", "root", v(23.6, .3, z + 6));
      s.disc(v(23.6, .26, z + 6), v(0, 1, 0), .26, .5, 5, RUST);
      s.disc(v(23.6, .5, z + 6), v(0, 1, 0), .3, .07, 5, RUSTR);
      s.disc(v(23.6, .52, z + 6), v(0, 1, 0), .22, .07, 5, SOOT);
      s.limb(v(24.1, .06, z + 5.6), v(24.8, .07, z + 6.1), .07, Sculpt.SPRUCE);
      s.bar(v(24.8, .07, z + 6.1), v(25.06, .06, z + 6.28), v(0, 1, 0), .06, .16, SOOT);
   }
}
