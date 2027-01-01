package com.huntercampaign.chapters;

import com.huntercampaign.places.Spots;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Draws a place of chapter 2 on paper and puts it into the land in one go. Coordinates count from the place's middle; height 0 is
 * the top block of its ground. Chance hangs on the coordinates alone, so it comes out the same every time.
 */
final class Chapter2Kit {
   /** Into so many pieces the felling is cut; what is not needed does nothing. */
   private static final int SLICES = 120;

   interface Stuff {
      BlockState at(int x, int y, int z);
   }

   /** How high the top block lies here once the builders have been. */
   interface Shape {
      int at(int x, int z, int natural);
   }

   static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
   final ServerLevel level;
   final BlockPos o;
   final String name;
   private final Chapter2Ground land;
   final Shape shape;
   final Long2ObjectOpenHashMap<BlockState> plan = new Long2ObjectOpenHashMap<>();
   private final Long2IntOpenHashMap open = new Long2IntOpenHashMap();
   private final LongOpenHashSet kept = new LongOpenHashSet();
   final Map<String, Spots.Spot> spots = new TreeMap<>();
   private final Map<BlockPos, String[]> words = new LinkedHashMap<>();

   Chapter2Kit(ServerLevel level, String name, BlockPos middle, Shape shape) {
      this.level = level;
      this.name = name;
      this.land = Chapter2Ground.of(level);
      this.shape = shape;
      Long known = this.land.middles.get(name);
      if (known == null) {
         int[] all = new int[49];
         for (int i = 0; i < 49; i++) {
            all[i] = this.land.height(level, middle.getX() + (i % 7 - 3) * 6, middle.getZ() + (i / 7 - 3) * 5);
         }
         java.util.Arrays.sort(all);
         known = new BlockPos(middle.getX(), all[24], middle.getZ()).asLong();
         this.land.middles.put(name, known);
         this.land.setDirty();
      }
      this.o = BlockPos.of(known);
   }

   static long key(int x, int y, int z) {
      return BlockPos.asLong(x, y, z);
   }

   // ---------------------------------------------------------------- the land

   int raw(int x, int z) {
      return this.land.height(this.level, this.o.getX() + x, this.o.getZ() + z) - this.o.getY();
   }

   /** The top of the water here; only where it is wet. */
   int water(int x, int z) {
      return this.land.water(this.level, this.o.getX() + x, this.o.getZ() + z) - this.o.getY();
   }

   boolean wet(int x, int z) {
      return this.land.wet(this.level, this.o.getX() + x, this.o.getZ() + z);
   }

   private final Long2IntOpenHashMap graded = new Long2IntOpenHashMap();

   /** The natural ground smoothed over a few blocks, then as the builders have shaped it. */
   int g(int x, int z) {
      long key = key(x, 0, z);
      int known = this.graded.getOrDefault(key, Integer.MIN_VALUE);
      if (known == Integer.MIN_VALUE) {
         double sum = 0.0;
         for (int a = -2; a <= 2; a++) {
            for (int b = -2; b <= 2; b++) {
               sum += this.raw(x + a * 2, z + b * 2);
            }
         }
         known = this.shape.at(x, z, (int)Math.round(sum / 25.0));
         for (int a = -2; a <= 2; a++) { // never lower than the water beside it, or that runs out over it
            for (int b = -2; b <= 2; b++) {
               if (this.wet(x + a, z + b)) {
                  known = Math.max(known, this.land.water(this.level, this.o.getX() + x + a, this.o.getZ() + z + b) - this.o.getY());
               }
            }
         }
         this.graded.put(key, known);
      }
      return known;
   }

   /** One column laid anew: grass on earth, whatever stood on it gone. */
   void ground(int x, int z) {
      int g = this.g(x, z), raw = this.raw(x, z);
      for (int y = Math.min(raw - 1, g - 4); y < g; y++) {
         this.set(x, y, z, y < g - 3 ? Blocks.STONE : Blocks.DIRT);
      }
      this.set(x, g, z, Blocks.GRASS_BLOCK);
      this.clear(x, z, g + 1);
   }

   // ---------------------------------------------------------------- drawing

   void set(int x, int y, int z, BlockState s) {
      this.plan.put(key(x, y, z), s);
   }

   void set(int x, int y, int z, Block b) {
      this.set(x, y, z, b.defaultBlockState());
   }

   void set(int x, int y, int z, Stuff s) {
      this.set(x, y, z, s.at(x, y, z));
   }

   BlockState get(int x, int y, int z) {
      return this.plan.get(key(x, y, z));
   }

   boolean free(int x, int y, int z) {
      BlockState s = this.get(x, y, z);
      return s == null || s.isAir();
   }

   void soft(int x, int y, int z, BlockState s) {
      if (this.free(x, y, z)) {
         this.set(x, y, z, s);
      }
   }

   void clear(int x, int z, int from) {
      long key = key(x, 0, z);
      this.open.put(key, Math.min(from, this.open.getOrDefault(key, 999)));
   }

   void keep(int x, int z) {
      this.kept.add(key(x, 0, z));
   }

   boolean kept(int x, int z) {
      return this.kept.contains(key(x, 0, z));
   }

   void sign(int x, int y, int z, BlockState s, String... lines) {
      this.set(x, y, z, s);
      this.words.put(new BlockPos(x, y, z), lines);
   }

   /** The middle of this column, feet on height y. */
   void spot(String name, int x, double y, int z, float yaw) {
      this.spots.put(name, new Spots.Spot(new Vec3(x + 0.5, y, z + 0.5), yaw));
   }

   // ---------------------------------------------------------------- chance

   static double chance(int x, int y, int z) {
      long h = x * 73428767L ^ y * 912931L ^ z * 42317861L ^ 0x51L;
      h = (h ^ h >>> 15) * 0x2545F4914F6CDD1DL;
      h = (h ^ h >>> 29) * 0x9E3779B97F4A7C15L;
      return ((h ^ h >>> 32) >>> 12 & 0xFFFFFF) / (double)0x1000000;
   }

   static double noise(double x, double y, double z, double size) {
      double a = x / size, b = y / size, c = z / size;
      int i = Mth.floor(a), j = Mth.floor(b), k = Mth.floor(c);
      double u = smooth(a - i), v = smooth(b - j), w = smooth(c - k), s = 0.0;
      for (int n = 0; n < 8; n++) {
         int di = n & 1, dj = n >> 1 & 1, dk = n >> 2;
         s += chance(i + di, j + dj + 77, k + dk) * (di == 0 ? 1 - u : u) * (dj == 0 ? 1 - v : v) * (dk == 0 ? 1 - w : w);
      }
      return s;
   }

   static double smooth(double t) {
      t = Mth.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   static double ramp(double from, double to, double at) {
      return smooth((at - from) / (to - from));
   }

   /** How far from a line of points. */
   static double far(double x, double z, double... line) {
      double best = 1e9;
      for (int i = 0; i + 3 < line.length; i += 2) {
         double ax = line[i], az = line[i + 1], bx = line[i + 2] - ax, bz = line[i + 3] - az;
         double t = Mth.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz), 0.0, 1.0);
         best = Math.min(best, Math.hypot(x - ax - t * bx, z - az - t * bz));
      }
      return best;
   }

   static Stuff mix(Block... blocks) {
      return (x, y, z) -> {
         double n = noise(x, y, z, 3.2) * 0.65 + chance(x, y, z) * 0.35;
         return blocks[Math.min(blocks.length - 1, (int)(Mth.clamp((n - 0.2) / 0.6, 0.0, 0.999) * blocks.length))].defaultBlockState();
      };
   }

   // ---------------------------------------------------------------- shapes of blocks

   static BlockState log(Block b, Direction.Axis axis) {
      return b.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   /** Rises towards this side. */
   static BlockState stair(Block b, Direction up) {
      return b.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   static BlockState under(Block b, Direction full) {
      return stair(b, full).setValue(StairBlock.HALF, Half.TOP);
   }

   static BlockState slab(Block b, boolean top) {
      return b.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   /** Open, lying against the block on the other side of where it looks. */
   static BlockState flap(Block b, Direction out) {
      return b.defaultBlockState().setValue(TrapDoorBlock.FACING, out).setValue(TrapDoorBlock.OPEN, true);
   }

   static BlockState lid(Block b, Direction out, boolean top) {
      return b.defaultBlockState().setValue(TrapDoorBlock.FACING, out).setValue(TrapDoorBlock.HALF, top ? Half.TOP : Half.BOTTOM);
   }

   // ---------------------------------------------------------------- into the land

   /** Trees whose trunk stands on cleared columns go whole, also where they hang over the edge. */
   private void fell(List<Runnable> jobs, java.util.TreeMap<Long, List<Long>> opened) {
      List<BlockPos> gone = new ArrayList<>();
      for (List<Long> keys : opened.values()) {
         jobs.add(() -> {
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (long key : keys) {
               int x = this.o.getX() + BlockPos.getX(key), z = this.o.getZ() + BlockPos.getZ(key), from = this.o.getY() + this.open.get(key);
               for (int y = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z); y >= from; y--) {
                  if (this.level.getBlockState(p.set(x, y, z)).is(BlockTags.LOGS)) {
                     gone.add(p.immutable());
                     this.level.setBlock(p, AIR, QUIET);
                  }
               }
            }
            // and everything that hangs on them: savanna trees lean far out
            for (int i = gone.size() - 1; i < gone.size() && i >= 0; i++) {
               this.hangs(gone, i);
            }
         });
      }
      // what the first look from each chunk left: every felled log is looked round once more, a few at a time
      int[] at = {0};
      LongOpenHashSet seen = new LongOpenHashSet();
      for (int n = 0; n < SLICES; n++) {
         jobs.add(() -> {
            int to = Math.min(gone.size(), at[0] + 200);
            for (; at[0] < to; at[0]++) {
               this.hangs(gone, at[0]);
            }
         });
      }
      int[] leaf = {0};
      for (int n = 0; n < SLICES; n++) {
         jobs.add(() -> {
            int to = Math.min(gone.size(), leaf[0] + 30);
            for (; leaf[0] < to; leaf[0]++) {
               BlockPos log = gone.get(leaf[0]);
               for (BlockPos q : BlockPos.betweenClosed(log.offset(-5, -3, -5), log.offset(5, 6, 5))) {
                  if (seen.add(q.asLong()) && this.level.isLoaded(q) && this.level.getBlockState(q).is(BlockTags.LEAVES) && !this.held(q)) {
                     this.level.setBlock(q, AIR, QUIET);
                  }
               }
            }
         });
      }
   }

   private void hangs(List<BlockPos> gone, int i) {
      BlockPos at = gone.get(i);
      for (BlockPos q : BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1, 1, 1))) {
         if (gone.size() < 20000 && this.level.isLoaded(q) && this.level.getBlockState(q).is(BlockTags.LOGS)) {
            gone.add(q.immutable());
            this.level.setBlock(q, AIR, QUIET);
         }
      }
   }

   private boolean held(BlockPos leaf) {
      for (BlockPos q : BlockPos.betweenClosed(leaf.offset(-3, -3, -3), leaf.offset(3, 2, 3))) {
         if (this.level.getBlockState(q).is(BlockTags.LOGS)) {
            return true;
         }
      }
      return false;
   }

   void place() {
      this.jobs().forEach(Runnable::run);
   }

   /** What there is to do in the land, in small pieces and in this order; none of them takes long once the chunks are there. */
   List<Runnable> jobs() {
      List<Runnable> jobs = new ArrayList<>();
      // by chunk of the world, so that one piece of work stays in one chunk
      java.util.TreeMap<Long, List<Long>> opened = new java.util.TreeMap<>(), planned = new java.util.TreeMap<>();
      for (long key : this.open.keySet()) {
         opened.computeIfAbsent(this.home(key), c -> new ArrayList<>()).add(key);
      }
      for (long key : this.plan.keySet()) {
         planned.computeIfAbsent(this.home(key), c -> new ArrayList<>()).add(key);
      }
      if (!this.land.cleared.contains(this.name)) {
         this.fell(jobs, opened);
         jobs.add(() -> {
            this.land.cleared.add(this.name);
            this.land.setDirty();
         });
      }
      for (List<Long> keys : opened.values()) {
         for (int i = 0; i < keys.size(); i += 64) {
            List<Long> some = keys.subList(i, Math.min(i + 64, keys.size()));
            jobs.add(() -> some.forEach(this::empty));
         }
      }
      List<BlockPos> shaped = new ArrayList<>();
      for (List<Long> keys : planned.values()) {
         keys.sort(java.util.Comparator.<Long>comparingInt(BlockPos::getY).thenComparing(java.util.Comparator.naturalOrder()));
         for (int i = 0; i < keys.size(); i += 400) {
            List<Long> some = keys.subList(i, Math.min(i + 400, keys.size()));
            jobs.add(() -> some.forEach(this::put));
         }
         for (long key : keys) {
            if (joins(this.plan.get(key))) {
               shaped.add(new BlockPos(this.o.getX() + BlockPos.getX(key), this.o.getY() + BlockPos.getY(key), this.o.getZ() + BlockPos.getZ(key)));
            }
         }
      }
      // stairs turn their corners first, for what fences and panes hold on to depends on that
      for (int pass = 0; pass < 3; pass++) {
         boolean first = pass == 0;
         for (int i = 0; i < shaped.size(); i += 300) {
            List<BlockPos> some = shaped.subList(i, Math.min(i + 300, shaped.size()));
            jobs.add(() -> some.forEach(at -> this.join(at, first)));
         }
      }
      jobs.add(this::names);
      return jobs;
   }

   private long home(long key) {
      return net.minecraft.world.level.ChunkPos.asLong(this.o.getX() + BlockPos.getX(key) >> 4, this.o.getZ() + BlockPos.getZ(key) >> 4);
   }

   private void empty(long key) {
      int x = BlockPos.getX(key), z = BlockPos.getZ(key), from = this.open.get(key);
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int y = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, this.o.getX() + x, this.o.getZ() + z) - this.o.getY(); y >= from; y--) {
         if (!this.plan.containsKey(key(x, y, z))) {
            p.set(this.o.getX() + x, this.o.getY() + y, this.o.getZ() + z);
            if (!this.level.getBlockState(p).isAir()) {
               this.level.setBlock(p, AIR, QUIET);
            }
         }
      }
   }

   private void put(long key) {
      BlockState s = this.plan.get(key);
      BlockPos p = new BlockPos(this.o.getX() + BlockPos.getX(key), this.o.getY() + BlockPos.getY(key), this.o.getZ() + BlockPos.getZ(key));
      if (this.level.getBlockState(p) != s) {
         net.minecraft.world.Clearable.tryClear(this.level.getBlockEntity(p));
         this.level.setBlock(p, s, QUIET);
      }
   }

   private void join(BlockPos at, boolean stairs) {
      BlockState s = this.level.getBlockState(at);
      if (s.getBlock() instanceof StairBlock != stairs || !joins(s)) {
         return;
      }
      BlockState to = Block.updateFromNeighbourShapes(s, this.level, at);
      if (to != s && !to.isAir()) {
         this.level.setBlock(at, to, QUIET);
      }
   }

   private void names() {
      this.words.forEach((at, lines) -> {
         if (this.level.getBlockEntity(at.offset(this.o)) instanceof SignBlockEntity sign) {
            SignText text = new SignText();
            for (int n = 0; n < Math.min(4, lines.length); n++) {
               text = text.setMessage(n, Component.literal(lines[n]));
            }
            SignText done = text;
            sign.updateText(old -> done, true);
            sign.setWaxed(true);
            sign.setChanged();
         }
      });
      this.spots.forEach((spot, s) -> Spots.set(this.level, spot, s.at().add(this.o.getX(), this.o.getY(), this.o.getZ()), s.yaw()));
   }

   private static boolean joins(BlockState s) {
      return s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock || s.getBlock() instanceof StairBlock;
   }
}
