package com.huntercampaign.chapters;

import com.huntercampaign.places.Spots;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the camp on paper and puts it into the land in one go. Coordinates count from where the causeway leaves the shore: x goes
 * in, towards the fog, height 0 is the ground's top block there. All chance hangs on the coordinates: the same camp every time.
 */
final class Chapter5Kit {
   interface Stuff {
      BlockState at(int x, int y, int z);
   }

   static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
   final ServerLevel level;
   final BlockPos o;
   final Map<BlockPos, BlockState> plan = new HashMap<>();
   /** Columns cleared of everything from this height up, unless drawn. */
   final Map<Long, Integer> open = new HashMap<>();
   final Map<String, Spots.Spot> spots = new TreeMap<>();
   private final Map<BlockPos, String[]> words = new HashMap<>();
   private final Map<Long, Integer> natural = new HashMap<>();

   Chapter5Kit(ServerLevel level, BlockPos o) {
      this.level = level;
      this.o = o;
   }

   /** The land's own top block before anything was built, remembered with the world so that a second building finds the same. */
   int raw(int x, int z) {
      return this.natural.computeIfAbsent(column(x, z), key -> Chapter5Ground.of(this.level).height(this.level, this.o.getX() + x, this.o.getZ() + z)) - this.o.getY();
   }

   static long column(int x, int z) {
      return (long)x << 32 | z & 0xFFFFFFFFL;
   }

   void set(int x, int y, int z, BlockState s) {
      this.plan.put(new BlockPos(x, y, z), s);
   }

   void set(int x, int y, int z, Block b) {
      this.set(x, y, z, b.defaultBlockState());
   }

   void set(int x, int y, int z, Stuff s) {
      this.set(x, y, z, s.at(x, y, z));
   }

   /** Only where nothing is drawn yet. */
   void soft(int x, int y, int z, BlockState s) {
      this.plan.putIfAbsent(new BlockPos(x, y, z), s);
   }

   BlockState get(int x, int y, int z) {
      return this.plan.get(new BlockPos(x, y, z));
   }

   boolean free(int x, int y, int z) {
      BlockState s = this.get(x, y, z);
      return s == null || s.isAir();
   }

   void clear(int x, int z, int from) {
      this.open.merge(column(x, z), from, Math::min);
   }

   void sign(int x, int y, int z, BlockState s, String... lines) {
      this.set(x, y, z, s);
      this.words.put(new BlockPos(x, y, z), lines);
   }

   void spot(String name, double x, double y, double z, double yaw) {
      this.spots.put("c5." + name, new Spots.Spot(new Vec3(x, y, z), (float)yaw));
   }

   // ---------------------------------------------------------------- chance

   static long hash(int x, int y, int z) {
      long h = x * 73428767L ^ y * 912931L ^ z * 42317861L ^ 0x5C5;
      h = (h ^ h >>> 15) * 0x2545F4914F6CDD1DL;
      h = (h ^ h >>> 29) * 0x9E3779B97F4A7C15L;
      return h ^ h >>> 32;
   }

   static double chance(int x, int y, int z) {
      return (hash(x, y, z) >>> 12 & 0xFFFFFF) / (double)0x1000000;
   }

   static double smooth(double t) {
      t = Mth.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   static double ramp(double from, double to, double at) {
      return smooth((at - from) / (to - from));
   }

   static double noise(double x, double z, double size) {
      double a = x / size, c = z / size;
      int i = Mth.floor(a), k = Mth.floor(c);
      double u = smooth(a - i), w = smooth(c - k);
      return Mth.lerp(w, Mth.lerp(u, chance(i, 77, k), chance(i + 1, 77, k)), Mth.lerp(u, chance(i, 77, k + 1), chance(i + 1, 77, k + 1)));
   }

   static Stuff mix(Block... blocks) {
      return (x, y, z) -> {
         double n = noise(x + y * 3.1, z - y * 2.3, 3.2) * 0.62 + chance(x, y, z) * 0.38;
         return blocks[(int)(Mth.clamp((n - 0.2) / 0.6, 0.0, 0.999) * blocks.length)].defaultBlockState();
      };
   }

   // ---------------------------------------------------------------- shapes

   static BlockState log(Block b, Direction.Axis axis) {
      return b.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   /** Rises towards this side. */
   static BlockState stair(Block b, Direction up) {
      return b.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   static BlockState under(Block b, Direction up) {
      return stair(b, up).setValue(StairBlock.HALF, Half.TOP);
   }

   static BlockState slab(Block b, boolean top) {
      return b.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   /** Standing open against the block behind it. */
   static BlockState flap(Block b, Direction out) {
      return b.defaultBlockState().setValue(TrapDoorBlock.FACING, out).setValue(TrapDoorBlock.OPEN, true);
   }

   static BlockState lid(Block b, boolean top) {
      return b.defaultBlockState().setValue(TrapDoorBlock.HALF, top ? Half.TOP : Half.BOTTOM);
   }

   static BlockState hanging(Block lantern) {
      return lantern.defaultBlockState().setValue(BlockStateProperties.HANGING, true);
   }

   static BlockState faced(Block b, Direction to) {
      return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, to);
   }

   // ---------------------------------------------------------------- into the land

   private static boolean joins(BlockState s) {
      return s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock || s.getBlock() instanceof StairBlock;
   }

   void place() {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      this.open.forEach((key, from) -> {
         int x = (int)(key >> 32), z = (int)(long)key;
         int top = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, this.o.getX() + x, this.o.getZ() + z) - this.o.getY();
         for (int y = Math.max(top, 12); y >= from; y--) {
            if (!this.plan.containsKey(new BlockPos(x, y, z))) {
               p.set(this.o.getX() + x, this.o.getY() + y, this.o.getZ() + z);
               if (!this.level.getBlockState(p).isAir()) {
                  this.level.setBlock(p, AIR, QUIET);
               }
            }
         }
      });
      this.lone();
      List<BlockPos> order = new ArrayList<>(this.plan.keySet());
      order.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparing(Comparator.naturalOrder()));
      List<BlockPos> shaped = new ArrayList<>();
      for (BlockPos at : order) {
         BlockState s = this.plan.get(at);
         BlockPos to = at.offset(this.o);
         if (this.level.getBlockState(to) != s) {
            net.minecraft.world.Clearable.tryClear(this.level.getBlockEntity(to));
            this.level.setBlock(to, s, QUIET);
         }
         if (joins(s)) {
            shaped.add(to);
         }
      }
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
         if (this.level.getBlockEntity(at.offset(this.o)) instanceof SignBlockEntity sign) {
            SignText text = new SignText().setColor(net.minecraft.world.item.DyeColor.BLACK);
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

   /** Leaves over the edge that no trunk holds any more. */
   private void lone() {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      java.util.Set<Long> edge = new java.util.HashSet<>();
      for (long key : this.open.keySet()) {
         int x = (int)(key >> 32), z = (int)key;
         for (int i = -5; i <= 5; i++) {
            for (int k = -5; k <= 5; k++) {
               if (!this.open.containsKey(column(x + i, z + k))) {
                  edge.add(column(x + i, z + k));
               }
            }
         }
      }
      for (long key : edge) {
         int x = this.o.getX() + (int)(key >> 32), z = this.o.getZ() + (int)key;
         int top = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), low = this.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
         for (int y = top; y >= low - 1; y--) {
            BlockState s = this.level.getBlockState(p.set(x, y, z));
            if (s.is(BlockTags.LEAVES) && !this.held(p)) {
               this.level.setBlock(p, AIR, QUIET);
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
}
