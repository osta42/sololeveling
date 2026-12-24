package com.hollowcrown;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Checks the four edge camps between the roads without the game: ways in on foot, the guards' places, the open middle, room to
 * build, blocks that hang on nothing, banners without a wall. Run with the drawing tool's class path (docs/overhaul/outer/camp-edge.md).
 */
public final class EdgeCampCheck {
   static OuterCamp o;
   static Map<Long, BlockState> all;

   static BlockState at(int u, int y, int v) {
      BlockPos p = o.at(u, y, v);
      BlockState s = all.get(p.asLong());
      if (s != null) return s;
      int top = Terrain.height(p.getX(), p.getZ());
      return p.getY() <= top ? CampBuild.STONE : p.getY() == top + 1 && WasteGround.layers(p.getX(), p.getZ()) > 0 ? EdgeCamps.ash(WasteGround.layers(p.getX(), p.getZ())) : CampBuild.AIR;
   }

   static double top(BlockState s) {
      VoxelShape c = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
      return c.isEmpty() ? 0 : c.max(Direction.Axis.Y);
   }

   /** The height of every place to stand in a column, with 1.9 blocks free over it. */
   static List<Double> stands(int u, int v) {
      List<Double> l = new ArrayList<>();
      for (int y = -4; y <= 16; y++) {
         double t = top(at(u, y, v));
         if (t <= 0) continue;
         double feet = y + t;
         boolean free = true;
         for (int k = y + 1; k < feet + 1.9; k++) {
            VoxelShape c = at(u, k, v).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            if (!c.isEmpty() && k + c.min(Direction.Axis.Y) < feet + 1.9) free = false;
         }
         if (free) l.add(feet);
      }
      return l;
   }

   public static void main(String[] a) {
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      int bad = 0;
      for (Camps.Camp c : Camps.ALL) {
         if (!c.edge() || c.route() >= 0) continue;
         o = OuterCamp.of(c);
         CampBuild.Plan plan = o.build();
         all = plan.blocks();
         System.out.println("== " + c.name() + " y " + c.y() + ", " + o.rotation + (o.mirror ? ", mirrored, " : ", ") + all.size() + " blocks");
         // reach
         for (long k : all.keySet()) {
            if (Math.abs(BlockPos.getX(k) - c.x()) > 17 || Math.abs(BlockPos.getZ(k) - c.z()) > 17) { System.out.println("  BEYOND REACH " + BlockPos.of(k)); bad++; break; }
         }
         // on foot from beside the hearth
         Set<String> seen = new HashSet<>();
         ArrayDeque<double[]> q = new ArrayDeque<>();
         for (double y : stands(2, 9)) if (y < 3) { q.add(new double[] {2, 9, y}); seen.add("2 9 " + y); }
         Set<Integer> rim = new TreeSet<>();
         double highest = 0;
         while (!q.isEmpty()) {
            double[] p = q.poll();
            int u = (int) p[0], v = (int) p[1];
            highest = Math.max(highest, p[2]);
            if (Math.max(Math.abs(u), Math.abs(v)) == 17) rim.add(u == 17 ? v + 17 : v == 17 ? 34 + 17 - u : u == -17 ? 68 + 17 - v : 102 + u + 17);
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               int nu = u + d[0], nv = v + d[1];
               if (Math.abs(nu) > 17 || Math.abs(nv) > 17) continue;
               for (double y : stands(nu, nv)) {
                  if (y - p[2] <= 1.25 && y - p[2] >= -3 && seen.add(nu + " " + nv + " " + y)) q.add(new double[] {nu, nv, y});
               }
            }
            // ladders
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               int nu = u + d[0], nv = v + d[1], y = (int) Math.ceil(p[2]);
               if (!(at(nu, y, nv).getBlock() instanceof LadderBlock)) continue;
               while (at(nu, y + 1, nv).getBlock() instanceof LadderBlock) y++;
               for (int[] e : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}})
                  for (double t : stands(nu + e[0], nv + e[1])) if (Math.abs(t - y - 1) < 0.6 && seen.add((nu + e[0]) + " " + (nv + e[1]) + " " + t)) q.add(new double[] {nu + e[0], nv + e[1], t});
            }
         }
         int ways = 0, run = 0;
         StringBuilder wide = new StringBuilder();
         for (int i = 0; i <= 136; i++) {
            if (rim.contains(i % 136) && i < 136) run++; else { if (run >= 3) { ways++; wide.append(run).append(' '); } run = 0; }
         }
         System.out.println("  ways in at the rim: " + ways + ", widths " + wide + "; highest place reached " + highest);
         if (ways < 2) bad++;
         // guards
         double[][] spots = o.spots();
         if (spots.length != 9) { System.out.println("  GUARDS " + spots.length); bad++; }
         for (double[] s : spots) {
            int gu = 99, gv = 99;
            for (int u = -12; u <= 12; u++) for (int v = -12; v <= 12; v++) { BlockPos p = o.at(u, 0, v); if (p.getX() + 0.5 == s[0] && p.getZ() + 0.5 == s[1]) { gu = u; gv = v; } }
            StringBuilder why = new StringBuilder();
            for (int du = -1; du <= 1; du++) for (int dv = -1; dv <= 1; dv++) {
               double feet = -9;
               for (int y = 16; y > -5 && feet < -8; y--) { double t = top(at(gu + du, y, gv + dv)); if (t > 0) feet = y + t; }
               if (feet > 3 || feet - 1 > 1.05 ) why.append(" (" + du + "," + dv + ") ground at " + feet + " " + at(gu + du, (int) Math.ceil(feet) - 1, gv + dv).getBlock());
            }
            boolean reached = false;
            for (double y : stands(gu, gv)) reached |= seen.contains(gu + " " + gv + " " + y);
            if (!reached) why.append(" not reached on foot");
            if (why.length() > 0) { System.out.println("  GUARD " + gu + "," + gv + ":" + why); bad++; }
         }
         // the open middle and the room to build
         int open = 0, cells = 0, near = 0, nearCells = 0;
         for (int u = -17; u <= 17; u++) for (int v = -17; v <= 17; v++) {
            boolean f = true;
            double g = o.lie(u, v) + 1;
            for (int k = 1; k <= 4; k++) f &= top(at(u, o.lie(u, v) + k, v)) <= (k == 1 ? 0.9 : 0);
            if (OuterCamp.dist(u, v) <= 17) { cells++; if (f) open++; }
            if (OuterCamp.dist(u, v - 3) <= 9) { nearCells++; if (f) near++; }
         }
         System.out.println("  open: " + near + " of " + nearCells + " within 9 of the gate and fire, " + open + " of " + cells + " in all");
         // hanging on nothing: joined by faces to the land
         Set<Long> held = new HashSet<>();
         ArrayDeque<BlockPos> h = new ArrayDeque<>();
         all.forEach((k, s) -> { BlockPos p = BlockPos.of(k); if (!s.isAir() && p.getY() <= Terrain.height(p.getX(), p.getZ()) + 1) { held.add(k); h.add(p); } });
         while (!h.isEmpty()) {
            BlockPos p = h.poll();
            for (Direction d : Direction.values()) { BlockPos n = p.relative(d); BlockState s = all.get(n.asLong()); if (s != null && !s.isAir() && held.add(n.asLong())) h.add(n); }
         }
         int shown = 0;
         for (Map.Entry<Long, BlockState> e : all.entrySet()) {
            BlockPos p = BlockPos.of(e.getKey());
            BlockState s = e.getValue();
            String why = null;
            BlockState under = all.get(p.below().asLong());
            boolean ground = under == null ? p.getY() - 1 <= Terrain.height(p.getX(), p.getZ()) : !under.isAir();
            if (!s.isAir() && !held.contains(e.getKey())) why = "floats";
            else if ((s.getBlock() instanceof CarpetBlock || s.getBlock() instanceof CandleBlock || s.getBlock() instanceof SnowLayerBlock || s.getBlock() instanceof FallingBlock) && !ground) why = "nothing under it";
            else if ((s.getBlock() instanceof SnowLayerBlock || s.getBlock() instanceof CandleBlock) && under != null && !Block.isFaceFull(under.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO), Direction.UP) && !(under.getBlock() instanceof CarpetBlock)) why = "no full face under it: " + under.getBlock();
            else if (s.getBlock() instanceof LanternBlock && s.getValue(LanternBlock.HANGING)) { BlockState up = all.get(p.above().asLong()); if (up == null || up.isAir()) why = "hangs on nothing"; }
            else if (s.getBlock() instanceof LadderBlock) { BlockState w = all.get(p.relative(s.getValue(LadderBlock.FACING).getOpposite()).asLong()); if (w == null || !w.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, s.getValue(LadderBlock.FACING))) why = "no wall behind it"; }
            if (why != null) { bad++; if (shown++ < 12) { String w = why; for (int u = -17; u <= 17; u++) for (int v = -17; v <= 17; v++) { BlockPos t = o.at(u, 0, v); if (t.getX() == p.getX() && t.getZ() == p.getZ()) System.out.println("  " + s.getBlock() + " at " + u + "," + (p.getY() - c.y()) + "," + v + " " + w); } } }
         }
         // the garrison's marks
         Direction front = plan.rotation().rotate(Direction.SOUTH);
         for (BlockPos p : plan.wallBanners()) { BlockState w = all.get(p.relative(front.getOpposite()).asLong()), here = all.get(p.asLong()); if (w == null || w.isAir() || here != null && !here.isAir()) { bad++; System.out.println("  BANNER without wall or room " + p + " " + w + " " + here); } }
         List<BlockPos> tops = new ArrayList<>(plan.poleBanners()); tops.addAll(plan.stakes());
         for (BlockPos p : tops) { BlockState w = all.get(p.below().asLong()), here = all.get(p.asLong()); if (w == null || w.isAir() || here != null && !here.isAir()) { bad++; System.out.println("  MARK without post or room " + p + " " + w + " " + here); } }
         System.out.println("  marks: " + plan.wallBanners().size() + " wall banners, " + plan.poleBanners().size() + " pole banners, " + plan.stakes().size() + " trophies");
      }
      System.out.println(bad == 0 ? "ALL GOOD" : bad + " things wrong");
      System.exit(0);
   }
}
