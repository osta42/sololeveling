package com.sololeveling;

/** The descent's bosses as cuboids, cut into bones: from the owner's approved concept sheets (docs/HOLLOW_CROWN.md). */
public class SculptBodies extends Sculpt {
   void surgeon() {
      bone("body", "root", v(0, 27, 0));
      bone("legL", "root", v(-2.7, 24, 0)); box(-4.5, 0, -2, -1, 24, 1.5, COAT); box(-5, 0, -2.5, -.6, 5, 4, LEATHER);
      bone("legR", "root", v(2.7, 24, 0)); box(1, 0, -2, 4.5, 24, 1.5, COAT); box(.6, 0, -2.5, 5, 5, 4, LEATHER);
      bone("skirt", "body", v(0, 28, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14 + .22, low = 3 + 7 * hash(i, 3, 1);
         if (Math.sin(a) > .75) continue; // open in front, for the apron
         double[] t = v(Math.cos(a) * 5, 29, Math.sin(a) * 3.4), b = v(Math.cos(a) * 9.5, low, Math.sin(a) * 7.5);
         bar(t, b, v(-Math.sin(a), 0, Math.cos(a)), 4.4, .9, COAT);
         bar(mix(t, b, .1), v(Math.cos(a) * 8.4, low + 7, Math.sin(a) * 6.6), v(-Math.sin(a), 0, Math.cos(a)), 3.2, 1.6, COAT);
      }
      bone("body", "root", v(0, 27, 0));
      box(-5, 26, -3, 5, 35, 3, COAT); box(-6.2, 34, -3.6, 6.2, 44, 3.6, COAT); box(-8, 42, -3.8, 8, 46, 3.4, COAT);
      box(-9.5, 43, -3, -7, 47.2, 3, LEATHER); box(7, 43, -3, 9.5, 47.2, 3, LEATHER);
      bar(v(0, 42.5, 4), v(0, 27, 4), v(1, 0, 0), 8.4, .9, APRON);
      bar(v(0, 27.5, 4), v(0, 7, 7.6), v(1, 0, 0), 10, .8, APRON);
      bar(v(-3.4, 24, 5.4), v(-4.4, 4.5, 8.2), v(1, 0, 0), 3, .6, APRON);
      bar(v(-6, 45, 4.4), v(4.6, 29, 4.9), v(1, .6, 0), 1.5, .6, LEATHER); bar(v(6, 45, 4.4), v(-4.6, 29, 4.9), v(1, -.6, 0), 1.5, .6, LEATHER);
      disc(v(0, 37, 5.2), v(0, 0, 1), 1.5, .8, 4, BRASS);
      box(-6, 26, -3.8, 6, 28.6, 5.4, LEATHER); box(-1.6, 25.6, 5, 1.6, 29, 6, BRASS);
      for (int i = 0; i < 5; i++) {
         double x = -5.4 + i * .9;
         box(x, 18 + 2 * hash(i, 1, 1), 5.8, x + .5, 26.5, 6.3, STEEL);
      }
      box(3, 22, 5.6, 4.2, 26, 6.8, VIAL); box(4.7, 22.6, 5.2, 5.8, 26, 6.3, GREEN); box(2.8, 25.6, 5.4, 6, 26.6, 7, BRASS);
      bone("head", "body", v(0, 45, 0));
      // collar, hood, brass face
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (.93 + 1.14 * i / 8);
         bar(v(Math.cos(a) * 4, 45, Math.sin(a) * 3.4 + .4), v(Math.cos(a) * 6.2, 53.5, Math.sin(a) * 5.4 + .4), v(-Math.sin(a), 0, Math.cos(a)), 3, .8, COAT);
      }
      box(-2, 44, -2, 2, 48, 2, HOOD); box(-3.6, 47.4, -3.6, 3.6, 56.6, 3.4, HOOD); box(-3, 56.4, -3, 3, 57.6, 2.4, HOOD);
      box(-3.3, 47.8, 3, 3.3, 56, 4.4, BRASS); box(-2.4, 46.6, 3, 2.4, 48.4, 4.2, OLDBRASS); box(-.5, 50, 4.2, .5, 54.6, 5.2, OLDBRASS);
      for (int i = 0; i < 4; i++) box(-2 + i * 1.1, 47.4, 4.3, -1.4 + i * 1.1, 49.4, 4.7, HOOD);
      disc(v(1.7, 52.6, 4.6), v(0, 0, 1), 1.75, 1, 4, OLDBRASS); disc(v(1.7, 52.6, 5), v(0, 0, 1), 1.15, .9, 4, AMBER);
      for (double[] e : new double[][] {{-1.3, 53.6}, {-2.4, 52.4}, {-1.2, 51.6}}) { disc(v(e[0], e[1], 4.5), v(0, 0, 1), .75, .7, 3, OLDBRASS); disc(v(e[0], e[1], 4.8), v(0, 0, 1), .42, .7, 3, AMBER); }
      ring(v(0, 56, 0), v(0, 1, 0), 4.5, .7, 1.2, 8, LEATHER, 0);
      disc(v(-1.2, 58.6, 4.2), v(-.15, -.25, 1), 2.9, .6, 5, STEEL); disc(v(-1.2, 58.6, 4.55), v(-.15, -.25, 1), .7, .5, 3, HOOD);
      // its own arms: long, bandaged, a bone saw's worth of fingers
      for (int s = -1; s <= 1; s += 2) {
         double[] sh = v(s * 8.4, 44, 0), el = v(s * 12.6, 31.5, 1), wr = s < 0 ? v(-12, 21, 9) : v(10, 23.5, 11.5);
         String side = s < 0 ? "L" : "R";
         bone("arm" + side, "body", sh); limb(sh, el, 3.6, COAT); bone("fore" + side, "arm" + side, el); limb(mix(sh, el, .75), mix(el, wr, .25), 4.2, COAT); limb(el, wr, 2.5, BANDAGE); limb(mix(el, wr, .82), mix(el, wr, .95), 3.2, LEATHER);
         double[] d = norm(sub(wr, el)), hand = v(wr[0] + d[0] * 2, wr[1] + d[1] * 2, wr[2] + d[2] * 2);
         limb(wr, hand, 2.6, HOOD);
         for (int i = 0; i < 4; i++) {
            double[] k = v(hand[0] + (i - 1.5) * .85, hand[1] - 2.6, hand[2] + 1.6 - Math.abs(i - 1.5) * .3), e = v(k[0] + (i - 1.5) * .25, k[1] - 2.6, k[2] - (s < 0 ? .4 : 1));
            limb(hand, k, .75, HOOD); limb(k, e, .6, HOOD);
         }
         if (s < 0) { limb(v(-13, 17, 9.8), v(-13.4, 20, 14.6), 1, BRASS); bar(v(-13.4, 20, 14.4), v(-14.6, 27.5, 27), v(0, 1, 0), 1.9, .35, STEEL); }
      }
      bone("body", "root", v(0, 27, 0));
      // the harness and its four arms
      box(-4.4, 31, -7, 4.4, 45.6, -3.4, OLDBRASS); disc(v(0, 41, -7.2), v(0, 0, 1), 3, 1.2, 5, BRASS); disc(v(0, 35, -7.2), v(0, 0, 1), 2.2, 1.4, 5, IRON);
      double[][][] arm = {{v(-3.5, 44, -6), v(-15, 61, -9), v(-25.5, 57, 3)}, {v(3.5, 44, -6), v(14, 63, -9), v(27, 56, 2)}, {v(-3.5, 34, -6), v(-19, 41, -11), v(-28, 30, 2)}, {v(3.5, 34, -6), v(19, 43, -11), v(28, 32, 3)}};
      for (int n = 0; n < 4; n++) {
         double[][] a = arm[n];
         bone("m" + n, "body", a[0]); bone("m" + n + "b", "m" + n, a[1]); bone("m" + n + "c", "m" + n + "b", a[2]);
         bone("m" + n, "body", a[0]); limb(a[0], a[1], 2.1, OLDBRASS); bone("m" + n + "b", "", a[1]); limb(a[1], a[2], 1.7, BRASS);
         double[] o = v(0, 1.9, 0);
         bone("m" + n, "", a[0]); limb(v(a[0][0], a[0][1] - o[1], a[0][2]), v(a[1][0], a[1][1] - o[1] - .4, a[1][2]), .8, STEEL); bone("m" + n + "b", "", a[1]); limb(v(a[1][0], a[1][1] + 1.6, a[1][2]), v(a[2][0], a[2][1] + 1.4, a[2][2]), .7, STEEL);
         for (int j = 0; j < 3; j++) { bone("m" + n + (j == 0 ? "" : j == 1 ? "b" : "c"), "", a[j]); disc(a[j], v(.3, 0, 1), j == 2 ? 1.7 : 2.3, 3, 4, IRON); disc(a[j], v(.3, 0, 1), j == 2 ? .9 : 1.2, 3.8, 3, BRASS); }
         bone("m" + n, "", a[0]);
         for (int j = 1; j < 4; j++) limb(mix(a[0], a[1], j / 4.0 - .03), mix(a[0], a[1], j / 4.0 + .03), 2.8, BRASS);
         tube(a[0], mix(a[0], a[1], .96), 3, .6, TUBE); bone("m" + n + "b", "", a[1]); tube(mix(a[1], a[2], .04), a[2], 2.4, .6, TUBE);
      }
      bone("m0c", "", null);
      // lantern
      limb(v(-25.5, 57, 3), v(-25.5, 52, 5), .7, IRON); box(-28.3, 51, 2.2, -22.7, 52.2, 7.8, BRASS); box(-27.4, 52, 3.1, -23.6, 53.4, 6.9, OLDBRASS);
      box(-27, 45.4, 3.5, -24, 51, 6.5, AMBER); box(-28.3, 44.2, 2.2, -22.7, 45.4, 7.8, BRASS);
      for (int i = 0; i < 4; i++) { double x = i < 2 ? -28 : -23.6, z = i % 2 == 0 ? 2.5 : 6.9; box(x, 45, z, x + .6, 51.4, z + .6, OLDBRASS); }
      double[] l = w(v(-25.5, 48, 5));
      light(l[0], l[1], l[2], 0xffa850, 7 * unit * 16, .25);
      // the saw
      bone("m1c", "", null); limb(v(27, 56, 2), v(29.5, 50, 8), 1.7, IRON); bone("blade", "m1c", v(29.5, 50, 9.6)); disc(v(29.5, 50, 9.6), v(-.25, 0, 1), 7.2, .5, 9, STEEL); disc(v(29.5, 50, 9.8), v(-.25, 0, 1), 2.2, 1.4, 5, BRASS);
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), q = Math.sin(a);
         limb(v(29.5 + c * 6.9, 50 + q * 6.9, 9.6 + c * 1.7), v(29.5 + c * 8.3 - q * .7, 50 + q * 8.3 + c * .7, 9.6 + c * 2), .8, STEEL);
      }
      bone("m2c", "", null);
      // the hook
      double[] last = v(-28, 30, 2);
      double[][] hook = {v(-29.5, 23, 6), v(-30, 17, 8), v(-28.5, 12.5, 10), v(-25, 10.5, 11.5), v(-21.8, 12.6, 12.2), v(-21, 17, 12.4)};
      for (int i = 0; i < hook.length; i++) { limb(last, hook[i], i == 0 ? 1.4 : 1.7 - i * .24, i == 0 ? IRON : STEEL); last = hook[i]; }
      bone("m3c", "", null);
      // the needle
      limb(v(28, 32, 3), v(26.8, 27, 7), 1.6, IRON); limb(v(26.8, 27, 7), v(25.4, 20.5, 11.5), 3, VIAL); limb(v(26.9, 27.4, 6.8), v(26.5, 25.8, 7.9), 3.8, BRASS); limb(v(25.7, 21.6, 10.8), v(25.3, 20, 11.9), 3.8, BRASS);
      limb(v(25.3, 20, 11.9), v(22.9, 9, 19.6), .55, STEEL);
      l = w(v(26, 24, 9));
      light(l[0], l[1], l[2], 0xa050ff, 1.6, .2);
      if (force != null) {
         return; // the hall's statues of him: none of what he only throws or hangs from
      }
      // loose parts, each made at the origin and put in its place while it is used: a chain of links along z
      for (int i = 0; i < 24; i++) {
         bone("k" + i, "root", v(0, 0, 0));
         if (i % 2 == 0) { box(-1.7, -.4, -5, -.9, .4, 5, IRON); box(.9, -.4, -5, 1.7, .4, 5, IRON); box(-1.7, -.45, -5.6, 1.7, .45, -4.6, STEEL); box(-1.7, -.45, 4.6, 1.7, .45, 5.6, STEEL); }
         else { box(-.4, -1.7, -5, .4, -.9, 5, IRON); box(-.4, .9, -5, .4, 1.7, 5, IRON); box(-.45, -1.7, -5.6, .45, 1.7, -4.6, STEEL); box(-.45, -1.7, 4.6, .45, 1.7, 5.6, STEEL); }
      }
      // the hook when it flies
      bone("claw", "root", v(0, 0, 0));
      disc(v(0, 0, 0), v(1, 0, 0), 2, 1.6, 5, OLDBRASS);
      double[][] claw = {v(0, 0, 0), v(0, .6, 7), v(0, .8, 13), v(0, -2, 18), v(0, -7.5, 19.5), v(0, -12, 16.5), v(0, -13.4, 11)};
      for (int i = 1; i < claw.length; i++) limb(claw[i - 1], claw[i], 2.6 - i * .3, i == 1 ? IRON : STEEL);
      limb(claw[6], v(0, -11, 8), .6, STEEL); limb(v(0, -12, 16.5), v(0, -9.4, 13), .7, STEEL); limb(v(0, .7, 5), v(0, .7, 8.5), 3.4, BRASS);
      // the saw's blade when it rolls: a great bone saw, along z, turning about x
      bone("roller", "root", v(0, 0, 0));
      disc(v(0, 0, 0), v(1, 0, 0), 13.4, .8, 12, STEEL); ring(v(0, 0, 0), v(1, 0, 0), 10.6, .8, 1.5, 18, IRON, 0);
      for (int i = 0; i < 5; i++) { double a = Math.PI * 2 * i / 5; limb(v(0, Math.cos(a) * 3, Math.sin(a) * 3), v(0, Math.cos(a) * 10, Math.sin(a) * 10), 1.5, BONE); }
      disc(v(0, 0, 0), v(1, 0, 0), 3.8, 2.4, 6, BRASS); disc(v(0, 0, 0), v(1, 0, 0), 1.7, 3.6, 5, IRON);
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * i / 24, c = Math.cos(a), q = Math.sin(a);
         limb(v(0, c * 12.8, q * 12.8), v(0, c * 15.6 - q * 1.6, q * 15.6 + c * 1.6), 1, STEEL);
      }
      // the rail out of the dome, 44 blocks of it, and the carriage that runs on it
      bone("rail", "root", v(0, 0, 0));
      for (int i = 0; i < 11; i++) { double z = -220 + i * 40; box(-2.4, -1.4, z, 2.4, -.4, z + 40, STEEL); box(-.6, -.4, z, .6, 2.4, z + 40, IRON); box(-1.8, 2.4, z, 1.8, 3.4, z + 40, OLDBRASS); }
      for (int i = 0; i < 4; i++) {
         double z = i < 2 ? -210 + i * 80 : 130 + (i - 2) * 80;
         box(-3, -2, z - 2.4, 3, 5, z + 2.4, BRASS);
         for (int j = 0; j < 10; j++) box(-.8, 5 + j * 62, z - .8, .8, 5 + j * 62 + 62, z + .8, IRON);
      }
      bone("trolley", "root", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) { for (int e = -1; e <= 1; e += 2) { disc(v(s * 3.2, .4, e * 5), v(1, 0, 0), 2.2, 1, 5, BRASS); } box(s * 4.2 - .5, -5, -7.5, s * 4.2 + .5, 1.4, 7.5, OLDBRASS); }
      box(-4.6, -6, -6, 4.6, -4.4, 6, IRON); ring(v(0, -7.4, 0), v(0, 0, 1), 1.8, .8, .9, 6, STEEL, 0);
   }

   void crown(double y, double z, double r, Mat gem) {
      ring(v(0, y, z), v(0, 1, 0), r, .8, 1.8, 8, GOLD, 0);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * (i + .5) / 8, x = Math.cos(a) * r, q = z + Math.sin(a) * r;
         limb(v(x, y, q), v(x * 1.12, y + (i % 2 == 0 ? 4.6 : 3), z + (q - z) * 1.12), .9, GOLD);
         if (i % 2 == 0) shard(v(x * 1.05, y + .5, z + (q - z) * 1.05), v(x * 1.35, y + 6.5, z + (q - z) * 1.35), .9, gem);
      }
   }

   void kingHead(double y, double z, boolean lit) {
      box(-3, y, z - 3, 3, y + 7.6, z + 3, SKIN); box(-2.6, y - 1, z - 1, 2.6, y + 1.2, z + 3.2, SKIN); box(-.5, y + 2.6, z + 3, .5, y + 5, z + 3.8, SKIN);
      for (int s = -1; s <= 1; s += 2) { box(s * 1.5 - .9, y + 4, z + 2.9, s * 1.5 + .9, y + 5.4, z + 3.1, HOOD); box(s * 1.5 - .4, y + 4.4, z + 3, s * 1.5 + .4, y + 5, z + 3.25, lit ? EYE : VIAL); }
      box(-3.4, y + 6.2, z - 3.4, 3.4, y + 8.2, z + 3, HAIR);
      for (int i = 0; i < 9; i++) {
         double x = -3.4 + i * .85;
         bar(v(x, y + 7, z - 3.2), v(x * 1.35, y - 9 - 4 * hash(i, 2, 2), z - 4.4), v(1, 0, 0), 1, .6, HAIR);
      }
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) bar(v(s * 3.3, y + 7, z - 2 + i * 1.6), v(s * (4 + i * .3), y - 7 + i * 2 - 3 * hash(i, s, 3), z - 1 + i * 1.8), v(0, 0, 1), 1.2, .6, HAIR);
      for (int i = 0; i < 5; i++) bar(v(-1.8 + i * .9, y + .6, z + 3), v(-1.6 + i * .8, y - 5 - 3 * hash(i, 4, 4) + Math.abs(i - 2), z + 3.6), v(1, 0, 0), .9, .6, HAIR);
   }

   void bedThrone(boolean king) {
      bone("bed", "root", v(0, 0, 0));
      box(-24, 0, -30, 24, 6, 34, BLACK); box(-20, 6, -28, 20, 11, 24, DTILE);
      box(-15, 11, -26, 15, 22, 14, OAK); box(-14, 22, -25, 14, 25, 13, LINEN); box(-13, 25, -24, 13, 33, -16, LINEN); box(-12, 31, -24, 12, 41, -19, LINEN);
      for (int s = -1; s <= 1; s += 2) {
         box(s * 16 - 1.6, 11, 11, s * 16 + 1.6, 78, 14.2, OAK); box(s * 16 - 1.6, 11, -28, s * 16 + 1.6, 84, -24.8, OAK); box(s * 16 - 2.4, 76, 10.2, s * 16 + 2.4, 79, 15, GOLD);
         box(s * 15 - 2, 24, -22, s * 15 + 2, 31, 6, OAK); box(s * 15 - 2.6, 30, 3, s * 15 + 2.6, 33, 8, GOLD);
         for (int i = 0; i < 6; i++) { double z = 9 - i * 6.4; bar(v(s * 16.5, 77, z), v(s * (18 + (i & 1) * 1.4), 14 + 14 * hash(i, s, 5), z + 1), v(0, 0, 1), 5, .8, ROYAL); }
      }
      box(-18, 77, -29, 18, 80, 15.4, OAK); for (int i = 0; i < 9; i++) bar(v(-16 + i * 4, 78, 15.6), v(-16 + i * 4, 70 - 3 * hash(i, 1, 6), 16), v(1, 0, 0), 4.2, .7, ROYAL);
      box(-15, 25, -29, 15, 66, -26, OAK);
      for (int i = -5; i <= 5; i++) { double a = Math.PI / 2 - i * .27, r = 46 - Math.abs(i) * 3.4 + (i & 1) * 5; shard(v(i * 1.6, 56, -28), v(Math.cos(a) * r, 58 + Math.sin(a) * r, -31), 5 - Math.abs(i) * .35, i % 2 == 0 ? AMETHYST : PALECRY); }
      if (!king) return;
      bone("king", "root", v(0, 27, -14));
      // the king himself: thin, propped up, his lap covered
      bar(v(0, 27, -12), v(0, 27, 11), v(1, 0, 0), 15, 3.5, ROYAL); bar(v(0, 27.5, 11), v(0, 10, 15.6), v(1, 0, 0), 19, 1, ROYAL); bar(v(0, 13, 15.6), v(0, 9.6, 16.4), v(1, 0, 0), 19.4, 1.3, GOLD);
      for (int s = -1; s <= 1; s += 2) limb(v(s * 3, 29, -11), v(s * 3.4, 30.5, 3), 3.6, ROYAL);
      box(-4.4, 27, -17, 4.4, 43, -12, LINEN); box(-6.4, 40, -17.4, 6.4, 44, -11.6, ROYAL); box(-7.6, 43, -18, 7.6, 45, -12, HAIR); bar(v(-4.8, 44, -11.6), v(-3, 28, -9), v(1, 0, 0), 3, .8, ROYAL); bar(v(4.8, 44, -11.6), v(3, 28, -9), v(1, 0, 0), 3, .8, ROYAL);
      box(-2, 36, -12, 2, 41, -11, PALECRY);
      box(-1.4, 44, -15.6, 1.4, 47, -12.6, SKIN);
      for (int s = -1; s <= 1; s += 2) { bone("hand" + (s < 0 ? "L" : "R"), "king", v(s * 7, 42, -14.5)); limb(v(s * 7, 42, -14.5), v(s * 12, 34, -10), 2.8, ROYAL); limb(v(s * 12, 34, -10), v(s * 14.6, 33.8, 2), 1.8, SKIN); for (int i = 0; i < 4; i++) limb(v(s * 14.6 + (i - 1.5) * .8, 33.8, 2), v(s * 14.8 + (i - 1.5) * 1.1, 32, 7), .6, SKIN); }
      bone("head", "king", v(0, 46, -14)); kingHead(46.5, -14, false); crown(54.4, -14, 4, AMETHYST);
      bone("poles", "root", v(0, 0, 0));
      for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 2; j++) {
         double x = s * (27 + j * 11), z = 8 - j * 14, h = 58 + j * 10;
         box(x - .7, 0, z - .7, x + .7, h, z + .7, BRASS); box(x - 4, 0, z - .8, x + 4, 1.4, z + .8, BRASS); box(x - 4.6, h, z - .8, x + 4.6, h + 1.3, z + .8, BRASS);
         for (int q = -1; q <= 1; q += 2) {
            box(x + q * 3.4 - 1.9, h - 12, z - 1.9, x + q * 3.4 + 1.9, h - 3, z + 1.9, VIAL); box(x + q * 3.4 - 2.3, h - 3.4, z - 2.3, x + q * 3.4 + 2.3, h - 1, z + 2.3, BRASS);
            tube(v(x + q * 3.4, h - 12, z), v(s * (4 + q), 39 - q * 6 + j * 3, -11.4), 12 + 4 * q + j * 5, .8, TUBE);
         }
      }
      // pieces of the ward he lifts out of the floor, under it until then
      for (int i = 0; i < 4; i++) {
         double[] c = v((i % 2 == 0 ? -1 : 1) * (i < 2 ? 36 : 50), -14, i < 2 ? 7.6 : -2.5);
         bone("rubble" + i, "root", c); piece(c, 8, i);
      }
   }

   /** A lump of the hall's masonry, broken all round, with crystal through it. */
   private void piece(double[] c, double r, int seed) {
      Mat[] made = {DEEP, BLACK, TUFF, DTILE};
      Mat m = made[seed & 3], other = made[seed + 1 & 3];
      box(c[0] - r * .82, c[1] - r * .7, c[2] - r * .8, c[0] + r * .82, c[1] + r * .7, c[2] + r * .8, m);
      for (int i = 0; i < 7; i++) {
         double x = c[0] + r * (hash(i, seed, 61) * 1.3 - .65), y = c[1] + r * (hash(i, seed, 62) * 1.3 - .65), z = c[2] + r * (hash(i, seed, 63) * 1.3 - .65), q = r * (.3 + .18 * hash(i, seed, 64));
         box(x - q, y - q * .8, z - q, x + q, y + q * .8, z + q, i % 3 == 0 ? other : m);
      }
      box(c[0] - r * .86, c[1] + r * .1, c[2] - r * .84, c[0] + r * .86, c[1] + r * .24, c[2] + r * .84, other);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * 2 * i / 4 + seed, u = hash(i, seed, 65) - .4;
         shard(v(c[0] + Math.cos(a) * r * .4, c[1] + u * r * .5, c[2] + Math.sin(a) * r * .4), v(c[0] + Math.cos(a) * r * 1.25, c[1] + u * r * 1.5, c[2] + Math.sin(a) * r * 1.25), r * .34, i % 2 == 0 ? AMETHYST : PALECRY);
      }
   }

   void crystalKing() {
      for (int s = -1; s <= 1; s += 2) {
         double[] hip = v(s * 4, 33, 0), kn = v(s * 6.4, 18, 4 - s * 2), ft = v(s * 7.4, 2, -s * 3);
         String side = s < 0 ? "L" : "R";
         bone("leg" + side, "root", hip); limb(hip, kn, 5, IRON); bone("shin" + side, "leg" + side, kn); limb(kn, ft, 4, IRON); box(ft[0] - 2.8, 0, ft[2] - 3, ft[0] + 2.8, 3.4, ft[2] + 5, IRON);
         shard(v(kn[0], 14, kn[2] + 1), v(kn[0] + s * 1.5, 26, kn[2] + 4.5), 4.6, AMETHYST); shard(v(ft[0], 2, ft[2] + 1), v(ft[0] + s, 16, ft[2] + 3.4), 4.4, AMETHYST); shard(v(ft[0], 2, ft[2] + 3), v(ft[0], 5, ft[2] + 10), 3, PALECRY);
         bone("leg" + side, "", null); shard(v(s * 5, 38, 1), v(s * 9.4, 22, 3), 4.6, AMETHYST);
      }
      bone("body", "root", v(0, 34, 0)); bone("cape", "body", v(0, 36, -3));
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.02 + .96 * i / 8), low = 1 + 9 * hash(i, 8, 1); bar(v(Math.cos(a) * 6, 36, Math.sin(a) * 4), v(Math.cos(a) * 13, low, Math.sin(a) * 14), v(-Math.sin(a), 0, Math.cos(a)), 5.6, .9, ROYAL); }
      bone("body", "", null);
      bar(v(0, 35, 4.4), v(.6, 9, 6.4), v(1, 0, 0), 6, .8, ROYAL); bar(v(.6, 11, 6.4), v(.6, 8, 6.7), v(1, 0, 0), 6.4, 1.1, GOLD);
      box(-6, 32, -4, 6, 37, 4.4, GOLD); box(-5.4, 36, -3.6, 5.4, 45, 3.6, IRON); box(-8, 44, -4.6, 8, 56, 4.6, IRON);
      for (int s = -1; s <= 1; s += 2) {
         bone("plate" + (s < 0 ? 0 : 1), "body", v(s * 4, 46, 4)); shard(v(s * 1.6, 38, 4), v(s * 6.6, 57, 6.4), 5.6, AMETHYST); shard(v(s * 1, 41, 5), v(s * 2.6, 52, 6.8), 2.6, PALECRY); shard(v(s * 5.4, 40, 2), v(s * 9.4, 50, 4.6), 4, AMETHYST);
         bone("plate" + (s < 0 ? 2 : 3), "body", v(s * 9, 53, 0));
         for (int i = 0; i < 6; i++) { double a = .35 + i * .27; shard(v(s * 9, 53, -1 + (i % 2) * 2), v(s * (9 + Math.cos(a) * (14 - (i & 1) * 3)), 54 + Math.sin(a) * (15 - (i & 1) * 3), -4 + i * 1.3), 4.6 - i * .25, i % 3 == 1 ? PALECRY : AMETHYST); }
      }
      bone("body", "", null);
      box(-1.4, 45, 4.6, 1.4, 50, 5.6, CORE);
      box(-2, 55, -2, 2, 59, 2, SKIN); bone("head", "body", v(0, 57, 0)); kingHead(58, .5, true); crown(65.8, .5, 4.1, PALECRY);
      for (int i = 0; i < 5; i++) shard(v(-3.1 + i * .25, 58 + i * 1.6, 2.4 - i), v(-5.2, 60 + i * 2.2, 3.6 - i), 1.5, AMETHYST);
      double[] sh = v(-10, 52, 0), el = v(-16.5, 41, 3), hd = v(-16, 33, 12);
      bone("armL", "body", sh); limb(sh, el, 4.4, IRON); bone("foreL", "armL", el); limb(el, hd, 3.6, IRON); shard(v(-16.8, 37, 7), v(-20, 49, -2), 4.4, AMETHYST); box(-18, 31, 11, -14, 35, 15, IRON);
      sh = v(10, 52, 0); el = v(17, 42, 1); double[] h2 = v(18, 31, 8);
      bone("armR", "body", sh); limb(sh, el, 4.4, IRON); bone("foreR", "armR", el); limb(el, h2, 3, SKIN); shard(v(17, 38, 3), v(21, 50, -3), 4, AMETHYST);
      for (int i = 0; i < 4; i++) shard(v(18 + (i - 1.5) * 1.1, 31, 8), v(19 + (i - 1.5) * 2.4, 22.5, 12), 1.2, PALECRY);
      bone("foreL", "", null);
      // the blade that was a sceptre
      double[] g0 = v(-17, 41, 14.5), g1 = v(-14.6, 26, 11.5), tip = v(-8.5, -.5, 7);
      limb(v(-17.6, 45, 15.2), g1, 1.7, GOLD); disc(v(-17.8, 46.4, 15.5), v(0, 0, 1), 2.4, 2, 4, GOLD); disc(v(-17.8, 46.4, 15.6), v(0, 0, 1), 1.3, 2.8, 3, CORE);
      limb(v(-20, 27.6, 12), v(-9.6, 25, 11), 2, GOLD);
      bar(g1, mix(g1, tip, .8), v(1, .25, 0), 5.8, 1.6, AMETHYST); bar(g1, mix(g1, tip, .9), v(1, .25, 0), 3, 2.4, PALECRY); bar(mix(g1, tip, .7), tip, v(1, .25, 0), 2.6, 1.4, PALECRY);
      bone("body", "", null);
      for (int s = -1; s <= 1; s++) tube(v(s * 4, 50, -4.6), v(s * 12 + 2, 1, -26 + s * 3), -6, 1, TUBE);
      double[] l = w(v(0, 48, 12));
      light(l[0], l[1], l[2], 0xb070ff, 7 * unit * 16, .3);
      if (force != null) {
         return; // the hall's statues of him carry nothing
      }
      // the slab he digs out of the floor, at the end of his right hand
      bone("slab", "foreR", v(19, 22, 14)); piece(v(19, 22, 14), 11, 0);
   }

   void risen() {
      bone("body", "root", v(0, 50, 0));
      for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) {
         double[] root = v(s * 6, 78 - k * 11, -7), el = v(s * (34 - k * 4), 104 - k * 32, -16 - k * 2);
         bone("wing" + (s < 0 ? "L" : "R") + k, "body", root); limb(root, el, 4.6 - k * .6, AMETHYST); shard(mix(root, el, .55), v(el[0] + s * 12, el[1] + 15 - k * 12, el[2] + 1), 5.6 - k * .7, PALECRY);
         for (int i = 0; i < 9; i++) {
            double t = .2 + i * .1;
            double[] a = mix(root, el, Math.min(1, t));
            double len = (20 + i * 5.2) * (1 - k * .16), ang = -1.35 + i * .13 + (1 - k) * .16;
            shard(a, v(a[0] + s * Math.cos(ang) * len, a[1] + Math.sin(ang) * len, a[2] - 3 + (i & 1) * 1.6), 5.2 - k * .7, i % 4 == 2 ? PALECRY : AMETHYST);
         }
      }
      bone("tail", "body", v(0, 48, 0));
      // spine and tail, a chandelier of crystal and tubes
      for (int i = 0; i < 9; i++) box(-2.6 + i * .16, 44 - i * 5, -3 - i * .5, 2.6 - i * .16, 48 - i * 5, 1.6 - i * .5, BONE);
      for (int i = 0; i < 14; i++) { double a = Math.PI * 2 * i / 14, len = 26 + 20 * hash(i, 4, 9); shard(v(Math.cos(a) * 5.4, 47, Math.sin(a) * 4.6), v(Math.cos(a) * 9.5, 47 - len, Math.sin(a) * 8.6 - 3), 4.6, i % 3 == 0 ? PALECRY : AMETHYST); }
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1 + i / 8.0), low = 4 + 16 * hash(i, 5, 5); bar(v(Math.cos(a) * 7, 50, Math.sin(a) * 5), v(Math.cos(a) * 15, low, Math.sin(a) * 14 - 3), v(-Math.sin(a), 0, Math.cos(a)), 6, .9, ROYAL); }
      bone("tubes", "body", v(0, 46, -4));
      for (int i = 0; i < 6; i++) tube(v(-5 + i * 2, 46, -4), v(-26 + i * 10.4, -26 - 12 * hash(i, 3, 1), -10 + 7 * hash(i, 1, 1)), i % 2 == 0 ? 8 : -6, 1.3, TUBE);
      bone("body", "", null);
      // the open ribs and what beats in them
      box(-6, 46, -5, 6, 51, 5, GOLD); box(-2, 50, -5, 2, 80, -1.6, BONE); box(-1.2, 72, 5, 1.2, 80, 7, BONE);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) {
         double y = 54 + i * 4.4, o = 7.6 + Math.sin(i / 5.0 * Math.PI) * 3;
         limb(v(0, y + 1, -4), v(s * o, y, -1), 1.7, BONE); limb(v(s * o, y, -1), v(s * o * .92, y - 1, 5), 1.6, BONE); limb(v(s * o * .92, y - 1, 5), v(s * 3.2, y - 2.6, 9), 1.3, BONE);
      }
      bone("heart", "body", v(0, 65, 2));
      for (int i = 0; i < 7; i++) { double a = Math.PI * 2 * i / 7; shard(v(0, 65, 1), v(Math.cos(a) * 5.6, 65 + Math.sin(a) * 8, 2.4), 3, PALECRY); }
      disc(v(0, 65, 2), v(0, 0, 1), 4, 5, 5, CORE);
      bone("body", "", null); box(-10, 78, -4.6, 10, 84, 4.6, IRON); bone("head", "body", v(0, 85, 0)); box(-2, 83, -2, 2, 89, 2, SKIN); kingHead(88, 1.4, true);
      for (int i = 0; i < 6; i++) shard(v(2.6, 88 + i * 1.3, 3 - i), v(6 + (i & 1) * 2, 91 + i * 1.7, 4.6 - i), 1.7, AMETHYST);
      bone("body", "", null);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) shard(v(s * 9, 81, 0), v(s * (17 + i * 2.4), 96 - i * 6, -2 + i * 2.4), 4.8, i % 2 == 0 ? AMETHYST : PALECRY);
      // the crown, grown too large for him and come apart
      bone("halo", "body", v(0, 103, -3)); ring(v(0, 103, -3), v(0, .25, 1), 13, 1.8, 1.6, 20, GOLD, .22);
      for (int i = 0; i < 11; i++) { double a = Math.PI * 2 * i / 11 + .2, c = Math.cos(a), q = Math.sin(a); limb(v(c * 14.6, 103 + q * 14.6, -3), v(c * (19 + 4 * (i % 2)), 103 + q * (19 + 4 * (i % 2)), -3.6), 1.5, GOLD); if (i % 2 == 0) shard(v(c * 16, 103 + q * 16, -2), v(c * 27, 103 + q * 27, -3), 2, PALECRY); }
      // four arms
      double[][] el = {v(-25, 74, 7), v(25, 77, 7), v(-20, 58, 8), v(20, 57, 8)}, hd = {v(-33, 88, 19), v(28, 66, 25), v(-18, 48, 23), v(22, 44, 21)};
      for (int i = 0; i < 4; i++) {
         double s = i % 2 == 0 ? -1 : 1;
         double[] a = v(s * 10, i < 2 ? 81 : 73, 1);
         bone("arm" + i, "body", a); limb(a, el[i], i < 2 ? 4.4 : 3.2, i < 2 ? IRON : SKIN); bone("fore" + i, "arm" + i, el[i]); limb(el[i], hd[i], i < 2 ? 3.2 : 2.2, SKIN); shard(mix(el[i], hd[i], .3), v(el[i][0] + s * 5, el[i][1] + 8, el[i][2] - 9), 4, AMETHYST);
         for (int f = 0; f < 5; f++) { double q = (f - 2) * 1.9; double[] k = v(hd[i][0] + q, hd[i][1] + (i == 0 ? 5 : -3.4), hd[i][2] + 2.4); limb(hd[i], k, 1.3, SKIN); shard(k, v(k[0] + q * .7, k[1] + (i == 0 ? 7 : -5.6), k[2] + 3.4), 1.3, PALECRY); }
         // what he tears off the rim to throw
         double[] held = v(hd[i][0], hd[i][1] + (i == 0 ? 10 : -9), hd[i][2] + 6);
         bone("rock" + i, "fore" + i, held); piece(held, 7, i);
      }
      double[] l = w(v(0, 65, 14));
      light(l[0], l[1], l[2], 0xc080ff, 22, .5);
      l = w(v(0, 100, -16)); light(l[0], l[1], l[2], 0x8040ff, 24, .8);
   }

}
