import java.io.File;
import java.util.*;

/**
 * Concept art for the eight gate worlds and their Lords (docs/gates/README.md). Uses BossConcept's ray tracer.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java
 * java -cp <tmp> GateConcept docs/shots/gates/worlds <scale> <samples> [scene ...]
 */
public class GateConcept extends BossConcept {
   static final Mat
      MUD = mat(ROCK, 0, .15, 0x4a3a30, 0x3d3028, 0x57453a), ASHY = mat(ROCK, 0, .05, 0x5c4a42, 0x4e3f39, 0x6b574c), PUDDLE = mat(TILE, 0, .9, 0x2a1d1c, 0x2e201e),
      BLOODR = mat(CLOTH, 0, .04, 0x8c1a1c, 0x781518, 0xa32325), BANNERB = mat(CLOTH, 0, .04, 0x23303f, 0x1c2733, 0x2c3c4e), BONEW = mat(CLOTH, 0, .2, 0xcfc3a8, 0xbdb196, 0xddd2b8),
      OLDIRON = mat(METAL, 0, .5, 0x5a5250, 0x4c4543, 0x6a615e), RUST = mat(METAL, 0, .3, 0x6e4632, 0x5e3a2a, 0x80543c), REDEYE = mat(GLOW, 7, 0, 0xff5a28), BLACKSUN = mat(GLOW, .02, 0, 0x180404), CORONA = mat(GLOW, 5, 0, 0xffa060),
      BASALT = mat(ROCK, 0, .15, 0x2c2a2e, 0x232126, 0x37343a), FORGEI = mat(METAL, 0, .7, 0x3c3a40, 0x323036, 0x4a474f), MOLTEN = mat(GLOW, 3.2, 0, 0xff7a1c, 0xff9a30, 0xff5a10), HOT = mat(GLOW, 6, 0, 0xffc060), EMBER = mat(GLOW, 1.6, 0, 0xe84a10, 0xff6a18),
      ICE = mat(CRYSTAL, .1, .9, 0x6fb4dc, 0x5aa0d0, 0x8cc8e8, 0x4a8cc0), PALEICE = mat(CRYSTAL, .16, 1, 0xb4def4, 0xa0d0ec, 0xcdeaf8), SNOW = mat(ROCK, 0, .1, 0xd4dfe9, 0xc6d3e0, 0xe2eaf2), DEEPICE = mat(TILE, .03, .9, 0x2e6690, 0x28597f, 0x3674a2), BOLT = mat(GLOW, 6, 0, 0xa8e4ff), LAMPC = mat(GLOW, 5, 0, 0xffd890),
      HULL = mat(PLANK, 0, .1, 0x4c3a2c, 0x403024, 0x5a4636), SAIL = mat(STAINED, 0, .03, 0xa9b4bc, 0x98a4ad, 0xbac4cb),
      WAX = mat(CLOTH, .03, .3, 0xb0741c, 0x9c6416, 0xc48628), WAXD = mat(CLOTH, 0, .2, 0x6a4012, 0x5a350e, 0x7c4c18), HONEY = mat(CRYSTAL, .28, 1, 0xffa818, 0xf09410, 0xffbc38), HONEYL = mat(GLOW, 1.5, 0, 0xff9c20, 0xf08a14), CHITIN = mat(METAL, 0, .9, 0x1e1712, 0x17110d, 0x2a2018), GILT = mat(METAL, .05, .9, 0xd8962a, 0xc48420, 0xeaac42), WING = mat(CRYSTAL, .3, 1, 0xffdc98, 0xf4cc80, 0xffe8b8),
      PETAL = mat(CLOTH, .12, .05, 0xf2a8c4, 0xe894b4, 0xf9c4d6, 0xffdce8), PETALD = mat(CLOTH, .05, .05, 0xd0749c, 0xc06690, 0xe08cae), BARK = mat(PLANK, 0, .05, 0x4a3430, 0x3e2b28, 0x58403a), MOSS = mat(ROCK, 0, .02, 0x5f8a4a, 0x527a40, 0x6e9a56), GRASS = mat(ROCK, 0, .02, 0x7aa858, 0x6a984c, 0x8cb868), LIMESTONE = mat(BRICK, 0, .1, 0xcfc4bc, 0xc0b5ad, 0xdcd2ca), EARTH = mat(ROCK, 0, 0, 0x6c5448, 0x5e483e, 0x7a6052), POOL = mat(TILE, .05, 1, 0x7fb8c4, 0x74aab8), FALLW = mat(GLOW, .9, 0, 0xd8f0f8, 0xc4e6f2),
      SEA = mat(CRYSTAL, .2, .9, 0x0e6a70, 0x0c5c66, 0x148088, 0x0a4e5c), SEAL = mat(CRYSTAL, .5, 1, 0x3cc0b8, 0x54d4c8, 0x2ea8a4), FOAM = mat(CLOTH, .3, .3, 0xd0f4ec, 0xb4e8de), SAND = mat(ROCK, 0, .15, 0x8a8064, 0x7c7258, 0x988e70), WET = mat(TILE, 0, .9, 0x3a4640, 0x323e3a, 0x44524a), CORALP = mat(ROCK, .06, .1, 0xd05a6a, 0xb84a60, 0xe07880), CORALO = mat(ROCK, .06, .1, 0xe08a40, 0xcc7834, 0xf0a058), BIOL = mat(GLOW, 4, 0, 0x60ffe0), LUREL = mat(GLOW, 3.4, 0, 0xffe6a0), SHADOWF = mat(CLOTH, 0, 0, 0x06282e, 0x052228), COPPERG = mat(METAL, 0, .6, 0x5c8a78, 0x4e7a6a, 0x9a6a44, 0x6c9a88),
      DUNE = mat(ROCK, 0, .05, 0xe2c088, 0xd8b47c, 0xeacb96), SUNSTONE = mat(BRICK, 0, .1, 0xd9bd8c, 0xcbae7c, 0xe6cc9e), BRONZE = mat(METAL, 0, .9, 0xb07a38, 0x9c6a2e, 0xc48c46), GLASSW = mat(GLOW, .75, 0, 0xcfe4ea), FALLS = mat(GLOW, 1.5, 0, 0xffdc98, 0xf8ce84, 0xffe6b0), GOLDM = mat(METAL, .1, 1, 0xf0c050, 0xe0ae40, 0xffd46a),
      LACQ = mat(METAL, 0, .7, 0x8a1a1c, 0x761517, 0x9c2224), DARKW = mat(PLANK, 0, .2, 0x33201c, 0x2a1a17, 0x3f2823), ROOFT = mat(BRICK, 0, .3, 0x2a3040, 0x232836, 0x343b4d), COBBLE = mat(TILE, 0, .7, 0x35323c, 0x2d2a34, 0x3f3b47), REDL = mat(GLOW, 1.5, 0, 0xff3418, 0xff4220), ORANGEL = mat(GLOW, 1.8, 0, 0xff8a30), PAPER = mat(GLOW, .62, 0, 0xffb060), PORC = mat(CLOTH, .1, .8, 0xf4efe8, 0xece6de), INK = mat(CLOTH, 0, .1, 0x18141a, 0x120f14), SILKR = mat(CLOTH, 0, .2, 0xb01c28, 0x981722, 0xc42834), SILKB = mat(CLOTH, 0, .15, 0x241a2c, 0x1d1524, 0x2e2238);

   static double n2(double x, double z, double s, int seed) {
      x /= s; z /= s;
      int i = (int) Math.floor(x), j = (int) Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u); w = w * w * (3 - 2 * w);
      return (hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u) * (1 - w) + (hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u) * w;
   }

   interface High { double at(int x, int z); }
   interface Stuff { Mat at(int x, int z, int y); }

   /** Ground as blocks; NaN is a hole. Only what is seen is laid. */
   void land(int x0, int x1, int z0, int z1, High h, Stuff m) {
      for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
         double a = h.at(x, z);
         if (Double.isNaN(a)) continue;
         int top = (int) Math.floor(a), low = top;
         for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { double b = h.at(x + d[0], z + d[1]); low = Math.min(low, Double.isNaN(b) ? top - 3 : (int) Math.floor(b)); }
         for (int y = Math.max(low, top - 40); y <= top; y++) set(x, y - 1, z, m.at(x, z, y == top ? 0 : top - y));
      }
   }

   /** A turned body: pairs of radius and height, in blocks. */
   void lathe(double cx, double cz, double[][] p, int parts, double thick, Mat m) {
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i + 1 < p.length; i++) for (int k = 0; k < parts; k++) {
         double a = Math.PI * 2 * k / parts, c = Math.cos(a), s = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]);
         bar(v(cx + c * p[i][0], p[i][1], cz + s * p[i][0]), v(cx + c * p[i + 1][0], p[i + 1][1], cz + s * p[i + 1][0]), v(-s, 0, c), 2 * Math.PI * r / parts * 1.04, thick, m);
      }
   }

   void chain(double[] a, double[] b, double link, double wd, Mat m) {
      double[] d = sub(b, a);
      int n = (int) (Math.sqrt(dot(d, d)) / link);
      double[] f = norm(d), s = norm(cross(Math.abs(f[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), f)), t = cross(f, s);
      for (int i = 0; i < n; i++) {
         double[] p = mix(a, b, i / (double) n), q = mix(a, b, (i + 1.18) / n), w = (i & 1) == 0 ? s : t;
         double o = link * .3;
         for (int k = -1; k <= 1; k += 2) limb(v(p[0] + w[0] * o * k, p[1] + w[1] * o * k, p[2] + w[2] * o * k), v(q[0] + w[0] * o * k, q[1] + w[1] * o * k, q[2] + w[2] * o * k), wd, m);
         bar(v(p[0] - w[0] * o, p[1] - w[1] * o, p[2] - w[2] * o), v(p[0] + w[0] * o, p[1] + w[1] * o, p[2] + w[2] * o), f, wd, wd, m);
         bar(v(q[0] - w[0] * o, q[1] - w[1] * o, q[2] - w[2] * o), v(q[0] + w[0] * o, q[1] + w[1] * o, q[2] + w[2] * o), f, wd, wd, m);
      }
   }

   void sun(double x, double y, double z, int hex, double power) {
      double d2 = x * x + y * y + z * z;
      light(x, y, z, hex, power * d2, Math.sqrt(d2) * .03);
   }

   void hunterAt(double x, double y, double z, double turn) {
      int from = boxes.size();
      hunter(x, z, turn);
      for (int i = from; i < boxes.size(); i++) { Box b = boxes.get(i); b.cy += y; b.lo[1] += y; b.hi[1] += y; }
   }

   static double[] grade(double dy, int low, int mid, int high, double k) {
      double t = Math.max(0, Math.min(1, dy * 1.15));
      double[] a = rgb(low), b = rgb(mid), c = rgb(high), o = t < .3 ? mix(a, b, t / .3) : mix(b, c, (t - .3) / .7);
      return v(o[0] * k, o[1] * k, o[2] * k);
   }

   /** Soft cloud bands, 0 to 1. */
   static double cloud(double[] d, double s, int seed) {
      double y = Math.max(.04, d[1] + .06), x = d[0] / y, z = d[2] / y;
      return .55 * n2(x * 3, z * 7, s, seed) + .3 * n2(x * 7, z * 15, s, seed + 1) + .15 * n2(x * 15, z * 31, s, seed + 2);
   }

   // ================================================================ 1. the Last Charge
   void lastCharge() {
      High h = (x, z) -> {
         double d = Math.hypot(x, z + 4), hill = 26 * Math.exp(-(Math.pow(x + 6, 2) / 2600 + Math.pow(z + 74, 2) / 900)), side = Math.max(0, Math.abs(x) - 26) * .26;
         double rough = 2.4 * n2(x, z, 9, 3) + 5 * n2(x, z, 26, 4) - 3.4;
         return 1 + (hill + side * .7 + rough * Math.min(1, Math.max(0, d - 15) / 12)) + (d < 17 ? 0 : 0);
      };
      land(-110, 110, -120, 26, h, (x, z, y) -> y > 0 ? MUD : n2(x, z, 4, 9) > .76 && h.at(x, z) < 3 ? PUDDLE : hash(x, 1, z) > .5 ? ASHY : MUD);
      blocksAt(0, 0, 0, 0);
      // spears, banners and the fallen, thickest up the hill
      for (int i = 0; i < 1500; i++) {
         double x = (hash(i, 1, 1) - .5) * 190, z = 14 - hash(i, 2, 1) * 120, d = Math.hypot(x, z + 4);
         if (d < 15 || z > -4 && Math.abs(x) < 24 || Math.abs(x - z * .02) < 3.4 && z > -60) continue;
         double y = Math.floor(h.at((int) Math.floor(x), (int) Math.floor(z))), l = 3 + 3 * hash(i, 3, 1), tx = (hash(i, 4, 1) - .5) * 2.6, tz = (hash(i, 5, 1) - .5) * 2.6;
         double[] b = v(x, y - .3, z), t = v(x + tx, y + l, z + tz);
         limb(b, t, .13, i % 3 == 0 ? OLDIRON : DARKW);
         if (i % 7 == 0) { t[1] += 3; limb(b, t, .2, DARKW); double q = hash(i, 6, 1) > .5 ? 1 : -1; Mat m = i % 2 == 0 ? BLOODR : BANNERB; for (int k = 0; k < 4; k++) bar(v(t[0] + q * (.2 + k * .75), t[1] - .2 - k * .12, t[2] + .15 * (k & 1)), v(t[0] + q * (.4 + k * .75), t[1] - 3 - 2.6 * hash(i, k, 8), t[2] + .4 * (k & 1)), v(1, 0, 0), .8, .1, m); }
         else shard(t, v(t[0] + tx * .16, t[1] + .8, t[2] + tz * .16), .26, STEEL);
         if (i % 5 == 0) { at(x + 1, y, z, hash(i, 7, 1) * 360, 1); box(-4, 0, -9, 4, 4, 3, i % 2 == 0 ? OLDIRON : BLOODR); box(-3, 0, 4, 3, 5, 10, BONEW); limb(v(4, 2, -4), v(12, 1, 3), 3, OLDIRON); disc(v(-10, 3, 0), v(.4, 1, .2), 7, 1, 5, i % 2 == 0 ? BLOODR : BANNERB); blocksAt(0, 0, 0, 0); }
      }
      // two war towers and a fallen giant's engine, black against the light
      for (int s = -1; s <= 1; s += 2) {
         double tx = s * 47 - 4, tz = -62 - (s < 0 ? 10 : 0), ty = h.at((int) tx, (int) tz) - 1;
         blocksAt(tx, ty, tz, s * 9);
         for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) limb(v(a * 7, 0, b * 7), v(a * 5, 46, b * 5), 1.5, HULL);
         for (int f = 0; f < 6; f++) { double w = 7 - f * .33; box(-w - .6, 3 + f * 8, -w - .6, w + .6, 4 + f * 8, w + .6, HULL); if (f < 5) { limb(v(-w, 4 + f * 8, w), v(w, 11 + f * 8, w), .7, DARKW); limb(v(w, 4 + f * 8, w), v(-w, 11 + f * 8, w), .7, DARKW); if ((f + s) % 2 != 0) for (int k = -3; k <= 3; k++) if (hash(k, f, s + 5) > .25) box(k * 1.9 - .9, 4 + f * 8, w + .3, k * 1.9 + .9, 10 + f * 8 + 1.5 * hash(k, f, 3), w + .8, HULL); } }
         for (int k = 0; k < 7; k++) { double x = -6 + k * 2; bar(v(x, 43, 6.4), v(x, 28 - 8 * hash(k, s, 2), 7.4), v(1, 0, 0), 2, .25, s < 0 ? BLOODR : BANNERB); }
         limb(v(0, 46, 0), v(1, 60, 0), .7, DARKW); for (int k = 0; k < 6; k++) bar(v(1 + s * k * 1.8, 59 - k * .4, .3 * (k & 1)), v(1 + s * (k * 1.8 + .3), 51 - 2 * hash(k, 4, 4), .5), v(1, 0, 0), 1.9, .25, s < 0 ? BLOODR : BANNERB);
         instance(0xff7030, 260, tx, ty + 14, tz + 12);
         for (int k = 0; k < 5; k++) box(-5 + k * 2.2, 11.9, 5.8 + (k & 1), -4 + k * 2.2, 14 + hash(k, 1, 1) * 3, 6.8 + (k & 1), MOLTEN);
      }
      // the black sun
      blocksAt(-52, 150, -330, 0);
      disc(v(0, 0, 0), v(.02, -.1, 1), 47, 1, 24, CORONA); disc(v(0, 0, 3), v(.02, -.1, 1), 43.5, 1, 24, BLACKSUN);
      heaven = d -> {
         double c = cloud(d, 1.2, 5), g = Math.exp(-6 * (Math.pow(d[0] + .14, 2) + Math.pow(d[1] - .4, 2)));
         double[] a = grade(d[1], 0xe0582a, 0x7a2420, 0x24121c, .75);
         double k = .55 + .9 * c * c * 1.6 + g * .8;
         return v(a[0] * k + g * .42, a[1] * k + g * .13, a[2] * k + g * .05);
      };
   }

   void marshal() {
      // the horse, bones under a torn cloth
      box(-5, 30, -20, 5, 42, 14, INK);
      for (int i = 0; i < 7; i++) for (int s = -1; s <= 1; s += 2) { double z = 10 - i * 4; limb(v(s * 2, 42, z), v(s * 7.6, 37, z + .6), 1.4, BONEW); limb(v(s * 7.6, 37, z + .6), v(s * 5.4, 28, z + 1.4), 1.3, BONEW); }
      double[][] leg = {{-5, 12, 6, 14, 18}, {5, 12, 10, 24, 22}, {-5, -18, -24, -18, -26}, {5, -18, -15, -20, -14}};
      for (double[] l : leg) { boolean f = l[1] > 0; double up = f && l[0] > 0 ? 9 : 0; limb(v(l[0], 34, l[1]), v(l[0] * 1.1, 19 + up, l[2] + (f ? 4 : 0)), 4.6, INK); limb(v(l[0] * 1.1, 19 + up, l[2] + (f ? 4 : 0)), v(l[0] * 1.1, 5 + up * .7, l[3] - (f ? 2 : 6) + (up > 0 ? 6 : 0)), 2.6, BONEW); box(l[0] * 1.1 - 2.4, up * .7, l[3] - (f ? 3 : 7) + (up > 0 ? 6 : 0) - 1, l[0] * 1.1 + 2.4, 5 + up * .7, l[3] - (f ? 3 : 7) + (up > 0 ? 6 : 0) + 5, OLDIRON); }
      for (int i = 0; i < 5; i++) limb(v(0, 40 + i * 5, 12 + i * 3), v(0, 45 + i * 5, 15 + i * 3), 6 - i * .5, i % 2 == 0 ? BONEW : INK);
      bar(v(0, 66, 26), v(0, 55, 42), v(1, 0, 0), 6, 7, BONEW); bar(v(0, 60, 27), v(0, 51, 38), v(1, 0, 0), 4.4, 2.4, BONEW); box(-3.6, 61, 29, -2.6, 64, 33, REDEYE); box(2.6, 61, 29, 3.6, 64, 33, REDEYE);
      bar(v(0, 70, 25), v(0, 59, 42.5), v(1, 0, 0), 4.6, 1.6, OLDIRON); shard(v(0, 65, 34), v(0, 76, 46), 2.4, STEEL);
      for (int i = 0; i < 9; i++) limb(v(0, 44 + i * 3, 8 + i * 2), v((i & 1) * 3 - 1.5, 38 + i * 3, 1 + i * 1.6), 1.4, INK);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 9; i++) { double z = 16 - i * 4.6; bar(v(s * 6, 43, z), v(s * (9.6 + (i & 1)), 13 + 9 * hash(i, s, 3), z - 1.4), v(0, 0, 1), 4.6, .8, i % 3 == 1 ? GOLD : BLOODR); }
      for (int i = 0; i < 6; i++) limb(v((i - 2.5) * .8, 40, -20), v((i - 2.5) * 2, 12 + 5 * hash(i, 1, 2), -32 - 3 * hash(i, 2, 2)), 1.2, INK);
      // the marshal
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 4, 46, -2), v(s * 9, 37, 8), 5, OLDIRON); limb(v(s * 9, 37, 8), v(s * 9.4, 24, 3), 4, OLDIRON); box(s * 9.4 - 2, 21, 1, s * 9.4 + 2, 24.5, 9, STEEL); }
      box(-5.4, 43, -5, 5.4, 52, 3, INK); box(-8, 51, -6, 8, 66, 4, OLDIRON); bar(v(0, 65, 4.6), v(0, 45, 4.2), v(1, 0, 0), 7, .8, BLOODR); disc(v(0, 60, 5.4), v(0, 0, 1), 2.4, 1, 5, GOLD);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) bar(v(s * 7, 68 - i * 2.4, -1), v(s * (13.6 + i), 63.5 - i * 3, -1), v(0, 0, 1), 11 - i, 1.4, i == 0 ? GOLD : OLDIRON);
      for (int i = 0; i < 9; i++) { double x = -8 + i * 2; bar(v(x, 66, -6), v(x * 2.2 + 5 * hash(i, 1, 9), 34 - 8 * hash(i, 2, 9), -27 - 8 * hash(i, 3, 9)), v(1, 0, 0), 3.4, .8, BLOODR); }
      box(-3.8, 67, -4.6, 3.8, 77, 3.6, OLDIRON); bar(v(0, 77, 4), v(0, 67, 6), v(1, 0, 0), 2.4, 2.4, OLDIRON); box(-3, 72, 3.4, 3, 73.4, 4.4, REDEYE); box(-4.4, 76, -5, 4.4, 77.6, 4, GOLD); for (int i = 0; i < 6; i++) bar(v(0, 78, 2 - i * 1.4), v(0, 88 - i * 1.3, -1 - i * 3), v(1, 0, 0), 1.6, 1.8, BLOODR);
      limb(v(12, 63, -1), v(17, 52, 4), 4, OLDIRON); limb(v(17, 52, 4), v(19, 55, 13), 3.4, OLDIRON); limb(v(17.4, 26, 2), v(23, 118, 30), 1.7, DARKW); shard(v(23, 118, 30), v(24, 134, 35), 4.4, STEEL);
      for (int k = 0; k < 6; k++) bar(v(22.4 + k * 4.4, 113 - k * 1.2, 28 - k), v(22 + k * 4.6, 88 - 9 * hash(k, 3, 3), 24 - k * 1.4), v(1, 0, 0), 4.8, .7, k == 2 ? GOLD : BLOODR);
      limb(v(-12, 63, -1), v(-16, 52, 3), 4, OLDIRON); limb(v(-16, 52, 3), v(-9, 50, 13), 3.4, OLDIRON); tube(v(-8, 50, 14), v(-2, 58, 31), 3, .8, LEATHER);
   }

   // ================================================================ 2. the Giant's Anvil
   void giantsAnvil() {
      // the anvil: face, horn, waist
      for (int x = -27; x <= 27; x++) for (int z = -17; z <= 17; z++) {
         for (int y = -9; y < 0; y++) { boolean edge = Math.abs(x) == 27 || Math.abs(z) == 17; if (y == -1 || edge || y == -9) set(x, y, z, y == -1 ? (Math.abs(z) == 16 || Math.abs(x) == 26) ? OLDBRASS : (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? FORGEI : BASALT : y == -4 ? EMBER : FORGEI); }
         int q = (int) Math.min(11, Math.max(0, 0));
      }
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 12; i++) box(27 + i * 2, -8 + i * .45, -15 + i * 1.15, 29.02 + i * 2, -.6 - i * .1, 15 - i * 1.15, i % 4 == 3 ? OLDBRASS : FORGEI);
      for (int i = 0; i < 14; i++) { double w = 20 - 9 * Math.sin(i / 14.0 * Math.PI * .8), d = 13 - 6 * Math.sin(i / 14.0 * Math.PI * .8); box(-w, -9 - (i + 1) * 3, -d, w, -9 - i * 3 + .02, d, i % 5 == 2 ? OLDBRASS : FORGEI); }
      // cracks in the face, still hot
      for (int k = 0; k < 9; k++) { double x = -20 + k * 5, z = (hash(k, 1, 1) - .5) * 18; for (int j = 0; j < 6; j++) { double a = x + (hash(k, j, 2) - .4) * 4, b = z + (hash(k, j, 3) - .5) * 4; bar(v(x, .02, z), v(a, .02, b), v(0, 1, 0), .06, .28, MOLTEN); x = a; z = b; } }
      // lava far below
      for (int x = -130; x <= 130; x += 4) for (int z = -170; z <= 40; z += 4) { double q = n2(x, z, 17, 2) + .4 * n2(x, z, 6, 3); part(x, -66, z, x + 4, -64 + q * 1.5, z + 4, q > .82 ? BASALT : q > .62 ? EMBER : MOLTEN); }
      // the hall of the giants: a wall of pillars and the furnace mouth
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) { double x = s * (62 + (i & 1) * 5), z = 14 - i * 27; box(x - 8, -66, z - 8, x + 8, 110, z + 8, BASALT); for (int j = 0; j < 9; j++) box(x - 9.5, -50 + j * 19, z - 9.5, x + 9.5, -47 + j * 19, z + 9.5, j % 3 == 0 ? OLDBRASS : FORGEI); box(x - s * 8.6 - .6, -20, z - 1.4, x - s * 8.6 + .6, 62, z + 1.4, EMBER); }
      for (int x = -58; x <= 58; x += 2) for (int y = -66; y < 104; y += 2) {
         double a = x / 29.0, b = (y - 6) / 27.0; boolean mouth = Math.abs(x) < 29 && y > -12 && b < Math.sqrt(Math.max(0, 1 - a * a)) + .1;
         double ex = Math.hypot(Math.abs(x) - 20, y - 56); boolean eye = Math.abs(x) > 11 && Math.abs(x) < 31 && y > 48 + (Math.abs(x) - 11) * .45 && y < 58 + (Math.abs(x) - 11) * .5;
         if (mouth) { part(x, y, -130, x + 2, y + 2, -128, b < -.2 + .4 * n2(x, y, 7, 4) ? HOT : MOLTEN); if (x % 10 == 0) part(x, y, -121, x + 2, y + 2, -119, FORGEI); continue; }
         if (eye) { part(x, y, -126, x + 2, y + 2, -124, MOLTEN); continue; }
         double rim = Math.abs(x) < 33 && y > -16 && (y - 6) / 31.0 < Math.sqrt(Math.max(0, 1 - Math.pow(x / 33.0, 2))) + .1 ? 4 : 0;
         part(x, y, -124, x + 2, y + 2, -118 + rim + 2.4 * ((x / 8 + y / 12 & 1)), rim > 0 ? OLDBRASS : (y % 24 == 0) ? OLDBRASS : BASALT);
      }
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 9, 70, -117), v(s * 40, 84, -114), 9, BASALT); limb(v(s * 34, 92, -118), v(s * 54, 128, -104), 9, BASALT); }
      box(-7, 34, -122, 7, 58, -110, BASALT);
      // chains that carry the anvil
      for (int s = -1; s <= 1; s += 2) { chain(v(s * 24, -3, -14), v(s * 50, 100, -46), 7, 1.7, OLDIRON); chain(v(s * 24, -3, 14), v(s * 54, 100, 26), 7, 1.7, OLDIRON); for (int q = -1; q <= 1; q += 2) ring(v(s * 24, 0, q * 14), v(1, 0, .3), 3.4, 1.3, 1.3, 10, OLDBRASS, 0); }
      // the hammer that never came down
      limb(v(6, 47, -26), v(66, 92, -44), 5, HULL); for (int j = 1; j < 9; j++) limb(mix(v(6, 47, -26), v(66, 92, -44), j / 9.0), mix(v(6, 47, -26), v(66, 92, -44), j / 9.0 + .03), 6.4, OLDBRASS);
      double[] n = norm(v(-.6, .8, .1)), c = v(6, 46, -26); bar(v(c[0] - n[0] * 17, c[1] - n[1] * 17, c[2] - 1.7), v(c[0] + n[0] * 14, c[1] + n[1] * 14, c[2] + 1.4), v(0, 0, 1), 17, 17, FORGEI);
      bar(v(c[0] - n[0] * 20, c[1] - n[1] * 20, c[2] - 2), v(c[0] - n[0] * 16, c[1] - n[1] * 16, c[2] - 1.6), v(0, 0, 1), 19.5, 19.5, OLDBRASS); bar(v(c[0] - n[0] * 20.7, c[1] - n[1] * 20.7, c[2] - 2), v(c[0] - n[0] * 20, c[1] - n[1] * 20, c[2] - 2), v(0, 0, 1), 16, 16, MOLTEN); bar(v(c[0] + n[0] * 11, c[1] + n[1] * 11, c[2] + 1.1), v(c[0] + n[0] * 14.6, c[1] + n[1] * 14.6, c[2] + 1.5), v(0, 0, 1), 18.6, 18.6, OLDBRASS);
      // unfinished work: a giant's sword still glowing at one end
      bar(v(-26, .9, -13), v(-13, .9, -6), v(.5, 0, -1), 3.6, .8, STEEL); bar(v(-14, .95, -6.5), v(-9.5, .95, -4.1), v(.5, 0, -1), 3.4, .8, HOT);
      light(0, 0, -104, 0xff8030, 24000, 26); light(0, -48, 10, 0xff6a20, 5200, 40); light(-40, -40, -40, 0xff6a20, 3600, 30); light(40, -40, -40, 0xff6a20, 3600, 30);
   }

   void smith() {
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 7, 24, 0), v(s * 10, 12, 3), 9, FORGEI); limb(v(s * 10, 13, 3), v(s * 10.6, 2, 0), 8, BASALT); box(s * 10.6 - 6, 0, -5, s * 10.6 + 6, 5, 9, FORGEI); box(s * 10.6 - 4, 11, 5, s * 10.6 + 4, 17, 8.6, OLDBRASS); }
      box(-12, 21, -8, 12, 29, 8, OLDBRASS); for (int i = -2; i <= 2; i++) bar(v(i * 4.4, 28, 8.6), v(i * 5, 9 + Math.abs(i) * 2, 10.4), v(1, 0, 0), 4.2, 1, LEATHER);
      box(-14, 28, -10, 14, 40, 9, BASALT); box(-19, 38, -12, 19, 60, 10, FORGEI); box(-15, 58, -11, 15, 65, 8, FORGEI);
      // the furnace in his chest
      box(-10, 36, 9, 10, 55, 11.6, OLDBRASS); box(-8, 38, 11, 8, 53, 12, HOT); for (int i = -3; i <= 3; i++) box(i * 2.4 - .5, 37, 11.8, i * 2.4 + .5, 54, 13.2, INK); box(-11.4, 54, 9, 11.4, 57, 13.6, OLDBRASS); box(-11.4, 34, 9, 11.4, 37, 13.6, OLDBRASS);
      for (int i = 0; i < 7; i++) { double x = -16 + i * 5.2; bar(v(x, 30, 9.4), v(x + 2 * (hash(i, 1, 1) - .5), 37, 9.6), v(1, 0, 0), .8, .8, MOLTEN); }
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 9, 62, -11), v(s * 12, 86, -17), 5, OLDBRASS); limb(v(s * 11.4, 82, -16), v(s * 12.4, 89, -18), 6.6, FORGEI); disc(v(s * 12.5, 89.4, -18), v(.1 * s, 1, -.2), 2.6, .8, 5, MOLTEN); }
      box(-6, 63, -4, 6, 76, 8, BASALT); bar(v(0, 75, 9), v(0, 61, 11.4), v(1, 0, 0), 9.6, 2, OLDBRASS); box(-4.6, 69.6, 9, -1.4, 71.4, 11.4, HOT); box(1.4, 69.6, 9, 4.6, 71.4, 11.4, HOT); for (int i = -2; i <= 2; i++) box(i * 1.6 - .4, 62.5, 10.6, i * 1.6 + .4, 66.5, 12.6, MOLTEN);
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 5.6, 74, 2), v(s * 14, 79, 5), 4, BONEW); limb(v(s * 14, 79, 5), v(s * 17, 88, 10), 2.8, BONEW); limb(v(s * 17, 88, 10), v(s * 15, 93, 15), 1.5, BONEW); }
      for (int i = 0; i < 7; i++) bar(v(-4.4 + i * 1.5, 63, 10), v(-6 + i * 2, 47 - 6 * hash(i, 4, 1), 14.6), v(1, 0, 0), 1.6, 1, i % 2 == 0 ? EMBER : INK);
      for (int s = -1; s <= 1; s += 2) {
         box(s * 22 - 8, 52, -9, s * 22 + 8, 66, 8, FORGEI); box(s * 23 - 8.6, 63, -10, s * 23 + 8.6, 67, 9, OLDBRASS); for (int k = 0; k < 3; k++) shard(v(s * 23, 66, -5 + k * 5), v(s * 26, 75, -7 + k * 6), 2.6, OLDIRON);
         double[] el = v(s * 31, 41, 5), wr = s > 0 ? v(33, 32, 21) : v(-29, 21, 16);
         limb(v(s * 25, 55, 0), el, 9, BASALT); limb(el, wr, 11, FORGEI); limb(mix(el, wr, .2), mix(el, wr, .45), 13, OLDBRASS); for (int k = 0; k < 3; k++) limb(mix(el, wr, .5 + k * .15), mix(el, wr, .54 + k * .15), 11.8, MOLTEN);
         double[] ha = v(wr[0], wr[1] - 4, wr[2] + 4); limb(wr, ha, 9, BASALT);
      }
      limb(v(33, 8, 18), v(33, 58, 27), 3.4, HULL); limb(v(33, 57, 21), v(33, 63, 38), 15, FORGEI); limb(v(33, 63.4, 38.6), v(33, 64.4, 41), 16.6, OLDBRASS); limb(v(33, 64.3, 41), v(33, 64.7, 42), 12, HOT); limb(v(33, 56, 19), v(33, 57, 21.4), 16.6, OLDBRASS);
      for (int i = 0; i < 3; i++) limb(v(-34 + i * 4, 17, 20), v(-34 + i * 4.6, 10, 26), 3.4, BASALT);
      double[] l = w(v(0, 46, 24)); light(l[0], l[1], l[2], 0xffa040, 90, .8);
   }

   // ================================================================ 3. the Stilled Storm
   static double swell(int x, int z) {
      double w = 5 * Math.sin(x * .07 + z * .05 + 2 * n2(x, z, 30, 7)) + 3.4 * Math.sin(z * .13 - x * .03) + 3 * n2(x, z, 11, 8), d = Math.hypot(x, z);
      return 1 + w * Math.min(1, Math.max(0, d - 15) / 16) * (1 + Math.max(0, -z - 20) * .012);
   }

   void stilledStorm() {
      land(-120, 120, -130, 30, (x, z) -> swell(x, z), (x, z, y) -> { double h = swell(x, z), d = Math.hypot(x, z); return d < 15 ? n2(x, z, 5, 1) > .68 ? SNOW : DEEPICE : y == 0 && h > 5 + 3 * n2(x, z, 7, 2) ? SNOW : y == 0 && n2(x, z, 6, 5) > .7 ? SNOW : hash(x, y, z) > .5 ? DEEPICE : ICE; });
      blocksAt(0, 0, 0, 0);
      // the great wave, stopped as it broke
      for (int i = -52; i <= 52; i++) {
         double t = i / 52.0, H = 62 * (1 - .42 * t * t) + 4 * n2(i, 3, 7, 4), bx = i * 1.9 - 10, bz = -74 + 26 * t * t;
         double[] last = null;
         for (int k = 0; k <= 26; k++) {
            double a = k / 26.0 * Math.PI * 1.3, curl = Math.max(0, k - 9) / 17.0;
            double y = -4 + H * (k < 16 ? Math.sin(Math.min(Math.PI / 2, a * .62)) : 1 - .34 * Math.pow((k - 16) / 10.0, 1.7)), z = bz - 16 * Math.cos(a * .55) * (1 - curl) + 27 * Math.pow(curl, 1.25) + 2 * n2(i, k, 5, 9);
            double[] p = v(bx, y, z);
            if (last != null) bar(last, p, v(1, 0, 0), 2, 2.2 - curl, k > 20 || n2(i * 2, k, 4, 6) > .72 ? PALEICE : (i + k / 3) % 5 == 0 ? PALEICE : ICE);
            last = p;
         }
         for (int q = 0; q < 3; q++) { double l = 3 + 11 * hash(i, q, 11); shard(last, v(last[0] + (hash(i, q, 12) - .5) * 5, last[1] - l * (q == 2 ? -.35 : 1), last[2] + 2 + 6 * hash(i, q, 13)), .8 + 1.1 * hash(i, q, 14), q == 1 ? SNOW : PALEICE); }
      }
      // spray hanging in the air
      for (int i = 0; i < 520; i++) { double x = (hash(i, 1, 31) - .5) * 150, z = -54 + 48 * hash(i, 2, 31), y = 12 + 52 * Math.pow(hash(i, 3, 31), .8) * (1 - Math.abs(x) / 130), s = .2 + .7 * hash(i, 4, 31); box(x, y, z, x + s, y + s, z + s, PALEICE); }
      ship(-31, 10, -36, 62, 24, -9); 
      // lightning that never finished
      double[] p = v(38, 112, -84);
      for (int k = 0; k < 15; k++) { double[] q = v(38 - k * 1.1 + (hash(k, 1, 41) - .5) * 13, 112 - (k + 1) * 7.6, -84 + k * 2.6 + (hash(k, 2, 41) - .5) * 6); limb(p, q, 1.5, BOLT); if (k % 3 == 1) { double[] b = p; for (int j = 0; j < 4; j++) { double[] e = v(b[0] + (hash(k, j, 42) - .25) * 11, b[1] - 6, b[2] + (hash(k, j, 43) - .5) * 6); limb(b, e, .7 - j * .12, BOLT); b = e; } } if (k % 4 == 2) light(q[0], q[1], q[2] + 4, 0x90d8ff, 1300, 3); p = q; }
      heaven = d -> {
         double[] a = grade(d[1], 0x2c5870, 0x122a44, 0x060d1c, .5);
         double u = Math.atan2(d[0], -d[2]) * 6, w = .3 + .12 * Math.sin(u * .8) + .06 * Math.sin(u * 2.1), g = Math.exp(-Math.pow((d[1] - w) * (d[1] > w ? 5 : 16), 2)) * (.5 + .5 * n2(u * 9, 0, 1, 3)), w2 = .52 + .1 * Math.sin(u * .6 + 2), g2 = Math.exp(-Math.pow((d[1] - w2) * (d[1] > w2 ? 6 : 18), 2)) * (.4 + .6 * n2(u * 7, 5, 1, 4));
         double st = hash((int) Math.floor(Math.atan2(d[0], d[2]) * 200), (int) Math.floor(Math.asin(d[1]) * 200), 7) > .9955 ? .5 : 0;
         return v(a[0] + .04 * g + .16 * g2 + st, a[1] + .55 * g + .14 * g2 + st, a[2] + .36 * g + .42 * g2 + st);
      };
   }

   /** A two-masted ship, bow along its own +z, rolled and pitched. */
   void ship(double x, double y, double z, double turn, double roll, double pitch) {
      int from = boxes.size(), lit = lights.size();
      blocksAt(0, 0, 0, 0);
      for (int i = -14; i <= 14; i++) {
         double t = i / 14.0, w = 6.6 * Math.sqrt(Math.max(.02, 1 - Math.pow(Math.max(0, t), 2.6))) * (t < -.8 ? .92 : 1), sheer = 2.4 * t * t, z0 = i * 1.5;
         for (int s = -1; s <= 1; s += 2) { double[] a = v(0, -7 + 1.6 * t * t, z0), b = v(s * w * .8, -4 + sheer * .6, z0), c = v(s * w, 2 + sheer, z0), e = v(s * w * .94, 4.6 + sheer + (t < -.5 ? 4 : 0), z0); if (!(s > 0 && i > -3 && i < 3)) bar(a, b, v(0, 0, 1), 1.56, .6, HULL); bar(b, c, v(0, 0, 1), 1.56, .6, HULL); bar(c, e, v(0, 0, 1), 1.56, .5, i % 4 == 0 ? OLDBRASS : HULL); }
         box(-w, 1.6 + sheer + (t < -.5 ? 4 : 0), z0 - .78, w, 2 + sheer + (t < -.5 ? 4 : 0), z0 + .78, OAK);
      }
      limb(v(0, 5, 20), v(0, 12, 32), .9, HULL);
      for (int m = 0; m < 2; m++) { double mz = m == 0 ? 7 : -7, h = m == 0 ? 33 : 28; limb(v(0, 0, mz), v(0, h, mz), 1.1, HULL); for (int k = 0; k < 3; k++) { double yy = 12 + k * 8, w = 10 - k * 2.2; if (yy > h) break; limb(v(-w, yy, mz + .7), v(w, yy, mz + .7), .6, HULL); if (k > 0) for (int q = 0; q < 8; q++) { double u = -w + (q + .5) * w / 4, bow = 2.4 * Math.sin((q + .5) / 8 * Math.PI); if (hash(q, k, m + 3) < .16) continue; bar(v(u, yy - .3, mz + 1), v(u * 1.05, yy - 4, mz + 1.4 + bow), v(1, 0, 0), w / 4 + .06, .2, SAIL); bar(v(u * 1.05, yy - 4, mz + 1.4 + bow), v(u * 1.1, yy - 7.4 + 3 * hash(q, k, 5), mz + 1), v(1, 0, 0), w / 4 + .06, .2, SAIL); } for (int q = 0; q < 9; q++) shard(v(-w + q * w / 4, yy - .2, mz + .7), v(-w + q * w / 4, yy - 1.5 - 2.4 * hash(q, k, 7), mz + .7), .4, PALEICE); }
         for (int s = -1; s <= 1; s += 2) for (int q = 0; q < 3; q++) limb(v(s * 6.4, 4, mz - 2 + q * 2), v(0, h - 5, mz), .16, LEATHER); }
      box(-1.2, 11, -22.6, 1.2, 14, -20.4, LAMPC); light(0, 12.5, -24, 0xffd080, 160, 1); box(-4, 4, -21.7, 4, 7.6, -21.2, LAMPC);
      double a = Math.toRadians(roll), b = Math.toRadians(pitch), c = Math.toRadians(turn);
      for (int i = from; i < boxes.size(); i++) { Box o = boxes.get(i); double[] p = place(v(o.cx, o.cy, o.cz), a, b, c); o.cx = p[0] + x; o.cy = p[1] + y; o.cz = p[2] + z; double[] h = {o.hx, o.hy, o.hz}, e = new double[3]; for (int r = 0; r < 3; r++) { double[] q = place(v(o.r[r * 3], o.r[r * 3 + 1], o.r[r * 3 + 2]), a, b, c); for (int k = 0; k < 3; k++) { o.r[r * 3 + k] = q[k]; e[k] += Math.abs(q[k]) * h[r]; } } double[] m = {o.cx, o.cy, o.cz}; for (int k = 0; k < 3; k++) { o.lo[k] = m[k] - e[k]; o.hi[k] = m[k] + e[k]; } }
      for (int i = lit; i < lights.size(); i++) { Light l = lights.get(i); double[] p = place(v(l.x, l.y, l.z), a, b, c); l.x = p[0] + x; l.y = p[1] + y; l.z = p[2] + z; }
   }

   static double[] place(double[] p, double roll, double pitch, double turn) {
      double x = p[0] * Math.cos(roll) - p[1] * Math.sin(roll), y = p[0] * Math.sin(roll) + p[1] * Math.cos(roll), z = p[2];
      double y2 = y * Math.cos(pitch) - z * Math.sin(pitch), z2 = y * Math.sin(pitch) + z * Math.cos(pitch);
      return v(x * Math.cos(turn) + z2 * Math.sin(turn), y2, -x * Math.sin(turn) + z2 * Math.cos(turn));
   }

   void helmsman() {
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 4, 28, 0), v(s * 6, 14, s * 3), 6, INK); limb(v(s * 6, 15, s * 3), v(s * 6.6, 2, s * 2 - 1), 6.4, LEATHER); box(s * 6.6 - 3.4, 0, s * 2 - 5, s * 6.6 + 3.4, 4, s * 2 + 5, LEATHER); shard(v(s * 7, 6, 2), v(s * 11, 15, 5), 3, PALEICE); }
      for (int i = 0; i < 13; i++) { double a = Math.PI * 2 * i / 13 + .3; if (Math.sin(a) > .8) continue; double low = 5 + 6 * hash(i, 1, 1); bar(v(Math.cos(a) * 7, 34, Math.sin(a) * 5), v(Math.cos(a) * 13, low, Math.sin(a) * 11), v(-Math.sin(a), 0, Math.cos(a)), 6, 1, BANNERB); if (i % 2 == 0) shard(v(Math.cos(a) * 12.4, low + 3, Math.sin(a) * 10.6), v(Math.cos(a) * 14, low - 5, Math.sin(a) * 12), 1.6, PALEICE); }
      box(-7, 31, -5, 7, 36, 5, LEATHER); box(-2, 30.6, 4.6, 2, 36, 6, GOLD); box(-8.6, 35, -5.6, 8.6, 56, 5.6, BANNERB); bar(v(0, 55, 6), v(0, 36, 6.4), v(1, 0, 0), 5, .8, SAIL); for (int i = 0; i < 4; i++) for (int s = -1; s <= 1; s += 2) box(s * 4 - .8, 40 + i * 4, 5.6, s * 4 + .8, 41.6 + i * 4, 6.6, GOLD);
      for (int s = -1; s <= 1; s += 2) { box(s * 11 - 4, 50, -5, s * 11 + 4, 58, 5, BANNERB); for (int i = 0; i < 5; i++) shard(v(s * 11, 56, -3 + i * 1.6), v(s * (15 + i % 2 * 4), 66 + 5 * hash(i, s, 2), -8 + i * 4), 3.2, i % 2 == 0 ? ICE : PALEICE); }
      box(-4, 57, -4, 4, 67, 4, SKIN); box(-3, 61.6, 3.8, -1, 63, 4.6, BOLT); box(1, 61.6, 3.8, 3, 63, 4.6, BOLT); for (int i = 0; i < 8; i++) shard(v(-3.6 + i, 59.4, 4), v(-4.8 + i * 1.35, 46 - 6 * hash(i, 5, 5) + Math.abs(i - 3.5) * 2, 8.6), 1.7, i % 3 == 0 ? SNOW : PALEICE);
      bar(v(-10, 67, 1), v(10, 67, 1), v(0, 0, 1), 11, 1.6, INK); box(-5, 67, -5, 5, 73, 4, INK); bar(v(-10, 67, 5), v(0, 73, 7), v(0, 1, 0), 5, 1.2, INK); bar(v(10, 67, 5), v(0, 73, 7), v(0, 1, 0), 5, 1.2, INK); box(-1, 69, 7, 1, 72, 8, GOLD);
      // the wheel on his back, a halo of spokes
      ring(v(0, 56, -10), v(0, 0, 1), 21, 2.4, 2.4, 18, HULL, 0); ring(v(0, 56, -8.6), v(0, 0, 1), 21, .9, .6, 18, OLDBRASS, 0); disc(v(0, 56, -10), v(0, 0, 1), 5, 4, 6, OLDBRASS);
      for (int i = 0; i < 8; i++) { double a = Math.PI * 2 * i / 8 + .2, c = Math.cos(a), s = Math.sin(a); limb(v(0, 56, -10), v(c * 27, 56 + s * 27, -10), 1.7, HULL); limb(v(c * 24, 56 + s * 24, -10), v(c * 30, 56 + s * 30, -10), 2.6, HULL); for (int k = 0; k < 2; k++) shard(v(c * (18 + k * 6), 55 + s * (18 + k * 6), -10), v(c * (18 + k * 6), 49 + s * (18 + k * 6) - 4 * hash(i, k, 9), -10), 1.2, PALEICE); }
      // the anchor
      limb(v(12, 53, 0), v(18, 41, 5), 5, BANNERB); limb(v(18, 41, 5), v(20, 40, 15), 4.4, BANNERB); limb(v(20, 40, 15), v(20.4, 39, 19), 4, SKIN); limb(v(-12, 53, 0), v(-17, 42, 4), 5, BANNERB); limb(v(-17, 42, 4), v(-15, 32, 12), 4.4, BANNERB); limb(v(-15, 32, 12), v(-14.6, 29, 14), 4, SKIN);
      limb(v(20, 62, 13), v(21, 8, 22), 3, OLDIRON); bar(v(12, 57, 13.6), v(29, 58, 13.4), v(0, 0, 1), 2.6, 2.6, HULL); double[] last = v(21, 8, 22); for (int s = -1; s <= 1; s += 2) { double[] a = v(21, 7, 22), b = v(21 + s * 9, 9, 22), c = v(21 + s * 15, 18, 21); limb(a, b, 3.2, OLDIRON); limb(b, c, 2.8, OLDIRON); shard(v(21 + s * 16, 15, 21), v(21 + s * 13.6, 25, 20.6), 4.2, OLDIRON); shard(b, v(21 + s * 10, 0, 23), 1.6, PALEICE); }
      ring(v(20, 65, 12.6), v(.3, 0, 1), 3, 1, 1, 8, OLDIRON, 0); chain(v(20, 64, 12), v(-14, 29, 15), 3.4, .7, OLDIRON);
   }

   // ================================================================ 4. the Amber Court
   void hexes(double[] c, double[] n, double r, Mat rim, Mat fill, double deep) {
      n = norm(n);
      double[] u = norm(cross(Math.abs(n[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), n)), q = cross(n, u);
      for (int i = 0; i < 6; i++) { double a = Math.PI / 3 * i, b = a + Math.PI / 3; double[] p = new double[3], s = new double[3]; for (int k = 0; k < 3; k++) { p[k] = c[k] + r * (u[k] * Math.cos(a) + q[k] * Math.sin(a)); s[k] = c[k] + r * (u[k] * Math.cos(b) + q[k] * Math.sin(b)); } bar(p, s, n, deep, r * .2, rim); }
      if (fill != null) disc(v(c[0] - n[0] * deep * .3, c[1] - n[1] * deep * .3, c[2] - n[2] * deep * .3), n, r * .84, .4, 3, fill);
   }

   void amberCourt() {
      blocksAt(0, 0, 0, 0);
      // six-sided cells for a floor
      double r = 2.1, dx = r * 1.5, dz = r * Math.sqrt(3);
      for (int i = -16; i <= 16; i++) for (int j = -22; j <= 10; j++) { double x = i * dx, z = (j + (i & 1) * .5) * dz, d = Math.hypot(x, z); if (d > 27 && !(Math.abs(x) < 6 && z > 0) || z > 34) { if (d < 50 && hash(i, j, 3) > .3) disc(v(x, -6 - 3 * hash(i, j, 2), z), v(0, 1, 0), r, 1, 3, hash(i, j, 6) > .5 ? HONEY : WAXD); continue; } boolean pool = hash(i, j, 5) > .8 && d > 9; hexes(v(x, -.5, z), v(0, 1, 0), r, WAXD, null, 1); disc(v(x, pool ? -.7 : -.3, z), v(0, 1, 0), r * .92, .5, 3, pool ? HONEY : hash(i, j, 7) > .5 ? WAX : WAXD); }
      // the walls: cells upon cells, some lit, bending inward to a roof
      for (int row = 0; row < 34; row++) { double t = row / 34.0, y = -8 + row * 4.3 * (1 - t * .25), R = 52 + 9 * Math.sin(t * Math.PI) - 38 * t * t * t; int n = (int) (2 * Math.PI * R / 5.2); for (int k = 0; k < n; k++) { double a = Math.PI * 2 * (k + (row & 1) * .5) / n, wob = 5 * n2(k * 12.0 / n * 5, row, 4, 12); double x = Math.cos(a) * (R + wob), z = Math.sin(a) * (R + wob) - 4; if (z > 42) continue; double q = n2(a * 14 + 50, row, 4, 13); double[] nn = v(-Math.cos(a), -.15 - t * .7, -Math.sin(a)); hexes(v(x, y, z), nn, 2.95, hash(k, row, 1) > .3 ? WAX : WAXD, q > .8 ? HONEYL : q > .64 ? HONEY : q > .42 ? WAXD : INK, 3); } }
      // great combs hanging like curtains
      double[][] comb = {{-27, -30, 20, 46}, {25, -34, -24, 52}, {-39, -10, 62, 34}, {38, -12, -58, 38}, {0, -47, 0, 40}};
      for (int c = 0; c < comb.length; c++) { double cx = comb[c][0], cz = comb[c][1], tr = Math.toRadians(comb[c][2]), len = comb[c][3]; double[] nn = v(Math.sin(tr), 0, Math.cos(tr)), side = v(Math.cos(tr), 0, -Math.sin(tr)); for (int i = -5; i <= 5; i++) for (int j = 0; j < len / 2.9; j++) { double low = 92 - len * (1 - .5 * Math.pow(Math.abs(i) / 5.5, 2)) ; double y = 92 - j * 2.95 - (i & 1) * 1.45; if (y < low) continue; double q = hash(i, j, c + 20); hexes(v(cx + side[0] * i * 2.6, y, cz + side[2] * i * 2.6), nn, 1.75, WAX, q > .9 ? HONEYL : q > .5 ? HONEY : WAXD, 2); } }
      // honey falling in ropes
      for (int i = 0; i < 9; i += 2) { double a = 3.5 + i * .5, x = Math.cos(a) * (30 + 6 * hash(i, 1, 9)), z = Math.sin(a) * 34 - 2; limb(v(x, 86, z), v(x + .5, -6, z), .7 + .8 * hash(i, 2, 9), HONEY); disc(v(x, -5, z), v(0, 1, 0), 4, 1.4, 5, HONEY); instance(0xffa020, 90, x * .86, 9, z * .86); }
      // brood lamps
      for (int i = 0; i < 10; i++) { double a = Math.PI * 2 * i / 10 + .3, x = Math.cos(a) * 24, z = Math.sin(a) * 24; if (z > 18) continue; double h = 3.4 + 3 * hash(i, 3, 3); limb(v(x, 0, z), v(x * .97, h, z * .97), .8, WAXD); lathe(x * .97, z * .97, new double[][] {{.5, h}, {1.5, h + 1}, {1.8, h + 2.4}, {1.2, h + 4}, {.2, h + 5}}, 6, .25, HONEYL); instance(0xffa828, 45, x * .8, h + 3, z * .8); blocksAt(0, 0, 0, 0); }
   }

   void queen() {
      // she hangs above the floor
      double b = 34;
      box(-5, b + 14, -5, 5, b + 26, 5, CHITIN); box(-7.4, b + 24, -6, 7.4, b + 37, 6, CHITIN); bar(v(0, b + 36, 6.4), v(0, b + 18, 5.6), v(1, 0, 0), 7, 1.4, GILT); for (int i = 0; i < 3; i++) bar(v(-5 + i * .6, b + 33 - i * 5, 6.8), v(5 - i * .6, b + 33 - i * 5, 6.8), v(0, 1, 0), 1.2, 1.2, HONEYL);
      limb(v(0, b + 16, 0), v(0, b + 6, -5), 5, CHITIN);
      double[] p = v(0, b + 6, -6); double[][] ab = {{0, b, -12, 11}, {0, b - 9, -17, 16}, {0, b - 20, -18, 18}, {0, b - 31, -14, 15}, {0, b - 40, -7, 10}, {0, b - 46, 0, 5}};
      for (int i = 0; i < ab.length; i++) { double[] q = v(ab[i][0], ab[i][1], ab[i][2]); double w0 = ab[i][3]; limb(mix(p, q, .1), mix(p, q, .72), w0, CHITIN); limb(mix(p, q, .02), mix(p, q, .74), w0 * .86 + 1.6, i % 2 == 0 ? CHITIN : GILT); limb(mix(p, q, .7), mix(p, q, 1.1), w0 * .86, HONEYL); p = q; }
      shard(p, v(0, b - 62, 12), 3, GILT);
      // face and crown
      box(-4.4, b + 38, -4, 4.4, b + 49, 4, CHITIN); bar(v(0, b + 49, 4.6), v(0, b + 37, 5.6), v(1, 0, 0), 6, 1.4, GILT); for (int s = -1; s <= 1; s += 2) { bar(v(s * 2, b + 42, 5.4), v(s * 5, b + 47, 3.6), v(0, 0, 1), 2.4, 2.4, HONEYL); limb(v(s * 1.4, b + 37.6, 5), v(s * 2.4, b + 33.4, 7), 1, CHITIN); limb(v(s * 2, b + 49, 3), v(s * 8, b + 62, 9), 1, CHITIN); limb(v(s * 8, b + 62, 9), v(s * 14, b + 63, 15), .8, GILT); }
      for (int i = -3; i <= 3; i++) shard(v(i * 1.5, b + 48, 0), v(i * 4, b + 62 - Math.abs(i) * 2.6, -3), 1.9, i % 2 == 0 ? GILT : HONEYL);
      // ruff
      for (int i = 0; i < 11; i++) { double a = Math.PI * (-.1 + 1.2 * i / 10); bar(v(Math.cos(a) * 5, b + 36 + Math.sin(a) * 3, -3), v(Math.cos(a) * 14, b + 38 + Math.sin(a) * 14, -7), v(0, 0, 1), 1.2, 3.4, i % 2 == 0 ? GILT : CHITIN); }
      // wings
      for (int s = -1; s <= 1; s += 2) { double[][] w = {{52, 74, 11}, {58, 52, 10}, {44, 26, 8}, {30, 8, 6}}; for (int i = 0; i < 4; i++) { double[] a = v(s * 5, b + 30 - i * 2, -6), e = v(s * w[i][0], b + w[i][1] - 6, -16 - i * 3), f = norm(sub(e, a)), up = v(-f[1] * s, f[0] * s, 0); for (int k = 0; k < 5; k++) { double t = (k - 2) / 2.0; double[] q = v(a[0] + (e[0] - a[0]) * (1 - .1 * t * t) + up[0] * t * w[i][2] * .5, a[1] + (e[1] - a[1]) * (1 - .1 * t * t) + up[1] * t * w[i][2] * .5, e[2] - .3 * k); bar(mix(a, q, .04), q, up, w[i][2] * .24, .35, WING); if (k % 2 == 0) limb(a, q, .7, GILT); } } }
      // arms: two for the glaives, two folded
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 7, b + 34, 0), v(s * 17, b + 30, 5), 2.8, CHITIN); limb(v(s * 17, b + 30, 5), v(s * 21, b + 21, 16), 2.4, GILT); double[] h = v(s * 21, b + 21, 16); shard(h, v(s * 27, b - 14, 34), 4, GILT); shard(h, v(s * 19, b + 40, 6), 2.6, CHITIN); limb(v(s * 6, b + 26, 3), v(s * 11, b + 20, 9), 2, CHITIN); limb(v(s * 11, b + 20, 9), v(s * 3, b + 19, 14), 1.6, GILT); for (int i = 0; i < 2; i++) { limb(v(s * 4, b + 16 - i * 2, 1), v(s * (12 + i * 3), b + 6, 6 - i * 7), 1.7, CHITIN); limb(v(s * (12 + i * 3), b + 6, 6 - i * 7), v(s * (9 + i * 4), b - 13, 9 - i * 9), 1.3, CHITIN); } }
      double[] l = w(v(0, b + 6, 18)); light(l[0], l[1], l[2], 0xffb040, 60, .8);
   }

   // ================================================================ 5. the Held Blossom
   void isle(double cx, double cy, double cz, double R, int seed, Mat top) {
      int q = (int) R + 2;
      for (int x = -q; x <= q; x++) for (int z = -q; z <= q; z++) {
         double d = Math.hypot(x, z) + 3.4 * (n2(x + seed * 40, z, 6, seed) - .5) * Math.min(1.5, R / 12);
         if (d > R) continue;
         double t = d / R, dep = R * (.95 * Math.pow(1 - t, .62) + .1) * (.7 + .6 * n2(x, z + seed * 9, 4, seed + 1)) + 1.4;
         for (int y = 0; y >= -dep; y--) if (y == 0 || d > R - 2.2 || y < -dep + 2.2) set((int) cx + x, (int) cy + y - 1, (int) cz + z, y == 0 ? top == null ? hash(x, seed, z) > .5 ? GRASS : MOSS : top : y > -2 ? EARTH : n2(x + y * 2, z, 5, seed + 3) > .55 ? STONE : EARTH);
      }
   }

   void tree(double x, double y, double z, double h, int seed, boolean great) {
      blocksAt(x, y, z, 0);
      double[] a = v(0, -1, 0); double wd = h * .13; double[] tip = a;
      for (int i = 0; i < 7; i++) { double[] b = v(h * .07 * Math.sin(i * .9 + seed), h * .62 * (i + 1) / 7, h * .05 * Math.cos(i * 1.2 + seed)); limb(tip, b, wd * (1.25 - i * .11), BARK); bar(tip, b, v(1, 0, 1), wd * (1.1 - i * .1), wd * (1.4 - i * .12), BARK); tip = b; }
      for (int i = 0; i < 8; i++) { double q = Math.PI * 2 * i / 8 + seed; limb(v(0, h * .06, 0), v(Math.cos(q) * h * .19, -.6, Math.sin(q) * h * .19), wd * .5, BARK); }
      int n = great ? 15 : 7;
      for (int i = 0; i < n; i++) {
         double q = Math.PI * 2 * i * .618 + seed, up = .4 + .5 * hash(i, seed, 1), l = h * (.3 + .26 * hash(i, seed, 2)); double[] f = v(tip[0] * up, h * .62 * up, tip[2] * up), m = v(f[0] + Math.cos(q) * l * .6, f[1] + l * .42, f[2] + Math.sin(q) * l * .6), e = v(f[0] + Math.cos(q) * l, f[1] + l * .55, f[2] + Math.sin(q) * l);
         limb(f, m, wd * .42, BARK); limb(m, e, wd * .28, BARK);
         int leaves = great ? 230 : 60; double rad = h * (great ? .17 : .2);
         for (int k = 0; k < leaves; k++) { double u = hash(i, k, seed + 5) * 2 - 1, g = hash(i, k, seed + 6) * Math.PI * 2, s = Math.sqrt(1 - u * u), rr = rad * (.75 + .35 * hash(i, k, seed + 7)); double c = great ? 1.1 + 1.3 * hash(i, k, seed + 8) : .6 + .7 * hash(i, k, seed + 8); double px = e[0] + s * Math.cos(g) * rr * 1.3, py = e[1] + u * rr * .62, pz = e[2] + s * Math.sin(g) * rr * 1.3; box(px - c / 2, py - c / 2, pz - c / 2, px + c / 2, py + c / 2, pz + c / 2, u < -.35 ? PETALD : PETAL); }
         if (great) for (int k = 0; k < 9; k++) { double px = e[0] + (hash(i, k, 71) - .5) * rad * 2, pz = e[2] + (hash(i, k, 72) - .5) * rad * 2, y0 = e[1] - rad * .4, ln = 3 + 9 * hash(i, k, 73); for (int j = 0; j < ln; j++) box(px - .25, y0 - j - .5, pz - .25, px + .25, y0 - j + .1, pz + .25, j % 3 == 0 ? PETALD : PETAL); }
      }
   }

   void heldBlossom() {
      isle(0, 0, -8, 30, 3, null);
      for (int x = -16; x <= 16; x++) for (int z = -16; z <= 16; z++) { double d = Math.hypot(x, z); if (d < 15.5) set(x, -1, z, d > 14 || Math.abs(d - 7) < .6 ? LIMESTONE : d > 7 && Math.abs(Math.IEEEremainder(Math.toDegrees(Math.atan2(z, x)), 45)) * d < 60 ? LIMESTONE : hash(x, 4, z) > .72 ? MOSS : PALE); }
      tree(-4, 0, -29, 62, 2, true);
      // more isles, joined by broken stairs, with falls that hang still
      double[][] far = {{-52, 8, -46, 17}, {50, 14, -52, 19}, {-78, 30, -100, 22}, {74, 38, -112, 24}, {-26, 46, -122, 15}, {34, -14, -40, 9}, {-40, -12, -14, 8}, {110, 8, -120, 18}, {-118, 6, -110, 16}, {24, 58, -150, 17}};
      for (int i = 0; i < far.length; i++) { double[] f = far[i]; isle(f[0], f[1], f[2], f[3], 11 + i, null); if (i != 5) tree(f[0] + 1, f[1], f[2], f[3] * 1.35, i + 5, false); blocksAt(0, 0, 0, 0); if (i < 4 || i == 7) { double wx = f[0] + (f[0] < 0 ? 1 : -1) * f[3] * .5, wz = f[2] + f[3] * .82; for (int k = 0; k < 5; k++) box(wx - 2.4 + k, f[1] - 26 - 26 * hash(i, k, 3), wz + .2 * (k & 1), wx - 1.45 + k, f[1], wz + .7 + .2 * (k & 1), FALLW); } }
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 9; i++) { double t = i / 8.0; double[] p = mix(v(s * 25, 0, -18), s < 0 ? v(-38, 8, -40) : v(37, 14, -44), t); blocksAt(p[0], p[1] + 1.2 * Math.sin(i * 2), p[2], s * 30 + 14 * (hash(i, s, 8) - .5)); if (i != 4) box(-2.6, -1, -1.2, 2.6, 0, 1.2, LIMESTONE); }
      blocksAt(0, 0, 0, 0);
      // broken ring of arches round the lawn
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.02 + i * .12), x = Math.cos(a) * 21, z = Math.sin(a) * 21 - 2, h = i % 3 == 1 ? 4 : 9; box(x - 1, 0, z - 1, x + 1, h, z + 1, LIMESTONE); box(x - 1.4, h, z - 1.4, x + 1.4, h + 1, z + 1.4, LIMESTONE); if (i % 3 == 2 && i < 8) { double b = Math.PI * (1.02 + (i + 1) * .12), x2 = Math.cos(b) * 21, z2 = Math.sin(b) * 21 - 2; bar(v(x, 10.6, z), v(x2, 10.6, z2), v(0, 1, 0), 1.4, 2, LIMESTONE); } }
      // petals that never land
      for (int i = 0; i < 1500; i++) { double x = (hash(i, 1, 51) - .5) * 74, z = 14 - hash(i, 2, 51) * 70, y = .4 + 34 * Math.pow(hash(i, 3, 51), 1.3); double g = hash(i, 4, 51) * 6.28, e = (hash(i, 5, 51) - .5) * 1.6; double[] p = v(x, y, z); bar(p, v(x + .26 * Math.cos(g), y + .16 * e, z + .26 * Math.sin(g)), v(-Math.sin(g), e, Math.cos(g)), .24, .04, i % 4 == 0 ? PETALD : PETAL); }
      heaven = d -> { double c = cloud(d, 1.1, 21), g = Math.exp(-5 * (Math.pow(d[0] - .45, 2) + Math.pow(d[1] - .1, 2))); double[] a = d[1] < 0 ? mix(rgb(0xffcbb0), rgb(0xb98fc0), Math.min(1, -d[1] * 2.4)) : grade(d[1], 0xffcbb0, 0xe8a4c4, 0x6c7cc4, 1); double k = .5 + .3 * c + .5 * g; return v(a[0] * k + .4 * g, a[1] * k + .27 * g, a[2] * k + .14 * g); };
   }

   void gardener() {
      for (int i = 0; i < 16; i++) { double a = Math.PI * 2 * i / 16, low = 0 + 3 * hash(i, 1, 1), rr = 14 + 3 * hash(i, 2, 1); bar(v(Math.cos(a) * 5, 42, Math.sin(a) * 4), v(Math.cos(a) * rr, low, Math.sin(a) * rr * .9), v(-Math.sin(a), 0, Math.cos(a)), 5.4, 1.4, i % 4 == 0 ? BARK : i % 2 == 0 ? MOSS : EARTH); limb(v(Math.cos(a) * rr * .8, 9, Math.sin(a) * rr * .72), v(Math.cos(a) * (rr + 7), 0, Math.sin(a) * (rr + 6)), 1.6, BARK); }
      box(-6, 40, -4.4, 6, 50, 4.4, BARK); box(-8.6, 49, -5.4, 8.6, 62, 5.4, MOSS); for (int i = 0; i < 6; i++) limb(v(-7 + i * 2.8, 62, 5), v(-5 + i * 2, 42, 5.8), 1.5, BARK); box(-3, 52, 5, 3, 58, 7, PETAL);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 5; i++) bar(v(s * 5, 64 - i, -2 + i), v(s * (17 - i), 55 - i * 3, -3 + i * 2), v(0, 0, 1), 6, 1.4, i % 2 == 0 ? MOSS : PETALD);
      limb(v(0, 60, 0), v(0, 70, 3), 5, BARK);
      // a deer's skull
      bar(v(0, 78, 1), v(0, 66, 16), v(1, 0, 0), 6.4, 5.6, BONEW); bar(v(0, 72, 9), v(0, 63.6, 19), v(1, 0, 0), 4, 3.4, BONEW); box(-4.6, 72, -1, 4.6, 80, 7, BONEW); for (int s = -1; s <= 1; s += 2) { box(s * 3.4 - 1.2, 73, 5.6, s * 3.4 + 1.2, 76, 8.4, INK); box(s * 3.6 - .5, 74, 7.8, s * 3.6 + .5, 75, 8.8, LAMPC); bar(v(s * 4, 77, 0), v(s * 11, 74, -3), v(0, 1, 0), 3, 1.2, BARK); }
      // antlers in flower
      for (int s = -1; s <= 1; s += 2) { double[][] p = {{3, 80, 1}, {10, 90, -3}, {20, 97, -4}, {27, 108, 0}, {25, 121, 4}}; for (int i = 0; i < 4; i++) { double[] a = v(s * p[i][0], p[i][1], p[i][2]), b = v(s * p[i + 1][0], p[i + 1][1], p[i + 1][2]); limb(a, b, 3 - i * .45, BARK); double[] t = v(b[0] + s * (i % 2 == 0 ? -4 : 9), b[1] + 12 - i, b[2] + 4); limb(b, t, 1.6, BARK); for (int k = 0; k < 34; k++) { double[] c = k % 3 == 0 ? b : t; double q = 1.2 + 1.8 * hash(k, i, 5), x = c[0] + (hash(k, i, 1) - .5) * 12, y = c[1] + (hash(k, i, 2) - .4) * 9, z = c[2] + (hash(k, i, 3) - .5) * 10; box(x, y, z, x + q, y + q, z + q, k % 4 == 0 ? PETALD : PETAL); } } }
      // the shears
      limb(v(-9, 59, 0), v(-19, 48, 5), 3.6, BARK); limb(v(-19, 48, 5), v(-15, 40, 16), 3, BARK); limb(v(9, 59, 0), v(18, 47, 5), 3.6, BARK); limb(v(18, 47, 5), v(10, 41, 17), 3, BARK);
      double[] pv = v(-3, 33, 21); limb(v(-15, 41, 16), pv, 2, HULL); limb(v(10, 42, 17), pv, 2, HULL); disc(pv, v(0, .3, 1), 2.6, 3, 5, BRASS); bar(pv, v(22, 9, 27), v(.6, 1, 0), 5.4, .8, STEEL); bar(pv, v(8, 1, 28), v(1, .2, 0), 5.4, .8, STEEL); shard(v(20, 11, 27), v(30, 0, 29), 3, STEEL); shard(v(7, 4, 28), v(11, -4, 30), 3, STEEL);
   }

   // ================================================================ 6. the Parted Sea
   void partedSea() {
      High h = (x, z) -> { double m = 5 * Math.sin(z * .045), d = Math.abs(x - m); return 1 + Math.max(0, d - 15) * .3 * n2(x, z, 6, 2) * 2 + (d > 13 ? 1.6 * n2(x, z, 5, 3) : 0); };
      land(-36, 36, -150, 26, h, (x, z, y) -> { double d = Math.abs(x - 5 * Math.sin(z * .045)); return d < 9 && n2(x, z, 6, 7) > .42 ? WET : hash(x, y, z) > .93 ? STONE : SAND; });
      blocksAt(0, 0, 0, 0);
      // the walls of water, higher than any house, held open
      for (int s = -1; s <= 1; s += 2) for (int z = -150; z <= 26; z += 2) for (int y = 0; y < 86; y += 2) {
         double m = 5 * Math.sin(z * .045), q = 5 * n2(z, y, 15, 5 + s) + 1.6 * n2(z, y, 5, 8 + s), x = m + s * (24 + q + y * .1 - 7 * Math.pow(y / 86.0, 5)); double g = n2(z + y * .4, y, 7, 14 + s);
         part(s > 0 ? x : x - 4, y, z, s > 0 ? x + 4 : x, y + 2, z + 2, y > 80 ? FOAM : g > .74 ? SEAL : SEA);
         if (y == 84 && hash(z, s, 4) > .35) { double l = 2 + 5 * hash(z, s, 5); box(x - s * l, 85, z, x, 87 + hash(z, s, 6) * 2, z + 2, FOAM); if (hash(z, s, 9) > .6) box(x - s * (l + 1), 80 - 10 * hash(z, s, 7), z + .4, x - s * l, 86, z + 1.4, FOAM); }
      }
      // shapes in the water
      whale(-1, -74, 40, 1); whale(1, -44, 56, .62); 
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 46; i++) { double z = 18 - 160 * hash(i, 1, 60 + s), y = 8 + 60 * hash(i, 2, 60 + s), m = 5 * Math.sin(z * .045), x = m + s * (23.4 + 5 * n2(z, y, 15, 5 + s) + y * .1); double l = 1 + 1.6 * hash(i, 3, 60); box(x - .3, y, z, x + .3, y + l * .5, z + l * 1.6, SHADOWF); box(x - .3, y - .3, z - l * .5, x + .3, y + l * .8, z, SHADOWF); if (i % 6 == 0) { box(x - s * .5 - .3, y + 3, z, x - s * .5 + .3, y + 3.7, z + .7, BIOL); } }
      // wrecks and coral on the bed
      ship(-20, 7, -50, 28, 24, 6);
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 74; i++) { double z = 1 - 110 * hash(i, 1, 70), s = i % 2 == 0 ? 1 : -1, x = 5 * Math.sin(z * .045) + s * (12.5 + 9 * hash(i, 2, 70)), y = h.at((int) x, (int) z) - 1; Mat m = i % 3 == 0 ? CORALO : i % 3 == 1 ? CORALP : COPPERG; double g = 1.6 + 4 * hash(i, 3, 70); for (int k = 0; k < 7; k++) { double a = k * .9 + i; double[] e = v(x + Math.cos(a) * g * .55, y + g * (.6 + .5 * hash(i, k, 71)), z + Math.sin(a) * g * .55); limb(v(x, y - .3, z), e, .5, m); limb(e, v(e[0] + Math.cos(a + 1) * g * .2, e[1] + g * .4, e[2] + Math.sin(a + 1) * g * .2), .36, m); } if (i % 6 == 0) { box(x - .4, y + g, z - .4, x + .4, y + g + .8, z + .4, BIOL); instance(0x50ffe0, 22, x - s, y + g + 1, z); } }
      // the drowned gate at the far end
      for (int s = -1; s <= 1; s += 2) { box(s * 13 - 4, 0, -128, s * 13 + 4, 46, -120, TUFF); box(s * 13 - 5, 44, -129, s * 13 + 5, 48, -119, BLACK); } box(-18, 48, -128, 18, 56, -120, TUFF); disc(v(0, 52, -119.4), v(0, 0, 1), 6, 1.4, 8, COPPERG); disc(v(0, 52, -118.6), v(0, 0, 1), 3.4, 1.4, 6, BIOL); instance(0x60ffe0, 1500, 0, 40, -112);
      heaven = d -> { double c = cloud(d, 1.3, 31), g = Math.exp(-9 * (d[0] * d[0] + Math.pow(d[1] - .55, 2))); double[] a = grade(d[1], 0x5c8c94, 0x33606c, 0x1a3442, .7); double k = .45 + .75 * c + 1.3 * g; return v(a[0] * k + .1 * g, a[1] * k + .16 * g, a[2] * k + .15 * g); };
   }

   void whale(int s, double z0, double y0, double k) {
      double m = 5 * Math.sin(z0 * .045); int n = 26;
      for (int i = 0; i < n; i++) { double t = i / (double) (n - 1), z = z0 + (t - .5) * 62 * k, r = 8.6 * k * Math.pow(Math.sin(Math.PI * Math.min(1, .12 + t * .9)), .7), y = y0 + 5 * k * Math.sin(t * 3); double x = 5 * Math.sin(z * .045) + s * (22.8 + 5 * n2(z, y, 15, 5 + s) + y * .1); box(x - .5, y - r * .7, z - 1.3 * k, x + .5, y + r * .6, z + 1.3 * k, SHADOWF); }
      double x = m + s * (24 + y0 * .1), z = z0 - 31 * k; bar(v(x, y0 + 1, z + 2), v(x, y0 + 10 * k, z - 8 * k), v(0, 0, 1), 5 * k, 1, SHADOWF); bar(v(x, y0, z0 + 8 * k), v(x, y0 - 13 * k, z0 - 1), v(0, 0, 1), 5 * k, 1.2, SHADOWF); box(x - s * 1.4 - .4, y0 + 3 * k, z0 + 23 * k, x - s * 1.4 + .4, y0 + 4 * k, z0 + 24 * k, BIOL);
   }

   void fathom() {
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 6, 28, 0), v(s * 8, 14, 2 * s), 9, LEATHER); limb(v(s * 8, 15, 2 * s), v(s * 8.6, 3, s), 8.4, LEATHER); box(s * 8.6 - 5.4, 0, s - 6, s * 8.6 + 5.4, 6, s + 9, COPPERG); ring(v(s * 8.2, 13, s * 2), v(0, 1, 0), 5, 1.4, 2, 8, COPPERG, 0); }
      box(-11, 26, -8, 11, 34, 8, LEATHER); box(-13, 32, -9, 13, 52, 9, LEATHER); box(-9, 26, 7.6, 9, 30, 9.6, COPPERG); for (int i = 0; i < 4; i++) bar(v(-13.4, 35 + i * 4.6, 9.4), v(13.4, 35 + i * 4.6, 9.4), v(0, 1, 0), .8, .8, i % 2 == 0 ? COPPERG : HOOD);
      disc(v(0, 53, 0), v(0, 1, 0), 14, 5, 10, COPPERG); for (int i = 0; i < 8; i++) { double a = Math.PI * 2 * i / 8 + .2; disc(v(Math.cos(a) * 11.4, 56, Math.sin(a) * 11.4), v(0, 1, 0), 1.4, 1.2, 4, BRASS); }
      // the helmet
      lathe0(new double[][] {{9.4, 55}, {11.4, 60}, {11.8, 66}, {10, 72}, {6, 76}, {.5, 77.6}}, 12, 1.6, COPPERG); disc(v(0, 66, 11), v(0, 0, 1), 7.4, 3, 10, BRASS); disc(v(0, 66, 12.6), v(0, 0, 1), 5.6, 1, 10, LUREL); for (int i = -1; i <= 1; i++) { box(i * 3 - .4, 60.6, 12.8, i * 3 + .4, 71.4, 14, OLDBRASS); } box(-5.4, 65.6, 12.8, 5.4, 66.4, 14, OLDBRASS); for (int s = -1; s <= 1; s += 2) { disc(v(s * 11, 66, 1), v(1, 0, 0), 4.2, 3, 8, BRASS); disc(v(s * 12.6, 66, 1), v(1, 0, 0), 2.8, 1, 6, BIOL); }
      // the lure
      double[][] p = {{0, 77, 0}, {0, 90, 3}, {1, 99, 12}, {2, 99, 24}, {2, 92, 31}}; for (int i = 0; i < 4; i++) limb(p[i], p[i + 1], 1.9 - i * .3, CORALP); disc(v(2, 88, 31), v(0, 1, 0), 3.6, 6, 6, LUREL); disc(v(2, 91.6, 31), v(0, 1, 0), 4.2, 1.2, 6, COPPERG); double[] l = w(v(2, 87, 33)); light(l[0], l[1], l[2], 0xffe8a0, 30, .5);
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.05 + .9 * i / 8), g = 14 + 8 * hash(i, 1, 1); double[] b = v(Math.cos(a) * 11, 58, Math.sin(a) * 9), e = v(Math.cos(a) * 15, 58 + g, Math.sin(a) * 13); limb(b, e, 2.4, i % 2 == 0 ? CORALP : CORALO); limb(mix(b, e, .5), v(e[0] + (i % 2 == 0 ? 6 : -6), 56 + g, e[2]), 1.7, i % 2 == 0 ? CORALP : CORALO); }
      // net for a cloak
      for (int i = 0; i < 12; i++) { double a = Math.PI * (1.02 + .96 * i / 11); double[] t = v(Math.cos(a) * 13, 54, Math.sin(a) * 9), b = v(Math.cos(a) * 23, 6 + 7 * hash(i, 5, 5), Math.sin(a) * 25); limb(t, b, .9, MOSS); if (i < 11) { double c = Math.PI * (1.02 + .96 * (i + 1) / 11); double[] t2 = v(Math.cos(c) * 13, 54, Math.sin(c) * 9), b2 = v(Math.cos(c) * 23, 9, Math.sin(c) * 25); for (int k = 1; k < 7; k++) limb(mix(t, b, k / 7.0), mix(t2, b2, (k + (i & 1) * .5) / 7.0), .7, MOSS); } }
      for (int s = -1; s <= 1; s += 2) { double[] el = v(s * 22, 40, 3), wr = s > 0 ? v(25, 39, 17) : v(-24, 25, 11); disc(v(s * 15.6, 50, 0), v(s, .5, 0), 6.4, 4, 8, COPPERG); limb(v(s * 15, 49, 0), el, 7.4, LEATHER); limb(el, wr, 7, LEATHER); limb(mix(el, wr, .7), mix(el, wr, .95), 8.6, COPPERG); limb(wr, v(wr[0], wr[1] - 3, wr[2] + 4), 6, COPPERG); }
      limb(v(25, 2, 12), v(25.6, 96, 26), 2, OLDIRON); shard(v(25.6, 96, 26), v(26, 116, 29), 3.8, STEEL); for (int s = -1; s <= 1; s += 2) shard(v(25.7, 106, 27.5), v(25.7 + s * 6, 95, 27), 2.4, STEEL); tube(v(25, 60, 20), v(-24, 24, 15), 12, 1, MOSS);
   }

   void lathe0(double[][] p, int parts, double t, Mat m) {
      for (int i = 0; i + 1 < p.length; i++) for (int k = 0; k < parts; k++) { double a = Math.PI * 2 * k / parts, c = Math.cos(a), s = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]); bar(v(c * p[i][0], p[i][1], s * p[i][0]), v(c * p[i + 1][0], p[i + 1][1], s * p[i + 1][0]), v(-s, 0, c), 2 * Math.PI * r / parts * 1.05, t, m); }
   }

   // ================================================================ 7. the Unspent Hour
   static double bulb(double y) {
      if (y > 92) return bulb(184 - y);
      double t = Math.max(0, Math.min(1, y / 92));
      return 5 + 53 * Math.pow(Math.max(0, Math.cos(Math.max(0, t - .22) / .78 * Math.PI / 2)), .72);
   }

   void unspentHour() {
      High h = (x, z) -> { double d = Math.hypot(x, z + 30); return Math.hypot(x, z) > 57 ? Double.NaN : 1 + Math.max(0, 21 - d * .62) + 1.5 * n2(x, z, 13, 4) * Math.min(1, d / 40) * (Math.hypot(x, z - 4) < 16 ? 0 : 1); };
      High g = (x, z) -> { double d = Math.hypot(x, z + 34); double cone = Math.max(0, 23 - d * .72); return Math.hypot(x, z) > 57 ? Double.NaN : 1 + cone + 1.7 * n2(x, z, 13, 4) * (Math.hypot(x, z - 2) < 15 ? 0 : 1); };
      land(-58, 58, -58, 40, g, (x, z, y) -> { double d = Math.hypot(x, z - 2); return y == 0 && d < 14.5 && (Math.abs(d - 13.5) < .8 || hash(x, 2, z) > .45) ? SUNSTONE : DUNE; });
      // the sand that is always falling and never less
      lathe(0, -34, new double[][] {{2.6, 22}, {1.7, 50}, {1.9, 92}}, 8, 1.4, FALLS); lathe(0, -34, new double[][] {{6, 22}, {2.4, 29}}, 10, .8, FALLS);
      // glass: ribs and thin bright lines, so that the desert shows through
      double cz = -34;
      for (int k = 0; k < 20; k++) { double a = Math.PI * 2 * k / 20; double[] last = null; for (int i = 0; i <= 30; i++) { double y = i * 6, r = bulb(y); double[] p = v(Math.cos(a) * r, y, cz * Math.min(1, 1) * (y / 92 > 1 ? 1 : y / 92) + Math.sin(a) * r); if (last != null && !(p[2] > 34)) limb(last, p, k % 5 == 0 ? 1.7 : .22, k % 5 == 0 ? BRONZE : GLASSW); last = p; } }
      for (int i = 0; i < 28; i += 3) { double y = 6 + i * 6, r = bulb(y); ring(v(0, y, cz * Math.min(1, y / 92)), v(0, 1, 0), r, i % 9 == 0 ? 1.4 : .2, i % 9 == 0 ? 1.4 : .2, 48, i % 9 == 0 ? BRONZE : GLASSW, 0); }
      ring(v(0, 92, cz), v(0, 1, 0), 8, 3, 7, 16, BRONZE, 0); ring(v(0, 92, cz), v(0, 1, 0), 9.6, 1.4, 2, 16, GOLDM, 0);
      // the buried clock and pillars
      blocksAt(0, 0, 0, 0);
      double[] c = v(31, 12, -35), n = v(-.62, .3, .8); disc(c, n, 17, 3, 16, SUNSTONE); ring(v(c[0] - .62 * 2, c[1] + .6, c[2] + 1.6), n, 16, 1.4, 1.6, 30, BRONZE, 0); double[] u = norm(cross(v(0, 1, 0), norm(n))), q = cross(norm(n), u); for (int i = 0; i < 12; i++) { double a = Math.PI * i / 6; double[] p = v(c[0] - 1.3 + 13 * (u[0] * Math.cos(a) + q[0] * Math.sin(a)), c[1] + .6 + 13 * (q[1] * Math.sin(a)), c[2] + 1.8 + 13 * (u[2] * Math.cos(a) + q[2] * Math.sin(a))); disc(p, n, 1.2, 1, 5, GOLDM); }
      limb(v(c[0] - 1.4, c[1] + .6, c[2] + 2), v(c[0] - 5, c[1] + 11, c[2] - 3), .9, BRONZE); limb(v(c[0] - 1.4, c[1] + .6, c[2] + 2), v(c[0] + 4, c[1] + 4, c[2] + 5), 1.2, BRONZE);
      for (int i = 0; i < 9; i++) { double a = 2.6 + i * .5, r = 27 + 9 * hash(i, 1, 1), x = Math.cos(a) * r, z = -Math.abs(Math.sin(a)) * r * .8 - 2, y = g.at((int) x, (int) z) - 2, l = 7 + 15 * hash(i, 2, 1), tx = (hash(i, 3, 1) - .5) * 5, tz = (hash(i, 4, 1) - .5) * 5; if (Math.abs(x) < 9) continue; bar(v(x, y, z), v(x + tx, y + l, z + tz), v(1, 0, 0), 3, 3, SUNSTONE); bar(v(x + tx, y + l, z + tz), v(x + tx * 1.1, y + l + 1.6, z + tz * 1.1), v(1, 0, 0), 4.2, 4.2, BRONZE); }
      // the desert outside
      for (int x = -330; x <= 330; x += 6) for (int z = -350; z <= -64; z += 6) { double y = -10 + 24 * n2(x, z, 60, 8) + 9 * n2(x, z, 22, 9); part(x, y - 14, z, x + 6, y, z + 6, DUNE); }
      for (int i = 0; i < 5; i++) { double x = -190 + i * 88, z = -250 - 40 * hash(i, 1, 5); for (int k = 0; k < 12; k++) box(x - 26 + k * 2.1, k * 4.4 - 4, z - 26 + k * 2.1, x + 26 - k * 2.1, k * 4.4 + .5, z + 26 - k * 2.1, SUNSTONE); }
      heaven = d -> { double k = cloud(d, 1.6, 41), s = Math.exp(-40 * (Math.pow(d[0] + .42, 2) + Math.pow(d[1] - .62, 2))); double[] a = grade(d[1], 0xffe6b8, 0xc4d8dc, 0x5a94c8, .85); return v(a[0] * (.8 + .3 * k) + 2 * s, a[1] * (.8 + .3 * k) + 1.7 * s, a[2] * (.8 + .3 * k) + 1.2 * s); };
   }

   void hourkeeper() {
      // no legs: a stream of sand
      for (int i = 0; i < 26; i++) { double a = i * 2.4, r = 4 + 9 * hash(i, 1, 1); limb(v(Math.cos(a) * 4, 38, Math.sin(a) * 3), v(Math.cos(a) * r, 0 + 6 * hash(i, 2, 1), Math.sin(a) * r), 1.5 + hash(i, 3, 1), i % 3 == 0 ? FALLS : DUNE); }
      disc(v(0, 1, 0), v(0, 1, 0), 15, 2, 9, DUNE); disc(v(0, 3, 0), v(0, 1, 0), 10, 2.4, 8, DUNE);
      disc(v(0, 40, 0), v(0, 1, 0), 9, 4, 8, BRONZE); box(-7, 41, -5, 7, 48, 5, SUNSTONE); box(-10, 47, -6.6, 10, 66, 6.6, SUNSTONE); bar(v(-10, 64, 7), v(0, 50, 8.4), v(0, 1, 0), 3, 1.4, GOLDM); bar(v(10, 64, 7), v(0, 50, 8.4), v(0, 1, 0), 3, 1.4, GOLDM);
      // an hourglass where a heart would be
      box(-3.6, 51.6, 6.6, 3.6, 53, 10.6, BRONZE); box(-3.6, 62, 6.6, 3.6, 63.4, 10.6, BRONZE); limb(v(0, 53, 8.6), v(0, 57.4, 8.6), 4, FALLS); limb(v(0, 57, 8.6), v(0, 58, 8.6), 1.4, FALLS); limb(v(0, 58, 8.6), v(0, 62, 8.6), 4, GLASSW);
      for (int s = -1; s <= 1; s += 2) { for (int i = 0; i < 4; i++) bar(v(s * 9, 67 - i * 1.4, 0), v(s * (20 - i * 1.6), 62 - i * 3.4, 0), v(0, 0, 1), 13 - i * 1.6, 2, i % 2 == 0 ? BRONZE : SUNSTONE); for (int i = 0; i < 5; i++) bar(v(s * (10 + i * 2), 62, -6), v(s * (14 + i * 4), 20 + 7 * hash(i, s, 6), -15 - i * 2), v(1, 0, .4), 4.4, .8, i % 2 == 0 ? SAIL : LINEN); }
      box(-3, 65, -3, 3, 70, 3, INK); box(-5.6, 69, -5, 5.6, 82, 4, GOLDM); bar(v(0, 82, 4.6), v(0, 68, 6), v(1, 0, 0), 8, 1.4, GOLDM); box(-3.6, 75.4, 5.4, -1, 76.4, 6.8, INK); box(1, 75.4, 5.4, 3.6, 76.4, 6.8, INK); bar(v(0, 78, 6), v(0, 72.6, 7.6), v(1, 0, 0), 1.2, 1, GOLDM); for (int s = -1; s <= 1; s += 2) bar(v(s * 5.6, 82, 0), v(s * 9.4, 62, 3), v(0, 0, 1), 6, 1.6, i2(s) ? BRONZE : BRONZE);
      // the dial behind his head
      ring(v(0, 78, -9), v(0, 0, 1), 25, 2, 2, 30, GOLDM, 0); ring(v(0, 78, -9), v(0, 0, 1), 20, .8, 1, 30, BRONZE, 0); for (int i = 0; i < 12; i++) { double a = Math.PI * i / 6; limb(v(Math.cos(a) * 20, 78 + Math.sin(a) * 20, -9), v(Math.cos(a) * (i % 3 == 0 ? 33 : 28), 78 + Math.sin(a) * (i % 3 == 0 ? 33 : 28), -9), i % 3 == 0 ? 2.6 : 1.5, GOLDM); }
      // the two hands of the clock, for blades
      for (int s = -1; s <= 1; s += 2) { double[] el = v(s * 25, 50, 3), wr = v(s * 27, 45, 16); limb(v(s * 16, 61, 0), el, 5, SUNSTONE); limb(el, wr, 4.4, BRONZE); double[] tip = s > 0 ? v(47, 92, 30) : v(-36, 6, 40); double[] back = mix(wr, tip, -.2); limb(back, mix(wr, tip, .5), 1.8, INK); disc(mix(wr, tip, .42), v(.2, .3, 1), 4, 1.2, 7, GOLDM); shard(mix(wr, tip, .5), tip, s > 0 ? 6 : 7.4, GOLDM); }
   }

   static boolean i2(int s) { return s > 0; }

   // ================================================================ 8. the Lantern Night
   void lantern(double x, double y, double z, double s, Mat m) {
      blocksAt(x, y, z, 0);
      lathe0(new double[][] {{.25 * s, 0}, {.62 * s, .25 * s}, {.7 * s, .65 * s}, {.62 * s, 1.05 * s}, {.25 * s, 1.3 * s}}, 6, .1 * s, m); box(-.3 * s, -.1 * s, -.3 * s, .3 * s, .02, .3 * s, INK); box(-.3 * s, 1.28 * s, -.3 * s, .3 * s, 1.42 * s, .3 * s, INK); box(-.05 * s, -.9 * s, -.05 * s, .05 * s, 0, .05 * s, GOLD);
   }

   void roof(double x0, double x1, double y, double z0, double z1, double rise) {
      double mx = (x0 + x1) / 2, mz = (z0 + z1) / 2; int n = 7;
      for (int i = 0; i < n; i++) { double t = i / (double) n, q = Math.pow(t, .72), e = 1 - q; box(mx - (mx - x0) * e - .4, y + rise * t * t * 1.0 + t * rise * .3, mz - (mz - z0) * e - .4, mx + (x1 - mx) * e + .4, y + rise * (t + .16) * (t + .16) + t * rise * .3 + .5, mz + (z1 - mz) * e + .4, ROOFT); }
      for (int a = 0; a < 4; a++) { double x = a < 2 ? x0 : x1, z = a % 2 == 0 ? z0 : z1; limb(v(x + (mx - x) * .16, y + .4, z + (mz - z) * .16), v(x - Math.signum(mx - x) * 1.3, y + 1.9, z - Math.signum(mz - z) * 1.3), .5, LACQ); }
      box(mx - (x1 - x0) * .26, y + rise * 1.3, mz - .35, mx + (x1 - x0) * .26, y + rise * 1.3 + .8, mz + .35, GOLD);
   }

   void house(int s, double z, double w, int floors, int seed) {
      double y0 = street((int) z) - 1, x0 = 12.5 + hash(seed, 1, 1) * 1.5, dep = 11;
      for (int f = 0; f < floors; f++) {
         double in = f * 1.1, y = y0 + f * 7.4, a = s > 0 ? x0 + in : -x0 - dep, b = s > 0 ? x0 + dep : -x0 - in, z0 = z - w / 2 + in * .4, z1 = z + w / 2 - in * .4, face = s > 0 ? a : b;
         box(a, y, z0, b, y + 7, z1, DARKW); int bays = (int) (w / 2.4);
         for (int k = 0; k <= bays; k++) { double q = z0 + (z1 - z0) * k / bays; box(face - .35, y, q - .22, face + .35, y + 7, q + .22, LACQ); if (k < bays) { double q2 = z0 + (z1 - z0) * (k + 1) / bays; boolean lit = hash(k, f, seed) > .3; box(face - s * .16 - .06, y + (f == 0 ? 1.4 : 1), q + .3, face - s * .16 + .06, y + 5.2, q2 - .3, lit ? PAPER : INK); for (int g = 1; g < 3; g++) box(face - s * .3 - .06, y + 1, q + (q2 - q) * g / 3 - .06, face - s * .3 + .06, y + 5.2, q + (q2 - q) * g / 3 + .06, INK); box(face - s * .3 - .06, y + 3.1, q, face - s * .3 + .06, y + 3.25, q2, INK); } }
         if (f > 0) { box(Math.min(face, face - s * 1.7), y - .3, z0, Math.max(face, face - s * 1.7), y, z1, DARKW); box(face - s * 1.7 - .1, y + 1.1, z0, face - s * 1.7 + .1, y + 1.3, z1, LACQ); for (double q = z0; q <= z1; q += 1.2) box(face - s * 1.7 - .06, y, q, face - s * 1.7 + .06, y + 1.2, q + .14, LACQ); }
         roof(a - (s > 0 ? 2.4 : .6), b + (s > 0 ? .6 : 2.4), y + 6.6, z0 - .8, z1 + .8, f == floors - 1 ? 4.2 : .8); blocksAt(0, 0, 0, 0);
         for (int k = 0; k < 3; k++) lantern(face - s * 2, y + 4.6, z0 + (z1 - z0) * (k + .5) / 3, .95, hash(k, f, seed + 2) > .28 ? REDL : ORANGEL); blocksAt(0, 0, 0, 0);
      }
      instance(0xff5a28, 34, s * (x0 - 3), y0 + 5, z); instance(0xffa050, 60, s * (x0 - 3.4), y0 + 13, z);
      // its stall
      double sx = s * (x0 - 3.4); box(sx - 1.2, y0, z - w * .32, sx + 1.2, y0 + 1.5, z + w * .32, DARKW); for (int k = 0; k < 6; k++) bar(v(sx + s * 1.9, y0 + 4.3, z - w * .36 + k * w * .144), v(sx - s * 2, y0 + 3.3, z - w * .36 + k * w * .144), v(0, 0, 1), w * .144, .14, k % 2 == 0 ? SILKR : SAIL); for (int k = 0; k < 5; k++) { double q = z - w * .28 + k * w * .14; disc(v(sx - s * .4, y0 + 1.9, q), v(-s, .5, .2), .42, .15, 5, k % 2 == 0 ? PORC : SILKR); }
   }

   static double street(int z) { return z > -26 ? 1 : 1 + Math.floor((-26 - z) / 2.0) * .8; }

   void lanternNight() {
      land(-13, 13, -110, 30, (x, z) -> Math.floor(street(z)), (x, z, y) -> Math.abs(x) < 2 ? PALE : COBBLE);
      blocksAt(0, 0, 0, 0);
      double[] zs = {17, 3, -11, -26, -41, -57, -74, -92}; for (int i = 0; i < zs.length; i++) { house(1, zs[i] - 3, 12 + 2 * hash(i, 2, 2), 2 + (i * 7 + 1) % 3, i + 10); house(-1, zs[i], 12 + 2 * hash(i, 3, 2), 2 + (i * 5 + 2) % 3, i + 30); }
      // strings of lanterns across the street
      for (int i = 0; i < 17; i++) { double z = 13 - i * 6.6, y = street((int) z) + 15 + 5 * hash(i, 4, 4), t = (hash(i, 5, 4) - .5) * 7; double[] a = v(-13, y, z - t), b = v(13, y + 3 * (hash(i, 6, 4) - .5), z + t); tube(a, b, 3, .14, INK); for (int k = 1; k < 8; k++) { double q = k / 8.0; double[] p = mix(a, b, q); lantern(p[0], p[1] - 12 * q * (1 - q) - 1.8 - .7 * hash(i, k, 7), p[2], .9 + .6 * hash(i, k, 8), hash(i, k, 9) > .25 ? REDL : ORANGEL); } blocksAt(0, 0, 0, 0); if (i % 2 == 0) instance(0xff4a20, 70, 0, y - 6, z); }
      // the gate of the great mask
      double gy = street(-112); blocksAt(0, gy - 1, -113, 0);
      for (int s = -1; s <= 1; s += 2) { box(s * 17 - 2.4, 0, -2.4, s * 17 + 2.4, 38, 2.4, LACQ); box(s * 17 - 3, 0, -3, s * 17 + 3, 3, 3, BLACK); } box(-24, 34, -2, 24, 37, 2, LACQ); blocksAt(0, 0, 0, 0); roof(-28, 28, gy + 39, -118, -108, 6);
      blocksAt(0, gy + 19, -111, 0); lathe0(new double[][] {{.1, 0}}, 1, .1, PORC); for (int y = -13; y <= 13; y++) { double w0 = 11.5 * Math.sqrt(Math.max(0, 1 - Math.pow(y / 14.5, 2))) * (y < 0 ? 1 - .025 * -y : 1); box(-w0, y, -1.4 + 2.6 * Math.sqrt(1 - Math.pow(y / 14.5, 2)), w0, y + 1.02, 2 * Math.sqrt(1 - Math.pow(y / 14.5, 2)), PORC); }
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 2.4, 2, 2.6), v(s * 8, 4.4, 2), v(0, 1, 0), 2, .8, INK); bar(v(s * 3.2, 2.5, 3), v(s * 7, 4, 2.5), v(0, 1, 0), .9, .8, REDL); bar(v(s * 2, 7, 2.6), v(s * 8.4, 9.4, 1.8), v(0, 1, 0), 1.3, .8, SILKR); disc(v(s * 6.6, -3, 2), v(0, 0, 1), 1.9, .8, 6, SILKR); } bar(v(-3.4, -7, 2.4), v(3.4, -7, 2.4), v(0, 1, 0), 1.7, .9, SILKR); bar(v(0, 1, 3), v(0, -3.6, 3.4), v(1, 0, 0), 1.6, .8, PORC); disc(v(0, 11, 2), v(0, 0, 1), 1.8, .9, 6, GOLDM); instance(0xffb080, 1100, 0, 17, 24);
      blocksAt(0, 0, 0, 0);
      // lanterns let go into the sky
      for (int i = 0; i < 90; i++) { double x = (hash(i, 1, 81) - .5) * 190, z = -40 - 190 * hash(i, 2, 81), y = 44 + 80 * hash(i, 3, 81); double q = 1.2 + 1.4 * hash(i, 4, 81); blocksAt(x, y, z, 0); box(-q / 2, 0, -q / 2, q / 2, q * 1.3, q / 2, ORANGEL); }
      heaven = d -> { double[] a = grade(d[1], 0x6a2430, 0x24142e, 0x0a0a1a, .4); double c = cloud(d, 1.2, 61); double m = Math.pow(d[0] - .3, 2) + Math.pow(d[1] - .56, 2); double st = hash((int) Math.floor(Math.atan2(d[0], d[2]) * 200), (int) Math.floor(Math.asin(d[1]) * 200), 9) > .9965 ? .4 : 0; return v(a[0] * (.6 + c) + st, a[1] * (.6 + c) + st, a[2] * (.6 + c) + st); };
   }

   void nine() {
      for (int i = 0; i < 18; i++) { double a = Math.PI * 2 * i / 18, r = 15 + 2 * hash(i, 1, 1); bar(v(Math.cos(a) * 5, 44, Math.sin(a) * 4), v(Math.cos(a) * r, 0, Math.sin(a) * r), v(-Math.sin(a), 0, Math.cos(a)), 5.6, 1, i % 3 == 0 ? SILKB : SILKR); bar(v(Math.cos(a) * (r - 1.2), 5, Math.sin(a) * (r - 1.2)), v(Math.cos(a) * (r + .3), .4, Math.sin(a) * (r + .3)), v(-Math.sin(a), 0, Math.cos(a)), 5.8, 1.2, GOLD); }
      bar(v(0, 44, 5), v(0, 1, 16.4), v(1, 0, 0), 8, 1, SILKB); bar(v(0, 38, 7), v(0, 14, 13.6), v(1, 0, 0), 3.4, 1, GOLDM);
      box(-7, 42, -5, 7, 50, 5.6, INK); box(-6, 43, 5, 6, 49, 6.6, GOLDM); box(-7.4, 49, -5, 7.4, 64, 5, SILKR); bar(v(-7, 63, 4.6), v(3, 49, 6), v(0, 0, 1), 1, 4, SILKB); bar(v(7, 63, 4.6), v(-3, 49, 6.4), v(0, 0, 1), 1, 4, PORC); box(-4, 40, -10, 4, 56, -4.6, GOLDM); box(-10, 46, -9, 10, 54, -6, SILKB);
      for (int s = -1; s <= 1; s += 2) { double[] sh = v(s * 7, 61, 0), el = v(s * 17, s > 0 ? 58 : 50, 4), wr = s > 0 ? v(23, 68, 9) : v(-18, 47, 16); limb(sh, el, 6, SILKR); limb(el, wr, 5, SILKR); for (int i = 0; i < 6; i++) { double[] t = mix(mix(sh, el, .5), wr, i / 5.0); bar(t, v(t[0] + s * 1.4, t[1] - 13 - 9 * i / 5.0 - 3 * hash(i, s, 3), t[2] + 1), v(1, 0, .5), 5, 1.2, i % 2 == 0 ? SILKR : SILKB); } limb(wr, v(wr[0] + s * 1.6, wr[1] + (s > 0 ? 4 : -1), wr[2] + 2.6), 2, PORC); for (int i = 0; i < 4; i++) limb(v(wr[0] + s * 1.6, wr[1] + (s > 0 ? 4 : -1), wr[2] + 2.6), v(wr[0] + s * (1 + i * 1.3), wr[1] + (s > 0 ? 9 : -3), wr[2] + 5), .7, PORC); }
      // face: porcelain, one crack
      box(-2.4, 62, -2, 2.4, 68, 2, PORC); box(-5, 67, -5, 5, 80, 3.6, INK); lathe0(new double[][] {{0, 0}}, 1, 1, INK); bar(v(0, 79.6, 4.4), v(0, 66.4, 5), v(1, 0, 0), 9, 1.6, PORC); bar(v(0, 78, 5.2), v(0, 68, 5.8), v(1, 0, 0), 7.4, 1.4, PORC); for (int s = -1; s <= 1; s += 2) { bar(v(s * 1, 73, 6.4), v(s * 3.8, 74.4, 6), v(0, 1, 0), .9, .6, INK); disc(v(s * 2.8, 70.8, 6.2), v(0, 0, 1), .9, .5, 4, SILKR); } box(-1, 69, 6, 1, 69.9, 6.9, SILKR); limb(v(1, 79, 5.6), v(2.2, 75.4, 6.1), .35, REDL); limb(v(2.2, 75.4, 6.1), v(1.8, 71.6, 6.4), .3, REDL);
      box(-7, 78, -7, 7, 84, 2, INK); for (int s = -1; s <= 1; s += 2) { box(s * 7 - 3, 76, -5, s * 7 + 3, 86, 1, INK); for (int i = 0; i < 4; i++) { limb(v(s * 4, 82, 0), v(s * (12 + i * 3), 93 - i * 5, 2), .8, GOLDM); limb(v(s * (12 + i * 3), 93 - i * 5, 2), v(s * (12 + i * 3), 87 - i * 5, 3), .6, REDL); } } disc(v(0, 86, -3), v(0, 1, 0), 5, 4, 7, INK); disc(v(0, 81, 2.6), v(0, 0, 1), 2, 1, 6, GOLDM);
      // the other eight
      for (int i = 0; i < 8; i++) { double a = Math.PI * (-.12 + 1.24 * i / 7), r = 37, x = Math.cos(a) * r, y = 62 + Math.sin(a) * 34, z = -6; Mat m = new Mat[] {PORC, SILKR, GOLDM, INK}[i % 4], e = i % 4 == 3 ? REDL : INK; double t = Math.cos(a) * .4; bar(v(x + t, y + 6, z), v(x - t, y - 6, z + 1), v(1, 0, 0), 8.4, 1.4, m); bar(v(x + t, y + 4, z + .8), v(x - t, y - 7.6, z + 2), v(1, 0, 0), 6, 1.4, m); for (int s = -1; s <= 1; s += 2) { bar(v(x + s * .8, y + (i % 2 == 0 ? .6 : 1.6), z + 2), v(x + s * 3, y + (i % 2 == 0 ? 1.8 : .4), z + 1.8), v(0, 1, 0), 1.3, .8, e); if (i % 3 != 0) shard(v(x + s * 2.6, y + 5, z + .6), v(x + s * 5.6, y + 13, z), 1.8, i % 4 == 2 ? SILKR : GOLDM); limb(v(x + s * 4, y, z), v(x + s * 5, y - 13, z - 1), .6, SILKR); } bar(v(x - 1.8, y - 4, z + 2.4), v(x + 1.8, y - 4, z + 2.4), v(0, 1, 0), i % 2 == 0 ? 1 : 2, .8, i % 4 == 1 ? INK : SILKR); }
      // parasol
      limb(v(24, 50, 9), v(27, 106, 8), 1.1, LACQ); for (int i = 0; i < 16; i++) { double a = Math.PI * 2 * i / 16; bar(v(27, 107, 8), v(27 + Math.cos(a) * 25, 98, 8 + Math.sin(a) * 25), v(-Math.sin(a), 0, Math.cos(a)), 7, .6, i % 2 == 0 ? SILKR : PAPER); }
      double[] l = w(v(20, 92, 14)); light(l[0], l[1], l[2], 0xffa060, 26, .6);
   }

   // ================================================================ pictures
   interface Go { void go(GateConcept c); }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      Map<String, Go> all = new LinkedHashMap<>();
      all.put("1-last-charge", c -> { c.lastCharge(); c.at(3.4, 0, -4, -52, 2.1); c.marshal(); c.hunterAt(-5.4, 0, 6.4, 20); c.sun(-52, 150, -330, 0xff8850, 2.6); c.light(-12, 10, 13, 0xffd0b0, 420, 2); c.eye = v(-5.8, 2.5, 14.6); c.look = v(1.4, 11, -14); c.fov = 72; c.ambient = v(.17, .1, .095); c.fog = v(.3, .1, .06); c.fogDepth = 210; c.exposure = 1.15; });
      all.put("2-giants-anvil", c -> { c.giantsAnvil(); c.at(3.4, 0, -1, -14, 2.1); c.smith(); c.hunterAt(-4.6, 0, 9.4, 18); c.light(-12, 12, 15, 0xffd0a0, 200, 2); c.light(-20, 60, 20, 0x8090c0, 3400, 6); c.eye = v(-8, 3.4, 18.5); c.look = v(2, 15, -20); c.fov = 80; c.ambient = v(.075, .055, .055); c.fog = v(.085, .028, .01); c.fogDepth = 170; c.exposure = 1.15; });
      all.put("3-stilled-storm", c -> { c.stilledStorm(); c.at(3.4, 0, -.5, -16, 2); c.helmsman(); c.hunterAt(-3.6, 0, 9, 16); c.light(-13, 10, 14, 0xffe8d0, 170, 2); c.sun(-100, 160, 120, 0x90b8e8, .8); c.light(0, 60, -20, 0x60ffc0, 2600, 14); c.eye = v(-6.4, 2.8, 16.2); c.look = v(-1, 16, -18); c.fov = 80; c.ambient = v(.09, .13, .18); c.fog = v(.03, .075, .11); c.fogDepth = 230; c.exposure = .95; });
      all.put("4-amber-court", c -> { c.amberCourt(); c.at(2.6, -.6, -1, -14, 2.5); c.queen(); c.hunterAt(-4, 0, 10, 16); c.light(0, 66, -20, 0xffb050, 2600, 12); c.light(-12, 11, 14, 0xfff0e0, 420, 2); c.light(16, 20, -14, 0x8fb0ff, 500, 3); c.eye = v(-7, 3, 17.5); c.look = v(1, 14, -16); c.fov = 80; c.ambient = v(.06, .042, .028); c.fog = v(.05, .022, .004); c.fogDepth = 130; c.exposure = 1.05; });
      all.put("5-held-blossom", c -> { c.heldBlossom(); c.at(4, 0, .5, -16, 1.9); c.gardener(); c.hunterAt(-4.4, 0, 9.4, 18); c.sun(240, 150, -60, 0xffc8a0, 1.5); c.light(-14, 12, 18, 0xffe0e0, 260, 3); c.eye = v(-7, 3.2, 17); c.look = v(.6, 15, -20); c.fov = 82; c.ambient = v(.3, .25, .32); c.fog = v(.75, .5, .52); c.fogDepth = 330; c.exposure = .95; });
      all.put("6-parted-sea", c -> { c.partedSea(); c.at(3.4, 0, -1.5, -16, 2); c.fathom(); c.hunterAt(-3.6, 0, 9, 14); c.sun(10, 200, -100, 0xa0e0e0, 1); c.light(-10, 9, 14, 0xfff0d8, 150, 2); c.eye = v(-6.2, 2.8, 16.4); c.look = v(1, 16, -22); c.fov = 82; c.ambient = v(.1, .17, .18); c.fog = v(.05, .15, .16); c.fogDepth = 150; c.exposure = 1.2; });
      all.put("7-unspent-hour", c -> { c.unspentHour(); c.at(3.6, 0, .5, -14, 2.1); c.hourkeeper(); c.hunterAt(-4.2, 0, 10, 16); c.sun(-150, 220, 60, 0xffe8c0, 1.7); c.eye = v(-7, 3, 18); c.look = v(1.6, 18, -20); c.fov = 84; c.ambient = v(.34, .32, .32); c.fog = v(.8, .66, .46); c.fogDepth = 420; c.exposure = .85; });
      all.put("8-lantern-night", c -> { c.lanternNight(); c.at(2.6, 0, 1, -12, 1.9); c.nine(); c.hunterAt(-3.4, 0, 9.4, 14); c.light(-8, 10, 14, 0xffe4d0, 170, 2); c.light(0, 40, 0, 0x7060c0, 700, 6); c.eye = v(-5.6, 2.7, 16.6); c.look = v(.8, 13.5, -20); c.fov = 78; c.gloss = .3; c.ambient = v(.085, .06, .085); c.fog = v(.1, .025, .035); c.fogDepth = 190; c.exposure = 1.15; });
      for (Map.Entry<String, Go> e : all.entrySet()) {
         if (args.length > 3 && !Arrays.asList(args).subList(3, args.length).contains(e.getKey())) continue;
         GateConcept c = new GateConcept(); e.getValue().go(c);
         c.render(new File(dir, e.getKey() + ".png"), (int) (1600 * scale), (int) (1000 * scale), spp);
      }
   }
}
