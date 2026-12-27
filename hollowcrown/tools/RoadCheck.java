package com.hollowcrown;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Checks the Greywaste's roads as the game would make them. Started by hollowcrown/tools/road-check.sh. */
public final class RoadCheck {
   private static final Map<Long, ProtoChunk> CHUNKS = new ConcurrentHashMap<>();
   private static final int FROM = 1600, TO = 2985;

   public static void main(String[] a) {
      java.io.PrintStream out = System.out;
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      int bad = 0;
      Set<Long> need = new LinkedHashSet<>();
      for (int k = 0; k < 4; k++) {
         for (int r = FROM - 5; r <= TO + 5; r += 3) {
            int[] p = Waste.beside(k, r, 0);
            for (int dx = -14; dx <= 14; dx += 14) {
               for (int dz = -14; dz <= 14; dz += 14) {
                  need.add((long) (p[0] + dx >> 4) << 32 | p[1] + dz >> 4 & 0xFFFFFFFFL);
               }
            }
         }
      }
      // one first, alone: the static tables are built once
      Iterator<Long> first = need.iterator();
      make(first.next());
      long t0 = System.nanoTime();
      need.parallelStream().forEach(RoadCheck::make);
      out.printf("%d chunks, %.1f s%n", need.size(), (System.nanoTime() - t0) / 1e9);
      for (int k = 0; k < 4; k++) {
         bad += walk(out, k, 0.6, "without a jump");
         bad += walk(out, k, 1.25, "with jumps");
         bad += stones(out, k);
      }
      bad += pieces(out);
      out.println(bad == 0 ? "ALL WELL" : bad + " PROBLEMS");
      out.flush();
      System.exit(0);
   }

   private static void make(long key) {
      int cx = (int) (key >> 32), cz = (int) key;
      CHUNKS.computeIfAbsent(key, q -> {
         LevelChunkSection[] sections = new LevelChunkSection[50];
         for (int i = 0; i < 50; i++) {
            sections[i] = new LevelChunkSection(new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES), null);
         }
         ProtoChunk chunk = new ProtoChunk(new net.minecraft.world.level.ChunkPos(cx, cz), UpgradeData.EMPTY, sections, new net.minecraft.world.ticks.ProtoChunkTicks<>(),
               new net.minecraft.world.ticks.ProtoChunkTicks<>(), net.minecraft.world.level.LevelHeightAccessor.create(-64, 800), null, null);
         Fill.inside(chunk);
         return chunk;
      });
   }

   private static BlockState at(int x, int y, int z) {
      long key = (long) (x >> 4) << 32 | z >> 4 & 0xFFFFFFFFL;
      if (!CHUNKS.containsKey(key)) {
         make(key);
      }
      return CHUNKS.get(key).getBlockState(new BlockPos(x, y, z));
   }

   /** Where feet stand in a column on the ground, or NaN when there is no room for a hunter. */
   private static double feet(int x, int z) {
      int land = Terrain.height(x, z);
      double top = Double.NaN;
      for (int y = land - 3; y <= land + 3; y++) {
         VoxelShape shape = at(x, y, z).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         if (!shape.isEmpty()) {
            top = y + shape.max(Direction.Axis.Y);
         }
      }
      for (int y = (int) Math.ceil(top); y <= top + 1.8; y++) {
         if (!at(x, y, z).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) {
            return Double.NaN;
         }
      }
      return top;
   }

   /** Floods outward along the paving from the forest's edge. Other builders' ground (places, camps) may be crossed at any height. */
   private static int walk(java.io.PrintStream out, int k, double step, String how) {
      int[] start = Waste.beside(k, FROM, 0);
      ArrayDeque<int[]> todo = new ArrayDeque<>();
      Map<Long, Double> seen = new HashMap<>();
      todo.add(start);
      seen.put(BlockPos.asLong(start[0], 0, start[1]), feet(start[0], start[1]));
      double far = 0;
      Set<String> stops = new TreeSet<>();
      while (true) {
         while (!todo.isEmpty()) {
            int[] c = todo.poll();
            far = Math.max(far, Math.hypot(c[0], c[1]));
            double y = seen.get(BlockPos.asLong(c[0], 0, c[1]));
            for (Direction d : Direction.Plane.HORIZONTAL) {
               int x = c[0] + d.getStepX(), z = c[1] + d.getStepZ();
               long key = BlockPos.asLong(x, 0, z);
               double r = Math.hypot(x, z);
               if (seen.containsKey(key) || r > TO || r < FROM - 5 || Terrain.trail(x, z) > 3.4) {
                  continue;
               }
               double to = feet(x, z);
               boolean theirs = others(x, z) || others(c[0], c[1]);
               if (theirs || !Double.isNaN(to) && to - y <= step && y - to <= 1.25) {
                  seen.put(key, Double.isNaN(to) ? y : to);
                  todo.add(new int[] {x, z});
               }
            }
         }
         if (far >= TO - 3) {
            break;
         }
         stops.add(String.format("%.0f", far));
         int[] on = Waste.beside(k, far + 3, 0);
         todo.add(on);
         seen.put(BlockPos.asLong(on[0], 0, on[1]), feet(on[0], on[1]));
         far += 1;
         if (stops.size() > 200) {
            break;
         }
      }
      out.printf("road %d %s: %s%n", k, how, stops.isEmpty() ? "whole length" : "stops at " + stops);
      return stops.size();
   }

   private static boolean others(int x, int z) {
      if (!Range.ash(x, z, Math.hypot(x, z)) || Waste.near(x, z, 1)) {
         return true;
      }
      for (Camps.Camp c : Camps.ALL) {
         if (Math.max(Math.abs(x - c.x()), Math.abs(z - c.z())) <= c.size().reach + 2) {
            return true;
         }
      }
      return false;
   }

   /** How much of the road shows stone, in stretches of ten blocks. */
   private static int stones(java.io.PrintStream out, int k) {
      int thin = 0, n = 0;
      double low = 1, sum = 0;
      for (int r = 1640; r < 2860; r += 10) {
         int all = 0, stone = 0;
         boolean theirs = false;
         for (int i = 0; i < 10; i++) {
            for (int off = -4; off <= 4; off++) {
               int[] p = Waste.beside(k, r + i, off);
               theirs |= others(p[0], p[1]);
               if (Terrain.trail(p[0], p[1]) > Land.roadHalf(p[0], p[1]) + 1) {
                  continue;
               }
               all++;
               for (int y = Terrain.height(p[0], p[1]) + 2; y >= Terrain.height(p[0], p[1]) - 2; y--) {
                  BlockState b = at(p[0], y, p[1]);
                  if (!b.isAir()) {
                     String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath();
                     stone += name.contains("brick") || name.contains("cobble") || name.contains("andesite") || name.contains("deepslate") || name.contains("tuff") ? 1 : 0;
                     break;
                  }
               }
            }
         }
         if (!theirs && all > 0) {
            double share = stone / (double) all;
            n++;
            sum += share;
            low = Math.min(low, share);
            thin += share < 0.25 ? 1 : 0;
         }
      }
      out.printf("road %d stones: %.0f%% on the whole, thinnest ten blocks %.0f%%, %d of %d stretches under 25%%%n", k, 100 * sum / n, 100 * low, thin, n);
      return thin;
   }

   private static int pieces(java.io.PrintStream out) {
      int bad = 0, boards = 0, posts = 0;
      Set<String> named = new TreeSet<>();
      double[] last = {FROM, FROM, FROM, FROM};
      double gap = 0;
      for (Camps.Sign s : Camps.SIGNS) {
         String what = s.kind() + "" + s.form() + " at " + s.x() + "," + s.z() + " (road " + s.route() + ", " + Math.round(Math.hypot(s.x(), s.z())) + " out)";
         double r = Math.hypot(s.x(), s.z());
         gap = Math.max(gap, r - last[s.route()]);
         last[s.route()] = r;
         int big = s.kind() == 'W' || s.kind() == 'P' ? 6 : 3;
         if (Waste.near(s.x(), s.z(), big)) {
            out.println(what + ": inside a place's reach");
            bad++;
         }
         for (Camps.Camp c : Camps.ALL) {
            if (Math.hypot(s.x() - c.x(), s.z() - c.z()) < c.size().reach + big) {
               out.println(what + ": inside " + c.name());
               bad++;
            }
         }
         // the road past it stays clear for a rider: nothing of the piece below three blocks over the paving
         for (int x = s.x() - 8; x <= s.x() + 8; x++) {
            for (int z = s.z() - 8; z <= s.z() + 8; z++) {
               if (Terrain.trail(x, z) < 2) {
                  int g = WasteRoads.ground(x, z);
                  for (int y = g + 2; y <= g + 3; y++) {
                     if (!at(x, y, z).isAir()) {
                        out.println(what + ": " + at(x, y, z).getBlock() + " over the road at " + x + "," + y + "," + z);
                        bad++;
                     }
                  }
               }
            }
         }
         if (s.kind() == 'S') {
            posts++;
            int g = WasteRoads.ground(s.x(), s.z());
            for (int y = g - 1; y <= g; y++) {
               if (!at(s.x(), y, s.z()).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
                  out.println(what + ": the post stands on " + at(s.x(), y, s.z()));
                  bad++;
               }
            }
            int here = 0;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               BlockPos p = new BlockPos(s.x() + d.getStepX(), g + 2, s.z() + d.getStepZ());
               BlockState b = at(p.getX(), p.getY(), p.getZ());
               if (!(b.getBlock() instanceof WallSignBlock)) {
                  continue;
               }
               CompoundTag tag = CHUNKS.get((long) (p.getX() >> 4) << 32 | p.getZ() >> 4 & 0xFFFFFFFFL).getBlockEntityNbt(p);
               ListTag lines = tag == null ? new ListTag() : tag.getCompound("front_text").getList("messages", 8);
               if (lines.size() != 4 || lines.getString(1).length() < 6 || lines.getString(1).length() > 17 || lines.getString(1).contains("null") || lines.getString(2).length() < 3 || !at(s.x(), g + 2, s.z()).isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
                  out.println(what + ": a board without words, " + tag);
                  bad++;
               } else {
                  here++;
               }
            }
            boards += here;
            if (here != s.boards().size()) {
               out.println(what + ": " + here + " boards for " + s.boards());
               bad++;
            }
            named.addAll(s.boards());
         }
      }
      RingSide.ALL.forEach(s -> named.addAll(s.boards()));
      for (Waste.Site s : Waste.SITES) {
         if (!named.contains(s.name())) {
            out.println("no signpost names " + s.name());
            bad++;
         }
      }
      for (Camps.Camp c : Camps.ALL) {
         if ((c.name().endsWith("-edge") || c.name().endsWith("-foot")) && !named.contains(c.name())) {
            out.println("no signpost names " + c.name());
            bad++;
         }
      }
      out.printf("%d pieces, %d signposts, %d boards, longest way without a piece %.0f blocks, %d trail stones%n", Camps.SIGNS.size(), posts, boards, gap, WasteRoads.markers().size());
      return bad;
   }
}
