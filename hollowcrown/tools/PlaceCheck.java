package com.hollowcrown;

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Checks places of the Greywaste without the game: every chest and guard can be walked to from outside, chests open, no
 * loose block hangs over air, nothing floats. Run after render-valley.sh has compiled the mod:
 *   java -cp "hollowcrown/build/render-valley/classes;$(cat hollowcrown/build/blocks-cp.txt)" com.hollowcrown.PlaceCheck <place> ...
 */
public final class PlaceCheck {
   private static WastePiece p;
   private static int r;

   public static void main(String[] names) {
      PrintStream out = System.out;
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(Block.BLOCK_STATE_REGISTRY::add));
      }
      // "own": every place with a file of its own (docs/overhaul/wasteland/HOW-TO-ADD.md)
      if (names.length == 1 && names[0].equals("own")) {
         names = Places.ALL.stream().map(s -> s.name).toArray(String[]::new);
      }
      for (String name : names) {
         p = WastePiece.of(Places.site(name));
         r = p.site.reach();
         check(name, out);
      }
      out.flush();
      System.exit(0);
   }

   private static BlockState at(int x, int y, int z) {
      BlockState s = Math.abs(x) > r || Math.abs(z) > r ? null : p.get(x, y, z);
      return s != null ? s : y <= p.ground(x, z) ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
   }

   /** The top of what one stands on or bumps into in a block: 0 nothing, up to 1.5 for fences. */
   private static double high(int x, int y, int z) {
      if (at(x, y, z).getBlock() instanceof net.minecraft.world.level.block.DoorBlock d && d.type().canOpenByHand()) {
         return 0; // a hunter opens it
      }
      if (Places.of(p.site.name()) != null && Places.of(p.site.name()).gate(x, y, z)) {
         return 0; // something in the place opens it
      }
      var shape = at(x, y, z).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
      return shape.isEmpty() ? 0 : shape.max(net.minecraft.core.Direction.Axis.Y);
   }

   private static boolean stand(int x, int y, int z) {
      return (high(x, y - 1, z) >= 0.5 && high(x, y - 1, z) <= 1 || at(x, y, z).is(Blocks.LADDER) || high(x, y, z) > 0 && high(x, y, z) <= 0.5) && open(x, y, z);
   }

   private static boolean open(int x, int y, int z) {
      return (high(x, y, z) <= 0.5 || at(x, y, z).is(Blocks.LADDER)) && (high(x, y + 1, z) == 0 || at(x, y + 1, z).is(Blocks.LADDER));
   }

   private static void check(String name, PrintStream out) {
      int n = 2 * r + 3, low = p.y0 - 40, tall = 90, chests = 0;
      boolean[] seen = new boolean[n * n * tall];
      ArrayDeque<int[]> q = new ArrayDeque<>();
      for (int a = -r - 1; a <= r + 1; a++) {
         for (int[] e : new int[][] {{a, -r - 1}, {a, r + 1}, {-r - 1, a}, {r + 1, a}}) {
            q.add(new int[] {e[0], p.ground(e[0], e[1]) + 1, e[1]});
         }
      }
      while (!q.isEmpty()) {
         int[] c = q.poll();
         int x = c[0], y = c[1], z = c[2];
         if (Math.abs(x) > r + 1 || Math.abs(z) > r + 1 || y < low || y >= low + tall || !stand(x, y, z)) {
            continue;
         }
         int i = ((y - low) * n + z + r + 1) * n + x + r + 1;
         if (seen[i]) {
            continue;
         }
         seen[i] = true;
         if (at(x, y, z).is(Blocks.LADDER) || at(x, y - 1, z).is(Blocks.LADDER)) {
            q.add(new int[] {x, y + 1, z});
            q.add(new int[] {x, y - 1, z});
         }
         for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int a = x + d[0], b = z + d[1];
            if (high(x, y + 2, z) == 0) {
               q.add(new int[] {a, y + 1, b});
            }
            for (int down = 0; down <= 3 && open(a, y - down, b); down++) {
               if (stand(a, y - down, b)) {
                  q.add(new int[] {a, y - down, b});
                  break;
               }
            }
         }
      }
      StringBuilder bad = new StringBuilder();
      int hang = 0, blocks = 0;
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            for (int y = low; y < low + tall; y++) {
               BlockState s = p.get(x, y, z);
               if (s == null || s.isAir()) {
                  continue;
               }
               blocks++;
               if (s.getBlock() instanceof FallingBlock && FallingBlock.isFree(at(x, y - 1, z)) || s.is(Blocks.SNOW) && high(x, y - 1, z) < 1
                     || (s.is(Blocks.RAIL)) && high(x, y - 1, z) < 1) {
                  if (hang++ < 6) {
                     bad.append("  hangs loose: ").append(x).append(' ').append(y - p.y0).append(' ').append(z).append(' ').append(s.getBlock()).append('\n');
                  }
               }
               if (s.is(Blocks.LECTERN)) { // where a piece of the story can lie
                  boolean near = false;
                  for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                     near |= seen(seen, x + d[0], y, z + d[1], n, low);
                  }
                  out.println("  lectern " + (p.site.x() + x) + " " + y + " " + (p.site.z() + z) + (near && at(x, y + 1, z).isAir() ? "  reached on foot" : "  OUT OF REACH"));
               }
               if (s.is(Blocks.CHEST)) {

                  chests++;
                  boolean near = false;
                  for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                     for (int up = -1; up <= 1; up++) {
                        near |= seen(seen, x + d[0], y + up, z + d[1], n, low);
                     }
                  }
                  if (!near || !at(x, y + 1, z).isAir()) {
                     bad.append("  chest shut or out of reach: ").append(x).append(' ').append(y - p.y0).append(' ').append(z).append('\n');
                  }
               }
            }
         }
      }
      for (int[] g : p.guards) {
         int x = g[0] - p.site.x(), z = g[2] - p.site.z();
         boolean ok = seen(seen, x, g[1], z, n, low);
         out.println("  guard " + g[0] + " " + g[1] + " " + g[2] + "  (" + x + ", " + (g[1] - p.y0) + ", " + z + ")" + (ok ? "" : "  NOT STANDING FREE"));
      }
      out.println(name + ": " + blocks + " blocks, y0 " + p.y0 + ", " + chests + " chests, " + hang + " loose");
      if (Places.of(name) != null) {
         int outside = 0;
         for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
               for (int y = low; y < low + tall && Math.hypot(x, z) > r + 0.5; y++) {
                  outside += p.get(x, y, z) == null ? 0 : 1;
               }
            }
         }
         if (Places.of(name).area == Places.Area.VALLEY) {
            int locked = 0;
            for (int x = -r; x <= r; x++) {
               for (int z = -r; z <= r; z++) {
                  boolean built = false;
                  for (int y = low; y < low + tall && !built; y++) {
                     built = p.get(x, y, z) != null;
                  }
                  locked += built && Valley.locked(p.site.x() + x, p.site.z() + z) ? 1 : 0;
               }
            }
            if (locked > 0) {
               bad.append("  builds on ").append(locked).append(" locked columns\n");
            }
         }
         if (blocks > 120000) {
            bad.append("  more than 120,000 blocks\n");
         }
         if (outside > 0) {
            bad.append("  outside the circle of its reach: ").append(outside).append(" blocks\n");
         }
      }
      out.print(bad);
      floating(out, low, tall);
   }

   private static boolean seen(boolean[] seen, int x, int y, int z, int n, int low) {
      return Math.abs(x) <= r + 1 && Math.abs(z) <= r + 1 && seen[((y - low) * n + z + r + 1) * n + x + r + 1];
   }

   /** Groups of blocks that touch neither the land nor anything that does. */
   private static void floating(PrintStream out, int low, int tall) {
      int n = 2 * r + 1;
      byte[] mark = new byte[n * n * tall];
      for (int start = 0; start < mark.length; start++) {
         int y0 = start / (n * n), z0 = start / n % n, x0 = start % n;
         if (mark[start] != 0 || at(x0 - r, y0 + low, z0 - r).isAir()) {
            continue;
         }
         ArrayDeque<int[]> q = new ArrayDeque<>();
         q.add(new int[] {x0, y0, z0});
         mark[start] = 1;
         int size = 0;
         while (!q.isEmpty()) {
            int[] c = q.poll();
            size++;
            for (int k = 0; k < 27; k++) {
               int x = c[0] + k % 3 - 1, y = c[1] + k / 3 % 3 - 1, z = c[2] + k / 9 - 1;
               if (x >= 0 && z >= 0 && y >= 0 && x < n && z < n && y < tall && mark[(y * n + z) * n + x] == 0 && !at(x - r, y + low, z - r).isAir()) {
                  mark[(y * n + z) * n + x] = 1;
                  q.add(new int[] {x, y, z});
               }
            }
         }
         if (y0 > 0) {
            out.println("  afloat: " + size + " blocks from " + (x0 - r) + " " + (y0 + low - p.y0) + " " + (z0 - r));
         }
      }
   }
}
