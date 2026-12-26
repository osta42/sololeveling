import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Concept art for gate e3, The Tollbridge (docs/gates/e3-tollbridge.md): a stone bridge over a gorge full of mist, and the
 * keeper who has grown into it. The figures are those of GateE3Shapes, number for number. Uses BossConcept's ray tracer.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptE3.java
 * java -cp <tmp> GateConceptE3 docs/shots/gates/worlds/e3-tollbridge.png <scale> <samples>
 */
public class GateConceptE3 extends GateConcept {
   static final int COLLAR = 14;
   static final Mat HEWN = mat(ROCK, 0, .15, 0x9a978a, 0x8d8a7e, 0xa7a496), HEWND = mat(ROCK, 0, .15, 0x77756c, 0x6b6961, 0x838178), HEWNL = mat(ROCK, 0, .15, 0xb4b0a0, 0xa8a495, 0xc0bcac), DARKS = mat(ROCK, 0, .1, 0x3c3c3a, 0x343433, 0x454543),
      MOSS = mat(CLOTH, 0, .02, 0x6b8a3e, 0x5f7d36, 0x789848), MOSSD = mat(CLOTH, 0, .02, 0x4a6630, 0x415a2a, 0x547238), VERM = mat(CLOTH, 0, .1, 0xe2492f, 0xd43f27, 0xec5a3e), CHALK = mat(CLOTH, 0, .1, 0xece6d8, 0xe0d9ca, 0xf5f0e4),
      COIN = mat(METAL, .5, .9, 0xffc83c, 0xf0b42c, 0xffd965), COINL = mat(GLOW, 2.4, 0, 0xffd45c), WOODB = mat(PLANK, 0, .1, 0x5a3f28, 0x4e3622, 0x66492f), WOODL = mat(PLANK, 0, .1, 0x9a7448, 0x8c693f, 0xa88052), BANDI = mat(METAL, 0, .5, 0x3f4247, 0x36393e, 0x494c52),
      NEEDLE = mat(CLOTH, 0, .02, 0x3f6b48, 0x376040, 0x4a7852), GUT = mat(ROCK, 0, .5, 0x565c5e, 0x4c5254, 0x626869), GUTD = mat(ROCK, 0, .5, 0x3a4042, 0x33383a, 0x434a4c), VERDI = mat(CLOTH, 0, .4, 0x5f9a78, 0x54896a, 0x6cab87), WATER = mat(CRYSTAL, .3, .9, 0x9cd4d0, 0xaee0dc),
      QUARTZ = mat(CLOTH, .05, .3, 0xeeeae2, 0xe2ddd4, 0xf6f3ec), SETTA = mat(ROCK, 0, .2, 0x83868a, 0x777a7e, 0x909397), SETTB = mat(ROCK, 0, .2, 0x64676c, 0x595c61, 0x707378), SETTC = mat(ROCK, 0, .2, 0xa19a8c, 0x958e80, 0xaea799), EMBERE = mat(GLOW, 3, 0, 0xffc04a),
      FARS = mat(ROCK, 0, 0, 0x8ea099, 0x86988f, 0x96a8a1), FARM = mat(ROCK, 0, 0, 0x7f9484, 0x778b7b), BIRDW = mat(CLOTH, .1, 0, 0xf0f2ee), BIRDG = mat(CLOTH, .05, 0, 0x5a6468), FLAME = mat(GLOW, 5, 0, 0xffc060), WAXC = mat(CLOTH, .1, .2, 0xf0e4c4), IRONP = mat(METAL, 0, .4, 0x55585e, 0x4b4e54), CLAYP = mat(CLOTH, 0, .1, 0xb0623c, 0xa25834),
      LEATH = mat(CLOTH, 0, .15, 0x6a4126, 0x5e3920, 0x774b2d);
   static final Mat MISTM = mat(GLOW, .62, 0, 0xb9cec0), MISTL = mat(GLOW, .68, 0, 0xc3d6c9), CLIFF = mat(ROCK, 0, .1, 0x74756f, 0x7f817a, 0x696a65), CLIFFD = mat(ROCK, 0, .1, 0x5d605b, 0x545752), CLIFFG = mat(CLOTH, 0, .02, 0x5f7a48, 0x547040), ROOFT = mat(ROCK, 0, .3, 0x3c4147, 0x343940, 0x454b52), PAVE = mat(ROCK, 0, .55, 0x7b7e80, 0x6f7274, 0x888b8d), PAVEM = mat(ROCK, 0, .25, 0x626c50, 0x596347, 0x6c765a), TRACK = mat(ROCK, 0, .7, 0x8f9496, 0x868b8d), WALLB = mat(ROCK, 0, .2, 0x77776f, 0x6c6c65, 0x84847b), LAMPG = mat(GLOW, 4, 0, 0xffc070), PALE = mat(GLOW, .8, 0, 0xffd89a), FALLW = mat(CLOTH, .35, .2, 0xf0f8f5, 0xdcebe7);

   // ---------------------------------------------------------------- bones, so that the figure here is the game's own

   private final Map<String, double[]> joints = new HashMap<>();
   private final Map<String, String> parents = new HashMap<>();
   final Map<String, double[]> pose = new HashMap<>();
   private String now = "";

   void bone(String name, String parent, double[] pivot) {
      if (!joints.containsKey(name)) { joints.put(name, pivot); parents.put(name, parent); }
      now = name;
   }

   static double[] spin(double[] p, double[] deg) {
      double x = p[0], y = p[1], z = p[2], a = Math.toRadians(deg[0]), b = Math.toRadians(deg[1]), c = Math.toRadians(deg[2]), t;
      t = x * Math.cos(c) - y * Math.sin(c); y = x * Math.sin(c) + y * Math.cos(c); x = t;
      t = y * Math.cos(a) - z * Math.sin(a); z = y * Math.sin(a) + z * Math.cos(a); y = t;
      t = x * Math.cos(b) + z * Math.sin(b); z = -x * Math.sin(b) + z * Math.cos(b); x = t;
      return v(x, y, z);
   }

   @Override
   double[] w(double[] p) {
      for (String b = now; b != null && joints.containsKey(b); b = parents.get(b)) {
         double[] d = pose.get(b), o = joints.get(b);
         if (d != null) { double[] q = spin(sub(p, o), d); p = v(q[0] + o[0], q[1] + o[1], q[2] + o[2]); }
      }
      return super.w(p);
   }

   @Override
   double[] dir(double x, double y, double z) {
      double[] p = v(x, y, z);
      for (String b = now; b != null && joints.containsKey(b); b = parents.get(b)) if (pose.get(b) != null) p = spin(p, pose.get(b));
      return super.dir(p[0], p[1], p[2]);
   }

   void still() { now = ""; joints.clear(); parents.clear(); pose.clear(); blocksAt(0, 0, 0, 0); }

   void hide(String... names) { for (String n : names) gone.add(n); }

   private final java.util.Set<String> gone = new java.util.HashSet<>();

   private boolean hidden() {
      for (String b = now; b != null; b = parents.get(b)) if (gone.contains(b)) return true;
      return false;
   }

   @Override
   void raw(double[] c, double[] ax, double[] ay, double[] az, double hx, double hy, double hz, Mat m) {
      if (!hidden()) super.raw(c, ax, ay, az, hx, hy, hz, m);
   }

   static Mat hewn(int i, int k, int seed) {
      double h = hash(i, k, seed);
      return h > .8 ? HEWNL : h < .24 ? HEWND : HEWN;
   }

   void stone(double x, double y, double z, double w, double h, double d, double turn, double tilt, Mat m) {
      double c = Math.cos(turn), s = Math.sin(turn), u = Math.sin(tilt) * h / 2, e = Math.cos(tilt) * h / 2;
      bar(v(x - s * u, y - e, z - c * u), v(x + s * u, y + e, z + c * u), v(c, 0, -s), w, d, m);
   }

   void toll() {
      // the setts he has pushed up round himself
      for (int i = 0; i < COLLAR; i++) {
         double a = Math.PI * 2 * i / COLLAR, c = Math.cos(a), s = Math.sin(a), r = 21.5 + 2.2 * hash(i, 1, 3);
         bone("sett" + i, null, v(s * r, 0, c * r));
         stone(s * r, 1.6, c * r, 8.4, 6.4, 3.6, a, -.75 + .3 * hash(i, 2, 3), i % 3 == 0 ? SETTC : i % 3 == 1 ? SETTA : SETTB);
         stone(s * (r + 4.6), .6, c * (r + 4.6), 6, 4, 3, a + .3, -1.15, i % 2 == 0 ? SETTB : SETTA);
      }
      bone("trunk", null, v(0, 4, 0));
      // his body: seven courses of masonry, like a pier that has been leaned on
      double[][] girth = {{15.4, -14}, {16.6, -6}, {17.6, 2}, {18, 10}, {17.6, 18}, {16.6, 26}, {14.4, 33}, {10, 39}};
      disc(v(0, 8, 0), v(0, 1, 0), 14.4, 44, 6, DARKS);
      disc(v(0, 34, -1), v(0, 1, 0), 11.5, 8, 6, DARKS);
      for (int k = 0; k + 1 < girth.length; k++) {
         int n = 11;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + (k & 1) * .5) / n, c = Math.cos(a), s = Math.sin(a), out = .8 * hash(i, k, 5) - .3, r0 = girth[k][0] + out, r1 = girth[k + 1][0] + out;
            bar(v(s * r0, girth[k][1] + .3, c * r0 * .8), v(s * r1, girth[k + 1][1] - .3, c * r1 * .8), v(c, 0, -s), 2 * Math.PI * Math.max(r0, r1) / n * .9, 5, hewn(i, k, 6));
         }
      }
      for (int i = 0; i < 13; i++) {
         // moss runs down from his shoulders
         double a = i * 2.39996, c = Math.cos(a), s = Math.sin(a), y = 34 - 5 * hash(i, 1, 8), l = 6 + 11 * hash(i, 2, 8);
         bar(v(s * 16.6, y, c * 13.6), v(s * 19, y - l, c * 15.8), v(c, 0, -s), 3.4 + 2.4 * hash(i, 3, 8), 1.4, i % 3 == 0 ? MOSSD : MOSS);
      }
      // the shoulders, two worn capitals
      for (int q = -1; q <= 1; q += 2) {
         stone(q * 16, 36, -1, 13, 11, 15, .1 * q, .1, HEWN);
         stone(q * 16.6, 42.6, -1.4, 11, 3, 13, .2 * q, .06, HEWNL);
         stone(q * 12, 30, 9, 8, 7, 6, .3 * q, .2, HEWND);
      }
      // what has grown on his back: a piece of the bridge itself
      bone("back", "trunk", v(0, 36, -8));
      for (int i = -3; i <= 3; i++) {
         double y = 46.6 - i * i * .85;
         stone(i * 6.4, y, -9, 6.2, 5, 13, 0, 0, hewn(i, 1, 9));
         stone(i * 6.4, y + 3.2, -9, 6, 1.6, 12.4, 0, 0, i % 2 == 0 ? SETTA : SETTC);
         stone(i * 6.4, y - 5, -9.6, 6, 5.4, 10, 0, .06 * i, hewn(i, 2, 9));
         stone(i * 6.2, y - 11.4, -11, 6, 7.4, 7, 0, .12, hewn(i, 3, 9));
         if (i != 1) {
            stone(i * 6.4, y + 6.4, -14.6, 6, 5.4, 2.8, 0, -.05, hewn(i, 4, 9));
            stone(i * 6.4, y + 9.6, -14.6, 6.4, 1.6, 4, 0, -.05, HEWNL);
         }
      }
      for (int q = -1; q <= 1; q += 2) {
         stone(q * 21, 45, -13.6, 5.6, 15, 5.6, .12 * q, 0, HEWNL);
         stone(q * 21, 53, -13.6, 7, 1.8, 7, .12 * q, 0, HEWN);
      }
      for (int i = 0; i < 9; i++) bar(v(-19 + i * 4.8, 48.6 - 5 * hash(i, 1, 12), -15.8), v(-19 + i * 4.8, 36 - 8 * hash(i, 2, 12), -17), v(1, 0, 0), 2.6, 1, i % 2 == 0 ? MOSS : MOSSD);
      // a crooked lamp, still burning
      limb(v(21, 53, -13.6), v(18.6, 62, -12.4), 1.6, BANDI); limb(v(18.6, 62, -12.4), v(14.4, 63, -9.6), 1.4, BANDI);
      bone("lamp", "back", v(14.4, 62.6, -9.6));
      box(12.4, 56, -11.6, 16.4, 61, -7.6, COINL); box(12, 61, -12, 16.8, 62.2, -7.2, BANDI); box(12, 55, -12, 16.8, 56, -7.2, BANDI);
      for (int k = 0; k < 4; k++) { double x = k < 2 ? 12.3 : 16.5, z = k % 2 == 0 ? -11.7 : -7.5; box(x - .5, 56, z - .5, x + .5, 61, z + .5, BANDI); }
      // and a small pine
      bone("pine", "back", v(-15, 48, -8));
      limb(v(-15, 46, -8), v(-16, 60, -8.6), 1.6, WOODB);
      for (int k = 0; k < 4; k++) for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * (i + k * .5) / 6, r = 7.4 - k * 1.6, y = 52 + k * 3.6; bar(v(-15.6 - k * .15, y + 1.6, -8.4), v(-15.6 + Math.sin(a) * r, y - 1.6, -8.4 + Math.cos(a) * r), v(Math.cos(a), 0, -Math.sin(a)), 4.2 - k * .7, 1.1, k % 2 == 0 ? NEEDLE : MOSSD); }
      shard(v(-16, 62, -8.6), v(-16.2, 68, -8.8), 2, NEEDLE);
      // the toll box on its chain
      bone("box", "trunk", v(0, 32, 13));
      for (int q = -1; q <= 1; q += 2) for (int i = 0; i < 5; i++) { double t = i / 5.0; limb(v(q * (12 - 7.4 * t), 38 - 13 * t, 9 + 7 * t), v(q * (12 - 7.4 * (t + .17)), 38 - 13 * (t + .17), 9 + 7 * (t + .17)), i % 2 == 0 ? 1.7 : 1.2, BANDI); }
      box(-6, 14, 14.4, 6, 24, 21, WOODB); box(-6.6, 23.4, 14, 6.6, 25.6, 21.6, WOODL);
      for (int q = -1; q <= 1; q++) box(q * 4.6 - .9, 13.6, 14, q * 4.6 + .9, 24, 21.6, BANDI);
      box(-2.6, 25.5, 17, 2.6, 25.9, 18.4, DARKS); disc(v(0, 19, 21.6), v(0, 0, 1), 2, 1, 6, COIN);
      // the head, sunk between the shoulders
      bone("head", "trunk", v(0, 36, 7));
      stone(0, 40, 11, 17, 13, 13, 0, .04, HEWN);
      stone(0, 46.8, 10.4, 15, 3.4, 12, 0, .08, HEWNL);
      stone(0, 49, 9, 11, 2.2, 9, .1, .1, MOSS); stone(-5, 47.6, 15, 6, 2, 4, .2, .3, MOSS);
      for (int q = -1; q <= 1; q += 2) {
         stone(q * 4.9, 45.2, 17.8, 8.6, 3.6, 4.6, 0, .25, HEWND);
         disc(v(q * 4.6, 41.4, 17.7), v(q * .08, 0, 1), 3.4, 1, 7, DARKS);
         disc(v(q * 4.6, 41.4, 18.3), v(q * .08, 0, 1), 2.7, 1, 7, COIN); disc(v(q * 4.6, 41.4, 18.8), v(q * .08, 0, 1), 1.6, .6, 6, COINL);
         stone(q * 9.8, 41, 9, 3.4, 8, 6, .5 * q, .2, HEWND);
         bar(v(q * 8.6, 36, 16), v(q * 9.4, 27 - q, 17), v(1, 0, 0), 3, 1.4, MOSS);
      }
      // a corbel for a nose
      stone(0, 39.4, 19.4, 5, 4, 5.4, 0, .1, HEWNL); stone(0, 37.4, 18.8, 4, 2.4, 3.6, 0, 0, HEWN);
      box(-6.8, 33.8, 13, 6.8, 36, 17.7, DARKS);
      bone("jaw", "head", v(0, 34.6, 9));
      stone(0, 31.6, 12, 15.4, 4.6, 12.4, 0, 0, HEWND);
      for (int i = -2; i <= 2; i++) stone(i * 2.9, 34.4 + (i & 1), 17, 2.3, 3, 2, 0, 0, i == 1 ? COIN : HEWNL);
      for (int i = -3; i <= 3; i++) bar(v(i * 2, 30, 17.2), v(i * 2.2, 23 - 3 * hash(i, 1, 13) + Math.abs(i), 19.4), v(1, 0, 0), 2, 1.2, i % 2 == 0 ? MOSS : MOSSD);
      arm(1);
      arm(-1);
   }

   void arm(int q) {
      String side = q > 0 ? "L" : "R";
      bone("arm" + side, "trunk", v(q * 19, 36, 0));
      for (int i = 0; i < 3; i++) {
         double t = i / 3.0;
         stone(q * (21 + 7 * t), 32.6 - 13.5 * t, -.6 - 1.2 * t, 10.6 - i * .4, 6, 11 - i * .4, .15 * q * i, .1 * i, hewn(i, q, 15));
      }
      bone("fore" + side, "arm" + side, v(q * 27, 19, -2));
      double[] e = v(q * 27, 18, -2), w = v(q * 26, 8.4, 13);
      for (int i = 0; i < 4; i++) {
         double[] a = mix(e, w, i / 4.0 + .01), b = mix(e, w, (i + 1) / 4.0 - .01);
         bar(a, b, v(1, 0, 0), 11.4 + i * .5, 11 + i * .4, q < 0 && i == 1 ? VERM : q < 0 && i == 2 ? CHALK : hewn(i, q, 16));
      }
      bar(v(q * 30, 21, -5), v(q * 31, 11, 8), v(0, 0, 1), 5, 1.4, MOSS);
      if (q < 0) {
         // the stump of an older bar, chained to him
         for (int i = 0; i < 3; i++) bar(v(-33.4, 25 - i * 5.4, -9 + i * 5.6), v(-33.4, 20 - i * 5.4, -3.6 + i * 5.6), v(1, 0, 0), 2.8, 2.8, i % 2 == 0 ? VERM : CHALK);
      }
      bone("hand" + side, "fore" + side, w);
      stone(q * 26, 5.4, 18, 14.4, 6, 11.4, 0, .1, HEWN);
      stone(q * 26, 8.8, 17.4, 11, 1.8, 8.4, 0, .1, HEWNL);
      for (int i = 0; i < 4; i++) {
         double x = q * 26 + (i - 1.5) * 3.7;
         stone(x, 4.8, 25.4, 3.3, 4, 5.4, (i - 1.5) * .06, .1, hewn(i, q, 17));
         stone(x + (i - 1.5) * .5, 3, 30, 3, 3.4, 4.8, (i - 1.5) * .1, .3, i % 2 == 0 ? HEWND : HEWN);
      }
      stone(q * 17.6, 4.4, 20, 4, 4, 7.6, -.5 * q, .1, HEWND);
   }

   void sett() {
      bone("body", null, v(0, 8, 0));
      box(-5, 4.4, -8, 5, 10, 7, DARKS);
      for (int row = 0; row < 5; row++) for (int i = -1; i <= 1; i++) {
         double z = -8.4 + row * 3.7, rise = 1.2 * Math.sin((row + .6) * .62);
         stone(i * 4.5, 10.4 + rise - Math.abs(i) * 1.6, z, 4.2, 2.6, 4.1, 0, 0, (row + i & 1) == 0 ? SETTA : (row * 3 + i) % 4 == 0 ? SETTC : SETTB);
         if (i != 0) box(i * 6.4 - 1.2, 4 + .6 * hash(row, i, 21), z - 1.9, i * 6.4 + 1.2, 8.8 + rise * .6, z + 1.9, (row + i & 1) == 0 ? SETTB : SETTA);
      }
      stone(2.6, 12.9, -1.2, 5.4, 1, 5.2, .2, 0, MOSS); stone(-2, 12.6, 3.2, 4, 1, 3.4, -.3, 0, MOSSD);
      bone("tail", "body", v(0, 9, -9));
      stone(0, 8.6, -12, 3.6, 2, 5.6, 0, 0, SETTB); stone(0, 8.4, -15.6, 2.4, 1.6, 3, 0, 0, SETTC);
      bone("head", "body", v(0, 8.4, 6));
      box(-4, 4.8, 6, 4, 11.4, 12, SETTB); box(-3, 4.6, 12, 3, 9, 16, SETTB); box(-1.4, 9, 5.8, 1.4, 11.8, 12.4, QUARTZ); box(-1.2, 7, 12, 1.2, 9.4, 16.4, QUARTZ);
      box(-1.4, 6.4, 16, 1.4, 8.6, 17.4, DARKS);
      for (int q = -1; q <= 1; q += 2) { box(q * 3.4 - .8, 8.4, 11.4, q * 3.4 + .8, 9.8, 12.5, EMBERE); box(q * 3.8 - 1.2, 11, 7, q * 3.8 + 1.2, 13.2, 9, SETTC); box(q * 4.1 - .3, 6, 7, q * 4.1 + .3, 8, 14, QUARTZ); }
      bone("jaw", "head", v(0, 5, 8));
      box(-2.6, 3.4, 9, 2.6, 4.7, 15.4, DARKS); for (int q = -1; q <= 1; q += 2) box(q * 1.9 - .4, 4.6, 14.4, q * 1.9 + .4, 5.8, 15.3, QUARTZ);
      for (int i = 0; i < 4; i++) {
         double x = i % 2 == 0 ? 4.6 : -4.6, z = i < 2 ? 4.6 : -5.6;
         bone("leg" + i, "body", v(x, 5.4, z));
         box(x - 1.8, 1.4, z - 1.8, x + 1.8, 5.8, z + 1.8, SETTB); box(x - 2.1, 0, z - 1.8, x + 2.1, 1.6, z + 2.8, DARKS);
         for (int k = -1; k <= 1; k++) box(x + k * 1.3 - .4, 0, z + 2.8, x + k * 1.3 + .4, .9, z + 4.4, QUARTZ);
      }
      bone("ball", null, v(0, 8.4, 0));
      disc(v(0, 8.4, 0), v(1, 0, 0), 6.2, 10, 6, DARKS);
      for (int i = 0; i < 9; i++) for (int k = -1; k <= 1; k++) {
         double a = Math.PI * 2 * (i + (k & 1) * .5) / 9, c = Math.cos(a), s = Math.sin(a), r = k == 0 ? 7.2 : 6;
         bar(v(k * 5 - 2.4, 8.4 + c * r, s * r), v(k * 5 + 2.4, 8.4 + c * (k == 0 ? r : r - k), s * (k == 0 ? r : r - k)), v(0, -s, c), 4.7, 2.4, k == 0 && i % 9 < 2 ? QUARTZ : (i + k & 1) == 0 ? SETTA : (i * 5 + k) % 7 == 0 ? MOSS : SETTB);
      }
      bone("heap", null, v(0, 0, 0));
      for (int i = 0; i < 17; i++) {
         double a = i * 2.39996, r = i < 9 ? 8.4 : i < 14 ? 4.6 : 1.4, y = i < 9 ? 1.4 : i < 14 ? 4 : 6.4;
         stone(Math.sin(a) * r, y, Math.cos(a) * r, 5, 2.8, 4.6, a, .25 * hash(i, 1, 23), i % 5 == 4 ? SETTC : i % 2 == 0 ? SETTA : SETTB);
      }
      stone(1, 8, 0, 4.4, 1, 4, .3, .1, MOSS);
   }

   void gutterling() {
      bone("body", null, v(0, 6, -1));
      limb(v(0, 5, -3), v(0, 14, 1.6), 7.4, GUT); box(-4.6, 2.6, -6, 4.6, 8, 1, GUT); bar(v(0, 6, 1), v(0, 14.6, 4.6), v(1, 0, 0), 6, 2, GUTD);
      for (int i = 0; i < 5; i++) stone(0, 6 + i * 2.5, -6.2 + i * 1.3, 2.2, 2.6, 2.4, 0, .5, GUTD);
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         bone("leg" + side, "body", v(q * 4, 5, -2));
         limb(v(q * 4.6, 5, -3.4), v(q * 5.6, 6.4, 3), 3.8, GUT); limb(v(q * 5.6, 6.2, 3), v(q * 5, 1, .6), 2.6, GUTD);
         for (int k = -1; k <= 1; k++) limb(v(q * 5 + k * 1.2, .7, .8), v(q * 5 + k * 1.9, .6, 4.6), 1.2, GUTD);
         bone("arm" + side, "body", v(q * 3.6, 12.6, 2.4));
         limb(v(q * 3.8, 12.6, 2.4), v(q * 4.6, 7, 4), 2.4, GUT); limb(v(q * 4.6, 7, 4), v(q * 2.6, 1.2, 5.6), 2, GUTD);
         for (int k = -1; k <= 1; k++) limb(v(q * 2.6 + k, 1, 5.8), v(q * 2.6 + k * 1.5, .5, 8.6), 1, GUTD);
         bone("wing" + side, "body", v(q * 2.6, 13.4, -1.4));
         double[] sh = v(q * 2.6, 13.4, -1.4), el = v(q * 10, 21, -4.4);
         limb(sh, el, 2, GUTD);
         double[][] tips = {{16, 26}, {19, 18}, {16, 10}};
         bar(mix(sh, el, .15), v(q * 7.4, 7.4, -4.6), v(1, 0, 0), 5.4, .9, GUT); bar(mix(sh, el, .62), v(q * 11, 9.4, -5), v(1, 0, 0), 5.2, .9, GUT);
         bone("tip" + side, "wing" + side, el);
         for (int k = 0; k < 3; k++) {
            double[] t = v(q * tips[k][0], tips[k][1], -5.4);
            limb(el, t, 1.3, GUTD);
            if (k < 2) { double[] n = v(q * tips[k + 1][0], tips[k + 1][1], -5.4); for (int j = 1; j <= 3; j++) { double[] a = mix(el, t, j / 3.2), b = mix(el, n, j / 3.2); bar(a, b, norm(sub(t, el)), 3.7, .8, j == 3 ? VERDI : GUT); } }
         }
         shard(el, v(q * 10.6, 24.6, -4.6), 1.4, GUTD);
      }
      bone("tail", "body", v(0, 5, -6));
      limb(v(0, 5, -5), v(1, 3, -10), 2.6, GUT); limb(v(1, 3, -10), v(4, 4, -13.6), 2, GUTD); shard(v(4, 4, -13.6), v(7.6, 8, -14.6), 2.6, GUTD);
      bone("neck", "body", v(0, 14, 2));
      limb(v(0, 13.4, 1.6), v(0, 18, 5.4), 4.6, GUT); limb(v(0, 17.6, 5), v(0, 19.4, 9.6), 4.4, GUTD);
      bar(v(0, 15.4, 6.8), v(0, 18, 10), v(1, 0, 0), 2.6, 1.2, VERDI); bar(v(0, 11, 5.6), v(0, 15.6, 6.8), v(1, 0, 0), 2.2, 1, VERDI);
      bone("head", "neck", v(0, 19.4, 9));
      box(-3.4, 17.4, 8.6, 3.4, 22.8, 13.4, GUT); ring(v(0, 19.4, 14.6), v(0, 0, 1), 2.7, 1.6, 3.4, 8, GUTD, 0); disc(v(0, 19.4, 13.6), v(0, 0, 1), 2.2, .8, 5, DARKS);
      for (int q = -1; q <= 1; q += 2) { disc(v(q * 2.2, 22.2, 12.8), v(q * .5, .25, 1), 1.2, 1, 5, EMBERE); shard(v(q * 2.8, 22, 10), v(q * 5.6, 27, 6.4), 2, GUTD); box(q * 2.2 - 1.5, 23, 11.8, q * 2.2 + 1.5, 24, 14.2, GUTD); }
      bone("drip", "head", v(0, 17, 15.4));
      box(-.5, 15.4, 15, .5, 17, 16, WATER);
   }

   void tollbar() {
      box(-3, 0, -3, 3, 22, 3, WOODB); box(-3.6, 21, -3.6, 3.6, 23, 3.6, BANDI); box(-3.6, 8, -3.6, 3.6, 10, 3.6, BANDI);
      bone("pole", null, v(0, 17, 0));
      for (int i = 0; i < 12; i++) box(-6 - i * 14, 15.4, 3.4, -6 - (i + 1) * 14, 18.8, 6.8, i % 2 == 0 ? VERM : CHALK);
      box(-6, 15.4, 3.4, 16, 18.8, 6.8, WOODB); box(13, 11, 1, 23, 22, 9, DARKS); box(12.6, 15.8, .8, 23.4, 17.8, 9.4, BANDI);
      disc(v(0, 17, 7), v(0, 0, 1), 3, 1.4, 6, BANDI);
      for (int i = 0; i < 9; i++) limb(v(-24 - i * 16, 15.4, 5), v(-24 - i * 16, 10.6, 5), .8, BANDI);
   }

   void cart(int n, double x, double z, double turn) {
      at(x, 0, z, turn, 1);
      bone("cart" + n, null, v(0, 0, 0));
      for (int i = 0; i < 6; i++) { box(-9.6, i * 4, -18, -8, i * 4 + 3.6, 18, i % 2 == 0 ? WOODB : WOODL); box(-8, .4, -17 + i * 6, 8, 2, -12 + i * 6, WOODB); }
      for (int q = -1; q <= 1; q += 2) { box(-8, 0, q * 17 - 1, 8, 22, q * 17 + 1, WOODB); limb(v(-9, 8 + q * 6, 18), v(-10, 5 + q * 7, 42), 2.4, WOODL); }
      limb(v(-9, 12, -4), v(-17, 12, -4), 2, BANDI);
      for (int i = 0; i < 5; i++) stone(14 + 7 * hash(i, n, 41), 2.4, -14 + i * 7, 6, 4.8, 6, i, .2, i % 2 == 0 ? SETTC : CLAYP);
      bone("wheel" + n, "cart" + n, v(-15, 12, -4));
      ring(v(-15, 12, -4), v(1, 0, 0), 10.6, 2, 2.4, 12, WOODB, 0); ring(v(-15, 12, -4), v(1, 0, 0), 11.8, .8, 2, 12, BANDI, 0); disc(v(-15, 12, -4), v(1, 0, 0), 2.6, 3.4, 6, BANDI);
      for (int i = 0; i < 4; i++) { double a = Math.PI * i / 4; limb(v(-15, 12 + Math.cos(a) * 10, -4 + Math.sin(a) * 10), v(-15, 12 - Math.cos(a) * 10, -4 - Math.sin(a) * 10), 1.4, WOODL); }
   }

   // ---------------------------------------------------------------- the place

   static double edge(int x) { return Math.abs(x); }

   Mat paving(int x, int z) { return Math.abs(Math.abs(x) - 2) < 1 && hash(x, 3, z) > .12 ? TRACK : hash(x, 5, z) + .5 * n2(x + 40, z + 40, 3.4, 6) > 1.12 ? PAVEM : PAVE; }

   Mat wallOf(int x, int y, int z) { double h = hash(x, y, z); return h > .9 && n2(x + z, y + 60, 5, 8) > .45 ? PAVEM : h > .66 ? HEWND : WALLB; }

   void bridge() {
      for (int z = -13; z <= 40; z++) for (int x = -6; x <= 6; x++) {
         set(x, -1, z, Math.abs(x) == 6 ? wallOf(x, -1, z) : paving(x, z));
         double r = 7.4, m = z > 14 ? 21 : 6, q = z >= -4 && z <= 2 || z >= 12 && z <= 15 ? -1 : 1, low = q < 0 ? -44 : -3 - (r - Math.sqrt(Math.max(0, r * r - (z - m) * (z - m))));
         for (int y = -2; y >= Math.max(-9, low); y--) if (Math.abs(x) == 6 || y > -4) set(x, y, z, wallOf(x, y, z));
      }
      for (int pier : new int[] {13, -1}) for (int x = -9; x <= 9; x++) for (int z = pier - 2; z <= pier + 2; z++) {
         if (Math.abs(x) > 6) set(x, -1, z, Math.abs(z - pier) == 2 || Math.abs(x) == 9 ? wallOf(x, 1, z) : paving(x, z));
         for (int y = -2; y >= -30; y--) if ((Math.abs(x) >= 7 || Math.abs(z - pier) == 2) && Math.abs(x) <= 9 - (y < -4 ? 1 : 0)) set(x, y, z, wallOf(x, y, z));
         if (Math.abs(x) == 9 || Math.abs(x) > 6 && Math.abs(z - pier) == 2) set(x, 0, z, wallOf(x, 2, z));
      }
      for (int s = -1; s <= 1; s += 2) for (int z = -13; z <= 40; z++) {
         boolean refuge = Math.abs(z - 13) < 2 || Math.abs(z + 1) < 2;
         if (refuge) continue;
         boolean post = z % 6 == 4 || z % 6 == -2;
         if (post) { set(s * 6, 0, z, HEWNL); set(s * 6, 1, z, HEWN); part(s * 6 - .62, 1.98, z - .62, s * 6 + .62, 2.16, z + .62, HEWNL); }
         else if (!(s > 0 && z >= 5 && z <= 9)) { set(s * 6, 0, z, wallOf(s * 6, 3, z)); }
      }
      // the square, on one great pier
      for (int x = -11; x <= 11; x++) for (int z = -34; z <= -14; z++) {
         set(x, -1, z, Math.abs(x) == 11 ? wallOf(x, 1, z) : paving(x + 1, z));
         if (Math.abs(x) == 11 || z == -14) for (int y = -2; y >= -34; y--) set(x, y, z, wallOf(x, y, z));
         if ((Math.abs(x) == 11 || z == -14 && Math.abs(x) > 6) && Math.abs(x + z) % 7 != 0) set(x, 0, z, wallOf(x, 4, z));
      }
   }

   void tower() {
      for (int y = 0; y <= 24; y++) for (int x = -8; x <= 8; x++) for (int z = -43; z <= -35; z++) {
         boolean wide = y > 15; int w = wide ? 8 : 7;
         if (Math.abs(x) > w || Math.abs(x) < w && z != -35 && z != -43 && y != 24) continue;
         if (z == -35 && Math.abs(x) <= 3 && y <= 6 - Math.max(0, Math.abs(x) - 1)) continue;
         boolean window = z == -35 && Math.abs(x) == 3 && (y == 9 || y == 10 || y == 18 || y == 19);
         set(x, y, z, window ? PALE : y % 8 == 7 ? HEWNL : wallOf(x, y, z));
      }
      for (int s = -1; s <= 1; s += 2) for (int y = 13; y <= 28; y++) for (int x = 0; x < 4; x++) for (int z = 0; z < 4; z++) if (y > 15 || x + z < y - 11) set(s * (6 + x), y, -36 + z, wallOf(x + s, y, z));
      for (int i = 0; i < 12; i++) for (int x = -9 + i * 3 / 4; x <= 9 - i * 3 / 4; x++) for (int z = -44 + i / 2; z <= -34 - i / 2; z++) set(x, 25 + i, z, ROOFT);
      for (int s = -1; s <= 1; s += 2) { at(s * 8, 29, -34, 0, 16); for (int i = 0; i < 6; i++) disc(v(0, i * .9, 0), v(0, 1, 0), 2.7 - i * .46, 1, 6, ROOFT); limb(v(0, 5, 0), v(0, 7.4, 0), .14, BANDI); blocksAt(0, 0, 0, 0); }
      for (int i = -3; i <= 3; i++) part(i - .08, 0, -36, i + .08, 6, -35.8, BANDI);
      for (int k = 0; k < 6; k++) part(-3.4, k + .4, -36, 3.4, k + .52, -35.8, BANDI);
      // the hand over the door, and the banners
      at(0, 9.2, -34.3, 0, 1.9);
      stone(0, 3, 1, 26, 3, 8, 0, 0, HEWNL); stone(0, 11, 2, 16, 14, 6, 0, .1, HEWNL);
      for (int i = 0; i < 4; i++) { double x = (i - 1.5) * 4.2, l = i == 0 || i == 3 ? 8 : 10.4; bar(v(x, 17.6, 2.6), v(x * 1.18, 17.6 + l * .6, 4), v(1, 0, 0), 3.6, 4, HEWN); bar(v(x * 1.18, 17.6 + l * .6, 4), v(x * 1.26, 17.6 + l, 7), v(1, 0, 0), 3.3, 3.6, HEWNL); }
      bar(v(-8, 8, 3), v(-13.6, 14, 6), v(0, 0, 1), 4.6, 4.4, HEWN); disc(v(0, 11.6, 6.4), v(0, .1, 1), 5.4, 1.6, 10, COIN); disc(v(0, 11.6, 7), v(0, .1, 1), 3.2, 1.6, 8, COINL);
      blocksAt(0, 0, 0, 0);
      for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 10; k++) { double z = -34 + .22 * Math.sin(k * .8 + s), z1 = -34 + .22 * Math.sin((k + 1) * .8 + s); bar(v(s * 5.7, 12.4 - k, z), v(s * 5.7, 11.4 - k, z1), v(1, 0, 0), 1.7, .1, VERM); for (int q = -1; q <= 1; q += 2) bar(v(s * 5.7 + q * .75, 12.4 - k, z + .02), v(s * 5.7 + q * .75, 11.4 - k, z1 + .02), v(1, 0, 0), .18, .14, CHALK); if (k == 3) disc(v(s * 5.7, 9, z + .12), v(0, 0, 1), .56, .12, 9, COIN); }
   }

   /** Both walls of the gorge, as steps of rock with pines on them; and the mist, which has a surface like a slow sea. */
   void gorge() {
      for (int side = -1; side <= 1; side += 2) for (int i = -46; i <= 46; i++) {
         if (side > 0) continue;
         double x = i * 5.2;
         if (Math.abs(x) < 9) continue;
         double near = -36 - 5 * hash(i, 1, 71) + 3 * Math.sin(i * .5), top = 3 + Math.abs(i) * .55 + 5 * hash(i, 2, 71);
         for (int k = 0; k < 7; k++) { double y = top - k * 8 - 3 * hash(i, k, 72), z = near + k * .9 + 2 * hash(i, k, 73); part(x - 2.7, y - 9, z - 14, x + 2.7, y, z, hash(i, k, 74) > .76 ? CLIFFG : hash(i, k, 75) > .5 ? CLIFF : CLIFFD); }
         part(x - 2.8, top - .3, near - 26, x + 2.8, top + .5, near + .2, CLIFFG);
         for (int n = 0; n < 4; n++) if (hash(i, n, 76) > .2) pine(x + 4 * hash(i, n, 77) - 2, top, near - 3 - n * 6, 9 + 9 * hash(i, n, 78));
      }
      // up and down the gorge the southern wall comes into the picture too
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 26; i++) {
         double x = s * (58 + i * 7), z = 34 - i * .5 + 5 * hash(i, s, 81), top = 6 + i * .5 + 5 * hash(i, s, 82);
         for (int k = 0; k < 6; k++) part(x - 3.6, top - k * 9 - 9, z - k * .8 - 2 * hash(i, k, 83), x + 3.6, top - k * 9, z + 24, hash(i, k, 84 + s) > .76 ? CLIFFG : hash(i, k, 85) > .5 ? CLIFF : CLIFFD);
         for (int n = 0; n < 3; n++) pine(x + 5 * hash(i, n, 86 + s) - 2, top, z + 2 + n * 6, 9 + 9 * hash(i, n, 87));
      }
      for (double[] f : new double[][] {{-27, -33, 3}, {31, -34, 2.2}, {-66, -31, 5}}) for (int k = 0; k < 6; k++) bar(v(f[0] + (k / 6.0 - .5) * f[2], 9, f[1] - 2), v(f[0] + (k / 6.0 - .5) * f[2] * 1.3, -18, f[1] + 4 + hash(k, 1, 88)), v(1, 0, 0), f[2] / 5.4, .2, FALLW);
      for (int i = -60; i <= 60; i++) for (int k = -20; k <= 14; k++) {
         double x = i * 5, z = k * 5, h = -11.5 + 1.6 * Math.sin(x * .07 + z * .11) + 1.3 * Math.sin(x * .17 - z * .09 + 2);
         disc(v(x + 2 * hash(i, k, 91), h - 2, z), v(.1 * Math.sin(x * .2), 1, .1 * Math.sin(z * .3)), 4.4, 3.4, 5, hash(i, k, 92) > .6 ? MISTL : MISTM);
      }
      box(-420, -17, -200, 420, -13, 120, MISTM);
      // other bridges that have let go
      for (double[] b : new double[][] {{-62, 26, -36}, {74, 24, -34}, {-118, 20, -36}, {128, 22, -36}}) {
         double x = b[0];
         for (int q = 0; q < 4; q++) { double z = b[2] + q * 6; part(x - 5, -3 - (q % 2) * 2, z, x + 5, -.5, z + 6, FARS); }
         part(x - 5.5, -40, b[2] + 14, x + 5.5, -2, b[2] + 21, FARS); part(x - 5, -4, b[1], x + 5, -.5, b[1] + 16, FARS); part(x - 5.5, -40, b[1] - 1, x + 5.5, -2, b[1] + 6, FARS);
      }
   }

   void pine(double x, double y, double z, double h) {
      limb(v(x, y, z), v(x, y + h, z), .5, WOODB);
      for (int k = 0; k < 5; k++) { double r = (h * .27) * (1 - k * .18), b = y + h * (.16 + k * .165); for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * (i + k * .5) / 6; bar(v(x, b + h * .2, z), v(x + Math.sin(a) * r, b, z + Math.cos(a) * r), v(Math.cos(a), 0, -Math.sin(a)), r * .8, .25, k % 2 == 0 ? NEEDLE : MOSSD); } }
   }

   void lamp(double x, double y, double z) {
      part(x - .2, y, z - .2, x + .2, y + .5, z + .2, LAMPG); part(x - .26, y + .5, z - .26, x + .26, y + .6, z + .26, BANDI); part(x - .26, y - .05, z - .26, x + .26, y + .02, z + .26, BANDI);
      light(x, y + .3, z, 0xffb060, 3.2, .2);
   }

   /** The paving is wet: it shows a little of the sky and of whoever stands on it. */
   @Override
   void shade(double px, double py, double pz, double dx, double dy, double dz, java.util.SplittableRandom rnd, Hit h, Hit sh, double[] out, int depth) {
      super.shade(px, py, pz, dx, dy, dz, rnd, h, sh, out, depth);
      if (depth != 0 || !trace(px, py, pz, dx, dy, dz, 900, false, h) || h.ny < .9 || h.b.m != PAVE && h.b.m != TRACK) return;
      double x = px + dx * h.t, y = py + dy * h.t, z = pz + dz * h.t, f = Math.pow(1 - Math.min(1, Math.abs(dy)), 3), wet = Math.max(0, Math.min(1, 2.2 * n2(x, z, 3.4, 77) - .55)), k = (.05 + .62 * f) * (.25 + .75 * wet), rip = .035 * (1.3 - wet);
      double rx = dx + (rnd.nextDouble() - .5) * rip, rz = dz + (rnd.nextDouble() - .5) * rip, ry = -dy, l = Math.sqrt(rx * rx + ry * ry + rz * rz);
      double[] o = new double[3];
      super.shade(x, y + .02, z, rx / l, ry / l, rz / l, rnd, h, sh, o, 1);
      for (int i = 0; i < 3; i++) out[i] = out[i] * (1 - k) + o[i] * k;
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      GateConceptE3 c = new GateConceptE3();
      c.bridge(); c.tower(); c.gorge();
      // he stands in the bridge to the ribs, and one hand comes along the paving
      c.at(-1.5, 0, 3.6, 36, 1.42);
      c.pose.put("trunk", v(16, 16, 0)); c.pose.put("head", v(-6, -20, 0)); c.pose.put("jaw", v(20, 0, 0));
      c.pose.put("armL", v(-54, 0, 10)); c.pose.put("foreL", v(-12, 0, 0)); c.pose.put("handL", v(-62, 0, 0));
      c.pose.put("armR", v(24, 0, -24)); c.toll(); c.still();
      // a piece of parapet that has held somebody once
      for (int i = 0; i < 3; i++) { c.at(7.2 + i * .5, .1 - i * .9, 5.6 + i * 1.5, 90 + i * 14, 1); c.bar(v(-7, 0, 0), v(7, 3 - i * 5, 0), v(0, 1, 0), 14, 10, i == 1 ? HEWNL : HEWND); }
      for (int i = 0; i < 16; i++) { c.at(6.6 + 2.6 * hash(i, 1, 95), 1.2 - 4 * hash(i, 2, 95), 4.6 + 5.4 * hash(i, 3, 95), 360 * hash(i, 4, 95), 1); c.box(-1.4, 0, -1, 1.2 + hash(i, 5, 95), 2, 1.6, i % 2 == 0 ? HEWN : HEWND); }
      c.blocksAt(0, 0, 0, 0);
      c.at(-2.4, 0, 11.2, 105, 1); c.hide("ball", "heap"); c.sett(); c.still(); c.gone.clear();
      c.at(-6, 2.16, 16, 118, 1.1); c.pose.put("wingL", v(0, 12, 8)); c.pose.put("wingR", v(0, -12, -8)); c.gutterling(); c.still();
      c.at(6, 2.16, -8, -60, 1); c.pose.put("wingL", v(0, 62, -34)); c.pose.put("wingR", v(0, -62, 34)); c.gutterling(); c.still();
      c.at(6, 0, -13.25, 0, 1); c.pose.put("pole", v(0, 0, -72)); c.tollbar(); c.still();
      c.hunterAt(3.5, 0, 9.6, 222);
      c.lamp(-6, 2.16, -13); c.lamp(6, 2.16, 4); c.lamp(-8, .02, 13); c.lamp(-6, 2.16, -2);
      c.sun(-130, 170, 60, 0xf4f3dc, 1.15);
      c.heaven = d -> { double[] a = grade(d[1], 0xccdcd1, 0xa9c0b5, 0x7f9a92, .95); double q = Math.max(0, cloud(d, 1.5, 44) - .4) * 1.1 * Math.min(1, d[1] * 4 + .1), g = Math.exp(-6 * (Math.pow(d[0] + .42, 2) + Math.pow(d[1] - .42, 2))); return v(a[0] * (1 - q) + q * .86 + .22 * g, a[1] * (1 - q) + q * .92 + .2 * g, a[2] * (1 - q) + q * .87 + .12 * g); };
      c.eye = v(11.4, 3.9, 15.8); c.look = v(-.6, 2.7, -1.6); c.fov = 64; c.ambient = v(.42, .5, .46); c.fog = v(.62, .74, .67); c.fogDepth = 230; c.exposure = .86; c.gloss = 0;
      c.render(new File(args[0]), (int) (1600 * scale), (int) (1000 * scale), Integer.parseInt(args[2]));
   }
}
