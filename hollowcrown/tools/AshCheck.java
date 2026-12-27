package com.hollowcrown;

import java.util.stream.IntStream;

/**
 * Checks the Greywaste's relief without the game: slopes along and beside the four roads, steps at the fog wall, at the
 * forest's foot and where lands meet, the places that ask for a certain ground, and the time per chunk.
 *   java -cp <classes> hollowcrown/tools/AshCheck.java          (in the mod's package: it asks things only the mod may)
 * Ends with FAIL and exit code 1 if a rule is broken.
 */
public class AshCheck {
   static boolean failed;

   public static void main(String[] a) {
      roads();
      slopes();
      edges();
      places();
      speed();
      System.out.println(failed ? "FAIL" : "ALL GOOD");
      System.exit(failed ? 1 : 0);
   }

   static void rule(boolean ok, String what) {
      failed |= !ok;
      System.out.println((ok ? "ok    " : "FAIL  ") + what);
   }

   /** How steep the land itself is: the rise over two blocks, both ways. */
   static double grade(int x, int z) {
      return Math.hypot(Terrain.exact(x + 1, z) - Terrain.exact(x - 1, z), Terrain.exact(x, z + 1) - Terrain.exact(x, z - 1)) / 2;
   }

   /** Along each road's middle line, 6 blocks at a time, and across the 12 blocks round it, from the forest's foot to the fog. */
   static void roads() {
      int[] bridge = Waste.beside(Terrain.VERDANT_TRAIL, 1940, 0);
      String[] name = {"west", "north", "east", "south"};
      for (int route = 0; route < 4; route++) {
         double worst = 0, side = 0;
         int wx = 0, wz = 0, sx = 0, sz = 0;
         for (double r = 1600; r < 2995; r++) {
            int[] p = Waste.beside(route, r, 0), q = Waste.beside(route, r + 6, 0);
            if (Math.hypot(p[0] - bridge[0], p[1] - bridge[1]) < 34) {
               continue;
            }
            double g = Math.abs(Terrain.exact(q[0], q[1]) - Terrain.exact(p[0], p[1])) / Math.hypot(q[0] - p[0], q[1] - p[1]);
            if (g > worst) {
               worst = g;
               wx = p[0];
               wz = p[1];
            }
            for (int off = -6; off <= 6; off += 3) {
               int[] o = Waste.beside(route, r, off);
               if (grade(o[0], o[1]) > side) {
                  side = grade(o[0], o[1]);
                  sx = o[0];
                  sz = o[1];
               }
            }
         }
         rule(worst <= 1 / 3.0 && side <= 1 / 3.0, String.format("%s road: steepest along %.2f at %d %d, steepest ground within 6 blocks %.2f at %d %d (limit 0.33)", name[route], worst, wx, wz, side, sx, sz));
      }
   }

   /** Every third column of the Greywaste: how steep each land gets. Over 1 a hunter must jump two blocks. */
   static void slopes() {
      String[] name = {"dunes", "ridges", "channels", "craters", "flats", "buried"};
      double[][] most = new double[6][];
      long[][] count = new long[6][];
      IntStream.range(0, 6).forEach(k -> {
         most[k] = new double[] {0, 0, 0, 1e9, -1e9};
         count[k] = new long[4];
      });
      IntStream.rangeClosed(-1000, 1000).parallel().forEach(i -> {
         for (int j = -1000; j <= 1000; j++) {
            int x = 3 * i, z = 3 * j;
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (r < 1840 || r > 2995) {
               continue;
            }
            double g = grade(x, z), y = Waste.raise(x, z, r);
            int k = Waste.land(x, z);
            boolean step = Math.abs(Terrain.height(x + 1, z) - Terrain.height(x, z)) > 1 || Math.abs(Terrain.height(x, z + 1) - Terrain.height(x, z)) > 1;
            synchronized (most) {
               if (g > most[k][0]) {
                  most[k][0] = g;
                  most[k][1] = x;
                  most[k][2] = z;
               }
               most[k][3] = Math.min(most[k][3], y);
               most[k][4] = Math.max(most[k][4], y);
               count[k][0]++;
               count[k][1] += g > 0.5 ? 1 : 0;
               count[k][2] += g > 1 ? 1 : 0;
               count[k][3] += step ? 1 : 0;
            }
         }
      });
      long all = 0, high = 0;
      for (int k = 0; k < 6; k++) {
         System.out.printf("      %-9s relief %6.1f to %5.1f, steepest %.2f at %.0f %.0f, over 1 in 2: %.1f%%, over 1 in 1: %.2f%%, two-block steps: %.2f%%%n", name[k], most[k][3], most[k][4], most[k][0], most[k][1], most[k][2],
               100.0 * count[k][1] / count[k][0], 100.0 * count[k][2] / count[k][0], 100.0 * count[k][3] / count[k][0]);
         all += count[k][0];
         high += count[k][3];
      }
      rule(high < 0.005 * all, String.format("two-block steps on %.2f%% of the ground (limit 0.5%%)", 100.0 * high / all));
      rule(most[Waste.FLATS][0] < 1, "flats have no cliffs at their borders");
   }

   /** Nothing is added at either edge, and no two neighbours differ by a step, where lands meet least of all. */
   static void edges() {
      double foot = 0, fog = 0, near = 0, border = 0;
      int bx = 0, bz = 0;
      for (int i = 0; i < 20000; i++) {
         double a = i * Math.PI / 10000, c = Math.cos(a), s = Math.sin(a);
         foot = Math.max(foot, Math.abs(Waste.raise((int) (1560 * c), (int) (1560 * s), 1560)));
         fog = Math.max(fog, Math.abs(Waste.raise((int) (2941 * c), (int) (2941 * s), 2941)));
         for (int r = 2900; r <= 2999; r += 11) {
            near = Math.max(near, grade((int) (r * c), (int) (r * s)));
         }
      }
      rule(foot == 0 && fog == 0, String.format("relief at the forest's foot %.3f, at the fog wall %.3f", foot, fog));
      rule(near <= 0.5, String.format("steepest ground in the last 100 blocks before the fog %.2f (limit 0.5)", near));
      // a border's own share: how fast the lands' weights change, times the relief that differs
      for (int x = -2990; x <= 2990; x += 7) {
         for (int z = -2990; z <= 2990; z += 7) {
            double r = Math.hypot(x, z);
            if (r < 1840 || r > 2700) {
               continue;
            }
            double[] w = Waste.lands(x, z), e = Waste.lands(x + 1, z);
            double d = 0;
            for (int k = 0; k < 6; k++) {
               d = Math.max(d, Math.abs(w[k] - e[k]));
            }
            if (d > border) {
               border = d;
               bx = x;
               bz = z;
            }
         }
      }
      rule(border < 0.08, String.format("most a land's share changes from one block to the next %.3f at %d %d (limit 0.08)", border, bx, bz));
   }

   static void places() {
      int[] mid = Waste.beside(Terrain.VERDANT_TRAIL, 1940, 0);
      double floor = Terrain.exact(mid[0], mid[1]), lip = 0;
      int[] n = Waste.beside(Terrain.VERDANT_TRAIL, 1912, 0), s = Waste.beside(Terrain.VERDANT_TRAIL, 1968, 0);
      lip = (Terrain.exact(n[0], n[1]) + Terrain.exact(s[0], s[1])) / 2;
      int wide = 0;
      for (int r = 1910; r < 1970; r++) {
         int[] p = Waste.beside(Terrain.VERDANT_TRAIL, r, 0);
         wide += Terrain.exact(p[0], p[1]) < (floor + lip) / 2 ? 1 : 0;
      }
      rule(lip - floor > 8.5 && lip - floor < 11.5 && wide >= 23 && wide <= 30, String.format("channel-bridge: %.1f deep, %d wide halfway up", lip - floor, wide));
      Waste.Site hold = Waste.site("crater-hold");
      double rim = 0, middle = Terrain.exact(hold.x() + 10, hold.z());
      for (int i = 0; i < 64; i++) {
         rim += Terrain.exact((int) (hold.x() + 31 * Math.cos(i * Math.PI / 32)), (int) (hold.z() + 31 * Math.sin(i * Math.PI / 32))) / 64;
      }
      rule(rim - middle > 8.5 && rim - middle < 14, String.format("crater-hold: the rim stands %.1f above the bowl", rim - middle));
      Waste.Site crack = Waste.site("rock-crack");
      double low = 1e9, high = -1e9;
      for (int dx = -18; dx <= 18; dx++) {
         for (int dz = -18; dz <= 18; dz++) {
            low = Math.min(low, Terrain.exact(crack.x() + dx, crack.z() + dz));
            high = Math.max(high, Terrain.exact(crack.x() + dx, crack.z() + dz));
         }
      }
      rule(high - low > 7 && WasteLand.hard(crack.x(), crack.z()) > 0.2, String.format("rock-crack: bank %.1f high, rock %.2f", high - low, WasteLand.hard(crack.x(), crack.z())));
      for (Waste.Site t : Waste.SITES) {
         if (t.level() && Places.of(t.name()) == null) {
            double worst = 0;
            for (int i = 0; i < 40; i++) {
               worst = Math.max(worst, Math.abs(Terrain.exact((int) (t.x() + 0.6 * t.reach() * Math.cos(i)), (int) (t.z() + 0.6 * t.reach() * Math.sin(i))) - Terrain.exact(t.x(), t.z())));
            }
            rule(worst < 3.5, String.format("%s: ground within %.1f of its middle's height", t.name(), worst));
         }
      }
      double moved = Math.abs(Terrain.exact(280, 0) - Terrain.bare(280, 0));
      for (Camps.Camp c : Camps.ALL) {
         for (int i = 0; i < 24; i++) {
            int x = (int) (c.x() + (i % 3) * c.size().reach / 2.0 * Math.cos(i)), z = (int) (c.z() + (i % 3) * c.size().reach / 2.0 * Math.sin(i));
            moved = Math.max(moved, Math.abs(Terrain.exact(x, z) - Terrain.bare(x, z)));
         }
      }
      rule(moved == 0, "no place moves the ground under the castle's measuring point or a camp");
      // the places in files of their own: how much steeper the land gets where their ground goes over into it
      for (WasteSite own : Places.ALL) {
         double worst = 0, far = own.reach + own.blend() + 10;
         int wx = 0, wz = 0;
         for (int x = (int) (own.x - far); x <= own.x + far; x++) {
            for (int z = (int) (own.z - far); z <= own.z + far; z++) {
               double d = Math.hypot(x - own.x, z - own.z);
               if (d < own.reach - 1 || d > far) {
                  continue;
               }
               double here = Terrain.exact(x, z), bare = Terrain.bare(x, z);
               double more = Math.max(Math.abs(Terrain.exact(x + 1, z) - here) - Math.abs(Terrain.bare(x + 1, z) - bare), Math.abs(Terrain.exact(x, z + 1) - here) - Math.abs(Terrain.bare(x, z + 1) - bare));
               if (more > worst) {
                  worst = more;
                  wx = x;
                  wz = z;
               }
            }
         }
         rule(worst < 0.6, String.format("%s: joined to the land, at most %.2f of a block steeper than it was, at %d %d (limit 0.6)", own.name, worst, wx, wz));
      }
   }

   static long sum;

   /** Heights as Land asks for them: 20 by 20 a chunk, and once more for the thin ash. In each land; then the whole ground step. */
   static void speed() {
      for (int round = 0; round < 3; round++) {
         StringBuilder line = new StringBuilder(round < 2 ? "      warm-up, ms per chunk" : "      ms per chunk         ");
         for (int[] p : new int[][] {{-2350, -520}, {-2380, 900}, {-520, -2250}, {2000, -1250}, {-1250, 1900}, {-1650, 1080}}) {
            long t = System.nanoTime();
            for (int i = 0; i < 256; i++) {
               int x0 = p[0] + ((i & 15) - 8) * 16 + round * 3, z0 = p[1] + ((i >> 4) - 8) * 16;
               for (int x = -2; x < 18; x++) {
                  for (int z = -2; z < 18; z++) {
                     sum += Terrain.height(x0 + x, z0 + z);
                  }
               }
               for (int x = 0; x < 16; x++) {
                  for (int z = 0; z < 16; z++) {
                     sum += (long) Terrain.exact(x0 + x, z0 + z);
                  }
               }
            }
            line.append(String.format(" %s %.2f", Waste.land(p[0], p[1]), (System.nanoTime() - t) / 1e6 / 256));
         }
         System.out.println(line);
      }
   }
}
