import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Concept art for gate e8, The Fox Wedding, and its Lord, the Groom (docs/gates/e8-fox-wedding.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptE8.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptE8 docs/shots/gates/worlds <scale> <samples> [figure]
 * The figures are the game's own (GateE8Shapes): only the place round them is drawn here.
 */
public class GateConceptE8 extends GateConcept {
   static final Mat FUR = mat(CLOTH, .03, .1, 0xc8662c, 0xba5a24, 0xd67436), WHITE = mat(CLOTH, .1, .1, 0xf2ead8, 0xe8dfcb, 0xfaf4e6), SOCK = mat(CLOTH, 0, .1, 0x2c1c18, 0x241613), NOSE = mat(METAL, 0, .6, 0x17100f),
      SLIT = mat(GLOW, 1.3, 0, 0xffd870), INDIGO = mat(CLOTH, .02, .05, 0x2a3668, 0x232d5a, 0x334076), IVORY = mat(CLOTH, .06, .05, 0xe9dfc4, 0xddd2b4, 0xf3ebd4), PLUM = mat(CLOTH, .02, .05, 0x5c2a52, 0x4e2246, 0x6a3460), OCHRE = mat(CLOTH, .03, .05, 0xc89a48, 0xb88a3c, 0xd6aa58),
      BLACKC = mat(CLOTH, .01, .1, 0x1c1a24, 0x17151e, 0x24212d), LACQUER = mat(METAL, 0, .9, 0x17141a, 0x120f14, 0x1f1b23), GILDED = mat(METAL, .08, .9, 0xe0ae44, 0xcf9d38, 0xeebe58), STRAW = mat(CLOTH, .03, .1, 0xcdb072, 0xbc9f62, 0xdcc084), CANE = mat(CLOTH, .02, .3, 0x9c7a44, 0x8c6c3a),
      FOXFIRE = mat(GLOW, 1.5, 0, 0x6fd8ff, 0x8ae2ff, 0x58c8f6), FIREHEART = mat(GLOW, 2.2, 0, 0xe4faff), LAMPPAPER = mat(GLOW, .95, 0, 0xcdeef6, 0xbfe6f2), SHADOW = mat(CLOTH, 0, 0, 0x2b3324, 0x2b3324), GREYSTONE = mat(ROCK, .02, .05, 0x8f928a, 0x82857d, 0x9c9f96), LICHEN = mat(ROCK, .02, 0, 0x7c9048, 0x6e823e);

   // ---- what every fox has

   /** A fox's head, its middle at this height and depth. */
   static void face(GateConceptE8 s, double y, double z, double k, Mat fur, boolean shut) {
      s.box(-4 * k, y, z - 4 * k, 4 * k, y + 6.6 * k, z + 3.4 * k, fur);
      s.box(-3.6 * k, y - .5 * k, z - 2 * k, 3.6 * k, y + 2 * k, z + 4 * k, WHITE);
      s.bar(v(0, y + 2.7 * k, z + 3 * k), v(0, y + 2.1 * k, z + 9.4 * k), v(1, 0, 0), 3.5 * k, 2.1 * k, fur);
      s.bar(v(0, y + 1.3 * k, z + 3 * k), v(0, y + 1.1 * k, z + 8.8 * k), v(1, 0, 0), 3 * k, 1.6 * k, WHITE);
      s.box(-.9 * k, y + 2 * k, z + 9 * k, .9 * k, y + 3.4 * k, z + 10.3 * k, NOSE);
      for (int e = -1; e <= 1; e += 2) {
         s.shard(v(e * 3 * k, y + 2.4 * k, z), v(e * 7.6 * k, y - .8 * k, z - 2.4 * k), 3.2 * k, WHITE);
         s.shard(v(e * 2.7 * k, y + 5.4 * k, z - k), v(e * 4.6 * k, y + 13.4 * k, z - 2.4 * k), 3.5 * k, fur);
         s.bar(v(e * 2.8 * k, y + 6.6 * k, z + .8 * k), v(e * 3.9 * k, y + 10.6 * k, z - .5 * k), v(1, 0, 0), 1.5 * k, .5 * k, SOCK);
         s.limb(v(e * 4.1 * k, y + 11.4 * k, z - 2.1 * k), v(e * 4.7 * k, y + 13.8 * k, z - 2.5 * k), 1.4 * k, SOCK);
         if (shut) {
            s.limb(v(e * 1.4 * k, y + 4.6 * k, z + 3.5 * k), v(e * 2.6 * k, y + 4 * k, z + 3.5 * k), .55 * k, SOCK);
            s.limb(v(e * 2.6 * k, y + 4 * k, z + 3.5 * k), v(e * 4 * k, y + 5 * k, z + 3 * k), .55 * k, SOCK);
            s.limb(v(e * 4.05 * k, y + 3.4 * k, z + 1.4 * k), v(e * 4.05 * k, y + 2.6 * k, z - 1.6 * k), .7 * k, GILDED);
         } else {
            s.limb(v(e * 1.5 * k, y + 3.9 * k, z + 3.5 * k), v(e * 3.6 * k, y + 5.1 * k, z + 3.1 * k), 1.05 * k, SOCK);
            s.limb(v(e * 1.7 * k, y + 4.1 * k, z + 3.75 * k), v(e * 3.3 * k, y + 5 * k, z + 3.4 * k), .7 * k, SLIT);
         }
      }
   }

   /** A brush of a tail in two bones, going back and up from here. */
   static void brush(GateConceptE8 s, String name, String on, double y, double z, double k, Mat fur) {
      double[][] at = {{0, 0, 1.3}, {-1.2, -2.6, 2.1}, {-1.4, -5.4, 3}, {-.4, -8.2, 3.5}, {1.6, -10.8, 3.3}, {4.4, -12.6, 2.6}, {7.4, -13, 1.5}};
      s.bone(name, on, v(0, y, z));
      for (int i = 0; i + 1 < at.length; i++) {
         if (i == 3) {
            s.bone(name + "2", name, v(0, y + at[3][0] * k, z + at[3][1] * k));
         }
         double[] a = v(0, y + at[i][0] * k, z + at[i][1] * k), b = v(0, y + at[i + 1][0] * k, z + at[i + 1][1] * k);
         s.disc(mix(a, b, .5), sub(b, a), (at[i][2] + at[i + 1][2]) * .5 * k, 3.5 * k, 4, i >= 4 ? WHITE : fur);
      }
      s.shard(v(0, y + 7 * k, z - 13 * k), v(0, y + 10.6 * k, z - 12 * k), 2 * k, WHITE);
   }

   /** Legs, coat and arms of a fox on its hind feet; {@code robe} down to the ground, or a short coat. */
   static void upright(GateConceptE8 s, String n, double k, Mat coat, Mat trim, boolean robe) {
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone(n + "leg" + side, n + "all", v(e * 2.1 * k, 9 * k, 0));
         s.limb(v(e * 2.1 * k, 9.4 * k, 0), v(e * 2.3 * k, 4.6 * k, -1.3 * k), 2.9 * k, FUR);
         s.limb(v(e * 2.3 * k, 5 * k, -1.3 * k), v(e * 2.3 * k, .8 * k, 0), 1.9 * k, SOCK);
         s.box(e * 2.3 * k - 1.3 * k, 0, -1.2 * k, e * 2.3 * k + 1.3 * k, 1.3 * k, 3.2 * k, SOCK);
      }
      s.bone(n + "body", n + "all", v(0, 9 * k, 0));
      double foot = robe ? 1.6 : 7.4;
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * (i + .5) / 8, c = Math.sin(a), d = Math.cos(a), r = robe ? 5.6 : 5;
         s.bar(v(c * r * k, foot * k, d * r * .86 * k), v(c * 3.4 * k, 12.4 * k, d * 2.9 * k), v(d, 0, -c), 4.3 * k, .9 * k, coat);
         s.bar(v(c * (r + .15) * k, foot * k, d * (r + .15) * .86 * k), v(c * (r - .1) * k, (foot + 1.3) * k, d * (r - .1) * .86 * k), v(d, 0, -c), 4.4 * k, 1.1 * k, trim);
      }
      s.box(-3.6 * k, 11.6 * k, -2.8 * k, 3.6 * k, 18 * k, 2.8 * k, coat);
      s.box(-4 * k, 11.4 * k, -3.2 * k, 4 * k, 13.4 * k, 3.2 * k, trim);
      s.box(-2.2 * k, 11 * k, -4.6 * k, 2.2 * k, 14.4 * k, -3 * k, trim);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 2.4 * k, 18.3 * k, 2.4 * k), v(-e * .7 * k, 13 * k, 3.1 * k), v(1, 0, 0), 1.3 * k, .7 * k, trim);
      }
      s.box(-1.3 * k, 15.6 * k, 2.2 * k, 1.3 * k, 18.6 * k, 3.4 * k, WHITE);
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone(n + "arm" + side, n + "body", v(e * 3.9 * k, 17 * k, 0));
         s.limb(v(e * 3.9 * k, 17 * k, 0), v(e * 5.2 * k, 12.6 * k, 2.6 * k), 2.7 * k, coat);
         s.bar(v(e * 5.2 * k, 13.4 * k, 1.6 * k), v(e * 5.2 * k, 12 * k, 6 * k), v(1, 0, 0), 2.8 * k, 3.6 * k, coat);
         s.bar(v(e * 5.2 * k, 11.9 * k, 5.2 * k), v(e * 5.2 * k, 11.7 * k, 6.4 * k), v(1, 0, 0), 3 * k, 3.9 * k, trim);
         s.disc(v(e * 5.2 * k, 12.6 * k, 7.2 * k), v(0, 0, 1), 1.3 * k, 1.8 * k, 4, SOCK);
      }
      s.bone(n + "head", n + "body", v(0, 18 * k, .4 * k));
      s.limb(v(0, 17.4 * k, 0), v(0, 19.6 * k, .6 * k), 3.6 * k, FUR);
   }

   /** What lies on the ground on the side away from the sun: this always is a fox. Long things point to +z. */
   static void foxShade(GateConceptE8 s, double k) {
      s.bone("shadow", "root", v(0, 0, 0));
      foxShadow(s, k);
   }

   static void slab(GateConceptE8 s, double x0, double z0, double x1, double z1, double wide, double k, double y) {
      s.bar(v(x0 * k, y, z0 * k), v(x1 * k, y, z1 * k), v(1, 0, 0), wide * k, .34, SHADOW);
   }

   /** Standing up, in a coat, with its ears and its brush. */
   static void foxShadow(GateConceptE8 s, double k) {
      slab(s, 0, -2, 0, 8, 11, k, .5);
      slab(s, 0, 7, 0, 22, 9, k, .54);
      slab(s, 0, 20, 0, 31, 7.4, k, .5);
      slab(s, 0, 31, 0, 42, 9.4, k, .56);
      slab(s, -3, 38, -9, 41, 3.6, k, .52);
      for (int e = -1; e <= 1; e += 2) {
         slab(s, e * 2.9, 40, e * 4.6, 51, 3.8, k, .6);
         slab(s, e * 4.4, 49, e * 5.2, 55.4, 1.9, k, .64);
      }
      slab(s, 4, 9, 11, 15, 5, k, .58);
      slab(s, 10, 13, 14, 23, 6.2, k, .62);
      slab(s, 14, 22, 12.6, 31, 4.4, k, .66);
      slab(s, 12.8, 30, 11, 35, 2, k, .7);
   }

   /** A man, bareheaded, his hands at his sides. */
   static void manShadow(GateConceptE8 s, double k) {
      for (int e = -1; e <= 1; e += 2) {
         slab(s, e * 3.4, -3, e * 2.9, 27, 3.6, k, .5 + e * .02);
         slab(s, e * 9.6, 25, e * 7, 46, 2.7, k, .58 + e * .02);
      }
      slab(s, 0, 25, 0, 33, 8.4, k, .55);
      slab(s, 0, 31, 0, 45, 9.8, k, .6);
      slab(s, 0, 42.6, 0, 47.4, 15.4, k, .65);
      slab(s, 0, 46, 0, 53, 2.8, k, .68);
      slab(s, 0, 51.6, 0, 61, 5.6, k, .72);
      slab(s, 0, 53, 0, 59.6, 7.6, k, .76);
   }

   /** Blue fire, about this high. */
   static void wisp(GateConceptE8 s, double x, double y, double z, double k) {
      s.shard(v(x, y, z), v(x + .5 * k, y + 6 * k, z), 3 * k, FOXFIRE);
      s.shard(v(x - .9 * k, y + .2 * k, z + .3 * k), v(x - 1.8 * k, y + 3.6 * k, z), 1.7 * k, FOXFIRE);
      s.shard(v(x + 1.1 * k, y + .2 * k, z - .2 * k), v(x + 2 * k, y + 3 * k, z), 1.6 * k, FOXFIRE);
      s.disc(v(x, y + 1.1 * k, z), v(0, 0, 1), 1.1 * k, 3.3 * k, 4, FIREHEART);
   }

   /** A paper lantern hanging from here, blue fire in it. */
   static void lantern(GateConceptE8 s, double x, double y, double z, double k) {
      s.limb(v(x, y, z), v(x, y - 1.6 * k, z), .4 * k, SOCK);
      double[] r = {1.7, 2.6, 3, 3, 2.6, 1.7};
      for (int i = 0; i < 6; i++) {
         s.disc(v(x, y - (2.3 + i * 1.15) * k, z), v(0, 1, 0), r[i] * k, 1.1 * k, 4, LAMPPAPER);
         if (i < 5) {
            s.disc(v(x, y - (2.88 + i * 1.15) * k, z), v(0, 1, 0), (r[i] + r[i + 1]) * .5 * k + .14 * k, .22 * k, 4, INDIGO);
         }
      }
      s.disc(v(x, y - 1.6 * k, z), v(0, 1, 0), 1.9 * k, .7 * k, 4, LACQUER);
      s.disc(v(x, y - 8.9 * k, z), v(0, 1, 0), 1.9 * k, .7 * k, 4, LACQUER);
      s.limb(v(x, y - 9 * k, z), v(x, y - 12.4 * k, z), .6 * k, GILDED);
   }

   // ---- the procession

   static void linkboy(GateConceptE8 s) {
      s.bone("all", "root", v(0, 0, 0));
      upright(s, "", 1, INDIGO, IVORY, false);
      face(s, 18.6, .6, .92, FUR, false);
      // a cloth tied round its brow
      s.box(-4, 23.1, -3.3, 4, 24.3, 3.9, IVORY);
      s.shard(v(3.6, 23.6, -3), v(6.4, 21.4, -5.6), 1.2, IVORY);
      brush(s, "tail", "body", 10, -3, .95, FUR);
      s.bone("pole", "armR", v(-5.2, 12.6, 7.2));
      s.limb(v(-5.2, 4, 3.2), v(-5.2, 34, 17), .95, CANE);
      s.limb(v(-5.2, 33.6, 16.8), v(-5.2, 34.6, 20.4), .8, CANE);
      s.bone("lamp", "pole", v(-5.2, 34.4, 20));
      lantern(s, -5.2, 34.4, 20, 1.05);
      foxShade(s, .62);
   }

   static void rainkeeper(GateConceptE8 s) {
      s.bone("all", "root", v(0, 0, 0));
      upright(s, "", 1.16, OCHRE, PLUM, true);
      face(s, 21.6, .7, 1.02, FUR, false);
      // a comb with three flowers
      s.disc(v(0, 28.7, -1.6), v(0, .3, 1), 3.2, .7, 6, GILDED);
      for (int i = -1; i <= 1; i++) {
         s.disc(v(i * 2.2, 29.8 - Math.abs(i) * .8, -1), v(0, .5, 1), 1.2, .8, 4, i == 0 ? IVORY : PLUM);
      }
      brush(s, "tail", "body", 10.6, -4.4, 1.05, FUR);
      s.bone("umb", "armR", v(-6, 14.6, 8.4));
      s.limb(v(-6, 3, 8.4), v(-6, 43, 8.4), 1, CANE);
      s.limb(v(-6, 42, 8.4), v(-6, 46, 8.4), 1.6, LACQUER);
      s.bone("open", "umb", v(-6, 34, 8.4));
      canopy(s, -6, 43, 8.4, 1, PLUM, IVORY);
      s.bone("shut", "umb", v(-6, 34, 8.4));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(-6 + 2.4 * Math.cos(a), 24, 8.4 + 2.4 * Math.sin(a)), v(-6 + .7 * Math.cos(a), 43, 8.4 + .7 * Math.sin(a)), 1.9, i % 2 == 0 ? PLUM : IVORY);
      }
      foxShade(s, .74);
   }

   /** An open umbrella of oiled paper, its top here: nineteen units to the rim. */
   static void canopy(GateConceptE8 s, double x, double y, double z, double k, Mat one, Mat two) {
      int n = 14;
      double[] r = {1, 7.4, 13.6, 19}, h = {0, -2.2, -5, -8.6};
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, c = Math.cos(a), d = Math.sin(a);
         for (int j = 0; j < 3; j++) {
            s.bar(v(x + c * r[j] * k, y + h[j] * k, z + d * r[j] * k), v(x + c * r[j + 1] * k, y + h[j + 1] * k, z + d * r[j + 1] * k), v(-d, 0, c), 2 * Math.PI * (j == 0 ? 5.4 : r[j + 1] * .97) / n * k, .5 * k, j == 1 ? two : one);
         }
         double b = a + Math.PI / n;
         s.limb(v(x + Math.cos(b) * 1.5 * k, y - .9 * k, z + Math.sin(b) * 1.5 * k), v(x + Math.cos(b) * 18.6 * k, y - 9.1 * k, z + Math.sin(b) * 18.6 * k), .45 * k, CANE);
      }
   }

   static void bearer(GateConceptE8 s, String n, double z) {
      s.at(0, 0, z / 16, 0, 1);
      s.bone(n + "all", "all", v(0, 0, 0));
      upright(s, n, 1.08, BLACKC, OCHRE, false);
      face(s, 20, .6, .96, FUR, false);
      brush(s, n + "tail", n + "body", 10.6, -3.4, .9, FUR);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 10, 23.6, d * 10), v(c * .6, 29.4, d * .6), v(-d, 0, c), 4.4, .6, STRAW);
      }
      s.at(0, 0, 0, 0, 1);
   }

   /** Two foxes and what they carry between them. */
   static void dowry(GateConceptE8 s) {
      s.bone("all", "root", v(0, 0, 0));
      bearer(s, "f", 19);
      bearer(s, "b", -19);
      s.bone("beam", "all", v(0, 22.4, 0));
      s.limb(v(5, 22.4, -31), v(5, 22.4, 31), 2.4, CANE);
      s.bone("sling", "beam", v(5, 22.4, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(5, 22.6, e * 2), v(5, 17.2, e * 9.4), .9, GILDED);
         s.limb(v(5, 22.6, e * 2), v(5, 22.6, e * 3.4), 3.2, GILDED);
      }
      s.box(-3, 4, -11, 13, 14.4, 11, LACQUER);
      s.box(-3.4, 3.4, -11.4, 13.4, 5, 11.4, GILDED);
      for (int e = -1; e <= 1; e += 2) {
         s.box(5 + e * 8.2 - .6, 4, -11.5, 5 + e * 8.2 + .6, 14.4, -9.4, GILDED);
         s.box(5 + e * 8.2 - .6, 4, 9.4, 5 + e * 8.2 + .6, 14.4, 11.5, GILDED);
         s.disc(v(5 + e * 8.1, 9.6, 0), v(1, 0, 0), 3.2, .6, 6, GILDED);
         s.disc(v(5 + e * 8.3, 9.6, 0), v(1, 0, 0), 1.5, .7, 5, LACQUER);
      }
      s.box(-2, 13.6, -10, 12, 14.7, 10, FOXFIRE);
      s.bone("lid", "sling", v(13, 14.6, 0));
      s.box(-3.4, 14.6, -11.4, 13.4, 17.4, 11.4, LACQUER);
      s.box(-3.6, 14.5, -11.6, 13.6, 15.4, 11.6, GILDED);
      s.box(4, 17.2, -11.5, 6, 17.8, 11.5, GILDED);
      s.bone("shadow", "root", v(0, 0, 0));
      slab(s, 0, 0, 0, 30, 20, 1, .5);
   }

   // ---- the Groom: fifty-eight units to the crown of his hat

   static final int SLATS = 9;

   static void groom(GateConceptE8 s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("robe", "all", v(0, 24, 0));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * (i + .5) / 16, c = Math.sin(a), d = Math.cos(a), r = i % 2 == 0 ? 11.6 : 10.6;
         boolean front = d > .9;
         s.bar(v(c * r, .4, d * r), v(c * 8.4, 11, d * 7.8), v(d, 0, -c), 4.8, 1, front ? IVORY : BLACKC);
         s.bar(v(c * 8.4, 10.6, d * 7.8), v(c * 5.6, 25, d * 5), v(d, 0, -c), 3.5, 1, front ? IVORY : BLACKC);
         s.bar(v(c * (r + .2), .3, d * (r + .2)), v(c * (r - .5), 3, d * (r - .5)), v(d, 0, -c), 4.9, 1.2, front ? GILDED : IVORY);
      }
      s.bone("body", "all", v(0, 24, 0));
      s.box(-5.6, 23, -4.4, 5.6, 34, 4.4, BLACKC);
      s.box(-7, 33, -4.8, 7, 42.6, 4.6, BLACKC);
      s.box(-6.1, 23.6, -5, 6.1, 28.4, 5, GILDED);
      s.box(-6.3, 25.4, -5.2, 6.3, 26.6, 5.2, LACQUER);
      s.disc(v(0, 26, 5.4), v(0, 0, 1), 2.2, .9, 6, IVORY);
      for (int e = -1; e <= 1; e += 2) {
         // shoulders like two wings
         s.bar(v(e * 3, 42.2, -.4), v(e * 17.6, 46.4, -1.4), v(0, 0, 1), 11, 1.3, BLACKC);
         s.bar(v(e * 16.8, 46.2, -1.4), v(e * 18.2, 46.7, -1.4), v(0, 0, 1), 11.6, 1.7, GILDED);
         s.bar(v(e * 3.6, 42.8, 4.6), v(e * 17.4, 46.8, 4), v(0, 0, 1), 1, 1.5, IVORY);
         s.bar(v(e * 6.8, 43, 4.9), v(e * 3, 28.4, 5), v(1, 0, 0), 5.4, 1, BLACKC);
         s.bar(v(e * 3.6, 43.4, 4.9), v(-e * .9, 28.4, 5.5), v(1, 0, 0), 2.2, .9, IVORY);
         s.disc(v(e * 6.2, 37.6, 5.6), v(0, 0, 1), 1.7, .5, 6, GILDED);
      }
      s.bone("head", "body", v(0, 42, .6));
      s.limb(v(0, 41.6, 0), v(0, 45.6, .8), 4.6, WHITE);
      face(s, 44.6, .8, 1.06, WHITE, true);
      s.bone("hat", "head", v(0, 52, 0));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 14.6, 49.8, d * 14.6), v(c * 7, 54, d * 7), v(-d, 0, c), 5.5, .7, LACQUER);
         s.bar(v(c * 7.6, 53.7, d * 7.6), v(c * .6, 58, d * .6), v(-d, 0, c), 2.8, .7, LACQUER);
         s.bar(v(c * 14.9, 49.6, d * 14.9), v(c * 13.9, 50.3, d * 13.9), v(-d, 0, c), 5.9, 1, GILDED);
      }
      s.disc(v(0, 58.2, 0), v(0, 1, 0), 1.5, 1.6, 5, GILDED);
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * 6, 52, 1), v(e * 4.6, 44.4, 1.6), .6, GILDED);
         s.limb(v(e * 4.6, 44.4, 1.6), v(e * 1, 41, 6), .6, GILDED);
         s.limb(v(e * .8, 41, 6), v(e * 1.6, 33.6, 6.4), .8, GILDED);
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone("arm" + side, "body", v(e * 8, 41, 0));
         s.limb(v(e * 7, 41.4, 0), v(e * 12, 31.6, 1.6), 5.6, BLACKC);
         s.bone("fore" + side, "arm" + side, v(e * 12, 31.6, 1.6));
         s.bar(v(e * 12, 32.4, .6), v(e * 12, 28.6, 11), v(1, 0, 0), 5.2, 5, BLACKC);
         s.bar(v(e * 12, 31, 5.4), v(e * 12.4, 13, 6.6), v(0, 0, 1), 10, 1.6, BLACKC);
         s.bar(v(e * 12.4, 14.4, 6.5), v(e * 12.4, 12.4, 6.7), v(0, 0, 1), 10.4, 2, IVORY);
         s.bar(v(e * 12.1, 30, 10.8), v(e * 12.4, 13, 11.6), v(1, 0, 0), 2, .9, IVORY);
         s.disc(v(e * 12, 28.4, 12.6), v(0, 0, 1), 1.9, 2.8, 5, WHITE);
         for (int i = -1; i <= 1; i++) {
            s.limb(v(e * 12 + i * 1.1, 28.2, 13.4), v(e * 12 + i * 1.3, 27, 15.4), .75, SOCK);
         }
      }
      // the fan: nine slats on one pin. All shut they lie on one another
      s.bone("fan", "foreR", v(-12, 28.4, 13.4));
      s.disc(v(-12, 28.4, 13.4), v(0, 0, 1), 1.1, 3.4, 5, GILDED);
      for (int i = 0; i < SLATS; i++) {
         double z = 12.2 + i * .28;
         s.bone("s" + i, "fan", v(-12, 28.4, 13.4));
         s.bar(v(-12, 27, z), v(-12, 41, z), v(1, 0, 0), 1.3, .26, i == 0 || i == SLATS - 1 ? GILDED : LACQUER);
         s.bar(v(-12, 38, z), v(-12, 45, z), v(1, 0, 0), 4.6, .22, IVORY);
         s.bar(v(-12, 44.6, z), v(-12, 52, z), v(1, 0, 0), 7, .22, i > 2 && i < 6 ? GILDED : IVORY);
         s.bar(v(-12, 51.6, z), v(-12, 57, z), v(1, 0, 0), 9.3, .22, INDIGO);
         s.bar(v(-12, 56.6, z), v(-12, 58, z), v(1, 0, 0), 9.9, .26, GILDED);
      }
      train(s);
      s.bone("shadow", "root", v(0, 0, 0));
      s.bone("man", "shadow", v(0, 0, 0));
      manShadow(s, 1.62);
      s.bone("fox", "shadow", v(0, 0, 0));
      foxShadow(s, 1.62);
   }

   static final int TAILS = 5;

   /** His own tail, as long as a bride's train. */
   static void train(GateConceptE8 s) {
      double[][] at = {{0, 21, -4.4, 2.2}, {0, 15.6, -9, 3.6}, {1, 10.4, -14.6, 5}, {2.4, 7.6, -21.4, 6}, {4.2, 8.4, -28.6, 6.6}, {6, 12.8, -35, 6.6}, {7.6, 20, -39.4, 6}, {8.4, 28, -41, 4.8}, {8.2, 35, -40, 3.2}, {7.4, 40.6, -37.6, 1.5}};
      String on = "body";
      for (int i = 0; i + 1 < at.length; i++) {
         if (i % 2 == 0) {
            s.bone("t" + i / 2, on, v(at[i][0], at[i][1], at[i][2]));
            on = "t" + i / 2;
         }
         double[] a = v(at[i][0], at[i][1], at[i][2]), b = v(at[i + 1][0], at[i + 1][1], at[i + 1][2]);
         for (int j = 0; j < 2; j++) {
            double t = .25 + j * .5;
            s.disc(mix(a, b, t), sub(b, a), at[i][3] + (at[i + 1][3] - at[i][3]) * t, 4.6, 5, i >= 7 ? GILDED : WHITE);
         }
         double[] m = mix(a, b, .5), d = norm(sub(b, a));
         for (int q = 0; q < 4; q++) {
            double w = Math.PI * 2 * q / 4 + i * .8, r = at[i][3] * .8;
            double[] o = v(m[0] + Math.cos(w) * r, m[1] + Math.sin(w) * r * Math.abs(d[2]), m[2] + Math.sin(w) * r * Math.abs(d[1]));
            s.shard(o, v(o[0] + d[0] * 6 + Math.cos(w) * 2.4, o[1] + d[1] * 6 + Math.sin(w) * 2 * Math.abs(d[2]), o[2] + d[2] * 6), 2.6, i >= 7 ? GILDED : WHITE);
         }
      }
      wisp(s, 7, 42, -37, 1.3);
   }

   // ---- things

   /** A stone fox on its plinth, twenty-six units high. */
   static void stonefox(GateConceptE8 s) {
      s.box(-6, 0, -6, 6, 5, 6, GREYSTONE);
      s.box(-6.6, 5, -6.6, 6.6, 6.6, 6.6, GREYSTONE);
      s.box(-6.7, 6, -6.7, -1, 7, 3, LICHEN);
      s.limb(v(0, 6, -2.4), v(0, 14, -1), 7, GREYSTONE);
      s.limb(v(0, 12, -1.6), v(0, 19.4, 1), 5.2, GREYSTONE);
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * 1.9, 14, 1), v(e * 1.9, 6.4, 3.6), 2, GREYSTONE);
         s.box(e * 1.9 - 1.1, 6.4, 2.6, e * 1.9 + 1.1, 7.6, 5.6, GREYSTONE);
         s.shard(v(e * 1.9, 24, .6), v(e * 2.8, 29.6, -.2), 2.4, GREYSTONE);
      }
      s.box(-3, 19, -2, 3, 24.4, 3.6, GREYSTONE);
      s.bar(v(0, 20.8, 3), v(0, 20.2, 7.6), v(1, 0, 0), 2.8, 2.6, GREYSTONE);
      s.disc(v(0, 11, -5.4), v(0, .3, 1), 3, 2.6, 5, GREYSTONE);
      s.limb(v(0, 11, -6), v(0, 18.6, -6.6), 3.4, GREYSTONE);
      // a cloth round its neck, faded
      s.box(-3.3, 17.4, -1.8, 3.3, 19.2, 3.8, OCHRE);
      s.bar(v(0, 18.4, 3.6), v(0, 13.8, 4.2), v(1, 0, 0), 4.6, .7, OCHRE);
   }

   /** What the bride is carried in: a small house on a beam, its blind to the south. */
   static void litter(GateConceptE8 s) {
      s.limb(v(0, 40, -44), v(0, 40, 44), 3, LACQUER);
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(0, 40, e * 44), v(0, 0, 1), 2.1, 2.6, 6, GILDED);
      }
      s.box(-14, 3, -12, 14, 5.6, 12, LACQUER);
      s.box(-14.5, 5, -12.5, 14.5, 6.2, 12.5, GILDED);
      for (int ex = -1; ex <= 1; ex += 2) {
         for (int ez = -1; ez <= 1; ez += 2) {
            s.box(ex * 13 - 1, 0, ez * 11 - 1, ex * 13 + 1, 32, ez * 11 + 1, LACQUER);
         }
      }
      s.box(-13, 6, -11.6, 13, 31, -10.6, BLACKC);
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 13.4 - .5, 6, -11, e * 13.4 + .5, 18, 11, LACQUER);
         s.disc(v(e * 14, 12, 0), v(1, 0, 0), 4, .6, 8, GILDED);
         for (int i = 0; i < 7; i++) {
            s.box(e * 13.4 - .3, 18, -9.4 + i * 3, e * 13.4 + .3, 31, -8.6 + i * 3, GILDED);
         }
      }
      // the roof: two curved sides on a ridge
      for (int e = -1; e <= 1; e += 2) {
         double[][] r = {{19.4, 32.4}, {13.6, 34}, {7.4, 37}, {0, 41.4}};
         for (int i = 0; i < 3; i++) {
            s.bar(v(e * r[i][0], r[i][1], 0), v(e * r[i + 1][0], r[i + 1][1], 0), v(0, 0, 1), 32 - i * 1.6, 1.3, LACQUER);
         }
         s.bar(v(e * 19.9, 32.2, 0), v(e * 18.6, 32.8, 0), v(0, 0, 1), 32.8, 1.7, GILDED);
      }
      s.limb(v(0, 42, -16.6), v(0, 42, 16.6), 2, GILDED);
      s.box(-12.4, 6.2, -10, 12.4, 7.4, 10, PLUM);
      s.box(-6, 7.4, -6, 6, 9.2, 5, IVORY);
      s.bone("blind", "root", v(0, 31, 11.4));
      for (int i = 0; i < 12; i++) {
         s.box(-12, 7.2 + i * 2, 11.1, 12, 8.9 + i * 2, 11.7, i % 4 == 3 ? OCHRE : STRAW);
      }
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 7 - .7, 7, 11.6, e * 7 + .7, 31, 12, PLUM);
      }
   }

   /** A fox as foxes are: eleven units to the back. */
   static void guest(GateConceptE8 s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("body", "all", v(0, 9, 0));
      s.box(-2.5, 6.6, -7, 2.5, 11.4, 7, FUR);
      s.box(-2, 6, -5, 2, 7.4, 6.6, WHITE);
      s.bone("head", "body", v(0, 10.4, 6.6));
      s.limb(v(0, 9.6, 6), v(0, 12, 8.6), 3.6, FUR);
      face(s, 10.6, 9.6, .74, FUR, false);
      brush(s, "tail", "body", 10, -7, .95, FUR);
      for (int i = 0; i < 4; i++) {
         double x = i % 2 == 0 ? 1.7 : -1.7, z = i < 2 ? 5 : -5;
         s.bone("leg" + i, "all", v(x, 8, z));
         s.limb(v(x, 8.4, z), v(x, 4, z - .6), 1.9, FUR);
         s.limb(v(x, 4.4, z - .6), v(x, 0, z), 1.3, SOCK);
      }
   }

   // ---------------------------------------------------------------- bones, so that the figures can stand as they do in play

   private record Joint(String on, double[] at) { }
   private final Map<String, Joint> joints = new HashMap<>();
   private final Map<String, double[]> turns = new HashMap<>();
   private String now = "root";
   private int first = -1, last = -1;

   void bone(String name, String on, double[] at) { if (at != null) joints.put(name, new Joint(on, at)); now = name; }
   GateConceptE8 pose(String name, double x, double y, double z) { turns.put(name, v(x, y, z)); return this; }
   void rest() { joints.clear(); turns.clear(); now = "root"; }

   private static double[] spin(double[] p, double[] t) {
      double a = Math.toRadians(t[2]), c = Math.cos(a), s = Math.sin(a), x = p[0] * c - p[1] * s, y = p[0] * s + p[1] * c, z = p[2];
      a = Math.toRadians(t[0]); c = Math.cos(a); s = Math.sin(a); double y2 = y * c - z * s, z2 = y * s + z * c;
      a = Math.toRadians(t[1]); c = Math.cos(a); s = Math.sin(a); return v(x * c + z2 * s, y2, -x * s + z2 * c);
   }

   private double[] posed(double[] p, boolean way) {
      for (String b = now; b != null && joints.containsKey(b); b = joints.get(b).on) {
         double[] t = turns.get(b); if (t == null) continue; double[] o = way ? v(0, 0, 0) : joints.get(b).at; double[] q = spin(sub(p, o), t); p = v(q[0] + o[0], q[1] + o[1], q[2] + o[2]);
      }
      return p;
   }

   @Override double[] w(double[] p) { return super.w(posed(p, false)); }
   @Override double[] dir(double x, double y, double z) { double[] d = posed(v(x, y, z), true); return super.dir(d[0], d[1], d[2]); }

   /** The wedding's shadows are drawn: what throws them must not throw its own. */
   @Override boolean trace(double px, double py, double pz, double dx, double dy, double dz, double max, boolean any, Hit h) {
      if (!any || max < 5) return super.trace(px, py, pz, dx, dy, dz, max, any, h);
      double from = 0;
      for (int i = 0; i < 60; i++) {
         if (!super.trace(px + dx * from, py + dy * from, pz + dz * from, dx, dy, dz, max - from, false, h)) return false;
         if (!ghosts.contains(h.b)) return true;
         from += h.t + 1e-3;
      }
      return false;
   }
   private final java.util.Set<Box> ghosts = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

   interface Figure { void make(GateConceptE8 s); }
   /** Which way shadows fall: the game's own. */
   static final double AWAY = 60;
   void put(double x, double y, double z, double turn, double k, Figure f) {
      int from = boxes.size(); turns.put("shadow", v(0, AWAY - turn, 0)); at(x, y, z, turn, k); own = v(x, y, z); base = turn; much = k; f.make(this); for (int i = from; i < boxes.size(); i++) ghosts.add(boxes.get(i)); rest();
   }
   private double[] own = v(0, 0, 0); private double base, much = 1;

   // ---------------------------------------------------------------- the wood

   static final Mat LIT = mat(ROCK, .02, 0, 0x93ad48, 0x86a040, 0xa0ba52), MOSSY = mat(ROCK, 0, 0, 0x5c7534, 0x52692e, 0x67813c), ROAD = mat(ROCK, 0, .1, 0xb7a68a, 0xa8977b, 0xc4b498), FLOOR = mat(TILE, 0, .5, 0xd8c79c, 0xcdbb8e, 0xe2d2aa), RIM = mat(ROCK, 0, .1, 0x8c8e84, 0x7e8076, 0x9a9c92), TRUNK = mat(PLANK, 0, .05, 0x5a3a28, 0x4d3121, 0x684631), NEEDLE = mat(ROCK, .02, 0, 0x4e7038, 0x446430, 0x5c8042), NEEDLEL = mat(ROCK, .04, 0, 0x7f9c40, 0x72903a, 0x8eac4a), BLOOM = mat(ROCK, .1, 0, 0xe48ac0, 0xf0a4d0, 0xd878b0), STREAM = mat(TILE, 0, .9, 0x4c7a80, 0x447076), ROPE = STRAW, RAIN = mat(GLOW, 1.15, 0, 0xffeec4);

   static double level(int x, int z) { double y = z < -2 ? 2 : z < 1 ? 1 : 0, w = Math.max(0, -x - 19) * .6 + Math.max(0, -z - 30) * .4; return y + Math.floor(w * (.6 + .7 * n2(x, z, 5, 3))) - Math.floor(Math.max(0, x - 21) * .9); }
   static double road(double z) { return z < -4 ? 0 : 2.4 * Math.sin((z + 4) * .16); }
   static final double[][] TREES = {{-9, 9, 2.1, 30}, {9.5, 7, 2, 28}, {-15, 1, 2.3, 34}, {16, -2, 1.8, 30}, {-14.5, -10, 2, 33}, {-17, -24, 2.4, 36}, {-6, -31, 2, 34}, {17, -27, 2, 32}, {8, -33, 2.2, 35}, {-23, -7, 2, 36}, {-24, 8, 2.2, 34}, {-20, 16, 2, 34}, {20, 12, 2, 30}, {-12, -38, 2, 36}, {-26, -18, 2, 38}, {-28, -30, 2, 36}, {2, -42, 2, 36}, {-20, -40, 2, 38}};

   void wood() {
      land(-44, 40, -50, 26, (x, z) -> level(x, z), (x, z, y) -> {
         double far = Math.hypot(x + .5, z + 15), way = Math.abs(x + .5 - road(z));
         if (y > 0) return MOSSY;
         if (far < 11) return far > 9.8 ? RIM : FLOOR;
         if (Math.abs(z - 6 - 1.6 * Math.sin(x * .2)) < 1.6 && z > 1 && x < 24) return STREAM;
         if (z > -5 && way < 1.7 + .5 * n2(x, z, 2, 7)) return hash(x, z, 5) > .8 ? MOSSY : ROAD;
         return shaded(x + .5, z + .5) || n2(x, z, 3, 21) < .3 ? MOSSY : LIT; });
      for (double[] t : TREES) cedar(t[0], level((int) t[0], (int) t[1]), t[1], t[2], t[3]);
      blocksAt(0, 0, 0, 0);
      // the bridge
      for (int i = -4; i <= 4; i++) { double h = .55 - i * i * .03, x = road(6 + i); box(x - 1.7, h - .25, 6 + i - .46, x + 1.7, h, 6 + i + .46, OAK); } for (int e = -1; e <= 1; e += 2) { double[] p = null; for (int i = -4; i <= 4; i += 2) { double[] q = v(road(6 + i) + e * 1.6, 1.55 - i * i * .03, 6 + i); limb(v(q[0], 0, q[2]), v(q[0], q[1] + .15, q[2]), .18, LACQUER); if (p != null) limb(p, q, .14, LACQUER); p = q; } }
      rope(); ferns(); valley(); headTree(); rain();
      double[][] lamps = {{-3.6, 0, 11}, {4.4, 0, 9.4}, {-4.6, 1, 0}, {5, 1, .4}, {-8.4, 2, -6.4}, {8.4, 2, -6.4}, {-10.4, 2, -15}, {10.6, 2, -15}, {-7.6, 2, -23}, {7.6, 2, -23}};
      for (double[] q : lamps) { at(q[0], q[1], q[2], 0, 1.5); limb(v(0, 0, 0), v(0, 36, 0), 1.3, CANE); limb(v(0, 35, 0), v(5, 37, 0), 1, CANE); lantern(this, 5, 37, 0, 1.2); light(q[0] + .5, q[1] + 2.6, q[2], 0x6fd8ff, 5, .4); }
      put(-8.8, 2, -10.4, 0, 1.5, s -> { limb(v(0, 0, 0), v(0, 42, 0), 1.2, CANE); canopy(s, 0, 43, 0, 1.1, INDIGO, IVORY); }); put(9.2, 2, -12, 0, 1.5, s -> { limb(v(0, 0, 0), v(0, 40, 0), 1.2, CANE); canopy(s, 0, 41, 0, 1.05, PLUM, IVORY); }); put(9, 2, -20, 0, 1.5, s -> { limb(v(0, 0, 0), v(0, 40, 0), 1.2, CANE); canopy(s, 0, 41, 0, 1, INDIGO, IVORY); });
      put(-3.4, 2, -24.6, 16, 1.5, GateConceptE8::litter);
      put(-6.4, 0, 6.8, 60, 1.4, GateConceptE8::stonefox); put(6.9, 0, 4, -50, 1.4, GateConceptE8::stonefox);
   }

   static boolean shaded(double x, double z) { double sx = Math.sin(Math.toRadians(AWAY)), sz = Math.cos(Math.toRadians(AWAY)); for (double[] t : TREES) { double dx = x - t[0], dz = z - t[1], along = dx * sx + dz * sz, off = Math.abs(dx * sz - dz * sx); if (along > 0 && along < 20 && off < t[2] * .55 + .3) return true; } return false; }

   void cedar(double x, double y, double z, double r, double h) {
      int seed = (int) (x * 7 + z); blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 6; k++) { double a = k * 1.05 + seed; limb(v(x + Math.cos(a) * r * 1.35, y - .5, z + Math.sin(a) * r * 1.35), v(x + Math.cos(a) * r * .3, y + 2.4 + hash(k, seed, 1), z + Math.sin(a) * r * .3), r * .62, TRUNK); }
      for (int k = 0; k < 8; k++) limb(v(x, y + k * h / 8, z), v(x, y + (k + 1.02) * h / 8, z), r * (1.35 - k * .1), TRUNK);
      for (int k = 0; k < 4; k++) { double a = k * 2.4 + seed, u = y + 7 + k * 1.6; limb(v(x, u, z), v(x + Math.cos(a) * r * 1.5, u + .8, z + Math.sin(a) * r * 1.5), .3, TRUNK); }
      for (int k = 0; k < 7; k++) { double u = y + 13 + k * (h - 13) / 7, q = 6.4 * (1 - k * .11); for (int i = 0; i < 46; i++) { double a = i * 2.39996 + k, d = q * Math.sqrt((i + .5) / 46), px = Math.floor(x + Math.cos(a) * d), pz = Math.floor(z + Math.sin(a) * d), py = Math.floor(u - d * .42 + 1.2 * hash(i, k, seed)); box(px, py, pz, px + 1.4, py + 1, pz + 1.4, Math.cos(a) < -.1 && hash(i, k, 9) > .3 ? NEEDLEL : NEEDLE); } }
   }

   /** Between two trees, over the road: twisted straw, and folded paper on it. */
   void rope() {
      double[] a = v(-8.4, 9.4, 9), b = v(9, 9.2, 7.2), p = null; for (int i = 0; i <= 26; i++) { double t = i / 26.0; double[] q = mix(a, b, t); q[1] -= 9.6 * t * (1 - t); if (p != null) { limb(p, q, .62 + .5 * Math.sin(Math.PI * t), i % 2 == 0 ? STRAW : OCHRE); } if (i % 4 == 2) { double u = q[1] - .5; for (int k = 0; k < 4; k++) box(q[0] - .26 + (k % 2) * .3, u - .55 * (k + 1), q[2] - .04, q[0] + .22 + (k % 2) * .3, u - .55 * k + .03, q[2] + .04, IVORY); } if (i % 6 == 5) for (int k = 0; k < 4; k++) limb(v(q[0] - .2 + k * .14, q[1], q[2]), v(q[0] - .3 + k * .2, q[1] - 1.5, q[2]), .1, STRAW); p = q; }
   }

   void ferns() { for (int i = 0; i < 260; i++) { double x = -22 + 43 * hash(i, 1, 9), z = -32 + 54 * hash(i, 2, 9); if (Math.abs(x - road(z)) < 2.8 || Math.hypot(x, z + 15) < 11.6 || Math.abs(z - 6 - 1.6 * Math.sin(x * .2)) < 2 || x > 20) continue; double y = level((int) Math.floor(x), (int) Math.floor(z)); int n = 5; for (int k = 0; k < n; k++) { double a = k * 1.3 + i, l = .5 + .4 * hash(i, k, 3); bar(v(x, y, z), v(x + Math.cos(a) * l * .6, y + l * .8, z + Math.sin(a) * l * .6), v(-Math.sin(a), 0, Math.cos(a)), .2, .04, i % 3 == 0 ? NEEDLEL : MOSSY); } } }

   void valley() { for (int q = 0; q < 5; q++) { double z = -70 - q * 24; Mat m = mat(ROCK, .1 + q * .05, 0, new int[] {0x7c9850, 0x92a866, 0xaeb880, 0xc8c898, 0xdcd6ac}[q]); for (int i = 0; i < 80; i++) { double x = -120 + i * 4.4, h = -8 + q * 7 + 15 * n2(x, q, 26, 4 + q) + 5 * n2(x, q, 7, 14 + q); bar(v(x, -30, z), v(x, h, z - 6), v(1, 0, 0), 4.6, 2, m); } } }

   void headTree() { double x = 1.4, y = 2, z = -28.6; double[][] l = {{0, 0, 0, .3, 6, 0, 3.2}, {.3, 6, 0, -3, 11, .6, 2.1}, {.3, 6, 0, 4, 10.4, -.4, 2.2}, {.3, 6, 0, 1, 12, 0, 2}, {-3, 11, .6, -7, 13, 1.4, 1.2}, {4, 10.4, -.4, 8.4, 12.4, .8, 1.3}}; for (double[] q : l) limb(v(x + q[0], y + q[1], z + q[2]), v(x + q[3], y + q[4], z + q[5]), q[6], TRUNK); for (int k = 0; k < 7; k++) { double a = k * .9; limb(v(x + 3 * Math.cos(a), y - .3, z + 3 * Math.sin(a)), v(x + .6 * Math.cos(a), y + 2, z + .6 * Math.sin(a)), 1.1, TRUNK); }
      double[][] c = {{-7.5, 14, 1.4, 4}, {-3, 13.4, 1, 4}, {1, 15, 0, 4.6}, {5, 13, 1, 4}, {9, 13.4, 1, 3.8}, {-5, 11.6, 3, 2.6}, {6, 10.8, 3, 2.8}}; for (int j = 0; j < c.length; j++) for (int i = 0; i < 130; i++) { double u = hash(i, j, 1) * 2 - 1, a = hash(i, j, 2) * 6.283, s = Math.sqrt(1 - u * u), r = c[j][3] * (.7 + .35 * hash(i, j, 3)), px = Math.floor(x + c[j][0] + s * Math.cos(a) * r), py = Math.floor(y + c[j][1] + u * r * .7), pz = Math.floor(z + c[j][2] + s * Math.sin(a) * r); box(px, py, pz, px + 1, py + 1, pz + 1, hash(i, j, 4) > .62 ? BLOOM : hash(i, j, 5) > .4 ? NEEDLEL : NEEDLE); } }

   void rain() { for (int i = 0; i < 1500; i++) { double x = -20 + 40 * hash(i, 1, 41), z = -36 + 47 * hash(i, 2, 41), y = .4 + 17 * hash(i, 3, 41), l = .5 + .6 * hash(i, 4, 41); if (z > -1 && y > 4) continue; limb(v(x, y, z), v(x + .05 * l, y + l, z - .03 * l), .02 + .008 * hash(i, 5, 41), RAIN); if (i % 6 == 0) { double g = Math.max(0, level((int) Math.floor(x), (int) Math.floor(z))); for (int k = 0; k < 4; k++) limb(v(x, g + .02, z), v(x + .18 * Math.cos(k * 1.6), g + .16, z + .18 * Math.sin(k * 1.6)), .025, RAIN); } } }

   static void fan(GateConceptE8 s, double open) { for (int i = 0; i < SLATS; i++) s.pose("s" + i, 0, 0, (i - 4) * open); }

   void guests() {
      Figure real = s -> { s.pose("armR", -58, 0, -16).pose("foreR", -14, 0, 0).pose("fan", 62, 0, 14).pose("armL", -30, 14, 6).pose("foreL", -34, 0, 0).pose("head", 6, 10, 0).pose("fox", 0, 0, 0); fan(s, 17); hidden = "fox"; groom(s); hidden = ""; };
      Figure other = s -> { s.pose("armR", -58, 0, -16).pose("foreR", -14, 0, 0).pose("fan", 62, 0, 14).pose("armL", -30, 14, 6).pose("foreL", -34, 0, 0).pose("head", 6, 10, 0); fan(s, 17); hidden = "man"; groom(s); hidden = ""; };
      put(-1, 2, -11, 12, 1.75, real); put(-8.2, 2, -15.6, 34, 1.75, other); put(4.4, 2, -18.6, -10, 1.75, other);
      put(-6.6, 2, -5.6, 50, 1.6, s -> { s.pose("armR", -24, 0, 0).pose("head", 0, 20, 0).pose("tail", 20, 20, 0).pose("lamp", 0, 0, 0); linkboy(s); });
      put(8.4, 2, -4.4, -40, 1.6, s -> { s.pose("armR", 6, 0, -6).pose("umb", -18, 0, 8).pose("head", 0, -14, 0); hidden = "shut"; rainkeeper(s); hidden = ""; });
      put(-9.6, 2, -8.6, 70, 1.6, s -> { s.pose("armR", -10, 0, 0); linkboy(s); });
   }
   String hidden = "";
   @Override void raw(double[] c, double[] ax, double[] ay, double[] az, double hx, double hy, double hz, Mat m) { for (String b = now; b != null; b = joints.containsKey(b) ? joints.get(b).on : null) if (b.equals(hidden)) return; super.raw(c, ax, ay, az, hx, hy, hz, m); }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]); boolean place = args.length < 4;
      GateConceptE8 c = new GateConceptE8();
      c.sun(-150, 104, -86, 0xffdf9c, place ? 2.7 : 2.2);
      c.heaven = d -> { double g = Math.exp(-5 * (Math.pow(d[0] + .78, 2) + Math.pow(d[1] - .4, 2) + Math.pow(d[2] + .45, 2))), q = cloud(d, 1.3, 31); double[] a = grade(Math.max(0, d[1]), 0xffeab4, 0xe6dca4, 0x9cc4c8, .95); return v(a[0] * (.9 + .16 * q) + 1.1 * g, a[1] * (.9 + .16 * q) + .85 * g, a[2] * (.92 + .1 * q) + .35 * g); };
      if (place) {
         c.wood(); c.guests(); c.hunterAt(2.2, 2, -3.2, 10);
         c.eye = v(2.2, 8.6, 3.6); c.look = v(-1.2, 4.1, -13); c.fov = 78; c.ambient = v(.54, .54, .45); c.fog = v(1.12, .98, .66); c.fogDepth = 240; c.exposure = .8;
      } else {
         c.land(-16, 16, -14, 14, (x, z) -> 0, (x, z, y) -> FLOOR);
         c.put(-1.2, 0, -.6, 12, 1, s -> { s.pose("armR", -58, 0, -16).pose("foreR", -14, 0, 0).pose("fan", 62, 0, 14).pose("armL", -30, 14, 6).pose("foreL", -34, 0, 0); fan(s, 17); s.hidden = "fox"; groom(s); s.hidden = ""; });
         c.put(2.2, 0, .6, -24, 1, GateConceptE8::linkboy); c.put(3.6, 0, 2.4, -24, 1, s -> { s.hidden = "shut"; rainkeeper(s); s.hidden = ""; });
         c.put(-5, 0, 2.2, 64, 1, GateConceptE8::dowry); c.put(.8, 0, 3.6, 40, 1, GateConceptE8::guest); c.put(4.2, 0, -2.6, -20, 1, GateConceptE8::litter); c.put(-2.4, 0, 4, 20, 1, GateConceptE8::stonefox);
         c.eye = v(0, 2.7, 9.6); c.look = v(0, 1.7, 0); c.fov = 62; c.ambient = v(.5, .5, .46); c.fogDepth = 400; c.exposure = .82;
      }
      c.render(new File(args[0], place ? "e8-fox-wedding.png" : "e8-figure.png"), (int) (1600 * scale), (int) (1000 * scale), spp);
   }
}
