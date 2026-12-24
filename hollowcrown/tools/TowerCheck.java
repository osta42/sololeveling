package com.hollowcrown;

import java.io.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compares the towers and the chapel's end with a saved castle (render-citadel.sh save): rooms, heights, reach, glass,
 * and a walk on foot from the gate through both castles. Started by hollowcrown/tools/check-towers.sh <old file>.
 */
public final class TowerCheck {
   static final int X0 = RenderCitadel.X0, X1 = RenderCitadel.X1, Z0 = RenderCitadel.Z0, Z1 = RenderCitadel.Z1, Y0 = RenderCitadel.Y0, Y1 = RenderCitadel.Y1;
   static int F; // read once the game is up

   public static void main(String[] a) throws Exception {
      PrintStream out = System.out;
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(Block.BLOCK_STATE_REGISTRY::add));
      }
      F = Citadel.F;
      RenderCitadel.build();
      BlockState[] now = RenderCitadel.vox, old = new BlockState[now.length];
      try (DataInputStream i = new DataInputStream(new BufferedInputStream(new java.util.zip.GZIPInputStream(new FileInputStream(a[0]))))) {
         for (int n = 0; n < old.length; n++) {
            old[n] = Block.stateById(i.readInt());
         }
      }
      int rooms = 0, joined = 0, under = 0, stray = 0, added = 0, lost = 0, colour = 0, narrow = 0;
      double reach = 0;
      Map<String, int[]> tops = new TreeMap<>();
      List<String> notes = new ArrayList<>();
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            Citadel.Tower t = Citadel.towerAt(x, z), near = null;
            double past = 99;
            for (Citadel.Tower o : Citadel.TOWERS) {
               if (o.dist(x, z) - o.r() < past) {
                  past = o.dist(x, z) - o.r();
                  near = o;
               }
            }
            double apse = Citadel.rho(x, z + 34), keep = Citadel.rho(x, z);
            boolean chapel = t == null && apse <= 14 && keep > 27, built = Citadel.built(x, z);
            int cover = 0; // the highest neighbour touching a tower's or the apse's wall column
            for (int[] w : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               int nx = x + w[0], nz = z + w[1];
               if (t != null ? t.dist(nx, nz) > t.r() : chapel && (Citadel.rho(nx, nz) <= 27 || Citadel.rho(nx, nz + 34) > 14)) {
                  cover = Math.max(cover, CitadelTowers.stands(nx, nz));
               }
            }
            int own = t == null && built ? CitadelTowers.stands(x, z) : 0, topOld = 0, topNew = 0;
            for (int y = Y0; y <= Y1; y++) {
               BlockState o = old[RenderCitadel.at(x, y, z)], n = now[RenderCitadel.at(x, y, z)];
               int h = y - F;
               topOld = o.isAir() ? topOld : h;
               topNew = n.isAir() ? topNew : h;
               if (o == n) {
                  continue;
               }
               boolean go = RenderCitadel.glass(o), gn = RenderCitadel.glass(n);
               added += !go && gn ? 1 : 0;
               lost += go && !gn ? 1 : 0;
               colour += go && gn ? 1 : 0;
               if (t != null) {
                  boolean room = t.kind() != Citadel.SLIM && t.dist(x, z) <= t.r() - 1.6 && h <= t.top();
                  if (room) {
                     rooms++;
                     note(notes, "room", x, h, z, o, n);
                  } else if (cover > 0 && h <= cover && h <= t.top() && !(go && gn)) {
                     joined++;
                     note(notes, "joined", x, h, z, o, n);
                  }
               } else if (chapel) {
                  if (apse <= 12 && h <= 88) {
                     rooms++;
                     note(notes, "chapel room", x, h, z, o, n);
                  } else if (cover > 0 && h <= cover && h <= 88) {
                     joined++;
                     note(notes, "chapel joined", x, h, z, o, n);
                  }
               } else {
                  if (built && h < own - 2) {
                     under++;
                     note(notes, "under a roof", x, h, z, o, n);
                  }
                  double far = Math.min(past, apse - 14);
                  if (far > 3) {
                     stray++;
                     note(notes, "stray", x, h, z, o, n);
                  } else if (!n.isAir()) {
                     reach = Math.max(reach, far);
                  }
                  if (!built && h >= 1 && h <= 2 && o.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty() && !n.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()
                        && (Math.abs(x) <= 4 && z > 104 || Math.abs(x) <= 27 && z >= 12 && z <= 97)) {
                     narrow++;
                  }
               }
            }
            if (t != null || chapel) {
               int[] m = tops.computeIfAbsent(t != null ? "tower " + t.x() + "," + t.z() : "chapel", k -> new int[2]);
               m[0] = Math.max(m[0], topOld);
               m[1] = Math.max(m[1], topNew);
            }
         }
      }
      out.println("changed inside tower and chapel rooms: " + rooms + "; in walls shared with a neighbour: " + joined + "; under a neighbour's roof: " + under + "; further than 3 from a tower or the chapel: " + stray);
      out.println("furthest new block from a tower's or the chapel's face: " + String.format("%.2f", reach) + "; new blocks at walking height on the gate road or in the court: " + narrow);
      out.println("glass added " + added + ", lost " + lost + ", recoloured " + colour);
      tops.forEach((k, v) -> out.println(k + " top " + v[0] + (v[0] == v[1] ? " = same" : " -> " + v[1])));
      notes.forEach(out::println);
      boolean[] wasOn = walk(old), isOn = walk(now);
      int was = 0, is = 0, chests = 0, both = 0;
      for (int n = 0; n < wasOn.length; n++) {
         was += wasOn[n] ? 1 : 0;
         is += isOn[n] ? 1 : 0;
      }
      out.println("places a player can walk to from the gate road: before " + was + ", now " + is);
      for (Citadel.Tower t : Citadel.TOWERS) {
         if (t.kind() == Citadel.STAIR) {
            int[] high = new int[2];
            for (int x = t.x() - t.r(); x <= t.x() + t.r(); x++) {
               for (int z = t.z() - t.r(); z <= t.z() + t.r(); z++) {
                  if (t.dist(x, z) <= t.r() - 1.6) {
                     for (int y = F; y <= F + t.top(); y++) {
                        high[0] = wasOn[RenderCitadel.at(x, y, z)] ? Math.max(high[0], y - F) : high[0];
                        high[1] = isOn[RenderCitadel.at(x, y, z)] ? Math.max(high[1], y - F) : high[1];
                     }
                  }
               }
            }
            out.println("stair tower " + t.x() + "," + t.z() + ": on foot up to " + high[0] + " before, " + high[1] + " now, of " + (t.top() - 12) + " to its top room");
         }
      }
      out.flush();
      System.exit(0);
   }

   static void note(List<String> notes, String what, int x, int h, int z, BlockState o, BlockState n) {
      if (notes.stream().filter(l -> l.startsWith("  " + what)).count() < 12) {
         notes.add("  " + what + " " + x + " " + h + " " + z + " " + o + " -> " + n);
      }
   }

   /** How high a block fills its cell for someone standing: 0 free, 2 not to be entered. */
   static double fill(BlockState s) {
      if (s.isAir() || s.getBlock() instanceof DoorBlock) {
         return 0;
      }
      var shape = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
      return shape.isEmpty() ? 0 : shape.max(net.minecraft.core.Direction.Axis.Y) <= 0.51 ? 0.5 : 2;
   }

   static boolean[] walk(BlockState[] v) {
      boolean[] seen = new boolean[v.length];
      ArrayDeque<int[]> q = new ArrayDeque<>();
      for (int y = F - 3; y < F + 4 && q.isEmpty(); y++) {
         if (stand(v, 0, y, 135)) {
            q.add(new int[] {0, y, 135});
            seen[RenderCitadel.at(0, y, 135)] = true;
         }
      }
      while (!q.isEmpty()) {
         int[] p = q.poll();
         for (int[] w : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int x = p[0] + w[0], z = p[2] + w[1];
            if (x <= X0 || x >= X1 || z <= Z0 || z >= Z1) {
               continue;
            }
            for (int y = p[1] + 1; y >= p[1] - 3; y--) {
               if (y > Y0 && y < Y1 - 3 && !seen[RenderCitadel.at(x, y, z)] && stand(v, x, y, z) && (y <= p[1] || fill(v[RenderCitadel.at(p[0], p[1] + 2, p[2])]) == 0)) {
                  seen[RenderCitadel.at(x, y, z)] = true;
                  q.add(new int[] {x, y, z});
               }
            }
         }
      }
      return seen;
   }

   /** True where a player can stand with their feet in this cell: on something, or on a half block in it. */
   static boolean stand(BlockState[] v, int x, int y, int z) {
      double here = fill(v[RenderCitadel.at(x, y, z)]);
      return here < 1 && fill(v[RenderCitadel.at(x, y + 1, z)]) == 0 && (here > 0 ? fill(v[RenderCitadel.at(x, y + 2, z)]) == 0 : fill(v[RenderCitadel.at(x, y - 1, z)]) == 2);
   }
}
