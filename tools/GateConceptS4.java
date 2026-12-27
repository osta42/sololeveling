import com.sololeveling.GateS4Backs;
import java.io.File;
import java.util.*;

/**
 * Concept art for gate s4, The Eclipse Wyrm, and its Lord (docs/gates/s4-eclipse-wyrm.md). Uses GateConcept's ray tracer and the gate's own ground.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptS4.java src/main/java/com/sololeveling/GateS4Backs.java
 * java -cp <tmp> GateConceptS4 docs/shots/gates/worlds <scale> <samples> [scene ...]
 */
public class GateConceptS4 extends GateConcept {
   static final Mat VOID = mat(TILE, 0, .5, 0x17141d, 0x110f16, 0x1f1b27), SCALE = mat(METAL, 0, .8, 0x2c2836, 0x24212d, 0x37323f), HORNB = mat(METAL, 0, .9, 0x3d3848, 0x322e3c, 0x494355),
      LIGHTW = mat(GLOW, 5, 0, 0xffe9c0), CORON = mat(GLOW, 3, 0, 0xffd89a), DAYG = mat(GLOW, 2, 0, 0xffe2a0), NIGHTG = mat(GLOW, 2, 0, 0x9cc0ff),
      PA = mat(BRICK, 0, .1, 0xd9d2a0, 0xcfc894, 0xe2dbac), PB = mat(ROCK, 0, .1, 0xb9a878, 0xad9c6e, 0xc4b384), PC = mat(ROCK, 0, .1, 0xe6dfbe, 0xdcd4b0), PM = mat(CLOTH, 0, .05, 0xc99a5a, 0xbd8e50, 0xd4a666), PN = mat(CLOTH, 0, .05, 0xdcb888, 0xd0ac7c), PF = mat(ROCK, 0, .2, 0xe4dfcc, 0xd8d3c0), PG = mat(ROCK, 0, 0, 0x8ca04a, 0x7e9240, 0x9aae56),
      DA = mat(TILE, 0, .3, 0x3c4660, 0x353e56, 0x444f6a), DB = mat(TILE, 0, .3, 0x262c3e, 0x202536), DC = mat(TILE, 0, .4, 0x55618a, 0x4b567c), DM = mat(CLOTH, 0, .05, 0x3a3f78, 0x32376a), DN = mat(CLOTH, 0, .05, 0x4d4a92, 0x444084), DF = mat(ROCK, 0, .3, 0x7c88a4, 0x707c98), DG = mat(ROCK, .1, 0, 0x1f6a72, 0x195a62), CLOUDM = mat(CLOTH, .12, 0, 0x8d8ea6, 0x82839c, 0x9a9ab0), CLOUDL = mat(CLOTH, .3, 0, 0xc8a898, 0xbc9c8e);

   Mat[] of(int d) { return d == 0 ? new Mat[] {PA, PB, PC, PG, DAYG, PB} : new Mat[] {DA, DB, DC, DG, NIGHTG, DB}; }

   void backs(int arr, int there) {
      blocksAt(0, 0, 0, 0);
      for (int x = -114; x <= 112; x++) for (int z = -60; z <= 116; z++) {
         for (int d = 0; d < ((there & 4) != 0 ? 3 : 2); d++) {
            double h = GateS4Backs.back(d, x, z, arr); if (h < -90) continue;
            double y = Math.floor(h * 2 + .5) / 2, low = GateS4Backs.belly(d, x, z, arr);
            char c = GateS4Backs.skin(d, x, z, arr); Mat[] m = of(d); Mat a = d == 2 ? c == 'l' ? CORON : c == 'b' ? HORNB : VOID : c == 'b' ? m[1] : c == 'c' ? m[2] : c == 'g' ? m[3] : c == 'l' ? m[4] : m[0];
            box(x - .5, Math.max(low, y - 3), z - .5, x + .5, y, z + .5, a);
            if (low < y - 3) box(x - .5, low, z - .5, x + .5, low + 1.2, z + .5, d == 2 ? VOID : m[2]);
            if (c == 'g') for (int k = 0; k < 2; k++) { double q = hash(x + k, d, z) * .8 - .4; bar(v(x + q, y, z - q), v(x + q, y + .5 + .3 * hash(k, x, z), z - q + .3), v(1, 0, 0), .14, .06, m[3]); }
         }
         for (int w = 0; w < 4; w++) { if (w == 1 && (there & 1) == 0) continue; double y = GateS4Backs.wingTop(w, x, z); if (y < -90) continue; char c = GateS4Backs.skin(GateS4Backs.WINGS[w], x, z); boolean p = w < 2; box(x - .5, y - 1, z - .5, x + .5, y + (c == 'f' && GateS4Backs.WINGS[w].front(x, z) < 1.3 ? .9 : 0), z + .5, c == 'f' ? p ? PF : DF : c == 'm' ? p ? PM : DM : p ? PN : DN); }
      }
      for (int k = 0; GateS4Backs.plate(k) != null; k++) for (int s = -1; s <= 1; s += 2) { double[] p = GateS4Backs.plate(k); double x = GateS4Backs.axis(0, p[0]) + s * 5.5, y = GateS4Backs.back(0, x, p[0], arr); for (int i = 0; i < 5; i++) { double t = i / 5.0; bar(v(x + s * t * 1.2, y - .5 + p[2] * t, p[0] + t * 2.2), v(x + s * (t + .22) * 1.2, y - .5 + p[2] * (t + .22), p[0] + (t + .22) * 2.2), v(0, 0, 1), (p[1] * 2) * (1 - t * .85), 1.1 - .7 * t, i > 2 ? PC : PF); } }
      for (int z = 40; z > -52; z -= 6) for (int s = -1; s <= 1; s += 2) { double w = GateS4Backs.half(1, z, arr) * .84, x = GateS4Backs.axis(1, z) + s * w, y = GateS4Backs.back(1, x, z, arr); if (z < -8 && z > -46) continue; double[] a = v(x, y - .6, z); shard(a, v(x + s * 2.4, y + 5, z + 2.6), 1.7, AMETHYST); shard(v(x, y - .5, z + 1), v(x + s * 2.8, y + 2.4, z + 3), 1.1, PALECRY); }
   }

   /** A dragon's neck and head, from where its back ends: blocks; it looks north, away from us, a little to one side. */
   void neck(double x, double y, double z, double side, double k, Mat a, Mat b, Mat horn, Mat glow, Mat belly) {
      blocksAt(x, y, z, 0);
      int n = 10; double[] p = null; double[][] at = new double[n + 1][];
      for (int i = 0; i <= n; i++) { double t = i / (double) n; at[i] = v(side * 15 * t * t, 11 * Math.sin(t * 2.2) * Math.sqrt(t), -34 * t); }
      for (int i = 0; i < n; i++) { double w = (13 - 6.4 * i / n) * k; double[] q = at[i], e = at[i + 1]; bar(q, mix(q, e, 1.12), v(1, 0, 0), w, w * .92, a); bar(mix(q, e, .1), mix(q, e, .8), v(1, 0, 0), w * .72, w * 1.06, b); double[] c = mix(q, e, .5); bar(v(c[0], c[1] - w * .42, c[2]), v(e[0], e[1] - w * .4, e[2]), v(1, 0, 0), w * .6, w * .3, belly); for (int s = -1; s <= 1; s += 2) shard(v(c[0] + s * w * .3, c[1] + w * .38, c[2]), v(c[0] + s * w * .52, c[1] + w * .5 + 2.6 * k, c[2] + 3.4 * k), 1.5 * k, horn); }
      double[] h = at[n]; blocksAt(x + h[0], y + h[1], z + h[2], -side * 46); head(k, a, b, horn, glow, belly);
   }

   /** Twelve long, its joint at the origin; it looks to -z. Blocks. */
   void head(double k, Mat a, Mat b, Mat horn, Mat glow, Mat belly) {
      bar(v(0, 1.2 * k, 1.5 * k), v(0, 1 * k, -4.6 * k), v(1, 0, 0), 6.4 * k, 5.2 * k, a); bar(v(0, 1.4 * k, -3.6 * k), v(0, .5 * k, -9 * k), v(1, 0, 0), 4.6 * k, 3.4 * k, a); bar(v(0, .7 * k, -8 * k), v(0, .1 * k, -12.4 * k), v(1, 0, 0), 3.6 * k, 2.4 * k, a); bar(v(0, 2.6 * k, -2 * k), v(0, 1.5 * k, -11.4 * k), v(1, 0, 0), 1.6 * k, 1.2 * k, b);
      bar(v(0, -2.1 * k, 0), v(0, -2.2 * k, -10.6 * k), v(1, 0, 0), 3.8 * k, 1.3 * k, belly); bar(v(0, -2.7 * k, 0), v(0, -2.7 * k, -8 * k), v(1, 0, 0), 2.6 * k, .9 * k, b);
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 2.5 * k, 3.6 * k, 0), v(s * 2 * k, 2.4 * k, -5.8 * k), v(1, 0, 0), 1.5 * k, 1.1 * k, b); box(s * 2.95 * k - .3 * k, 1.5 * k, -4.4 * k, s * 2.95 * k + .3 * k, 2.4 * k, -2.8 * k, glow); disc(v(s * 1.3 * k, 1.2 * k, -11.6 * k), v(s, .4, 0), .6 * k, .6 * k, 5, b);
         double[] q = v(s * 2.3 * k, 3.4 * k, 1 * k); for (int i = 0; i < 6; i++) { double t = (i + 1) / 6.0; double[] e = v(s * (2.3 + 2.6 * t) * k, (3.4 + 4.6 * t - 1.6 * t * t) * k, (1 + 8.4 * t) * k); limb(q, e, (1.7 - 1.35 * t) * k, horn); q = e; }
         for (int i = 0; i < 4; i++) shard(v(s * 2.8 * k, (1.4 - i * 1.1) * k, 1 * k), v(s * (5.4 - i * .6) * k, (2.2 - i * 1.7) * k, (4.4 - i * .5) * k), 1 * k, i % 2 == 0 ? horn : a);
         for (int i = 0; i < 6; i++) shard(v(s * (1.9 - i * .12) * k, -.6 * k, (-5 - i * 1.2) * k), v(s * (1.9 - i * .12) * k, -1.9 * k, (-5.2 - i * 1.2) * k), .5 * k, BONE); }
   }

   /** Umbral's fore part, units: he looks to +z, his tail goes away behind him and over the edge. About 158 high. */
   void umbral() {
      double[][] sp = {{0, 18, -40, 40}, {0, 24, -14, 44}, {0, 42, 4, 46}, {0, 66, 8, 44}, {0, 88, 2, 36}, {0, 106, -6, 29}, {0, 122, -4, 25}, {0, 134, 8, 22}};
      double[][] tail = {{0, 18, -40, 40}, {14, 14, -76, 37}, {40, 12, -108, 34}, {74, 12, -128, 30}, {112, 8, -128, 26}, {150, -10, -116, 22}, {178, -46, -100, 18}};
      for (int k = 0; k < 2; k++) { double[][] c = k == 0 ? sp : tail; for (int i = 1; i < c.length; i++) { double[] a = v(c[i - 1][0], c[i - 1][1], c[i - 1][2]), b = v(c[i][0], c[i][1], c[i][2]); double w = c[i][3]; for (int j = 0; j < 3; j++) { double t = j / 3.0; double[] q = mix(a, b, t - .06), e = mix(a, b, t + .4); bar(q, e, v(1, 0, 0), w * (1 - .05 * j), w * .86, j % 2 == 0 ? VOID : SCALE); for (int s = -1; s <= 1; s += 2) shard(v(q[0] + s * w * .34, q[1] + (k == 0 && i > 1 ? 0 : w * .36), q[2] - (k == 0 && i > 1 ? w * .36 : 0)), v(q[0] + s * w * .72, q[1] + w * .2 - (k == 0 && i > 1 ? 8 : -8), q[2] - w * .8), 6, HORNB); } } }
      // the plates of his breast, and what he keeps behind them
      for (int i = 0; i < 9; i++) { double y = 26 + i * 9, z = 25 + 6 * Math.sin(i * .5) - (i > 5 ? (i - 5) * 5 : 0), w = 30 - i * 1.8; bar(v(-w / 2, y, z), v(w / 2, y, z), v(0, 1, 0), 6.4, 5, HORNB); bar(v(-w / 2 + 2, y + 4.4, z - 2), v(w / 2 - 2, y + 4.4, z - 2), v(0, 1, 0), 2.4, 4, LIGHTW); }
      for (int s = -1; s <= 1; s += 2) { double[] sh = v(s * 22, 70, 4), el = v(s * 58, 62, 2), wr = v(s * 60, 26, 26), ha = v(s * 58, 7, 36); limb(sh, el, 17, VOID); limb(mix(sh, el, .2), mix(sh, el, .9), 12, SCALE); limb(el, wr, 14, VOID); limb(wr, ha, 12, SCALE); shard(el, v(s * 72, 86, -14), 9, HORNB); disc(sh, v(1, 0, 0), 14, 14, 7, SCALE);
         for (int f = -1; f <= 2; f++) { double[] kn = v(s * 58 + f * 9 - 4, 9, 48), ti = v(s * 58 + f * 12 - 5, 2, 62); limb(ha, kn, 6, VOID); shard(kn, ti, 5, HORNB); } }
      // the crown: rays of the light he has eaten, black in front of it
      double[] c = v(0, 140, 4); ring(c, v(0, .1, 1), 25, 1.6, 2, 40, LIGHTW, 0); ring(c, v(0, .1, 1), 22, 5, 3, 30, VOID, 0);
      for (int i = 0; i < 26; i++) { double a = Math.PI * 2 * i / 26 + .06, r = i % 2 == 0 ? 56 : 42; if (Math.sin(a) < -.8) continue; shard(v(Math.cos(a) * 22, 140 + Math.sin(a) * 22, 3), v(Math.cos(a) * r, 140 + Math.sin(a) * r, -10), 5.4, i % 2 == 0 ? HORNB : SCALE); limb(v(Math.cos(a) * 26, 140 + Math.sin(a) * 26, 2), v(Math.cos(a) * (r - 14), 140 + Math.sin(a) * (r - 14), -3), 1.4, CORON); }
      // the head
      bar(v(0, 146, -6), v(0, 142, 24), v(1, 0, 0), 26, 18, VOID); bar(v(0, 145, 18), v(0, 134, 52), v(1, 0, 0), 19, 12, SCALE); bar(v(0, 138, 46), v(0, 129, 66), v(1, 0, 0), 13, 8, VOID); bar(v(0, 153, -2), v(0, 141, 54), v(1, 0, 0), 5, 4, HORNB);
      bar(v(0, 130, 4), v(0, 112, 50), v(1, 0, 0), 17, 6, VOID); bar(v(0, 132, 16), v(0, 119, 46), v(1, 0, 0), 11, 5, LIGHTW);
      for (int s = -1; s <= 1; s += 2) { ring(v(s * 11.4, 147, 20), v(s, .1, .5), 3.6, 1.2, 1.4, 12, LIGHTW, 0); disc(v(s * 11, 147, 20), v(s, .1, .5), 3, 1, 5, VOID); bar(v(s * 9, 153, 6), v(s * 8, 147, 34), v(1, 0, 0), 6, 4, HORNB); double[] q = v(s * 10, 152, -2); for (int i = 0; i < 5; i++) { double t = (i + 1) / 5.0; double[] e = v(s * (10 + 14 * t), 152 + 16 * t, -2 - 34 * t); limb(q, e, 7 - 5.4 * t, HORNB); q = e; } for (int i = 0; i < 7; i++) { shard(v(s * (8 - i * .5), 136 - i * 1.4, 28 + i * 5), v(s * (8 - i * .5), 127 - i * 1.4, 29 + i * 5), 2.4, BONE); if (i < 5) shard(v(s * (7 - i * .4), 123 - i * 2, 24 + i * 5.4), v(s * (7.4 - i * .4), 131 - i * 2, 24 + i * 5.4), 2, BONE); } }
   }

   void clouds() {
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 300; i++) { double a = Math.PI * 2 * hash(i, 1, 9), r = 20 + 330 * Math.sqrt(hash(i, 2, 9)), x = Math.cos(a) * r, z = Math.sin(a) * r - 60, y = -46 - 14 * hash(i, 3, 9) + r * .03, g = 8 + 15 * hash(i, 4, 9); for (int k = 0; k < 5; k++) { double q = g * (1 - k * .15), dx = (hash(i, k, 21) - .5) * g * 1.4, dz = (hash(i, k, 22) - .5) * g; box(x + dx - q, y + k * 1.9 - 3, z + dz - q * .7, x + dx + q, y + k * 1.9, z + dz + q * .7, k > 2 ? CLOUDL : CLOUDM); } }
      box(-500, -66, -600, 500, -58, 400, CLOUDM);
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs(); double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      for (String name : new String[] {"s4-eclipse-wyrm", "s4-first", "s4-umbral"}) {
         if (args.length > 3 && !Arrays.asList(args).subList(3, args.length).contains(name)) continue;
         GateConceptS4 c = new GateConceptS4(); boolean first = name.endsWith("first"), near = name.endsWith("umbral");
         c.backs(0, 1); c.clouds();
         c.neck(GateS4Backs.axis(0, 2), 0, 3, .9, 1, PA, PB, PF, DAYG, PC); c.neck(36, 0, -55, -1, 1, DA, DB, DF, NIGHTG, DC);
         double lx = first ? 28 : 37, lz = first ? -30 : -24; c.at(lx, 0, lz, first ? -30 : 18, 1.12); c.umbral();
         if (first) { c.hunterAt(-36.4, 0, 93, 184); } else { c.hunterAt(30, 0, -9.5, 150); c.hunterAt(41, 0, -7, 200); }
         c.eye = first ? v(-34.6, 2.4, 100) : near ? v(30, 2.2, -7) : v(23.5, 1.7, -1); c.look = first ? v(-31, 9.5, 20) : near ? v(37, 6, -24) : v(37, 8.6, -26); c.fov = first ? 76 : near ? 56 : 68;
         double[] sd = first ? c.norm(v(.06, .3, -1)) : near ? c.norm(v(.1, .36, -1)) : c.norm(v(13.6, 9.6, -25));
         c.sun(sd[0] * 300, sd[1] * 300 + 30, sd[2] * 300, 0xffe2b8, .9); c.light(c.eye[0] - 30, 50, c.eye[2] + 20, 0xb0b8e8, 2600, 12); if (!first) c.light(lx, 7, lz + 6, 0xffdca0, 260, 2);
         c.ambient = v(.2, .2, .27); c.fog = v(.36, .27, .28); c.fogDepth = 420; c.exposure = 1;
         c.heaven = d -> { double[] a = d[1] > 0 ? grade(d[1], 0xe89a62, 0x4c3f6c, 0x12142c, .55) : rgb(0xb0785c); double q = Math.acos(Math.clamp(d[0] * sd[0] + d[1] * sd[1] + d[2] * sd[2], -1, 1)) * 57.3, k = d[1] > 0 ? .75 : .5; if (q < 7) return v(.012, .01, .018); double an = Math.atan2(d[1] - sd[1], d[0] - sd[0]), ray = .7 + .3 * Math.sin(an * 7) * Math.sin(an * 3 + 1), g = Math.exp(-(q - 7) / 2.2 / ray) * 1.7 + (q < 7.35 ? 2.4 : 0) + Math.exp(-(q - 7) / 14) * .28, st = d[1] > .15 && hash((int) Math.floor(Math.atan2(d[0], d[2]) * 220), (int) Math.floor(Math.asin(d[1]) * 220), 9) > .9972 ? .5 : 0; return v(a[0] * k + g + st, a[1] * k + g * .9 + st, a[2] * k + g * .74 + st); };
         c.render(new File(dir, name + ".png"), (int) (1600 * scale), (int) (1000 * scale), spp);
      }
   }
}
