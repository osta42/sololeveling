package com.sololeveling;

import static com.sololeveling.Sculpt.CLOTH;
import static com.sololeveling.Sculpt.GLOW;
import static com.sololeveling.Sculpt.METAL;
import static com.sololeveling.Sculpt.PLANK;
import static com.sololeveling.Sculpt.ROCK;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/**
 * What is carved in the Mushroom Parish: its people, the rims of the great caps that fold when it is night at last, the
 * pennants that show the wind, spores, ripe caps, the bell and the church doors. The figures are also what the concept
 * picture is drawn with (tools/GateConceptD3.java).
 */
public final class GateD3Shapes {
   static final List<String> NAMES = List.of("hall", "chorister", "sexton", "beadle", "churchwarden", "bell", "doors", "ripe", "jet", "cloud", "ring", "thread", "bank", "burst", "sleeper");
   /** Leaves of a cap's rim; swarms of motes on the wind; puffs of a cloud, a jet and a bank; mushrooms of a ring; knots of a thread. */
   public static final int LEAVES = 12, SWARMS = 26, PUFFS = 7, GUSTS = 9, WAVES = 16, RINGED = 14, KNOTS = 12, CAPS = GateD3Place.CAPS.size(), PENNANTS = GateD3Place.PENNANTS.length, LINKS = 6;

   private GateD3Shapes() {
   }

   static void make(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "hall" -> hall(s);
         case "chorister" -> chorister(s);
         case "sexton" -> sexton(s);
         case "beadle" -> beadle(s);
         case "churchwarden" -> churchwarden(s);
         case "bell" -> bell(s);
         case "doors" -> doors(s);
         case "ripe" -> ripe(s);
         case "jet" -> puffs(s, GUSTS, 5, GOLDEN, GOLDHEART, 1);
         case "cloud" -> puffs(s, PUFFS, 9, SPORE, SPOREHEART, 3);
         case "bank" -> puffs(s, WAVES, 8, SPORE, SPOREHEART, 5);
         case "burst" -> puffs(s, GUSTS, 4, SPORE, SPOREHEART, 7);
         case "ring" -> ring(s);
         case "thread" -> thread(s);
         case "sleeper" -> sleeper(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- the figures

   static final Mat FLESH = mat(CLOTH, .04, .1, 0xe4d6b8, 0xd8c8a6, 0xeee2c8), WINECAP = mat(CLOTH, .03, .3, 0x94222e, 0x821b28, 0xa62c36), TANCAP = mat(CLOTH, .02, .2, 0xa8693a, 0x965b30, 0xb87846), PALECAP = mat(CLOTH, .03, .2, 0xe0cfa6, 0xd2c094, 0xecdcb8),
      SPOT = mat(CLOTH, .08, .1, 0xf4ecd8, 0xeae0c8), GILL = mat(GLOW, 1.0, 0, 0xffc06a, 0xffcc80, 0xf6b45c), GILLDARK = mat(CLOTH, .1, 0, 0x8a5c34, 0x7a502c), LINENW = mat(CLOTH, .06, .05, 0xece8de, 0xdfdacd, 0xf6f3ea), CASSOCK = mat(CLOTH, .01, .05, 0x2c2338, 0x251d30, 0x342a42),
      WINECOAT = mat(CLOTH, .02, .05, 0x5c1830, 0x4e1428, 0x6a1e38), EARTHCOAT = mat(CLOTH, .01, .03, 0x4a3a2c, 0x403226, 0x564434), GILT = mat(METAL, .08, .9, 0xd8a640, 0xc69636, 0xe8b850), IRONW = mat(METAL, 0, .6, 0x5a5e64, 0x4e5258, 0x686c72), HAFT = mat(PLANK, 0, .1, 0x5a4028, 0x4e3722, 0x664930),
      SHELF = mat(CLOTH, .02, .2, 0xc27c40, 0xb06e36, 0xd08a4c), SHELFRIM = mat(CLOTH, .08, .1, 0xf0dcae, 0xe4ce9c), DARKHOLE = mat(CLOTH, 0, 0, 0x1a1018, 0x140c12), SONG = mat(GLOW, 1.6, 0, 0xffd890), INK = mat(METAL, 0, .8, 0x15131c, 0x100e16, 0x1c1a26), INKCAP = mat(CLOTH, .05, .1, 0xe6dfd0, 0xd8d0be, 0xf0eadd),
      TEALCAP = mat(CLOTH, .03, .3, 0x1c8078, 0x176c68, 0x24948a), EMBERCAP = mat(GLOW, .8, 0, 0xff8a34, 0xf67824), MOSSM = mat(ROCK, .02, 0, 0x5a7434, 0x4e662c), PAPER = mat(CLOTH, .1, .05, 0xf0e4c4, 0xe4d6b2), LEATHERB = mat(CLOTH, 0, .15, 0x5a2a1e, 0x4c2218),
      SPORE = mat(GLOW, .75, 0, 0xc4d860, 0xb4ca50, 0xd2e478), SPOREHEART = mat(GLOW, 1.3, 0, 0xeaf6a0), GOLDEN = mat(GLOW, 1.4, 0, 0xffc030, 0xffb01c, 0xffd050), GOLDHEART = mat(GLOW, 2.2, 0, 0xfff0b0), THREADM = mat(GLOW, 1.4, 0, 0xff62b4, 0xff7cc2), BLANKET = mat(CLOTH, .03, .05, 0x3c5a7c, 0x344e6c, 0x466890);

   /** A cap: its rim's middle here, so wide and so high; gills under it, spots on it. */
   static void cap(SculptProps s, double x, double y, double z, double r, double high, Mat skin, Mat spot, int seed) {
      double[] at = {0, .3, .56, .78, .94}, wide = {1, .93, .78, .56, .28};
      for (int i = 0; i < 5; i++) {
         s.disc(v(x, y + high * at[i], z), v(0, 1, 0), r * wide[i], high * (i == 0 ? .34 : .3), r > 9 ? 8 : 6, skin);
      }
      s.disc(v(x, y - high * .16, z), v(0, 1, 0), r * .9, high * .14, 6, GILLDARK);
      int rays = r > 9 ? 16 : 12;
      for (int i = 0; i < rays; i++) {
         double a = Math.PI * 2 * i / rays, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(x + c * r * .22, y - high * .24, z + d * r * .22), v(x + c * r * .9, y - high * .2, z + d * r * .9), v(-d, 0, c), r * .1, high * .16, GILL);
         // the rim turns under
         double t = Math.tan(Math.PI / rays) * 2 * r;
         s.bar(v(x + c * r * .99, y + high * .14, z + d * r * .99), v(x + c * r * .96, y - high * .26, z + d * r * .96), v(-d, 0, c), t, r * .1, skin);
      }
      if (spot != null) {
         for (int i = 0; i < 9; i++) {
            double a = i * 2.4 + seed, t = .18 + .7 * hash(i, seed, 3), q = r * t, up = high * (1.06 - .72 * t * t);
            double[] n = norm(v(Math.cos(a) * t * high / r * 1.6, 1, Math.sin(a) * t * high / r * 1.6));
            s.disc(v(x + Math.cos(a) * q, y + up, z + Math.sin(a) * q), n, r * (.09 + .08 * hash(i, seed, 5)), high * .12, 4, spot);
         }
      }
   }

   /** Panels hung round a body: from so wide at the top to so wide at the foot. */
   static void skirt(SculptProps s, double top, double foot, double narrow, double wide, int parts, Mat m, Mat hem) {
      for (int i = 0; i < parts; i++) {
         double a = Math.PI * 2 * (i + .5) / parts, c = Math.sin(a), d = Math.cos(a), w = i % 2 == 0 ? wide : wide * .93;
         s.bar(v(c * w, foot, d * w * .88), v(c * narrow, top, d * narrow * .88), v(d, 0, -c), 2 * Math.PI * wide / parts * .98, .9, m);
         if (hem != null) {
            s.bar(v(c * (w + .2), foot - .1, d * (w + .2) * .88), v(c * (w - .1), foot + 1.2, d * (w - .1) * .88), v(d, 0, -c), 2 * Math.PI * wide / parts, 1.1, hem);
         }
      }
   }

   /** One of the choir, twenty units to the brim: a surplice, a ruff, a round singing mouth and nothing else for a face. */
   static void chorister(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone("leg" + side, "all", v(e * 1.9, 5, 0));
         s.limb(v(e * 1.9, 5.4, 0), v(e * 2, .9, 0), 2.1, FLESH);
         s.box(e * 2 - 1.3, 0, -1.3, e * 2 + 1.3, 1.2, 2.4, CASSOCK);
      }
      s.bone("body", "all", v(0, 5, 0));
      skirt(s, 11.4, 2.6, 2.9, 5, 9, CASSOCK, null);
      skirt(s, 13.4, 5.4, 2.8, 5.2, 9, LINENW, GILT);
      s.disc(v(0, 11.4, 0), v(0, 1, 0), 3.4, 5.4, 6, LINENW);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 2, 14.4, d * 2), v(c * 5, 13.7 + (i & 1) * .9, d * 5), v(-d, 0, c), 2.2, .7, LINENW);
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone("arm" + side, "body", v(e * 3.2, 12.6, 0));
         s.limb(v(e * 3.2, 12.4, 0), v(e * 4.6, 9.4, 2.4), 2.3, LINENW);
         s.bar(v(e * 4.6, 10, 1.6), v(e * 4.2, 8.8, 5), v(1, 0, 0), 2.8, 3, LINENW);
         s.limb(v(e * 4.2, 8.9, 4.8), v(e * 3.6, 8.7, 6.4), 1.5, FLESH);
      }
      // the book lies in the left hand, open
      s.bone("book", "armL", v(3.4, 8.8, 6.6));
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(2.2, 8.8, 6.8), v(2.2 + e * 3, 9.5, 6.8), v(0, .2, 1), 4.2, .5, LEATHERB);
         s.bar(v(2.2, 9.3, 6.8), v(2.2 + e * 2.7, 10, 6.8), v(0, .2, 1), 3.7, .6, PAPER);
      }
      s.bone("head", "body", v(0, 14, 0));
      s.disc(v(0, 16.6, 0), v(0, 1, 0), 3.1, 5.4, 6, FLESH);
      s.disc(v(0, 17.8, 0), v(0, 1, 0), 3.5, 2.4, 6, FLESH);
      s.bone("mouth", "head", v(0, 16, 3));
      s.disc(v(0, 16, 2.9), v(0, 0, 1), 1.5, .8, 5, DARKHOLE);
      s.disc(v(0, 16, 3), v(0, 0, 1), 1, .9, 5, SONG);
      s.bone("cap", "head", v(0, 19.4, 0));
      cap(s, 0, 20, 0, 7.6, 5.4, WINECAP, SPOT, 2);
   }

   /** A shelf of bracket fungus standing out from here. */
   static void shelf(SculptProps s, double[] at, double[] out, double r) {
      out = norm(out);
      double[] c = v(at[0] + out[0] * r * .4, at[1], at[2] + out[2] * r * .4);
      s.disc(c, v(0, 1, 0), r, r * .3, 5, SHELF);
      s.disc(v(c[0], c[1] - r * .16, c[2]), v(0, 1, 0), r * 1.08, r * .16, 5, SHELFRIM);
      s.disc(v(c[0], c[1] + r * .2, c[2]), v(0, 1, 0), r * .66, r * .22, 4, TANCAP);
   }

   /** Who digs here, thirty-two units to the brim, bent double under what grows on the back. */
   static void sexton(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone("leg" + side, "all", v(e * 3.4, 10, 0));
         s.limb(v(e * 3.4, 10.6, 0), v(e * 4, 5, .8), 4.6, EARTHCOAT);
         s.limb(v(e * 4, 5.6, .8), v(e * 4, 1, 0), 3.8, HAFT);
         s.box(e * 4 - 2.4, 0, -2.2, e * 4 + 2.4, 2, 4, DARKHOLE);
      }
      s.bone("body", "all", v(0, 10, 0));
      skirt(s, 16, 7, 5.4, 6.8, 10, EARTHCOAT, HAFT);
      s.limb(v(0, 12, -.6), v(0, 21, 1.6), 11, EARTHCOAT);
      s.limb(v(0, 19, .4), v(0, 24.4, 4), 12.6, EARTHCOAT);
      s.disc(v(0, 13, 0), v(0, 1, 0), 6.6, 1.8, 6, LEATHERB);
      s.box(-1.4, 12, 5.4, 1.4, 14.2, 6.9, GILT);
      shelf(s, v(-3.4, 25, -3), v(-.5, 0, -1), 4.4);
      shelf(s, v(3.8, 22.4, -4), v(.6, 0, -1), 5);
      shelf(s, v(-2.2, 18.8, -5.4), v(-.2, 0, -1), 4.6);
      shelf(s, v(3, 15.4, -5), v(.4, 0, -1), 3.6);
      shelf(s, v(-6, 21.4, 0), v(-1, 0, -.3), 3.4);
      s.box(-4, 25.2, -2.4, 4, 26.6, 4.4, MOSSM);
      // a lantern at the belt
      s.limb(v(5.6, 13, 4), v(6.8, 10.4, 4.6), .5, IRONW);
      s.box(5.4, 6.6, 3.2, 8.2, 10.2, 6, GILL);
      for (double[] q : new double[][]{{5.4, 3.2}, {8.2, 3.2}, {5.4, 6}, {8.2, 6}}) {
         s.limb(v(q[0], 6.2, q[1]), v(q[0], 10.6, q[1]), .6, IRONW);
      }
      s.box(5, 10.2, 2.8, 8.6, 11, 6.4, IRONW);
      s.box(5, 5.8, 2.8, 8.6, 6.6, 6.4, IRONW);
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone("arm" + side, "body", v(e * 6.4, 22.6, 2.4));
         s.limb(v(e * 6.4, 23, 2.4), v(e * 8.6, 15.4, 4.4), 4.8, EARTHCOAT);
         s.bone("fore" + side, "arm" + side, v(e * 8.6, 15.6, 4.4));
         s.limb(v(e * 8.6, 16, 4.2), v(e * 7.4, 9.4, 9), 4, EARTHCOAT);
         s.limb(v(e * 7.6, 10.4, 8.4), v(e * 7, 8, 10.4), 4.4, HAFT);
         for (int i = -1; i <= 1; i++) {
            s.limb(v(e * 7 + i * 1.3, 8.4, 10.4), v(e * 6.6 + i * 1.2, 6.2, 11.6), 1.2, FLESH);
         }
      }
      s.bone("spade", "foreR", v(-7, 8, 10.8));
      s.limb(v(-7, -3, 6), v(-7, 22, 16.8), 1.5, HAFT);
      s.bar(v(-9.4, 22.4, 17), v(-4.6, 22.4, 17), v(0, 0, 1), 1.6, 1.6, HAFT);
      s.bar(v(-7, -2, 6.4), v(-7, -10, 3), v(1, 0, 0), 7, 1.1, IRONW);
      s.bar(v(-7, -9.6, 3.2), v(-7, -12, 2.2), v(1, 0, 0), 5, 1, IRONW);
      s.bone("head", "body", v(0, 23, 7));
      s.limb(v(0, 22.4, 5), v(0, 22.8, 10.4), 5.8, FLESH);
      s.box(-2.8, 19.6, 8.4, 2.8, 25, 12.4, FLESH);
      s.box(-2.3, 22.4, 12, -.6, 23.6, 12.8, DARKHOLE);
      s.box(.6, 22.4, 12, 2.3, 23.6, 12.8, DARKHOLE);
      s.box(-1.7, 22.7, 12.4, -1, 23.3, 12.95, SONG);
      s.box(1, 22.7, 12.4, 1.7, 23.3, 12.95, SONG);
      for (int i = 0; i < 6; i++) {
         s.shard(v(-2.4 + i * .96, 20.4, 12), v(-2.9 + i * 1.16, 15.4 - (i % 2) * 1.6, 12.6), 1.2, SPOT);
      }
      s.bone("cap", "head", v(0, 25, 9));
      cap(s, 0, 25.6, 9, 10.4, 4.6, TANCAP, null, 1);
   }

   /** Keeps order at the service: a tall ink cap, its rim running down in black drops. */
   static void beadle(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("robe", "all", v(0, 22, 0));
      skirt(s, 24, .6, 4.4, 8.6, 14, WINECOAT, GILT);
      s.bone("body", "all", v(0, 22, 0));
      s.box(-5.4, 21, -3.8, 5.4, 33.6, 3.8, WINECOAT);
      s.box(-6.6, 31, -4.2, 6.6, 34.4, 4.2, WINECOAT);
      s.disc(v(0, 22.6, 0), v(0, 1, 0), 6.2, 1.8, 6, INK);
      for (int i = 0; i < 5; i++) {
         for (int e = -1; e <= 1; e += 2) {
            s.bar(v(e * .7, 23.6 + i * 2.1, 4.1), v(e * 3.6, 24.2 + i * 2.1, 4), v(0, 1, 0), .7, .6, GILT);
         }
      }
      s.box(-2, 31.6, 3.4, 2, 34.6, 5, LINENW);
      s.bar(v(0, 33.4, 4.6), v(0, 27.4, 5), v(1, 0, 0), 3, .8, LINENW);
      // a short cape
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i + .5) / 10, c = Math.sin(a), d = Math.cos(a);
         s.bar(v(c * 8.4, 28, d * 6.4), v(c * 4.6, 35, d * 3.8), v(d, 0, -c), 5, 1, i % 2 == 0 ? WINECOAT : CASSOCK);
         s.bar(v(c * 8.6, 27.6, d * 6.6), v(c * 8.2, 28.8, d * 6.2), v(d, 0, -c), 5.1, 1.2, GILT);
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone("arm" + side, "body", v(e * 6.6, 32.4, 0));
         s.limb(v(e * 6.4, 32.6, 0), v(e * 9.4, 24.6, 1.6), 3.4, WINECOAT);
         s.bone("fore" + side, "arm" + side, v(e * 9.4, 24.8, 1.6));
         // sleeves as wide as sails
         for (int i = 0; i < 4; i++) {
            double w = 3.4 + i * 1.1, z = 2.4 + i * 2.6, y = 23.8 - i * 1.3;
            s.bar(v(e * 9.4 - w * .5, y, z), v(e * 9.4 + w * .5, y, z), v(0, 1, .5), 3 + i * .5, 3, WINECOAT);
            s.bar(v(e * 9.4, y - 1, z), v(e * 9.4, y - 5 - i * 1.6, z - .6), v(1, 0, 0), .9, 3, i == 3 ? GILT : CASSOCK);
         }
         s.limb(v(e * 9.4, 20.4, 10.6), v(e * 9.2, 19.6, 13), 2.2, FLESH);
      }
      s.bone("staff", "foreR", v(-9.2, 19.8, 12.8));
      s.limb(v(-9.2, -14, 12.8), v(-9.2, 36, 12.8), 1.3, INK);
      s.disc(v(-9.2, 37.4, 12.8), v(0, 1, 0), 2.1, 3, 6, GILT);
      s.disc(v(-9.2, 37.4, 12.8), v(1, 0, 0), 1.9, 3, 6, GILT);
      s.disc(v(-9.2, 33.4, 12.8), v(0, 1, 0), 1.6, 1, 5, GILT);
      s.limb(v(-9.2, -14.6, 12.8), v(-9.2, -11, 12.8), 1.9, GILT);
      s.bone("head", "body", v(0, 34.4, 0));
      s.limb(v(0, 33.6, 0), v(0, 41, .3), 5, FLESH);
      s.box(-2, 36.4, 2.2, -.6, 38, 3, DARKHOLE);
      s.box(.6, 36.4, 2.2, 2, 38, 3, DARKHOLE);
      s.bone("cap", "head", v(0, 40, 0));
      double[] r = {6.3, 6.6, 6.2, 5.3, 3.9, 2.1};
      for (int i = 0; i < 6; i++) {
         s.disc(v(0, 39.4 + i * 2.5, 0), v(0, 1, 0), r[i], 2.7, 7, i == 0 ? INK : INKCAP);
      }
      for (int i = 0; i < 22; i++) {
         double a = i * 2.4, y = 41 + 10 * hash(i, 5, 2), q = 6.7 * Math.sqrt(Math.max(.06, 1 - Math.pow((y - 40) / 14, 2)));
         s.shard(v(Math.cos(a) * q, y + 1, Math.sin(a) * q), v(Math.cos(a) * (q + 1.4), y - 1.8, Math.sin(a) * (q + 1.4)), 1.7, INKCAP);
      }
      s.disc(v(0, 39.4, 0), v(0, 1, 0), 5.4, 1, 6, GILL);
      s.bone("drops", "cap", v(0, 39, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, l = 1.6 + 3.4 * hash(i, 9, 4);
         s.shard(v(Math.cos(a) * 6.2, 39.2, Math.sin(a) * 6.2), v(Math.cos(a) * 6.4, 38.4 - l, Math.sin(a) * 6.4), 1.1, INK);
      }
   }

   /** Takes the service where the Incumbent cannot come: sixty units, teal and ember as he is, a cope stiff with fungus, a crook. */
   static void churchwarden(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("robe", "all", v(0, 24, 0));
      skirt(s, 26, .5, 6.4, 12, 16, CASSOCK, GILT);
      for (int i = 0; i < 3; i++) {
         s.bar(v(-2.8 + i * 2.8, 1, 11), v(-2 + i * 2, 25, 6.4), v(1, 0, 0), 2.6, 1, i == 1 ? LINENW : PALECAP);
      }
      s.bone("body", "all", v(0, 24, 0));
      s.limb(v(0, 23, 0), v(0, 40, 0), 14, CASSOCK);
      s.box(-9.6, 36, -5.6, 9.6, 41.6, 5.4, CASSOCK);
      s.bar(v(-3, 41, 6), v(-3, 25, 7.2), v(1, 0, 0), 2.6, 1, GILT);
      s.bar(v(3, 41, 6), v(3, 25, 7.2), v(1, 0, 0), 2.6, 1, GILT);
      for (int i = 0; i < 4; i++) {
         s.disc(v(0, 27 + i * 4, 7.2), v(0, 0, 1), 1.2, .8, 5, EMBERCAP);
      }
      // the cope: open before, a great stiff bell behind
      s.bone("cope", "body", v(0, 41, 0));
      for (int i = 0; i < 13; i++) {
         double a = Math.toRadians(52 + i * 256.0 / 12), c = Math.sin(a), d = Math.cos(a);
         s.bar(v(c * 14.4, 6 + 2 * hash(i, 1, 1), d * 13), v(c * 11.4, 25, d * 10), v(d, 0, -c), 6.6, 1.3, WINECOAT);
         s.bar(v(c * 11.4, 24.6, d * 10), v(c * 8.6, 42.6, d * 6.4), v(d, 0, -c), 5.2, 1.3, WINECOAT);
         s.bar(v(c * 14.8, 5 + 2 * hash(i, 1, 1), d * 13.4), v(c * 14.2, 8, d * 12.8), v(d, 0, -c), 6.7, 1.5, GILT);
         if (i > 1 && i < 11) {
            shelf(s, v(c * 11.6, 13 + 22 * hash(i, 2, 6), d * 10.2), v(c, 0, d), 3 + 2.4 * hash(i, 3, 6));
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         shelf(s, v(e * 10.4, 41, -.6), v(e, 0, 0), 5.4);
         s.bone("arm" + side, "body", v(e * 9.6, 38.6, 1));
         s.limb(v(e * 9.4, 39, 1), v(e * 13, 29.4, 3.4), 5.4, CASSOCK);
         s.bone("fore" + side, "arm" + side, v(e * 13, 29.6, 3.4));
         s.limb(v(e * 13, 30, 3.2), v(e * 12, 23.4, 10.4), 5, CASSOCK);
         s.bar(v(e * 12.2, 24.8, 9), v(e * 12, 23, 11.6), v(1, 0, 0), 6.2, 6.2, GILT);
         s.limb(v(e * 12, 23.2, 11.4), v(e * 11.8, 21.8, 14.4), 3.8, TEALCAP);
         for (int i = -1; i <= 1; i++) {
            s.limb(v(e * 11.8 + i * 1.3, 22, 14), v(e * 11.6 + i * 1.3, 19.4, 15.4), 1.3, TEALCAP);
         }
      }
      // the crook: a young stem, curled
      s.bone("crook", "foreR", v(-11.8, 21.6, 14.6));
      s.limb(v(-11.8, -20, 14.6), v(-11.8, 46, 14.6), 2, HAFT);
      double[] last = v(-11.8, 45.6, 14.6);
      for (int i = 1; i <= 13; i++) {
         double a = Math.toRadians(i * 38), r = 7.4 * (1 - i * .058);
         double[] p = v(-11.8 + 7.4 - Math.cos(a) * r - (7.4 - r) * .2, 46 + Math.sin(a) * r, 14.6);
         s.limb(last, p, 2.5 - i * .1, i % 2 == 0 ? PALECAP : FLESH);
         last = p;
      }
      s.disc(last, v(0, 0, 1), 1.9, 2.2, 5, EMBERCAP);
      s.disc(v(-11.8, 44, 14.6), v(0, 1, 0), 2.6, 1.4, 6, GILT);
      // keys, on the other wrist
      s.bone("keys", "foreL", v(11.8, 20.4, 14.4));
      s.ring(v(11.8, 17.6, 14.4), v(0, 0, 1), 2.8, .7, .7, 10, IRONW, 0);
      for (int i = -1; i <= 1; i++) {
         s.limb(v(11.8 + i * 1.6, 15, 14.4), v(11.8 + i * 2.8, 8.6, 14.4), 1, GILT);
         s.box(11.8 + i * 2.8 - .3, 8.4, 14, 11.8 + i * 2.8 + 1.6, 10, 14.8, GILT);
      }
      s.bone("head", "body", v(0, 42, 1));
      s.limb(v(0, 40, .6), v(0, 48, 1.6), 7.4, TEALCAP);
      // no face: gills, and a dark place in them
      for (int i = -4; i <= 4; i++) {
         s.bar(v(i * .95, 48.6, 5), v(i * 1.05, 42.4 + Math.abs(i) * .6, 5.4 - Math.abs(i) * .3), v(0, 0, 1), 1.2, .5, i % 2 == 0 ? GILL : GILLDARK);
      }
      s.box(-2.3, 44.6, 5.2, -.5, 46, 6.2, DARKHOLE);
      s.box(.5, 44.6, 5.2, 2.3, 46, 6.2, DARKHOLE);
      s.bone("cap", "head", v(0, 48, 1));
      cap(s, 0, 49, 1, 14.6, 7, TEALCAP, EMBERCAP, 4);
      // the ember flower on the crown
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.shard(v(Math.cos(a) * 1.4, 55.6, 1 + Math.sin(a) * 1.4), v(Math.cos(a) * 6.4, 58, 1 + Math.sin(a) * 6.4), 2, EMBERCAP);
      }
      s.disc(v(0, 57, 1), v(0, 1, 0), 2.2, 2.4, 6, SONG);
   }

   // ---------------------------------------------------------------- things

   /** The bell in the tower, itself a cap of bronze; its beam at the origin. */
   private static void bell(SculptProps s) {
      s.at(0, 0, 0, 0, 1.5);
      s.limb(v(-30, 0, 0), v(30, 0, 0), 3, HAFT);
      s.bone("swing", "root", v(0, 0, 0));
      s.box(-5, -4, -2, 5, 2, 2, HAFT);
      double[] r = {4, 8.4, 11, 12.2, 13.6}, y = {-5, -8, -13, -18, -23};
      for (int i = 0; i < 5; i++) {
         s.disc(v(0, y[i], 0), v(0, 1, 0), r[i], i == 0 ? 4 : 5.2, 8, i == 3 ? EMBERCAP : GILT);
      }
      s.disc(v(0, -26, 0), v(0, 1, 0), 14.6, 1.8, 8, GILT);
      s.bone("clapper", "swing", v(0, -10, 0));
      s.limb(v(0, -12, 0), v(0, -28, 0), 1.6, IRONW);
      s.disc(v(0, -29, 0), v(0, 1, 0), 3.2, 4, 6, IRONW);
   }

   /** The two leaves of the church door, five high; the origin at the sill between them. */
   private static void doors(SculptProps s) {
      for (int e = -1; e <= 1; e += 2) {
         s.bone(e > 0 ? "right" : "left", "root", v(e * 24, 0, 0));
         for (int i = 0; i < 4; i++) {
            s.box(e * (.3 + i * 6), 0, -1.6, e * (6 + i * 6), 79 - (3 - i) * 0, 1.6, HAFT);
         }
         for (int i = 0; i < 3; i++) {
            s.box(e * 2, 10 + i * 27, 1.4, e * 24, 13 + i * 27, 2.6, IRONW);
            for (int k = 0; k < 4; k++) {
               s.disc(v(e * (4 + k * 5.6), 11.5 + i * 27, 2.8), v(0, 0, 1), 1, .8, 4, GILT);
            }
         }
         s.ring(v(e * 5, 36, 3), v(0, 0, 1), 3, .9, .9, 10, GILT, 0);
         // what has grown over it
         shelf(s, v(e * 14, 24, 1.6), v(0, 0, 1), 4.6);
         shelf(s, v(e * 8, 58, 1.6), v(0, 0, 1), 3.4);
      }
   }

   /** A ripe cap: strike it, and it goes off with the wind. */
   private static void ripe(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.limb(v(0, 0, 0), v(0, 7, 0), 6, FLESH);
      s.disc(v(0, 1, 0), v(0, 1, 0), 5, 2, 6, FLESH);
      for (int i = 0; i < 7; i++) {
         double a = i * 2.4;
         s.limb(v(Math.cos(a) * 3, 1, Math.sin(a) * 3), v(Math.cos(a) * 7, -.4, Math.sin(a) * 7), 1.4, PALECAP);
      }
      s.bone("ball", "all", v(0, 6, 0));
      double[] r = {6.6, 9.6, 10.8, 10.2, 7.8, 4}, y = {7, 9.8, 13, 16.2, 19, 21};
      for (int i = 0; i < 6; i++) {
         s.disc(v(0, y[i], 0), v(0, 1, 0), r[i], 3.4, 8, i == 2 || i == 3 ? GOLDEN : PALECAP);
      }
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 10.6, 8.6, d * 10.6), v(c * 11, 17.6, d * 11), v(-d, 0, c), 2.4, 1.4, PALECAP);
         s.shard(v(c * 8, 18.6, d * 8), v(c * 11, 21.6, d * 11), 1.6, TANCAP);
      }
      s.bone("star", "ball", v(0, 21, 0));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.shard(v(Math.cos(a) * 1.4, 21.6, Math.sin(a) * 1.4), v(Math.cos(a) * 5.4, 24, Math.sin(a) * 5.4), 1.8, TANCAP);
      }
      s.disc(v(0, 22.4, 0), v(0, 1, 0), 1.6, 1.4, 5, GOLDHEART);
   }

   /** So many tufts of spores, each a bone of its own round its own middle, half a block wide. */
   private static void puffs(SculptProps s, int many, int grains, Mat m, Mat heart, int seed) {
      for (int i = 0; i < many; i++) {
         s.bone("p" + i, "root", v(0, 0, 0));
         for (int k = 0; k < grains; k++) {
            double y = 1 - 2 * (k + .5) / grains, q = Math.sqrt(1 - y * y), a = k * 2.4 + i, r = 8 * (.55 + .45 * hash(i, k, seed));
            double[] c = v(Math.cos(a) * q * r, y * r, Math.sin(a) * q * r);
            double w = 1.1 + 1.5 * hash(k, i, seed + 9);
            s.bar(v(c[0], c[1] - w * .5, c[2]), v(c[0] + w * .3, c[1] + w * .5, c[2]), v(1, 0, .6), w, w, k % 4 == 0 ? heart : m);
         }
      }
   }

   /** Small mushrooms in a circle, one block out: the art sets them where they belong. */
   private static void ring(SculptProps s) {
      for (int i = 0; i < RINGED; i++) {
         s.bone("m" + i, "root", v(0, 0, 0));
         double h = 6 + 4 * hash(i, 1, 5);
         s.limb(v(0, -1, 0), v(.6, h, 0), 1.9, FLESH);
         s.disc(v(.6, h, 0), v(.1, 1, 0), 4.6, 1.6, 5, THREADM);
         s.disc(v(.6, h + 1.4, 0), v(.1, 1, 0), 3.6, 1.6, 5, WINECAP);
         s.disc(v(.6, h + 2.6, 0), v(.1, 1, 0), 2, 1.4, 4, WINECAP);
      }
   }

   /** Threads running through the ground: knots along +z, one block each. */
   private static void thread(SculptProps s) {
      for (int i = 0; i < KNOTS; i++) {
         s.bone("k" + i, "root", v(0, 0, 0));
         for (int j = 0; j < 4; j++) {
            double x0 = -5 + 10 * hash(i, j, 1), x1 = -5 + 10 * hash(i + 1, j, 1);
            s.bar(v(x0, .7 + j * .1, 0), v(x1, .7 + j * .1, 16.4), v(1, 0, 0), 1.3, .5, j == 0 ? THREADM : j == 1 ? SPOREHEART : FLESH);
         }
         s.shard(v(-3 + 6 * hash(i, 7, 1), 0, 8), v(-4 + 8 * hash(i, 8, 1), 4 + 3 * hash(i, 9, 1), 9), 1.4, THREADM);
      }
   }

   /** The only one in the parish who has gone to bed: a small one under a blanket, its cap shut. */
   private static void sleeper(SculptProps s) {
      // a crate for a bed
      s.box(-9, 0, -13, 9, 3, 13, HAFT);
      s.box(-9.6, 0, -14, 9.6, 9, -12.6, HAFT);
      s.box(-9.6, 0, 12.6, 9.6, 6, 14, HAFT);
      s.box(-8, 3, -12.4, 8, 5, 12.4, PALECAP);
      s.box(-6, 5, -12, 6, 7.4, -5.4, LINENW);
      s.bone("body", "root", v(0, 5, -4));
      s.limb(v(0, 7, -5), v(0, 6.6, 7), 6, FLESH);
      s.bone("blanket", "body", v(0, 5, -3));
      s.bar(v(0, 9.6, -3), v(0, 9, 11.4), v(1, 0, 0), 12, 2, BLANKET);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 6.2, 8.4, -3), v(e * 6.8, 8, 11.4), v(0, 1, 0), 5, 1.6, BLANKET);
      }
      s.bar(v(0, 10.4, -3.2), v(0, 10.2, -.6), v(1, 0, 0), 12.6, 2.2, LINENW);
      for (int i = 0; i < 4; i++) {
         s.box(-5 + (i % 2) * 6, 10.2, 2 + i * 2.2, -2 + (i % 2) * 6, 10.8, 4 + i * 2.2, i % 2 == 0 ? WINECAP : PALECAP);
      }
      s.bone("head", "body", v(0, 8, -5));
      s.limb(v(0, 8.4, -4.6), v(0, 9, -8.4), 5.4, FLESH);
      s.limb(v(-1.7, 11.2, -5.6), v(-.5, 11.4, -5.5), .5, DARKHOLE);
      s.limb(v(.5, 11.4, -5.5), v(1.7, 11.2, -5.6), .5, DARKHOLE);
      // shut like an umbrella
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 3.6, 9 + d * 3.6, -7), v(c * .7, 9.4 + d * .7, -15.6), v(-d, c, 0), 3, 1.1, i % 2 == 0 ? WINECAP : SPOT);
      }
      s.bone("breath", "head", v(0, 12, -4));
      s.disc(v(0, 13, -3.4), v(0, 1, 0), .9, 1.6, 5, SPOREHEART);
   }

   // ---------------------------------------------------------------- the hall: what belongs to the place and moves

   private static void hall(SculptProps s) {
      rims(s);
      s.bone("root", "", null);
      far(s);
      for (int i = 0; i < PENNANTS; i++) {
         pennant(s, i);
      }
      cock(s);
      for (int i = 0; i < SWARMS; i++) {
         s.blocksAt(0, 0, 0, 0);
         s.bone("w" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 11; k++) {
            double x = 7 * (hash(i, k, 81) - .5), y = 5 * (hash(i, k, 82) - .5), z = 9 * (hash(i, k, 83) - .5), w = .05 + .05 * hash(i, k, 84);
            s.box(x - w, y - w, z - w, x + w, y + w, z + w, k % 5 == 0 ? GILL : SPOREHEART);
         }
      }
   }

   /** The soft rims of the caps: twelve leaves each, in two parts, made pointing to +z. The art turns them round the cap, and shuts them at the end. */
   private static void rims(SculptProps s) {
      for (int c = 0; c < CAPS; c++) {
         GateD3Place.Cap cap = GateD3Place.CAPS.get(c);
         Mat skin = cap.kind() == GateD3Place.WINE ? WINECAP : cap.kind() == GateD3Place.TAN ? TANCAP : PALECAP;
         double wide = 2 * Math.PI * cap.wide() / LEAVES, l = leaf(cap);
         for (int i = 0; i < LEAVES; i++) {
            double a = Math.PI * 2 * i / LEAVES;
            s.blocksAt(cap.x() + Math.sin(a) * (cap.wide() - .3), cap.under() + 1, cap.z() + Math.cos(a) * (cap.wide() - .3), 0);
            String f = "f" + c + "_" + i, g = "g" + c + "_" + i;
            s.bone(f, "root", v(0, 0, 0));
            for (int k = -1; k <= 1; k++) {
               double x = k * wide * .36;
               s.bar(v(x, .3 - Math.abs(k) * .18, -.5), v(x * 1.02, .1 - Math.abs(k) * .2, l), v(1, 0, 0), wide * .4, .7, skin);
            }
            for (int k = -2; k <= 2; k++) {
               s.bar(v(k * wide * .19, -.35, 0), v(k * wide * .17, -.5, l), v(1, 0, 0), .34, .3, (k & 1) == 0 ? GILL : FLESH);
            }
            if (hash(c, i, 3) > .35) {
               double x = wide * (hash(c, i, 4) - .5) * .6;
               s.disc(v(x, .62, l * .5), v(0, 1, 0), .5 + .4 * hash(c, i, 6), .3, 4, SPOT);
            }
            s.bone(g, f, v(0, 0, l));
            for (int k = -1; k <= 1; k++) {
               double x = k * wide * .3;
               s.bar(v(x * 1.15, .1 - Math.abs(k) * .2, l - .2), v(x * .6, -.5 - Math.abs(k) * .1, l * 1.9), v(1, 0, 0), wide * .34, .6, skin);
            }
            s.bar(v(0, -.4, l), v(0, -.85, l * 1.86), v(1, 0, 0), .34, .3, GILL);
            s.bar(v(-wide * .26, -.9, l * 1.93), v(wide * .26, -.9, l * 1.93), v(0, 1, 0), .8, .7, SPOT);
         }
      }
   }

   /** How long one part of a leaf is, in blocks. */
   public static double leaf(GateD3Place.Cap cap) {
      return cap.wide() * .24;
   }

   /** Caps beyond the rim of the hollow, one behind the other in the dusk. */
   private static void far(SculptProps s) {
      Mat[] dusk = {mat(CLOTH, .1, 0, 0x4a3050, 0x43304c), mat(CLOTH, .14, 0, 0x4c3c62, 0x453a5c), mat(CLOTH, .2, 0, 0x564a74, 0x50466c)};
      Mat[] dim = {mat(GLOW, .55, 0, 0xc08058), mat(GLOW, .42, 0, 0xa07068), mat(GLOW, .34, 0, 0x867084)};
      for (int i = 0; i < 26; i++) {
         double a = i * 2.4 + .7, q = 62 + 26 * hash(i, 1, 91) + (i % 3) * 16, x = Math.cos(a) * q, z = Math.sin(a) * q - 5, h = 16 + 22 * hash(i, 2, 91), r = 8 + 9 * hash(i, 3, 91);
         int m = Math.min(2, (int)((q - 60) / 22));
         s.blocksAt(x, -8, z, 0);
         s.limb(v(0, 0, 0), v(1, h, 0), 2.6 + r * .1, dusk[m]);
         s.disc(v(1, h, 0), v(0, 1, 0), r * .82, .7, 6, dim[m]);
         for (int k = 0; k < 4; k++) {
            s.disc(v(1, h + .9 + k * r * .15, 0), v(0, 1, 0), r * (1 - .06 * k * k - .02 * k), r * .16, 7, dusk[m]);
         }
      }
      s.at(0, 0, 0, 0, 1);
   }

   /** A pole with a long tongue of cloth: links along +z, the art turns the first downwind and lets the rest follow. */
   private static void pennant(SculptProps s, int i) {
      double[] at = GateD3Place.PENNANTS[i];
      double y = GateD3Place.feet(at[0], at[1]);
      s.blocksAt(at[0], y, at[1], 0);
      s.limb(v(0, 0, 0), v(0, 6.6, 0), .2, HAFT);
      s.disc(v(0, 6.7, 0), v(0, 1, 0), .24, .3, 5, GILT);
      s.disc(v(0, .1, 0), v(0, 1, 0), .4, .3, 5, IRONW);
      String on = "root";
      for (int k = 0; k < LINKS; k++) {
         String name = "n" + i + "_" + k;
         s.bone(name, on, v(0, 6, .1 + k * .72));
         double w = 1.1 * (1 - k * .13);
         s.bar(v(0, 6, .1 + k * .72), v(0, 6, .1 + (k + 1.04) * .72), v(0, 1, 0), w, .09, k % 2 == 0 ? WINECAP : PAPER);
         s.bar(v(0, 6 + w * .5, .1 + k * .72), v(0, 6 + w * .44, .1 + (k + 1.02) * .72), v(0, 1, 0), .12, .12, GILT);
         on = name;
      }
      s.bone("root", "", null);
   }

   /** The weathercock on the spire. */
   private static void cock(SculptProps s) {
      s.blocksAt(GateD3Place.TOWER_X, GateD3Place.V + GateD3Place.TIP + 1, GateD3Place.TOWER_Z, 0);
      s.limb(v(0, -1, 0), v(0, 2.4, 0), .2, IRONW);
      s.bone("cock", "root", v(0, 2, 0));
      s.limb(v(0, 2, -1.6), v(0, 2, 2), .14, GILT);
      s.shard(v(0, 2, -1.4), v(0, 2, -2.4), .5, GILT);
      s.disc(v(0, 2.8, 0), v(1, 0, 0), .8, .24, 6, GILT);
      s.limb(v(0, 3, -.5), v(0, 3.9, -.8), .4, GILT);
      s.shard(v(0, 3.9, -.8), v(0, 3.8, -1.4), .3, GILT);
      s.shard(v(0, 4, -.8), v(0, 4.6, -.5), .36, WINECAP);
      for (int i = 0; i < 4; i++) {
         s.shard(v(0, 2.9, .5), v(0, 3.1 + i * .5, 1.9 - i * .24), .4, GILT);
      }
   }
}
