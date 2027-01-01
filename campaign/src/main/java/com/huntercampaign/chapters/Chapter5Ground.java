package com.huntercampaign.chapters;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;

/** The land's height round the camp as it was before the first building. Kept with the world. */
final class Chapter5Ground extends SavedData {
   private static final Factory<Chapter5Ground> FACTORY = new Factory<>(Chapter5Ground::new, Chapter5Ground::load);
   private final Map<Long, Integer> heights = new HashMap<>();
   /** Where a hunter's builder put the camp's zero height; empty until it is built. */
   Integer zero;

   static Chapter5Ground of(ServerLevel level) {
      return level.getDataStorage().computeIfAbsent(FACTORY, "hunter_campaign_c5_ground");
   }

   int height(ServerLevel level, int x, int z) {
      if (flat(level)) {
         return com.huntercampaign.Fields.origin("chapter5").getY();
      }
      return this.heights.computeIfAbsent(Chapter5Kit.column(x, z), key -> {
         this.setDirty();
         level.getChunk(x >> 4, z >> 4);
         BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
         while (p.getY() > level.getMinBuildHeight() && !ground(level.getBlockState(p))) {
            p.move(0, -1, 0);
         }
         return p.getY();
      });
   }

   /** A flat test world: the field floats at the height every field has. */
   static boolean flat(ServerLevel level) {
      return level.getChunkSource().getGenerator() instanceof net.minecraft.world.level.levelgen.FlatLevelSource;
   }

   private static boolean ground(BlockState s) {
      return s.blocksMotion() && !s.is(BlockTags.LOGS) && !s.is(BlockTags.LEAVES) && s.getFluidState().isEmpty();
   }

   private static Chapter5Ground load(CompoundTag tag, HolderLookup.Provider lookup) {
      Chapter5Ground all = new Chapter5Ground();
      long[] keys = tag.getLongArray("at");
      int[] tops = tag.getIntArray("top");
      for (int i = 0; i < keys.length && i < tops.length; i++) {
         all.heights.put(keys[i], tops[i]);
      }
      all.zero = tag.contains("zero") ? tag.getInt("zero") : null;
      return all;
   }

   @Override
   public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
      long[] keys = this.heights.keySet().stream().mapToLong(k -> k).toArray();
      int[] tops = new int[keys.length];
      for (int i = 0; i < keys.length; i++) {
         tops[i] = this.heights.get(keys[i]);
      }
      tag.putLongArray("at", keys);
      tag.putIntArray("top", tops);
      if (this.zero != null) {
         tag.putInt("zero", this.zero);
      }
      return tag;
   }
}
