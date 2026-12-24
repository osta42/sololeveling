package com.hollowcrown;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Checks the petrified giants without the game: nothing floats, the fallen trunk can be walked from end to end, both chests
 * can be reached from outside, no road is built over. Compile it with the drawing tools' class path (render-valley.sh).
 */
public final class GiantsCheck {
   static WastePiece p;
   static final int R = 51;

   static boolean solid(int x, int y, int z) {
      BlockState s = p.get(x, y, z);
      return s == null ? y <= p.ground(x, z) : !s.isAir() && !(s.getBlock() instanceof SnowLayerBlock);
   }

   static boolean stand(int x, int y, int z) {
      return Math.abs(x) <= R && Math.abs(z) <= R && solid(x, y - 1, z) && !solid(x, y, z) && !solid(x, y + 1, z);
   }

   /** Every place a walker can get to, one block up or three down at a time. */
   static Set<List<Integer>> walk(int x, int z, boolean trunk) {
      int y = p.ground(x, z) + 1;
      Set<List<Integer>> seen = new HashSet<>();
      ArrayDeque<List<Integer>> todo = new ArrayDeque<>(List.of(List.of(x, y, z)));
      while (!todo.isEmpty()) {
         List<Integer> a = todo.poll();
         if (!stand(a.get(0), a.get(1), a.get(2)) || !seen.add(a)) {
            continue;
         }
         for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int nx = a.get(0) + d[0], nz = a.get(2) + d[1];
            if (trunk && nx > -24 && nx < 24 && Math.abs(nz - 30 - 5 * Math.sin((nx + 24) / 50.0 * 2.6)) > 3) {
               continue; // through the trunk, not round it
            }
            for (int up = 1; up >= -3; up--) {
               if (up <= 0 || !solid(a.get(0), a.get(1) + 2, a.get(2))) {
                  todo.add(List.of(nx, a.get(1) + up, nz));
               }
            }
         }
      }
      return seen;
   }

   public static void main(String[] a) {
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      Waste.Site site = Waste.site("petrified-giants");
      long t = System.nanoTime();
      p = WastePiece.of(site);
      System.out.println("built in " + (System.nanoTime() - t) / 1000000 + " ms");
      Set<List<Integer>> blocks = new HashSet<>(), done = new HashSet<>();
      Map<String, Integer> kinds = new TreeMap<>();
      List<List<Integer>> chests = new ArrayList<>();
      int top = 0, low = 999, high = 0, road = 0;
      double trail = 999;
      for (int x = -52; x <= 52; x++) {
         for (int z = -52; z <= 52; z++) {
            low = Math.min(low, p.ground(x, z));
            high = Math.max(high, p.ground(x, z));
            double d = Terrain.trail(site.x() + x, site.z() + z);
            trail = Math.min(trail, d);
            for (int y = 40; y < 200; y++) {
               BlockState s = p.get(x, y, z);
               if (s != null) {
                  kinds.merge(BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(), 1, Integer::sum);
                  if (!s.isAir()) {
                     blocks.add(List.of(x, y, z));
                     top = Math.max(top, y);
                     road += d < 4 && y > p.ground(x, z) ? 1 : 0;
                     if (s.is(Blocks.CHEST)) {
                        chests.add(List.of(x, y, z));
                     }
                  }
               }
            }
         }
      }
      System.out.println("ground " + low + " to " + high + ", top " + top + ", nearest road " + trail + ", blocks on a road " + road + "\n" + kinds);
      int floating = 0;
      for (List<Integer> from : blocks) {
         if (done.contains(from)) {
            continue;
         }
         ArrayDeque<List<Integer>> todo = new ArrayDeque<>(List.of(from));
         done.add(from);
         int size = 0;
         boolean rests = false;
         while (!todo.isEmpty()) {
            List<Integer> b = todo.poll();
            size++;
            int x = b.get(0), y = b.get(1), z = b.get(2);
            rests |= y <= p.ground(x, z) + 1;
            for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
               List<Integer> n = List.of(x + d[0], y + d[1], z + d[2]);
               if (blocks.contains(n) && done.add(n)) {
                  todo.add(n);
               }
            }
         }
         if (!rests) {
            floating += size;
            System.out.println("floats: " + size + " at " + from + " " + p.get(from.get(0), from.get(1), from.get(2)));
         }
      }
      System.out.println("floating blocks: " + floating);
      Set<List<Integer>> trunk = walk(-38, 30, true), out = walk(-45, 45, false);
      System.out.println("trunk walked through: " + trunk.stream().anyMatch(b -> b.get(0) >= 30));
      for (List<Integer> c : chests) {
         boolean reach = out.stream().anyMatch(b -> Math.abs(b.get(0) - c.get(0)) + Math.abs(b.get(2) - c.get(2)) <= 2 && Math.abs(b.get(1) - c.get(1)) <= 1);
         System.out.println("chest " + c + " reached " + reach + ", opens " + !solid(c.get(0), c.get(1) + 1, c.get(2)) + ", rests " + solid(c.get(0), c.get(1) - 1, c.get(2)));
      }
      System.exit(0);
   }
}
