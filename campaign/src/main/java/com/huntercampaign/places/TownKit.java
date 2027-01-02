package com.huntercampaign.places;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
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
import net.minecraft.world.level.block.LadderBlock;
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
 * Draws a place on paper first and puts it into the land in one go. Coordinates count from the town's middle; height 0 is the
 * ground block there. Everything by chance hangs on the coordinates, so the same place comes out every time.
 */
final class TownKit {
   interface Stuff {
      BlockState at(int x, int y, int z);
   }

   static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
   final ServerLevel level;
   final BlockPos o;
   final TownGround land;
   /** How many houses stand in it. */
   int roofs;
   /** Fires in the chimneys' heads. */
   final List<BlockPos> smoke = new ArrayList<>();
   /** Houses that could still be opened for somebody, the best first. */
   final List<TownHouse.Plan> spare = new ArrayList<>();
   /** Eye and aim inside the rooms, for pictures. */
   final List<double[]> rooms = new ArrayList<>();
   final Long2ObjectOpenHashMap<BlockState> plan = new Long2ObjectOpenHashMap<>();
   /** Columns cleared of everything natural from this height up. */
   private final Long2IntOpenHashMap open = new Long2IntOpenHashMap();
   /** Columns nothing may be planted on: streets, doors, yards. */
   private final Long2IntOpenHashMap kept = new Long2IntOpenHashMap();
   final Map<String, Spots.Spot> spots = new TreeMap<>();
   final Map<BlockPos, String[]> words = new java.util.LinkedHashMap<>();

   TownKit(ServerLevel level, BlockPos o) {
      this(level, o, TownGround.of(level));
   }

   TownKit(ServerLevel level, BlockPos o, TownGround land) {
      this.level = level;
      this.o = o;
      this.land = land;
   }

   static long key(int x, int y, int z) {
      return BlockPos.asLong(x, y, z);
   }

   // ---------------------------------------------------------------- the land

   /** The natural ground's top block. */
   int raw(int x, int z) {
      return this.land.height(this.level, this.o.getX() + x, this.o.getZ() + z) - this.o.getY();
   }

   /** The water's top block, or null. */
   Integer water(int x, int z) {
      Integer w = this.land.water(this.level, this.o.getX() + x, this.o.getZ() + z);
      // the raised land fills the pools and the shore's corners it runs over
      return w == null || lift(x, z) > 1.2 && this.g(x, z) > w - this.o.getY() ? null : w - this.o.getY();
   }

   private final Long2IntOpenHashMap graded = new Long2IntOpenHashMap();

   /** What the builders add to the land's height: the hill, and the slope the town lies on. */
   static double lift(double x, double z) {
      double slope = 5.0 * ramp(-34, 46, x) * (1 - ramp(56, 92, x)) * (1 - ramp(62, 112, Math.abs(z + 4)));
      // the gorge to the east stays as it is
      double gorge = ramp(8, 30, far(x, z, 62, 34, 100, 2, 142, -56));
      double d = Math.hypot((x - HILL_X) * 0.94, z - HILL_Z) / 62.0, hill = d >= 1 ? 0 : 26.0 * (1 - d * d) * (1 - d * d);
      return slope * gorge + hill + 1.2 * (slope > 0.5 ? noise(x, 9, z, 17) - 0.5 : 0) * gorge * ramp(16, 26, Math.hypot(x, z));
   }

   static final int HILL_X = 49, HILL_Z = 105;

   static double ramp(double from, double to, double at) {
      return smooth(Mth.clamp((at - from) / (to - from), 0.0, 1.0));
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

   private final Long2IntOpenHashMap plain = new Long2IntOpenHashMap();

   /** The land's height here without its holes and cracks. */
   private int sound(int x, int z) {
      int a = Math.floorDiv(x, 4) * 4, b = Math.floorDiv(z, 4) * 4;
      long key = key(a, 0, b);
      int known = this.plain.getOrDefault(key, Integer.MIN_VALUE);
      if (known == Integer.MIN_VALUE) {
         int[] all = new int[25];
         int n = 0;
         for (int i = -8; i <= 8; i += 4) {
            for (int j = -8; j <= 8; j += 4) {
               all[n++] = this.raw(a + i, b + j);
            }
         }
         java.util.Arrays.sort(all);
         known = all[16];
         this.plain.put(key, known);
      }
      return known;
   }

   /** Halves of a block: the ground smoothed over a few blocks round, with what the builders have raised. */
   int halves(int x, int z) {
      long key = key(x, 0, z);
      int known = this.graded.getOrDefault(key, Integer.MIN_VALUE);
      if (known == Integer.MIN_VALUE) {
         double sum = 0, of = 0;
         for (int a = -8; a <= 8; a += 4) {
            for (int b = -8; b <= 8; b += 4) {
               int c = Math.floorDiv(x + a, 4) * 4, e = Math.floorDiv(z + b, 4) * 4;
               double w = Math.max(0.0, 1 - Math.hypot(x - c - 2, z - e - 2) / 9.5);
               sum += w * this.sound(c, e);
               of += w;
            }
         }
         known = (int) Math.round((sum / of + lift(x, z)) * 2.0);
         this.graded.put(key, known);
      }
      return known;
   }

   /** Top block of the smoothed ground. */
   int g(int x, int z) {
      return Math.floorDiv(this.halves(x, z), 2);
   }

   void halves(int x, int z, int h) {
      this.graded.put(key(x, 0, z), h);
   }

   // ---------------------------------------------------------------- drawing

   /** Columns that belong to this drawing: the town and the road meet without either laying the other's stones anew. */
   interface Bounds {
      boolean has(int x, int z);
   }

   Bounds bounds = (x, z) -> true;

   void set(int x, int y, int z, BlockState s) {
      if (!this.bounds.has(x, z)) {
         return;
      }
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

   /** Only where nothing is drawn yet. */
   void soft(int x, int y, int z, BlockState s) {
      if (this.free(x, y, z)) {
         this.set(x, y, z, s);
      }
   }

   void clear(int x, int z, int from) {
      if (!this.bounds.has(x, z)) {
         return;
      }
      long key = key(x, 0, z);
      this.open.put(key, Math.min(from, this.open.getOrDefault(key, 999)));
   }

   void keep(int x, int z) {
      this.kept.put(key(x, 0, z), 1);
   }

   boolean kept(int x, int z) {
      return this.kept.containsKey(key(x, 0, z));
   }

   /** From the natural ground (two blocks into it) up to and including top. */
   void foot(int x, int z, int top, Stuff s) {
      for (int y = Math.min(this.raw(x, z), this.g(x, z)) - 2; y <= top; y++) {
         this.set(x, y, z, s);
      }
   }

   void sign(int x, int y, int z, BlockState s, String... lines) {
      this.set(x, y, z, s);
      this.words.put(new BlockPos(x, y, z), lines);
   }

   void spot(String name, double x, double y, double z, float yaw) {
      this.spots.put(name, new Spots.Spot(new Vec3(x, y, z), yaw));
   }

   // ---------------------------------------------------------------- chance

   static long hash(int x, int y, int z) {
      long h = x * 73428767L ^ y * 912931L ^ z * 42317861L;
      h = (h ^ h >>> 15) * 0x2545F4914F6CDD1DL;
      h = (h ^ h >>> 29) * 0x9E3779B97F4A7C15L;
      return h ^ h >>> 32;
   }

   static double chance(int x, int y, int z) {
      return (hash(x, y, z) >>> 12 & 0xFFFFFF) / (double) 0x1000000;
   }

   /** Soft patches of this size, 0 to 1. */
   static double noise(double x, double y, double z, double size) {
      double a = x / size, b = y / size, c = z / size;
      int i = Mth.floor(a), j = Mth.floor(b), k = Mth.floor(c);
      double u = smooth(a - i), v = smooth(b - j), w = smooth(c - k);
      double s = 0;
      for (int n = 0; n < 8; n++) {
         int di = n & 1, dj = n >> 1 & 1, dk = n >> 2;
         s += chance(i + di, j + dj + 77, k + dk) * (di == 0 ? 1 - u : u) * (dj == 0 ? 1 - v : v) * (dk == 0 ? 1 - w : w);
      }
      return s;
   }

   private static double smooth(double t) {
      return t * t * (3 - 2 * t);
   }

   /** One of these, in patches with single blocks scattered between. */
   static Stuff mix(Block... blocks) {
      return (x, y, z) -> {
         double n = noise(x, y, z, 3.2) * 0.65 + chance(x, y, z) * 0.35;
         return blocks[Math.min(blocks.length - 1, (int) (Mth.clamp((n - 0.2) / 0.6, 0.0, 0.999) * blocks.length))].defaultBlockState();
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

   static BlockState ladder(Direction out) {
      return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, out);
   }

   // ---------------------------------------------------------------- into the land

   /** Trees whose trunk stands on cleared columns go whole, also where they hang over the edge. */
   private void fell() {
      int x0 = 9999, x1 = -9999, z0 = 9999, z1 = -9999;
      List<BlockPos> gone = new ArrayList<>();
      for (long key : this.open.keySet()) {
         int x = BlockPos.getX(key), z = BlockPos.getZ(key);
         x0 = Math.min(x0, x);
         x1 = Math.max(x1, x);
         z0 = Math.min(z0, z);
         z1 = Math.max(z1, z);
      }
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (long key : this.open.keySet()) {
         int x = this.o.getX() + BlockPos.getX(key), z = this.o.getZ() + BlockPos.getZ(key), from = this.o.getY() + this.open.get(key);
         for (int y = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z); y >= from; y--) {
            BlockState s = this.level.getBlockState(p.set(x, y, z));
            if (s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES)) {
               this.level.setBlock(p, AIR, QUIET);
               if (s.is(BlockTags.LOGS)) {
                  gone.add(p.immutable());
               }
            }
         }
      }
      it.unimi.dsi.fastutil.longs.LongOpenHashSet seen = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
      // leaves and branches round the felled trunks that no other trunk holds
      for (BlockPos log : gone) {
         for (BlockPos q : BlockPos.betweenClosed(log.offset(-5, -3, -5), log.offset(5, 6, 5))) {
            long at = q.asLong();
            if (this.open.containsKey(key(q.getX() - this.o.getX(), 0, q.getZ() - this.o.getZ())) || !seen.add(at)) {
               continue;
            }
            BlockState s = this.level.getBlockState(q);
            if (s.is(BlockTags.LEAVES) && !this.held(q)) {
               this.level.setBlock(q, AIR, QUIET);
            }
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

   /** All of it; with skip, all but those blocks (the post house, once it is the player's). */
   /** Remembers which chimneys smoke. */
   void kindle() {
      this.land.smoke = this.smoke.stream().mapToLong(p -> p.offset(this.o).asLong()).toArray();
      this.land.setDirty();
   }

   void place(String name, java.util.function.LongPredicate skip) {
      if (this.land.cleared.add(name)) {
         this.fell();
         this.land.setDirty();
      }
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (long key : this.open.keySet()) {
         int x = BlockPos.getX(key), z = BlockPos.getZ(key), from = this.open.get(key);
         int top = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, this.o.getX() + x, this.o.getZ() + z) - this.o.getY();
         for (int y = top; y >= from; y--) {
            if (!this.plan.containsKey(key(x, y, z)) && (skip == null || !skip.test(key(x, y, z)))) {
               p.set(this.o.getX() + x, this.o.getY() + y, this.o.getZ() + z);
               if (!this.level.getBlockState(p).isAir()) {
                  this.level.setBlock(p, AIR, QUIET);
               }
            }
         }
      }
      this.put(this.plan, skip);
      this.spots.forEach((spot, s) -> Spots.set(this.level, spot, s.at().add(this.o.getX(), this.o.getY(), this.o.getZ()), s.yaw()));
   }

   // ---------------------------------------------------------------- what the player has changed

   private static boolean grows(BlockState s) {
      return s.isAir() || s.canBeReplaced() || s.getBlock() instanceof net.minecraft.world.level.block.BushBlock || s.getBlock() instanceof net.minecraft.world.level.block.VineBlock || s.is(BlockTags.LEAVES)
         || s.is(BlockTags.DIRT) || s.is(Blocks.DIRT_PATH) || s.is(Blocks.SNOW) || !s.getFluidState().isEmpty();
   }

   /** Something stands here that neither this drawing nor the weather has put there, or a chest of the drawing has something in it. */
   boolean foreign(long key) {
      BlockPos p = this.o.offset(BlockPos.getX(key), BlockPos.getY(key), BlockPos.getZ(key));
      BlockState is = this.level.getBlockState(p), was = this.plan.get(key);
      if (is.hasBlockEntity() && this.level.getBlockEntity(p) instanceof net.minecraft.world.Container box && !box.isEmpty()) {
         return true;
      }
      return !grows(is) && (was == null ? BlockPos.getY(key) > this.g(BlockPos.getX(key), BlockPos.getZ(key)) : was.getBlock() != is.getBlock());
   }

   /** The player has moved in, or taken it apart. */
   boolean claimed(TownHouse.Plan house) {
      int r = Math.max(house.w(), house.d()) + 2, f = this.g(house.x(), house.z()), broken = 0;
      for (int x = house.x() - r; x <= house.x() + r; x++) {
         for (int z = house.z() - r; z <= house.z() + r; z++) {
            for (int y = f - 2; y <= f + 4 * house.floors() + 6; y++) {
               long key = key(x, y, z);
               if (this.foreign(key)) {
                  return true;
               }
               BlockState was = this.plan.get(key);
               if (was != null && !grows(was) && this.level.getBlockState(this.o.offset(x, y, z)).isAir() && ++broken > 8) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   /** Only what is not as it was drawn before. */
   void change(TownKit before, java.util.function.LongPredicate skip) {
      before.spots.keySet().stream().filter(one -> one.startsWith("town.home.") && !this.spots.containsKey(one)).forEach(one -> Spots.drop(this.level, one));
      Long2ObjectOpenHashMap<BlockState> changed = new Long2ObjectOpenHashMap<>();
      this.plan.forEach((key, s) -> {
         if (before.plan.get((long) key) != s) {
            changed.put((long) key, s);
         }
      });
      before.plan.forEach((key, s) -> {
         if (!this.plan.containsKey((long) key)) {
            changed.put((long) key, AIR);
         }
      });
      this.put(changed, skip);
      this.spots.forEach((spot, s) -> Spots.set(this.level, spot, s.at().add(this.o.getX(), this.o.getY(), this.o.getZ()), s.yaw()));
   }

   private static boolean joins(BlockState s) {
      return s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock || s.getBlock() instanceof StairBlock;
   }

   private void put(Long2ObjectOpenHashMap<BlockState> blocks, java.util.function.LongPredicate skip) {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      long[] keys = blocks.keySet().toLongArray();
      // from the bottom up, so that what stands on something finds it there
      java.util.Arrays.sort(keys);
      java.util.List<Long> order = new ArrayList<>(keys.length);
      for (long key : keys) {
         order.add(key);
      }
      order.sort(java.util.Comparator.comparingInt(BlockPos::getY));
      List<BlockPos> shaped = new ArrayList<>();
      for (long key : order) {
         if (skip != null && skip.test(key)) {
            continue;
         }
         BlockState s = blocks.get(key);
         p.set(this.o.getX() + BlockPos.getX(key), this.o.getY() + BlockPos.getY(key), this.o.getZ() + BlockPos.getZ(key));
         if (this.level.getBlockState(p) != s) {
            net.minecraft.world.Clearable.tryClear(this.level.getBlockEntity(p));
            this.level.setBlock(p, s, QUIET);
         }
         if (joins(s)) {
            shaped.add(p.immutable());
         }
      }
      // what stands beside a change may have to join on anew, and what stands beside that
      it.unimi.dsi.fastutil.longs.LongOpenHashSet near = new it.unimi.dsi.fastutil.longs.LongOpenHashSet(keys);
      for (int ring = 0; ring < 2; ring++) {
         for (long key : near.toLongArray()) {
            for (Direction way : Direction.values()) {
               long next = BlockPos.offset(key, way);
               BlockState s = near.contains(next) ? null : this.plan.get(next);
               if (s != null && (skip == null || !skip.test(next)) && near.add(next) && joins(s)) {
                  shaped.add(BlockPos.of(next).offset(this.o));
               }
            }
         }
      }
      // stairs turn their corners first, for what fences and panes hold on to depends on that; then those, from below, twice because walls lean on walls
      shaped.sort(java.util.Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparing(java.util.Comparator.naturalOrder()));
      for (int pass = 0; pass < 3; pass++) {
         for (BlockPos at : shaped) {
            BlockState s = this.level.getBlockState(at);
            if (s.getBlock() instanceof StairBlock != (pass == 0) || !joins(s)) {
               continue;
            }
            BlockState to = Block.updateFromNeighbourShapes(s, this.level, at);
            if (to != s && !to.isAir()) {
               this.level.setBlock(at, to, QUIET);
            }
         }
      }
      this.words.forEach((at, lines) -> {
         if (blocks.containsKey(at.asLong()) && this.level.getBlockEntity(at.offset(this.o)) instanceof SignBlockEntity sign) {
            SignText text = new SignText().setColor(blocks.get(at.asLong()).is(Blocks.BIRCH_WALL_SIGN) ? net.minecraft.world.item.DyeColor.BLACK : net.minecraft.world.item.DyeColor.WHITE); // dark on light wood
            for (int n = 0; n < Math.min(4, lines.length); n++) {
               text = text.setMessage(n, Component.literal(lines[n]));
            }
            SignText done = text;
            sign.updateText(old -> done, true);
            sign.setWaxed(true);
            sign.setChanged();
         }
      });
   }
}
