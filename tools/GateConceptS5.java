import com.sololeveling.GateS5Worlds;
import java.io.File;
import java.util.*;

/**
 * Concept art for gate s5, The Orrery, and its Lord (docs/gates/s5-orrery.md). Uses GateConcept's ray tracer, and the gate's own worlds.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptS5.java src/main/java/com/sololeveling/GateS5Worlds.java
 * java -cp <tmp> GateConceptS5 docs/shots/gates/worlds <scale> <samples> [scene ...]
 */
public class GateConceptS5 extends GateConcept {
   static final Mat
      BLUED = mat(METAL, .02, 1, 0x2444a4, 0x1c3890, 0x3058c4), BLUEL = mat(METAL, .04, 1, 0x3f74e6, 0x3566d2, 0x5a8cf4), TEMPER = mat(METAL, 0, 1, 0x5a3c8c, 0x4c3078, 0x6c4aa4), STRAWT = mat(METAL, 0, 1, 0xb88a3c, 0xa67a30, 0xcc9e50),
      BRASSB = mat(METAL, 0, .9, 0xc79a4a, 0xb68a3e, 0xd8ac5c), BRASSD = mat(METAL, 0, .7, 0x7e5e2c, 0x6e5124, 0x8e6c36), VERD = mat(BRICK, 0, .3, 0x4f9e86, 0x468f79, 0x5cae95), VERDD = mat(TILE, 0, .4, 0x2f6b5c, 0x285e50, 0x387a69), INLAY = mat(METAL, 0, .8, 0xc9993c, 0xb98a32, 0xd9aa4a),
      WHITEH = mat(GLOW, 6, 0, 0xdfe9ff), SUNG = mat(GLOW, 2.6, 0, 0xffc88a, 0xffb870, 0xffd8a4), SUNR = mat(GLOW, 1.5, 0, 0xff8a4a);
   static final Map<String, Mat> LOOK = new HashMap<>();
   static final Set<String> THIN = Set.of("fire_coral", "tube_coral_fan", "horn_coral", "bubble_coral_fan", "wheat", "poppy", "oxeye_daisy", "cornflower", "short_grass");

   static void look(String names, int style, double glow, int... hex) { Mat m = mat(style, glow, style == METAL ? .6 : .08, hex); for (String n : names.split(" ")) LOOK.put(n, m); }

   static {
      look("solo_leveling:still_sand sandstone", ROCK, 0, 0xdccb98, 0xd0be8a, 0xe6d6a6); look("prismarine prismarine_bricks", ROCK, 0, 0x5fa595, 0x6fb5a2, 0x528f86); look("dark_prismarine", TILE, 0, 0x335d4e, 0x2c5245); look("sea_lantern", GLOW, 2.2, 0xcdeee4); look("dead_brain_coral_block", ROCK, 0, 0x857e79, 0x7a736e);
      look("tube_coral_block", ROCK, .05, 0x3050cf, 0x2a46bc, 0x3a5ee0); look("brain_coral_block", ROCK, .05, 0xcf5a9f, 0xbc4a8c, 0xe070b2); look("bubble_coral_block", ROCK, .05, 0xa61aa0, 0x94158e, 0xb82cb2); look("fire_coral_block", ROCK, .05, 0xa8242e, 0x961e28, 0xba323c); look("horn_coral_block", ROCK, .05, 0xd8c742, 0xc8b636, 0xe6d652);
      look("fire_coral", CLOTH, .05, 0xb8303a); look("tube_coral_fan", CLOTH, .05, 0x3a60e0); look("horn_coral", CLOTH, .05, 0xe0d050); look("bubble_coral_fan", CLOTH, .05, 0xb030b0);
      look("grass_block moss_block", ROCK, 0, 0x6f9a42, 0x648c3a, 0x7ba84c); look("dirt_path", ROCK, 0, 0x94793f, 0x866c38); look("dirt rooted_dirt coarse_dirt farmland", ROCK, 0, 0x7d5a3c, 0x6f4f34, 0x8a6646); look("stone copper_ore mossy_cobblestone cobblestone", BRICK, 0, 0x7c7e7a, 0x6f716d, 0x888a86); look("oak_planks stripped_oak_log", PLANK, 0, 0xb08d55, 0xa2804a); look("white_terracotta", ROCK, 0, 0xd1b1a1, 0xc6a696); look("oak_log oak_wood", PLANK, 0, 0x5c4629, 0x4f3c22); look("dark_oak_stairs", PLANK, 0, 0x43301b, 0x3a2916, 0x4e3a22); look("azalea_leaves", ROCK, 0, 0x5f8030, 0x527126, 0x6e903c); look("flowering_azalea_leaves", ROCK, .04, 0xb85ab0, 0x7a8a40); look("wheat", CLOTH, 0, 0xd4b04a, 0xc4a03e); look("hay_block", PLANK, 0, 0xc6a11e, 0xb69218); look("pumpkin", ROCK, 0, 0xc87a1c); look("jack_o_lantern", GLOW, 1.4, 0xe8942a); look("lantern", GLOW, 4, 0xffc060); look("poppy", CLOTH, 0, 0xd02a20); look("oxeye_daisy", CLOTH, 0, 0xf0f0e8); look("cornflower", CLOTH, 0, 0x4a6ae0); look("short_grass", CLOTH, 0, 0x6f9a42);
      look("blackstone gilded_blackstone", ROCK, 0, 0x2e2830, 0x26212a, 0x38323c); look("smooth_basalt basalt polished_basalt", ROCK, 0, 0x4a494e, 0x414045, 0x55545a); look("magma_block", GLOW, .9, 0xe06018, 0xa83c10); look("shroomlight", GLOW, 3, 0xffa050); look("netherrack", ROCK, 0, 0x6a2a2a, 0x5c2424);
      look("snow_block snow calcite", ROCK, 0, 0xe6eef2, 0xdbe5ea, 0xf2f8fa); look("packed_ice", CRYSTAL, .05, 0x8eb4f0, 0x80a6e6, 0x9cc0f6); look("blue_ice amethyst_cluster", CRYSTAL, .08, 0x70a4f8, 0x6296ec, 0x80b2fc); look("diorite chiseled_quartz_block", ROCK, 0, 0xbcbcbe, 0xaeaeb0);
   }

   /** A world with its middle here, its feet's height at {@code y}, held in a brass cup on its arm. */
   void world(int which, double cx, double y, double cz) {
      GateS5Worlds.World w = GateS5Worlds.of(which);
      blocksAt(cx, y, cz, 0);
      w.each((x, h, z, b) -> {
         String n = b.contains("[") ? b.substring(0, b.indexOf('[')) : b;
         boolean hid = true; for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) hid &= w.get(x + d[0], h + d[1], z + d[2]) != null;
         if (hid) return;
         Mat m = LOOK.getOrDefault(n, STONE);
         if (THIN.contains(n)) { for (int k = 0; k < 4; k++) { double a = hash(x + k, h, z) * .8 - .4, c = hash(x, h, z + k) * .8 - .4; bar(v(x + a, h, z + c), v(x + a * 1.2, h + .55 + .4 * hash(k, x, z), z + c * 1.2), v(1, 0, 0), .16, .06, m); } return; }
         double top = n.equals("snow") ? .2 : 1; box(x - .5, h, z - .5, x + .5, h + top, z + .5, m);
      });
      if (which == GateS5Worlds.COMET) return;
      double r = w.r + 1.1;
      for (int k = 0; k < 4; k++) { double a = Math.PI * (k / 2.0 + .25), c = Math.cos(a), s = Math.sin(a); double[] p = null; for (int i = 0; i <= 9; i++) { double t = Math.PI / 2 * i / 9, q = r * Math.cos(t), h = -1.6 - (r - 1) * Math.sin(t) * .98; double[] e = v(c * q, h, s * q); if (p != null) bar(p, e, v(-s, 0, c), 1.1, .5, BRASSB); p = e; } disc(v(c * r, -1.4, s * r), v(c, 0, s), .8, .7, 5, INLAY); }
      ring(v(0, -2.3, 0), v(0, 1, 0), r, .5, .9, 48, BRASSD, 0);
      disc(v(0, -r - .4, 0), v(0, 1, 0), 2.6, 1.4, 8, BRASSB); limb(v(0, -r, 0), v(0, -24 - y, 0), 1.5, BRASSD);
   }

   void wheel(double x, double y, double z, double r, int teeth, double turn, Mat m, Mat rim) {
      blocksAt(x, y, z, turn);
      ring(v(0, 0, 0), v(0, 1, 0), r, 3, 2.2, teeth / 2, m, 0); ring(v(0, .2, 0), v(0, 1, 0), r - 3, 1, 2.8, teeth / 2, rim, 0);
      for (int i = 0; i < teeth; i++) { double a = Math.PI * 2 * i / teeth; bar(v(Math.cos(a) * r, 0, Math.sin(a) * r), v(Math.cos(a) * (r + 3.4), 0, Math.sin(a) * (r + 3.4)), v(0, 1, 0), 2, r * Math.PI / teeth, m); }
      for (int i = 0; i < 6; i++) { double a = Math.PI * i / 3; bar(v(Math.cos(a) * r * .12, 0, Math.sin(a) * r * .12), v(Math.cos(a) * (r - 1), 0, Math.sin(a) * (r - 1)), v(0, 1, 0), 1.4, r * .07, rim); }
      disc(v(0, 0, 0), v(0, 1, 0), r * .16, 3, 8, rim);
   }

   void orrery(double[] at) {
      // the table: green copper laid with gold, four horns that hold up the sun
      for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) { double d = Math.hypot(x, z); if (d > 14.4) continue; double a = Math.atan2(z, x) / Math.PI * 4; Mat m = Math.abs(d - 13.6) < .6 || Math.abs(d - 8) < .5 ? INLAY : Math.abs(a - Math.rint(a)) * d < .5 && d > 3 ? VERDD : d < 3.4 ? VERDD : hash(x, 0, z) > .3 ? VERD : VERDD; set(x, -1, z, m); if (d > 13) { set(x, -2, z, VERDD); set(x, -3, z, VERDD); } }
      for (int k = 0; k < 4; k++) { double a = Math.PI * (k / 2.0 + .25); blocksAt(0, 0, 0, 0); double[] p = null; for (int i = 0; i <= 14; i++) { double t = i / 14.0, r = 12.6 + 3.2 * Math.sin(t * 2.9) - 7.4 * t * t, y = -1 + 21.5 * t; double[] e = v(Math.cos(a) * r, y, Math.sin(a) * r); if (p != null) bar(p, e, v(-Math.sin(a), 0, Math.cos(a)), 2.2 - 1.1 * t, 2 - t, i % 4 == 0 ? INLAY : VERDD); p = e; } }
      blocksAt(0, 0, 0, 0); limb(v(0, -3, 0), v(0, -40, 0), 6, BRASSD); for (int i = 0; i < 6; i++) disc(v(0, -6 - i * 5, 0), v(0, 1, 0), 5 + i % 2 * 2, 1.4, 12, BRASSB);
      // the sun
      for (int x = -8; x <= 8; x++) for (int y = -8; y <= 8; y++) for (int z = -8; z <= 8; z++) { double d = Math.sqrt(x * x + y * y + z * z); if (d < 8.3 && d > 6.6) set(x, 27 + y, z, hash(x, y, z) > .82 ? SUNR : SUNG); }
      blocksAt(0, 27, 0, 0); ring(v(0, 0, 0), v(.3, 1, .1), 10.4, .7, 1.2, 40, BRASSB, 0); ring(v(0, 0, 0), v(1, .25, .3), 9.8, .5, .9, 40, BRASSD, 0);
      // the worlds
      double[] o = {88, 65, 42, 23};
      for (int i = 0; i < 4; i++) { double a = Math.toRadians(at[i]); world(i, Math.cos(a) * o[i], 0, Math.sin(a) * o[i]); blocksAt(0, -24 - i * 1.6, 0, 0); bar(v(0, 0, 0), v(Math.cos(a) * o[i], 0, Math.sin(a) * o[i]), v(0, 1, 0), 1.3, 1.6, i % 2 == 0 ? BRASSB : BRASSD); ring(v(0, -1, 0), v(0, 1, 0), o[i], .4, .5, 120, BRASSD, 0); }
      world(GateS5Worlds.COMET, -34, 11, 26);
      blocksAt(0, 0, 0, 0); for (int i = 0; i < 90; i++) { double t = hash(i, 1, 6), q = 6 + 40 * t; bar(v(-34 - q * .86, 10.5 + (hash(i, 2, 6) - .5) * (1 + 6 * t), 26 + q * .5 + (hash(i, 3, 6) - .5) * (1 + 6 * t)), v(-36 - q * .95, 10.5 + (hash(i, 2, 6) - .5) * (1 + 7 * t), 27 + q * .55 + (hash(i, 3, 6) - .5) * (1 + 6 * t)), v(0, 1, 0), .5 - .35 * t, .3, i % 3 == 0 ? BOLT : PALEICE); }
      // what drives them, far below, and beyond the rim
      wheel(0, -34, 0, 74, 96, 3, BRASSD, OLDBRASS); wheel(-104, -44, -52, 52, 66, 8, OLDBRASS, BRASSD); wheel(112, -48, -30, 58, 72, 2, BRASSD, OLDBRASS); wheel(-60, -52, 96, 44, 54, 5, OLDBRASS, BRASSD); wheel(30, -56, -150, 90, 110, 0, OLDBRASS, BRASSD);
      blocksAt(0, 0, 0, 0);
      heaven = d -> { double[] a = d[1] > 0 ? grade(d[1], 0x8fd6a8, 0x1f7a62, 0x06281f, .8) : mix(rgb(0x8fd6a8), rgb(0x0a3a30), Math.min(1, -d[1] * 2.2)); double c = cloud(d, 1.3, 9), k = d[1] > 0 ? .55 + .5 * c : .62; return v(a[0] * k, a[1] * k, a[2] * k); };
   }

   double[] spiral(double r0, double r1, double turns, double t, double from) { double a = from + Math.PI * 2 * turns * t, r = r0 + (r1 - r0) * t; return v(Math.cos(a) * r, Math.sin(a) * r, 0); }

   /** The Mainspring: one ribbon of blued steel, wound. Units; he faces +z; about 152 high to the key's top. */
   void mainspring() {
      // legs: springs of laid leaves, bowed back like a hound's, in clamps of brass
      for (int s = -1; s <= 1; s += 2) {
         double[][] leg = {v(s * 12, 62, -2), v(s * 21, 42, 9), v(s * 22, 22, -9), v(s * 23, 4, 2)};
         for (int i = 0; i < 3; i++) for (int k = 0; k < 4; k++) { double o = k * 2 - 3, sh = .06 * k; bar(mix(v(leg[i][0], leg[i][1], leg[i][2] + o), v(leg[i + 1][0], leg[i + 1][1], leg[i + 1][2] + o), -.04 + sh), mix(v(leg[i][0], leg[i][1], leg[i][2] + o), v(leg[i + 1][0], leg[i + 1][1], leg[i + 1][2] + o), 1.04 - sh), v(1, 0, 0), 11 - k * .8, 1.9, k % 2 == 0 ? BLUED : k == 1 ? TEMPER : BLUEL); }
         for (int i = 1; i < 3; i++) { box(leg[i][0] - 5.4, leg[i][1] - 3, leg[i][2] - 5, leg[i][0] + 5.4, leg[i][1] + 3, leg[i][2] + 6, BRASSB); disc(v(leg[i][0] + s * 5.6, leg[i][1], leg[i][2]), v(1, 0, 0), 2.4, 1.6, 6, INLAY); }
         box(s * 23 - 6, 0, -5, s * 23 + 6, 5, 8, BRASSD); for (int k = -1; k <= 1; k++) shard(v(s * 23 + k * 4, 3, 7), v(s * 23 + k * 5, .6, 15), 3, BRASSB);
      }
      disc(v(0, 62, -2), v(1, 0, 0), 8, 24, 8, BRASSD); disc(v(0, 62, -2), v(1, 0, 0), 5, 30, 8, INLAY);
      // the barrel: he is wound inside it. His chest is the coil itself
      double cy = 88;
      ring(v(0, cy, -4), v(0, 0, 1), 26, 2.6, 15, 32, BRASSB, 0); ring(v(0, cy, 4.4), v(0, 0, 1), 26.6, 3.4, 2.4, 32, INLAY, 0); ring(v(0, cy, -12), v(0, 0, 1), 26.6, 3.4, 2.4, 32, BRASSD, 0);
      for (int i = 0; i < 24; i++) { double a = Math.PI * 2 * i / 24; bar(v(Math.cos(a) * 27, cy + Math.sin(a) * 27, -4), v(Math.cos(a) * 31, cy + Math.sin(a) * 31, -4), v(0, 0, 1), 6, 3.6, BRASSB); }
      double[] p = null; int n = 150; for (int i = 0; i <= n; i++) { double t = i / (double) n; double[] q = spiral(6.5, 24, 5.6, t, .4); q[1] += cy; q[2] = 1.5 + 5 * (1 - t) * (1 - t); if (p != null) bar(p, q, v(0, 0, 1), 11, 1.1, i % 9 < 2 ? BLUEL : t < .3 ? TEMPER : BLUED); p = q; }
      disc(v(0, cy, 4), v(0, 0, 1), 5.6, 12, 8, STRAWT); box(-3.2, cy - 3.2, 8, 3.2, cy + 3.2, 13, WHITEH);
      // shoulders and a long low head, one slot of light in it, a ratchet for a crest
      for (int s = -1; s <= 1; s += 2) { for (int k = 0; k < 4; k++) bar(v(s * (17 + k * 2), cy + 27 + k * 1.8 - (k == 3 ? 3 : 0), -13 + k * 2), v(s * (39 + k), cy + 14 - k * 3, -9 + k * 2), v(0, 0, 1), 17 - k * 2.6, 2, k % 2 == 0 ? BLUED : TEMPER); disc(v(s * 27, cy + 19, -3), v(1, .3 * s, 0), 9, 9, 8, BRASSB); disc(v(s * 31.8, cy + 20.4, -3), v(1, .3 * s, 0), 6, 2, 8, INLAY); }
      for (int i = 0; i < 4; i++) disc(v(0, cy + 27 + i * 2.6, -1 + i * 1.6), v(0, 1, .4), 5.6 - i * .4, 1.5, 7, i % 2 == 0 ? BLUED : TEMPER);
      bar(v(0, cy + 43, -3), v(0, cy + 35, 17), v(1, 0, 0), 12, 11, BLUED); bar(v(0, cy + 47.6, -4), v(0, cy + 38, 20), v(1, 0, 0), 9, 3, BLUEL); bar(v(0, cy + 37, 2), v(0, cy + 31, 14), v(1, 0, 0), 8.6, 4, TEMPER); bar(v(0, cy + 41, 18.4), v(0, cy + 34.6, 19.4), v(1, 0, 0), 2.2, 2, WHITEH); for (int s = -1; s <= 1; s += 2) bar(v(s * 6.4, cy + 44, 0), v(s * 6.4, cy + 36.6, 15), v(1, 0, 0), 1.4, 6, BRASSB);
      ring(v(0, cy + 45, -4), v(1, 0, 0), 9.4, 2, 2.4, 16, BRASSB, 0); for (int i = 0; i < 14; i++) { double a = Math.PI * 2 * i / 14; double[] e = v(0, cy + 45 + Math.cos(a) * 10, -4 + Math.sin(a) * 10); shard(e, v(0, cy + 45 + Math.cos(a + .3) * 15, -4 + Math.sin(a + .3) * 15), 2.6, INLAY); }
      // the key between his shoulders: whoever winds him is long gone, and it turns by itself
      limb(v(0, cy + 6, -11), v(0, cy + 6, -26), 5, BRASSD); disc(v(0, cy + 6, -26), v(0, 0, 1), 6, 4, 8, INLAY);
// two long leaves of open brass, one over the right shoulder, one behind the left hip: never level, so never ears
double tilt = Math.toRadians(56), kc = Math.cos(tilt), ks = Math.sin(tilt);
for (int s = -1; s <= 1; s += 2) {
   double[][] leaf = {{5, -3}, {15, -13}, {32, -17}, {50, -12}, {66, 0}, {50, 12}, {32, 17}, {15, 13}, {5, 3}};
   for (int k = 0; k + 1 < leaf.length; k++) { double[] e = v(s * (leaf[k][0] * -kc - leaf[k][1] * ks), cy + 6 + s * (leaf[k][0] * ks - leaf[k][1] * kc), -26), f = v(s * (leaf[k + 1][0] * -kc - leaf[k + 1][1] * ks), cy + 6 + s * (leaf[k + 1][0] * ks - leaf[k + 1][1] * kc), -26); bar(mix(e, f, -.05), mix(e, f, 1.05), v(0, 0, 1), 5, 6.4, BRASSB); bar(mix(e, f, -.02), mix(e, f, 1.02), v(0, 0, 1), 6.4, 1.6, INLAY); }
   for (int k = 0; k < 3; k++) { double u = 20 + k * 13, h = 11 - k * 2.4; limb(v(s * (u * -kc + h * ks), cy + 6 + s * (u * ks + h * kc), -26), v(s * (u * -kc - h * ks), cy + 6 + s * (u * ks - h * kc), -26), 2.2, BRASSD); }
}
      // his right arm: the ribbon let out, ending in the hook that once held it to the barrel
      double[][] arm = {v(-31, cy + 19, -2), v(-47, cy + 10, 6), v(-55, cy - 10, 17), v(-52, cy - 30, 28), v(-38, cy - 44, 38), v(-20, cy - 48, 47), v(-4, cy - 41, 54), v(6, cy - 27, 58), v(6, cy - 13, 58), v(-2, cy - 5, 57)};
      for (int i = 0; i + 1 < arm.length; i++) { double[] f = v(.2, .25, 1); for (int k = 0; k < 3; k++) { double[] a = mix(arm[i], arm[i + 1], k / 3.0), b = mix(arm[i], arm[i + 1], (k + 1.12) / 3.0); bar(a, b, f, 10 - i * .35, 1.8, (i * 3 + k) % 5 == 0 ? BLUEL : BLUED); double[] g = v(a[0] + .3, a[1] + 1.2, a[2] + 1); bar(g, v(b[0] + .3, b[1] + 1.2, b[2] + 1), f, 9.4 - i * .35, .5, STRAWT); } }
      shard(arm[9], v(-15, cy - 7, 54), 4.4, BLUEL);
      // his left: still coiled, held like a whip
      double[][] l = {v(31, cy + 19, -2), v(46, cy + 6, 3), v(49, cy - 13, 11)}; for (int i = 0; i < 2; i++) for (int k = 0; k < 3; k++) bar(v(l[i][0] + k * 1.7, l[i][1], l[i][2] + k), v(l[i + 1][0] + k * 1.7, l[i + 1][1], l[i + 1][2] + k), v(0, 0, 1), 8, 1.2, k == 1 ? TEMPER : BLUED);
      disc(v(48, cy + 5, 4), v(1, 0, 0), 4.6, 9, 7, BRASSB); p = null; for (int i = 0; i <= 80; i++) { double[] q = spiral(3, 16, 3.4, i / 80.0, 1.7); q = v(50 + i * .05, cy - 29 + q[1], 13 + q[0]); if (p != null) bar(p, q, v(1, 0, 0), 9, 1.1, i % 7 < 2 ? BLUEL : BLUED); p = q; }
      disc(v(50, cy - 29, 13), v(1, 0, 0), 3.4, 11, 7, BRASSB);
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      for (String name : new String[] {"s5-orrery", "s5-mainspring", "s5-quay"}) {
         if (args.length > 3 && !Arrays.asList(args).subList(3, args.length).contains(name)) continue;
         GateConceptS5 c = new GateConceptS5();
         boolean quay = name.endsWith("quay"), near = name.endsWith("spring");
         c.orrery(quay ? new double[] {78, 238, 118, 20} : new double[] {287, 251, 306, 214});
         c.at(2.2, 0, -.6, -20, 1.24); c.mainspring();
         c.hunterAt(quay ? -1.4 : -3.6, quay ? 8 : 0, quay ? 101 : 7.6, quay ? 6 : 28);
         c.light(0, 27, 10.5, 0xffc48a, 1050, 5); c.light(0, 17, 0, 0xffc890, 420, 4); c.light(-26, 30, 40, 0xa8f0cc, 700, 8); c.sun(-90, 160, 120, 0xb8ffe0, .5);
         c.eye = quay ? v(.6, 10.4, 107) : near ? v(-2.4, 3, 17) : v(-6.8, 3.4, 13.8); c.look = quay ? v(0, 5, 0) : near ? v(2, 6.2, 0) : v(4.4, 7.4, -10); c.fov = quay ? 72 : near ? 52 : 78;
         c.ambient = v(.16, .23, .2); c.fog = v(.17, .36, .27); c.fogDepth = 260; c.exposure = .95;
         c.render(new File(dir, name + ".png"), (int) (1600 * scale), (int) (1000 * scale), spp);
      }
   }
}
