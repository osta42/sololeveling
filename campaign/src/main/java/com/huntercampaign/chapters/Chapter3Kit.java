package com.huntercampaign.chapters;

import com.huntercampaign.places.Spots;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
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

/** Madder on paper, before it goes into the land in one go; the same coordinates always give the same place. Height 0 is the square. */
final class Chapter3Kit {
   interface Stuff {
      BlockState at(int x, int y, int z);
   }

   static final BlockState AIR = Blocks.AIR.defaultBlockState();
   static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
   final ServerLevel level;
   final BlockPos o;
   final Long2ObjectOpenHashMap<BlockState> plan = new Long2ObjectOpenHashMap<>();
   private final Long2IntOpenHashMap open = new Long2IntOpenHashMap();
   final Map<String, Spots.Spot> spots = new TreeMap<>();
   private final Map<BlockPos, String[]> words = new TreeMap<>();
   /** What hangs there, and the columns under it that are to stay free. */
   final List<Chapter3Cloth.Spec> cloths = new ArrayList<>();
   final LongOpenHashSet under = new LongOpenHashSet();

   Chapter3Kit(ServerLevel level, BlockPos o) {
      this.level = level;
      this.o = o;
   }

   static long key(int x, int y, int z) {
      return BlockPos.asLong(x, y, z);
   }

   int raw(int x, int z) {
      return Chapter3Ground.of(this.level).height(this.level, this.o.getX() + x, this.o.getZ() + z) - this.o.getY();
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

   void fill(int x0, int y0, int z0, int x1, int y1, int z1, Stuff s) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
               this.set(x, y, z, s.at(x, y, z));
            }
         }
      }
   }

   void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
      this.fill(x0, y0, z0, x1, y1, z1, (x, y, z) -> s);
   }

   void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
      this.fill(x0, y0, z0, x1, y1, z1, b.defaultBlockState());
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

   /** Everything natural from this height up goes. */
   void clear(int x, int z, int from) {
      long key = key(x, 0, z);
      this.open.put(key, Math.min(from, this.open.getOrDefault(key, 999)));
   }

   void sign(int x, int y, int z, BlockState s, String... lines) {
      this.set(x, y, z, s);
      this.words.put(new BlockPos(x, y, z), lines);
   }

   void spot(String name, double x, double y, double z, float yaw) {
      this.spots.put("madder." + name, new Spots.Spot(new Vec3(x, y, z), yaw));
   }

   // ---------------------------------------------------------------- chance

   static double chance(int x, int y, int z) {
      long h = x * 73428767L ^ y * 912931L ^ z * 42317861L;
      h = (h ^ h >>> 15) * 0x2545F4914F6CDD1DL;
      h = (h ^ h >>> 29) * 0x9E3779B97F4A7C15L;
      h ^= h >>> 32;
      return (h >>> 12 & 0xFFFFFF) / (double)0x1000000;
   }

   static double smooth(double t) {
      t = Mth.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   /** Soft patches of this size, 0 to 1. */
   static double noise(double x, double y, double z, double size) {
      double a = x / size, b = y / size, c = z / size, s = 0;
      int i = Mth.floor(a), j = Mth.floor(b), k = Mth.floor(c);
      double u = smooth(a - i), v = smooth(b - j), w = smooth(c - k);
      for (int n = 0; n < 8; n++) {
         int di = n & 1, dj = n >> 1 & 1, dk = n >> 2;
         s += chance(i + di, j + dj + 77, k + dk) * (di == 0 ? 1 - u : u) * (dj == 0 ? 1 - v : v) * (dk == 0 ? 1 - w : w);
      }
      return s;
   }

   static Stuff mix(Block... blocks) {
      return (x, y, z) -> {
         double n = noise(x, y, z, 3.4) * 0.5 + chance(x, y, z) * 0.5;
         return blocks[Math.min(blocks.length - 1, (int)(Mth.clamp((n - 0.2) / 0.6, 0.0, 0.999) * blocks.length))].defaultBlockState();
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

   // ---------------------------------------------------------------- into the land

   private void fell() {
      List<BlockPos> gone = new ArrayList<>();
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (long key : this.open.keySet()) {
         int x = this.o.getX() + BlockPos.getX(key), z = this.o.getZ() + BlockPos.getZ(key), from = this.o.getY() + this.open.get(key);
         for (int y = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z); y >= from; y--) {
            BlockState s = this.level.getBlockState(p.set(x, y, z));
            if (s.is(BlockTags.LOGS)) {
               gone.add(p.immutable());
            }
         }
      }
      LongOpenHashSet seen = new LongOpenHashSet();
      for (BlockPos log : gone) {
         this.level.setBlock(log, AIR, QUIET);
      }
      for (BlockPos log : gone) {
         for (BlockPos q : BlockPos.betweenClosed(log.offset(-5, -3, -5), log.offset(5, 6, 5))) {
            if (!this.open.containsKey(key(q.getX() - this.o.getX(), 0, q.getZ() - this.o.getZ())) && seen.add(q.asLong()) && this.level.getBlockState(q).is(BlockTags.LEAVES) && !this.held(q)) {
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

   void place() {
      this.fell();
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (long key : this.open.keySet()) {
         int x = BlockPos.getX(key), z = BlockPos.getZ(key), from = this.open.get(key);
         int top = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, this.o.getX() + x, this.o.getZ() + z) - this.o.getY();
         for (int y = top; y >= from; y--) {
            if (!this.plan.containsKey(key(x, y, z)) && !this.level.getBlockState(p.set(this.o.getX() + x, this.o.getY() + y, this.o.getZ() + z)).isAir()) {
               this.level.setBlock(p, AIR, QUIET);
            }
         }
      }
      List<Long> order = new ArrayList<>(this.plan.keySet());
      order.sort(Comparator.<Long>comparingInt(BlockPos::getY).thenComparing(Comparator.naturalOrder()));
      List<BlockPos> shaped = new ArrayList<>();
      for (long key : order) {
         BlockState s = this.plan.get(key);
         p.set(this.o.getX() + BlockPos.getX(key), this.o.getY() + BlockPos.getY(key), this.o.getZ() + BlockPos.getZ(key));
         if (this.level.getBlockState(p) != s) {
            net.minecraft.world.Clearable.tryClear(this.level.getBlockEntity(p));
            this.level.setBlock(p, s, QUIET);
         }
         if (joins(s)) {
            shaped.add(p.immutable());
         }
      }
      for (int pass = 0; pass < 3; pass++) {
         for (BlockPos at : shaped) {
            BlockState s = this.level.getBlockState(at);
            if (s.getBlock() instanceof StairBlock == (pass == 0) && joins(s)) {
               BlockState to = Block.updateFromNeighbourShapes(s, this.level, at);
               if (to != s && !to.isAir()) {
                  this.level.setBlock(at, to, QUIET);
               }
            }
         }
      }
      this.words.forEach((at, lines) -> {
         if (this.level.getBlockEntity(at.offset(this.o)) instanceof SignBlockEntity sign) {
            SignText text = new SignText().setColor(DyeColor.BLACK);
            for (int n = 0; n < Math.min(4, lines.length); n++) {
               text = text.setMessage(n, Component.literal(lines[n]));
            }
            SignText done = text;
            sign.updateText(old -> done, true);
            sign.setWaxed(true);
            sign.setChanged();
         }
      });
      Chapter3Ground land = Chapter3Ground.of(this.level);
      land.stamp++;
      land.setDirty();
      this.level.getEntitiesOfClass(Chapter3Cloth.class, new net.minecraft.world.phys.AABB(this.o).inflate(140.0, 90.0, 120.0), one -> one.mine()).forEach(one -> one.discard());
      for (Chapter3Cloth.Spec one : this.cloths) {
         Chapter3Cloth.make(this.level, one, Vec3.atLowerCornerOf(this.o), land.stamp);
      }
      this.spots.forEach((spot, s) -> Spots.set(this.level, spot, s.at().add(this.o.getX(), this.o.getY(), this.o.getZ()), s.yaw()));
   }

   static boolean joins(BlockState s) {
      return s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock || s.getBlock() instanceof StairBlock;
   }
}
