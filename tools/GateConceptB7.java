import java.io.File;

/**
 * Concept art for gate b7, the Long Odds, and its Lord, the Croupier (docs/gates/b7-long-odds.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptB7.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptB7 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptB7 extends GateConcept {
   static final Mat
      WHITE = mat(PLANK, 0, .15, 0xb9b0a0, 0xaca392, 0xc6bdad), TRIM = mat(CLOTH, 0, .2, 0xd8cfbc, 0xcbc2ae, 0xe4dcca), HULLB = mat(PLANK, 0, .2, 0x3a2226, 0x311c20, 0x44292d), DECK = mat(PLANK, 0, .2, 0x584234, 0x4d392d, 0x63493a),
      WHEELR = mat(PLANK, 0, .25, 0x8e2424, 0x7c1e1f, 0xa02c2b), IRONB = mat(METAL, 0, .6, 0x2c2e34, 0x25272c, 0x36383f), GILT = mat(METAL, .05, 1, 0xd8a63c, 0xc49430, 0xeabb54), WARM = mat(GLOW, 2.6, 0, 0xffb45a, 0xffc070, 0xffa848), BULB = mat(GLOW, 4.5, 0, 0xffd894),
      FELT = mat(CLOTH, 0, .05, 0x1e6a48, 0x1a5e3f, 0x247653), FELTD = mat(CLOTH, 0, .05, 0x144a33, 0x11402c, 0x18543a), BLACKC = mat(CLOTH, 0, .1, 0x18161c, 0x131117, 0x201d25), SHIRT = mat(CLOTH, 0, .1, 0xe6dfd0, 0xd8d1c0, 0xf0eadd),
      CARD = mat(CLOTH, .04, .3, 0xf2ead8, 0xe8dfcb), CARDB = mat(CLOTH, .02, .3, 0x7a1f34, 0x6b1a2d), REDP = mat(METAL, .06, .8, 0xb42832, 0xa2212b), BLACKP = mat(METAL, 0, .8, 0x1a181e, 0x141217), IVORY = mat(METAL, .2, 1, 0xf6f0e0), VIOLET = mat(GLOW, 3.2, 0, 0xc890ff),
      WATERB = mat(CRYSTAL, .02, .9, 0x0c2030, 0x0a1a28, 0x10283a, 0x0e2434), WAKEF = mat(CLOTH, .1, .3, 0x8aa8b4, 0x789aa8), HILL = mat(CLOTH, 0, 0, 0x0a1420, 0x0c1826), SMOKE = mat(CLOTH, .03, 0, 0x2c3242, 0x343a4a);

   /** A card in the plane of a and b, its face toward n, with a coloured mark on it. */
   void card(double[] a, double[] b, double[] n, double wd, Mat mark) {
      double[] side = norm(cross(sub(b, a), n));
      bar(a, b, side, wd, .8, CARD);
      double[] f = v(n[0] * .5, n[1] * .5, n[2] * .5), p = mix(a, b, .34), q = mix(a, b, .7);
      bar(v(p[0] + f[0], p[1] + f[1], p[2] + f[2]), v(q[0] + f[0], q[1] + f[1], q[2] + f[2]), side, wd * .42, .3, mark);
   }

   /** The Croupier, 1/16 of a block: a roulette wheel for a face, a ruff of great cards, a rake as long as he is tall. */
   void croupier() {
      for (int s = -1; s <= 1; s += 2) {
         limb(v(s * 4.6, 46, 0), v(s * 6, 25, 2.4), 6.4, BLACKC); limb(v(s * 6, 26, 2.4), v(s * 6.6, 5, -.6), 5, BLACKC); bar(v(s * 7.9, 45, 0), v(s * 8.7, 6, .6), v(0, 0, 1), 1, .5, GILT);
         box(s * 6.6 - 3, 0, -4, s * 6.6 + 3, 4, 9.6, BLACKP); box(s * 6.6 - 3.2, 3.4, -4, s * 6.6 + 3.2, 8, 3.4, SHIRT);
         bar(v(s * 4.6, 50, -5), v(s * 9, 12, -12), v(1, 0, 0), 9, 1.2, BLACKC); bar(v(s * 4.6, 49, -4.2), v(s * 8.8, 13, -11), v(1, 0, 0), 7.6, .6, CARDB);
      }
      bar(v(0, 44, 0), v(0, 52, 0), v(1, 0, 0), 13, 9, CARDB); bar(v(0, 50, 0), v(0, 71, .6), v(1, 0, 0), 17, 10.4, FELT); bar(v(0, 52, 5.4), v(0, 71, 6), v(1, 0, 0), 6, .8, SHIRT);
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 3, 52, 5.8), v(s * 6, 71, 5.8), v(1, 0, 0), 3.4, 1, FELTD); bar(v(s * 6, 71, 0), v(s * 12, 68.6, 0), v(0, 0, 1), 9, 4, FELT); }
      for (int i = 0; i < 4; i++) disc(v(0, 54 + i * 4, 6.6), v(0, 0, 1), .9, .6, 4, GILT); tube(v(-6, 56, 6.2), v(5, 55, 6.4), 2.4, .5, GILT);
      // the ruff: nine cards, each as long as an arm
      for (int i = 0; i < 9; i++) { double a = Math.toRadians(-88 + i * 22), l = 29 - Math.abs(i - 4) * .8; card(v(Math.sin(a) * 6, 72 + Math.cos(a) * 5, -4.5 - (i & 1)), v(Math.sin(a) * l, 74 + Math.cos(a) * l, -8 - (i & 1)), v(0, .1, 1), 11.5, i % 2 == 0 ? REDP : BLACKP); }
      // the wheel he has for a face
      limb(v(0, 70, 0), v(0, 78, 1), 5, SHIRT); box(-5, 71.6, 3, 5, 74.6, 6.4, CARDB);
      disc(v(0, 86, 2.4), v(0, 0, 1), 11.6, 4.4, 12, HULLB); ring(v(0, 86, 5), v(0, 0, 1), 11.4, 1.6, 1.8, 28, GILT, 0);
      for (int i = 0; i < 18; i++) { double a = Math.PI * 2 * i / 18, c = Math.cos(a), q = Math.sin(a); bar(v(c * 4.6, 86 + q * 4.6, 5), v(c * 10.2, 86 + q * 10.2, 5.4), v(-q, c, 0), 2.9, 1, i == 4 ? FELT : i % 2 == 0 ? REDP : BLACKP); }
      disc(v(0, 86, 5.4), v(0, 0, 1), 4.6, 1.4, 8, GILT); disc(v(0, 86, 7), v(0, 0, 1), 2, 3.4, 6, GILT); for (int i = 0; i < 4; i++) { double a = Math.PI / 4 + i * Math.PI / 2; limb(v(0, 86, 7), v(Math.cos(a) * 5.2, 86 + Math.sin(a) * 5.2, 7.4), 1, GILT); }
      box(5.6, 91.6, 5.6, 8, 94, 8, IVORY);
      bar(v(0, 96, 3), v(0, 93.4, 14), v(1, 0, 0), 19, .8, FELT); ring(v(0, 96, 2), v(0, 0, 1), 1, 1, 1, 6, GILT, 0); bar(v(-10, 95, 2), v(10, 95, 2), v(0, 0, 1), 6, 2, FELTD);
      // sleeves, garters, gloves
      double[][][] arm = {{v(12, 68, 0), v(23, 55, 5), v(21, 50, 21)}, {v(-12, 68, 0), v(-22, 54, 3), v(-25, 62, 17)}};
      for (double[][] m : arm) {
         limb(m[0], m[1], 5.6, SHIRT); limb(mix(m[0], m[1], .52), mix(m[0], m[1], .66), 6.6, CARDB); limb(m[1], m[2], 5, SHIRT); limb(mix(m[1], m[2], .74), mix(m[1], m[2], .9), 6, BLACKC); box(m[2][0] - 2.6, m[2][1] - 2.6, m[2][2] - 1, m[2][0] + 2.6, m[2][1] + 2.6, m[2][2] + 4, SHIRT);
         for (int f = 0; f < 4; f++) limb(v(m[2][0] - 2 + f * 1.3, m[2][1] + (m[2][0] > 0 ? -1 : 2), m[2][2] + 3), v(m[2][0] - 3 + f * 2, m[2][1] + (m[2][0] > 0 ? -5 : 8), m[2][2] + 5), 1.1, SHIRT);
      }
      // the rake
      double[] foot = v(27, 2, 26), top = v(15, 116, 14); limb(foot, top, 2, HULLB); for (int i = 1; i < 6; i++) limb(mix(foot, top, i / 6.0), mix(foot, top, i / 6.0 + .02), 2.8, GILT);
      bar(v(-3, 114, 14), v(33, 120, 14), v(0, 0, 1), 3, 7, HULLB); bar(v(-3, 111, 14), v(33, 117, 14), v(0, 0, 1), 1, 5, GILT);
      // what he is dealing
      for (int i = 0; i < 7; i++) { double a = -1.2 + i * .4; card(v(-26 + i * 1.4, 72 + i * 3.4, 22 + 2 * Math.sin(a)), v(-31 + i * 2.4, 81 + i * 3.2, 22 + 2 * Math.sin(a)), norm(v(.3, .3, 1)), 6.4, i == 3 ? VIOLET : i % 2 == 0 ? REDP : BLACKP); }
   }

   /** One storey of the house: clapboard, tall lit windows, a gallery with posts, brackets and a rail. */
   void storey(double w, double y, double h, double z0, double z1) {
      box(-w, y, z1, w, y + h, z0, WHITE);
      for (double x = -w + 1.6; x < w - 1; x += 2.6) { box(x, y + .9, z0, x + 1.4, y + h - 1.6, z0 + .1, WARM); box(x - .2, y + h - 1.6, z0, x + 1.6, y + h - 1.3, z0 + .25, TRIM); box(x + .62, y + .9, z0, x + .78, y + h - 1.6, z0 + .16, TRIM); box(x, y + h / 2, z0, x + 1.4, y + h / 2 + .12, z0 + .16, TRIM); }
      for (double z = z0 - 1.6; z > z1; z -= 2.6) for (int s = -1; s <= 1; s += 2) box(s * w - .1, y + .9, z - 1.4, s * w + .1, y + h - 1.6, z, WARM);
   }

   void gallery(double w, double y, double h, double z0, double z1) {
      box(-w, y - .5, z1, w, y, z0, DECK); box(-w - .2, y - .7, z1, w + .2, y - .3, z0 + .2, TRIM);
      for (double x = -w + .3; x <= w; x += (2 * w - .6) / 9) { limb(v(x, y, z0 - .3), v(x, y + h, z0 - .3), .3, TRIM); for (int s = -1; s <= 1; s += 2) limb(v(x, y + h - 1.2, z0 - .3), v(x + s * 1.1, y + h - .2, z0 - .3), .16, GILT); }
      for (double z = z0 - 4; z > z1; z -= 4) for (int s = -1; s <= 1; s += 2) limb(v(s * (w - .3), y, z), v(s * (w - .3), y + h, z), .3, TRIM);
      box(-w, y + 1.3, z0 - .4, w, y + 1.45, z0 - .2, TRIM); for (double x = -w; x < w; x += .55) box(x, y, z0 - .34, x + .1, y + 1.3, z0 - .24, TRIM);
      for (int s = -1; s <= 1; s += 2) { box(s * w - .1, y + 1.3, z1, s * w + .1, y + 1.45, z0, TRIM); }
      for (double x = -w + .8; x < w; x += 1.15) box(x - .13, y + h - .75, z0 + .02, x + .13, y + h - .48, z0 + .26, BULB);
   }

   void boat() {
      blocksAt(0, 0, 0, 0);
      for (int x = -110; x < 110; x += 4) for (int z = -190; z < 40; z += 4) part(x, -4.8, z, x + 4, -3.4 + .25 * hash(x, z, 1), z + 4, WATERB);
      // the wake runs back past the raft on both sides
      for (int i = 0; i < 420; i++) { int s = i % 2 * 2 - 1; double t = hash(i, 1, 1), x = s * (5 + 9 * hash(i, 2, 1) + 16 * t), z = -13 + 46 * t; part(x, -3.2, z, x + .4 + 2 * hash(i, 3, 1), -3.12, z + .15 + .3 * hash(i, 4, 1), WAKEF); }
      box(-21, -3.6, -96, 21, -.6, -22, HULLB); box(-21.4, -1.2, -96, 21.4, -.5, -21.6, GILT);
      gallery(21, 0, 6.6, -21, -96); storey(16.6, 0, 6.6, -26, -94); gallery(20, 7, 6.6, -22, -94); storey(15.4, 7, 6.6, -27, -90); gallery(18.4, 14, 5, -23.4, -86); storey(12, 14, 4.6, -29, -80); box(-18.6, 19, -86, 18.6, 19.5, -23, TRIM); box(-5, 19.5, -62, 5, 25, -50, WHITE); for (int i = -2; i <= 2; i++) box(i * 1.8 - .6, 21, -50, i * 1.8 + .6, 23.6, -49.9, WARM);
      // the sign: a card, a wheel and bulbs
      box(-10.4, 19.6, -25, 10.4, 25.6, -24.2, BLACKC); for (int i = 0; i < 40; i++) { double q = i / 40.0 * 53.6; double x = q < 20.8 ? -10.4 + q : q < 26.8 ? 10.4 : q < 47.6 ? 10.4 - (q - 26.8) : -10.4, y = q < 20.8 ? 25.6 : q < 26.8 ? 25.6 - (q - 20.8) : q < 47.6 ? 19.6 : 19.6 + (q - 47.6); box(x - .22, y - .22, -24.2, x + .22, y + .22, -23.8, BULB); }
      ring(v(0, 22.6, -23.9), v(0, 0, 1), 2.3, .3, .2, 20, WARM, 0); for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; limb(v(0, 22.6, -23.9), v(2.3 * Math.cos(a), 22.6 + 2.3 * Math.sin(a), -23.9), .16, WARM); }
      for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) { double x = s * (5.2 + k * 2.7); blocksAt(x, 22.6, -23.9, 0); bar(v(-.2 * s, -1.6, 0), v(.2 * s, 1.6, 0), v(1, 0, 0), 2, .14, k == 0 ? CARD : WARM); box(-.35, -.45, .06, .35, .45, .14, k == 0 ? REDP : BLACKP); blocksAt(0, 0, 0, 0); }
      // two chimneys with crowns, and their smoke
      for (int s = -1; s <= 1; s += 2) { lathe(s * 9, -44, new double[][] {{1.5, 19}, {1.4, 41}, {2.6, 43.4}, {2.9, 44}}, 12, .5, IRONB); blocksAt(0, 0, 0, 0); for (int i = 0; i < 12; i++) { double a = Math.PI * i / 6; shard(v(s * 9 + 2.7 * Math.cos(a), 43, -44 + 2.7 * Math.sin(a)), v(s * 9 + 3.5 * Math.cos(a), 46, -44 + 3.5 * Math.sin(a)), .6, GILT); } for (int i = 0; i < 3; i++) ring(v(s * 9, 27 + i * 5, -44), v(0, 1, 0), 1.6, .24, .5, 14, GILT, 0);
         for (int i = 0; i < 26; i++) { double t = i / 26.0, r = 1.6 + 5 * t; double x = s * 9 + (hash(i, s, 2) - .5) * 4 * t + 7 * t, y = 46 + 11 * t + 3 * hash(i, s, 3), z = -44 + 30 * t; at(x, y, z, 360 * hash(i, 4, s), 1); box(-r * 9, -r * 6, -r * 9, r * 9, r * 6, r * 9, SMOKE); blocksAt(0, 0, 0, 0); } }
      limb(v(-9, 38, -44), v(9, 38, -44), .3, GILT);
      // the wheel: as wide as a house, three hubs, sixteen boards, water running off them
      double cy = 3.6, cz = -13.4, r = 8.6;
      for (int h = -2; h <= 2; h++) { ring(v(h * 5, cy, cz), v(1, 0, 0), r - .5, .4, .5, 32, WHEELR, 0); ring(v(h * 5, cy, cz), v(1, 0, 0), r * .55, .3, .35, 24, WHEELR, 0); disc(v(h * 5, cy, cz), v(1, 0, 0), 1.2, .7, 8, GILT); }
      for (int i = 0; i < 18; i++) { double a = Math.PI * 2 * i / 18 + .1, c = Math.cos(a), q = Math.sin(a); for (int h = -2; h <= 2; h++) limb(v(h * 5, cy, cz), v(h * 5, cy + c * r, cz + q * r), .34, WHEELR); bar(v(-11, cy + c * r, cz + q * r), v(11, cy + c * r, cz + q * r), v(0, c, q), 1.5, .22, i % 2 == 0 ? WHEELR : HULLB);
         if (q > -.2) for (int k = 0; k < 16; k++) { double x = -10.6 + 21.2 * hash(i, k, 5), y = cy + c * r, l = Math.min(y + 3.4, .5 + 3 * hash(i, k, 6)); if (l > 0) box(x, y - l, cz + q * r - .03, x + .07, y, cz + q * r + .03, WAKEF); } }
      limb(v(-13.4, cy, cz), v(13.4, cy, cz), .9, IRONB); for (int s = -1; s <= 1; s += 2) { bar(v(s * 13, cy, cz + 2), v(s * 13, 1, -22), v(1, 0, 0), .8, 1.6, WHITE); bar(v(s * 13, cy + .2, cz), v(s * 13, 6, -22), v(1, 0, 0), .6, .8, GILT); }
      // the raft it tows, and the plank to the side deck
      box(-7, -1.4, -2, 7, -.02, 14, DECK); for (int i = 0; i < 9; i++) box(-7.3, -.9, -2 + i * 1.8, 7.3, -.02, -1.8 + i * 1.8, HULLB); for (int s = -1; s <= 1; s += 2) { chain(v(s * 6, .2, -1.6), v(s * 15, .6, -21.4), .9, .16, IRONB); limb(v(s * 6.4, 0, -1.4), v(s * 6.4, 2.6, -1.4), .5, HULLB); }
      for (int i = 0; i < 20; i++) box(-10.4 - .3 * i, -.2, -2 - i, -8 - .3 * i + 0, 0, -1.1 - i, DECK); limb(v(-7.6, 1.2, -2), v(-13.6, 1.2, -21), .14, TRIM); for (int i = 0; i < 6; i++) limb(v(-7.8 - i * 1.15, 0, -2 - i * 3.8), v(-7.8 - i * 1.15, 1.2, -2 - i * 3.8), .16, TRIM);
      // the shore that never comes nearer, with one lit landing
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 60; i++) { double x = s * (74 + 40 * hash(i, s, 1)), z = -190 + 210 * hash(i, s, 2), h = 5 + 9 * hash(i, s, 3); box(x - 5, -4, z - 5, x + 5, h * .7, z + 5, HILL); box(x - 3, h * .6, z - 3, x + 3, h, z + 3, HILL); }
      for (int i = 0; i < 5; i++) box(48 + i * 1.8, -1 + (i % 2) * 1.4, -70 - i * 3, 48.6 + i * 1.8, -.3 + (i % 2) * 1.4, -69.6 - i * 3, BULB); box(44, -3, -84, 58, -2.2, -66, HULLB);
      heaven = d -> { double c = cloud(d, 1.2, 71); double[] a = grade(d[1], 0x3a4a68, 0x16203a, 0x080c1c, .55); double g = Math.exp(-Math.pow((d[1] - .02) / .16, 2)) * .1, m = Math.pow(d[0] - .40, 2) + Math.pow(d[1] - .50, 2) + Math.pow(Math.min(0, -d[2]), 2), k = .6 + .8 * c * c; double st = hash((int) Math.floor(d[0] * 260), (int) Math.floor(d[1] * 260), 3) > .9975 && c < .45 ? .55 : 0; double mo = m < .0011 ? 1.5 : .22 * Math.exp(-m * 60); return v(a[0] * k + g + st + mo * .9, a[1] * k + g * .7 + st + mo * .92, a[2] * k + g * .5 + st + mo); };
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      GateConceptB7 c = new GateConceptB7();
      c.boat();
      c.at(3.2, 0, 4.4, -18, 1.45); c.croupier(); c.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 12; i++) { double a = -1.9 + i * .27, r = 3 + 3.4 * hash(i, 1, 4); c.at(-.6 + r * Math.sin(a), 1.4 + 5.6 * hash(i, 2, 4), 6 + 1.5 * Math.cos(a), 360 * hash(i, 3, 4), .5); c.card(v(0, -6, 0), v(2, 6, 3), v(0, 0, 1), 8, i % 4 == 0 ? VIOLET : i % 2 == 0 ? REDP : BLACKP); } c.blocksAt(0, 0, 0, 0);
      c.hunterAt(-3.6, 0, 9.6, 26);
      c.sun(170, 160, -260, 0x8aa8e0, .5); c.light(0, 24, -18, 0xffd090, 520, 5); c.light(-7, 5, 13, 0xffd8a8, 150, 2); c.light(10, 9, 4, 0xffc070, 120, 2); c.light(0, 11, -20, 0xffb860, 260, 4); c.light(-16, 5, -18, 0xffb860, 110, 3); c.light(16, 5, -18, 0xffb860, 110, 3); c.light(-10, 3, -58, 0xffb860, 200, 3);
      c.eye = v(-6.4, 3.0, 17); c.look = v(1.6, 11.4, -20); c.fov = 74; c.ambient = v(.085, .10, .15); c.fog = v(.10, .12, .19); c.fogDepth = 210; c.exposure = 1.15;
      c.render(new File(dir, "b7-long-odds.png"), (int) (1600 * scale), (int) (1000 * scale), spp);
   }
}
