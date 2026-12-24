package com.hollowcrown;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
/** Walks from the edge of each place (steps, jumps of one block, ladders) and says which chests and marks can be reached. */
public class ReachCheck {
   static double top(BlockState s) { VoxelShape v = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); return v.isEmpty() ? 0 : v.max(net.minecraft.core.Direction.Axis.Y); }
   static BlockState at(int x, int y, int z) { return RenderPlace.vox[RenderPlace.at(x, y, z)]; }
   static double floor(int x, int y, int z) { // feet height when standing in cell y, or -1
      double here = top(at(x, y, z));
      if (at(x,y,z).getBlock() instanceof AshLayers) here = 0;
      double f = here > 0 && here <= 1 ? y + here : top(at(x, y - 1, z)) >= 1 ? y - 1 + top(at(x, y - 1, z)) : -1;
      if (f < 0) return at(x, y, z).getBlock() instanceof LadderBlock ? y : -1;
      if (here > 1) return -1;
      for (int h = y + 1; h < f + 1.75; h++) if (top(at(x, h, z)) > 0) { if (at(x,h,z).getBlock() instanceof LadderBlock) continue; VoxelShape v = at(x,h,z).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); if (h + v.min(net.minecraft.core.Direction.Axis.Y) < f + 1.8) return -1; }
      return f;
   }
   public static void main(String[] a) throws Exception {
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion(); net.minecraft.server.Bootstrap.bootStrap();
      BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(s -> { if (Block.getId(s) <= 0) Block.BLOCK_STATE_REGISTRY.add(s); }));
      RenderPlace.Y0 = 40; RenderPlace.Y1 = 145;
      for (String name : a[0].split(",")) {
         Waste.Site s = Waste.site(name); int y0 = Terrain.height(s.x(), s.z()), R = s.reach() + 3;
         // NX etc. are fixed, only the corner moves
         RenderPlace.X0 = (s.x() >> 4 << 4) - 112; RenderPlace.X1 = RenderPlace.X0 + 239; RenderPlace.Z0 = (s.z() >> 4 << 4) - 112; RenderPlace.Z1 = RenderPlace.Z0 + 239;
         RenderPlace.vox = new BlockState[RenderPlace.NX * RenderPlace.NZ * RenderPlace.NY]; RenderPlace.build();
         Map<Long, Double> seen = new HashMap<>(); ArrayDeque<BlockPos> q = new ArrayDeque<>();
         int sx = s.x() + R, sz = s.z() + R; for (int y = y0 - 25; y < y0 + 25; y++) { double f = floor(sx, y, sz); if (f > 0) { BlockPos p = new BlockPos(sx, y, sz); seen.put(p.asLong(), f); q.add(p); } }
         int best = -99; BlockPos high = null;
         while (!q.isEmpty()) {
            BlockPos p = q.poll(); double f = seen.get(p.asLong());
            if (Math.abs(p.getX() - s.x()) <= s.reach() && f - y0 > best) { best = (int) f - y0; high = p; }
            boolean ladder = at(p.getX(), p.getY(), p.getZ()).getBlock() instanceof LadderBlock;
            if (ladder) for (int d = -1; d <= 1; d += 2) { BlockPos n = p.above(d); double g = at(n.getX(), n.getY(), n.getZ()).getBlock() instanceof LadderBlock ? n.getY() : floor(n.getX(), n.getY(), n.getZ()); if (g > 0 && seen.putIfAbsent(n.asLong(), g) == null) q.add(n); }
            for (int[] d : new int[][] {{1,0},{-1,0},{0,1},{0,-1}}) for (int dy = -4; dy <= 2; dy++) {
               BlockPos n = p.offset(d[0], dy, d[1]);
               if (Math.abs(n.getX() - s.x()) > R || Math.abs(n.getZ() - s.z()) > R || seen.containsKey(n.asLong())) continue;
               double g = floor(n.getX(), n.getY(), n.getZ()); if (g < 0 || g - f > 1.1 || f - g > 3.1) continue;
               // room over the lower of the two up to the higher one's head
               BlockPos low = g > f ? p : n; double head = Math.max(f, g) + 1.8; boolean ok = true;
               for (int h = (int) Math.floor(Math.min(f, g)) + 1; h < head; h++) if (top(at(low.getX(), h, low.getZ())) > 0 && !(h < Math.min(f, g))) ok = false;
               if (ok) { seen.put(n.asLong(), g); q.add(n); }
            }
         }
         System.out.println("## " + name + " y0 " + y0 + ": " + seen.size() + " standing places, highest " + best + " at " + (high.getX() - s.x()) + "," + (high.getZ() - s.z()));
         for (int x = -s.reach(); x <= s.reach(); x++) for (int z = -s.reach(); z <= s.reach(); z++) for (int y = Math.max(RenderPlace.Y0 + 1, y0 - 40); y < Math.min(RenderPlace.Y1, y0 + 45); y++) {
            BlockState b = at(s.x() + x, y, s.z() + z);
            if (b.getBlock() instanceof ChestBlock) { boolean ok = false; for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = -1; dy <= 1; dy++) if (Math.abs(dx) + Math.abs(dz) <= 2) ok |= seen.containsKey(BlockPos.asLong(s.x() + x + dx, y + dy, s.z() + z + dz)); System.out.println("  chest " + x + "," + (y - y0) + "," + z + (ok ? " reached" : " NOT REACHED")); }
            // unsupported blocks
            if (b.getBlock() instanceof FallingBlock && at(s.x() + x, y - 1, s.z() + z).isAir()) System.out.println("  ash over air " + x + "," + (y - y0) + "," + z);
         }
         if (a.length > 1) for (String m : a[1].split(";")) { String[] v = m.split(","); if (!v[0].equals(name)) continue; int x = Integer.parseInt(v[1]), h = Integer.parseInt(v[2]), z = Integer.parseInt(v[3]); System.out.println("  mark " + m + (seen.containsKey(BlockPos.asLong(s.x() + x, y0 + h, s.z() + z)) ? " ok" : " no; ground " + (Terrain.height(s.x() + x, s.z() + z) - y0))); }
         if (a.length > 2) for (int d = -34; d <= 34; d++) { StringBuilder l = new StringBuilder(); for (int x = -14; x <= 10; x++) { double f = -99; for (int y = y0 + 14; y > y0 - 13; y--) if (seen.containsKey(BlockPos.asLong(s.x() + x, y, s.z() + d))) { f = seen.get(BlockPos.asLong(s.x() + x, y, s.z() + d)) - y0 - 1; break; } l.append(f < -50 ? "   ." : String.format("%4d", (int) Math.round(f))); } System.out.println(String.format("%4d", d) + l); }
      }
      System.exit(0);
   }
}
