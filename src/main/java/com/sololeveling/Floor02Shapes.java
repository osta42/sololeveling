package com.sololeveling;

import static com.sololeveling.Sculpt.v;

/** What moves by itself on floor 2: its four kinds of monster, the curtains, the night board, and the lights that warn. */
final class Floor02Shapes {
   static final Sculpt.Mat AMBERLINE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xFFD080), WHITELINE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xFFFFFF), ORANGELINE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xFF7A2A),
      NUMBER = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xFFC878), KING = Sculpt.mat(Sculpt.GLOW, 5, 0, 0xB070FF), PLATE = Sculpt.mat(Sculpt.METAL, 0, 0, 0x241A12, 0x1F160F, 0x2A1F16),
      SHEET = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xB4AE9F, 0xA69F90, 0xC1BBAC), GREY = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x4A4F5A, 0x42464F, 0x535965), HOLLOW = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x080608, 0x0B090B),
      SCREEN = Sculpt.mat(Sculpt.CLOTH, 0.3, 0, 0xD8CFB9, 0xCCC2AB, 0xE3DBC7), HIDE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x5A3A26, 0x4D3120, 0x67442E);
   /** The colours a warning can have, by its state's lowest two bits. */
   static final int AMBER = 0, WHITE = 1, ORANGE = 2;
   private static final Sculpt.Mat[] LINES = {AMBERLINE, WHITELINE, ORANGELINE};
   private static final String[] COLOURS = {"a", "w", "o"};
   /** The numbers of the fifteen, in the order they are put on the floor; the last on the board is the king's. */
   static final int[] TAGS = {213, 218, 217, 229, 234, 237, 250, 253, 206, 223, 240, 244, 227, 242, 260};

   private Floor02Shapes() {
   }

   static void shape(String name, SculptProps s) {
      switch (name) {
         case "hall" -> Floor02Hall.hall(s);
         case "bedridden" -> bedridden(s);
         case "snuffer" -> snuffer(s);
         case "turner" -> turner(s);
         case "sister" -> sister(s);
         case "front" -> front(s);
         case "great" -> great(s);
         case "board" -> board(s);
         case "arc" -> arc(s);
         case "line" -> line(s);
         case "ring" -> round(s);
         case "lane" -> lane(s);
         case "hatch" -> hatch(s);
         case "hush" -> hush(s);
         case "cone" -> cone(s);
         case "wreck" -> wreck(s);
         case "bedfall" -> bedfall(s);
         case "low" -> low(s);
         case "bundle" -> bundle(s);
         case "oil" -> oil(s);
         case "cot" -> cot(s);
         case "shade" -> shade(s);
         default -> {
         }
      }
   }

   private static double[] round(double a, double r, double y, double deep) {
      return v(Math.cos(a) * r, y, Math.sin(a) * r * deep);
   }

   /** A tag that shines a little, so that whoever wears it is seen in the dark. */
   private static void tag(SculptProps s, double x, double y, double z) {
      Floor02Hall.tag(s, v(x, y, z));
      s.box(x - .7, y - 2.8, z + .6, x + .7, y - 2.3, z + .8, NUMBER);
   }

   // ---------------------------------------------------------------- the Bedridden

   private static void bedridden(SculptProps s) {
      s.bone("body", "root", v(0, 10, -2));
      // a spine that stands up under the sheet, the belly low
      s.limb(v(0, 9.6, -10), v(0, 11, 0), 6, SHEET);
      s.limb(v(0, 10.8, -1), v(0, 12, 8), 7, SHEET);
      for (int i = 0; i < 7; i++) {
         double z = -11 + i * 3.1, y = 13 + Math.sin(i * .55) * 1.6, w = 4.4 + (i > 3 ? 1.4 : .3 * i), low = 6.4 + 1.6 * Sculpt.hash(i, 3, 2);
         Sculpt.Mat m = i % 3 == 1 ? Sculpt.BANDAGE : SHEET;
         for (int e = -1; e <= 1; e += 2) {
            s.bar(v(e * .2, y, z), v(e * w, y - 2.6, z + .5), v(0, 0, 1), 3.6, 1, m);
            s.bar(v(e * w, y - 2.2, z + .5), v(e * (w - .4), low, z + 1), v(0, 0, 1), 3.5, 1.1, i % 2 == 0 ? m : SHEET);
         }
         s.box(-.8, y - .3, z - .7, .8, y + .9, z + .7, Sculpt.SKIN);
      }
      for (int e = -1; e <= 1; e += 2) {
         // shoulder blades
         s.bar(v(e * 1.6, 14.8, 4), v(e * 5, 15.6, 7.6), v(0, 0, 1), 3.6, 1.2, SHEET);
         s.disc(v(e * 5.6, 12.6, 8.4), v(1, 0, 0), 2.5, 3, 5, Sculpt.BANDAGE);
      }
      // the night light it was lifted from still hangs by its strap
      s.bar(v(-5, 14, 2), v(5.4, 8.4, 4), v(0, 0, 1), 1.3, .6, Sculpt.LEATHER);
      s.bone("head", "body", v(0, 12, 10));
      s.limb(v(0, 12, 8), v(0, 12.4, 12), 3.2, Sculpt.BANDAGE);
      s.box(-3.3, 9.6, 11.4, 3.3, 16.2, 17.4, SHEET);
      s.box(-2.7, 10.2, 11, 2.7, 17, 16.4, SHEET);
      s.box(-3.8, 11.2, 12, 3.8, 15, 16.4, SHEET);
      s.bar(v(-3.3, 15.4, 17.3), v(3.4, 14.2, 17.5), v(0, 1, 0), 1.7, .7, Sculpt.BANDAGE);
      s.bar(v(-3.2, 13.2, 17.4), v(3.3, 14.2, 17.4), v(0, 1, 0), 1.3, .5, Sculpt.BANDAGE);
      // the cloth sucked in at the mouth, and what looks through it
      s.box(-1.6, 10, 17.2, 1.6, 12.4, 17.6, HOLLOW);
      s.bar(v(-2.4, 12.8, 17.4), v(2.4, 12.8, 17.4), v(0, 1, 0), .8, 1, SHEET);
      s.bar(v(-2.3, 9.8, 17.2), v(2.3, 9.8, 17.2), v(0, 1, 0), .8, 1, SHEET);
      for (int i = 0; i < 4; i++) {
         s.limb(v(-1.5 + i, 12.4, 17.7), v(-.7 + i * .5, 10.2, 17.8), .3, Sculpt.BANDAGE);
      }
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 1.7 - .8, 13.6, 17.5, e * 1.7 + .8, 14.9, 18, HOLLOW);
         s.box(e * 1.7 - .35, 14, 17.8, e * 1.7 + .35, 14.55, 18.2, Floor02Ward.GAZE);
      }
      s.ring(v(0, 12.2, 11), v(0, .1, 1), 3.9, 1, 1.4, 10, Sculpt.LEATHER, 0);
      s.bar(v(1, 15.8, 10.4), v(4.6, 19.4, 7.4), v(1, 0, 0), 1.6, .5, SHEET);
      s.bar(v(-.6, 15.8, 10.4), v(-4, 18, 6), v(1, 0, 0), 1.8, .5, SHEET);
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 6, 12.6, 8.4), el = v(e * 11.4, 13.4, 11), wr = v(e * 8.8, 2.4, 15.4);
         s.bone("arm" + side, "body", sh);
         s.limb(sh, el, 2.5, Sculpt.BANDAGE);
         s.limb(Sculpt.mix(sh, el, .5), Sculpt.mix(sh, el, .74), 3, SHEET);
         s.bone("fore" + side, "arm" + side, el);
         s.disc(el, v(1, 0, 0), 1.5, 2.4, 4, Sculpt.SKIN);
         s.limb(el, wr, 2, Sculpt.SKIN);
         s.limb(Sculpt.mix(el, wr, .3), Sculpt.mix(el, wr, .62), 2.6, Sculpt.BANDAGE);
         s.limb(Sculpt.mix(el, wr, .82), Sculpt.mix(el, wr, .95), 2.7, Sculpt.LEATHER);
         s.bar(Sculpt.mix(el, wr, .88), v(e * 11, .6, 12), v(0, 0, 1), 1.2, .5, Sculpt.LEATHER);
         s.box(e * 8.6 - 1.7, .6, 14.6, e * 8.6 + 1.7, 2.4, 18, Sculpt.SKIN);
         for (int i = 0; i < 4; i++) {
            double x = e * 8.6 + (i - 1.5) * 1;
            s.limb(v(x, 1.7, 17.6), v(x + (i - 1.5) * .5, 2.2, 20.2 - Math.abs(i - 1.5) * .4), .75, Sculpt.SKIN);
            s.limb(v(x + (i - 1.5) * .5, 2.2, 20 - Math.abs(i - 1.5) * .4), v(x + (i - 1.5) * .8, .3, 22.8 - Math.abs(i - 1.5) * .7), .55, Sculpt.BONE);
         }
         s.limb(v(e * 7, 1.4, 15.4), v(e * 5.4, .4, 17.6), .8, Sculpt.SKIN);
         double[] hip = v(e * 3.2, 9.4, -10), knee = v(e * 8.4, 11.6, -5.4), heel = v(e * 6.4, 1.8, -14.6);
         s.bone("leg" + side, "body", hip);
         s.limb(hip, knee, 2.9, SHEET);
         s.bone("shin" + side, "leg" + side, knee);
         s.disc(knee, v(1, 0, .3), 1.8, 2.6, 4, Sculpt.SKIN);
         s.limb(knee, heel, 2, Sculpt.SKIN);
         s.limb(Sculpt.mix(knee, heel, .2), Sculpt.mix(knee, heel, .55), 2.6, Sculpt.BANDAGE);
         s.box(e * 6.4 - 1.1, .2, -15.8, e * 6.4 + 1.1, 1.9, -10.2, Sculpt.SKIN);
         s.box(e * 6.4 - 1.3, .3, -11, e * 6.4 + 1.3, 1.3, -9, Sculpt.SKIN);
         if (e > 0) {
            tag(s, 7.6, 5.4, -14.4);
         }
      }
      // the sheet it could not leave behind: three lengths, each hung from the last
      double[] from = v(0, 10.4, -11);
      String last = "body";
      for (int n = 0; n < 3; n++) {
         double[] to = v((n & 1) * 2 - 1, n == 0 ? 3.4 : 1.2 - n * .2, from[2] - 8.6);
         s.bone("tail" + n, last, from);
         for (int i = 0; i < 4; i++) {
            double x = (i - 1.5) * (2.5 + n * .5), out = (i & 1) * .9;
            s.bar(v(from[0] + x * .9, from[1] + out - Math.abs(x) * .2, from[2] + .5), v(to[0] + x * 1.1, to[1] + out * .5 + .2, to[2] - (n == 2 ? 3 * Sculpt.hash(i, 5, 5) : .3)), v(1, 0, 0), 3.1 + n * .5, .7, n == 1 && i == 2 ? Sculpt.APRON : SHEET);
         }
         last = "tail" + n;
         from = to;
      }
      // as the cloth shows it while it lies there; hung by its art before the curtain
      s.at(0, 0, 0, 0, 1);
      Floor02Ward.lying(s, "shade", "root");
   }

   // ---------------------------------------------------------------- the Snuffer

   private static void snuffer(SculptProps s) {
      s.bone("body", "root", v(0, 20, 0));
      // a nightgown to the floor with hardly anyone in it
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * (i + .5) / 14;
         double[] side = v(-Math.sin(a), 0, Math.cos(a));
         s.bone("body", "root", null);
         s.bar(round(a, 3.1, 33.4, .7), round(a, 3.7, 21, .8), side, 2.1, .9, i % 3 == 0 ? Sculpt.LINEN : SHEET);
         s.bone(Math.sin(a) > 0 ? "front" : "back", "body", v(0, 22, 0));
         double hem = 1 + 2.6 * Sculpt.hash(i, 2, 7);
         s.bar(round(a, 3.6, 22, .8), round(a, 5.2 + (i & 1) * .5, 11.4, .9), side, 2.7, .8 + (i & 1) * .3, i % 3 == 0 ? Sculpt.LINEN : SHEET);
         s.bar(round(a, 5.1 + (i & 1) * .5, 12, .9), round(a, 6.6 + (i & 1) * .9, hem, .95), side, 3.4, .7 + (i & 1) * .3, i % 5 == 2 ? Sculpt.BANDAGE : SHEET);
      }
      s.bone("body", "root", null);
      s.limb(v(0, 12, 0), v(0, 34, 0), 4, HOLLOW);
      s.bar(v(-5.4, 32.4, 0), v(0, 34.4, 0), v(0, 0, 1), 4.2, 1.8, SHEET);
      s.bar(v(5.4, 32.4, 0), v(0, 34.4, 0), v(0, 0, 1), 4.3, 1.9, SHEET);
      s.ring(v(0, 21.6, 0), v(0, 1, 0), 3.5, 1, 1.2, 10, Sculpt.LEATHER, 0);
      s.bar(v(1.6, 21.6, 3.1), v(2.6, 11, 5), v(1, 0, 0), .9, .5, Sculpt.LEATHER);
      for (int i = 0; i < 4; i++) {
         s.box(-.4, 24 + i * 2.4, 2.5, .4, 24.8 + i * 2.4, 3.2, Sculpt.OLDBRASS);
      }
      // the neck and the cone it wears for a head
      s.limb(v(0, 33.6, 0), v(0, 36.6, .6), 1.8, Sculpt.SKIN);
      cap(s, "head", "body", "ember");
      // the same once more for its death: it drops out of the gown whole
      cap(s, "cap", "root", "capember");
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 5.4, 32, 0), el = v(e * 8, 22.6, -1.4), wr = e < 0 ? v(-6.6, 13, 3) : v(7.4, 18.6, 7);
         s.bone("arm" + side, "body", sh);
         s.limb(sh, el, 2.2, Sculpt.COAT);
         s.bar(v(e * 5.8, 32.6, 0), Sculpt.mix(sh, el, .8), v(0, 0, 1), 3.4, 2.7, SHEET);
         s.bone("fore" + side, "arm" + side, el);
         s.limb(el, wr, 1.7, Sculpt.COAT);
         s.limb(Sculpt.mix(el, wr, .7), Sculpt.mix(el, wr, .92), 2.5, Sculpt.LINEN);
         for (int i = 0; i < 4; i++) {
            double[] k = v(wr[0] + (i - 1.5) * .7, wr[1] - 2, wr[2] + (e < 0 ? .5 : 1.2));
            s.limb(wr, k, .7, Sculpt.SKIN);
            s.limb(k, e < 0 ? v(k[0], k[1] - 2.6, k[2] + .3) : v(k[0] + .6, k[1] - .2, k[2] + 1.4), .5, Sculpt.SKIN);
         }
      }
      // 54 of pole, upright in the right hand; its small cone hangs from a hinge at the top
      s.bone("pole", "foreR", v(7.4, 18, 8));
      s.limb(v(7.4, .6, 8), v(7.4, 54, 8), 1.1, Sculpt.OLDBRASS);
      for (int i = 0; i < 4; i++) {
         s.disc(v(7.4, 6 + i * 13.6, 8), v(0, 1, 0), 1, 1, 4, Sculpt.BRASS);
      }
      s.limb(v(7.4, 15, 8), v(7.4, 21, 8), 1.6, Sculpt.LEATHER);
      s.limb(v(7.4, 53.6, 7.6), v(7.4, 55.6, 11), 1, Sculpt.BRASS);
      s.bone("tip", "pole", v(7.4, 55.4, 11));
      s.disc(v(7.4, 54.6, 11), v(0, 1, 0), .9, 1.2, 4, Sculpt.BRASS);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(7.4 + c * .7, 54.4, 11 + q * .7), v(7.4 + c * 2.7, 48.6, 11 + q * 2.7), v(-q, 0, c), 1.9, .6, (i & 1) == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
      }
      s.ring(v(7.4, 48.6, 11), v(0, 1, 0), 2.9, .7, .9, 10, Sculpt.BRASS, 0);
      s.bone("body", "root", null);
      tag(s, -2.8, 21, 3.2);
   }

   private static void cap(SculptProps s, String name, String parent, String ember) {
      s.bone(name, parent, v(0, 35, .4));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, c = Math.cos(a), q = Math.sin(a);
         double[] side = v(-q, 0, c);
         if (i == 2 || i == 3) {
            // a slit before the face
            s.bar(v(c * 3, 41.6, .5 + q * 3), v(c * .8, 48.4, 1.6 + q * .8), side, 1.3, .8, Sculpt.OLDBRASS);
            continue;
         }
         s.bar(v(c * 5.3, 34.6, .2 + q * 5.3), v(c * 3, 41.6, .5 + q * 3), side, 3, .8, (i & 1) == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
         s.bar(v(c * 3.1, 41.2, .5 + q * 3.1), v(c * .8, 48.4, 1.6 + q * .8), side, 1.9, .8, (i & 1) == 0 ? Sculpt.OLDBRASS : Sculpt.BRASS);
      }
      s.ring(v(0, 34.6, .2), v(0, 1, 0), 5.7, 1, 1.4, 14, Sculpt.BRASS, 0);
      s.ring(v(0, 41.4, .5), v(0, 1, .1), 3.4, .8, 1, 12, Sculpt.BRASS, 0);
      s.disc(v(0, 48.6, 1.6), v(0, 1, .1), 1.4, 1.2, 5, Sculpt.OLDBRASS);
      s.ring(v(0, 51, 1.8), v(1, 0, 0), 1.6, .6, .7, 9, Sculpt.BRASS, 0);
      s.disc(v(0, 38, .2), v(0, 1, 0), 2.7, 6, 5, HOLLOW);
      s.disc(v(0, 43.4, .8), v(0, 1, 0), 1.9, 5, 5, HOLLOW);
      s.bone(ember, name, v(0, 38, 3.4));
      s.disc(v(0, 37.6, 3.4), v(0, 1, 0), 1.1, 1.9, 4, Sculpt.AMBER);
      s.limb(v(0, 38.2, 3.3), v(.2, 40.4, 2.7), .6, Sculpt.CANDLE);
   }

   // ---------------------------------------------------------------- the Turner

   private static void turner(SculptProps s) {
      s.bone("hips", "root", v(0, 23, -2));
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] hip = v(e * 5, 23, -2), knee = v(e * 6.6, 12.6, 1.6), foot = v(e * 6.4, 2.4, -2.4);
         s.bone("leg" + side, "hips", hip);
         s.limb(hip, knee, 7, Sculpt.HOOD);
         s.limb(Sculpt.mix(hip, knee, .1), Sculpt.mix(hip, knee, .7), 7.8, Sculpt.COAT);
         s.bone("shin" + side, "leg" + side, knee);
         s.limb(knee, foot, 5.4, Sculpt.HOOD);
         s.bar(v(e * 6.6, 14, 4.4), v(e * 6.5, 5, 1), v(1, 0, 0), 4.6, 1, Sculpt.LEATHER);
         s.box(e * 6.4 - 3.2, 0, -5.8, e * 6.4 + 3.2, 4.4, 3, Sculpt.LEATHER);
         s.box(e * 6.4 - 3, 0, 2, e * 6.4 + 3, 3, 6.6, Sculpt.LEATHER);
         s.box(e * 6.4 - 3.5, 1, -6.2, e * 6.4 + 3.5, 1.8, -2, Sculpt.IRON);
      }
      s.bone("hips", "root", null);
      s.box(-7.6, 20, -6.4, 7.6, 27, 4, Sculpt.HOOD);
      s.box(-8.4, 24.4, -7, 8.4, 27.4, 4.8, Sculpt.LEATHER);
      s.box(-2, 23.8, 4.4, 2, 28, 5.8, Sculpt.OLDBRASS);
      s.bone("apron", "hips", v(0, 26, 5));
      for (int i = 0; i < 4; i++) {
         double x = (i - 1.5) * 4.2;
         s.bar(v(x * .9, 25.6, 5.4 + (i & 1) * .5), v(x * 1.1, 6 + 2.6 * Sculpt.hash(i, 6, 1), 7.4 + (i & 1) * .9), v(1, 0, 0), 4.8, .9, Sculpt.APRON);
      }
      s.box(-3, 14, 7.2, 3.4, 19, 8.6, Sculpt.LEATHER);
      s.limb(v(-1, 18, 8), v(-1.4, 22.4, 7.8), .7, Sculpt.STEEL);
      s.limb(v(1.4, 18, 8), v(1.8, 21, 7.8), .8, Sculpt.BRASS);
      // bent forward from the hips: a back like a wall
      s.bone("body", "hips", v(0, 26, -1));
      s.limb(v(0, 25, -1), v(0, 35, 1), 14, Sculpt.HOOD);
      s.bar(v(0, 32, 1), v(0, 45, 4.6), v(1, 0, 0), 22, 12.4, Sculpt.HOOD);
      s.bar(v(0, 39, -.6), v(0, 48, 2.6), v(1, 0, 0), 19, 9, Sculpt.COAT);
      s.bar(v(-13, 43.4, 4), v(-2, 48.6, 3), v(0, 0, 1), 10, 6, Sculpt.HOOD);
      s.bar(v(13, 43.4, 4), v(2, 48.6, 3), v(0, 0, 1), 10.4, 6.2, Sculpt.HOOD);
      s.bar(v(0, 26, 6.4), v(0, 43, 11.6), v(1, 0, 0), 13.4, 1.1, Sculpt.APRON);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 10, 47.4, 7.4), v(e * -6, 28, 8), v(0, 0, 1), 2.4, .9, Sculpt.LEATHER);
         s.bar(v(e * 9.6, 49.6, 2.4), v(e * -7, 30, -7), v(0, 0, 1), 2.4, 1, Sculpt.LEATHER);
         s.box(e * 4 - 1.5, 38, 10.4, e * 4 + 1.5, 41, 12.4, Sculpt.OLDBRASS);
         // spare straps, their buckles swinging
         s.bar(v(e * 9, 33, -5), v(e * 10.4, 21, -7), v(0, 0, 1), 1.9, .6, Sculpt.LEATHER);
         s.box(e * 10.4 - .5, 19.4, -8.4, e * 10.4 + .5, 21.6, -5.8, Sculpt.BRASS);
      }
      // the coat's tails
      for (int i = 0; i < 5; i++) {
         double x = (i - 2) * 3.6;
         s.bar(v(x, 30, -6.4), v(x * 1.25, 11 + 3 * Sculpt.hash(i, 8, 1), -9.4 - (i & 1)), v(1, 0, 0), 4.2, 1, Sculpt.COAT);
      }
      s.bone("head", "body", v(0, 45, 8));
      s.limb(v(0, 44, 5), v(0, 45.6, 10), 7, Sculpt.HOOD);
      s.box(-3.8, 41.8, 8, 3.8, 51, 15, Sculpt.BANDAGE);
      s.box(-4.4, 43.6, 8.8, 4.4, 49.6, 14.4, Sculpt.BANDAGE);
      s.box(-3.2, 50.4, 8.8, 3.2, 52.2, 14, Sculpt.BANDAGE);
      // wound flat from brow to chin
      for (int i = 0; i < 6; i++) {
         double y = 42.8 + i * 1.5, tilt = (Sculpt.hash(i, 4, 8) - .5) * 1.8;
         s.bar(v(-4, y - tilt, 15), v(4, y + tilt, 15.2 + (i & 1) * .3), v(0, 1, 0), 1.7, .7, i == 2 ? Sculpt.APRON : Sculpt.BANDAGE);
      }
      s.box(-4.8, 41, 7.6, 4.8, 43.4, 14.4, Sculpt.LEATHER);
      s.bar(v(3.6, 48, 9), v(6.4, 41, 5), v(0, 0, 1), 1.8, .6, Sculpt.BANDAGE);
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 13.4, 43.4, 4.4), el = v(e * 17, 29.4, 6.6), wr = v(e * 13.4, 16.6, 13.4);
         s.bone("arm" + side, "body", sh);
         s.limb(sh, el, 6.4, Sculpt.HOOD);
         s.disc(v(e * 14, 44.4, 4.4), v(1, 0, 0), 4.6, 5.4, 6, Sculpt.LEATHER);
         s.disc(v(e * 17, 44.4, 4.4), v(1, 0, 0), 1.6, 1, 4, Sculpt.OLDBRASS);
         s.bone("fore" + side, "arm" + side, el);
         s.limb(el, wr, 5.2, HIDE);
         s.limb(Sculpt.mix(el, wr, -.05), Sculpt.mix(el, wr, .3), 6.6, Sculpt.HOOD);
         for (int i = 0; i < 3; i++) {
            s.limb(Sculpt.mix(el, wr, .46 + i * .18), Sculpt.mix(el, wr, .54 + i * .18), 6.1, i == 1 ? Sculpt.OLDBRASS : Sculpt.LEATHER);
         }
         // hands as wide as a pillow
         s.bone("hand" + side, "fore" + side, wr);
         s.box(e * 13.4 - 4.4, 11, 11.6, e * 13.4 + 4.4, 17, 16, HIDE);
         for (int i = 0; i < 4; i++) {
            double x = e * 13.4 + (i - 1.5) * 2.3;
            s.limb(v(x, 11.8, 13.8), v(x * 1.01, 7.6, 14.8), 2, HIDE);
            s.limb(v(x * 1.01, 8, 14.8), v(x, 5.4, 17.4 - Math.abs(i - 1.5) * .4), 1.7, HIDE);
         }
         s.limb(v(e * 9.4, 15, 14), v(e * 8, 10.4, 17), 2, HIDE);
      }
      tagOnBelt(s);
      // the bed he pushes: hung from the root, not from him
      s.bone("bed", "root", v(0, 0, 40));
      s.bed(0, 0, 2.55, 180, false);
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 4; i++) {
         double x = (i & 1) * 16.6 - 8.3, z = 24.8 + (i >> 1) * 32;
         s.disc(v(x, 1.7, z), v(1, 0, 0), 2.2, 1.2, 5, Sculpt.IRON);
      }
      // whoever lies strapped to it, the face covered
      s.limb(v(0, 15.8, 30), v(0, 16.6, 46), 9.6, SHEET);
      s.limb(v(0, 15.4, 45), v(0, 15.8, 58), 7.4, SHEET);
      s.limb(v(0, 17.4, 24.4), v(0, 17, 30.6), 6, SHEET);
      s.box(-2, 20, 25, 2, 21.4, 29, SHEET);
      s.box(-3.4, 15.8, 56, 3.4, 21, 59, SHEET);
      for (int i = 0; i < 4; i++) {
         double z = 32 + i * 7.4;
         for (int e = -1; e <= 1; e += 2) {
            s.bar(v(0, 21.6 - i * .4, z), v(e * 5.6, 19.8 - i * .4, z), v(0, 0, 1), 1.9, .8, Sculpt.LEATHER);
            s.bar(v(e * 5.5, 20 - i * .4, z), v(e * 8.8, 9, z), v(0, 0, 1), 1.9, .7, Sculpt.LEATHER);
         }
         s.box(-1.2, 21.4 - i * .4, z - 1.4, 1.2, 22.8 - i * .4, z + 1.4, Sculpt.OLDBRASS);
      }
      // its lamp, on the rail that goes first
      s.limb(v(6, 14, 57), v(6, 30, 58), 1, Sculpt.OLDBRASS);
      s.limb(v(6, 30, 58), v(6, 29, 63), 1, Sculpt.OLDBRASS);
      s.bone("bedlamp", "bed", v(6, 29, 63));
      s.disc(v(6, 28, 63), v(0, 1, 0), 3.2, 1.2, 6, Sculpt.BRASS);
      s.disc(v(6, 25.4, 63), v(0, 1, 0), 2.4, 4.4, 5, Sculpt.LAMP);
      s.disc(v(6, 22.8, 63), v(0, 1, 0), 2.8, 1, 6, Sculpt.BRASS);
      // the iron end he tears off, a grid of bars, held by the right hand
      s.bone("iron", "handR", v(13.4, 9, 15));
      ironEnd(s, 13.4, 9, 15);
      // and the rest of it, lifted over his head once
      s.bone("load", "body", v(0, 52, 6));
      s.box(-9, 60, -12, 9, 62, 22, Sculpt.IRON);
      s.box(-8, 62, -11, 8, 65.4, 20, Sculpt.LINEN);
      for (int i = 0; i < 4; i++) {
         double x = (i & 1) * 17 - 8.5, z = (i >> 1) * 32 - 11;
         s.limb(v(x, 62, z), v(x + (i & 1), 74 - i, z), 1.7, Sculpt.IRON);
      }
      s.bar(v(8.4, 63, 4), v(10, 52, 6), v(0, 0, 1), 12, .8, SHEET);
      // the mattress he rolls up and throws, when no patient is at hand
      s.bone("roll", "body", v(0, 66, 4));
      rolled(s, 66, 4);
   }

   /** A mattress rolled up tight and buckled, its middle here, lying across. */
   private static void rolled(SculptProps s, double y, double z) {
      s.limb(v(-14, y, z), v(14, y, z), 11, Sculpt.LINEN);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8, c = Math.cos(a) * 6.2, q = Math.sin(a) * 6.2;
         s.bar(v(-14.6 + (i & 1), y + c, z + q), v(14.6 - (i & 1), y + c, z + q), v(0, -q, c), 5.2, 1.4, (i & 1) == 0 ? Sculpt.LINEN : SHEET);
      }
      for (int e = -1; e <= 1; e += 2) {
         // the turns of the roll, seen from its end
         s.ring(v(e * 14.8, y, z), v(1, 0, 0), 4.6, 1, 1.2, 10, Sculpt.BANDAGE, 0);
         s.ring(v(e * 15, y, z), v(1, 0, 0), 2.2, .9, 1.2, 8, SHEET, 0);
         s.ring(v(e * 8, y, z), v(1, 0, 0), 7.4, .9, 2.2, 12, Sculpt.LEATHER, 0);
         s.box(e * 8 - 1.5, y - 1.6, z + 7, e * 8 + 1.5, y + 1.6, z + 8.6, Sculpt.OLDBRASS);
         s.bar(v(e * 8, y - 1, z + 7.8), v(e * 9.4, y - 9, z + 9), v(1, 0, 0), 1.8, .6, Sculpt.LEATHER);
      }
      s.ring(v(0, y, z), v(1, 0, 0), 7.3, .9, 2, 12, Sculpt.LEATHER, 0);
      s.bar(v(-4, y - 5, z - 5), v(-7, y - 14, z - 7), v(1, 0, 0), 9, .8, SHEET);
   }

   private static void tagOnBelt(SculptProps s) {
      s.bone("hips", "root", null);
      tag(s, 6, 24, 5.4);
   }

   private static void ironEnd(SculptProps s, double x, double y, double z) {
      s.limb(v(x, y, z - 11), v(x, y, z + 25), 2, Sculpt.IRON);
      s.limb(v(x, y + 13, z - 8), v(x, y + 13, z + 22), 1.8, Sculpt.IRON);
      s.limb(v(x, y - 1, z - 10), v(x, y + 13.4, z - 8), 1.9, Sculpt.IRON);
      s.limb(v(x, y - 1, z + 24), v(x, y + 13.4, z + 22), 1.9, Sculpt.IRON);
      for (int i = 0; i < 5; i++) {
         s.limb(v(x, y, z - 5 + i * 6), v(x + (i == 3 ? 1.6 : 0), y + 13, z - 4.4 + i * 5.6), 1, i == 3 ? Sculpt.STEEL : Sculpt.IRON);
      }
      s.disc(v(x, y + 14.6, z - 8), v(0, 1, 0), 1.6, 2, 4, Sculpt.OLDBRASS);
      s.disc(v(x, y + 14.6, z + 22), v(0, 1, 0), 1.6, 2, 4, Sculpt.OLDBRASS);
      s.bar(v(x, y + 6, z + 17), v(x + 3, y - 6, z + 19), v(0, 0, 1), 3, .6, SHEET);
   }

   // ---------------------------------------------------------------- the Night Sister

   private static void sister(SculptProps s) {
      s.bone("body", "root", v(0, 26, 0));
      // a dress like a hand bell, and nothing under its hem
      s.bone("dress", "body", v(0, 26, 0));
      double[] r = {3.9, 5.4, 7.2, 10.6}, y = {27, 20, 12, 5};
      for (int k = 0; k < 3; k++) {
         for (int i = 0; i < 18; i++) {
            double a = Math.PI * 2 * (i + (k & 1) * .5) / 18, out = (i & 1) * .5;
            s.bar(round(a, r[k] + out * .6, y[k] + .5, 1), round(a, r[k + 1] + out, y[k + 1] - (k == 2 ? .6 * Sculpt.hash(i, 1, 9) : .3), 1), v(-Math.sin(a), 0, Math.cos(a)), r[k + 1] * .38, .9 + out * .4, GREY);
         }
      }
      s.ring(v(0, 5.4, 0), v(0, 1, 0), 10.9, 1, 1.5, 24, Sculpt.COAT, 0);
      s.disc(v(0, 8, 0), v(0, 1, 0), 9, 1, 8, HOLLOW);
      // apron, belt, bodice
      s.bar(v(0, 26.8, 5), v(0, 19, 7.3), v(1, 0, 0), 6, .9, Sculpt.LINEN);
      s.bar(v(0, 19.4, 7.1), v(0, 6.6, 12), v(1, 0, 0), 8.4, .8, Sculpt.LINEN);
      s.bone("body", "root", null);
      s.limb(v(0, 25, 0), v(0, 34, 0), 6.6, GREY);
      s.bar(v(0, 29, 0), v(0, 36.6, 0), v(1, 0, 0), 9.4, 6, GREY);
      s.bar(v(0, 27, 3.5), v(0, 35.4, 3.5), v(1, 0, 0), 5.4, .8, Sculpt.LINEN);
      s.ring(v(0, 26.6, 0), v(0, 1, 0), 4.4, 1, 2, 12, Sculpt.LINEN, 0);
      s.disc(v(0, 36.8, 0), v(0, 1, 0), 3.6, 1.6, 6, Sculpt.LINEN);
      s.disc(v(0, 36, 4.2), v(0, 0, 1), 1.1, .8, 4, Sculpt.OLDBRASS);
      s.limb(v(0, 36, 0), v(0, 41, .4), 2, HOLLOW);
      s.bone("keys", "body", v(4, 26, 2.6));
      s.ring(v(4.6, 23.8, 3.4), v(.5, 0, 1), 2.2, .5, .6, 10, Sculpt.IRON, 0);
      for (int i = 0; i < 5; i++) {
         double x = 3 + i * .8;
         s.limb(v(x, 22.4, 3.4 + (i & 1) * .5), v(x + (i - 2) * .4, 17.4 - (i & 1), 4 + (i & 1) * .5), .5, i == 2 ? Sculpt.GOLD : Sculpt.IRON);
         s.box(x + (i - 2) * .4, 17.4 - (i & 1), 3.7 + (i & 1) * .5, x + (i - 2) * .4 + 1.1, 18.6 - (i & 1), 4.2 + (i & 1) * .5, i == 2 ? Sculpt.GOLD : Sculpt.IRON);
      }
      // a folding screen for a headdress, and in it nobody
      s.bone("head", "body", v(0, 38, 0));
      s.box(-2.6, 38.6, -2.4, 2.6, 46.4, 2.2, HOLLOW);
      s.box(-2, 46, -2, 2, 47.6, 1.6, HOLLOW);
      s.bone("panel", "head", v(0, 36, -3.6));
      panel(s, 0, -3.6, 0, 1, 0);
      for (int e = -1; e <= 1; e += 2) {
         double a = Math.toRadians(58);
         String name = e < 0 ? "wingL" : "wingR";
         s.bone(name, "head", v(e * 5.6, 36, -3.6));
         panel(s, e * (5.6 + 4.8 * Math.cos(a)), -3.6 + 4.8 * Math.sin(a), e, Math.cos(a), Math.sin(a) * e);
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 5, 34.8, 0), el = v(e * 8.6, 26.4, -1), wr = v(e * 7.2, 22, 8);
         s.bone("arm" + side, "body", sh);
         s.disc(v(e * 5.2, 34.8, 0), v(1, 0, 0), 2.7, 2.6, 5, GREY);
         s.limb(sh, el, 3, GREY);
         s.bone("fore" + side, "arm" + side, el);
         s.limb(el, Sculpt.mix(el, wr, .74), 3.4, GREY);
         s.limb(Sculpt.mix(el, wr, .68), Sculpt.mix(el, wr, .84), 4, Sculpt.LINEN);
         s.box(e * 8 - .5, 23.6, 5.4, e * 8 + .5, 24.5, 6.4, Sculpt.OLDBRASS);
         s.limb(Sculpt.mix(el, wr, .8), wr, 1.5, Sculpt.SKIN);
         for (int i = 0; i < 4; i++) {
            double x = wr[0] + (i - 1.5) * .65;
            double[] k = v(x, wr[1] - .4, wr[2] + 2.2);
            if (e < 0 && i == 2) {
               // the finger she raises
               s.limb(v(x, wr[1], wr[2] + .4), v(x, wr[1] + 1.4, wr[2] + 4.6), .7, Sculpt.SKIN);
               continue;
            }
            s.limb(wr, k, .7, Sculpt.SKIN);
            s.limb(k, v(x, wr[1] - 2.2, wr[2] + 2), .55, Sculpt.SKIN);
         }
      }
      // the ward's last lamp: the great ones made small
      smallLamp(s, "lamp", "foreR", "light");
      // and once more where it is left standing when she falls
      smallLamp(s, "left", "root", "leftlight");
      s.bone("body", "root", null);
      tag(s, -4, 25.8, 3.6);
   }

   private static void smallLamp(SculptProps s, String name, String parent, String light) {
      s.bone(name, parent, v(7.2, 20.6, 9.6));
      s.ring(v(7.2, 19, 9.6), v(0, 0, 1), 2.2, .6, .7, 10, Sculpt.BRASS, 0);
      s.disc(v(7.2, 16.2, 9.6), v(0, 1, 0), 1.2, 1.4, 4, Sculpt.BRASS);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(7.2 + c * 1.1, 16, 9.6 + q * 1.1), v(7.2 + c * 5, 12.6, 9.6 + q * 5), v(-q, 0, c), 3.2, .6, (i & 1) == 0 ? Sculpt.BRASS : Floor02Ward.ENAMEL);
      }
      s.ring(v(7.2, 12.5, 9.6), v(0, 1, 0), 5.1, .7, .8, 14, Sculpt.BRASS, 0);
      s.bone(light, name, v(7.2, 11, 9.6));
      s.disc(v(7.2, 12, 9.6), v(0, 1, 0), 2.2, 2, 5, Sculpt.LAMP);
      s.disc(v(7.2, 10.2, 9.6), v(0, 1, 0), 2.8, 2, 6, Sculpt.LAMP);
      s.disc(v(7.2, 8.6, 9.6), v(0, 1, 0), 1.8, 1.4, 5, Sculpt.LAMP);
   }

   /** One leaf of the screen, 11 wide and 17 high: linen in pleats on a brass frame. {@code c}, {@code q} its direction. */
   private static void panel(SculptProps s, double x, double z, int e, double c, double q) {
      double half = e == 0 ? 5.4 : 4.7, dx = e == 0 ? 1 : c * e, dz = e == 0 ? 0 : Math.abs(q), top = e == 0 ? 54 : 52;
      double[] a = v(x - dx * half, 0, z - dz * half), b = v(x + dx * half, 0, z + dz * half), n = v(-dz, 0, dx);
      s.limb(v(a[0], 35, a[2]), v(a[0], top, a[2]), 1, Sculpt.BRASS);
      s.limb(v(b[0], 35, b[2]), v(b[0], top - (e == 0 ? 0 : 1.6), b[2]), 1, Sculpt.BRASS);
      s.limb(v(a[0], top, a[2]), v(b[0], top - (e == 0 ? 0 : 1.6), b[2]), 1.1, Sculpt.BRASS);
      s.limb(v(a[0], 36, a[2]), v(b[0], 36, b[2]), .9, Sculpt.OLDBRASS);
      for (int i = 0; i < 5; i++) {
         double t = (i + .5) / 5, off = (i & 1) * .5 - .25;
         double px = a[0] + (b[0] - a[0]) * t + n[0] * off, pz = a[2] + (b[2] - a[2]) * t + n[2] * off;
         s.bar(v(px, 36.4, pz), v(px, top - .8 - (e == 0 ? 0 : 1.4 * t), pz), v(dx, 0, dz), half * .43, .5 + (i & 1) * .2, SCREEN);
      }
      s.disc(v(a[0], top + .9, a[2]), v(0, 1, 0), .9, 1.2, 4, Sculpt.GOLD);
      if (e != 0) {
         s.disc(v(b[0], top - .7, b[2]), v(0, 1, 0), .9, 1.2, 4, Sculpt.GOLD);
      }
   }

   // ---------------------------------------------------------------- the curtains

   /** A cubicle's front, its middle at the origin. A hand can grow on it. */
   private static void front(SculptProps s) {
      Floor02Ward.front(s, "c", "root", false, 5);
      s.at(0, 0, 0, 0, 1);
      s.bone("hand", "root", v(0, 6, 3.1));
      double z = 3.1;
      s.bar(v(0, 6, z), v(1, 19, z), v(1, 0, 0), 7, .4, Floor02Ward.SHADE);
      s.bar(v(.6, 17, z), v(1.4, 27, z), v(1, 0, 0), 12.6, .5, Floor02Ward.SHADE);
      s.bone("fingers", "hand", v(1, 26, z));
      for (int i = 0; i < 4; i++) {
         double x = -4 + i * 3.6, up = 38 - Math.abs(i - 1.4) * 2;
         s.bar(v(x, 25, z), v(x + (i - 1.5) * 1.6, 33, z), v(1, 0, 0), 2.6, .56 + i * .03, Floor02Ward.SHADE);
         s.bar(v(x + (i - 1.5) * 1.6, 32.4, z), v(x + (i - 1.5) * 2.3, up + 4, z), v(1, 0, 0), 1.9, .5 + i * .03, Floor02Ward.SHADE);
      }
      s.bar(v(6.4, 20, z), v(12.4, 26, z), v(0, 0, 1), .62, 2.7, Floor02Ward.SHADE);
      s.bar(v(12, 25.4, z), v(14, 31, z), v(1, 0, 0), 2, .6, Floor02Ward.SHADE);
      // what lies on the floor when it has been brought down
      s.bone("fallen", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double x = -28 + i * 7, a = Sculpt.hash(i, 1, 12), b = Sculpt.hash(i, 2, 12);
         s.bar(v(x - 5, .7 + (i % 3) * .5, -6 + a * 8), v(x + 6, 1.1 + (i % 3) * .6, 3 + b * 9), v(0, 0, 1), 8 + a * 4, 1.1, Sculpt.LINEN);
         s.bar(v(x - 3, 2 + (i & 1), 1 + b * 6), v(x + 3 + a * 3, 2.4, 7 * a), v(0, 0, 1), 3.6, 1.7, i % 4 == 1 ? Sculpt.BANDAGE : Sculpt.LINEN);
      }
   }

   /** Her shadow, flat, {@code k} times as large as she is. */
   private static void woman(SculptProps s, double x, double y, double z, double k) {
      double[] r = {3.8, 5.4, 7.4, 10.8}, h = {27, 20, 12, 5};
      for (int i = 0; i < 3; i++) {
         for (int e = -1; e <= 1; e += 2) {
            s.bar(v(x + e * r[i] * .45 * k, y + (h[i] + .4) * k, z), v(x + e * r[i + 1] * .52 * k, y + h[i + 1] * k, z), v(1, 0, 0), r[i + 1] * 1.05 * k, .4 + i * .04 + e * .02, Floor02Ward.SHADE);
         }
      }
      s.bar(v(x, y + 24 * k, z), v(x, y + 36.4 * k, z), v(1, 0, 0), 9 * k, .52, Floor02Ward.SHADE);
      s.bar(v(x, y + 35 * k, z), v(x, y + 40 * k, z), v(1, 0, 0), 2.6 * k, .46, Floor02Ward.SHADE);
      s.bar(v(x, y + 38 * k, z), v(x, y + 54 * k, z), v(1, 0, 0), 11 * k, .58, Floor02Ward.SHADE);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(x + e * 7.6 * k, y + 36.4 * k, z), v(x + e * 7.9 * k, y + 52 * k, z), v(1, 0, 0), 5 * k, .5 + e * .02, Floor02Ward.SHADE);
         s.bar(v(x + e * 4.6 * k, y + 35 * k, z), v(x + e * 8.6 * k, y + 26 * k, z), v(0, 0, 1), .5 + e * .03, 3.2 * k, Floor02Ward.SHADE);
      }
      s.bar(v(x + 8.4 * k, y + 26.4 * k, z), v(x + 14.6 * k, y + 23 * k, z), v(0, 0, 1), .56, 2.4 * k, Floor02Ward.SHADE);
      s.bar(v(x + 14.6 * k, y + 23 * k, z), v(x + 14.6 * k, y + 17 * k, z), v(1, 0, 0), .8 * k, .5, Floor02Ward.SHADE);
      s.bar(v(x + 14.6 * k, y + 17.4 * k, z), v(x + 14.6 * k, y + 12.6 * k, z), v(1, 0, 0), 7 * k, .5, Floor02Ward.SHADE);
      s.bar(v(x + 14.6 * k, y + 13 * k, z), v(x + 14.6 * k, y + 9.4 * k, z), v(1, 0, 0), 4.4 * k, .9, Floor02Ward.GAZE);
   }

   /** 26 wide and 9 high, in 28 folds that run on a rail: {@code g0} to {@code g27}, west to east, as when shut. */
   private static void great(SculptProps s) {
      s.bone("rail", "root", v(0, 146, 0));
      s.limb(v(-210, 147, 0), v(210, 147, 0), 2.6, Sculpt.BRASS);
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(e * 205, 147, 0), v(1, 0, 0), 3.4, 5, 6, Sculpt.OLDBRASS);
      }
      for (int i = -2; i <= 2; i++) {
         s.limb(v(i * 48, 147, 0), v(i * 48, 268 - Math.abs(i) * 24, 0), 1.2, Sculpt.OLDBRASS);
         s.disc(v(i * 48, 149, 0), v(0, 1, 0), 2.4, 3, 5, Sculpt.OLDBRASS);
      }
      for (int i = 0; i < 28; i++) {
         double x = -202.5 + i * 15, out = (i & 1) * 5 - 2.5;
         s.bone("g" + i, "root", v(x, 145, 0));
         s.bar(v(x, 145, out * .5), v(x + 2 * (Sculpt.hash(i, 1, 20) - .5), 74, out), v(1, 0, 0), 17, 1.8 + (i & 1) * .5, Floor02Ward.LIT);
         s.bar(v(x + 2 * (Sculpt.hash(i, 1, 20) - .5), 74.4, out), v(x + 3 * (Sculpt.hash(i, 2, 20) - .5), 5.4 + 2 * Sculpt.hash(i, 3, 20), out * 1.2), v(1, 0, 0), 17.6, 1.9 + (i & 1) * .5, Floor02Ward.LIT);
         s.box(x - 8.2, 4.8, out * 1.2 - 1.5, x + 8.2, 9.4, out * 1.2 + 1.5, Floor02Ward.HEM);
         s.ring(v(x, 147, 0), v(1, 0, 0), 2.6, .7, .8, 6, Sculpt.OLDBRASS, 0);
      }
      s.bone("sis", "root", v(0, 0, 8));
      woman(s, 0, -2, 8, 2.62);
   }

   // ---------------------------------------------------------------- the night board

   /** Where the larger numbers hang on it: column and row of twenty by twelve. The first is the king's. */
   private static int[] place(int i) {
      return new int[][] {{9, 10}, {1, 8}, {4, 6}, {7, 8}, {12, 7}, {15, 9}, {17, 6}, {2, 3}, {5, 1}, {8, 4}, {11, 2}, {14, 4}, {17, 1}, {1, 0}, {10, 6}, {14, 0}}[i];
   }

   /** 20 wide and 14 high, its foot at the origin. {@code n0} to {@code n14}: those who hold the floor; {@code n15} number 1; {@code small}: all the rest. */
   private static void board(SculptProps s) {
      s.box(-160, 0, -4, 160, 224, 0, Sculpt.OAK);
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 164 - 5, -4, -5, e * 164 + 5, 230, 5, Sculpt.OAK);
         s.box(e * 157 - 1.4, 2, -1, e * 157 + 1.4, 222, 3.4, Sculpt.GOLD);
         s.disc(v(e * 164, 234, 0), v(0, 1, 0), 6, 5, 7, Sculpt.OLDBRASS);
         s.disc(v(e * 164, 239, 0), v(0, 1, 0), 3.4, 6, 6, Sculpt.BRASS);
      }
      s.box(-170, 222, -5, 170, 231, 5.4, Sculpt.OAK);
      s.box(-172, 231, -5.4, 172, 234, 7, Sculpt.OLDBRASS);
      s.box(-170, -6, -5, 170, 2, 7, Sculpt.OAK);
      s.box(-158, 2, -1, 158, 4.4, 3.4, Sculpt.GOLD);
      s.box(-158, 219.6, -1, 158, 222, 3.4, Sculpt.GOLD);
      // a clock's works over it, stopped, and a crown nobody wears
      s.bar(v(-60, 234, 0), v(0, 250, 0), v(0, 0, 1), 8, 5, Sculpt.OAK);
      s.bar(v(60, 234, 0), v(0, 250, 0), v(0, 0, 1), 8.4, 5.2, Sculpt.OAK);
      s.disc(v(0, 240, 4), v(0, 0, 1), 9, 2, 10, Sculpt.BONE);
      s.ring(v(0, 240, 4.6), v(0, 0, 1), 9.6, 1.6, 2, 20, Sculpt.GOLD, 0);
      s.limb(v(0, 240, 5.6), v(5, 239.6, 5.6), 1, Floor02Ward.INK);
      s.limb(v(0, 240, 6), v(6.6, 244, 6), .8, Floor02Ward.INK);
      boolean[] taken = new boolean[240];
      for (int i = 0; i < 16; i++) {
         int[] at = place(i);
         for (int k = 0; k < 4; k++) {
            taken[(at[1] + (k >> 1)) * 20 + at[0] + (k & 1)] = true;
         }
      }
      for (int i = 0; i < 240; i++) {
         if (taken[i]) {
            continue;
         }
         double x = -146.5 + i % 20 * 15.4, y = 14 + i / 20 * 17.8;
         s.bone("root", "", null);
         s.box(x - 6.6, y - 7.4, 0, x + 6.6, y + 7.4, 1.1, PLATE);
         s.box(x - 6.9, y + 6.4, .4, x + 6.9, y + 7.8, 2, Sculpt.OLDBRASS);
         s.bone("small", "root", v(0, 0, 0));
         // too small to read: strokes, like a number seen from far off
         for (int d = 0; d < 3; d++) {
            double cx = x - 3.6 + d * 3.6, up = 2 + 1.6 * Sculpt.hash(i, d, 30);
            if (Sculpt.hash(i, d, 31) < .6) {
               s.box(cx + .7, y - 3, 1.1, cx + 1.4, y + 3, 1.6, NUMBER);
            } else {
               s.box(cx - 1.2, y + up - .4, 1.1, cx + 1.2, y + up + .4, 1.6, NUMBER);
               s.box(cx - 1.2, y - up - .4, 1.1, cx + 1.2, y - up + .4, 1.7, NUMBER);
            }
         }
      }
      for (int i = 0; i < 16; i++) {
         int[] at = place(i);
         double x = -146.5 + (at[0] + .5) * 15.4, y = 14 + (at[1] + .5) * 17.8;
         int n = i == 0 ? 15 : i - 1;
         s.bone("root", "", null);
         s.box(x - 14.4, y - 16.6, 0, x + 14.4, y + 16.6, 1.6, PLATE);
         for (int e = -1; e <= 1; e += 2) {
            s.box(x + e * 14.4 - .8, y - 16.6, .6, x + e * 14.4 + .8, y + 16.6, 3, Sculpt.BRASS);
            s.box(x - 15, y + e * 16.4 - .8, .8, x + 15, y + e * 16.4 + .8, 3.2, Sculpt.BRASS);
         }
         s.bone("n" + n, "root", v(x, y, 1.6));
         Floor02Ward.digits(s, i == 0 ? 1 : TAGS[n], x, y, 1.6, i == 0 ? 15 : 12, i == 0 ? KING : NUMBER);
         // the shutter that falls over it: rolled up under the frame till then
         s.bone("s" + n, "root", v(x, y + 15.4, 2));
         for (int k = 0; k < 5; k++) {
            s.box(x - 13.4, y + 9.4 - k * 6, 1.9 + (k & 1) * .5, x + 13.4, y + 15.4 - k * 6 + .3, 2.7 + (k & 1) * .5, Sculpt.OAK);
         }
      }
      s.bone("root", "", null);
   }

   // ---------------------------------------------------------------- warnings: flat, shining by themselves, a finger over the floor

   private static void colour(SculptProps s, int c, String bone) {
      s.bone(COLOURS[c], "root", v(0, 0, 0));
      s.bone(COLOURS[c] + bone, COLOURS[c], v(0, 0, 0));
   }

   /** Half a ring before whoever strikes, 1 block across from its middle; the bone {@code f} fills it. */
   private static void arc(SculptProps s) {
      for (int c = 0; c < 3; c++) {
         colour(s, c, "e");
         for (int i = 0; i < 18; i++) {
            double a = Math.PI * i / 18, b = Math.PI * (i + 1) / 18;
            s.bar(v(Math.cos(a) * 16, .7, Math.sin(a) * 16), v(Math.cos(b) * 16, .7, Math.sin(b) * 16), v(0, 1, 0), .16, .36, LINES[c]);
         }
         for (int i = 0; i < 9; i++) {
            double a = Math.PI * (i + .5) / 9;
            s.bar(v(Math.cos(a) * 13.4, .7, Math.sin(a) * 13.4), v(Math.cos(a) * 15.4, .7, Math.sin(a) * 15.4), v(0, 1, 0), .16, .2, LINES[c]);
         }
         colour(s, c, "f");
         for (int i = 0; i < 18; i++) {
            double a = Math.PI * i / 18, b = Math.PI * (i + 1) / 18;
            s.bar(v(Math.cos(a) * 15, .5, Math.sin(a) * 15), v(Math.cos(b) * 15, .5, Math.sin(b) * 15), v(0, 1, 0), .12, .26, LINES[c]);
         }
      }
   }

   /** A straight blow: 1 block long from the origin, a sixth as wide, with a point. */
   private static void line(SculptProps s) {
      for (int c = 0; c < 3; c++) {
         colour(s, c, "e");
         for (int e = -1; e <= 1; e += 2) {
            s.box(e * 1.3 - .1, .6, 1.4, e * 1.3 + .1, .74, 14.4, LINES[c]);
            s.bar(v(e * 1.3, .68, 14.3), v(0, .68, 16), v(0, 1, 0), .13, .22, LINES[c]);
         }
         colour(s, c, "f");
         s.box(-.5, .5, 1.4, .5, .6, 14.6, LINES[c]);
      }
   }

   /** What will land in a round, 1 block from its middle to its edge. */
   private static void round(SculptProps s) {
      for (int c = 0; c < 3; c++) {
         colour(s, c, "e");
         s.ring(v(0, .7, 0), v(0, 1, 0), 16, .5, .16, 28, LINES[c], 0);
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            s.limb(v(Math.cos(a) * 12.6, .7, Math.sin(a) * 12.6), v(Math.cos(a) * 15.4, .7, Math.sin(a) * 15.4), .28, LINES[c]);
         }
         colour(s, c, "f");
         s.ring(v(0, .5, 0), v(0, 1, 0), 15, .4, .12, 24, LINES[c], 0);
      }
   }

   /** The bed's way: 3 wide and 24 long, its arrows running. */
   private static void lane(SculptProps s) {
      s.bone("e", "root", v(0, 0, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 24 - .7, .7, 16, e * 24 + .7, 1.2, 384, ORANGELINE);
      }
      s.box(-24, .7, 383, 24, 1.1, 385, ORANGELINE);
      for (int i = 0; i < 8; i++) {
         s.bone("v" + i, "root", v(0, 0, 40 + i * 46));
         for (int e = -1; e <= 1; e += 2) {
            s.bar(v(e * 15, .8, 30 + i * 46), v(0, .8, 44 + i * 46), v(0, 1, 0), .5, 3, ORANGELINE);
         }
      }
   }

   /** Before a cloth with a hand on it: 4 wide, from the cloth 3 out into the aisle. */
   private static void hatch(SculptProps s) {
      s.bone("e", "root", v(0, 0, 0));
      s.box(-32, .7, 47, 32, 1.1, 48.4, ORANGELINE);
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 32 - .7, .7, 1, e * 32 + .7, 1.1, 48, ORANGELINE);
      }
      for (int i = 0; i < 7; i++) {
         s.bone("h" + i, "root", v(-28 + i * 9.4, 0, 4));
         s.bar(v(-29 + i * 9, .7, 5), v(-25 + i * 9, .7, 44), v(0, 1, 0), .4, 1.7, ORANGELINE);
      }
   }

   /** A white wave, 1 block from its middle; 0.4 high whatever its size, since its art undoes that. */
   private static void hush(SculptProps s) {
      s.bone("wave", "root", v(0, 0, 0));
      for (int i = 0; i < 40; i++) {
         double a = Math.PI * 2 * i / 40, b = Math.PI * 2 * (i + 1.05) / 40, h = 3.4 + (i & 1) * 2.4;
         double[] side = v(0, 1, 0);
         s.bar(v(Math.cos(a) * 16, h / 2, Math.sin(a) * 16), v(Math.cos(b) * 16, h / 2, Math.sin(b) * 16), side, h, .22, WHITELINE);
         s.bar(v(Math.cos(a) * 15.2, .9, Math.sin(a) * 15.2), v(Math.cos(b) * 15.2, .9, Math.sin(b) * 15.2), side, 1, .3, WHITELINE);
      }
   }

   /** A snuffer coming down: only its shadow's edge is seen before, then the cone itself. */
   private static void cone(SculptProps s) {
      s.bone("cone", "root", v(0, 0, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 16.6, .4, q * 16.6), v(c * 8.4, 20, q * 8.4), v(-q, 0, c), 7, 1.2, (i & 1) == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
         s.bar(v(c * 8.6, 19.6, q * 8.6), v(c * 1.6, 38, q * 1.6), v(-q, 0, c), 3.6, 1.1, (i & 1) == 0 ? Sculpt.OLDBRASS : Sculpt.BRASS);
      }
      s.ring(v(0, 1, 0), v(0, 1, 0), 17.2, 1.6, 2, 24, Sculpt.BRASS, 0);
      s.ring(v(0, 19.8, 0), v(0, 1, 0), 9, 1.4, 1.6, 16, Sculpt.BRASS, 0);
      s.disc(v(0, 39, 0), v(0, 1, 0), 2.6, 3, 6, Sculpt.BRASS);
      s.limb(v(0, 40, 0), v(0, 250, 0), 1.6, Sculpt.OLDBRASS);
   }

   /** What is left of the bed where it broke. */
   private static void wreck(SculptProps s) {
      s.bone("wreck", "root", v(0, 0, 0));
      s.bar(v(-10, 2, -14), v(9, 5, 12), v(0, 1, 0), 2, 1.8, Sculpt.IRON);
      s.bar(v(9, 1.4, -15), v(-6, 7, 15), v(0, 1, 0), 2, 1.7, Sculpt.IRON);
      s.bar(v(-12, 3, 2), v(6, 4.6, 5), v(0, 0, 1), 18, 3, Sculpt.LINEN);
      s.bar(v(-4, 6, -6), v(13, 1.6, -3), v(0, 0, 1), 11, 1, SHEET);
      for (int i = 0; i < 6; i++) {
         double a = i * 1.1, r = 14 + 7 * Sculpt.hash(i, 1, 40);
         s.limb(v(Math.cos(a) * r, .8, Math.sin(a) * r), v(Math.cos(a) * r + 9 * (Sculpt.hash(i, 2, 40) - .5), 1.6, Math.sin(a) * r + 9 * (Sculpt.hash(i, 3, 40) - .5)), 1.3, Sculpt.IRON);
         s.bar(v(Math.cos(a) * r * .8, .5, Math.sin(a) * r * .7), v(Math.cos(a) * r * 1.2, .8, Math.sin(a) * r), v(0, 0, 1), 2, .5, Sculpt.LEATHER);
      }
      s.disc(v(12, 1.8, 14), v(.3, 0, 1), 2.6, 1.2, 5, Sculpt.IRON);
      s.disc(v(-15, 1, -12), v(0, 1, .2), 2.6, 1.2, 5, Sculpt.IRON);
      // it was empty all along: the straps still hold the sheet to a man's shape
      s.limb(v(-3, 7.4, 2), v(4, 7.8, 9), 5, SHEET);
      s.disc(v(-5, 7.8, 0), v(0, 1, 0), 3, 3, 5, SHEET);
   }

   /** The pole's way at the height of an ankle: a low white wall in half a ring, 1 block from its middle, and the bar that goes round in it. Its art undoes its size for the height. */
   private static void low(SculptProps s) {
      s.bone("wall", "root", v(0, 0, 0));
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * i / 20, b = Math.PI * (i + 1) / 20, h = 3.6 + (i & 1) * 1.6;
         s.bar(v(Math.cos(a) * 16, h / 2, Math.sin(a) * 16), v(Math.cos(b) * 16, h / 2, Math.sin(b) * 16), v(0, 1, 0), h, .14, WHITELINE);
         if (i % 2 == 0) {
            s.bar(v(Math.cos(a) * 13.6, .7, Math.sin(a) * 13.6), v(Math.cos(a) * 15.4, .7, Math.sin(a) * 15.4), v(0, 1, 0), .5, .2, WHITELINE);
         }
      }
      s.bone("bar", "root", v(0, 0, 0));
      s.bar(v(0, 3.4, 2), v(0, 3.4, 16), v(0, 1, 0), 1.4, .3, WHITELINE);
      for (int i = 0; i < 4; i++) {
         s.bar(v(-.4, 1 + i * 1.3, 5 + i), v(-1.6 - i * .5, 1 + i * 1.3, 15.6), v(0, 1, 0), .5, .12, WHITELINE);
      }
   }

   /** The rolled mattress in the air, then burst open on the floor. */
   private static void bundle(SculptProps s) {
      s.bone("roll", "root", v(0, 8, 0));
      rolled(s, 8, 0);
      s.bone("burst", "root", v(0, 0, 0));
      s.bar(v(-15, 1.6, -9), v(13, 2.6, 7), v(0, 0, 1), 22, 2.6, Sculpt.LINEN);
      s.bar(v(-6, 3.4, -12), v(15, 1.8, -4), v(0, 0, 1), 13, 1.6, SHEET);
      for (int i = 0; i < 9; i++) {
         double a = i * .7, r = 15 + 12 * Sculpt.hash(i, 1, 51);
         s.bar(v(Math.cos(a) * r, .7, Math.sin(a) * r), v(Math.cos(a) * (r + 5), 1 + (i & 1), Math.sin(a) * (r + 4)), v(-Math.sin(a), 0, Math.cos(a)), 3.4, 1, i % 3 == 0 ? Sculpt.BANDAGE : SHEET);
      }
      s.bar(v(-10, 3.6, 5), v(9, 4.4, 9), v(0, 0, 1), 2, .7, Sculpt.LEATHER);
      s.box(8, 3.4, 7.6, 11, 5, 10.6, Sculpt.OLDBRASS);
   }

   /** Burning oil: the drop in the air with its tail, then the pool, two blocks from its middle to its edge, and its flames. */
   private static void oil(SculptProps s) {
      s.bone("drop", "root", v(0, 0, 0));
      s.disc(v(0, 0, 0), v(0, 1, 0), 2.6, 3.4, 6, Sculpt.CANDLE);
      s.disc(v(0, 0, 0), v(1, 0, 0), 1.7, 4.4, 5, Sculpt.LAMP);
      for (int i = 0; i < 6; i++) {
         double x = (Sculpt.hash(i, 1, 52) - .5) * 6, y = (Sculpt.hash(i, 2, 52) - .5) * 5, z = -3 - i * 2.4, r = 1.6 - i * .2;
         s.box(x - r, y - r, z - r, x + r, y + r, z + r, i % 2 == 0 ? Sculpt.CANDLE : Sculpt.AMBER);
      }
      s.bone("pool", "root", v(0, 0, 0));
      Sculpt.Mat oil = Sculpt.mat(Sculpt.METAL, .15, .8, 0x3A2410, 0x31200E, 0x452B12);
      s.disc(v(0, .5, 0), v(0, 1, 0), 25, .5, 12, oil);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, r = 24 + 7 * Sculpt.hash(i, 1, 53), w = 4 + 4 * Sculpt.hash(i, 2, 53);
         s.disc(v(Math.cos(a) * r * .86, .45 + (i & 1) * .12, Math.sin(a) * r * .86), v(0, 1, 0), w, .4, 5, oil);
         s.bar(v(Math.cos(a) * (r - 3), .9, Math.sin(a) * (r - 3)), v(Math.cos(a + .36) * (r - 3), .9, Math.sin(a + .36) * (r - 3)), v(0, 1, 0), .4, 1, Sculpt.CANDLE);
      }
      for (int i = 0; i < 12; i++) {
         double a = i * 2.4, r = 5 + 21 * Math.sqrt((i + .5) / 12), x = Math.cos(a) * r, z = Math.sin(a) * r, h = 6 + 6 * Sculpt.hash(i, 3, 53);
         s.bone("f" + i, "root", v(x, .6, z));
         double[] side = v(Math.cos(a * 1.7), 0, Math.sin(a * 1.7));
         s.bar(v(x, .6, z), v(x + .4, h * .6, z), side, 3.6, 1.2, Sculpt.CANDLE);
         s.bar(v(x + .3, h * .5, z), v(x - .5, h, z + .4), side, 1.9, .9, Sculpt.AMBER);
         s.bar(v(x, .6, z), v(x, h * .4, z), v(-side[2], 0, side[0]), 2.6, 1.3, Sculpt.LAMP);
      }
   }

   /** One of the ward's beds on its wheels, the strap he hauls it by before it. */
   private static void cot(SculptProps s) {
      s.bone("cot", "root", v(0, 0, 0));
      s.bed(0, 0, 0, 180, false);
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 4; i++) {
         s.disc(v((i & 1) * 16.6 - 8.3, 1.7, (i >> 1) * 32 - 16), v(1, 0, 0), 2.2, 1.2, 5, Sculpt.IRON);
      }
      for (int i = 0; i < 3; i++) {
         s.bar(v(-9, 13.4, -8 + i * 8), v(9, 13.6, -8 + i * 8), v(0, 0, 1), 1.9, .7, Sculpt.LEATHER);
         s.box(-1.2, 13.2, -9 + i * 8, 1.2, 14.8, -7 + i * 8, Sculpt.OLDBRASS);
      }
      s.bar(v(-6, 10, 16.4), v(0, 3, 24), v(0, 1, 0), 1.6, .6, Sculpt.LEATHER);
      s.bar(v(6, 10, 16.4), v(0, 3, 24), v(0, 1, 0), 1.6, .6, Sculpt.LEATHER);
   }

   /** Her shadow standing by itself, as large as she is, on a stain in the floor. */
   private static void shade(SculptProps s) {
      s.bone("shade", "root", v(0, 0, 0));
      woman(s, 0, 0, 0, 1);
      s.bone("stain", "root", v(0, 0, 0));
      s.disc(v(0, .5, 0), v(0, 1, 0), 11, .5, 10, HOLLOW);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, r = 11 + 4 * Sculpt.hash(i, 1, 54);
         s.bar(v(Math.cos(a) * 8, .4, Math.sin(a) * 8), v(Math.cos(a) * r, .4, Math.sin(a) * r), v(-Math.sin(a), 0, Math.cos(a)), 4, .5, HOLLOW);
      }
   }

   /** The bed as it comes down on someone. */
   private static void bedfall(SculptProps s) {
      s.bone("bed", "root", v(0, 0, 0));
      s.bed(0, 0, 0, 0, false);
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 3; i++) {
         s.bar(v(-8.6, 9, -9 + i * 8), v(-11, 1.6, -7 + i * 8), v(0, 0, 1), 1.8, .6, Sculpt.LEATHER);
      }
   }
}
