import com.sololeveling.GateA5Path;
import java.io.File;

/**
 * Concept art for gate a5, The Serpent Stair (docs/gates/a5-serpent-stair.md): the mountain as the hunters first see it.
 * Build and run: javac -d <tmp> src/main/java/com/sololeveling/GateA5Path.java tools/BossConcept.java tools/GateConcept.java tools/GateConceptA5.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptA5 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptA5 extends GateConcept {
   static final Mat
      ST = mat(ROCK, 0, .15, 0x6d746c, 0x626962, 0x7a8178), STD = mat(ROCK, 0, .15, 0x4a514d, 0x414844, 0x545b56), STL = mat(ROCK, 0, .1, 0x9c9a86, 0x8f8d7a, 0xa9a792), COP = mat(METAL, .03, .4, 0x4f9a83, 0x458a75, 0x5aab92), COPD = mat(METAL, 0, .3, 0x35695b, 0x2d5a4e),
      MOSSM = mat(CLOTH, 0, 0, 0x55683a, 0x4b5d33, 0x607442), CRAG = mat(ROCK, 0, .05, 0x575b60, 0x4b4f54, 0x646a6e), CRAGD = mat(ROCK, 0, .05, 0x3a3d42, 0x33363b), LACQR = mat(PLANK, .02, .4, 0x8a2f2a, 0x792723, 0x9a3a32), PINE = mat(CLOTH, 0, 0, 0x2b3f33, 0x243629, 0x34493a), TRUNK = mat(PLANK, 0, 0, 0x42352c), EYEJ = mat(GLOW, 3.4, 0, 0x7dffd0), LANT = mat(GLOW, 3, 0, 0xffb765), TOOTH = mat(ROCK, 0, .3, 0xcfc9b2, 0xc2bca5), MAW = mat(ROCK, 0, 0, 0x14181a), PAVE = mat(TILE, 0, .5, 0x4c5054, 0x44484c, 0x555a5e);

   /** The head, in sixteenths: its neck at the origin, looking to +z. */
   void head(double open) {
      double j = open * 70;
      bar(v(0, 44, -6), v(0, 40, 118), v(1, 0, 0), 150, 74, ST); bar(v(0, 82, 4), v(0, 74, 106), v(1, 0, 0), 104, 20, STD);
      bar(v(0, 34, 110), v(0, 27, 196), v(1, 0, 0), 112, 58, ST); bar(v(0, 26, 190), v(0, 22, 250), v(1, 0, 0), 84, 46, ST); bar(v(0, 60, 104), v(0, 47, 228), v(1, 0, 0), 46, 16, STD); bar(v(0, 28, 246), v(0, 20, 258), v(1, 0, 0), 62, 34, STD);
      for (int i = 0; i < 6; i++) bar(v(0, 86 - i * 4.6, 14 + i * 19), v(0, 92 - i * 5, 26 + i * 19), v(1, 0, 0), 92 - i * 9, 7, i % 2 == 0 ? ST : STD);
      for (int s = -1; s <= 1; s += 2) {
         bar(v(s * 66, 74, 40), v(s * 50, 66, 128), v(s * .4, 1, 0), 26, 24, STD); disc(v(s * 66, 46, 98), norm(v(s, .1, .55)), 19, 10, 10, MAW); disc(v(s * 70, 46, 101), norm(v(s, .1, .55)), 12, 8, 8, EYEJ);
         bar(v(s * 60, 26, 60), v(s * 54, 12, 180), v(0, 1, 0), 20, 12, STL); disc(v(s * 20, 48, 246), norm(v(s * .4, .5, 1)), 8, 8, 7, MAW);
         for (int i = 0; i < 9; i++) shard(v(s * (58 - i * 2.4), 8 - i * .5, 96 + i * 17), v(s * (57 - i * 2.4), -14 - (i % 3 == 0 ? 14 : 0), 99 + i * 17), 11, TOOTH);
         for (int i = 0; i < 5; i++) { double a = .35 + i * .3; bar(v(s * 60 * Math.cos(a), 44 + 40 * Math.sin(a), 6), v(s * (118 + 14 * (i % 2)) * Math.cos(a * .9), 52 + 118 * Math.sin(a), -62 - i * 5), v(0, 0, 1), 30, 5, COP); limb(v(s * 58 * Math.cos(a), 44 + 40 * Math.sin(a), 8), v(s * 134 * Math.cos(a * .9), 54 + 132 * Math.sin(a), -76 - i * 5), 6, COPD); }
         tube(v(s * 40, 22, 238), v(s * 118, -52, 214), -24, 5, COPD); tube(v(s * 118, -52, 214), v(s * 140, -110, 176), 10, 3.5, COPD);
      }
      bar(v(0, -8 - j * .1, 20), v(0, -14 - j, 150), v(1, 0, 0), 118, 26, STL); bar(v(0, -14 - j, 144), v(0, -10 - j * 1.4, 236), v(1, 0, 0), 84, 22, STL);
      for (int i = 0; i < 16; i++) tube(v((hash(i, 1, 2) - .5) * 90, -20 - j, 70 + 9 * i), v((hash(i, 1, 2) - .5) * 96, -58 - 40 * hash(i, 2, 2) - j, 66 + 9 * i), -4, 7, MOSSM);
      for (int i = 0; i < 26; i++) { double x = (hash(i, 3, 2) - .5) * 120, z = 10 + 110 * hash(i, 4, 2); disc(v(x, 80 + 8 * hash(i, 5, 2), z), v(0, 1, 0), 9 + 8 * hash(i, 6, 2), 5, 7, MOSSM); }
   }

   /** Turns what was carved last: pitch (down) and yaw, and puts it down. */
   void tilt(int from, double x, double y, double z, double down, double turn) {
      double p = Math.toRadians(down), q = Math.toRadians(turn);
      for (int i = from; i < boxes.size(); i++) { Box o = boxes.get(i); double[] c = place(v(o.cx, o.cy, o.cz), 0, p, q); o.cx = c[0] + x; o.cy = c[1] + y; o.cz = c[2] + z; double[] h = {o.hx, o.hy, o.hz}, e = new double[3]; for (int r = 0; r < 3; r++) { double[] w = place(v(o.r[r * 3], o.r[r * 3 + 1], o.r[r * 3 + 2]), 0, p, q); for (int k = 0; k < 3; k++) { o.r[r * 3 + k] = w[k]; e[k] += Math.abs(w[k]) * h[r]; } } double[] m = {o.cx, o.cy, o.cz}; for (int k = 0; k < 3; k++) { o.lo[k] = m[k] - e[k]; o.hi[k] = m[k] + e[k]; } }
   }

   static double[] neckAt(double t) { double[] a = v(26.6, 1, 8.6), b = v(25, 21, 0), c = v(4, 27, -2), d = v(3, 16, 16); double u = 1 - t; double[] o = new double[3]; for (int i = 0; i < 3; i++) o[i] = u * u * u * a[i] + 3 * u * u * t * b[i] + 3 * u * t * t * c[i] + t * t * t * d[i]; return o; }

   void pine(double x, double y, double z, double h, int seed) {
      blocksAt(0, 0, 0, 0); limb(v(x, y - 2, z), v(x + .4, y + h, z), .5, TRUNK);
      for (int i = 0; i < 6; i++) { double t = .3 + i * .13, r = h * .34 * (1.15 - t) * (.8 + .5 * hash(i, seed, 3)); for (int k = 0; k < 9; k++) { double a = k * .7 + i + seed; shard(v(x + .3, y + h * t, z), v(x + Math.cos(a) * r * 1.3, y + h * t - .5, z + Math.sin(a) * r * 1.3), r * .75, PINE); } }
   }

   void beams(double z, double y, double w, double h) {
      blocksAt(0, 0, 0, 0); for (int s = -1; s <= 1; s += 2) { limb(v(s * w, y, z), v(s * w * .96, y + h, z), 1.1, LACQR); part(s * w - .9, y, z - .9, s * w + .9, y + 1, z + .9, STD); part(s * (w - 1.6) - .4, y + h - 3.2, z - .4, s * (w - 1.6) + .4, y + h - 2, z + .4, LANT); }
      bar(v(-w - 2.4, y + h + .5, z), v(w + 2.4, y + h + .5, z), v(0, 0, 1), 1.5, 1.1, LACQR); bar(v(-w - 3.4, y + h + 1.6, z), v(w + 3.4, y + h + 1.6, z), v(0, 0, 1), 2.4, .5, ROOFT); bar(v(-w, y + h - 1.6, z), v(w, y + h - 1.6, z), v(0, 0, 1), .8, .7, LACQR);
   }

   /** A bronze back plate stood up as a post, with a lantern. */
   void fin(double x, double y, double z, double h, int s) {
      blocksAt(0, 0, 0, 0); part(x - 1.6, y, z - 1.6, x + 1.6, y + 1.4, z + 1.6, STD); part(x - 1.2, y + 1.4, z - 1.2, x + 1.2, y + 2, z + 1.2, COPD);
      for (int i = 0; i < 5; i++) { double t = i / 5.0; bar(v(x - s * 1.4 * t * t, y + 1.8 + h * t, z), v(x - s * 1.4 * (t + .22) * (t + .22), y + 1.8 + h * (t + .21), z), v(0, 0, 1), 2.6 - 2.1 * t, .7 - .3 * t, i % 2 == 0 ? COP : COPD); }
      limb(v(x - s * .9, y + h * .78, z), v(x - s * 3, y + h * .74, z), .2, COPD); limb(v(x - s * 2.9, y + h * .74, z), v(x - s * 2.9, y + h * .74 - 1.4, z), .1, COPD); part(x - s * 2.9 - .5, y + h * .74 - 2.8, z - .5, x - s * 2.9 + .5, y + h * .74 - 1.4, z + .5, LANT); light(x - s * 2.9, y + h * .74 - 2, z + .9, 0xffb060, 22, .4);
   }

   void scene() {
      land(-86, 86, -30, 88, (x, z) -> Math.abs(x) <= 13 && z >= 74 ? Double.NaN : Math.hypot(x, z) > 88 ? Double.NaN : GateA5Path.rock(x, z, 0) + 1, (x, z, d) -> d == 0 && hash(x, z, 8) > .35 && n2(x, z, 6, 4) > .42 ? MOSSM : n2(x * 1.3, z + d * 2, 5, 9) > .55 ? CRAG : CRAGD);
      for (int x = -13; x <= 13; x++) for (int z = 74; z <= 113; z++) { set(x, -41, z, Math.abs(x) < 4 && hash(x, 1, z) > .1 ? PAVE : hash(x, 2, z) > .5 ? MOSSM : PAVE); if (Math.abs(x) == 13 && z > 78) set(x, -40, z, STD); }
      // the serpent: its back is the stair
      for (int x = -86; x <= 86; x++) for (int z = -40; z <= 86; z++) { double r = Math.hypot(x, z), a = GateA5Path.turn(x, z, 0);
         for (double t = a - 360; t <= GateA5Path.NECK; t += 360) { if (t < GateA5Path.TAIL) continue; double d = r - GateA5Path.far(t), h = GateA5Path.half(t); if (Math.abs(d) > h + .6) continue;
            double y = GateA5Path.step(t), s = Math.toRadians(t) * 46; int top = (int) Math.floor(y - (Math.abs(d) > h - .7 ? 2 : 0)); boolean walk = Math.abs(d) < GateA5Path.WALK && t > GateA5Path.FOOT && t < 276;
            for (int k = top - 9; k < top; k++) { int w = (int) Math.floor(s / 3 + (k % 2 == 0 ? .5 : 0)); set(x, k, z, walk && k == top - 1 ? hash(x, 5, z) > .5 ? PAVE : ST : d < 0 && k < top - 5 ? STL : (w + k) % 3 == 0 ? STD : hash(w, k, 6) > .88 ? MOSSM : ST); }
            if (Math.abs(Math.abs(d) - 5.4) < .75 && t > GateA5Path.FOOT) { double q = ((s % 7) + 7) % 7; int up = q < 1 ? 4 : q < 2 ? 3 : q < 3 ? 2 : 1; if (up > 1 || t < 276) for (int k = 0; k < up; k++) set(x, top + k, z, up > 1 ? COP : STD); } } }
      for (int x = -23; x <= 23; x++) for (int z = -23; z <= 24; z++) if (Math.hypot(x, z) < 23.5) set(x, -1, z, PAVE);
      // the last stair, the gate, neck and head
      for (int x = 22; x <= 32; x++) for (int z = -3; z <= 3; z++) set(-x, 22 - x, z, PAVE);
      blocksAt(0, 0, 0, 0); for (int i = 0; i < 26; i++) { double[] p = neckAt(i / 26.0), q = neckAt((i + 1.3) / 26.0); limb(p, q, 8.4, i % 2 == 0 ? ST : STD); double[] m = mix(p, q, .5); bar(v(m[0], m[1] + 3.6, m[2]), v(m[0] - .4, m[1] + 6.4, m[2]), v(0, 0, 1), 1.4, .5, COP); }
      for (int s = -1; s <= 1; s += 2) { part(-24.2, -1, s * 5 - 1.2, -21.8, 6.5, s * 5 + 1.2, STD); }
      int from = boxes.size(); at(0, 0, 0, 0, 1.35); head(.25); tilt(from, 3, 14.5, 17, 26, -30); blocksAt(0, 0, 0, 0);
      for (int s = -1; s <= 1; s += 2) for (double[] q : new double[][] {{8.5, 97, 11}, {9.5, 84, 13}}) fin(s * q[0], -40, q[1], q[2], s);
      for (int i = 0; i < 90; i++) { double a = 360 * hash(i, 1, 31), r = 30 + 48 * hash(i, 2, 31), x = r * Math.sin(Math.toRadians(a)), z = r * Math.cos(Math.toRadians(a)); if (z < -20 || Math.abs(x) < 15 && z > 66 || r > 72 && z > 20) continue; boolean on = false; for (double t = a - 360; t < 432; t += 360) if (t > -104 && Math.abs(r - GateA5Path.far(t)) < 8.6) on = true; double y = GateA5Path.rock(x, z, 0); if (!on && y > -48) pine(x, y, z, 7 + 6 * hash(i, 3, 31), i); }
      // lanterns up the stair
      blocksAt(0, 0, 0, 0); for (double t = -58; t < 268; t += 9) for (int s = -1; s <= 1; s += 2) { double x = GateA5Path.x(t, s * 5.4, 0), z = GateA5Path.z(t, s * 5.4), y = GateA5Path.step(t) + 1.2; if (z > -12) part(x - .3, y, z - .3, x + .3, y + .7, z + .3, LANT); }
      heaven = GateConceptA5::air;
   }

   /** A storm that has nowhere to go, and one band of evening under it. */
   static double[] air(double[] r) {
      double c = cloud(r, 1.3, 77), y = r[1]; double[] a = grade(Math.max(0, y), 0xe0a860, 0x5a6474, 0x20262f, .7);
      double k = Math.max(0, Math.min(1, (y - .06) * 5)), w = .55 + .75 * c * k; double[] o = v(a[0] * w, a[1] * w, a[2] * w); double g = Math.exp(-30 * Math.pow(r[0] + .16, 2) - 26 * Math.pow(y - .42, 2)) * .55; return v(o[0] + g * .55, o[1] + g * .85, o[2] + g * .85);
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      GateConceptA5 c = new GateConceptA5();
      c.scene();
      for (int s = -1; s <= 1; s += 2) {  }
      c.light(-12, 1, 6, 0x9fe8ff, 160, .3);
      c.hunterAt(1.4, -40, 101, 180 - 176);
      c.sun(-170, 60, 90, 0xffc98a, 1.15); c.sun(90, 160, 60, 0x8fa4b8, .75);
      c.eye = v(3.4, -36.6, 111); c.look = v(-.4, -13, 0); c.fov = 60;
      c.ambient = v(.25, .28, .31); c.fog = v(.40, .42, .43); c.fogDepth = 330; c.exposure = 1.15;
      File dir = new File(args[0]); dir.mkdirs();
      c.render(new File(dir, "a5-serpent-stair.png"), (int) (1600 * scale), (int) (1000 * scale), Integer.parseInt(args[2]));
   }
}
