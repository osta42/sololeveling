package com.hollowcrown;

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Walks the Westgate: through the arch both ways, up to both winches, down each way into the cellars, and out again from everywhere (check-all.sh westgate). */
public final class GateWalk {
   private static final int R = 46, N = 2 * R + 1, LOW = -14, TALL = 40;
   private static WastePiece p;
   private static int y0;
   /** Columns nobody may enter in this walk. */
   private static java.util.function.IntPredicate shut = i -> false;
   private static boolean bars;

   private static BlockState at(int x, int y, int z) {
      BlockState s = Math.hypot(x, z) > 42.5 ? null : p.get(x, y0 + y, z);
      if (bars && x == ValeSiteWestgate.LINE && z >= ValeSiteWestgate.NORTH && z <= ValeSiteWestgate.SOUTH && y >= ValeSiteWestgate.FOOT && y < ValeSiteWestgate.FOOT + ValeSiteWestgate.ROWS) {
         return Blocks.IRON_BARS.defaultBlockState();
      }
      return s != null ? s : y0 + y <= p.ground(x, z) ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
   }

   private static double top(int x, int y, int z) {
      var shape = at(x, y, z).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
      return shape.isEmpty() ? 0 : shape.max(net.minecraft.core.Direction.Axis.Y);
   }

   private static boolean ladder(int x, int y, int z) {
      return at(x, y, z).is(Blocks.LADDER);
   }

   /** The exact height of the feet in this block, or NaN. */
   private static double feet(int x, int y, int z) {
      if (Math.abs(x) > R || Math.abs(z) > R || y < LOW + 2 || y >= LOW + TALL - 3 || shut.test((z + R) * N + x + R)) {
         return Double.NaN;
      }
      double here = top(x, y, z), under = top(x, y - 1, z);
      if (ladder(x, y, z)) {
         return y;
      }
      if (here > 0.5 || top(x, y + 1, z) > 0) {
         return Double.NaN;
      }
      return here > 0 ? y + here : under > 0.5 && under <= 1 ? y - 1 + under : Double.NaN;
   }

   private static int id(int x, int y, int z) {
      return ((y - LOW) * N + z + R) * N + x + R;
   }

   /** Where one gets in one step from here: up a block with room over the head, down three. */
   private static List<int[]> steps(int x, int y, int z) {
      List<int[]> to = new java.util.ArrayList<>();
      double f = feet(x, y, z);
      if (ladder(x, y, z) || ladder(x, y - 1, z)) {
         for (int d = -1; d <= 1; d += 2) {
            if (!Double.isNaN(feet(x, y + d, z))) {
               to.add(new int[] {x, y + d, z});
            }
         }
      }
      for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         int a = x + d[0], b = z + d[1];
         for (int up = 1; up >= -3; up--) {
            double g = feet(a, y + up, b);
            if (up <= 0 && (top(a, y + up + 1, b) > 0 && !ladder(a, y + up + 1, b))) {
               break; // something is in the way down there
            }
            if (Double.isNaN(g)) {
               continue;
            }
            if (g - f <= 1.2 && (g - f <= 0.6 || top(x, y + 2, z) == 0)) {
               to.add(new int[] {a, y + up, b});
            }
            break;
         }
      }
      return to;
   }

   private static BitSet from(int[]... starts) {
      BitSet seen = new BitSet();
      ArrayDeque<int[]> q = new ArrayDeque<>();
      for (int[] s : starts) {
         if (!Double.isNaN(feet(s[0], s[1], s[2]))) {
            seen.set(id(s[0], s[1], s[2]));
            q.add(s);
         }
      }
      while (!q.isEmpty()) {
         int[] c = q.poll();
         for (int[] t : steps(c[0], c[1], c[2])) {
            if (!seen.get(id(t[0], t[1], t[2]))) {
               seen.set(id(t[0], t[1], t[2]));
               q.add(t);
            }
         }
      }
      return seen;
   }

   private static int[][] rim() {
      List<int[]> all = new java.util.ArrayList<>();
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            if (Math.hypot(x, z) > 43.5 && Math.hypot(x, z) < 45.5) {
               all.add(new int[] {x, p.ground(x, z) - y0 + 1, z});
            }
         }
      }
      return all.toArray(int[][]::new);
   }

   private static boolean near(BitSet seen, int x, int y, int z) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            for (int dy = -1; dy <= 1; dy++) {
               if (seen.get(id(x + dx, y + dy, z + dz))) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   private static boolean straight() {
      int[] c = {-34, p.ground(-34, -4) - y0 + 1, -4};
      if (Double.isNaN(feet(c[0], c[1], c[2]))) {
         c[1]--;
      }
      while (c[0] < -6) {
         int[] next = null;
         for (int[] t : steps(c[0], c[1], c[2])) {
            next = t[0] == c[0] + 1 ? t : next;
         }
         if (next == null) {
            System.out.println("      no step on from " + c[0] + " " + c[1] + " " + c[2]);
            return false;
         }
         c = next;
      }
      return true;
   }

   private static void say(boolean ok, String what) {
      System.out.println((ok ? "ok    " : "FAIL  ") + what);
   }

   public static void main(String[] args) {
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(Block.BLOCK_STATE_REGISTRY::add));
      }
      p = WastePiece.of(Places.site("westgate"));
      y0 = p.y0;
      StringBuilder line = new StringBuilder("floor through the arch at z -4, x from -36 to 0:");
      for (int x = -36; x <= 0; x++) {
         String f = " ?";
         for (int y = 4; y > -9; y--) {
            double h = feet(x, y, -4);
            if (!Double.isNaN(h) && (x < -26 || x > -15 || y < 1)) {
               f = " " + (h == Math.rint(h) ? String.valueOf((int)h) : String.valueOf(h));
               break;
            }
         }
         line.append(f);
      }
      System.out.println(line);
      BitSet all = from(rim());
      // only through the arch: the rest of the line of the wall is shut
      shut = i -> i % N - R == -20 && (i / N - R < -6 || i / N - R > -2);
      BitSet west = from(new int[] {-34, p.ground(-34, -5) - y0 + 1, -5}), east = from(new int[] {-9, p.ground(-9, -4) - y0 + 1, -4});
      say(near(west, -9, 0, -4), "through the arch from the road into the town");
      say(!line.toString().contains("?") && straight(), "straight ahead down the middle, never more than a step");
      say(near(east, -34, p.ground(-34, -5) - y0 + 1, -5), "and from the town out to the road");
      shut = i -> false;
      for (int[] w : ValeSiteWestgate.WINCHES) {
         say(near(all, w[0], w[1], w[2]), "the winch at " + w[0] + " " + w[1] + " " + w[2] + " can be reached on foot");
      }
      say(near(all, -21, 15, -12), "the tower's top can be reached on foot");
      bars = true;
      BitSet outer = from(new int[] {-34, p.ground(-34, -5) - y0 + 1, -5}), inner = from(new int[] {-9, p.ground(-9, -4) - y0 + 1, -4});
      for (int[] w : ValeSiteWestgate.WINCHES) {
         say(near(outer, w[0], w[1], w[2]) && near(inner, w[0], w[1], w[2]), "with the portcullis down the winch at z " + w[2] + " can be reached from both sides");
      }
      bars = false;
      int[][] rooms = {{0, -29}, {8, -30}, {15, -29}, {22, -25}, {27, -17}, {28, -10}, {28, -3}, {27, 4}, {20, 9}};
      String[] names = {"the open cellar", "the hatch", "the market's steps"};
      int[][] ways = {{-2, -32, 4, -25}, {23, -19, 25, -17}, {10, 8, 17, 9}};
      for (int i = 0; i < 3; i++) {
         int[] open = ways[i];
         // the two other ways are shut
         shut = c -> {
            int x = c % N - R, z = c / N - R;
            for (int[] w : ways) {
               if (w != open && x >= w[0] && x <= w[2] && z >= w[1] && z <= w[3]) {
                  return true;
               }
            }
            return false;
         };
         BitSet down = from(rim());
         int n = 0;
         for (int[] room : rooms) {
            n += near(down, room[0], -6, room[1]) ? 1 : 0;
         }
         // a way that is shut takes the room at its foot with it
         say(n >= 8, "by " + names[i] + " alone one comes into " + n + " of the nine cellars");
      }
      shut = i -> false;
      // out again: the rim is reached from everywhere one can get to
      BitSet[] back = new BitSet[1];
      back[0] = new BitSet();
      for (int[] s : rim()) {
         back[0].set(id(s[0], s[1], s[2]));
      }
      boolean more = true;
      while (more) {
         more = false;
         for (int i = all.nextSetBit(0); i >= 0; i = all.nextSetBit(i + 1)) {
            if (back[0].get(i)) {
               continue;
            }
            int x = i % N - R, z = i / N % N - R, y = i / N / N + LOW;
            for (int[] t : steps(x, y, z)) {
               if (back[0].get(id(t[0], t[1], t[2]))) {
                  back[0].set(i);
                  more = true;
                  break;
               }
            }
         }
      }
      BitSet stuck = (BitSet)all.clone();
      stuck.andNot(back[0]);
      // not a trap, but one leaves it only by a fall of more than three
      BitSet ledge = new BitSet();
      for (int i = stuck.nextSetBit(0); i >= 0; i = stuck.nextSetBit(i + 1)) {
         int x = i % N - R, z = i / N % N - R, y = i / N / N + LOW;
         for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int h = y;
            while (h > LOW + 2 && top(x + d[0], h, z + d[1]) == 0) {
               h--;
            }
            if (y - h > 3 && top(x + d[0], y + 1, z + d[1]) == 0 && back[0].get(id(x + d[0], h + 1, z + d[1]))) {
               ledge.set(i);
            }
         }
      }
      stuck.andNot(ledge);
      say(stuck.isEmpty(), "out again from every one of " + all.cardinality() + " places to stand; stuck in " + stuck.cardinality() + "; " + ledge.cardinality() + " ledges one leaves only by a fall");
      int shown = 0;
      for (int i = stuck.nextSetBit(0); i >= 0 && shown++ < 25; i = stuck.nextSetBit(i + 1)) {
         System.out.println("      stuck at " + (i % N - R) + " " + (i / N / N + LOW) + " " + (i / N % N - R));
      }
      System.out.flush();
      System.exit(0);
   }
}
