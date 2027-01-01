package com.huntercampaign.chapters;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;

/** The land of chapter 2 as it was before anything was built: kept with the world, so that building again comes out the same. */
final class Chapter2Ground extends SavedData {
   private static final Factory<Chapter2Ground> FACTORY = new Factory<>(Chapter2Ground::new, Chapter2Ground::load);
   static final int DRY = -999;
   private final Long2LongOpenHashMap land = new Long2LongOpenHashMap();
   /** The middle of each place, as a long. */
   final Map<String, Long> middles = new HashMap<>();
   final Set<String> cleared = new HashSet<>();

   static Chapter2Ground of(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "hunter_campaign_chapter2");
   }

   private static long key(int x, int z) {
      return (long)x << 32 | z & 0xFFFFFFFFL;
   }

   private long look(ServerLevel level, int x, int z) {
      long key = key(x, z);
      if (this.land.containsKey(key)) {
         return this.land.get(key);
      }
      if (!level.hasChunk(x >> 4, z >> 4)) {
         com.huntercampaign.Campaign.LOG.info("[chapter2] the column {} {} is read late", x, z);
      }
      long found = read(level, x, z);
      this.land.put(key, found);
      this.setDirty();
      return found;
   }

   /** The whole of a chunk, while it is there. */
   void read(ServerLevel level, net.minecraft.world.level.ChunkPos chunk) {
      for (int i = 0; i < 256; i++) {
         this.look(level, chunk.getMinBlockX() + (i & 15), chunk.getMinBlockZ() + (i >> 4));
      }
   }

   /** Ground and water of this column as they are now; remembers nothing. */
   static long read(ServerLevel level, int x, int z) {
      level.getChunk(x >> 4, z >> 4);
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
      int water = DRY;
      BlockState s = level.getBlockState(p);
      while (p.getY() > level.getMinBuildHeight() && !ground(s, level, p)) {
         if (water == DRY && !s.getFluidState().isEmpty()) {
            water = p.getY();
         }
         p.move(0, -1, 0);
         s = level.getBlockState(p);
      }
      return (long)p.getY() << 32 | water & 0xFFFFFFFFL;
   }

   private static boolean ground(BlockState s, ServerLevel level, BlockPos p) {
      return !s.is(BlockTags.LEAVES) && !s.is(BlockTags.LOGS) && !s.is(Blocks.PUMPKIN) && !s.is(Blocks.MELON) && !s.is(Blocks.BEE_NEST) && !s.is(Blocks.BROWN_MUSHROOM_BLOCK) && !s.is(Blocks.RED_MUSHROOM_BLOCK)
         && !s.is(Blocks.MUSHROOM_STEM) && s.getFluidState().isEmpty() && s.isCollisionShapeFullBlock(level, p);
   }

   int height(ServerLevel level, int x, int z) {
      return (int)(this.look(level, x, z) >> 32);
   }

   int water(ServerLevel level, int x, int z) {
      return (int)this.look(level, x, z);
   }

   boolean wet(ServerLevel level, int x, int z) {
      return (int)this.look(level, x, z) != DRY;
   }

   private static Chapter2Ground load(CompoundTag tag, HolderLookup.Provider lookup) {
      Chapter2Ground g = new Chapter2Ground();
      long[] keys = tag.getLongArray("columns"), values = tag.getLongArray("heights");
      for (int i = 0; i < keys.length; i++) {
         g.land.put(keys[i], values[i]);
      }
      CompoundTag middles = tag.getCompound("middles");
      middles.getAllKeys().forEach(name -> g.middles.put(name, middles.getLong(name)));
      tag.getList("cleared", 8).forEach(name -> g.cleared.add(name.getAsString()));
      return g;
   }

   @Override
   public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
      long[] keys = new long[this.land.size()], values = new long[keys.length];
      int i = 0;
      for (Long2LongMap.Entry e : this.land.long2LongEntrySet()) {
         keys[i] = e.getLongKey();
         values[i++] = e.getLongValue();
      }
      tag.putLongArray("columns", keys);
      tag.putLongArray("heights", values);
      CompoundTag middles = new CompoundTag();
      this.middles.forEach(middles::putLong);
      tag.put("middles", middles);
      ListTag list = new ListTag();
      this.cleared.stream().sorted().forEach(name -> list.add(StringTag.valueOf(name)));
      tag.put("cleared", list);
      return tag;
   }
}
