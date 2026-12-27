import java.io.File;

/**
 * Concept picture of gate c3, The Siege of Nowhere (docs/gates/c3-siege-of-nowhere.md), with the tools of GateConcept.
 * javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptC3.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptC3 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptC3 extends GateConcept {
   static final Mat WALLS = mat(BRICK, 0, .1, 0x7d7a74, 0x6e6b66, 0x8b8881, 0x757068), WALLD = mat(BRICK, 0, .1, 0x5a5854, 0x4f4d4a, 0x65635e), TURF = mat(ROCK, 0, 0, 0x3f5a32, 0x374f2c, 0x49663a), ROADM = mat(TILE, 0, .1, 0x6d675d, 0x5f5a51, 0x7a7469),
      ASHW = mat(PLANK, 0, .1, 0x8a7350, 0x7a6545, 0x9a825d), DARKP = mat(PLANK, 0, .1, 0x4b3826, 0x40301f, 0x57422d), FLAGR = mat(CLOTH, .04, 0, 0x8e2a24, 0x7c231e, 0xa0342c), CANVAS = mat(CLOTH, .03, 0, 0xb3a88e, 0xa2977e, 0xc3b89d), FIRE = mat(GLOW, 6, 0, 0xffa040, 0xff8020), GLARE = mat(GLOW, 1.5, 0, 0xff7a30, 0xff8c40),
      KNIGHT = mat(METAL, 0, .7, 0x2b2f3a, 0x232731, 0x363b48), SOUL = mat(GLOW, 5, 0, 0x7fd8ff), OILB = mat(METAL, 0, .4, 0x2c2a28, 0x353230), SMOKE = mat(CLOTH, .05, 0, 0x3b302c), FEATHER = mat(CLOTH, 0, 0, 0xc9c2b4);

   void wall() {
      for (int x = -52; x <= 52; x++) {
         int a = Math.abs(x);
         boolean tower = a >= 5 && a <= 11;
         int top = a > 47 ? 13 - (int) ((a - 47) * 2.6 + 3 * hash(x, 1, 1)) : a <= 11 ? 23 : 12;
         int face = a <= 11 ? 3 : 0;
         for (int y = 0; y <= top; y++) for (int z = face; z >= face - 9; z--) {
            if (a <= 3 && y <= (a == 3 ? 7 : a == 2 ? 8 : 9) || a <= 11 && y >= 13 && y <= 17 && (a <= 7 && z == face && a % 3 != 0)) continue;
            if (z < face && z > face - 8 && a > 4 && y < top) continue;
            set(x, y, z, y > 9 && hash(x, y, z) > .8 || hash(x / 2, y / 2, 5) > .8 ? WALLD : WALLS);
         }
         if (a > 11 && a < 47) { if (Math.floorMod(x, 4) < 2) { set(x, 13, -8, WALLS); set(x, 14, -8, WALLS); set(x, 15, -8, WALLD); } else set(x, 13, -8, WALLS); }
         if (a <= 11 && Math.floorMod(x, 4) < 2) { set(x, 24, face, WALLS); set(x, 25, face, WALLS); set(x, 24, face - 9, WALLS); }
      }
      // buttresses, stairs on the left, the boards along the inside
      for (int x : new int[] {-44, -36, 36, 44, 17, 27}) for (int y = 0; y < 11; y++) for (int z = 1; z <= 2 - y / 6; z++) { set(x, y, z, WALLD); set(x + 1, y, z, WALLS); }
      for (int i = 0; i < 13; i++) for (int z = 1; z <= 3; z++) for (int y = Math.max(0, i - 2); y <= i; y++) set(-32 + i, y, z, WALLS);
      blocksAt(0, 0, 0, 0);
      for (int x = 12; x < 47; x++) { box(x, 12.6, 1, x + .92, 12.9, 3.2, ASHW); if (x % 5 == 0) { limb(v(x, 9.5, 1), v(x, 12.6, 3), .3, DARKP); limb(v(x, 12.9, 3.1), v(x, 14.2, 3.1), .16, DARKP); } }
      limb(v(12, 14.1, 3.1), v(47, 14.1, 3.1), .13, DARKP);
   }

   void siege() {
      // what looks over the wall: two towers and the heads of ladders
      for (int s = -1; s <= 1; s += 2) {
         blocksAt(s * 29 + (s < 0 ? -6 : 0), 0, -17, s * 4);
         for (int f = 0; f < 5; f++) { box(-4.4 + f * .2, f * 5.4, -4, 4.4 - f * .2, f * 5.4 + .4, 4, DARKP); for (int i = -4; i < 4; i++) box(i + .06, f * 5.4 + .4, 3.7, i + .94, f * 5.4 + 5.1, 4, hash(i, f, s + 3) > .85 ? DARKP : ASHW); }
         for (int i = -4; i < 4; i++) if ((i & 1) == 0) box(i, 27, 3.7, i + 1, 28.6, 4, ASHW);
         limb(v(0, 27, 0), v(0, 37, 0), .3, DARKP); for (int k = 0; k < 6; k++) bar(v(.3 + k * .9, 36.4 - k * .12, .3 * (k & 1)), v(.3 + k * .9, 32.6 - k * .1 - 2 * hash(k, s, 9), .4 * (k & 1)), v(1, 0, 0), .95, .12, FLAGR);
         box(-1.6, 20, 4, 1.6, 23.6, 4.1, GLARE); instance(0xff8030, 60, s * 29, 24, -12);
      }
      blocksAt(0, 0, 0, 0);
      for (double x : new double[] {-19, 17.5, 41}) { double t = .5; for (int d = -1; d <= 1; d += 2) { limb(v(x + d * .6, 8, -9.6), v(x + d * .6 + t, 18.4, -7.4), .2, ASHW); limb(v(x + d * .6 + t, 18.3, -7.5), v(x + d * .6 + t, 18.2, -6.6), .2, OLDIRON); } for (int i = 0; i < 6; i++) limb(v(x - .6 + t, 13 + i * .95, -8.4 + i * .2), v(x + .6 + t, 13 + i * .95, -8.4 + i * .2), .15, ASHW); }
   }

   void yard() {
      land(-54, 54, -30, 44, (x, z) -> Math.abs(x) > 47 + 5 * n2(x, z, 6, 3) ? Double.NaN : 0, (x, z, y) -> y > 0 ? MUD : Math.abs(x + .8 * Math.sin(z * .2)) < 3 ? ROADM : n2(x, z, 3, 8) > .8 ? MUD : TURF);
      blocksAt(0, 0, 0, 0);
      // arrows of all the nights: none in the lee of the wall
      for (int i = 0; i < 620; i++) { double x = (hash(i, 1, 2) - .5) * 92, z = 8 + 32 * hash(i, 2, 2); if (z > 28 && hash(i, 6, 6) > .35 || Math.abs(x) < 3.2 || Math.hypot(x + 6, z - 22) < 2) continue; double l = 1 + .5 * hash(i, 3, 2), tx = .25 * (hash(i, 4, 2) - .5), tz = -.65 * l; limb(v(x, -.1, z), v(x + tx, l, z + tz), .06, ASHW); bar(v(x + tx * .75, l * .75, z + tz * .75), v(x + tx, l, z + tz), v(1, 0, 0), .17, .04, FEATHER); }
      // the watch fire, and the chair somebody sat on
      limb(v(-6, 0, 22), v(-6, 1.2, 22), .2, OLDIRON); ring(v(-6, 1.3, 22), v(0, 1, 0), .75, .1, .16, 10, OLDIRON, 0); ring(v(-6, 1.8, 22), v(0, 1, 0), .85, .1, .12, 10, OLDIRON, 0); for (int i = 0; i < 9; i++) { double a = i * .7; limb(v(-6 + .7 * Math.cos(a), 1.2, 22 + .7 * Math.sin(a)), v(-6 + .85 * Math.cos(a), 1.9, 22 + .85 * Math.sin(a)), .08, OLDIRON); shard(v(-6 + .35 * Math.cos(a * 2), 1.4, 22 + .35 * Math.sin(a * 2)), v(-6 + .15 * Math.cos(a), 2.4 + .7 * hash(i, 1, 1), 22), .3, FIRE); }
      light(-6, 2.6, 22.4, 0xff9a40, 60, .5);
      at(-9.4, 0, 21.4, 110, 1); for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) box(a * 5 - .8, 0, b * 5 - .8, a * 5 + .8, b < 0 ? 19 : 8, b * 5 + .8, DARKP); box(-6, 7, -6, 6, 8.4, 6, ASHW); box(-5, 12, -5.6, 5, 17, -4.4, ASHW); bar(v(-4, 18, -5), v(-7, 2, -7), v(0, 0, 1), 6, 1, FLAGR);
      // what waits to get up: a ladder, shields, a basket
      blocksAt(12, 0, 17, 40); for (int d = -1; d <= 1; d += 2) limb(v(d * .6, .15, -2.6), v(d * .6, .15, 2.6), .2, ASHW); for (int i = 0; i < 8; i++) limb(v(-.6, .2, -2.3 + i * .65), v(.6, .2, -2.3 + i * .65), .14, ASHW);
      for (int i = 0; i < 2; i++) { at(-16 + i * 3.4, 0, 12 + i, -20 + i * 14, 1.1); for (int k = -2; k <= 2; k++) bar(v(k * 4.2, 1, Math.abs(k) * -1.1), v(k * 4.2, 33 - k * k, -7 - Math.abs(k)), v(1, 0, 0), 4.3, 1.4, (k + 2) / 2 % 2 == i ? FLAGR : CANVAS); limb(v(0, 24, -6), v(0, 0, -18), 1.6, DARKP); }
      // tents
      for (int i = 0; i < 3; i++) { blocksAt(23 + i * 7, 0, 21 + i * 4, -30 + 12 * i); for (int d = -1; d <= 1; d += 2) bar(v(d * 2.6, 0, 0), v(0, 3.4, 0), v(0, 0, 1), 5, .12, CANVAS); limb(v(0, 0, 2.6), v(0, 3.9, 2.6), .16, DARKP); }
      // the oil, on its beams over the yard
      for (int s = -1; s <= 1; s += 2) { blocksAt(s * 12.8, 0, 4.4, 0); limb(v(0, 14.4, -4), v(0, 14.4, 1), .4, DARKP); lathe(s * 12.8, 5, new double[][] {{.3, 11.4}, {1.2, 11.8}, {1.45, 12.8}, {1.2, 13.6}, {1.35, 13.8}}, 12, .16, OILB); blocksAt(s * 12.8, 0, 5, 0); disc(v(0, 13.5, 0), v(0, 1, 0), 1.15, .1, 8, FIRE); limb(v(0, 13.7, 0), v(0, 16, -.6), .1, OLDIRON); tube(v(s * 1.6, 13, 0), v(s * 3, 1, .4), .3, .12, CANVAS); light(s * 12.8, 15, 6, 0xff9030, 22, .4); }
   }

   void gateway() {
      blocksAt(0, 0, 0, 0);
      // light of a whole camp behind it, smoke, and the leaves that hang from their hinges
      box(-3.4, 0, -29, 4.4, 9.4, -28.6, GLARE);
      for (int i = 0; i < 14; i++) { double x = -14 + 29 * hash(i, 3, 3), z = -24 + 4 * hash(i, 4, 4); shard(v(x, 0, z), v(x + .3, 2 + 2 * hash(i, 5, 5), z), .7, FIRE); }
      light(.5, 6, -20, 0xff7428, 1500, 1.6); light(.5, 4, -11, 0xff8438, 160, 1);
      for (int s = -1; s <= 1; s += 2) { blocksAt(s < 0 ? -3 : 4, 0, .6, s * -58); for (int k = 0; k < 4; k++) { double x = s * -(.45 + k * .9); box(x - .42, .2, -.2, x + .42, 8.2 - (k == 3 ? 2.4 + 2 * hash(s + 4, k, 1) : hash(s + 3, k, 2)), .2, DARKP); } box(s < 0 ? 0 : -3.2, 1.6, -.32, s < 0 ? 3.2 : 0, 2.1, .32, OLDIRON); box(s < 0 ? 0 : -3.2, 5.4, -.32, s < 0 ? 3.2 : 0, 5.9, .32, OLDIRON); }
      for (int i = 0; i < 22; i++) { at(-3 + 7 * hash(i, 8, 1), .2, 2 + 6 * hash(i, 8, 2), 360 * hash(i, 8, 3), 1); box(-9 * hash(i, 8, 4) - 2, -2, -2, 8, 1.4, 2, DARKP); }
   }

   /** Only an outline: whoever comes is the pack's own. */
   void knight() {
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 4, 0, s * 3), v(s * 3.6, 21, 0), 5.4, KNIGHT); box(s * 4 - 3.4, 0, s * 3 - 3, s * 4 + 3.4, 3, s * 3 + 6, KNIGHT); disc(v(s * 10.4, 41, 0), v(s, .5, 0), 5, 4, 6, KNIGHT); }
      box(-7.6, 20, -4.6, 7.6, 42, 4.6, KNIGHT); bar(v(0, 24, 5), v(0, 7, 6.6), v(1, 0, 0), 9, .8, FLAGR); box(-4.2, 43, -4, 4.2, 53, 4.6, KNIGHT); box(-3.2, 48, 4.4, 3.2, 49.2, 5.1, SOUL); for (int s = -1; s <= 1; s += 2) shard(v(s * 4, 50, 0), v(s * 8, 59, -2), 2, KNIGHT);
      limb(v(10, 40, 0), v(15, 29, 6), 4.4, KNIGHT); limb(v(-10, 40, 0), v(-14, 28, 3), 4.4, KNIGHT); limb(v(15, 32, 6), v(18, 2, 16), 1.6, OLDIRON); bar(v(15.4, 27, 7.4), v(18.6, -2, 17.6), v(1, 0, 0), 4, 1, STEEL); limb(v(11, 28.6, 4), v(20, 28.6, 9), 1.6, OLDIRON);
      bar(v(-6, 41, -5), v(-13, 5, -13), v(1, 0, 0), 9, .8, BLOODR); bar(v(6, 41, -5), v(11, 4, -14), v(1, 0, 0), 9, .8, FLAGR); bar(v(0, 41, -5), v(-1, 3, -15), v(1, 0, 0), 10, .8, BLOODR);
   }

   public static void main(String[] args) throws Exception {
      GateConceptC3 c = new GateConceptC3();
      c.yard(); c.wall(); c.siege(); c.gateway(); c.at(.7, 0, 9, -8, 1.12); c.knight(); c.hunterAt(4.6, 0, 24, -10); c.light(-5, 7, 18, 0x9fb4ff, 60, 1);
      c.sun(-140, 190, 120, 0x8fa8e8, .42); c.light(-60, 40, -40, 0xff6a28, 2600, 8); c.light(60, 40, -40, 0xff6a28, 2600, 8);
      double[] moon = norm(v(-.62, .62, -1));
      c.heaven = d -> {
         double q = cloud(d, 1.4, 6), low = Math.exp(-Math.max(0, d[1]) * 5), m = dot(norm(d), moon), disc = m > .9988 ? 1.5 : Math.max(0, m - .985) * 9;
         return v(.02 + .035 * q + .52 * low * (.5 + q) + disc, .03 + .045 * q + .2 * low * (.4 + q) + disc, .075 + .09 * q + .06 * low + disc * 1.05);
      };
      c.eye = v(-3.8, 3.4, 37); c.look = v(1.2, 9.4, -4); c.fov = 74; c.ambient = v(.07, .075, .11); c.fog = v(.05, .035, .04); c.fogDepth = 230; c.exposure = 1.2;
      double s = Double.parseDouble(args[1]);
      c.render(new File(args[0], "c3-siege-of-nowhere.png"), (int) (1600 * s), (int) (1000 * s), Integer.parseInt(args[2]));
   }
}
