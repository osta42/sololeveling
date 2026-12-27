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

/** Walks the Choir Steps: every row, both wings, below the stage, the voices, the lectern and the chests by each way in, and out again from everywhere (check-all.sh choir). */
public final class ChoirWalk {
   private static final int R = 46, N = 2 * R + 1, LOW = -14, TALL = 40;
   private static WastePiece p;
   private static int y0;
   /** Columns nobody may enter in this walk. */
   private static java.util.function.IntPredicate shut = i -> false;
   private static boolean calm;

   private static BlockState at(int x, int y, int z) {
      BlockState s = Math.hypot(x, z) > 42.5 ? null : p.get(x, y0 + y, z);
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
            if (calm && g - f > 0.6 && !(at(a, y + up - 1, b).getBlock() instanceof net.minecraft.world.level.block.StairBlock)) {
               break; // no jump: a step's stair, or half a block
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

   private static void say(boolean ok, String what) {
      System.out.println((ok ? "ok    " : "FAIL  ") + what);
   }

   /** The floor one stands on at this column, looked for downwards from `from`. */
   private static int on(int x, int from, int z) {
      for (int y = from; y > LOW + 2; y--) {
         if (!Double.isNaN(feet(x, y, z))) {
            return y;
         }
      }
      return from;
   }

   public static void main(String[] args) {
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(Block.BLOCK_STATE_REGISTRY::add));
      }
      p = WastePiece.of(Places.site("choir-steps"));
      y0 = p.y0;
      BitSet all = from(rim());
      // the rows, one by one: how much of each can be stood on after walking there
      for (int row = 1; row <= 12; row++) {
         double r = row <= 6 ? 8.5 + 2 * (row - 1) : 23.5 + 2 * (row - 7);
         int n = 0, of = 0, wide = row <= 6 ? 86 : 56;
         for (double a = -wide; a <= wide; a += 1) {
            for (double in = 0; in <= 1; in += 1) {
               int x = (int)Math.floor(ChoirBuild.CX + (r + in) * Math.cos(Math.toRadians(a)) + 0.5), z = (int)Math.floor((r + in) * Math.sin(Math.toRadians(a)) + 0.5), y = on(x, 14, z);
               of++;
               n += seen(all, x, y, z) ? 1 : 0;
            }
         }
         say(n > of * 0.8, "row " + row + ": " + n + " of " + of + " spots reached on foot");
      }
      // no jump: up the stairs between the rows with steps of half a block at most
      calm = true;
      BitSet easy = from(new int[] {-14, ChoirBuild.PIT + 1, 0});
      say(near(easy, 22, ChoirBuild.TOP + 1, 9) && near(easy, 22, ChoirBuild.TOP + 1, -9), "from the floor before the stage up to the columns without a jump");
      say(near(easy, -26, ChoirBuild.STAGE + 1, 9) && near(easy, -26, ChoirBuild.STAGE + 1, -9), "and up on the stage by both steps");
      say(near(easy, -27, ChoirBuild.ROOF + 1, -17) , "and to the top of the northern wing");
      say(near(easy, -26, ChoirBuild.LOW + 1, 0), "and down below the stage");
      calm = false;
      int[][] spots = {{ChoirBuild.LECTERN[0], ChoirBuild.LECTERN[1], ChoirBuild.LECTERN[2] - 1}, {-26, ChoirBuild.STAGE + 1, -17}, {-26, ChoirBuild.SECOND + 1, -19}, {-25, ChoirBuild.STAGE + 1, 19}};
      String[] names = {"the reader's spot at the lectern", "the northern wing", "its second floor", "the southern wing"};
      for (int i = 0; i < spots.length; i++) {
         say(near(all, spots[i][0], spots[i][1], spots[i][2]), names[i] + " can be reached on foot");
      }
      say(!Double.isNaN(feet(spots[0][0], spots[0][1], spots[0][2])), "one stands well before the lectern");
      for (int i = 0; i < 4; i++) {
         int[] v = ChoirBuild.VOICES[i];
         say(near(all, v[0], v[1] + 1, v[2]) && !Double.isNaN(feet(v[0], v[1] + 1, v[2])), "voice " + (i + 1) + " at " + v[0] + " " + v[1] + " " + v[2] + " can be reached on foot and has room to stand");
      }
      // the round a hunter alone has to make: how far it is on foot from each voice to the others and to the Choirmaster
      int[][] stops = new int[5][];
      for (int i = 0; i < 4; i++) {
         stops[i] = new int[] {ChoirBuild.VOICES[i][0], ChoirBuild.VOICES[i][1] + 1, ChoirBuild.VOICES[i][2]};
      }
      stops[4] = new int[] {-12, ChoirBuild.PIT + 1, 0};
      int longest = 0;
      for (int a = 0; a < 5; a++) {
         int[] far = far(stops[a]);
         StringBuilder line = new StringBuilder("      steps from " + (a < 4 ? "voice " + (a + 1) : "him") + ":");
         for (int b = 0; b < 5; b++) {
            int d = far[id(stops[b][0], stops[b][1], stops[b][2])];
            line.append(' ').append(d);
            longest = Math.max(longest, d < 0 ? 999 : d);
         }
         System.out.println(line);
      }
      say(longest < 120, "the longest way between two of them is " + longest + " blocks, " + Math.round(longest / 4.3) + " s at a walk; the voices stay silent for 40");
      // each way in alone brings one to the lectern: north, south, passage, behind the stage
      java.util.function.IntPredicate north = i -> i / N % N - R < -24, south = i -> i / N % N - R > 24, east = i -> i % N - R > 15, west = i -> i % N - R < -34;
      List<java.util.function.IntPredicate> ways = List.of(north, south, east, west);
      String[] way = {"the north", "the south", "the road", "behind the stage"};
      for (int i = 0; i < 4; i++) {
         var open = ways.get(i);
         shut = c -> ways.stream().anyMatch(w -> w != open && w.test(c)) && !open.test(c);
         say(near(from(rim()), spots[0][0], spots[0][1], spots[0][2]), "from " + way[i] + " alone one comes to the lectern");
      }
      say(board(), "the board by the road names the Choir Steps and no place that is not there");
      // the way down from each wing alone
      for (int side = -1; side <= 1; side += 2) {
         int s = side;
         shut = c -> c % N - R <= -29 && (c / N % N - R) * s >= 14;
         say(near(from(rim()), -26, ChoirBuild.LOW + 1, 0), "with the stair in the " + (side < 0 ? "northern" : "southern") + " wing shut one still comes below the stage");
      }
      shut = i -> false;
      BitSet back = new BitSet();
      for (int[] s : rim()) {
         back.set(id(s[0], s[1], s[2]));
      }
      boolean more = true;
      while (more) {
         more = false;
         for (int i = all.nextSetBit(0); i >= 0; i = all.nextSetBit(i + 1)) {
            if (!back.get(i)) {
               for (int[] t : steps(i % N - R, i / N / N + LOW, i / N % N - R)) {
                  if (back.get(id(t[0], t[1], t[2]))) {
                     back.set(i);
                     more = true;
                     break;
                  }
               }
            }
         }
      }
      BitSet stuck = (BitSet)all.clone();
      stuck.andNot(back);
      BitSet ledge = new BitSet();
      for (int i = stuck.nextSetBit(0); i >= 0; i = stuck.nextSetBit(i + 1)) {
         int x = i % N - R, z = i / N % N - R, y = i / N / N + LOW;
         for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int h = y;
            while (h > LOW + 2 && top(x + d[0], h, z + d[1]) == 0) {
               h--;
            }
            if (y - h > 3 && top(x + d[0], y + 1, z + d[1]) == 0 && back.get(id(x + d[0], h + 1, z + d[1]))) {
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

   /** Reads the boards near the road's post straight from the wayside's own list. */
   private static boolean board() {
      boolean named = false, wrong = false;
      try {
         var spots = Class.forName("com.hollowcrown.ValleyWayside$All").getDeclaredField("BY_CHUNK");
         spots.setAccessible(true);
         for (Object list : ((Map<?, ?>)spots.get(null)).values()) {
            for (Object spot : (List<?>)list) {
               var tag = spot.getClass().getDeclaredField("tag");
               var x = spot.getClass().getDeclaredField("x");
               var z = spot.getClass().getDeclaredField("z");
               tag.setAccessible(true);
               x.setAccessible(true);
               z.setAccessible(true);
               if (tag.get(spot) != null && Math.hypot(x.getInt(spot) + 28, z.getInt(spot) - 780) < 40) {
                  String text = tag.get(spot).toString();
                  System.out.println("      board at " + x.getInt(spot) + " " + z.getInt(spot) + ": " + text.replaceAll(".*front_text:", ""));
                  named |= text.contains("Choir");
                  wrong |= text.contains("Weavers");
               }
            }
         }
      } catch (ReflectiveOperationException e) {
         System.out.println("      " + e);
      }
      return named && !wrong;
   }

   /** Blocks to walk from here to every spot, -1 where one cannot come. */
   private static int[] far(int[] start) {
      int[] far = new int[N * N * TALL];
      java.util.Arrays.fill(far, -1);
      ArrayDeque<int[]> next = new ArrayDeque<>();
      far[id(start[0], start[1], start[2])] = 0;
      next.add(start);
      while (!next.isEmpty()) {
         int[] s = next.poll();
         for (int[] t : steps(s[0], s[1], s[2])) {
            int i = id(t[0], t[1], t[2]);
            if (far[i] < 0) {
               far[i] = far[id(s[0], s[1], s[2])] + 1;
               next.add(t);
            }
         }
      }
      return far;
   }

   private static boolean seen(BitSet all, int x, int y, int z) {
      return all.get(id(x, y, z));
   }
}
