import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Concept art for gate d7, The Low-Tide Court (docs/gates/d7-low-tide-court.md): a beach the sea has left and never been
 * let back to, a half ring of thrones, and the Barnacle King with his shell open. Uses BossConcept's ray tracer.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptD7.java
 * java -cp <tmp> GateConceptD7 docs/shots/gates/worlds/d7-low-tide-court.png <scale> <samples>
 */
public class GateConceptD7 extends GateConcept {
   static final Mat DRY = mat(ROCK, 0, .05, 0xe0cba0, 0xd8c296, 0xe8d5ae), DAMP = mat(ROCK, 0, .3, 0xb89c74, 0xae926a, 0xc2a67e), POOLB = mat(ROCK, 0, .5, 0x5f8f8c, 0x54827f, 0x6b9c98),
      PLATE = mat(CLOTH, 0, .25, 0xe6dcd2, 0xd8ccc4, 0xf2eae0), PLATEP = mat(CLOTH, 0, .25, 0xb98a9c, 0xa8788c, 0xc89cac), PLATED = mat(CLOTH, 0, .15, 0x7a5a70, 0x6c4e62, 0x88687e), DARKI = mat(CLOTH, 0, 0, 0x2a1c26, 0x221620),
      SHELLA = mat(CLOTH, .03, .3, 0xf0d4bc, 0xe8c8ae, 0xf8e0ca), SHELLB = mat(CLOTH, .03, .3, 0xe39a7c, 0xd88c70, 0xeca88c), SHELLC = mat(CLOTH, .03, .3, 0xc26a5a, 0xb45e50),
      STALK = mat(CLOTH, 0, .4, 0x4a3038, 0x40282f, 0x563a42), LIP = mat(CLOTH, .25, .3, 0xe0762e, 0xd0681f), FLESH = mat(CLOTH, .12, .5, 0xf0b09c, 0xe6a28e, 0xf8bfae), FEATHER = mat(CLOTH, .22, .3, 0xc0562a, 0xac4a22, 0xd06a38), PEARL = mat(GLOW, 2.6, 0, 0xffc8b0), GOLDE = mat(GLOW, 3, 0, 0xffd060),
      ANCH = mat(METAL, 0, .5, 0x5c3f33, 0x50352a, 0x6a4a3c), RUST = mat(METAL, 0, .3, 0x8f5230, 0x7e4626, 0xa0603a), CLAW = mat(CLOTH, 0, .5, 0x8c4a3c, 0x7c4034, 0x9c5848), KELP = mat(CLOTH, 0, .4, 0x5c6a2c, 0x505e26, 0x6a7834),
      WOODG = mat(PLANK, 0, .1, 0x8a7a68, 0x7c6d5c, 0x988876), WOODD = mat(PLANK, 0, .1, 0x54463a, 0x483b30, 0x605044), WOODT = mat(PLANK, 0, .15, 0x4f7a78, 0x446c6a), GILTW = mat(METAL, 0, .6, 0xa88a4c, 0x8c7848, 0x7f8468, 0xb8964e), PANEW = mat(TILE, 0, .9, 0x35505a, 0x2c444e), GULLW = mat(CLOTH, .15, 0, 0xf4f4f0), GULLG = mat(CLOTH, .1, 0, 0x8c949c),
      FARW = mat(PLANK, 0, 0, 0x5c5a5c, 0x525054), RAGF = mat(STAINED, 0, 0, 0xc8c4b8, 0xbab6aa), FOAMW = mat(CLOTH, .3, .2, 0xf4f8f6, 0xe8f0ee), REDC = mat(CLOTH, 0, .05, 0x9c3038, 0x8a2830, 0xae3c44);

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

   // ---------------------------------------------------------------- the King

   /** One barnacle: six plates that lean together over a dark mouth. */
   void barnacle(double[] c, double[] n, double r, double h, int seed) {
      n = norm(n);
      double[] u = norm(cross(Math.abs(n[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), n)), q = cross(n, u);
      int k = r < 1.6 ? 4 : 6;
      for (int i = 0; i < k; i++) {
         double a = Math.PI * 2 * i / k + seed, g = Math.cos(a), s = Math.sin(a), t = .52, hh = h * (.84 + .3 * hash(i, seed, 3));
         double[] o = v(u[0] * g + q[0] * s, u[1] * g + q[1] * s, u[2] * g + q[2] * s), side = cross(n, o);
         bar(v(c[0] + o[0] * r, c[1] + o[1] * r, c[2] + o[2] * r), v(c[0] + o[0] * r * t + n[0] * hh, c[1] + o[1] * r * t + n[1] * hh, c[2] + o[2] * r * t + n[2] * hh), side, r * (k == 4 ? 1.35 : 1.02), r * .3, (i + seed) % 3 == 0 ? PLATEP : PLATE);
      }
      disc(v(c[0] + n[0] * h * .55, c[1] + n[1] * h * .55, c[2] + n[2] * h * .55), n, r * .66, h * .2, 3, DARKI);
   }

   /** A goose barnacle: a dark stalk with a white bill at its end, edged in orange. */
   void goose(double[] a, double[] b, double s) {
      double[] d = norm(sub(b, a)), e = v(b[0] + d[0] * 4.4 * s, b[1] + d[1] * 4.4 * s, b[2] + d[2] * 4.4 * s);
      limb(a, b, 1.3 * s, STALK);
      bar(b, e, v(1, 0, 0), 2.7 * s, 1.2 * s, PLATE); bar(b, mix(b, e, .8), v(1, 0, 0), 3.1 * s, .7 * s, LIP);
      limb(mix(b, e, .7), v(e[0] + d[0] * 1.6 * s, e[1] + d[1] * 1.6 * s, e[2] + d[2] * 1.6 * s), 1.1 * s, PLATE);
   }

   static final int PLATES = 8;
   boolean shut;

   /** The Barnacle King. Sixteenths of a block at scale 1; his crown closed ends at 72, his shell behind him at 84. */
   void king() {
      // the robe: a hill of barnacles that has grown down to the sand
      bone("skirt", null, v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, c = Math.cos(a), s = Math.sin(a), r = 17 + 2.4 * hash(i, 1, 2);
         bar(v(c * r, .4, s * r * .9), v(c * 10.4, 33, s * 8.6), v(-s, 0, c), 6.6, 1.8, i % 3 == 0 ? PLATED : i % 2 == 0 ? PLATEP : PLATE);
         bar(v(c * (r + .8), 0, s * (r + .8) * .9), v(c * (r - 2), 9 + 5 * hash(i, 3, 2), s * (r - 2) * .9), v(-s, 0, c), 4.6, 1.6, i % 2 == 0 ? PLATE : PLATEP);
      }
      for (int i = 0; i < 46; i++) {
         double a = i * 2.39996, y = 1.5 + 27 * hash(i, 5, 2), c = Math.cos(a), s = Math.sin(a), r = 18.4 - y * .25, k = 1.5 + 2.6 * hash(i, 6, 2) * (1.15 - y / 45);
         barnacle(v(c * r, y, s * r * .88), v(c, .34, s), k, k * 1.25, i);
      }
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.08 + .84 * i / 8), c = Math.cos(a), s = Math.sin(a); tube(v(c * 13, 18, s * 11), v(c * (24 + 7 * hash(i, 1, 8)), .8, s * (26 + 8 * hash(i, 2, 8))), 1, 1.3, i % 2 == 0 ? KELP : STALK); }
      // the trunk, in great plates, and the ship's chain he wears for a belt
      bone("trunk", null, v(0, 30, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i + .5) / 10, c = Math.cos(a), s = Math.sin(a);
         bar(v(c * 11, 29, s * 8.8), v(c * 9.4, 50, s * 7.4), v(-s, 0, c), 6.8, 2.2, i % 2 == 0 ? PLATE : PLATEP);
         bar(v(c * 11.8, 29, s * 9.6), v(c * 10.4, 46 - 5 * hash(i, 2, 5), s * 8.3), v(-s, 0, c), 1.6, 1.4, PLATED);
      }
      for (int i = 0; i < 22; i++) { double a = Math.PI * 2 * i / 22, c = Math.cos(a), s = Math.sin(a); ring(v(c * 12.6, 31.4 - 1.6 * Math.max(0, s), s * 10.6), i % 2 == 0 ? v(0, 1, 0) : v(c, 0, s), 1.5, .6, .6, 6, i % 5 == 0 ? RUST : ANCH, 0); }
      disc(v(0, 29.4, 11.8), v(0, 0, 1), 3.2, 1.2, 8, GILTW); disc(v(0, 29.4, 12.6), v(0, 0, 1), 1.9, .8, 6, PLATED);
      for (int i = 0; i < 12; i++) { double a = i * 2.39996 + 1, y = 34 + 13 * hash(i, 4, 4), c = Math.cos(a), s = Math.sin(a); if (s < -.4) continue; double k = 1.2 + 1.6 * hash(i, 5, 4); barnacle(v(c * 11.4, y, s * 9.2), v(c, .2, s), k, k * 1.2, i + 3); }
      // the fan of a giant scallop, grown to his back when he sat against it
      bone("fan", "trunk", v(0, 38, -9));
      for (int i = -8; i <= 8; i++) {
         double a = Math.toRadians(i * 11.6), r = 43 - Math.abs(i) * .9 + (i % 2 == 0 ? 1.4 : 0), g = Math.sin(a), c = Math.cos(a);
         double[] p0 = v(g * 5, 38 + c * 5, -10), p1 = v(g * r * .5, 38 + c * r * .5, -14.5), p2 = v(g * r * .84, 38 + c * r * .84, -14), p3 = v(g * r, 38 + c * r, -11.6);
         Mat m = i % 2 == 0 ? SHELLA : SHELLB;
         bar(p0, p1, v(c, -g, 0), 5.4, 1.5, m); bar(p1, p2, v(c, -g, 0), 7.8, 1.5, m); bar(p2, p3, v(c, -g, 0), 9.1, 1.4, m);
         if (i % 2 == 0) { bar(v(p0[0], p0[1], p0[2] + 1), v(p1[0], p1[1], p1[2] + 1.1), v(c, -g, 0), 1.6, 1, SHELLB); bar(v(p1[0], p1[1], p1[2] + 1.1), v(p2[0], p2[1], p2[2] + 1.1), v(c, -g, 0), 2.2, 1, SHELLB); bar(v(p2[0], p2[1], p2[2] + 1.1), v(p3[0], p3[1], p3[2] + 1), v(c, -g, 0), 2.6, 1, SHELLA); }
         for (double t : new double[] {.34, .66, .9}) { double q = r * t; bar(v(g * q - c * 4 * t, 38 + c * q + g * 4 * t, -13.2 + (t > .8 ? 1 : 0)), v(g * q + c * 4 * t, 38 + c * q - g * 4 * t, -13.2 + (t > .8 ? 1 : 0)), v(g, c, 0), .9, 1, SHELLC); }
      }
      for (int s = -1; s <= 1; s += 2) bar(v(s * 2, 38, -11), v(s * 12, 36, -11.4), v(0, 1, 0), 6, 1.8, SHELLB);
      for (int i = 0; i < 9; i++) { double a = Math.toRadians(-80 + 160 * hash(i, 1, 30)), r = 26 + 14 * hash(i, 2, 30), k = 1.3 + 1.7 * hash(i, 3, 30); barnacle(v(Math.sin(a) * r, 38 + Math.cos(a) * r, -12.4), v(0, .1, 1), k, k, i); }
      // the mantle: goose barnacles where a king wears ermine
      bone("mantle", "trunk", v(0, 50, 0));
      ring(v(0, 49.6, 0), v(0, 1, 0), 9.6, 4, 3.4, 14, STALK, 0);
      for (int t = 0; t < 2; t++) for (int i = 0; i < 21; i++) {
         double a = Math.PI * 2 * (i + t * .5) / 21, c = Math.cos(a), s = Math.sin(a), r = 14 + t * 1.6 + 1.6 * hash(i, t, 40), y = 41.5 - t * 4.4 - 4.5 * hash(i, t, 41);
         goose(v(c * 9.6, 50.4 - t, s * 8.6), v(c * r, y, s * (r - 2.4)), .95 + .3 * hash(i, t, 42));
      }
      // what is inside: a soft pale head that the light hurts
      bone("head", "trunk", v(0, 51, 0));
      disc(v(0, 53, 0), v(0, 1, 0), 6.8, 5, 7, FLESH); disc(v(0, 58.4, .4), v(0, 1, 0), 7, 8, 7, FLESH); disc(v(0, 63.4, 0), v(0, 1, 0), 5, 3, 6, FLESH);
      for (int s = -1; s <= 1; s += 2) { disc(v(s * 3, 59, 6.6), v(s * .3, .05, 1), 2.6, 1.2, 7, DARKI); disc(v(s * 3, 59.1, 7.3), v(s * .3, .05, 1), 1.8, .8, 6, GOLDE); disc(v(s * 3, 59.1, 7.9), v(s * .3, .05, 1), .7, .6, 4, DARKI); bar(v(s * .3, 60.3, 8.2), v(s * 6.4, 63, 5.8), v(0, 1, 0), 2, 1.8, PLATED); }
      for (int i = -2; i <= 2; i++) limb(v(i * 1.3, 55.6, 6.8), v(i * 2.1, 49.6 - (i & 1), 9.2), 1.1, i % 2 == 0 ? FLESH : FEATHER);
      disc(v(0, 53, 0), v(0, 1, 0), 7.4, 1, 8, PEARL);
      // his feathers: the feet a barnacle fishes with, a crown of them
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12 + .13, c = Math.cos(a), s = Math.sin(a), l = i % 2 == 0 ? 1 : .78;
         String b = "feather" + i;
         if (shut) continue;
         bone(b, "head", v(c * 3.4, 62, s * 3.4));
         double[] last = v(c * 3.4, 62, s * 3.4);
         for (int k = 1; k <= 6; k++) {
            double t = k / 6.0, r = 3.4 + 14 * l * Math.sin(t * 1.9), y = 62 + 27 * l * Math.sin(t * 2.05) * .98;
            double[] p = v(c * r, y, s * r);
            limb(last, p, 1.9 - t * .9, FEATHER);
            if (k > 1) for (int q = -1; q <= 1; q += 2) for (double f : new double[] {.25, .75}) { double[] m = mix(last, p, f); limb(m, v(m[0] - s * q * (4.6 - 2.6 * t) + c * 1.8, m[1] + 2.8, m[2] + c * q * (4.6 - 2.6 * t) + s * 1.8), .6, t > .5 ? LIP : FEATHER); }
            last = p;
         }
      }
      // the crown: eight plates that shut over all of it
      for (int i = 0; i < PLATES; i++) {
         double a = Math.PI * 2 * (i + .5) / PLATES, c = Math.cos(a), s = Math.sin(a), h = 74 + 4 * hash(i, 1, 50) + (i % 2 == 0 ? 3 : 0);
         bone("plate" + i, "head", v(c * 9.4, 51, s * 9.4));
         double[] f = v(c * 9.8, 50, s * 9.8), m = v(c * 8.4, 62, s * 8.4), t = v(c * 3.4, h, s * 3.4), side = v(-s, 0, c);
         bar(f, m, side, 8, 1.8, i % 2 == 0 ? PLATE : PLATEP); bar(m, mix(m, t, .62), side, 6.2, 1.6, i % 2 == 0 ? PLATE : PLATEP); bar(mix(m, t, .5), t, side, 3.4, 1.4, i % 2 == 0 ? PLATE : PLATEP);
         for (int q = -1; q <= 1; q++) bar(v(f[0] * 1.08 - s * q * 2.4, 50.4, f[2] * 1.08 + c * q * 2.4), v(m[0] * 1.09 - s * q * 1.7, 62 + 3 * hash(i, q + 2, 6), m[2] * 1.09 + c * q * 1.7), side, .9, 1, q == 0 ? PLATE : PLATED);
         bar(v(c * 8.6, 51, s * 8.6), v(c * 7.2, 62, s * 7.2), side, 6.6, .6, SHELLB); bar(v(c * 7.3, 62, s * 7.3), v(c * 3.2, h - 4, s * 3.2), side, 3.6, .6, SHELLB);
         if (i % 2 == 0) { double k = 1.6 + hash(i, 3, 9); barnacle(v(c * 9.7, 56, s * 9.7), v(c, .1, s), k, k * 1.1, i); }
      }
      // arms of an old crab, and the anchor
      for (int s = -1; s <= 1; s += 2) {
         String n = s > 0 ? "right" : "left";
         bone(n + "arm", "trunk", v(s * 11, 46, 1));
         double[] sh = v(s * 11, 46, 1), el = v(s * 20, 34, 3), wr = v(s * 19, 25, 15);
         barnacle(v(s * 12, 47, 1), v(s, .5, .1), 5.4, 5, 7 + s);
         limb(sh, el, 5.4, CLAW); limb(mix(sh, el, .25), mix(sh, el, .8), 6.4, PLATEP); disc(el, v(0, 0, 1), 3.4, 5, 6, PLATED);
         bone(n + "fore", n + "arm", el);
         limb(el, wr, 4.8, CLAW); bar(mix(el, wr, .1), mix(el, wr, .72), v(1, 0, 0), 6.8, 5.6, PLATE); for (int k = 0; k < 3; k++) shard(mix(el, wr, .2 + k * .24), v(el[0] + s * 5, mix(el, wr, .2 + k * .24)[1] + 1, mix(el, wr, .1 + k * .24)[2]), 2, PLATEP);
         bone(n + "hand", n + "fore", wr);
         disc(wr, sub(wr, el), 3.4, 3.4, 6, CLAW);
         for (int k = 0; k < 3; k++) { double[] o = v(wr[0] + (k - 1) * 2.4, wr[1] - 1.4, wr[2] + 3.4), e = v(o[0] - s * 1.4, o[1] - (s > 0 ? 3.4 : 1.6), o[2] + (s > 0 ? -1.2 : 5)); limb(wr, o, 2.2, CLAW); shard(o, e, 2, STALK); }
         limb(wr, v(wr[0] - s * 4, wr[1] + 1.4, wr[2] + 2.6), 2, CLAW);
      }
      bone("anchor", "righthand", v(19, 23.4, 17));
      double x = 19, z = 17;
      limb(v(x, 1, z), v(x, 84, z), 2.7, ANCH); for (int i = 0; i < 6; i++) limb(v(x, 8 + i * 13, z), v(x, 11 + i * 13, z), 3.5, i % 2 == 0 ? RUST : ANCH);
      limb(v(x - 11, 9, z), v(x + 11, 9, z), 2.6, WOODD); for (int s = -1; s <= 1; s += 2) disc(v(x + s * 11, 9, z), v(1, 0, 0), 1.9, 1.4, 5, RUST);
      ring(v(x, -1, z), v(0, 0, 1), 2.6, .9, .9, 9, RUST, 0);
      for (int s = -1; s <= 1; s += 2) { double[] last = v(x, 84, z); for (int k = 1; k <= 5; k++) { double a = k / 5.0 * 1.25; double[] p = v(x + s * 19 * Math.sin(a), 84 - 15 * (1 - Math.cos(a)) - 1.5 * k, z); limb(last, p, 3.6 - k * .22, ANCH); last = p; } shard(v(last[0] - s * 3.4, last[1] - 5, z), v(last[0] + s * 4.6, last[1] + 5.5, z), 4.4, ANCH); shard(v(last[0] - s * 1, last[1] - 5, z + .4), v(last[0] + s * 1.6, last[1] + 9, z + .4), 5.2, RUST); }
      shard(v(x, 82, z), v(x, 93, z), 4.6, ANCH);
      for (int i = 0; i < 6; i++) { double k = 1.1 + 1.2 * hash(i, 8, 8), a = i * 2.1; barnacle(v(x + Math.cos(a) * 1.4, 30 + i * 8.6, z + Math.sin(a) * 1.4), v(Math.cos(a), .2, Math.sin(a)), k, k * 1.2, i); }
      now = "";
   }

   /** What he does while his shell is open. */
   void opened() {
      for (int i = 0; i < PLATES; i++) { double a = 2 * Math.PI * (i + .5) / PLATES, q = Math.sin(a) > .8 ? 104 : Math.sin(a) > 0 ? 74 : 56; pose.put("plate" + i, v(q * Math.sin(a), 0, -q * Math.cos(a))); }
   }

   // ---------------------------------------------------------------- the beach

   static double wet(double x, double z) {
      double r = n2(x + 90, z * 1.6 + 40, 15, 3) * .6 + n2(x, z * 1.4, 6, 4) * .25 + .22 * Math.sin((z + 3.4 * Math.sin(x * .11)) * 1.35) * .5, d = Math.hypot(x, z + 10);
      return r + Math.max(0, d - 19) * .02 - Math.max(0, 7 - d) * .02;
   }

   void beach() {
      for (int x = -70; x <= 70; x++) for (int z = -90; z <= 30; z++) {
         double q = wet(x, z);
         set(x, -1, z, q > .66 ? null : q > .22 ? DAMP : DRY);
         if (q > .66) set(x, -2, z, POOLB);
      }
      blocksAt(0, 0, 0, 0);
      // ribs of sand, as the last wave left them, and the bars far out
      for (int i = 0; i < 620; i++) { double x = -40 + 80 * hash(i, 1, 90), z = -46 + 74 * hash(i, 2, 90); if (wet(x, z) > .6) continue; double l = 1 + 2.6 * hash(i, 3, 90); bar(v(x - l, .02, z + .4 * hash(i, 5, 90)), v(x + l, .02, z), v(0, 0, 1), .34, .12, wet(x, z) > .22 ? DAMP : DRY); }
      box(-420, -1.7, -420, 420, -1.5, -90, POOLB); box(-420, -1.7, -90, -70, -1.5, 40, POOLB); box(70, -1.7, -90, 420, -1.5, 40, POOLB);
      for (int i = 0; i < 90; i++) { double x = -300 + 600 * hash(i, 1, 91), z = -92 - 280 * Math.pow(hash(i, 2, 91), 1.6), l = 14 + 50 * hash(i, 3, 91), k = 2 + 6 * hash(i, 4, 91); for (int j = 0; j < 5; j++) bar(v(x - l * (1 - j * .17), -1.4 + j * .12, z + j), v(x + l * (1 - j * .2), -1.4 + j * .12, z + j * .6), v(0, 0, 1), k * (1 - j * .16), .3, j < 2 ? DAMP : DRY); }
      box(-420, -1.4, -422, 420, 3.4, -400, SEAL); for (int i = 0; i < 40; i++) { double x = -400 + 800 * hash(i, 1, 92), l = 10 + 34 * hash(i, 2, 92); box(x - l, 2.6, -399.6, x + l, 3.9, -399, FOAMW); }
      // weed, shells and stones along the bars
      for (int i = 0; i < 260; i++) { double x = -34 + 68 * hash(i, 1, 93), z = -40 + 64 * hash(i, 2, 93), q = wet(x, z); if (q > .6 || Math.hypot(x - 1, z) < 5) continue; int k = i % 5; double s = .1 + .2 * hash(i, 3, 93); if (k < 2) for (int j = 0; j < 5; j++) limb(v(x, .05, z), v(x + Math.cos(j * 1.3 + i) * s * 2.2, .06 + .1 * hash(i, j, 5), z + Math.sin(j * 1.3 + i) * s * 2), .06, KELP); else if (k == 2) disc(v(x, .1, z), v(.3, 1, .2), s * .5, .2, 5, SHELLB); else if (k == 3) disc(v(x, .08, z), v(-.2, 1, .3), s * .45, .16, 5, SHELLA); else { disc(v(x, .16, z), v(0, 1, 0), s * .6, .36, 5, STONE); } }
   }

   /** A seat of this court: 0 a scallop on ribs of a ship, 1 the bow of a boat on end, 2 a giant spiral, 3 a chair of ships' wheels. */
   void throne(double x, double z, double turn, int kind, double k) {
      blocksAt(x, 0, z, turn); unit = k;
      int g = (int) (x * 7 + z);
      for (int i = 0; i < 6; i++) barnacleAt(v((hash(i, g, 1) - .5) * 5, .1, (hash(i, g, 2) - .5) * 3.4), .3 + .3 * hash(i, g, 3), i);
      if (kind == 0) {
         for (int s = -1; s <= 1; s += 2) { limb(v(s * 1.7, 0, 1.2), v(s * 1.9, 1.9, 1), .46, WOODD); limb(v(s * 1.9, 1.9, 1.4), v(s * 1.8, 2, -1.2), .4, WOODG); limb(v(s * 1.6, 0, -1.2), v(s * 2.1, 5, -1.8), .5, WOODD); }
         bar(v(0, 1.2, 1.4), v(0, 1.2, -1.4), v(1, 0, 0), 3.4, .36, WOODG);
         for (int i = -5; i <= 5; i++) { double a = Math.toRadians(i * 15), r = 5 - Math.abs(i) * .12; double[] p = v(0, 1.4, -1.2), m = v(Math.sin(a) * r * .6, 1.4 + Math.cos(a) * r * .6, -1.75), e = v(Math.sin(a) * r, 1.4 + Math.cos(a) * r, -1.5); bar(p, m, v(Math.cos(a), -Math.sin(a), 0), .92, .22, i % 2 == 0 ? SHELLA : SHELLB); bar(m, e, v(Math.cos(a), -Math.sin(a), 0), 1.36, .22, i % 2 == 0 ? SHELLA : SHELLB); }
      } else if (kind == 1) {
         for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 8; i++) { double y = .3 + i * .85, w = 2.1 * Math.sqrt(Math.max(.02, 1 - Math.pow(i / 8.4, 2))); bar(v(s * w, y, 1 - i * .06), v(0, y + .1, -1.9 - .3 * Math.sin(i * .4)), v(0, 1, 0), .82, .2, i % 4 == 1 ? WOODT : i % 2 == 0 ? WOODG : WOODD); }
         limb(v(0, 0, -2), v(0, 8, -1.6), .42, WOODD); bar(v(-1.8, 1.5, -.2), v(1.8, 1.5, -.2), v(0, 0, 1), 2, .3, WOODG);
      } else if (kind == 2) {
         for (int i = 0; i < 26; i++) { double a = i * .5 - .6, r = 3 * Math.pow(.925, i), y = 3 + Math.sin(a) * r * 1.1; disc(v(Math.cos(a) * r, y, -1.4 + i * .05), v(-Math.sin(a), Math.cos(a), .1), 1.35 * Math.pow(.925, i), 1.7 * Math.pow(.93, i), 6, i % 3 == 0 ? PLATEP : i % 3 == 1 ? SHELLA : PLATE); }
         bar(v(-1.7, 1.3, .3), v(1.7, 1.3, .3), v(0, 0, 1), 2.2, .5, PLATE); for (int s = -1; s <= 1; s += 2) limb(v(s * 1.5, 0, 1), v(s * 1.5, 1.2, .8), .5, PLATEP);
      } else {
         ring(v(0, 4, -1.4), v(0, 0, 1), 2, .34, .34, 14, WOODD, 0); ring(v(0, 4, -1.4), v(0, 0, 1), 1.9, .12, .5, 14, GILTW, 0); disc(v(0, 4, -1.3), v(0, 0, 1), .5, .5, 6, GILTW);
         for (int i = 0; i < 8; i++) { double a = Math.PI * i / 4; limb(v(0, 4, -1.4), v(Math.cos(a) * 2.8, 4 + Math.sin(a) * 2.8, -1.4), .22, WOODG); }
         for (int s = -1; s <= 1; s += 2) { disc(v(s * 1.7, .9, 0), v(1, 0, 0), .95, 1.5, 7, WOODG); for (double q : new double[] {-.5, .5}) ring(v(s * 1.7 + q, .9, 0), v(1, 0, 0), .98, .14, .2, 10, RUST, 0); }
         bar(v(-2, 1.9, 0), v(2, 1.9, 0), v(0, 0, 1), 2, .24, REDC); limb(v(-1.5, 0, -1.5), v(-1.5, 3, -1.5), .4, WOODD); limb(v(1.5, 0, -1.5), v(1.5, 3, -1.5), .4, WOODD);
      }
      blocksAt(0, 0, 0, 0);
   }

   void barnacleAt(double[] c, double r, int i) { barnacle(c, v((hash(i, 1, 1) - .5) * .6, 1, (hash(i, 2, 1) - .5) * .6), r, r * 1.2, i); }

   /** The high seat: the stern of a great ship, aground and leaning. */
   void stern(double x, double z, double turn, double k) {
      blocksAt(x, 0, z, turn); unit = k;
      pose.put("lean", v(-7, 0, 10)); bone("lean", null, v(0, 0, 0));
      for (int i = 0; i < 26; i++) {
         double y = -1 + i * .82, w = 7.6 + 1.7 * Math.sin(Math.min(1, y / 13) * 1.9) - Math.max(0, y - 14) * .34;
         for (int s = -1; s <= 1; s++) if (hash(i, s, 61) > .07 || i < 3) bar(v(s * w * .66 - w * .33, y, 0), v(s * w * .66 + w * .33, y + .05, 0), v(0, 1, 0), .8, .5, (i + s) % 7 == 0 ? WOODT : hash(i, s, 6) > .5 ? WOODD : WOODG);
         // the sides run away behind, more broken the farther they go
         for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 5; j++) if (hash(i, j, 62 + s) > .12 + j * .17) bar(v(s * (w + j * .5), y, -j * 5), v(s * (w + j * .5 + .5), y - .25, -j * 5 - 5), v(0, 1, 0), .8, .45, hash(i, j, 7) > .5 ? WOODD : WOODG);
      }
      // windows in two rows, gilded, with a door between that is a seat
      for (int r = 0; r < 2; r++) for (int i = -2; i <= 2; i++) { double cx = i * 2.9, y = 8 + r * 5; if (r == 0 && i == 0) continue; box(cx - 1, y, .2, cx + 1, y + 3, .5, PANEW); for (int s = -1; s <= 1; s++) box(cx + s * 1 - .14, y - .2, .3, cx + s * 1 + .14, y + 3.2, .7, GILTW); for (int s = 0; s <= 2; s++) box(cx - 1.2, y - .14 + s * 1.5, .3, cx + 1.2, y + .14 + s * 1.5, .7, GILTW); }
      for (double y : new double[] {6.6, 11.9, 17}) { box(-9.3, y, 0, 9.3, y + .6, 1.2, WOODD); box(-9.4, y + .6, 0, 9.4, y + .85, 1.4, GILTW); }
      for (int s = -1; s <= 1; s += 2) { for (int i = 0; i < 7; i++) limb(v(s * (9.6 + .5 * Math.sin(i)), 6 + i * 1.9, .6), v(s * (9.7 + .5 * Math.sin(i + 1)), 7.9 + i * 1.9, .6), .9, i % 2 == 0 ? GILTW : WOODD); disc(v(s * 8.6, 20.5, .6), v(0, 0, 1), 1, 1.2, 6, GILTW); limb(v(s * 8.6, 18, .6), v(s * 8.6, 20, .6), .4, WOODD); }
      for (int i = 0; i < 12; i++) { double a = Math.PI * i / 12, b = Math.PI * (i + 1) / 12; limb(v(Math.cos(a) * 8.6, 17.4 + Math.sin(a) * 4, .5), v(Math.cos(b) * 8.6, 17.4 + Math.sin(b) * 4, .5), .7, i % 2 == 0 ? GILTW : WOODD); }
      box(-2.2, .4, .2, 2.2, 6.6, .9, DARKI); for (int s = -1; s <= 1; s += 2) limb(v(s * 2.4, 0, .9), v(s * 2.4, 6.8, .9), .7, GILTW);
      limb(v(0, 14, -12), v(1, 34, -13), 1.3, WOODD); limb(v(-6, 27, -12), v(8, 28.4, -12), .7, WOODD); for (int i = 0; i < 5; i++) bar(v(-5 + i * 2.6, 27.4, -11.6), v(-5 + i * 2.6 + .4, 27 - 3 - 4 * hash(i, 1, 63), -11), v(1, 0, 0), 2.3, .14, RAGF);
      for (int i = 0; i < 60; i++) { double px = -9 + 18 * hash(i, 1, 64), y = 6 * Math.pow(hash(i, 2, 64), 1.4); barnacle(v(px, y, .3), v(0, .1, 1), .28 + .5 * hash(i, 3, 64), .5, i); }
      for (int i = 0; i < 16; i++) { double px = -9 + 18 * hash(i, 4, 64), y = 5 + 2 * hash(i, 5, 64); bar(v(px, y, .5), v(px + .2, y - 2 - 3 * hash(i, 6, 64), .8), v(1, 0, 0), .5, .12, KELP); }
      still();
      // steps of shell and sand up to it
      for (int i = 0; i < 5; i++) for (int a = -14; a <= 14; a++) { double r = 9 - i * 1.4, t = Math.PI * (a + 14) / 28; set((int) Math.round(x + Math.cos(t) * r), i / 2, (int) Math.round(z + 1 + Math.sin(t) * r * .7), i % 2 == 0 ? DRY : PLATE); }
   }

   /** Ribs of a ship that nobody will float again. */
   void ribs(double x, double z, double turn, double k) {
      blocksAt(x, 0, z, turn); unit = k;
      limb(v(0, .3, 14), v(0, .1, -14), 1, WOODD);
      for (int i = -6; i <= 6; i++) for (int s = -1; s <= 1; s += 2) {
         double w = 5.6 * Math.sqrt(1 - Math.pow(i / 7.6, 2)), h = 8 * (.45 + .55 * hash(i + 9, s, 65)); double[] last = v(0, .2, i * 2.1);
         for (int j = 1; j <= 6; j++) { double t = j / 6.0; if (t * 9 > h) break; double[] p = v(s * w * Math.sin(t * 1.7), 9 * Math.pow(t, 1.5), i * 2.1); limb(last, p, .62 - t * .16, j % 2 == 0 ? WOODD : WOODG); last = p; }
      }
      for (int i = 0; i < 9; i++) { double y = .6 + (i % 5) * 1.1, s = i % 2 == 0 ? 1 : -1; bar(v(s * (2.6 + y * .6), y, -9 + 3 * hash(i, 1, 66)), v(s * (2.8 + y * .6), y, 1 + 9 * hash(i, 2, 66)), v(0, 1, 0), .8, .2, i % 3 == 0 ? WOODT : WOODG); }
      blocksAt(0, 0, 0, 0);
   }

   void farShip(double x, double z, double turn, double roll, double k) {
      blocksAt(x, -1.4, z, turn); unit = k;
      pose.put("lean", v(0, 0, roll)); bone("lean", null, v(0, 0, 0));
      for (int i = 0; i < 9; i++) { double l = 11 + i * .8, w = 2 + i * .35; for (int s = -1; s <= 1; s += 2) { bar(v(s * w, i * .8, -l), v(s * w * 1.1, i * .8, l * .7), v(0, 1, 0), .9, .4, FARW); bar(v(s * w * 1.1, i * .8, l * .7), v(0, i * .8 + .4, l * 1.05), v(0, 1, 0), .9, .4, FARW); } box(-w, i * .8, -l - .3, w, i * .8 + .8, -l, FARW); }
      for (int m = -1; m <= 1; m++) { double t = m == 0 ? 25 : 20; limb(v(0, 4, m * 7), v(.6, t, m * 7), .6, FARW); for (int j = 0; j < 3; j++) { double y = 11 + j * 4.6, w = 5.4 - j * 1.2; if (y > t) break; limb(v(-w, y, m * 7), v(w, y + .4, m * 7), .34, FARW); if (hash(m + 3, j, 67) > .4) for (int q = -1; q <= 1; q++) bar(v(q * w * .6, y, m * 7), v(q * w * .6, y - 3.4 * hash(q + 2, j, m + 70), m * 7 + .5), v(1, 0, 0), w * .58, .14, RAGF); } }
      limb(v(0, 7, 10), v(0, 11, 19), .44, FARW);
      still();
   }

   void gull(double x, double y, double z, double turn, double k) {
      at(x, y, z, turn, k);
      limb(v(0, 0, -4), v(0, .6, 4), 3, GULLW); disc(v(0, 1.4, 5.4), v(0, 0, 1), 1.5, 2.6, 4, GULLW); limb(v(0, 1.2, 6.4), v(0, .8, 8.4), .7, LIP); bar(v(0, 0, -4), v(0, .2, -8), v(1, 0, 0), 2.6, .5, GULLW);
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 1, .8, 1), v(s * 9, 4.6, 0), v(0, 0, 1), 4, .5, GULLG); bar(v(s * 9, 4.6, 0), v(s * 18, 3, -3), v(0, 0, 1), 2.6, .4, s * k > 0 ? GULLG : GULLG); }
      blocksAt(0, 0, 0, 0);
   }

   /** Wet sand and still pools show the sky and whoever stands on them. */
   @Override
   void shade(double px, double py, double pz, double dx, double dy, double dz, java.util.SplittableRandom rnd, Hit h, Hit sh, double[] out, int depth) {
      super.shade(px, py, pz, dx, dy, dz, rnd, h, sh, out, depth);
      if (depth != 0 || !trace(px, py, pz, dx, dy, dz, 900, false, h) || h.ny < .9 || h.b.m != DAMP && h.b.m != POOLB) return;
      boolean pool = h.b.m == POOLB;
      double x = px + dx * h.t, y = pool ? -1.15 : py + dy * h.t, z = pz + dz * h.t, t = h.t;
      if (pool) { t = (-1.15 - py) / dy; x = px + dx * t; z = pz + dz * t; }
      double f = Math.pow(1 - Math.min(1, Math.abs(dy)), 3), k = pool ? .3 + .66 * f : (.16 + .7 * f) * Math.max(0, Math.min(1, .5 + 1.5 * n2(x, z * 1.7, 3.1, 77) * n2(x, z, 9, 78) * 1.6)), rip = (pool ? .016 : .022) * Math.min(1, 20 / t);
      double rx = dx + (rnd.nextDouble() - .5) * rip + .012 * Math.sin(x * 2.1 + z * 3), rz = dz + (rnd.nextDouble() - .5) * rip, ry = -dy;
      double l = Math.sqrt(rx * rx + ry * ry + rz * rz);
      double[] o = new double[3];
      super.shade(x, y + .02, z, rx / l, ry / l, rz / l, rnd, h, sh, o, 1);
      for (int i = 0; i < 3; i++) out[i] = out[i] * (1 - k) + o[i] * k;
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      GateConceptD7 c = new GateConceptD7();
      c.beach();
      c.stern(-9, -30, 12, 1.1);
      double[][] seats = {{-17.6, -15, 62, 2, 1}, {-20, -25, 40, 3, 1}, {6, -30, -12, 1, 1.05}, {15.4, -26, -30, 0, 1.05}, {21.4, -16.6, -56, 3, .95}, {23, -7, -76, 2, .9}};
      for (double[] s : seats) c.throne(s[0], s[1], s[2], (int) s[3], s[4]);
      c.ribs(-34, -46, 38, 1.5); c.ribs(37, -40, -34, 1.2);
      c.farShip(38, -122, 58, -13, 1.25); c.farShip(-60, -150, -40, 11, 1.4); c.farShip(4, -230, 80, 8, 1.5); c.farShip(120, -200, 20, -9, 1.7); c.farShip(-150, -210, 60, 12, 1.6);
      c.at(3.6, 0, -1.6, -18, 1.62); c.opened(); c.pose.put("rightarm", v(-10, 0, 34)); c.pose.put("rightfore", v(0, 0, -30)); c.pose.put("leftarm", v(-38, 0, -20)); c.king(); c.still();
      double[] lamp = {3.4, 6.8, 0}; c.light(lamp[0], lamp[1], lamp[2], 0xffb8a0, 10, .4);
      c.hunterAt(-3.6, 0, 6.4, 24);
      double[][] gulls = {{-9, 13, -14, 60, 1}, {-13.4, 15.4, -20, 80, 1}, {14, 16, -18, -40, 1.1}, {20, 13, -30, -70, 1.2}, {-3, 21, -34, 30, 1.2}, {-22, 11, -30, 100, 1.2}};
      for (double[] g : gulls) c.gull(g[0], g[1], g[2], g[3], g[4]);
      c.sun(-150, 150, 90, 0xfff0d4, 2.3);
      c.heaven = d -> { double[] a = grade(d[1], 0xe4ece8, 0x8fc0dc, 0x3f86c0, .95); double q = Math.max(0, cloud(d, 1.5, 44) - .42) * 1.7 * Math.min(1, d[1] * 5 + .12), g = Math.exp(-7 * (Math.pow(d[0] - .35, 2) + Math.pow(d[1] - .12, 2))); return v(a[0] * (1 - q) + q * 1.02 + .1 * g, a[1] * (1 - q) + q * 1.0 + .07 * g, a[2] * (1 - q) + q * .98 + .02 * g); };
      if (args.length > 3) { c = new GateConceptD7(); for (int x = -30; x < 30; x++) for (int z = -30; z < 30; z++) c.set(x, -1, z, DAMP); for (int i = 0; i < 3; i++) { c.at(-8 + i * 8, 0, 0, i == 2 ? 200 : 8, 1.55); if (i == 1) c.opened(); if (i > 0) { c.pose.put("rightarm", v(-10, 0, 34)); c.pose.put("rightfore", v(0, 0, -30)); c.pose.put("leftarm", v(-38, 0, -20)); } c.shut = i == 0; c.king(); c.still(); } c.sun(-150, 150, 190, 0xfff0d4, 2.3); c.heaven = d -> v(.7, .85, .95); c.eye = v(0, 5, 17); c.look = v(0, 4.4, 0); c.fov = 58; c.ambient = v(.34, .4, .48); c.fog = v(.8, .88, .92); c.fogDepth = 520; c.exposure = .82; c.gloss = 0; c.render(new File(args[0]), (int) (1600 * scale), (int) (800 * scale), Integer.parseInt(args[2])); return; }
      c.eye = v(-5.4, 2.3, 12); c.look = v(.4, 6.6, -14); c.fov = 74; c.ambient = v(.34, .4, .48); c.fog = v(.8, .88, .92); c.fogDepth = 520; c.exposure = .82; c.gloss = 0;
      c.render(new File(args[0]), (int) (1600 * scale), (int) (1000 * scale), Integer.parseInt(args[2]));
   }
}
