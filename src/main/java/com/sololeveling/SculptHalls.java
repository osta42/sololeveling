package com.sololeveling;

/** The descent's two great halls and the void, block by block, from the owner's approved drafts (docs/HOLLOW_CROWN.md). */
public class SculptHalls extends SculptBodies {
   void instruments() {
      // the table, the drains, the trays, the screens
      at(0, 0, 0, 0, 1);
      ring(v(8, .2, 8), v(0, 1, 0), 44, 1.2, .6, 40, IRON, 0); 
      at(-4.6, 0, 1.2, 24, 1);
      box(-9, 0, -4, -6, 12, 4, IRON); box(6, 0, -4, 9, 12, 4, IRON); box(-17, 12, -8, 17, 14.5, 8, SPRUCE); box(-16, 14.5, -7, 16, 16.5, 7, APRON); box(-15, 16, -5, -8, 18.5, 5, LINEN);
      for (double x : new double[] {-5, 2, 9}) box(x, 14, -8.4, x + 1.6, 17.1, 8.4, LEATHER);
      bar(v(12, 15, 8.2), v(12, 5, 8.6), v(1, 0, 0), 9, .5, APRON);
      at(5.4, 0, .4, -30, 1);
      box(-7, 13, -5, 7, 14, 5, STEEL); box(-.8, 0, -.8, .8, 13, .8, IRON); box(-5, 0, -.8, 5, 1, .8, IRON);
      for (int i = 0; i < 6; i++) box(-6 + i * 2, 14, -3 + hash(i, 1, 2) * 2, -5.4 + i * 2, 14.5, 3 + hash(i, 2, 2), STEEL);
      box(3.5, 14, -4, 5.5, 18, -2, VIAL);
      for (int s = -1; s <= 1; s += 2) {
         at(s * 9.3, 0, -5.4, -s * 40, 1);
         box(-16, 0, -.6, -15, 38, .6, BRASS); box(15, 0, -.6, 16, 38, .6, BRASS); box(-16, 37, -.6, 16, 38, .6, BRASS);
         for (int i = 0; i < 10; i++) box(-15 + i * 3, 4 + hash(i, s, 4) * 6, -.5 + (i & 1) * .9, -12 + i * 3, 37, .1 + (i & 1) * .9, APRON);
      }
   }

   void statue(double x, double y, double z, double turnDeg, double scale, boolean king) {
            force = STONE;
      at(x, y, z, turnDeg, scale);
      if (king) crystalKing(); else surgeon();
      force = null;
   }

   void jar(double x, double y, double z, double turnDeg, int seed) {
      blocksAt(x, y, z, turnDeg);
      Mat fluid = seed % 3 == 0 ? FLUIDP : FLUID;
      disc(v(0, 1, 0), v(0, 1, 0), 5.6, 2, 8, OLDBRASS); disc(v(0, 9.5, 0), v(0, 1, 0), 4.4, 15, 8, fluid); disc(v(0, 17.6, 0), v(0, 1, 0), 5.2, 1.6, 8, BRASS); disc(v(0, 19, 0), v(0, 1, 0), 3, 1.6, 6, OLDBRASS);
      for (int i = 0; i < 8; i++) { double a = Math.PI * 2 * (i + .5) / 8; limb(v(Math.cos(a) * 4.8, 1, Math.sin(a) * 4.8), v(Math.cos(a) * 4.8, 17.5, Math.sin(a) * 4.8), .45, BRASS); }
      // a shape against the glass: curled, long, not quite a man
      double s = hash(seed, 1, 1) - .5;
      box(-1 + s, 12, 4.2, 1.2 + s, 14.6, 4.75, DARKFIG); box(-.5, 6.6, 4.2, .6, 12.2, 4.7, DARKFIG);
      for (int i = 0; i < 4; i++) box(-1.7 + i * .15, 11 - i * 1.1, 4.2, 1.8 - i * .15, 11.45 - i * 1.1, 4.72, DARKFIG);
      limb(v(-1.4, 11.4, 4.45), v(-2.6, 8.4, 4.3), .5, DARKFIG); limb(v(-2.6, 8.4, 4.3), v(-1, 6, 4.5), .45, DARKFIG); limb(v(1.5, 11.4, 4.45), v(2.5, 14.4, 4.2), .5, DARKFIG); limb(v(2.5, 14.4, 4.2), v(1.6, 16.4, 4.4), .4, DARKFIG);
      limb(v(-.3, 6.8, 4.5), v(-1.7, 4.6, 4.4), .6, DARKFIG); limb(v(-1.7, 4.6, 4.4), v(-.4, 2.6, 4.5), .5, DARKFIG); limb(v(.4, 6.8, 4.5), v(1.9, 5, 4.4), .6, DARKFIG); limb(v(1.9, 5, 4.4), v(1.2, 2.8, 4.5), .5, DARKFIG);
      double[] l = w(v(0, 9, 8));
      instance(seed % 3 == 0 ? 0x8a48e0 : 0x3fd08c, 55, l[0], l[1], l[2]);
   }

   void gear(double[] c, double[] n, double r, Mat m) {
      disc(c, n, r, 1.2, 10, m); disc(c, n, r * .35, 2.6, 6, IRON); ring(c, n, r * .72, .8, 2, 18, BRASS, 0);
      n = norm(n);
      double[] u = norm(cross(v(0, 1, 0), n)), q = cross(n, u);
      int teeth = (int) (r * 2.2);
      for (int i = 0; i < teeth; i++) {
         double a = Math.PI * 2 * i / teeth, x = Math.cos(a), y = Math.sin(a);
         double[] d = v(u[0] * x + q[0] * y, u[1] * x + q[1] * y, u[2] * x + q[2] * y);
         bar(v(c[0] + d[0] * r * .97, c[1] + d[1] * r * .97, c[2] + d[2] * r * .97), v(c[0] + d[0] * (r + 1.3), c[1] + d[1] * (r + 1.3), c[2] + d[2] * (r + 1.3)), cross(n, d), 1.3, 1.1, m);
      }
   }

   static double dome(double d) {
      return 72 + 34 * Math.sqrt(Math.max(0, 1 - d * d / (59.0 * 59)));
   }

   void grandTheatre() {
      int R = 65;
      for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
         double d = Math.hypot(x, z), a = Math.toDegrees(Math.atan2(z, x));
         if (d > R) continue;
         if (d < 22.5) {
            Mat m = d < 4 ? DTILE : Math.abs(d - 12) < .6 || d > 21 ? BLACK : Math.abs(d - 13.5) < .6 ? OLDBRASS : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? PALE : DTILE;
            set(x, -1, z, m); set(x, -2, z, ROCKM);
            if (d > 21.2) for (int y = -6; y < -1; y++) set(x, y, z, DEEP);
         } else if (d < 27) {
            boolean bridge = Math.min(Math.abs(x), Math.abs(z)) <= 2;
            set(x, -4, z, FLUID); if (bridge) { set(x, -1, z, DTILE); if (Math.min(Math.abs(x), Math.abs(z)) == 2) set(x, 0, z, BLACK); }
         } else if (d < 57) {
            int tier = (int) Math.min(11, (d - 27) / 2.5), top = 1 + tier * 3;
            double in = d - 27 - tier * 2.5, side = Math.abs(Math.IEEEremainder(a - 22.5, 45)) * d * Math.PI / 180, gate = Math.min(Math.abs(x), Math.abs(z));
            boolean stair = side < 2.2;
            if (gate <= 3 && d < 42) { // the four ways in, under the standings
               set(x, -1, z, DTILE);
               for (int y = 8 - (gate == 3 ? 1 : 0); y <= Math.max(top, 9); y++) set(x, y, z, y == top ? OAK : BLACK);
               if (gate == 3) for (int y = 0; y < 8; y++) if (((int) d & 3) == 0) set(x, y, z, BLACK);
               continue;
            }
            if (stair) top += (int) (in * 1.2) - 2;
            for (int y = Math.max(-5, top - 5); y <= top; y++) set(x, y, z, y == top ? stair ? PALE : OAK : (int) Math.floor(a / 3) % 4 == 0 ? SPRUCE : DEEP);
            if (gate < 5 && d < 43) for (int y = -1; y < top; y++) set(x, y, z, BLACK);
            if (!stair && in < 1) {
               set(x, top + 1, z, RAIL);
               if ((x * 31 + z * 17 & 63) == 5) set(x, top + 2, z, RAILLAMP);
            }
         } else {
            double lat = Math.abs(Math.IEEEremainder(a, 22.5)) * d * Math.PI / 180;
            set(x, 35, z, BLACK);
            for (int y = 32; y < 35; y++) if (d < 58.5) set(x, y, z, TUFF);
            for (int y = 36; y <= 73; y++) {
               double half = y < 50 ? 8.6 : 8.6 * (1 - Math.pow((y - 50) / 15.0, 1.7));
               boolean open = y < 65 && lat < half, trim = y < 66 && lat < half + 1.2;
               if (d < 60) { if (!open) set(x, y, z, trim ? BLACK : y == 68 || y == 73 ? BLACK : lat > 10.4 ? PALE : TUFF); }
               else if (d >= 63.5) set(x, y, z, DEEP);
               else if (!open && lat > 9.6) set(x, y, z, DEEP);
            }
         }
      }
      for (int x = -60; x <= 60; x++) for (int z = -60; z <= 60; z++) {
         double d = Math.hypot(x, z);
         if (d > 59.4) continue;
         double a = Math.toDegrees(Math.atan2(z, x)), rib = Math.abs(Math.IEEEremainder(a - 11.25, 22.5)) * d * Math.PI / 180;
         int hi = (int) dome(d), lo = (int) Math.min(hi, dome(d + 1.2));
         if (d < 8) { set(x, 106, z, (Math.abs(x) % 4 == 0 || Math.abs(z) % 4 == 0) ? IRON : OCULUS); continue; }
         boolean r = rib < 1.1 || Math.abs(d - 30) < .8 || Math.abs(d - 47) < .8 || d < 10;
         for (int y = lo; y <= hi; y++) set(x, y, z, r ? OLDBRASS : DEEP);
         if (r) set(x, lo - 1, z, OLDBRASS);
      }
      for (int k = 0; k < 16; k++) {
         bone("bay" + k, "root", null);
         double a = Math.PI * 2 * k / 16, x = Math.cos(a), z = Math.sin(a), turn = Math.toDegrees(Math.atan2(-x, -z));
         if (k % 4 == 2) { statue(x * 57, 36, z * 57, turn, 8.5, false); instance(0xffc890, 420, x * 41, 44, z * 41); }
         else jar(x * 61.4, 36, z * 61.4, turn, k + 3);
         if (k % 4 != 2) { blocksAt(0, 0, 0, 0); tube(v(x * 61, 56, z * 61), v(x * 5, 60, z * 5), 9 + 3 * (k % 3), .8, TUBE); }
      }
      bone("root", "", null);
      // the works in the dome and the arms that hang from it
      blocksAt(0, 0, 0, 0);
      bone("gear0", "root", v(-34, 84, -33)); gear(v(-34, 84, -33), v(34, -26, 33), 12, OLDBRASS); bone("gear1", "root", v(-15, 92, -40)); gear(v(-15, 92, -40), v(15, -40, 40), 8, BRASS); bone("gear2", "root", v(36, 85, -31)); gear(v(36, 85, -31), v(-36, -28, 31), 11, BRASS); bone("gear3", "root", v(18, 91, -41)); gear(v(18, 91, -41), v(-18, -40, 41), 7, OLDBRASS); bone("gear4", "root", v(0, 86, -48)); gear(v(0, 86, -48), v(0, -26, 48), 6.4, IRON);
      double[][][] arm = {{v(-30, 92, -18), v(-40, 66, -14), v(-23, 47, -9)}, {v(30, 92, -18), v(41, 68, -15), v(24, 50, -10)}, {v(-22, 95, 22), v(-34, 72, 24), v(-25, 54, 16)}, {v(22, 95, 22), v(35, 70, 24), v(26, 52, 15)}};
      for (int i = 0; i < 4; i++) {
         double[][] q = arm[i];
         bone("arm" + i, "root", q[0]); bone("arm" + i + "b", "arm" + i, q[1]); bone("arm" + i + "c", "arm" + i + "b", q[2]); bone("arm" + i, "", null);
         limb(q[0], q[1], 2.8, OLDBRASS); bone("arm" + i + "b", "", null); limb(q[1], q[2], 2.2, BRASS); bone("arm" + i, "", null); limb(v(q[0][0], q[0][1], q[0][2] + 2.4), v(q[1][0], q[1][1], q[1][2] + 2.4), .9, STEEL); bone("arm" + i + "b", "", null); limb(v(q[1][0], q[1][1] - 2, q[1][2] + 1), v(q[2][0], q[2][1] - 1.6, q[2][2] + 1), .8, STEEL);
         for (int j = 0; j < 3; j++) { bone("arm" + i + (j == 0 ? "" : j == 1 ? "b" : "c"), "", null); disc(q[j], v(.2, 0, 1), 3 - j * .4, 4, 6, IRON); disc(q[j], v(.2, 0, 1), 1.7 - j * .2, 5, 5, BRASS); }
         bone("arm" + i, "", null);
         for (int j = 1; j < 5; j++) limb(mix(q[0], q[1], j / 5.0 - .02), mix(q[0], q[1], j / 5.0 + .02), 3.6, BRASS);
      }
      double[] t = arm[1][2];
      bone("arm1c", "", null);
      disc(v(t[0] - 2, t[1] - 5, t[2] + 2), v(-.5, .1, 1), 7, .5, 9, STEEL); disc(v(t[0] - 2, t[1] - 5, t[2] + 2.2), v(-.5, .1, 1), 2, 1.6, 5, BRASS);
      for (int i = 0; i < 20; i++) { double a = Math.PI * 2 * i / 20, c = Math.cos(a), s = Math.sin(a); limb(v(t[0] - 2 + c * 6.3, t[1] - 5 + s * 6.9, t[2] + 2 + c * 3.1), v(t[0] - 2 + c * 7.6, t[1] - 5 + s * 8.3, t[2] + 2 + c * 3.7), .7, STEEL); }
      t = arm[0][2];
      bone("arm0c", "", null);
      limb(t, v(t[0] + 2, t[1] - 8, t[2] + 1), 3, FLUIDP); limb(v(t[0] + .4, t[1] - 1.4, t[2] + .2), v(t[0] - .2, t[1] + .8, t[2]), 3.8, BRASS); limb(v(t[0] + 1.9, t[1] - 7.4, t[2] + 1), v(t[0] + 2.3, t[1] - 9, t[2] + 1.1), 3.8, BRASS); limb(v(t[0] + 2.2, t[1] - 9, t[2] + 1), v(t[0] + 5, t[1] - 21, t[2] + 2.6), .5, STEEL);
      for (int i = 2; i < 4; i++) { bone("arm" + i + "c", "", null); t = arm[i][2]; double s = i == 2 ? 1 : -1; double[][] h = {t, v(t[0] + s, t[1] - 6, t[2]), v(t[0] + s * 4, t[1] - 10, t[2] - 1), v(t[0] + s * 8, t[1] - 8.6, t[2] - 2), v(t[0] + s * 8.8, t[1] - 5, t[2] - 2)}; for (int j = 1; j < 5; j++) limb(h[j - 1], h[j], 1.6 - j * .25, STEEL); }
      // the lamp, fifteen across, on four chains
      double y0 = 39;
      bone("lamp", "root", v(0, 104, 0));
      for (int i = 0; i < 4; i++) { double a = Math.PI / 4 + Math.PI / 2 * i; for (int j = 0; j < 22; j++) { double[] p = mix(v(Math.cos(a) * 6, y0 + 2, Math.sin(a) * 6), v(Math.cos(a) * 17, 104, Math.sin(a) * 17), j / 22.0), q = mix(v(Math.cos(a) * 6, y0 + 2, Math.sin(a) * 6), v(Math.cos(a) * 17, 104, Math.sin(a) * 17), (j + .8) / 22.0); bar(p, q, (j & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), 1.1, .4, IRON); } }
      blocksAt(0, y0, 0, 0);
      disc(v(0, .8, 0), v(0, 1, 0), 8, 1.4, 12, OLDBRASS); disc(v(0, 2.2, 0), v(0, 1, 0), 5, 1.6, 8, BRASS); ring(v(0, 0, 0), v(0, 1, 0), 8, .7, 2.2, 26, BRASS, 0);
      for (int i = 0; i < 13; i++) { double r = i == 12 ? 0 : i < 8 ? 6 : 3, a = i < 8 ? Math.PI * 2 * i / 8 : Math.PI * 2 * (i + .5) / 4; double[] c = v(Math.cos(a) * r, 0, Math.sin(a) * r); disc(c, v(0, 1, 0), i < 8 ? 1.7 : 1.3, .7, 6, BRASS); disc(v(c[0], -.3, c[2]), v(0, 1, 0), i < 8 ? 1.35 : 1, .6, 6, LAMP); }
      bone("table", "root", v(0, 0, 0)); instruments();
      for (int k = 0; k < 8; k++) { double a = Math.PI * 2 * (k + .5) / 8; instance(0x3fd08c, 16, Math.cos(a) * 24.8, -2, Math.sin(a) * 24.8); }
      instance(0x7f90d0, 900, 0, 66, 0);
   }

   void bed(double x, double y, double z, double turnDeg, boolean red) {
      at(x, y, z, turnDeg, 1.15);
      for (int s = -1; s <= 1; s += 2) { box(s * 7.2 - .8, 0, -15, s * 7.2 + .8, 15, -13.4, IRON); box(s * 7.2 - .8, 0, 13, s * 7.2 + .8, 11, 14.6, IRON); }
      box(-7.6, 13, -14.8, 7.6, 14.4, -13.6, IRON); box(-7.6, 6, -14, 7.6, 7.6, 14, IRON); box(-7.2, 7.6, -13.6, 7.2, 10.4, 13.6, LINEN); box(-5.6, 10, -13, 5.6, 12.6, -8, LINEN);
      bar(v(0, 11, -4), v(0, 11, 12), v(1, 0, 0), 16, 1.2, red ? RED : LINEN); bar(v(7.8, 11, 4), v(8.6, 3, 5), v(0, 0, 1), 13, .8, red ? RED : LINEN);
   }

   void burst(double x, double y, double z, double lx, double ly, double lz, double len, int n, int seed) {
      blocksAt(x, y, z, 0);
      double[] lean = norm(v(lx, ly, lz));
      for (int i = 0; i < n; i++) {
         double[] d = norm(v(lean[0] + 1.3 * (hash(i, seed, 1) - .5), lean[1] + 1.3 * (hash(i, seed, 2) - .5), lean[2] + 1.3 * (hash(i, seed, 3) - .5)));
         double l = len * (.35 + .75 * hash(i, seed, 4)), o = len * .16;
         double[] b = v((hash(i, seed, 5) - .5) * o, (hash(i, seed, 6) - .5) * o, (hash(i, seed, 7) - .5) * o);
         shard(b, v(b[0] + d[0] * l, b[1] + d[1] * l, b[2] + d[2] * l), len * (.07 + .08 * hash(i, seed, 8)), i % 3 == 0 ? PALECRY : AMETHYST);
      }
      instance(0x9050ff, len * len * .28, x + lean[0] * len * .75, y + lean[1] * len * .75, z + lean[2] * len * .75);
   }

   static Mat rose(double x, double y, double r) {
      double d = Math.hypot(x, y) / r, a = Math.atan2(y, x);
      if (d > 1) return null;
      if (d < .16) return OCULUS;
      double petal = Math.abs(Math.IEEEremainder(a, Math.PI / 6)), wide = d < .58 ? .19 : .1;
      if (d < .2 || Math.abs(d - .58) < .035 || Math.abs(d - .95) < .05) return BLACK;
      if (d < .58) return petal < wide ? GLASS : BLACK;
      double p = Math.abs(Math.IEEEremainder(a, Math.PI / 12));
      return p < .1 ? ((int) Math.floor(a / (Math.PI / 12)) & 1) == 0 ? GLASSB : GLASS : BLACK;
   }

   static int vault(double x) {
      return 46 + (int) Math.round(18 * (1 - Math.pow(Math.min(1, Math.abs(x) / 19.0), 1.8)));
   }

   void cathedral(boolean king) {
      int near = 44, far = -64;
      for (int z = far; z <= near; z++) {
         int k = Math.floorMod(z, 14), c = k - 7; // piers at k 0
         for (int x = -32; x <= 32; x++) {
            int ax = Math.abs(x);
            set(x, -1, z, ax <= 3 ? RED : ax == 4 ? GOLD : ax < 19 && (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? DTILE : BLACK); set(x, -2, z, ROCKM);
            if (ax <= 19) {
               int hi = vault(ax), lo = Math.min(hi, vault(ax + 1));
               double diag = Math.abs(ax / 19.0 - Math.abs(c) / 7.0);
               boolean rib = k == 0 || k == 13 || diag < .085 || ax == 0;
               for (int y = lo; y <= hi; y++) set(x, y, z, rib ? PALE : DEEP);
               if (rib) set(x, lo - 1, z, PALE);
               set(x, hi + 1, z, ROCKM);
            } else if (ax < 31) { set(x, 22 + (k == 0 ? -1 : 0), z, k == 0 ? PALE : DEEP); set(x, 23, z, ROCKM); }
            if (ax >= 31) for (int y = 0; y < 24; y++) {
               boolean win = ax == 31 && Math.abs(c) <= 3 && y >= 7 && y < 18 - Math.abs(c);
               set(x, y, z, win ? null : ax == 32 && Math.abs(c) <= 3 && y >= 7 && y < 18 - Math.abs(c) ? (y / 3 + c) % 3 == 0 ? GLASSB : GLASS : y < 2 ? BLACK : DEEP);
            }
            if (ax == 19 || ax == 20) for (int y = 0; y <= 47; y++) {
               double half = y < 12 ? 5 : 5 * (1 - Math.pow((y - 12) / 7.0, 1.7));
               boolean arch = y < 19 && Math.abs(c) <= half, gal = y >= 25 && y < 32 - (Math.floorMod(c, 4) == 2 ? 0 : 1) && Math.floorMod(c, 4) != 0 && Math.abs(c) < 6, clear = y >= 35 && y < 46 - Math.abs(c) && Math.abs(c) <= 4;
               if (arch) continue;
               if (gal) { if (ax == 20 && y < 26) set(x, y, z, OAK); continue; }
               if (clear) { if (ax == 20) set(x, y, z, c == 0 || y % 5 == 0 ? BLACK : (y / 2 + c) % 4 == 0 ? GLASSB : GLASS); continue; }
               set(x, y, z, y == 22 || y == 23 || y == 33 || y == 46 ? BLACK : y < 19 && Math.abs(c) <= half + 1.3 ? BLACK : TUFF);
            }
            if (ax >= 21 && ax <= 25 && k != 0) set(x, 24, z, OAK);
            if (ax == 25) for (int y = 24; y < 33; y++) set(x, y, z, DEEP);
         }
         if (k <= 1 || k >= 12) for (int s = -1; s <= 1; s += 2) for (int y = 0; y < 47; y++) {
            boolean shaft = k == 0 || k == 13;
            for (int x = shaft ? 16 : 17; x <= 18; x++) set(s * x, y, z, y < 3 || y > 44 || y == 22 ? BLACK : shaft && x == 16 ? PALE : TUFF);
         }
         if (k == 0) for (int s = -1; s <= 1; s += 2) for (int y = 40; y < 47; y++) for (int x = 16 - (y - 40) / 2; x < 16; x++) set(s * x, y, z, PALE);
      }
      for (int x = -32; x <= 32; x++) for (int y = 0; y < 68; y++) {
         Mat r = rose(x, y - 41, 16);
         double t = 17 + 5 * Math.sqrt(Math.max(0, 1 - Math.pow(Math.floorMod(x + 3, 6) - 3, 2) / 9.0));
         boolean lancet = Math.abs(x) < 16 && Math.floorMod(x + 3, 6) != 0 && y > 4 && y < t;
         set(x, y, far, r != null ? r : lancet ? (y / 2 + x) % 4 == 0 ? GLASSB : GLASS : Math.hypot(x, y - 41) < 18 ? BLACK : DEEP);
      }
      instance(0x7a50e8, 800, 0, 40, far + 6);
      // the stair
      for (int i = 0; i < 14; i++) for (int x = -12 - (13 - i) / 3; x <= 12 + (13 - i) / 3; x++) for (int z = far + 1; z <= -30 - i; z++) if (z > -32 - i || z == far + 1 || Math.abs(x) >= 11) set(x, i, z, Math.abs(x) <= 3 ? RED : Math.abs(x) == 4 ? GOLD : i % 2 == 0 ? BLACK : DTILE);
      for (int x = -12; x <= 12; x++) for (int z = far + 1; z <= -43; z++) set(x, 13, z, Math.abs(x) <= 3 ? RED : Math.abs(x) == 4 ? GOLD : BLACK);
      bone("throne", "root", null); at(0, 14, -52, 0, 1.9);
      if (king) bedThrone(false);
      instance(0xffc890, 60, 0, 21, -45);
      bone("throne", "", null); blocksAt(0, 14, -60, 0);
      for (int i = -8; i <= 8; i++) { double a = Math.PI / 2 - i * .19, r = 34 - Math.abs(i) * 1.1 - (i & 1) * 8; shard(v(i * 1, 0, 0), v(Math.cos(a) * r, Math.sin(a) * r, 2 + Math.abs(i) * .7), 3.4 - Math.abs(i) * .12, (i & 1) == 0 ? AMETHYST : PALECRY); }
      instance(0x9a60ff, 200, 0, 34, -48); instance(0xffd0a0, 260, -8, 16, -18); instance(0xffd0a0, 260, 8, 16, -18);
      bone("knights", "root", null); statue(-12.4, 0, -29, 14, 5.6, true); statue(12.4, 0, -29, -14, 5.6, true);
      // beds: two rows in the nave, one in each aisle, and those hung from the vault
      for (int j = 0; j < 9; j++) for (int s = -1; s <= 1; s += 2) {
         double z = 40 - j * 7.0;
         bone("beds" + j / 3, "root", null);
         if (z > -24) { bed(s * 11.5, 0, z, -s * 90, (j + s) % 3 == 0); if (hash(j, s, 6) > .62) burst(s * 11.5, .6, z, -s * .2, 1, 0, 3.4, 9, j * 5 + s); }
         bed(s * 28, 0, z - 2, -s * 90, j % 2 == 0);
         bed(s * 28, 0, z - 34, -s * 90, j % 3 == 0);
      }
      for (int i = 0; i < 22; i++) {
         bone("hung" + i, "root", null);
         double x = -13 + 26 * hash(i, 1, 21), z = 36 - 62 * (i + hash(i, 2, 21)) / 22, y = 13 + 22 * hash(i, 3, 21), top = vault(x), turn = 360 * hash(i, 4, 21);
         bed(x, y, z, turn, i % 3 == 0);
         double c = Math.cos(Math.toRadians(turn)), s = Math.sin(Math.toRadians(turn));
         blocksAt(0, 0, 0, 0);
         for (int q = 0; q < 4; q++) { double px = (q < 2 ? -.5 : .5), pz = (q % 2 == 0 ? -1 : 1), wx = x + px * c + pz * s, wz = z - px * s + pz * c; limb(v(wx, y + .6, wz), v(x, y + 5, z), .09, IRON); }
         limb(v(x, y + 5, z), v(x, top, z), .2, IRON);
         if (i % 3 == 1) { part(x - .35, y - 2.2, z - .35, x + .35, y - 1, z + .35, VIAL); limb(v(x, y - 1, z), v(x, y + .5, z), .1, TUBE); instance(0xa050ff, 9, x, y - 2.8, z); }
      }
      bone("feeds", "root", null);
      // tubes from the galleries to the bed
      blocksAt(0, 0, 0, 0);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 5; i++) tube(v(s * 19, 30, -14 - i * 8), v(s * (3 + i * .5), 21 - i, -52), 9 - i * 1.5, .7, TUBE);
      // the crystal coming through
      bone("crystal", "root", null);
      burst(20, 14, -6, -1, .6, .2, 17, 14, 31); burst(-20, 36, -34, 1, -.3, .4, 15, 12, 32); burst(19, 40, 8, -1, -.5, 0, 14, 12, 33); burst(-20, 2, 2, 1, .9, .1, 11, 11, 34); burst(13, -1, -26, -.1, 1, .5, 9, 9, 35); burst(-13, -1, -23, .2, 1, .4, 7, 9, 36);
      bone("candles", "root", null);
      for (int z = 35; z > -30; z -= 14) for (int s = -1; s <= 1; s += 2) {
         double x = s * 15;
         part(x - .12, 0, z - .12, x + .12, 5, z + .12, BRASS); part(x - 1, 4.9, z - .12, x + 1, 5.1, z + .12, BRASS);
         for (int q = -2; q <= 2; q++) { part(x + q * .45 - .08, 5.1, z - .08, x + q * .45 + .08, 5.6, z + .08, BONE); part(x + q * .45 - .06, 5.65, z - .06, x + q * .45 + .06, 5.85, z + .06, CANDLE); }
         instance(0xff9a48, 34, x - s * .6, 6.6, z);
      }
      instance(0x8890d8, 700, 0, 38, 20); instance(0x8890d8, 500, 0, 36, -16);
   }

   void hangingTower(int cx, int top, int cz, int r, int len, int spire) {
      for (int x = -r - 1; x <= r + 1; x++) for (int z = -r - 1; z <= r + 1; z++) {
         double d = Math.hypot(x, z);
         if (d <= r + .3 && d > r - 1.4) for (int y = 0; y < len; y++) {
            boolean lit = d > r - .5 && y % 9 > 4 && y % 9 < 8 && Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(z, x)) / 45 * 2), 2) == 0 && hash(cx + y / 9, x, z + cz) > .35;
            set(cx + x, top - y, cz + z, lit ? WINDOW : y % 9 == 0 ? BLACK : DEEP);
         }
         for (int y = 0; y < spire; y++) { double q = (r + 1.4) * (1 - y / (double) spire); if (d <= q && d > q - 1.8) set(cx + x, top - len - y, cz + z, y == 0 ? AMETHYST : BLACK); }
      }
   }

   void unmoored() {
      for (int x = -46; x <= 46; x++) for (int z = -44; z <= 46; z++) {
         double d = Math.hypot(x, z), a = Math.atan2(z, x), edge = 34 + 3.4 * Math.sin(a * 3 + 1) + 2.4 * Math.sin(a * 7) + 2.4 * hash(Math.floorDiv(x, 3), Math.floorDiv(z, 3), 3);
         if (d > edge) continue;
         int deep = 2 + (int) ((edge - d) * .95 + hash(x, z, 1) * 4 + 5 * hash(Math.floorDiv(x, 4), Math.floorDiv(z, 4), 6));
         int ax = Math.abs(x);
         for (int y = -1; y >= -1 - deep; y--) if (y > -4 || y < 2 - deep || d > edge - 2.5) set(x, y, z, y == -1 ? Math.abs(d - 24) < .7 || Math.abs(d - 10) < .6 ? GOLD : ax <= 3 ? RED : (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? DTILE : BLACK : y > -4 ? DEEP : ROCKM);
      }
      // bays of the hall still standing on the rim
      for (int k = 0; k < 10; k++) {
         double a = Math.PI * (1.5 + (k < 5 ? .2 + k * .14 : -.2 - (k - 5) * .14)), r = 31;
         int h = 34 - 5 * (k % 5) + (int) (6 * hash(k, 2, 2));
         double c = Math.cos(a), s = Math.sin(a);
         for (int l = -7; l <= 7; l++) for (int dd = 0; dd < 3; dd++) for (int y = 0; y < h; y++) {
            boolean pier = Math.abs(l) >= 5;
            double half = y < 14 ? 5 : 5 * (1 - Math.pow((y - 14) / 9.0, 1.7));
            if (!pier && (y < 23 && Math.abs(l) < half || dd == 0) || y > h - 7 && hash(l + 20 * k, y / 2, 5) > .55) continue;
            boolean win = !pier && y > 24 && y < 32 && Math.abs(l) < 4;
            int x = (int) Math.round(c * (r + dd) - s * l), z = (int) Math.round(s * (r + dd) + c * l);
            set(x, y, z, win ? (l + y) % 4 == 0 ? GLASSB : GLASS : y < 2 || y == 23 ? BLACK : pier && Math.abs(l) == 5 ? PALE : TUFF);
            if (half < 5 && !pier) continue;
         }
      }
      // the great window, whole, adrift behind him
      for (int x = -30; x <= 30; x++) for (int y = -30; y <= 30; y++) {
         double d = Math.hypot(x, y);
         if (d > 28 + 3 * hash(Math.floorDiv(x, 3), Math.floorDiv(y, 3), 8) || Math.abs(x - y * .35 - 5) < .8 + hash(y / 2, 1, 1)) continue;
         Mat m = rose(x, y, 25);
         for (int q = 0; q < 2; q++) { int dx = x - y * .35 > 5 ? 3 : 0; if (m == null || q == 0) set(x + dx, y + 36 - dx, -62 - q + dx, m != null ? m : d > 27 ? TUFF : BLACK); }
      }
      // the light he came out of
      bone("moon", "root", null); blocksAt(0, 30, -190, 0);
      for (int i = 0; i < 220; i++) { double y = 1 - 2 * (i + .5) / 220, q = Math.sqrt(1 - y * y), a = i * 2.39996; shard(v(0, 0, 0), v(q * Math.cos(a) * 62, y * 62, q * Math.sin(a) * 62), 22, MOON); }
      bone("belt", "root", null);
      for (int i = 0; i < 70; i++) { double a = Math.PI * 2 * i / 70, r = 78 + 14 * hash(i, 1, 31), s = 1.5 + 4 * hash(i, 2, 31); double[] ax = norm(v(1, hash(i, 3, 31) - .5, hash(i, 4, 31) - .5)), az = norm(cross(ax, v(0, 1, 0))); raw(w(v(Math.cos(a) * r, Math.sin(a) * r * .34 + Math.cos(a) * 18, Math.sin(a) * 30)), ax, cross(az, ax), az, s, s * .7, s, i % 3 == 0 ? DEEP : ROCKM); }
      // the Citadel overhead, upside down
      int T = 128;
      for (int x = -58; x <= 58; x++) for (int z = -92; z <= 4; z++) {
         double d = Math.hypot(x / 1.15, z + 44), e = 48 + 5 * hash(Math.floorDiv(x, 5), Math.floorDiv(z, 5), 12);
         if (d < e) for (int y = 0; y < 3 + (e - d) * .5; y++) if (y < 2 || y > (e - d) * .5) set(x, T + y, z, y == 0 ? DTILE : ROCKM);
      }
      hangingTower(0, T, -46, 11, 34, 34); hangingTower(-17, T, -40, 6, 26, 22); hangingTower(17, T, -40, 6, 28, 22); hangingTower(-12, T, -62, 6, 30, 24); hangingTower(13, T, -62, 5, 24, 20); hangingTower(-32, T, -50, 5, 20, 18); hangingTower(33, T, -52, 6, 17, 20);
      hangingTower(-27, T, -24, 5, 16, 16); hangingTower(27, T, -22, 5, 14, 16); hangingTower(-44, T, -38, 4, 11, 13); hangingTower(45, T, -36, 4, 12, 13); hangingTower(-6, T, -20, 4, 13, 14); hangingTower(9, T, -16, 3, 10, 12);
      for (int s = -1; s <= 1; s += 2) for (int x = 6; x < 32; x++) for (int z = -52; z < -32; z++) for (int y = 0; y < 12; y++) if (x == 31 || z == -52 || z == -33 || y == 11) set(s * x, T - y, z, y % 6 > 1 && y % 6 < 5 && x % 4 == 1 && z == -33 && hash(x * s, y / 6, 3) > .3 ? WINDOW : y == 11 ? BLACK : DEEP);
      for (int i = 0; i < 9; i++) instance(0xff9a48, 60, -36 + i * 9, T - 16 - 14 * hash(i, 1, 41), -26 + 6 * hash(i, 2, 41));
      // chains, tubes and pieces between them
      bone("ties", "root", null);
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.08 + .84 * i / 8); tube(v(Math.cos(a) * 30, 2, Math.sin(a) * 30), v(Math.cos(a) * 22, T - 8, -42 + Math.sin(a) * 18), (i % 2 == 0 ? 9 : -9), 1, i % 3 == 0 ? IRON : TUBE); }
      for (int i = 0; i < 110; i++) {
         bone("drift" + i % 6, "root", null);
         double a = hash(i, 5, 52) * 6.283, r = 42 + 46 * hash(i, 6, 52), s = .6 + 3.2 * Math.pow(hash(i, 7, 52), 2);
         double[] ax = norm(v(1, .9 * hash(i, 1, 59) - .45, 1.2 * hash(i, 2, 59) - .6)), az = norm(cross(ax, v(0, 1, 0)));
         raw(v(Math.cos(a) * r, -40 + 130 * hash(i, 8, 52), Math.sin(a) * r - 12), ax, cross(az, ax), az, s, s * (.4 + .9 * hash(i, 9, 52)), s, i % 4 == 0 ? BLACK : i % 4 == 1 ? DEEP : i % 4 == 2 ? TUFF : ROCKM);
      }
      bone("drift0", "", null);
      for (int i = 0; i < 12; i++) bed(-34 + 68 * hash(i, 1, 61), 12 + 46 * hash(i, 2, 61), -46 + 22 * hash(i, 3, 61), 360 * hash(i, 4, 61), i % 2 == 0);
      bone("growth", "root", null);
      burst(-27, -1, -14, .1, 1, .2, 13, 13, 71); burst(28, -1, -10, -.1, 1, .2, 11, 12, 72); burst(-30, -1, 12, 0, 1, 0, 6, 10, 73); burst(31, -1, 14, 0, 1, 0, 7, 10, 74); burst(-14, -1, -29, 0, 1, .1, 9, 11, 75); burst(16, -1, -28, 0, 1, .1, 10, 11, 76);
      burst(0, -26, 0, 0, -1, 0, 34, 24, 77); burst(-16, -16, 8, -.3, -1, .1, 20, 14, 78); burst(17, -16, 4, .3, -1, .1, 20, 14, 79);
      instance(0x9a60ff, 9000, 0, 34, -95); instance(0xa890e8, 5200, -40, 76, 30); instance(0xa890e8, 4200, 46, 74, 24); instance(0x8a3cff, 2600, 0, -40, 20); instance(0xb8a8f0, 2200, -30, 48, 42);
   }

}
