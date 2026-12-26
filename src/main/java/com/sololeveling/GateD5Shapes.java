package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * What is carved on the hill of the Crows' Assize: twigs, bent grass, pages, and ten thousand crows. A crow in the air is five
 * boxes, a body and two pairs of wings; all of one layer fly at one height, so one bone beats the wings of them all.
 */
final class GateD5Shapes {
   static final Mat CROWB = mat(Sculpt.CLOTH, 0, .22, 0x14151b, 0x0f1015, 0x1b1d25), CROWS = mat(Sculpt.CLOTH, 0, .5, 0x23273a, 0x1c2030, 0x2c3148), CROWF = mat(Sculpt.CLOTH, 0, .1, 0x17181f, 0x12131a, 0x1e2029),
      BEAKG = mat(Sculpt.CLOTH, 0, .3, 0x6f6c68, 0x625f5c, 0x7c7975), BEAKP = mat(Sculpt.CLOTH, 0, .35, 0xa39c90, 0x938c81, 0xb3aca0), CLAW = mat(Sculpt.CLOTH, 0, .2, 0x3a3836, 0x312f2d, 0x45423f),
      WOOLW = mat(Sculpt.CLOTH, 0, .03, 0xd9d3c5, 0xc9c3b4, 0xe6e1d5), WOOLD = mat(Sculpt.CLOTH, 0, .03, 0xaea798, 0x9f988a, 0xbdb6a7), PAPER = mat(Sculpt.CLOTH, .04, .04, 0xe9e3d2, 0xddd6c4, 0xf2eddf), INKL = mat(Sculpt.CLOTH, 0, 0, 0x55504a, 0x4c4843), WAX = mat(Sculpt.CLOTH, 0, .5, 0x8e2224, 0x7d1c1e, 0x9d2a2b),
      EYE = mat(Sculpt.GLOW, 4, 0, 0xffd27a), SHINY = mat(Sculpt.METAL, .3, 1, 0xe6c27a, 0xd4ae5c, 0xf4d592), DULL = mat(Sculpt.METAL, 0, .3, 0x5c4f38, 0x51462f, 0x685a42), BRASSD = mat(Sculpt.METAL, 0, .5, 0x6e5228, 0x5f4722, 0x7b5d2f), STEEL = mat(Sculpt.METAL, .05, 1, 0xaab0b8, 0x9ba1aa, 0xbcc2c9), IRON = mat(Sculpt.METAL, 0, .4, 0x4a4540, 0x403b37, 0x565049),
      GLASS = mat(Sculpt.GLOW, 1.2, .6, 0xcfdce6, 0xbccbd8), FLASH = mat(Sculpt.GLOW, 8, 0, 0xffe9b0), LAPEL = mat(Sculpt.CLOTH, 0, .1, 0x4a1c24, 0x3f181e, 0x55222b), HURDLE = mat(Sculpt.PLANK, 0, .04, 0x7a6c5a, 0x6c5f4f, 0x887966), HURDLED = mat(Sculpt.PLANK, 0, .03, 0x5c5144, 0x50463b, 0x685c4e),
      WHITE = mat(Sculpt.CLOTH, .12, .1, 0xf0eee8, 0xe4e1da, 0xfaf8f3), WHITED = mat(Sculpt.CLOTH, .06, .1, 0xc6c4c4, 0xb8b6b7);
   private static final Mat ASHB = mat(Sculpt.PLANK, 0, .06, 0x5f5750, 0x534b45, 0x6b635b), ASHD = mat(Sculpt.PLANK, 0, .05, 0x443d38, 0x39332f, 0x4f4842), STRAWG = mat(Sculpt.CLOTH, 0, .03, 0xc2b48e, 0xb3a57f, 0xd0c39e), STRAWD = mat(Sculpt.CLOTH, 0, .03, 0x978a6a, 0x887b5e, 0xa59877),
      HEATHER = mat(Sculpt.CLOTH, 0, .02, 0x5a4a44, 0x4e403b, 0x66554e), STONEL = mat(Sculpt.ROCK, 0, .05, 0x8a8c8c, 0x7b7d7e, 0x9a9c9b);

   /** Into how many parts the grass and the crows of the tree are cut: from the west to the east, so a gust can cross them. */
   static final int BANDS = 10, PARTS = 8, WHEEL = 10, STREAM = 14, SPOUT = 7, CORDON = 8, PAGES = 12;

   private GateD5Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "roost" -> roost(s);
         case "wheel" -> wheel(s);
         case "stream" -> stream(s);
         case "cordon" -> cordon(s);
         case "spout" -> spout(s);
         case "papers" -> papers(s);
         case "jurybox" -> jurybox(s);
         case "heap" -> heap(s);
         case "bell" -> bell(s);
         case "mirror" -> mirror(s);
         case "key" -> key(s);
         case "gate" -> gate(s);
         case "hoard" -> hoard(s);
         case "last" -> last(s);
         case "relics" -> relics(s);
         case "quill" -> quill(s);
         default -> GateD5Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- crows

   /** A crow in the air, wings of a block, in the layer {@code name}: bones name, name+u (wings up), name+d (wings down). */
   private static void flyer(SculptProps s, String name, double x, double y, double z, double turn, double k) {
      s.at(x, y, z, turn, 16 * k);
      s.bone(name, name, null);
      s.bar(v(0, -.01, -.42), v(0, .03, .40), v(1, 0, 0), .19, .17, CROWF);
      for (int i = 0; i < 2; i++) {
         double up = i == 0 ? 1 : -1;
         s.bone(name + (i == 0 ? "u" : "d"), name, null);
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * .05, 0, .06), v(d * .72, .46 * up, -.12), v(0, 0, 1), .36, .05, CROWF);
         }
      }
   }

   private static void layer(SculptProps s, String name, String parent, double y) {
      s.blocksAt(0, 0, 0, 0);
      s.bone(name, parent, v(0, y, 0));
      s.bone(name + "u", name, v(0, y, 0));
      s.bone(name + "d", name, v(0, y, 0));
   }

   /** A ring that is broken into crowds: ten layers, each at its own height, radius 24 to 40. */
   private static void wheel(SculptProps s) {
      for (int g = 0; g < WHEEL; g++) {
         double y = (g - 4.5) * 1.1;
         layer(s, "w" + g, "root", y);
         double from = 360 * hash(g, 2, 3);
         for (int i = 0; i < 22; i++) {
            double along = i < 15 ? 90 * hash(g, i, 4) * hash(g, i, 9) + i * 3 : 360 * hash(g, i, 5), a = from + along, r = 31 + 13 * (hash(g, i, 6) + hash(g, i, 7) - 1), q = Math.toRadians(a);
            flyer(s, "w" + g, Math.sin(q) * r, y, Math.cos(q) * r, a + 90 + 24 * (hash(g, i, 8) - .5), 1.15 + .7 * hash(g, i, 10));
         }
      }
   }

   /** Fourteen small crowds, all made at the same place, facing +z: the art lays them along a line. */
   private static void stream(SculptProps s) {
      for (int g = 0; g < STREAM; g++) {
         layer(s, "s" + g, "root", 0);
         for (int i = 0; i < 13; i++) {
            double a = Math.PI * 2 * hash(g, i, 14), r = 5.5 * Math.sqrt(hash(g, i, 15));
            flyer(s, "s" + g, Math.cos(a) * r, 0, Math.sin(a) * r * 1.5, 22 * (hash(g, i, 16) - .5), 1.1 + .6 * hash(g, i, 17));
         }
      }
   }

   private static void cordon(SculptProps s) {
      for (int g = 0; g < CORDON; g++) {
         double y = .5 + g * .72;
         layer(s, "c" + g, "root", y);
         for (int i = 0; i < 19; i++) {
            double a = 360.0 * (i + .8 * hash(g, i, 24)) / 19, r = 15.4 + 1.5 * (hash(g, i, 25) - .5) + g * .12, q = Math.toRadians(a);
            flyer(s, "c" + g, Math.sin(q) * r, y, Math.cos(q) * r, a + 90 + 16 * (hash(g, i, 26) - .5), 1.15 + .45 * hash(g, i, 27));
         }
      }
   }

   /** Crows that go up together: seven layers close round the middle; the art opens and lifts them. */
   private static void spout(SculptProps s) {
      for (int g = 0; g < SPOUT; g++) {
         double y = .4 + g * .55;
         layer(s, "p" + g, "root", y);
         for (int i = 0; i < 8; i++) {
            double a = 360.0 * (i + .7 * hash(g, i, 34)) / 8, r = 3.6 + 4.4 * hash(g, i, 35), q = Math.toRadians(a);
            flyer(s, "p" + g, Math.sin(q) * r, y, Math.cos(q) * r, a + 90, .8 + .4 * hash(g, i, 36));
         }
      }
   }

   /** A crow that sits, twelve units long: body, tail, wings; its head on two bones, one looking each way. */
   private static void sitter(SculptProps s, double x, double y, double z, double turn, double k, String bone, String left, String right, boolean feet) {
      s.at(x, y, z, turn, k);
      s.bone(bone, bone, null);
      s.bar(v(0, 4.4, -4), v(0, 8.6, 4), v(1, 0, 0), 5, 5, CROWB);
      s.bar(v(0, 5.2, -3), v(0, 1.6, -11), v(1, 0, 0), 3.4, 1.2, CROWB);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 2.7, 8.4, 3), v(d * 2.4, 3, -8), v(0, 1, 0), 4, .9, CROWS);
         if (feet) {
            s.limb(v(d * 1.4, 4, .4), v(d * 1.5, 0, .8), .7, CLAW);
         }
      }
      for (int i = 0; i < 2; i++) {
         double h = i == 0 ? 1 : -1;
         s.bone(i == 0 ? left : right, i == 0 ? left : right, null);
         s.bar(v(h * .3, 10, 1.6), v(h * 1.3, 10.4, 5.6), v(1, 0, 0), 4, 4, CROWB);
         s.bar(v(h * 1.2, 10.2, 5), v(h * 3.2, 9.3, 9.6), v(1, 0, 0), 1.6, 1.7, BEAKG);
      }
   }

   private static void roost(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int g = 0; g < PARTS; g++) {
         double[] at = v(-20 + g * 7, 30, GateD5Tree.Z);
         s.bone("r" + g, "root", at);
         s.bone("r" + g + "a", "r" + g, at);
         s.bone("r" + g + "b", "r" + g, at);
      }
      int k = 0;
      for (double[] p : seats()) {
         int g = Math.clamp((int)Math.floor((p[0] + 23.5) / 7), 0, PARTS - 1);
         sitter(s, p[0], p[1], p[2], (hash(k, 5, 9) - .5) * 150, 1.05 + .4 * hash(k, 6, 9), "r" + g, "r" + g + "a", "r" + g + "b", false);
         k++;
      }
   }

   /** Where crows sit in the tree. */
   static java.util.List<double[]> seats() {
      java.util.List<double[]> all = new java.util.ArrayList<>();
      int k = 0;
      for (int pass = 0; pass < 4; pass++) {
         for (GateD5Tree.Bough b : GateD5Tree.boughs()) {
            k++;
            if (b.deep() < 1 || b.deep() == 1 && pass > 2 || hash(k, 3, 9) > (b.deep() > 2 ? .052 : .15) || Math.abs(norm(sub(b.b(), b.a()))[1]) > .86) {
               continue;
            }
            double t = hash(k, 4, 9), w = b.w0() + (b.w1() - b.w0()) * t;
            double[] p = mix(b.a(), b.b(), t);
            boolean blocks = b.thick() >= .95;
            double top = !blocks ? p[1] + w * .42 : w / 2 < .72 ? Math.floor(p[1]) + 1 : Math.floor(p[1] + w / 2 - .5) + 1;
            all.add(v(p[0], top, p[2]));
         }
      }
      return all;
   }

   private static void jurybox(SculptProps s) {
      for (int i = 0; i < 12; i++) {
         int[] p = GateD5Place.POSTS[i];
         s.blocksAt(p[0] + .5, p[2], p[1] + .5, 0);
         s.bone("j" + i, "root", v(0, 0, 0));
         s.bone("j" + i + "h", "j" + i, v(0, .6, .15));
         s.bone("j" + i + "x", "j" + i, v(0, .6, .15));
         sitter(s, p[0] + .5, p[2], p[1] + .5, -90 + 20 * (hash(i, 2, 61) - .5), 1.35 + .2 * hash(i, 3, 61), "j" + i, "j" + i + "h", "j" + i + "x", true);
         s.bone("j" + i + "h", "j" + i, null);
         s.box(-1.2, 10.8, 4.4, 3.8, 11.6, 5.2, EYE);
         s.bone("j" + i + "x", "j" + i, null);
         s.box(-3.8, 10.8, 4.4, 1.2, 11.6, 5.2, EYE);
      }
   }

   /** Thirty crows asleep in a heap on the bench, heads under their wings. */
   private static void heap(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("sleep", "root", v(0, 0, 0));
      for (int g = 0; g < 3; g++) {
         s.bone("n" + g, "sleep", v(0, 0, 0));
      }
      for (int i = 0; i < 34; i++) {
         double a = i * 2.4, r = 1.7 * Math.sqrt(1 - i / 34.0), y = 2.3 * Math.pow(i / 34.0, .8);
         s.at(Math.cos(a) * r, y, Math.sin(a) * r * .8, i * 137, 1.3 + .3 * hash(i, 1, 8));
         s.bone("n" + i % 3, "sleep", null);
         s.bar(v(0, 3, -5), v(0, 5.4, 5), v(1, 0, 0), 7, 6, CROWB);
         s.bar(v(0, 4, -4), v(0, 1.4, -12), v(1, 0, 0), 3.6, 1.2, CROWB);
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * 3.2, 6.4, 5), v(d * 2.6, 2.4, -8), v(0, 1, 0), 4.6, 1, CROWS);
         }
      }
      // a white corner of wool looks out
      s.blocksAt(0, 0, 0, 0);
      s.bone("wool", "sleep", v(0, 2.2, 0));
      s.box(-.3, 2.2, .45, .35, 2.6, .9, WOOLW);
      s.box(.3, 2.0, .5, .6, 2.35, .85, WOOLD);
   }

   // ---------------------------------------------------------------- the hill

   private static boolean bare(double x, double z) {
      double d = Math.hypot(x, z), wx = Math.abs(x);
      return d < 19.6 || GateD5Place.out(x, z) > 41 || GateD5Place.onRoad(x, z) || Math.hypot(wx - GateD5Place.YARDX, z - GateD5Place.YARDZ) < 9 || wx > 19 && wx < 34 && z > -1 && z < 11 || Math.hypot(x - GateD5Tree.X, z - GateD5Tree.Z) < 9.5 || wx < 9.5 && z < -10 && z > -23
         || z > 18 && z < 28 && wx < 14;
   }

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("twigs", "root", v(0, 0, 0));
      java.util.List<GateD5Tree.Bough> all = GateD5Tree.boughs();
      for (int i = 0; i < all.size(); i++) {
         GateD5Tree.Bough b = all.get(i);
         if (b.deep() == 4 && i + 1 < all.size() && all.get(i + 1).a() == b.b()) {
            // the thinnest have no twigs of their own: two pieces are drawn as one
            GateD5Tree.Bough next = all.get(++i);
            s.limb(b.a(), mix(b.a(), next.b(), 1.04), Math.max(.14, b.thick()), ASHD);
         } else if (b.thick() < .95) {
            s.limb(b.a(), mix(b.a(), b.b(), 1.05), Math.max(.16, b.thick()), b.deep() < 3 ? ASHB : ASHD);
         }
      }
      // where a bough of blocks ends it is drawn out thin, so that no step is seen against the sky
      for (int i = 0; i < BANDS; i++) {
         double[] at = v(-40 + i * 9, 0, 0);
         s.bone("g" + i, "root", at);
         s.bone("t" + i, "g" + i, at);
      }
      int made = 0;
      for (int i = 0; i < 2600 && made < 400; i++) {
         double x = (hash(i, 1, 91) - .5) * 84, z = 42 - 98 * hash(i, 2, 91);
         if (bare(x, z) || GateD5Place.patch(x, z, 7, 77) < .4) {
            continue;
         }
         double y = GateD5Place.ground(x, z), n = GateD5Place.patch(x, z, 9, 33);
         if (Math.abs(GateD5Place.ground(x + .5, z) - y) > .6 || Math.abs(GateD5Place.ground(x - .5, z) - y) > .6) {
            continue;
         }
         made++;
         int g = Math.clamp((int)Math.floor((x + 44.5) / 9), 0, BANDS - 1);
         s.blocksAt(x, y, z, 0);
         if (n > .66 && i % 3 == 0) {
            s.bone("g" + g, "root", null);
            for (int q = 0; q < 5; q++) {
               double a = q * 1.26, r = .16 + .2 * hash(i, q, 5);
               s.limb(v(0, -.05, 0), v(Math.cos(a) * r + .18, .42 + .2 * hash(i, q, 6), Math.sin(a) * r), .13, HEATHER);
            }
            continue;
         }
         double l = .55 + .5 * hash(i, 4, 91);
         for (int q = 0; q < 6; q++) {
            double ox = (hash(i, q, 92) - .5) * .8, oz = (hash(i, q, 93) - .5) * .8, h = l * (.8 + .4 * hash(i, q, 94));
            s.bone("g" + g, "root", null);
            s.bar(v(ox, -.08, oz), v(ox + .14 * h, h * .6, oz), v(0, 0, 1), .05, .04, STRAWD);
            s.bone("t" + g, "g" + g, null);
            s.bar(v(ox + .125 * h, h * .56, oz), v(ox + .56 * h, h * 1.02, oz + .06), v(0, 0, 1), .04, .035, q % 2 == 0 ? STRAWG : STRAWD);
         }
      }
      // pages under stones, and against whatever stopped them
      s.blocksAt(0, 0, 0, 0);
      s.bone("pages", "root", v(0, 0, 0));
      made = 0;
      for (int i = 0; i < 700 && made < 90; i++) {
         double x = (hash(i, 1, 81) - .5) * 76, z = 40 - 80 * hash(i, 2, 81), d = Math.hypot(x, z);
         if (d > 17 && d < 20 || GateD5Place.out(x, z) > 40 || Math.abs(x) < 9 && z < -10 && z > -23 || Math.hypot(x - GateD5Tree.X, z - GateD5Tree.Z) < 8 || d < 17 && i % 3 != 0) {
            continue;
         }
         double y = GateD5Place.ground(x, z);
         if (Math.abs(GateD5Place.ground(x + .6, z) - y) > .2 || Math.abs(GateD5Place.ground(x - .6, z) - y) > .2 || Math.abs(GateD5Place.ground(x, z + .6) - y) > .2 || Math.abs(GateD5Place.ground(x, z - .6) - y) > .2) {
            continue;
         }
         made++;
         s.blocksAt(x, y, z, 360 * hash(i, 5, 81));
         s.bar(v(-.3, .03, 0), v(.05, .035, 0), v(0, 0, 1), .44, .03, PAPER);
         s.bar(v(.04, .035, 0), v(.32, .035 + .16 * hash(i, 6, 81), 0), v(0, 0, 1), .44, .03, PAPER);
         for (int q = 0; q < 2; q++) {
            s.box(-.24 + q * .13, .046, -.16, -.18 + q * .13, .056, .06 + .1 * hash(i, q, 82), INKL);
         }
         if (i % 2 == 0) {
            s.box(-.14, .04, -.12, .08, .2, .1, STONEL);
         }
      }
      // rails of the dock and over the pens, crooked, as somebody tied them
      s.blocksAt(0, 0, 0, 0);
      s.bone("rails", "root", v(0, 0, 0));
      for (int m = -1; m <= 1; m += 2) {
         double[] a = v(m * 24.5, GateD5Place.ROWS + 1.15, 4.4), b = v(m * 24.5, GateD5Place.ROWS + 1.05, 4.4);
         if (m > 0) {
            for (int k = 0; k < 4; k++) {
               double z = 1.5 + k * 3, x0 = k % 2 == 0 ? 24.2 : 26.2;
               s.limb(v(x0, GateD5Place.ROWS + 1.12 + .1 * hash(k, 1, 3), z), v(x0 + 6.6, GateD5Place.ROWS + 1.08 + .14 * hash(k, 2, 3), z), .16, HURDLE);
            }
         }
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * i / 8, b = Math.PI * (i + 1) / 8, r = 3.9, cz = GateD5Place.DOCKZ + .5;
         s.limb(v(.5 + Math.cos(a) * r, 1.1 + .1 * hash(i, 1, 6), cz + Math.sin(a) * r), v(.5 + Math.cos(b) * r, 1.1 + .1 * hash(i + 1, 1, 6), cz + Math.sin(b) * r), .17, HURDLE);
      }
      // the bench: a black cloth over the desk, an ink pot, a heap of pages, a candle that has gone out
      s.bone("desk", "root", v(0, 0, 0));
      double top = GateD5Place.BENCH + 1;
      s.box(-3.4, top, -12.1, 4.4, top + .05, -10.93, LAPEL);
      s.box(-3.4, top - 1.5, -11.0, 4.4, top + .05, -10.9, LAPEL);
      for (int i = 0; i < 16; i++) {
         s.box(-3.35 + i * .49, top - 1.75 - .16 * hash(i, 1, 2), -11.02, -3.05 + i * .49, top - 1.45, -10.88, BRASSD);
      }
      for (int k = 0; k < 9; k++) {
         s.blocksAt(3.2, top + .05 + k * .06, -11.5, -12 + 24 * hash(k, 3, 3));
         s.box(-.32, 0, -.42, .32, .055, .42, k % 3 == 1 ? INKL : PAPER);
      }
      s.blocksAt(-2.6, top + .05, -11.5, 10);
      s.box(-.18, 0, -.18, .18, .3, .18, IRON);
      s.shard(v(0, .25, 0), v(-.4, 1.1, -.25), .12, WHITE);
   }

   private static void papers(SculptProps s) {
      for (int i = 0; i < PAGES; i++) {
         s.blocksAt(0, 0, 0, 0);
         s.bone("q" + i, "root", v(0, 0, 0));
         double c = .1 + .12 * hash(i, 1, 1);
         s.bar(v(-.36, c, 0), v(-.08, 0, 0), v(0, 0, 1), .5, .035, PAPER);
         s.bar(v(-.1, 0, 0), v(.14, .02, 0), v(0, 0, 1), .5, .035, PAPER);
         s.bar(v(.12, .02, 0), v(.36, -c, 0), v(0, 0, 1), .5, .035, PAPER);
         s.box(-.06, .02, -.16, 0, .035, .14, INKL);
         s.box(.05, .025, -.16, .11, .045, .06, INKL);
      }
   }

   // ---------------------------------------------------------------- what shines

   private static void glint(SculptProps s, double y, double k) {
      s.bone("flash", "root", v(0, y, 0));
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * i / 4;
         double[] u = v(Math.cos(a) * k, y + Math.sin(a) * k, 0), w = v(-Math.cos(a) * k, y - Math.sin(a) * k, 0);
         s.bar(u, w, v(0, 0, 1), i % 2 == 0 ? .07 : .04, .05, FLASH);
      }
   }

   private static void bell(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("frame", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * .62, -.4, 0), v(d * .5, 1.75, 0), .15, HURDLE);
         s.limb(v(d * .56, .6, 0), v(d * .1, 1.6, 0), .09, HURDLED);
      }
      s.limb(v(-.72, 1.7, 0), v(.72, 1.76, 0), .18, HURDLE);
      for (int q = 0; q < 2; q++) {
         Mat a = q == 0 ? SHINY : DULL;
         s.bone("swing" + q, "root", v(0, 1.62, 0));
         s.disc(v(0, 1.42, 0), v(0, 1, 0), .2, .18, 4, a);
         s.disc(v(0, 1.18, 0), v(0, 1, 0), .28, .34, 5, a);
         s.disc(v(0, .94, 0), v(0, 1, 0), .36, .2, 6, a);
         s.disc(v(0, .82, 0), v(0, 1, 0), .44, .08, 6, q == 0 ? SHINY : BRASSD);
         s.box(-.07, .62, -.07, .07, .8, .07, IRON);
      }
      glint(s, 1.1, 1.3);
   }

   private static void mirror(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("frame", "root", v(0, 0, 0));
      s.limb(v(-.4, -.4, -.3), v(-.1, 1.5, -.1), .11, HURDLE);
      s.limb(v(.4, -.4, -.3), v(.1, 1.5, -.1), .11, HURDLE);
      for (int q = 0; q < 2; q++) {
         s.bone("swing" + q, "root", v(0, 1.1, 0));
         s.ring(v(0, 1.1, 0), v(0, .12, 1), .62, .13, .14, 14, q == 0 ? SHINY : DULL, 0);
         s.disc(v(0, 1.1, -.02), v(0, .12, 1), .57, .05, 7, q == 0 ? GLASS : IRON);
         s.bar(v(0, .5, .04), v(0, .02, .1), v(1, 0, 0), .13, .12, q == 0 ? SHINY : DULL);
         if (q == 0) {
            s.bar(v(-.3, 1.0, .04), v(.05, 1.45, .0), v(0, 0, 1), .05, .07, FLASH);
         }
      }
      glint(s, 1.1, 1.4);
   }

   private static void key(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("frame", "root", v(0, 0, 0));
      s.limb(v(0, -.4, -.12), v(.04, 1.95, -.12), .16, HURDLE);
      s.limb(v(-.1, 1.75, -.12), v(.1, 1.8, .16), .08, IRON);
      for (int q = 0; q < 2; q++) {
         Mat a = q == 0 ? SHINY : DULL;
         s.bone("swing" + q, "root", v(0, 1.75, .1));
         s.ring(v(0, 1.5, .1), v(0, 0, 1), .24, .09, .1, 10, a, 0);
         s.limb(v(0, 1.26, .1), v(0, .3, .1), .11, a);
         s.box(-.1, 1.12, .02, .1, 1.2, .18, a);
         s.box(.02, .32, .05, .3, .44, .15, a);
         s.box(.02, .52, .05, .24, .62, .15, a);
      }
      glint(s, 1.0, 1.2);
   }

   // ---------------------------------------------------------------- the rest

   /** The hurdle in the gateway, four wide along z, on a post at its north end; crows on its top rail. */
   private static void gate(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("leaf", "root", v(0, 0, -2));
      for (int i = 0; i < 6; i++) {
         double z = -1.95 + i * .78;
         s.limb(v(0, .05, z), v(.03 * (i % 3 - 1), 2.5 + .2 * hash(i, 1, 1), z), .15, i % 2 == 0 ? HURDLE : HURDLED);
      }
      for (int q = 0; q < 5; q++) {
         s.limb(v(.08 * (q % 2 * 2 - 1), .35 + q * .48, -2), v(.08 * (q % 2 * 2 - 1), .4 + q * .47, 2), .14, q % 2 == 0 ? HURDLED : HURDLE);
      }
      s.limb(v(.12, .3, -1.9), v(.12, 2.3, 1.9), .12, HURDLE);
      s.bone("sat", "leaf", v(0, 2.5, 0));
      for (int i = 0; i < 5; i++) {
         sitter(s, 0, 2.38, -1.6 + i * .8, i % 2 == 0 ? 70 : -110, 1.1 + .2 * hash(i, 3, 3), "sat", "sat", "sat", true);
      }
      // a page on it: nobody may come in
      s.blocksAt(0, 0, 0, 0);
      s.bone("leaf", "root", null);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .2 - .02, 1.1, -.35, d * .2 + .02, 1.9, .25, PAPER);
         s.box(d * .23 - .02, 1.2, -.12, d * .23 + .02, 1.36, .04, WAX);
      }
   }

   private static void hoard(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("nest", "root", v(0, 0, 0));
      for (int i = 0; i < 34; i++) {
         double a = i * 2.39, r = .7 + .12 * hash(i, 1, 2), y = .08 + .32 * hash(i, 2, 2);
         s.limb(v(Math.cos(a) * r, y, Math.sin(a) * r), v(Math.cos(a + 1.1) * r, y + .1 * hash(i, 3, 2), Math.sin(a + 1.1) * r), .09, i % 3 == 0 ? HURDLE : HURDLED);
      }
      s.disc(v(0, .12, 0), v(0, 1, 0), .66, .16, 6, WOOLD);
      for (int i = 0; i < 16; i++) {
         double a = i * 2.1, r = .3 + .3 * hash(i, 1, 4);
         double[] c = v(Math.cos(a) * r, .28 + .1 * hash(i, 2, 4), Math.sin(a) * r);
         if (i % 3 == 0) {
            s.disc(c, v(.2, 1, .1), .11, .04, 4, SHINY);
         } else if (i % 3 == 1) {
            s.limb(c, v(c[0] + .25, c[1] + .1, c[2] + .1), .05, STEEL);
         } else {
            s.box(c[0] - .06, c[1], c[2] - .06, c[0] + .06, c[1] + .1, c[2] + .06, i % 2 == 0 ? GLASS : BRASSD);
         }
      }
      s.bone("bird", "root", v(0, .3, 0));
      white(s, 0, .26, 0, 20, 1.15, "bird", "bhead", "shut", "open");
      s.blocksAt(0, 0, 0, 0);
      s.bone("gift", "root", v(0, .5, .8));
      s.disc(v(0, .5, .8), v(0, .3, 1), .14, .05, 5, SHINY);
      s.box(-.03, .5, .78, .03, .72, .82, SHINY);
   }

   /** The white one. */
   private static void white(SculptProps s, double x, double y, double z, double turn, double k, String bone, String head, String shut, String open) {
      s.at(x, y, z, turn, k);
      s.bone(bone, bone, null);
      s.bar(v(0, 3, -5), v(0, 6, 5), v(1, 0, 0), 6.4, 6, WHITE);
      s.bar(v(0, 4, -4), v(0, 2, -12), v(1, 0, 0), 3.6, 1.2, WHITED);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 3.1, 6.6, 4), v(d * 2.6, 2.6, -8), v(0, 1, 0), 4.6, 1, WHITED);
      }
      s.bone(head, bone, v(0, 7.4, 4));
      s.bar(v(0, 8, 2.6), v(0, 9, 6.6), v(1, 0, 0), 4.2, 4.2, WHITE);
      s.bar(v(0, 8.8, 6), v(0, 7.8, 11), v(1, 0, 0), 1.6, 1.8, BEAKP);
      s.bone(shut, head, v(0, 9, 5));
      s.box(-2.3, 9, 4.6, 2.3, 9.4, 5.8, INKL);
      s.bone(open, head, v(0, 9, 5));
      s.box(-2.35, 8.8, 4.6, 2.35, 10, 5.8, EYE);
   }

   /** The last crow, on the bench; black and white in one, the art shows which. Its wings open from its sides. */
   private static void last(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int q = 0; q < 2; q++) {
         String b = q == 0 ? "black" : "white";
         Mat m = q == 0 ? CROWB : WHITE, w = q == 0 ? CROWS : WHITED;
         s.at(0, 0, 0, 0, 1.5);
         s.bone(b, "root", v(0, 6, 0));
         s.bar(v(0, 4.4, -4), v(0, 8.6, 4), v(1, 0, 0), 5, 5, m);
         s.bar(v(0, 5.2, -3), v(0, 2.4, -11), v(1, 0, 0), 3.4, 1.2, m);
         s.bone(b + "fold", b, v(0, 6, 0));
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * 2.7, 8.4, 3), v(d * 2.4, 3, -8), v(0, 1, 0), 4, .9, w);
            s.limb(v(d * 1.4, 4, .4), v(d * 1.5, 0, .8), .7, CLAW);
            s.limb(v(d * 1.5, .3, 0), v(d * 1.8, .3, 2.6), .6, CLAW);
         }
         s.bone(b + "head", b, v(0, 9, 3));
         s.bar(v(0, 9.6, 1.6), v(0, 10.4, 5.6), v(1, 0, 0), 4, 4, m);
         s.bar(v(0, 10.2, 5), v(0, 9.3, 10), v(1, 0, 0), 1.6, 1.7, q == 0 ? BEAKG : BEAKP);
         s.box(-2.2, 10.4, 4, 2.2, 11.4, 5, EYE);
         for (int d = -1; d <= 1; d += 2) {
            String side = d > 0 ? "L" : "R";
            s.bone(b + side, b, v(d * 2, 8, 1));
            for (int i = 0; i < 4; i++) {
               s.bar(v(d * 2, 8, 2 - i), v(d * (15 - i * 2.4), 8.4, -2 - i * 2.6), v(0, 0, 1), 3.6, .6, i % 2 == 0 ? w : m);
            }
         }
      }
   }

   /** One of his feathers, stuck in the ground like a pen. */
   private static void quill(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("pen", "root", v(0, 0, 0));
      s.limb(v(0, -.1, 0), v(.06, 1.5, -.1), .05, BEAKP);
      for (int i = 0; i < 5; i++) {
         double y = .4 + i * .24;
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(.02, y, 0), v(d * (.26 - i * .03), y + .34, -.08), v(0, 0, 1), .2, .03, i % 2 == 0 ? CROWB : CROWS);
         }
      }
   }

   /** What is left of him: the wig, the maul, his spectacles. */
   private static void relics(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("wig", "root", v(0, .3, 0));
      s.at(0, -3.1, -.35, 0, 1.1);
      GateD5Bodies.wig(s);
      s.blocksAt(0, 0, 0, 0);
      s.bone("maul", "root", v(-1.6, .4, 0));
      s.limb(v(-1.6, .35, -1.6), v(-1.9, .35, 1.4), .14, HURDLE);
      s.limb(v(-2.5, .35, 1.4), v(-1.3, .35, 1.5), .6, HURDLE);
      s.limb(v(-2.35, .35, 1.4), v(-2.25, .35, 1.4), .68, IRON);
      s.limb(v(-1.55, .35, 1.48), v(-1.45, .35, 1.49), .68, IRON);
      s.bone("wire", "root", v(.9, .05, .5));
      s.ring(v(.8, .05, .5), v(0, 1, .1), .17, .04, .04, 8, SHINY, 0);
      s.ring(v(1.2, .05, .55), v(0, 1, .1), .17, .04, .04, 8, SHINY, 0);
   }
}
