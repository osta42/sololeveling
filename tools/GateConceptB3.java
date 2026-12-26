import java.io.File;
import java.util.ArrayList;

/**
 * Concept art for gate b3, the Mirror Lake, and its Lord, the Heron Twins (docs/gates/b3-mirror-lake.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptB3.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptB3 docs/shots/gates/worlds/b3-mirror-lake.png <scale> <samples>
 */
public class GateConceptB3 extends GateConcept {
   static final Mat
      STONE = mat(BRICK, 0, .3, 0xb9c2be, 0xacb6b2, 0xc8d0cb), STONED = mat(BRICK, 0, .2, 0x8b9792, 0x7f8b86, 0x98a49e), MOSSY = mat(ROCK, 0, .05, 0x7f9c80, 0x728f74, 0x8fab8e), PINE = mat(ROCK, 0, .02, 0x40605a, 0x375550, 0x4b6d65), TRUNK = mat(PLANK, 0, .05, 0x5a5650, 0x4e4a45, 0x676259),
      HILL = mat(ROCK, 0, .05, 0x8ba798, 0x7f9b8d, 0x9ab5a5), FARH = mat(ROCK, 0, 0, 0xa3bab4, 0x9ab2ac, 0xadc3bd), REED = mat(CLOTH, .02, .2, 0x9db28a, 0x8ca17b, 0xafc29a), REEDH = mat(CLOTH, 0, .1, 0x7a6a50, 0x6b5c45), PLANKG = mat(PLANK, 0, .1, 0x7d8580, 0x6f7772, 0x8b938d), THATCH = mat(CLOTH, 0, .05, 0x8d9584, 0x7c8474, 0x9ba392), LAMPS = mat(GLOW, 3.4, 0, 0xffe2b0),
      WHITE = mat(CLOTH, .10, .5, 0xeef4f0, 0xe2ebe6, 0xf8fcf9), SILVER = mat(CLOTH, .06, .6, 0xb9ccc8, 0xaac0bb, 0xc8d9d4), DARK = mat(CLOTH, .02, .7, 0x1c3338, 0x162a2f, 0x244046), DARKL = mat(CLOTH, .04, .7, 0x3c6466, 0x33585a, 0x497476), LEG = mat(CLOTH, 0, .5, 0x5d6d66, 0x52615b, 0x6a7b73), LEGD = mat(CLOTH, .02, .5, 0x86a89c, 0x7a9c90), BILL = mat(METAL, .05, 1, 0xd8dccb, 0xc9cdbb, 0xe8ebdc), BILLD = mat(METAL, .03, 1, 0x52625e, 0x465450), RIM = mat(METAL, .25, 1, 0xe2efe9, 0xd2e2db, 0xf2faf6), EYEP = mat(GLOW, 5, 0, 0xb8ffd8), RIPPLE = mat(GLOW, .95, 0, 0xe8fbf2, 0xd8f2e8), MISTB = mat(GLOW, .72, 0, 0xd9e8e0);

   /** A heron of 96 high, with half a ring of silver on its back. One foot may be lifted. */
   void heron(Mat a, Mat b, Mat leg, Mat bill, double lift, double open, double thrust) {
      for (int s = -1; s <= 1; s += 2) {
         double up = s < 0 ? lift : 0;
         double[] hip = v(s * 5, 47, -2), knee = v(s * 5.6, 27 + up * .7, -9 + up * .9), foot = v(s * 6, up, 1 + up * .15);
         limb(v(s * 5, 50, -1), mix(hip, knee, .35), 5.4, b); limb(hip, knee, 2.4, leg); limb(knee, foot, 1.9, leg); box(knee[0] - 1.5, knee[1] - 1.5, knee[2] - 1.5, knee[0] + 1.5, knee[1] + 1.5, knee[2] + 1.5, leg);
         for (int t = -1; t <= 1; t++) limb(foot, v(foot[0] + t * 4.4, foot[1] - (up > 0 ? 3 : -.4), foot[2] + 8 - Math.abs(t) * 1.6), 1.1, leg); limb(foot, v(foot[0], foot[1] + .3, foot[2] - 5), 1, leg);
      }
      // the body, in overlapping feathers from tail to breast
      for (int i = 0; i < 9; i++) { double t = i / 8.0, w = 5 + 9 * Math.sin(Math.PI * (.12 + .74 * t)); bar(v(0, 47 + 9 * t, -20 + 30 * t), v(0, 50 + 10 * t, -12 + 30 * t), v(1, 0, 0), w * 1.5, w * 1.15, i % 2 == 0 ? a : b); }
      for (int i = 0; i < 9; i++) { double x = (i - 4) * 1.5; bar(v(x, 49, -16), v(x * 1.9, 38 - Math.abs(x) * .4, -35 + Math.abs(x)), v(1, 0, 0), 2.6, .8, i % 2 == 0 ? b : a); }
      // wings: rows of long feathers; closed they lie along it, open they stand out
      for (int s = -1; s <= 1; s += 2) for (int r = 0; r < 3; r++) for (int i = 0; i < 9; i++) {
         double t = i / 8.0;
         double[] p0 = mix(v(s * 9, 61 - r * 3, 12 - t * 16), v(s * (10 + t * 34), 62 + 16 * Math.sin(t * 2.4), 6 - t * 6), open), p1 = mix(v(s * (10.6 - r * .6), 48 - r * 3 - 5 * t, -8 - t * 19 - r * 2), v(s * (12 + t * 48), 40 + 22 * t - r * 5 + r * 8, -8 - 14 * (1 - t) - r * 3), open);
         if (r == 1) p1 = mix(p0, p1, .7); if (r == 2) p1 = mix(p0, p1, .42);
         bar(p0, p1, mix(v(0, .3, 1), v(1, .2, .2), open), 3.8 + (1 - r) * .4, .8, r == 0 ? b : r == 1 ? a : (i % 2 == 0 ? a : b));
      }
      // the neck, one long S, and the head
      double[][] n = {v(0, 57, 13), v(0, 61, 19), v(0, 67, 19 + thrust * .1), v(0, 74, 14 + thrust * .4), v(0, 81, 13 + thrust * .7), v(0, 87, 17 + thrust)};
      for (int i = 0; i + 1 < n.length; i++) { double w = 8 - i * 1.05; limb(n[i], mix(n[i], n[i + 1], 1.12), w, a); bar(mix(n[i], n[i + 1], .1), n[i + 1], v(1, 0, 0), w * .5, w * 1.12, b); }
      for (int i = 0; i < 11; i++) { double x = (i - 5) * 1.1; shard(v(x, 60, 18), v(x * 1.2, 43 + Math.abs(x) * 1.4, 19 + hash(i, 1, 3) * 2), 1.5, i % 3 == 0 ? b : a); }
      double[] h = n[5];
      box(-3, h[1] - 2, h[2] - 3, 3, h[1] + 4, h[2] + 7, a); bar(v(0, h[1] + 3.6, h[2] + 5), v(0, h[1] + 4, h[2] - 5), v(1, 0, 0), 4.4, 1.6, b);
      for (int s = -1; s <= 1; s += 2) { box(s * 3.05 - .4, h[1] + 1, h[2] + 2.6, s * 3.05 + .4, h[1] + 2.7, h[2] + 4.6, EYEP); limb(v(s * 1.4, h[1] + 4, h[2] - 3), v(s * 3, h[1] + 1.4, h[2] - 24), 1, b); limb(v(s * .5, h[1] + 4.4, h[2] - 3), v(s * .8, h[1] + 5, h[2] - 30), .8, a); }
      shard(v(0, h[1] + 1.4, h[2] + 5), v(0, h[1] - 1.4, h[2] + 33), 3, bill); bar(v(0, h[1] - .6, h[2] + 6), v(0, h[1] - 1.8, h[2] + 29), v(1, 0, 0), 1.5, .9, bill);
      // half a ring
      for (int i = 0; i < 16; i++) { double q0 = Math.PI * i / 16, q1 = Math.PI * (i + 1) / 16, R = 26; bar(v(Math.cos(q0) * R, 58 + Math.sin(q0) * R, -7), v(Math.cos(q1) * R, 58 + Math.sin(q1) * R, -7), v(0, 0, 1), 1.7, 1.7, RIM); if (i % 3 == 0) shard(v(Math.cos(q0) * (R + .6), 58 + Math.sin(q0) * (R + .6), -7), v(Math.cos(q0) * (R + 6), 58 + Math.sin(q0) * (R + 6), -7), 1.3, RIM); }
   }

   /** What is laid so far, once more under the water: y becomes minus y, a little darker. */
   void mirror(int from) {
      java.util.Map<Mat, Mat> deep = new java.util.HashMap<>();
      for (Box b : new ArrayList<>(boxes.subList(from, boxes.size()))) {
         Box c = new Box();
         c.cx = b.cx; c.cy = -b.cy; c.cz = b.cz; c.hx = b.hx; c.hy = b.hy; c.hz = b.hz;
         for (int i = 0; i < 9; i++) c.r[i] = i % 3 == 1 ? -b.r[i] : b.r[i];
         c.lo[0] = b.lo[0]; c.hi[0] = b.hi[0]; c.lo[2] = b.lo[2]; c.hi[2] = b.hi[2]; c.lo[1] = -b.hi[1]; c.hi[1] = -b.lo[1];
         c.m = deep.computeIfAbsent(b.m, m -> { double[][] k = new double[m.cols().length][]; for (int i = 0; i < k.length; i++) k[i] = v(m.cols()[i][0] * .60, m.cols()[i][1] * .80, m.cols()[i][2] * .78); return new Mat(m.style(), k, m.glow() * .8, 0, m.noShadow()); });
         c.id = boxes.size(); boxes.add(c);
      }
   }

   void pine(double x, double z, double y, double h, int seed) {
      blocksAt(0, 0, 0, 0);
      limb(v(x, y, z), v(x + .4, y + h, z), .6, TRUNK);
      for (int i = 0; i < 5; i++) { double t = .34 + i * .15, r = (1.15 - t) * h * .42; for (int k = 0; k < 6; k++) { double q = k * 1.047 + seed + i; bar(v(x + .3, y + h * t + .5, z), v(x + Math.cos(q) * r, y + h * t - .3, z + Math.sin(q) * r), v(-Math.sin(q), 0, Math.cos(q)), r * .9, .5, PINE); } }
   }

   void house(double x, double z, double turn, double k) {
      at(x, 0, z, turn, k);
      for (int i = 0; i < 4; i++) limb(v(i % 2 * 60 - 30, 0, i / 2 * 44 - 22), v(i % 2 * 60 - 30, 26, i / 2 * 44 - 22), 4, TRUNK);
      box(-38, 24, -30, 38, 27, 34, PLANKG); box(-28, 27, -20, 28, 58, 20, PLANKG); box(-8, 28, 20, 8, 52, 20.6, LAMPS);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 9; i++) bar(v(0, 84, -36 + i * 9), v(s * 42, 52, -36 + i * 9), v(0, 0, 1), 9.4, 3, THATCH);
      for (int i = 0; i < 8; i++) box(-28 + i * 7, 58, -20, -27 + i * 7, 60 + 20 * (1 - Math.abs(i - 3.5) / 4), 20, PLANKG);
   }

   void scene() {
      int from = boxes.size();
      // the moon bridge: half a circle of stone, and the lake makes it whole
      blocksAt(0, 0, 0, 0);
      double bz = -34, R = 17;
      for (int i = 0; i < 44; i++) for (int w = -3; w <= 3; w++) { double q = Math.PI * i / 44, p = Math.PI * (i + 1) / 44; bar(v(Math.cos(q) * R, Math.sin(q) * R, bz + w), v(Math.cos(p) * R, Math.sin(p) * R, bz + w), v(0, 0, 1), 1, 1.5, (i + w & 3) == 0 ? STONED : STONE); if (Math.abs(w) == 3) { double r = R + 1.3; bar(v(Math.cos(q) * r, Math.sin(q) * r, bz + w), v(Math.cos(p) * r, Math.sin(p) * r, bz + w), v(0, 0, 1), .5, .5, STONED); if (i % 3 == 0) limb(v(Math.cos(q) * (R + .4), Math.sin(q) * (R + .4), bz + w), v(Math.cos(q) * (R + 2.2), Math.sin(q) * (R + 2.2), bz + w), .5, STONE); } }
      // hills either side, and far ones
      for (int x = -70; x <= 70; x++) for (int z = -64; z <= 8; z++) {
         double d = Math.hypot(x / 34.0, (z + 14) / 44.0), h = (d - 1) * 26 + 5 * n2(x + 200, z + 200, 9, 3) - 2.6;
         if (Math.abs(x) < 26 && z < -40) h = Math.min(h, -1);
         if (h < 0 || h > 30) continue;
         for (int y = Math.max(0, (int) h - 3); y <= h; y++) set(x, y, z, y > h - 1 ? n2(x + 90, z + 90, 5, 8) > .72 ? STONED : z < -40 ? HILL : MOSSY : STONED);
      }
      placeBlocks(); blocks.clear();
      for (int i = 0; i < 60; i++) { int s = i % 2 * 2 - 1; double x = s * (27 + 26 * hash(i, 1, 5)), z = -50 + 52 * hash(i, 2, 5), d = Math.hypot(x / 34.0, (z + 14) / 44.0), h = (d - 1) * 26 + 5 * n2(x + 200, z + 200, 9, 3) - 2.6; if (h > .5 && h < 26) pine(x, z, h, 6 + 5 * hash(i, 3, 5), i); }
      house(-15.6, -10, 38, 1.35); house(-21, -21, 24, 1.3); house(17.5, -20, -30, 1.3);
      // an islet with one pine
      blocksAt(0, 0, 0, 0); for (int i = 0; i < 40; i++) { double q = i * 2.4, r = 2.6 * Math.sqrt(hash(i, 1, 7)); box(12 + Math.cos(q) * r - .7, 0, -3 + Math.sin(q) * r - .7, 12 + Math.cos(q) * r + .7, .9 - r * .22, -3 + Math.sin(q) * r + .7, i % 3 == 0 ? STONED : MOSSY); } pine(13, -5, .5, 6.4, 3);
      // reeds
      for (int i = 0; i < 230; i++) { int s = i % 2 * 2 - 1; double c = i % 5, x = s * (6.4 + 1.7 * c + 2.2 * hash(i, 1, 9)), z = 14 - c * 3.2 + 3.6 * hash(i, 2, 9), h = 1.5 + 1.7 * hash(i, 3, 9); double[] t = v(x + .5 * (hash(i, 4, 9) - .4), h, z + .3 * hash(i, 5, 9)); limb(v(x, 0, z), t, .07, REED); if (i % 3 == 0) limb(mix(v(x, 0, z), t, .86), mix(v(x, 0, z), t, 1.08), .17, REEDH); else bar(v(x, h * .4, z), v(x + .7 * (hash(i, 6, 9) - .5), h * .92, z + .3), v(0, 0, 1), .12, .03, REED); }
      // a boat nobody has moved
      at(-10.4, 0, 3.4, 62, 1.1); for (int i = 0; i < 10; i++) { double t = i / 9.0 * 2 - 1, w = 9 * Math.sqrt(1.02 - t * t); for (int s = -1; s <= 1; s += 2) bar(v(s * w * .6, 0, t * 34), v(s * (w + 1), 9 + 5 * t * t, t * 37), v(0, 0, 1), 8.4, 1.2, PLANKG); } limb(v(0, 8, 26), v(0, 30, 27), 1.2, TRUNK); box(-3, 24, 28, 3, 32, 34, LAMPS);
      mirror(from);
      // one stands on the water; under it, somewhere else, hangs the other
      at(4.6, 0, 3.4, -74, 1.5); heron(WHITE, SILVER, LEG, BILL, 12, .10, 4);
      int low = boxes.size();
      at(-1.2, 0, 4.6, 74, 1.28); heron(DARK, DARKL, LEGD, BILLD, 0, .10, 7);
      for (int k = low; k < boxes.size(); k++) { Box b = boxes.get(k); b.cy = -b.cy; double lo = -b.hi[1], hi = -b.lo[1]; b.lo[1] = lo; b.hi[1] = hi; for (int i = 1; i < 9; i += 3) b.r[i] = -b.r[i]; }
      // rings on still water, where feet are
      blocksAt(0, 0, 0, 0);
      double[][] rings = {{4.6, 3.4, .9}, {4.6, 3.4, 1.7}, {4.6, 3.4, 2.8}, {-1.2, 4.6, 1.1}, {-1.2, 4.6, 2.1}, {-4.4, 11.2, .5}, {-4.4, 11.2, 1.0}};
      for (double[] r : rings) for (int i = 0; i < 48; i++) { double q = Math.PI * i / 24, p = Math.PI * (i + 1) / 24; bar(v(r[0] + Math.cos(q) * r[2], .0, r[1] + Math.sin(q) * r[2]), v(r[0] + Math.cos(p) * r[2], .0, r[1] + Math.sin(p) * r[2]), v(Math.cos(q), 0, Math.sin(q)), .05, .015, RIPPLE); }
      // lines of light far out, so that the eye finds the surface
      for (int i = 0; i < 70; i++) { double x = -24 + 48 * hash(i, 1, 21), z = -30 + 34 * hash(i, 2, 21), l = .5 + 2.4 * hash(i, 3, 21); box(x - l, -.008, z - .03, x + l, .008, z + .03, RIPPLE); }
      hunterAt(-4.4, 0, 11.2, 150);
      light(-15, 4, -6, 0xffe0b0, 26, 1); light(0, 7, 15, 0xe6fff2, 46, 4); light(-4, -5, 12, 0xbfeedd, 46, 5);
      sun(-14, 26, 50, 0xe4f2ea, .55); sun(6, 9, -60, 0xfff0d6, .8); sun(6, -9, -60, 0xe8f2dc, .5);
   }

   static double[] dawn(double[] d) {
      double y = Math.abs(d[1]), k = d[1] < 0 ? .80 : 1;
      double[] o = grade(y, 0xf4f0dc, 0xbfd8cc, 0x86aeb0, .92);
      double c = cloud(v(d[0], y, d[2]), 5, 31); if (c > .5) { double t = Math.min(1, (c - .5) * 3) * .35; o = mix(o, v(.92, .94, .88), t); }
      // far hills in mist, twice
      double a = Math.atan2(d[0], -d[2]) * 9, h1 = .085 + .05 * n2(a + 60, 1, 1.4, 5) , h2 = .045 + .035 * n2(a + 90, 4, .9, 6);
      if (y < h1) o = mix(o, v(.50, .62, .60), .5); if (y < h2) o = mix(o, v(.40, .54, .52), .5);
      double s = Math.acos(Math.min(1, dot(norm(v(d[0], y, d[2])), norm(v(.0, .135, -1)))));
      if (s < .052) return v(2.6 * k, 2.4 * k, 1.9 * k);
      double g = Math.exp(-s * 7) * .8; o = v(o[0] + g, o[1] + g * .94, o[2] + g * .72);
      return v(o[0] * k * .92, o[1] * k, o[2] * k);
   }

   public static void main(String[] a) throws Exception {
      double k = Double.parseDouble(a[1]);
      GateConceptB3 c = new GateConceptB3();
      c.scene();
      c.heaven = GateConceptB3::dawn;
      c.eye = v(-.4, 3.1, 20.5); c.look = v(.5, .3, 0); c.fov = 66;
      c.ambient = v(.27, .33, .32); c.fog = v(.70, .80, .74); c.fogDepth = 210; c.exposure = .82; c.gloss = 0;
      c.render(new File(a[0]), (int) (1600 * k), (int) (1000 * k), Integer.parseInt(a[2]));
   }
}
