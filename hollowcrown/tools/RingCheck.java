package com.hollowcrown;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Walks the Mourners' Ring round as the game would make it, without the game: check-all.sh ring. */
public final class RingCheck {
   private static final Map<Long, ProtoChunk> CHUNKS = new ConcurrentHashMap<>();
   private static final int ARC = 1400;
   private static int bad;

   private static void rule(boolean ok, String what) {
      bad += ok ? 0 : 1;
      System.out.println((ok ? "ok    " : "BAD   ") + what);
   }

   public static void main(String[] a) {
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      int n = RingLine.length();
      double steep = 0, cut = 0, fill = 0, turn = 0, clear = 1e9;
      int bridges = 0, spans = 0, crossings = 0;
      String who = "";
      boolean on = false;
      for (int i = 0; i < n; i++) {
         double[] p = RingLine.point(i), q = RingLine.point(i + 30), o = RingLine.point(i - 30);
         int x = (int) Math.round(p[0]), z = (int) Math.round(p[1]);
         steep = Math.max(steep, Math.abs(MournersRing.bed(i + 1) - MournersRing.bed(i)));
         double diff = MournersRing.bed(i) - Terrain.exact(x, z);
         if (MournersRing.bridged(i)) {
            bridges++;
            spans += MournersRing.bridged(i - 1) ? 0 : 1;
         } else {
            fill = Math.max(fill, diff);
         }
         cut = Math.max(cut, -diff);
         double t = Math.abs(Math.atan2(q[1] - p[1], q[0] - p[0]) - Math.atan2(p[1] - o[1], p[0] - o[0]));
         turn = Math.max(turn, Math.min(t, 2 * Math.PI - t));
         boolean road = Terrain.trail(x, z) < 1.5;
         crossings += road && !on ? 1 : 0;
         on = road;
         for (Waste.Site s : Waste.SITES) {
            double d = Math.hypot(p[0] - s.x(), p[1] - s.z()) - s.reach();
            if (d < clear) {
               clear = d;
               who = s.name();
            }
         }
      }
      System.out.printf("%d blocks round, %d bridges with %d blocks, cut at most %.1f deep, heaped at most %.1f%n", n, spans, bridges, cut, fill);
      rule(steep < 0.4, String.format("steepest %.2f (limit 0.4)", steep));
      rule(turn < 2.3, String.format("sharpest turn in 60 blocks: %.0f degrees", Math.toDegrees(turn)));
      rule(clear > 4, String.format("nearest to a built place: %.1f from the edge of %s", clear, who));
      rule(crossings == 4, crossings + " crossings of the four roads");
      for (Places.Row p : Places.PLAN) {
         double least = IntStream.range(0, n).mapToDouble(i -> Math.hypot(RingLine.point(i)[0] - p.x(), RingLine.point(i)[1] - p.z())).min().orElse(0) - p.reach();
         if (p.area() == Places.Area.ASH && (least < 4 || least > 45)) {
            rule(false, String.format("passes %s at %.0f blocks from its edge", p.name(), least));
         }
      }
      int stops = 0;
      double thin = 1, all = 0;
      int parts = 0, weak = 0;
      List<String> words = new ArrayList<>();
      for (int from = 0; from < n; from += ARC) {
         CHUNKS.clear();
         int to = Math.min(n, from + ARC) + 20;
         Set<Long> need = new LinkedHashSet<>();
         for (int i = from - 20; i < to + 20; i += 4) {
            for (int dx = -14; dx <= 14; dx += 14) {
               for (int dz = -14; dz <= 14; dz += 14) {
                  need.add((long) ((int) RingLine.point(i)[0] + dx >> 4) << 32 | (int) RingLine.point(i)[1] + dz >> 4 & 0xFFFFFFFFL);
               }
            }
         }
         make(need.iterator().next());
         need.parallelStream().forEach(RingCheck::make);
         stops += walk(from, to);
         for (int i = from; i < Math.min(n, from + ARC); i += 12) {
            double share = stones(i);
            if (share >= 0) {
               parts++;
               all += share;
               thin = Math.min(thin, share);
               weak += share < 0.3 ? 1 : 0;
            }
         }
         for (Camps.Sign s : RingSide.ALL) {
            int i = s.route() < 0 ? RingLine.nearest(s.x(), s.z()) : 0;
            if (i >= from && i < from + ARC) {
               piece(s);
            }
         }
      }
      rule(stops == 0, stops + " spots stop a hunter who does not jump");
      rule(weak < parts / 100, String.format("stones to follow: %.0f%% of the paving, thinnest twelve blocks %.0f%%, %d of %d under 30%%", 100 * all / parts, 100 * thin, weak, parts));
      rule(Camps.SIGNS.stream().noneMatch(s -> s.kind() == 'S' && RingLine.way(s.x(), s.z()) < 5), "no old signpost stands on it");
      Map<Character, Integer> kinds = new TreeMap<>();
      RingSide.ALL.forEach(s -> kinds.merge(s.kind(), 1, Integer::sum));
      System.out.println(RingSide.ALL.size() + " things beside it: " + kinds);
      for (Places.Row p : Places.PLAN) {
         if (p.area() == Places.Area.ASH && RingSide.stands(p)) {
            rule(RingSide.ALL.stream().filter(s -> s.boards().contains(p.name())).count() >= 3, "signs name " + p.name());
         }
      }
      rule(RingSide.ALL.stream().filter(s -> s.route() < 0 && s.boards().contains("citadel")).count() == 4, "a signpost at each crossing");
      for (Camps.Sign s : RingSide.ALL) {
         if (s.route() >= 0) {
            piece(s);
         }
      }
      BlockPos m = WasteRoadside.marshal();
      rule(m != null && at(m.getX(), m.getY(), m.getZ()).is(Blocks.LECTERN) && Terrain.trail(m.getX(), m.getZ()) < 30, "the marshal's lectern stands at " + m);
      System.out.println(bad == 0 ? "ALL GOOD" : bad + " BAD");
      System.out.flush();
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

   private static VoxelShape shape(int x, int y, int z) {
      return at(x, y, z).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   /** Where feet stand on the road here, NaN without room for a hunter. */
   private static double feet(int x, int z, int i) {
      double bed = Terrain.trail(x, z) < 6 ? WasteRoads.top(x, z) - 1.5 : MournersRing.bed(i), top = Double.NaN;
      for (int y = (int) bed - 2; y <= (int) bed + 3; y++) {
         if (!shape(x, y, z).isEmpty()) {
            top = y + shape(x, y, z).max(Direction.Axis.Y);
         }
      }
      for (int y = (int) Math.ceil(top); y <= top + 1.8; y++) {
         if (!shape(x, y, z).isEmpty()) {
            return Double.NaN;
         }
      }
      return top;
   }

   private static int walk(int from, int to) {
      int stops = 0, far = from;
      Map<Long, Double> seen = new HashMap<>();
      ArrayDeque<int[]> todo = new ArrayDeque<>();
      start(from, seen, todo);
      while (far < to) {
         while (!todo.isEmpty()) {
            int[] c = todo.poll();
            double y = seen.get(BlockPos.asLong(c[0], 0, c[1]));
            for (Direction d : Direction.Plane.HORIZONTAL) {
               int x = c[0] + d.getStepX(), z = c[1] + d.getStepZ(), i = RingLine.nearest(x, z);
               long key = BlockPos.asLong(x, 0, z);
               int along = Math.floorMod(i - from + 200, RingLine.length()) - 200 + from;
               if (i < 0 || seen.containsKey(key) || RingLine.way(x, z) > 3 || along < from - 5 || along > to + 5) {
                  continue;
               }
               double f = feet(x, z, i);
               if (!Double.isNaN(f) && f - y <= 0.63 && y - f <= 1.25) {
                  seen.put(key, f);
                  todo.add(new int[] {x, z});
                  far = Math.max(far, along);
               }
            }
         }
         if (far >= to) {
            break;
         }
         stops++;
         double[] p = RingLine.point(far);
         System.out.printf("   stopped at %d: %.0f %.0f, bed %.1f, land %.1f, road %.0f%n", far, p[0], p[1], MournersRing.bed(far), Terrain.exact((int) p[0], (int) p[1]), Terrain.trail((int) p[0], (int) p[1]));
         for (int z = (int) p[1] - 5; z <= p[1] + 5; z++) {
            StringBuilder b = new StringBuilder("      ");
            for (int x = (int) p[0] - 6; x <= p[0] + 6; x++) {
               b.append(RingLine.way(x, z) > 3 ? "    . " : String.format("%6.2f", feet(x, z, RingLine.nearest(x, z))));
            }
            System.out.println(b);
         }
         for (int y = (int) MournersRing.bed(far) - 1; y < MournersRing.bed(far) + 4; y++) {
            System.out.println("      y " + y + ": " + at((int) p[0], y, (int) p[1]) + " | " + at((int) p[0] + 1, y, (int) p[1]) + " | " + at((int) p[0] - 2, y, (int) p[1]));
         }
         far += 3;
         start(far, seen, todo);
      }
      return stops;
   }

   private static void start(int i, Map<Long, Double> seen, ArrayDeque<int[]> todo) {
      int x = (int) Math.floor(RingLine.point(i)[0]), z = (int) Math.floor(RingLine.point(i)[1]);
      double f = feet(x, z, Math.floorMod(i, RingLine.length()));
      seen.put(BlockPos.asLong(x, 0, z), Double.isNaN(f) ? MournersRing.bed(i) + 1.5 : f);
      todo.add(new int[] {x, z});
   }

   private static double stones(int from) {
      int all = 0, stone = 0;
      Set<Long> once = new HashSet<>();
      for (int i = from; i < from + 12; i++) {
         double[] p = RingLine.point(i), q = RingLine.point(i + 1);
         for (double off = -3.5; off <= 3.5; off += 0.5) {
            int x = (int) Math.floor(p[0] - off * (q[1] - p[1])), z = (int) Math.floor(p[1] + off * (q[0] - p[0]));
            if (Terrain.trail(x, z) < 5) {
               return -1;
            }
            if (!once.add(BlockPos.asLong(x, 0, z))) {
               continue;
            }
            all++;
            for (int y = (int) MournersRing.bed(i) + 4; y > MournersRing.bed(i) - 3; y--) {
               BlockState b = at(x, y, z);
               if (!b.isAir()) {
                  String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath();
                  stone += name.contains("deepslate") || name.contains("diorite") || name.contains("andesite") || name.contains("tuff") || name.contains("blackstone") ? 1 : 0;
                  break;
               }
            }
         }
      }
      return stone / (double) all;
   }

   private static void piece(Camps.Sign s) {
      String what = s.kind() + "" + s.form() + " at " + s.x() + " " + s.z();
      int g = WasteRoads.ground(s.x(), s.z());
      if (s.kind() != 'W' && s.kind() != 'P' && !at(s.x(), g, s.z()).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
         rule(false, what + " stands on " + at(s.x(), g, s.z()));
      }
      if (s.kind() != 'S') {
         return;
      }
      int here = 0;
      for (Direction d : Direction.Plane.HORIZONTAL) {
         BlockPos p = new BlockPos(s.x() + d.getStepX(), g + 2, s.z() + d.getStepZ());
         if (at(p.getX(), p.getY(), p.getZ()).getBlock() instanceof WallSignBlock) {
            var tag = CHUNKS.get((long) (p.getX() >> 4) << 32 | p.getZ() >> 4 & 0xFFFFFFFFL).getBlockEntityNbt(p);
            ListTag lines = tag == null ? new ListTag() : tag.getCompound("front_text").getList("messages", 8);
            here += lines.size() == 4 && lines.getString(1).length() > 5 && lines.getString(3).length() > 5 ? 1 : 0;
         }
      }
      rule(here == s.boards().size(), what + ": " + here + " boards for " + s.boards());
   }
}
