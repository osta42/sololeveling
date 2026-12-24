import com.hollowcrown.Camps;
import com.hollowcrown.Region;
import com.hollowcrown.Terrain;
import com.hollowcrown.Valley;

/**
 * Checks the dark forest range without the game: no step where the valley's ground meets the range's, water that holds,
 * trails gentle enough to walk, camps on fair ground. After `gradle :hollowcrown:compileJava`:
 *   java -cp hollowcrown/build/classes/java/main hollowcrown/tools/RangeCheck.java
 */
public class RangeCheck {
   public static void main(String[] args) {
      int pairs = 0, worst = 0, over = 0;
      String at = "";
      for (int x = -960; x <= 960; x++) {
         for (int z = -960; z <= 960; z++) {
            for (int i = 0; i < 2; i++) {
               int nx = x + (i == 0 ? 1 : 0), nz = z + i;
               if (Valley.locked(x, z) != Valley.locked(nx, nz)) {
                  int d = Math.abs(Terrain.height(x, z) - Terrain.height(nx, nz));
                  pairs++;
                  over += d > 1 && Terrain.shore(x, z) > 9 ? 1 : 0; // the dry stream beds have steep banks of their own
                  if (Terrain.shore(x, z) > 9 && d > worst) {
                     worst = d;
                     at = x + " " + z;
                  }
               }
            }
         }
      }
      System.out.printf("join: %d pairs, %d over one block, worst %d at %s%n", pairs, over, worst, at);

      int wet = 0, leaks = 0, inValley = 0;
      for (int x = 100; x < 450; x++) {
         for (int z = 800; z < 1200; z++) {
            int w = Terrain.water(x, z);
            if (w == Terrain.NO_WATER) {
               continue;
            }
            wet++;
            inValley += Valley.locked(x, z) ? 0 : 1;
            for (int i = 0; i < 4; i++) {
               int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), nz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
               int n = Terrain.water(nx, nz);
               if (n == Terrain.NO_WATER && Terrain.height(nx, nz) < w) {
                  leaks++;
                  if (leaks < 8) {
                     System.out.println("  leak at " + x + " " + z + " water " + w + " beside " + Terrain.height(nx, nz));
                  }
               }
            }
         }
      }
      System.out.printf("falls: %d pools, %d wet columns, %d leaks, %d outside the range%n", Terrain.pools().length, wet, leaks, inValley);
      for (double[] p : Terrain.pools()) {
         System.out.printf("  %.0f along, y %.0f, radius %.0f%n", p[0], p[1], p[2]);
      }

      for (int route = 0; route < 4; route++) {
         int steep = 0, last = -1, max = 0, top = 0, topAt = 0;
         double px = 0, pz = 0;
         for (double r = 900; r < 1600; r += 0.02) {
            double a = Terrain.routeAngle(route, r), x = Math.cos(a) * r, z = Math.sin(a) * r;
            int h = Terrain.height((int) Math.round(x), (int) Math.round(z));
            if (last >= 0) {
               int d = Math.abs(h - last);
               max = Math.max(max, d);
               steep += d > 1 ? 1 : 0;
            }
            if (h > top) {
               top = h;
               topAt = (int) r;
            }
            last = h;
         }
         System.out.printf("route %d: highest y %d at r %d, biggest step %d, steps over one block %d%n", route, top, topAt, max, steep);
      }

      for (var c : Camps.ALL) {
         double r = Math.hypot(c.x(), c.z());
         if (r < 850 || r > 1700) {
            continue;
         }
         int lo = 999, hi = 0;
         for (int k = 0; k < 24; k++) {
            int h = Terrain.height((int) Math.round(c.x() + 26 * Math.cos(k * Math.PI / 12)), (int) Math.round(c.z() + 26 * Math.sin(k * Math.PI / 12)));
            lo = Math.min(lo, h);
            hi = Math.max(hi, h);
         }
         System.out.printf("camp %s: %d %d y %d, ground 26 out %d to %d%n", c.name(), c.x(), c.z(), Terrain.height(c.x(), c.z()), lo, hi);
      }
      int peak = 0, forest = 0, crag = 0, n = 0;
      for (int x = -1500; x <= 1500; x += 4) {
         for (int z = -1500; z <= 1500; z += 4) {
            if (Terrain.mountain(x, z) > 6) {
               int h = Terrain.height(x, z);
               peak = Math.max(peak, h);
               n++;
               crag += h > 200 ? 1 : 0;
            }
         }
      }
      System.out.printf("highest y %d; %.1f%% of the range above y 200%n", peak, 100.0 * crag / n);
   }
}
