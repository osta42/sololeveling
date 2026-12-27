import java.io.File;
import java.util.*;

/**
 * Concept picture of gate c8, The Night Train (docs/gates/c8-night-train.md), with the tools of GateConcept.
 * javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptC8.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptC8 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptC8 extends GateConcept {
   static final Mat NAVY = mat(CLOTH, 0, .08, 0x1d2740, 0x182138, 0x232e4a), NAVYD = mat(CLOTH, 0, .06, 0x131a2c, 0x0f1524, 0x182035), TROUSER = mat(CLOTH, 0, .05, 0x16181f, 0x111319, 0x1c1f27), PIPING = mat(CLOTH, 0, .06, 0x8c1f28, 0x7b1a22, 0x9c2831),
      BRASS = mat(METAL, .12, .9, 0xc99a45, 0xb68a3b, 0xdcae58), BRASSD = mat(METAL, 0, .5, 0x7a5c2c, 0x6a4f25, 0x8a6934), STEEL = mat(METAL, .05, 1, 0xa4aab2, 0x949aa3, 0xb6bcc4), IRON = mat(METAL, 0, .4, 0x3a3d44, 0x32353b, 0x44474f),
      ENAMEL = mat(TILE, .16, .7, 0xe9e6dc, 0xe2dfd4, 0xf0ede4), SCRATCH = mat(CLOTH, 0, .1, 0x4a4440, 0x3d3835, 0x57504b), INK = mat(CLOTH, 0, .5, 0x111118, 0x0c0c12), GLOVE = mat(CLOTH, .04, .05, 0xd9d5cb, 0xcbc7bd, 0xe5e2d9), SHOE = mat(CLOTH, 0, .8, 0x15151a, 0x101014, 0x1c1c22),
      ASH = mat(PLANK, 0, .1, 0x9a7a4c, 0x8a6c42, 0xab8a58), LAMPA = mat(GLOW, 6, 0, 0xffbe5c), LAMPR = mat(GLOW, 6, 0, 0xff3428), LAMPG = mat(GLOW, 5, 0, 0x54e08a), LENS = mat(CLOTH, 0, .7, 0x3a1614, 0x31110f), LENSG = mat(CLOTH, 0, .7, 0x14301f, 0x102819),
      GREEN = mat(CLOTH, 0, .06, 0x2c4238, 0x25392f, 0x344c41), GREEND = mat(CLOTH, 0, .05, 0x1e2f27, 0x192821, 0x24372e), SKIN = mat(CLOTH, 0, .1, 0x8d8780, 0x7f7a73, 0x9b958d), TRUNK = mat(PLANK, 0, .1, 0x6d4326, 0x5e3a20, 0x7c4e2d), STRAP = mat(CLOTH, 0, .15, 0x2f2118, 0x281c14, 0x37281d),
      CASE = mat(CLOTH, 0, .15, 0x7a2f2c, 0x6b2826, 0x893834), HATBOX = mat(CLOTH, 0, .05, 0xb9a98a, 0xa99a7c, 0xc8b998), WICKER = mat(PLANK, 0, .05, 0xa6854f, 0x947645, 0xb7955c), PAPER = mat(CLOTH, .05, .04, 0xe7d9b0, 0xdacca3, 0xf1e5c0),
      POST = mat(PLANK, 0, .05, 0x5a4a3c, 0x4d3f33, 0x665445), SIGNAL = mat(CLOTH, 0, .3, 0xb4261f, 0xa3211a, 0xc42e27);
   static final Mat TEAL = mat(PLANK, 0, .12, 0x24545a, 0x1f4a50, 0x2a5f66), DARKW = mat(PLANK, 0, .1, 0x3b2717, 0x332113, 0x442d1b), COPPER = mat(METAL, .05, .7, 0xb5643f, 0xa45838, 0xc67350), ROOFM = mat(TILE, 0, .3, 0x3a3f4a, 0x343843, 0x424854),
      UNDER = mat(METAL, 0, .3, 0x1c1d22, 0x17181c, 0x222329), PANEL = mat(GLOW, 2.6, 0, 0xffb350), BOILER = mat(METAL, 0, .6, 0x20242c, 0x1b1e25, 0x272b34), FIRE = mat(GLOW, 12, 0, 0xff8a30), SNOWM = mat(ROCK, 0, .15, 0xb9c6dc, 0xaebbd2, 0xc6d2e6), PINE = mat(CLOTH, 0, .03, 0x1c3038, 0x172830, 0x223a42), PINES = mat(CLOTH, 0, .1, 0x9fb0c8, 0x90a2bc, 0xb0c0d6),
      STEAMM = mat(CLOTH, .10, 0, 0x8d98b0, 0x7e89a2, 0x9ea8bf), STEAMW = mat(CLOTH, .25, 0, 0xc79a78, 0xb68a6c, 0xd8ab88), ARCH = mat(BRICK, 0, .08, 0x5a6070, 0x525766, 0x636a7b);

   void car(double z0, double z1, boolean lit) {
      blocksAt(0, 0, 0, 0);
      for (int z = (int)z0; z < z1; z++) for (int s = -1; s <= 1; s += 2) {
         int x = s < 0 ? -8 : 7;
         for (int y = -1; y < 8; y++) set(x, y, z, y == 2 || y == 7 ? COPPER : y < 2 ? TEAL : y < 6 && Math.floorMod(z, 4) != 0 ? lit ? PANEL : UNDER : y == 6 ? TEAL : DARKW);
      }
      for (int z = (int)z0; z < z1; z++) for (int x = -8; x < 8; x++) { set(x, 8, z, Math.abs(x + .5) > 6.6 ? DARKW : ROOFM); set(x, -1, z, UNDER); if (z == (int)z0 || z == (int)z1 - 1) for (int y = 0; y < 8; y++) if (Math.abs(x + .5) > 2.6 || y > 5) set(x, y, z, y == 2 || y == 7 ? COPPER : y > 6 || y < 2 ? TEAL : DARKW); }
      for (int s = -1; s <= 1; s += 2) { box(s * 7.4 - .35, 8.95, z0, s * 7.4 + .35, 9.35, z1, COPPER); for (double z = z0 + 3; z < z1 - 2; z += 6) { box(s * 4.6 - .8, 9, z, s * 4.6 + .8, 9.8, z + 1.8, UNDER); box(s * 4.6 - 1, 9.7, z - .2, s * 4.6 + 1, 10, z + 2, COPPER); } }
   }

   void puff(double x, double y, double z, double r, int k, Mat m) {
      for (int i = 0; i < 7; i++) { double a = hash(k, i, 1) * 6.28, b = hash(k, i, 2) * 2 - 1, q = r * (.5 + .4 * hash(k, i, 3)), d = r * .6; at(x + Math.cos(a) * d, y + b * d * .7, z + Math.sin(a) * d, 360 * hash(k, i, 4), 16); box(-q * .7, -q * .55, -q * .7, q * .7, q * .55, q * .7, m); }
   }

   void pine(double x, double y, double z, double h, int k) {
      at(x, y, z, 90 * hash(k, 1, 1), 16);
      limb(v(0, -1, 0), v(0, h * .3, 0), h * .06, DARKW);
      for (int i = 0; i < 6; i++) { double r = h * (.27 - i * .042), q = h * (.16 + i * .13); box(-r, q, -r, r, q + h * .09, r, PINE); box(-r * .86, q + h * .085, -r * .86, r * .86, q + h * .12, r * .86, PINES); box(-r * .55, q + h * .1, -r * .55, r * .55, q + h * .15, r * .55, PINE); }
      box(-h * .03, h * .9, -h * .03, h * .03, h * 1.06, h * .03, PINES);
   }

   void placeTrain() {
      car(26, 40, true); car(-10, 24, true);
      // the tender, coal, and the engine with its fire
      blocksAt(0, 0, 0, 0);
      for (int z = -32; z < -12; z++) for (int x = -7; x < 7; x++) { set(x, -1, z, UNDER); if (x == -7 || x == 6 || z == -32) for (int y = 0; y < 6; y++) set(x, y, z, y == 2 || y == 5 ? COPPER : TEAL); else for (int y = 0; y < 4 + 2.4 * hash(x, z, 3); y++) set(x, y, z, UNDER); }
      for (int z = -46; z < -34; z++) for (int x = -7; x < 7; x++) { boolean e = x == -7 || x == 6; if (e) for (int y = 0; y < 9; y++) if (y < 4 || y > 6 || z < -44) set(x, y, z, y == 3 || y == 8 ? COPPER : TEAL); set(x, 10, z, ROOFM); if (Math.abs(x + .5) < 5) set(x, 11, z, ROOFM); if (e) set(x, 9, z, ROOFM); }
      for (int x = -5; x < 5; x++) for (int y = 0; y < 9; y++) set(x, y, -46, Math.abs(x + .5) < 2.6 && y > 0 && y < 5 ? FIRE : BOILER);
      for (int z = -78; z < -46; z++) for (int x = -7; x < 7; x++) for (int y = 0; y < 13; y++) { double d = Math.hypot(x + .5, y - 6); if (d < 6.2 && d > 4.4) set(x, y, z, Math.floorMod(z, 7) == 0 ? COPPER : BOILER); }
      disc(v(0, 13.5, -58), v(0, 1, 0), 2.2, 3, 8, COPPER); disc(v(0, 15, -58), v(0, 1, 0), 1.5, 1.6, 8, COPPER);
      disc(v(0, 16, -73), v(0, 1, 0), 2, 8, 8, BOILER); disc(v(0, 20.4, -73), v(0, 1, 0), 2.7, 1.2, 8, COPPER);
      // smoke: up out of the funnel and back over all of them
      for (int i = 0; i < 420; i++) { double t = i / 420.0, z = -73 + 150 * t; puff(4 + 9 * t + 4 * Math.sin(t * 9) + (3 + 9 * t) * (hash(i, 7, 6) - .5), 23 + 19 * Math.sqrt(t) + (4 + 9 * t) * (hash(i, 1, 6) - .5), z, 1.1 + 2.0 * t, i, i < 60 ? STEAMW : STEAMM); }
      // sparks
      for (int i = 0; i < 90; i++) { double t = hash(i, 1, 9); at(1 + 9 * t + 6 * (hash(i, 2, 9) - .5), 22 + 14 * t + 5 * (hash(i, 3, 9) - .5), -72 + 74 * t, 0, 16); double q = .10 + .1 * hash(i, 4, 9); box(-q, -q, -q * 5, q, q, q * 5, FIRE); }
      // the viaduct under it, and the valley
      blocksAt(0, 0, 0, 0);
      for (int z = -300; z < 40; z++) for (int x = -9; x < 9; x++) { if (z > -100 || Math.floorMod(z, 2) == 0 || Math.abs(x + .5) > 7) set(x, -6, z, Math.abs(x + .5) > 8 ? ARCH : UNDER); if (Math.abs(x + .5) > 8) set(x, -5, z, Math.floorMod(z, 6) == 0 ? SNOWM : ARCH); }
      for (double s : new double[] {-2.7, 2.7}) box(s - .2, -4.9, -300, s + .2, -4.5, 40, STEEL);
      for (int i = 0; i < 12; i++) { double z = 26 - i * 28; box(-8, -60, z - 3, 8, -6, z + 3, ARCH); for (int k = 0; k < 7; k++) { double a = Math.PI * k / 7, b = Math.PI * (k + 1) / 7; bar(v(0, -20 + 13 * Math.sin(a), z - 14 + 11 * Math.cos(a)), v(0, -20 + 13 * Math.sin(b), z - 14 + 11 * Math.cos(b)), v(1, 0, 0), 16, 3, ARCH); } }
      land(-230, 230, -330, 40, (x, z) -> { double d = Math.abs(x + .5 + 18 * Math.sin(z * .018)); return -52 + Math.pow(Math.max(0, d - 34), 1.28) * .22 + 10 * n2(x, z, 26, 3) * Math.min(1, d / 60) - (d < 26 ? 4 : 0); }, (x, z, y) -> Math.abs(x + .5 + 18 * Math.sin(z * .018)) < 27 ? WATERN : SNOWM);
      for (int i = 0; i < 1500; i++) { double x = (hash(i, 1, 51) - .5) * 440, z = 30 - 350 * hash(i, 2, 51), d = Math.abs(x + 18 * Math.sin(z * .018)); if (d < 36 || n2(x, z, 30, 15) < .42) continue; double y = -52 + Math.pow(Math.max(0, d - 34), 1.28) * .22 + 10 * n2(x, z, 26, 3) * Math.min(1, d / 60); pine(x, y, z, 11 + 9 * hash(i, 3, 51), i); }
      heaven = d -> {
         double c = cloud(d, 1.1, 24); double[] a = grade(d[1], 0x3a4a6e, 0x1c2748, 0x080d1e, 1.0);
         double[] m = norm(v(-.42, .30, -1)); double g = dot(d, m), o = Math.exp((g - 1) * 60) * .5 + Math.exp((g - 1) * 9) * .18; boolean disc = g > .99925;
         double st = hash((int)(d[0] * 330), (int)(d[1] * 330), (int)(d[2] * 330)) > .9972 && d[1] > .08 ? .55 * (1 - c) : 0, k = .8 + .5 * c;
         return disc ? v(1.5, 1.48, 1.36) : v(a[0] * k + o * .8 + st, a[1] * k + o * .86 + st, a[2] * k + o * .95 + st);
      };
   }
   static final Mat WATERN = mat(TILE, .03, .9, 0x1c2c4a, 0x182642, 0x213354);

   void conductor() {
      for (int d = -1; d <= 1; d += 2) {
         
         limb(v(d * 3.4, 39, 0), v(d * 3.9, 20, .8), 5, TROUSER);
         box(d * 6 - .5, 20, -.6, d * 6 + .5, 38, 1.8, PIPING);
         limb(v(d * 3.9, 21, .8), v(d * 4.2, 3, -.4), 4.2, TROUSER);
         box(d * 6 - .4, 4, -1.2, d * 6 + .4, 20, 1, PIPING);
         box(d * 4.2 - 2.5, 0, -3.4, d * 4.2 + 2.5, 3.4, 3.4, SHOE);
         box(d * 4.2 - 2.1, 0, 3, d * 4.2 + 2.1, 2.2, 7.4, SHOE);
      }
      // the coat: a long trunk, two rows of buttons, skirts before and two long tails behind
      box(-7, 38, -4.4, 7, 63, 4.4, NAVY);
      box(-7.7, 52, -4.8, 7.7, 63.6, 4.7, NAVY);
      box(-6.4, 63, -3.8, 6.4, 65.4, 3.6, NAVYD);
      box(-7.5, 43, -4.9, 7.5, 45.6, 4.9, STRAP);
      box(-1.7, 42.6, 4.7, 1.7, 46, 5.7, BRASS);
      bar(v(-3.2, 62.6, 4.9), v(-1.6, 46, 5), v(1, 0, 0), .8, .6, PIPING);
      bar(v(3.2, 62.6, 4.9), v(1.6, 46, 5), v(1, 0, 0), .8, .6, PIPING);
      for (int i = 0; i < 5; i++) {
         for (int d = -1; d <= 1; d += 2) {
            double x = d * (4.6 - i * .22), y = 60.4 - i * 3.3;
            box(x - .85, y - .85, 4.5, x + .85, y + .85, 5.7, BRASS);
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         box(d * 8.6 - 3, 62.8, -3.4, d * 8.6 + 3, 64.4, 3.4, BRASSD);
         for (int i = 0; i < 5; i++) {
            box(d * 11 - .5, 60.4, -3 + i * 1.3, d * 11 + .5, 63, -2.1 + i * 1.3, BRASS);
         }
         box(d * 4.8 - 2.2, 40.6, 4.5, d * 4.8 + 2.2, 42.4, 5.2, NAVYD);
      }
      // his chain, and the punch at his belt
      for (int i = 0; i < 6; i++) {
         double a = i / 6.0, b = (i + 1) / 6.0;
         limb(v(6 - 10 * a, 50 - 5 * Math.sin(Math.PI * a), 5.2), v(6 - 10 * b, 50 - 5 * Math.sin(Math.PI * b), 5.2), .55, BRASS);
      }
      for (int d = -1; d <= 1; d += 2) {
         
         bar(v(d * 3.7, 42.6, 3.6), v(d * 5, 29, 6), v(1, 0, 0), 6.6, 1.2, NAVY);
         bar(v(d * 7, 42.6, 0), v(d * 8.4, 28, .4), v(0, 0, 1), 7, 1.2, NAVYD);
         bar(v(d * 3.6, 43.4, -4.2), v(d * 4.2, 26, -6.2), v(1, 0, 0), 7, 1.2, NAVY);
         bar(v(d * 4.2, 26.6, -6.2), v(d * 5, 8, -8.4), v(1, 0, 0), 6.6, 1, NAVY);
         bar(v(d * 4.9, 11, -7.4), v(d * 5, 7.4, -7.9), v(1, 0, 0), 6.8, .8, PIPING);
      }
      // the collar, and a scarf that the wind has
      limb(v(0, 64, -.4), v(0, 69, .6), 4.6, NAVYD);
      box(-4.8, 64.4, -4, 4.8, 67.6, 3.9, PIPING);
      box(-5.2, 65.4, -3.6, 5.2, 66.8, 4.4, PIPING);
      double[] at = v(-2.6, 66, -4);
      for (int i = 0; i < 5; i++) {
         double[] to = v(-3 - i * .5, 64.4 - i * 1.6, -11 - i * 7);
         bar(at, to, v(0, 1, 0), 5 - i * .2, .9, PIPING);
         if (i == 4) {
            for (int f = -1; f <= 1; f++) {
               limb(v(to[0], to[1] + f * 1.7, to[2] + .4), v(to[0], to[1] + f * 2, to[2] - 3), .6, BRASSD);
            }
         }
         at = to;
      }
      // the plate: white enamel with a black rim, two bolts, and what is left of a name
      box(-3.6, 68.6, -4.4, 3.6, 80, 2.6, INK);
      disc(v(0, 74, 3.1), v(0, 0, 1), 6.5, 1.4, 9, INK);
      disc(v(0, 74, 3.9), v(0, 0, 1), 5.7, 1.2, 9, ENAMEL);
      for (int r = 0; r < 2; r++) {
         for (int i = 0; i < 7; i++) {
            double x = -3.9 + i * 1.2 + r * .3, y = 75.4 - r * 2.7 + 1.1 * (hash(i, r, 5) - .5);
            bar(v(x - .5, y - 1, 4.6), v(x + .9 * hash(i, r, 6), y + 1, 4.6), v(0, 0, 1), .3, .5, SCRATCH);
         }
      }
      bar(v(-4.8, 73, 4.7), v(4.6, 76, 4.7), v(0, 0, 1), .4, .5, SCRATCH);
      bar(v(-4.6, 75.6, 4.7), v(4.9, 72, 4.7), v(0, 0, 1), .4, .5, SCRATCH);
      for (int d = -1; d <= 1; d += 2) {
         box(d * 4.9 - .4, 73.6, 4.3, d * 4.9 + .4, 74.4, 5, BRASSD);
      }
      // the cap
      box(-6, 78.4, -6, 6, 81.6, 4.6, NAVYD);
      box(-6.2, 79, -6.2, 6.2, 80.4, 4.9, PIPING);
      disc(v(0, 82.4, -.6), v(0, 1, .06), 7.8, 1.7, 8, NAVY);
      bar(v(0, 79, 4), v(0, 77.4, 9), v(1, 0, 0), 11, .8, SHOE);
      disc(v(0, 81.8, 5), v(0, 0, 1), 1.7, .8, 6, BRASS);
      for (int d = -1; d <= 1; d += 2) {
         bar(v(d * 1.4, 81.8, 5), v(d * 4.8, 82.8, 4.4), v(0, 0, 1), 1.2, .5, BRASS);
      }
      for (int d = -1; d <= 1; d += 2) {
         
         double[] sh = v(d * 9, 61.6, 0), el = v(d * 11.8, 47.6, -.6), ha = v(d * 11.4, 36, 6.4);
         limb(sh, el, 5, NAVY);
         limb(el, mix(el, ha, .82), 4.2, NAVY);
         limb(mix(el, ha, .62), mix(el, ha, .84), 5, NAVYD);
         limb(mix(el, ha, .72), mix(el, ha, .76), 5.4, BRASS);
         limb(mix(el, ha, .8), ha, 3.4, GLOVE);
         for (int i = 0; i < 4; i++) {
            double x = ha[0] - 1.8 + i * 1.2;
            limb(v(x, ha[1] + .4, ha[2] + .4), v(x - d * .4, ha[1] - 3.4, ha[2] + 1.8), .95, GLOVE);
         }
         limb(v(ha[0] - d * 2, ha[1] + 1, ha[2] - .2), v(ha[0] - d * 3, ha[1] - 1.6, ha[2] + 2), 1, GLOVE);
      }
      // the shunter's pole: ash, a brass collar, an iron hook, and a lamp under it. It is drawn upright through the right hand
      double px = -11.4, pz = 7.4;
      limb(v(px, 1, pz), v(px, 86, pz), 1.7, ASH);
      limb(v(px, 0, pz), v(px, 4, pz), 2.4, BRASSD);
      limb(v(px, 31, pz), v(px, 39, pz), 2.1, STRAP);
      limb(v(px, 80, pz), v(px, 87.6, pz), 2.9, BRASS);
      double[] last = v(px, 87, pz);
      for (int i = 1; i <= 9; i++) {
         double a = Math.PI * (-.05 + 1.35 * i / 9), r = 4.6;
         double[] p = v(px, 90 + r * Math.sin(a) * 1.25, pz + r - r * Math.cos(a));
         limb(last, p, 2.3 - i * .1, IRON);
         last = p;
      }
      shard(last, v(px, last[1] - 2.4, last[2] - 2.6), 1.6, STEEL);
      limb(v(px, 80, pz + 1), v(px, 79, pz + 5), .7, IRON);
      limb(v(px, 79, pz + 5), v(px, 77, pz + 5), .5, IRON);
      box(px - 1.9, 71.4, pz + 3.1, px + 1.9, 72.6, pz + 6.9, IRON);
      box(px - 1.9, 76.2, pz + 3.1, px + 1.9, 77.4, pz + 6.9, IRON);
      box(px - 1.4, 72.6, pz + 3.6, px + 1.4, 76.2, pz + 6.4, LAMPA);
      // the watch in the other
      limb(v(11.2, 34, 8), v(11.2, 27.6, 8), .5, BRASS);
      disc(v(11.2, 25, 8), v(0, 0, 1), 2.8, 1.4, 7, BRASS);
      disc(v(11.2, 25, 8.8), v(0, 0, 1), 2.2, .5, 7, ENAMEL);
      limb(v(11.2, 25, 9.2), v(11.2, 26.7, 9.2), .35, INK);
      limb(v(11.2, 25, 9.2), v(12.3, 25.2, 9.2), .35, INK);
   }

   public static void main(String[] args) throws Exception {
      GateConceptC8 c = new GateConceptC8();
      c.placeTrain(); c.at(.6, 9, 12, 14, 1.3); c.conductor(); c.hunterAt(3.4, 9, 20.6, -24);
      c.sun(-126, 90, -300, 0xa8bce6, 1.15); c.light(-6.6, 14.6, 13.4, 0xffb860, 70, 1.2); c.light(0, 5, -42, 0xff7a28, 1500, 4); c.light(3, 26, -70, 0xff8a40, 1300, 6); c.light(-6, 17, 27, 0x9fb4dc, 170, 5);
      for (int i = 0; i < 4; i++) c.light(-12, 4, 34 - i * 10, 0xffb050, 45, 3);
      c.eye = v(-12.6, 12.2, 27.5); c.look = v(-.2, 9.9, 1); c.fov = 80; c.ambient = v(.11, .135, .20); c.fog = v(.10, .135, .23); c.fogDepth = 420; c.exposure = 1.12; c.gloss = .16;
      if (args.length > 3) { c.eye = v(-2.6, 11.6, 20.4); c.look = v(.4, 12.6, 12); c.fov = 52; }
      double s = Double.parseDouble(args[1]);
      c.render(new File(args[0], args.length > 3 ? "c8-conductor.png" : "c8-night-train.png"), (int)(1600 * s), (int)(1000 * s), Integer.parseInt(args[2]));
   }
}
