import java.io.File;
import java.util.*;

/**
 * Concept picture of gate d5, The Crows' Assize (docs/gates/d5-crows-assize.md), with the tools of GateConcept.
 * javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptD5.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptD5 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptD5 extends GateConcept {
   static final Mat
      TURF = mat(ROCK, 0, .02, 0x77736a, 0x6c685f, 0x838074), HEATH = mat(ROCK, 0, .02, 0x5f554c, 0x544b43, 0x6b6056), OUTCROP = mat(ROCK, 0, .08, 0x7e8286, 0x72767a, 0x8b8f93), PATHM = mat(ROCK, 0, .05, 0x8d867a, 0x817a6f, 0x999286),
      STRAWG = mat(CLOTH, 0, .03, 0xc2b48e, 0xb3a57f, 0xd0c39e), STRAWD = mat(CLOTH, 0, .03, 0x978a6a, 0x887b5e, 0xa59877), DRY = mat(ROCK, 0, .06, 0x8a8c8c, 0x7b7d7e, 0x9a9c9b, 0x6d6f71), DRYD = mat(ROCK, 0, .04, 0x5e6164, 0x54575a, 0x6a6d70),
      ASHB = mat(PLANK, 0, .06, 0x544c46, 0x48413c, 0x605850), ASHD = mat(PLANK, 0, .05, 0x3b3531, 0x312c29, 0x463f3a), HURDLE = mat(PLANK, 0, .04, 0x7a6c5a, 0x6c5f4f, 0x887966),
      CROWB = mat(CLOTH, 0, .22, 0x14151b, 0x0f1015, 0x1b1d25), CROWS = mat(CLOTH, 0, .5, 0x23273a, 0x1c2030, 0x2c3148), BEAKG = mat(CLOTH, 0, .3, 0x6f6c68, 0x625f5c, 0x7c7975), BEAKP = mat(CLOTH, 0, .35, 0xa39c90, 0x938c81, 0xb3aca0), CLAW = mat(CLOTH, 0, .2, 0x3a3836, 0x312f2d, 0x45423f),
      WOOLW = mat(CLOTH, 0, .03, 0xd9d3c5, 0xc9c3b4, 0xe6e1d5), WOOLD = mat(CLOTH, 0, .03, 0xaea798, 0x9f988a, 0xbdb6a7), PAPERW = mat(CLOTH, .02, .04, 0xe9e3d2, 0xddd6c4, 0xf2eddf), INKL = mat(CLOTH, 0, 0, 0x55504a), WAXR = mat(CLOTH, 0, .5, 0x8e2224, 0x7d1c1e, 0x9d2a2b),
      EYEB = mat(GLOW, 4, 0, 0xffd27a), SHINY = mat(METAL, .06, 1, 0xe0b858, 0xcfa748, 0xeec86c), LAPEL = mat(CLOTH, 0, .1, 0x3c1c22, 0x34181d, 0x452128);

   /** One bough: from, to, width at the start and at the end. */
   record Bough(double[] a, double[] b, double w0, double w1, int deep) {}

   final List<Bough> boughs = new ArrayList<>();

   /** The great tree, bent for a thousand years by one wind (from the west, so everything reaches to the east). */
   void grow(double[] p, double[] d, double len, double w, int deep, int seed) {
      double[] at = p, dir = d;
      int n = deep == 0 ? 7 : deep == 1 ? 6 : 4;
      for (int i = 0; i < n; i++) {
         double k = deep == 0 ? .12 : .3;
         dir = norm(v(dir[0] + k * (hash(seed, i, 1) - .5) * 1.6 + (deep > 0 ? .085 : .03), dir[1] + k * (hash(seed, i, 2) - .46) * 1.1 + (deep > 1 ? .05 : 0), dir[2] + k * (hash(seed, i, 3) - .5) * 1.6));
         double[] q = v(at[0] + dir[0] * len / n, at[1] + dir[1] * len / n, at[2] + dir[2] * len / n);
         double w0 = w * (1 - .62 * i / n), w1 = w * (1 - .62 * (i + 1) / n);
         boughs.add(new Bough(at, q, w0, w1, deep));
         if (deep < 4 && (deep > 0 ? i > 0 : i > 2) && w1 > .12) {
            int kids = deep == 0 ? (i > 4 ? 3 : 2) : 1 + (hash(seed, i, 7) > .55 ? 1 : 0);
            for (int c = 0; c < kids; c++) {
               double a = Math.PI * 2 * (hash(seed, i, 11 + c) * .4 + c / (double) kids + i * .29), s = deep == 0 ? 1.15 : .95;
               double[] side = norm(cross(dir, Math.abs(dir[1]) > .8 ? v(1, 0, 0) : v(0, 1, 0))), up = cross(dir, side);
               double[] nd = norm(v(dir[0] + s * (side[0] * Math.cos(a) + up[0] * Math.sin(a)), dir[1] * .9 + s * (side[1] * Math.cos(a) + up[1] * Math.sin(a)) + (deep == 0 ? .1 : .06), dir[2] + s * (side[2] * Math.cos(a) + up[2] * Math.sin(a))));
               grow(q, nd, len * (deep == 0 ? .62 : .6) * (.75 + .5 * hash(seed, i, 21 + c)), w1 * (deep == 0 ? .62 : .66), deep + 1, seed * 31 + i * 7 + c * 3 + 1);
            }
         }
         at = q;
      }
   }

   /** A crow that sits, about a block long; units are blocks. */
   void crow(double x, double y, double z, double turn, double s, int pose) {
      at(x, y, z, turn, s);
      bar(v(0, 5, -4), v(0, 9, 4), v(1, 0, 0), 5, 5, CROWB); bar(v(0, 5.6, -3), v(0, 2.6, -11), v(1, 0, 0), 3.6, 1.2, CROWB);
      double hx = pose % 3 == 0 ? 1.4 : pose % 3 == 1 ? -1.4 : 0; box(-2 + hx, 8.4, 2.4, 2 + hx, 12.2, 6.4, CROWS); bar(v(hx, 10, 6), v(hx * 2, 9, 11), v(1, 0, 0), 1.5, 1.7, BEAKG);
      for (int q = -1; q <= 1; q += 2) { bar(v(q * 2.8, 9, 3), v(q * 2.6, 4, -8), v(0, 1, 0), 4, .8, CROWS); limb(v(q * 1.3, 4, 0), v(q * 1.4, 0, .6), .7, CLAW); }
   }

   /** A crow in the air. beat -1 to 1. */
   void flying(double x, double y, double z, double turn, double s, double beat) {
      at(x, y, z, turn, s);
      bar(v(0, 0, -6), v(0, .6, 5), v(1, 0, 0), 4, 3.6, CROWB); bar(v(0, .4, 4), v(0, 0, 9), v(1, 0, 0), 2.4, 2.2, CROWB); bar(v(0, 0, -5), v(0, -.4, -11), v(1, 0, 0), 5, .8, CROWB);
      for (int q = -1; q <= 1; q += 2) { double[] e = v(q * 8, 5 * beat, 1), f = v(q * 16, 8 * beat - 2, -3); bar(v(q, .6, 0), e, v(0, 0, 1), 7, .9, CROWB); bar(e, f, v(0, 0, 1), 5.6, .7, CROWB); }
   }

   static double hill(double x, double z) {
      double d = Math.hypot(x * .95, z + 9), top = 0;
      double h = d < 21 ? 0 : -(d - 21) * .42 - Math.pow(Math.max(0, d - 34), 1.35) * .16;
      return top + h + (d < 19 ? 0 : (2.2 * n2(x, z, 8, 3) - 1.1) * Math.min(1, (d - 19) / 8));
   }

   void place() {
      land(-96, 96, -96, 22, (x, z) -> hill(x + .5, z + .5) + 0, (x, z, y) -> {
         double r = n2(x, z, 6, 12), c = Math.hypot(x, z + 4);
         double way = Math.abs(x + 3 * Math.sin(z * .2) + 1);
         if (z > -2 && way < 2.6 + hash(x, 5, z)) return PATHM;
         if (c < 12.5 + 1.5 * hash(x, 8, z)) return hash(x, 2, z) > .72 ? OUTCROP : hash(x, 3, z) > .35 ? PATHM : TURF;
         return r > .7 ? OUTCROP : r < .34 ? HEATH : TURF;
      });
      // the bench: a seat of fieldstones between the roots
      for (int x = -9; x <= 7; x++) for (int z = -25; z <= -15; z++) {
         double e = Math.abs(x + 1);
         int h = z > -17 ? (e < 6 ? 1 : 0) : z > -19 ? (e < 7 ? 2 : 0) : z > -21 ? (e < 7.5 ? 5 : 3) : 4;
         for (int y = 0; y < h; y++) set(x, y, z, hash(x, y, z) > .3 ? DRY : DRYD);
      }
      // drystone walls round the court, with gaps
      for (int i = 0; i < 360; i++) {
         double a = Math.toRadians(i), r = 20.5 + 1.2 * Math.sin(i * .05); int x = (int) Math.floor(Math.cos(a) * r), z = (int) Math.floor(Math.sin(a) * r - 6);
         if (Math.abs(x) < 9 && z > 0 || i > 196 && i < 214 || z < -18 && Math.abs(x) < 9) continue;
         int h = 2 + (hash(i / 9, 4, 4) > .6 ? 0 : 1) - (hash(i / 5, 6, 6) > .8 ? 1 : 0);
         for (int y = (int) Math.min(-1, hill(x, z) - 1); y < h; y++) set(x, y, z, hash(x, y, z) > .28 ? DRY : DRYD);
      }
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 360; i += 3) { double a = Math.toRadians(i), r = 20.5 + 1.2 * Math.sin(i * .05), x = Math.cos(a) * r, z = Math.sin(a) * r - 6; if (Math.abs(x) < 10 && z > 0 || i > 194 && i < 216 || z < -18 && Math.abs(x) < 10) continue; if (blocks.containsKey(key((int) Math.floor(x), 2, (int) Math.floor(z)))) { at(x, 3, z, 90 - i, 16); box(-.55, 0, -.25, .5, .7 + .3 * hash(i, 1, 1), .25, hash(i, 2, 2) > .5 ? DRY : DRYD); } }
      // the tree
      grow(v(-3, -1, -29), norm(v(-.05, 1, .05)), 33, 7.4, 0, 9);
      blocksAt(0, 0, 0, 0);
      int k = 0;
      for (Bough b : boughs) {
         double w = (b.w0 + b.w1) / 2; double[] e = mix(b.a, b.b, 1.06);
         limb(b.a, e, w, b.deep < 2 ? ASHB : ASHD);
         if (b.deep < 2) { limb(mix(b.a, b.b, .1), mix(b.a, b.b, .8), w * 1.02, ASHD); double[] o = v((hash(k, 1, 4) - .5) * w * .5, 0, w * .32); limb(v(b.a[0] + o[0], b.a[1], b.a[2] + o[2]), v(b.b[0] + o[0], b.b[1], b.b[2] + o[2]), w * .55, ASHB); }
         k++;
      }
      for (int i = 0; i < 9; i++) { double q = Math.PI * 2 * i / 9 + .3; double[] a = v(-3 + Math.cos(q) * 2.4, 4.6, -29 + Math.sin(q) * 2.4), m = v(-3 + Math.cos(q) * 6.4, 1.3, -29 + Math.sin(q) * 6), e = v(-3 + Math.cos(q + .2) * 11, -1.6, -29 + Math.sin(q + .2) * 10); limb(a, m, 2.4, ASHB); limb(m, e, 1.5, ASHB); }
      // crows on every bough
      int n = 0;
      for (int pass = 0; pass < 4; pass++) for (Bough b : boughs) {
         k++;
         if (b.deep < 1 || b.deep == 1 && pass > 2 || hash(k, 3, 9) > (b.deep > 2 ? .26 : .5)) continue;
         double t = hash(k, 4, 9), w = b.w0 + (b.w1 - b.w0) * t; double[] p = mix(b.a, b.b, t);
         if (Math.abs(norm(sub(b.b, b.a))[1]) > .86) continue;
         crow(p[0], p[1] + w * .42, p[2], (hash(k, 5, 9) - .5) * 150, .062 * 16 * (.9 + .4 * hash(k, 6, 9)), k); n++;
      }
      // ten thousand: rings of them round the crown, and a stream that comes from the light
      for (int i = 0; i < 3400; i++) {
         double band = i % 5, a = hash(i, 1, 21) * Math.PI * 2, r = 30 + band * 13 + 9 * (hash(i, 2, 21) + hash(i, 7, 21) - 1), y = 30 + band * 8 + 8 * (hash(i, 3, 21) + hash(i, 6, 21) - 1) + 7 * Math.sin(a * 2 + band);
         double gap = n2(a * 6, band * 3, 1, 31); if (gap < .4) continue;
         flying(-3 + Math.cos(a) * r * 1.25, y, -36 + Math.sin(a) * r * .8, -Math.toDegrees(a) + 180, .75 + .5 * hash(i, 4, 21), hash(i, 5, 21) * 2 - 1);
      }
      for (int i = 0; i < 1500; i++) { double t = hash(i, 1, 41), w = 5 + 26 * t; flying(-22 - 150 * t + (hash(i, 2, 41) - .5) * w, 34 - 12 * t + 9 * Math.sin(t * 7) + (hash(i, 3, 41) - .5) * w * .6, -70 - 130 * t + (hash(i, 4, 41) - .5) * w, 130 + 30 * hash(i, 6, 41), .8 + .5 * hash(i, 7, 41), hash(i, 5, 41) * 2 - 1); }
      // the jury: twelve posts, twelve crows
      for (int i = 0; i < 12; i++) { double x = 11.4 + (i % 6) * .7 + (i / 6) * 2.4, z = -13.6 + (i % 6) * 2.1, h = 1.5 + (i / 6) * 1 + .5 * hash(i, 1, 61); blocksAt(x, 0, z, 0); limb(v(0, -.4, 0), v(.06, h, 0), .42, HURDLE); crow(x, h, z, -76 + 26 * (hash(i, 2, 61) - .5), 1.45, i); }
      blocksAt(0, 0, 0, 0);
      for (int j = 0; j < 2; j++) for (int q = 0; q < 2; q++) limb(v(11.2 + j * 2.4, .6 + q * .7, -14.4), v(15.1 + j * 2.4, .7 + q * .7, -2.6), .22, HURDLE);
      // the dock: hurdles in a half ring, open to the south
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.0 + i / 8.0), x = -4.6 + Math.cos(a) * 3.6, z = 1.6 + Math.sin(a) * 3.6; blocksAt(x, 0, z, 0); limb(v(0, -.4, 0), v(0, 1.5 + .2 * hash(i, 1, 71), 0), .3, HURDLE); blocksAt(0, 0, 0, 0); if (i < 8) { double b = Math.PI * (1 + (i + 1) / 8.0); for (int q = 0; q < 3; q++) limb(v(x, .4 + q * .42, z), v(-4.6 + Math.cos(b) * 3.6, .45 + q * .42, 1.6 + Math.sin(b) * 3.6), .16, HURDLE); } }
      // three things that shine: a bell, a glass, a weathervane
      for (int i = 0; i < 2; i++) { double x = i == 0 ? -13 : 9.4, z = i == 0 ? -9 : 4.6; blocksAt(x, 0, z, i == 0 ? 30 : -20); for (int y = 0; y < 3; y++) box(-.95 + y * .14, y * .55, -.85 + y * .12, .9 - y * .14, y * .55 + .6, .85 - y * .12, y == 1 ? DRYD : DRY); if (i == 0) { limb(v(-.8, 1.4, 0), v(-.8, 4, 0), .2, HURDLE); limb(v(.8, 1.4, 0), v(.8, 4, 0), .2, HURDLE); limb(v(-1, 3.9, 0), v(1, 3.9, 0), .24, HURDLE); box(-.3, 3, -.3, .3, 3.7, .3, SHINY); box(-.42, 2.75, -.42, .42, 3.05, .42, SHINY); box(-.1, 2.5, -.1, .1, 2.8, .1, OLDBRASS); } else { disc(v(0, 2.5, 0), v(-.3, .12, 1), .78, .16, 8, SHINY); disc(v(-.03, 2.5, .1), v(-.3, .12, 1), .6, .1, 8, STEEL); limb(v(0, 1.5, 0), v(0, 1.9, 0), .2, OLDBRASS); } }
      // papers: the case, blown about the hill
      for (int i = 0; i < 150; i++) { double x = (hash(i, 1, 81) - .5) * 64, z = 14 - hash(i, 2, 81) * 40, up = hash(i, 3, 81) > .7 ? 7 * hash(i, 4, 81) : 0; if (Math.abs(x) < 6 && z > 6 && up > 0) continue; double y = Math.max(hill(x, z), -30); y = Math.hypot(x, z + 9) < 21 ? 0 : Math.floor(y); blocksAt(x, y + .04 + up, z, 360 * hash(i, 5, 81)); double t = up > 0 ? hash(i, 6, 81) * 1.4 - .7 : .05; bar(v(-.3, 0, 0), v(.3, t * .6, 0), v(0, 0, 1), .44, .03, PAPERW); if (up == 0 && i % 3 == 0) box(-.12, .02, -.1, .1, .16, .12, DRYD); }
      // bleached grass, all bent one way
      for (int i = 0; i < 6500; i++) {
         double x = (hash(i, 1, 91) - .5) * 92, z = 17 - 62 * hash(i, 2, 91), c = Math.hypot(x, z + 4); if (c < 17.5 || Math.abs(x + 3 * Math.sin(z * .2) + 1) < 3.4 && z > -3 || n2(x, z, 7, 77) < .42) continue;
         double y = Math.floor(hill(x, z)), l = .35 + .5 * hash(i, 4, 91); blocksAt(x, Math.hypot(x * .95, z + 9) < 19 ? 0 : y, z, 0);
         for (int q = 0; q < 7; q++) { double ox = (hash(i, q, 92) - .5) * .8, oz = (hash(i, q, 93) - .5) * .8; bar(v(ox, -.1, oz), v(ox + .22 * l, l * .62, oz), v(0, 0, 1), .06, .03, STRAWD); bar(v(ox + .22 * l, l * .6, oz), v(ox + .75 * l, l * .95, oz + .08), v(0, 0, 1), .05, .03, q % 2 == 0 ? STRAWG : STRAWD); }
      }
      heaven = d -> {
         double c = cloud(d, 1.0, 14), c2 = cloud(v(d[0] + .4, d[1], d[2]), .5, 40);
         double[] a = grade(d[1], 0xb9bcbc, 0x8f979d, 0x626b75, 1.02);
         double side = Math.max(0, Math.min(1, .62 - d[0] * .95 - d[2] * .12)), rim = Math.exp(-Math.pow((d[1] - .105 - .02 * Math.sin(d[0] * 7)) / .06, 2)) * side;
         double g = .5 + .62 * c + .2 * c2;
         return v(a[0] * g + rim * 1.25, a[1] * g + rim * .92, a[2] * g + rim * .46);
      };
   }

   /** The Crow Judge. The same boxes are in GateD5Bodies.judge: feet at 0, face to +z, 60 high to the cap. */
   void judge() {
      // feet
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 5, 12, 0), v(s * 5.4, 3, -1), 2.6, CLAW); for (int i = -1; i <= 1; i++) { limb(v(s * 5.4, 1.6, 0), v(s * 5.4 + i * 3.4, 1, 7), 1.7, CLAW); shard(v(s * 5.4 + i * 3.4, 1.2, 6.6), v(s * 5.4 + i * 3.8, .2, 10), 1, BEAKG); } limb(v(s * 5.4, 1.6, -1), v(s * 5.6, .8, -5), 1.6, CLAW); }
      // the robe: a body, and rows of feathers over it
      box(-8, 20, -7, 8, 44, 6, CROWB); box(-9, 9, -8, 9, 24, 6, CROWB); box(-7, 40, -8, 7, 50, 4, CROWB);
      for (int r = 0; r < 8; r++) for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * (i + (r & 1) * .5) / 16, y = 46 - r * 5.2, w = 8.2 + r * .95, d = 7.4 + r * .95, x = Math.sin(a), z = Math.cos(a), l = 8.4 + 2.6 * hash(i, r, 5) + (r > 6 ? 2.5 : 0);
         if (z > .55 && r < 7) continue;
         bar(v(x * w, y, z * d - 1), v(x * (w + 2), y - l, z * (d + 2.2) - 1), v(z, 0, -x), 4.4, 1, hash(i, r, 6) > .45 ? CROWB : CROWS);
      }
      // front: two lapels of old red cloth, paper bands
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 4.6, 45, 6), v(s * 4.2, 12, 9.6), v(1, 0, 0), 3.4, 1.4, LAPEL); bar(v(s * 1.7, 42.4, 7.6), v(s * 2.6, 32.6, 9.6), v(1, 0, 0), 3, .7, PAPERW); }
      box(-3.2, 40.6, 5.8, 3.2, 44, 8, PAPERW);
      // chain of office: whatever shone
      for (int i = 0; i <= 12; i++) { double t = i / 12.0, x = -9 + 18 * t, y = 41.5 - 15.5 * Math.sin(Math.PI * t), z = 8.4 + 1.6 * Math.sin(Math.PI * t); if (i < 12) { double u = (i + 1) / 12.0; limb(v(x, y, z), v(-9 + 18 * u, 41.5 - 15.5 * Math.sin(Math.PI * u), 8.4 + 1.6 * Math.sin(Math.PI * u)), .7, OLDBRASS); } if (i % 2 == 0 && i > 0 && i < 12) { if (i % 4 == 0) disc(v(x, y - 1.8, z + .4), v(0, 0, 1), 1.7, .6, 4, SHINY); else { limb(v(x, y, z + .3), v(x, y - 3.8, z + .6), .7, STEEL); box(x - .1, y - 4, z + .3, x + 1.4, y - 2.8, z + .9, STEEL); } } }
      disc(v(0, 23.6, 10.6), v(0, .1, 1), 2.9, .8, 6, SHINY); disc(v(0, 23.6, 11.2), v(0, .1, 1), 1.7, .5, 5, WAXR);
      // the neck comes forward, the head hangs from it
      limb(v(0, 45, 0), v(0, 51, 5), 9, CROWB); for (int i = 0; i < 9; i++) { double a = -1.3 + i * .325; bar(v(Math.sin(a) * 5, 48, 3 + Math.cos(a) * 4), v(Math.sin(a) * 7, 40, 4 + Math.cos(a) * 5.4), v(Math.cos(a), 0, -Math.sin(a)), 2.4, .8, CROWS); }
      box(-4.6, 48, 3, 4.6, 57, 12.4, CROWB); box(-3.8, 47.4, 9, 3.8, 53, 14, CROWS);
      // a rook's beak, bone-grey at the root
      bar(v(0, 53, 12), v(0, 50.6, 21), v(1, 0, 0), 5, 4.6, BEAKP); bar(v(0, 51.2, 20), v(0, 46.4, 28.6), v(1, 0, 0), 3.4, 3, BEAKG); shard(v(0, 47.4, 27), v(0, 43, 31.6), 2, BEAKG); bar(v(0, 49.6, 12), v(0, 46, 23), v(1, 0, 0), 3.6, 1.6, BEAKG);
      for (int s = -1; s <= 1; s += 2) { box(s * 4.3 - .7, 53, 8.6, s * 4.3 + .7, 55.6, 11.2, INK); box(s * 4.6 - .7, 53.5, 9.2, s * 4.6 + .7, 55, 10.6, EYEB); ring(v(s * 5.4, 54.2, 10), v(1, 0, .25), 2.3, .5, .5, 8, SHINY, 0); }
      // the wig: sheep's wool off the walls, in rolls
      for (int r = 0; r < 3; r++) for (int i = 0; i < 5; i++) { double x = -5 + i * 2.5, z = 9 - r * 4.4; limb(v(x - 1.3, 58.2 - Math.abs(x) * .22 - (r == 0 ? .6 : 0), z), v(x + 1.3, 58.2 - Math.abs(x) * .22 - (r == 0 ? .6 : 0), z), 4.2, (i + r) % 3 == 0 ? WOOLD : WOOLW); }
      for (int s = -1; s <= 1; s += 2) for (int c = 0; c < 3; c++) for (int j = 0; j < 7 - c; j++) { double y = 56 - j * 3.3, x = s * (6.6 + .5 * Math.sin(j * 1.3) + j * .32), z = 7.4 - c * 3.9; limb(v(x, y, z - 1.7), v(x, y, z + 1.7), 3.6 - j * .1, (j + c) % 2 == 0 ? WOOLW : WOOLD); }
      for (int i = 0; i < 4; i++) for (int j = 0; j < 5; j++) limb(v(-5.4 + i * 3.6 - 1.5, 55 - j * 3.4, -3.8 - j * .5), v(-5.4 + i * 3.6 + 1.5, 55 - j * 3.4, -3.8 - j * .5), 3.7, (i + j) % 2 == 0 ? WOOLW : WOOLD);
      bar(v(-3, 61, 3), v(3, 61, 3), v(0, 0, 1), 6, 1, CROWB);
      // the right arm: a maul made of a gatepost
      double[] sh = v(-9, 42, 0), el = v(-17, 33, 4), ha = v(-17, 38, 15);
      limb(sh, el, 6, CROWB); limb(el, ha, 4.4, CROWS); for (int i = 0; i < 7; i++) { double t = i / 6.0; double[] p = mix(el, ha, t), q = mix(sh, el, t); bar(p, v(p[0] - 2.4, p[1] - 12 + t * 3, p[2] - 3), v(0, 0, 1), 3.4, .8, i % 2 == 0 ? CROWB : CROWS); bar(q, v(q[0] - 1.6, q[1] - 12, q[2] - 2), v(0, 0, 1), 3.4, .8, i % 2 == 0 ? CROWS : CROWB); }
      for (int i = 0; i < 3; i++) shard(ha, v(ha[0] + 1.8 - i * .4, ha[1] - 1.6 + i * 1.9, ha[2] + 4), 1.3, BEAKG);
      double[] g0 = v(-16.4, 20, 9), g1 = v(-18.6, 66, 23), ax = norm(sub(g1, g0));
      limb(g0, g1, 2, HURDLE); double[] gs = norm(cross(ax, v(1, 0, 0))); double[] h0 = v(g1[0] - gs[0] * 8, g1[1] - gs[1] * 8, g1[2] - gs[2] * 8), h1 = v(g1[0] + gs[0] * 8, g1[1] + gs[1] * 8, g1[2] + gs[2] * 8);
      limb(h0, h1, 8, HURDLE); for (double t : new double[] {.08, .3, .7, .92}) limb(mix(h0, h1, t - .035), mix(h0, h1, t + .035), 9, OLDIRON);
      // the left: the charge, a page that has no end
      sh = v(9, 42, 0); el = v(16, 32, 5); ha = v(13, 37, 17);
      limb(sh, el, 6, CROWB); limb(el, ha, 4.4, CROWS); for (int i = 0; i < 7; i++) { double t = i / 6.0; double[] p = mix(el, ha, t), q = mix(sh, el, t); bar(p, v(p[0] + 3, p[1] - 12 + t * 3, p[2] - 3), v(0, 0, 1), 3.4, .8, i % 2 == 0 ? CROWB : CROWS); bar(q, v(q[0] + 1.6, q[1] - 12, q[2] - 2), v(0, 0, 1), 3.4, .8, i % 2 == 0 ? CROWS : CROWB); }
      for (int i = 0; i < 3; i++) shard(ha, v(ha[0] - 1.6, ha[1] + 2.4 - i * 1.8, ha[2] + 4), 1.3, BEAKG);
      limb(v(7.6, 38.6, 20), v(17.4, 38.6, 18.6), 2.4, PAPERW); double[][] pg = {{12.5, 38, 20.4}, {12.6, 30, 21.6}, {12.9, 21, 21}, {13.3, 12, 21.6}, {13.8, 4, 23.4}, {14.6, .8, 29}, {17, 1.6, 36}, {21, .8, 42}};
      for (int i = 0; i + 1 < pg.length; i++) { bar(pg[i], pg[i + 1], v(1, 0, -.12), 8, .5, PAPERW); if (i < 5) for (int q = 0; q < 3; q++) { double[] p = mix(pg[i], pg[i + 1], .2 + q * .3); box(p[0] - 2.8, p[1] - .3, p[2] + .1, p[0] + 1 + 2 * hash(i, q, 3), p[1] + .3, p[2] + .55, INKL); } }
      disc(v(15.4, 7, 23.6), v(0, .2, 1), 1.7, .8, 6, WAXR);
   }

   public static void main(String[] args) throws Exception {
      GateConceptD5 c = new GateConceptD5();
      c.place(); c.at(4.3, 0, 1.6, -30, 1.46); c.judge(); c.hunterAt(-3.4, 0, 7.8, 24);
      c.crow(-3.1, 1.75, -1.9, -160, 1.35, 1);
      c.sun(-240, 60, -170, 0xffdf9c, 1.6); c.light(-9, 12, 14, 0xdfe6f0, 260, 3); c.light(4, 60, 30, 0xb8c4d4, 2300, 16);
      c.eye = v(-5.2, 1.9, 13.2); c.look = v(-.4, 10.4, -14); c.fov = 80; c.ambient = v(.2, .215, .24); c.fog = v(.36, .37, .37); c.fogDepth = 620; c.exposure = 1.02; c.gloss = .1;
      if (args.length > 3) { c.eye = v(1, 3.4, 9); c.look = v(3.5, 3, 1.4); c.fov = 48; }
      double s = Double.parseDouble(args[1]);
      c.render(new File(args[0], args.length > 3 ? "d5-judge.png" : "d5-crows-assize.png"), (int) (1600 * s), (int) (1000 * s), Integer.parseInt(args[2]));
   }
}
