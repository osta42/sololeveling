package com.huntercampaign.chapters;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;

/** The land at Madder as it lay before the town stood on it, and whether the town has its colours back. Kept with the world. */
final class Chapter3Ground extends SavedData {
   private static final Factory<Chapter3Ground> FACTORY = new Factory<>(Chapter3Ground::new, Chapter3Ground::load);
   private final Long2IntOpenHashMap land = new Long2IntOpenHashMap();
   long middle = Long.MIN_VALUE;
   boolean coloured, cloths, scarf;
   /** The drain in the cellar: 0 under its cloth, 1 open and running, 2 plugged. */
   int drain;
   /** Goes up with every building: what hangs from an older one takes itself away. */
   int stamp;

   static Chapter3Ground of(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "hunter_campaign_madder");
   }

   /** The top block of the natural ground: no trees, no water. */
   int height(ServerLevel level, int x, int z) {
      long key = BlockPos.asLong(x, 0, z);
      if (this.land.containsKey(key)) {
         return this.land.get(key);
      }
      level.getChunk(x >> 4, z >> 4);
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
      BlockState s = level.getBlockState(p);
      while (p.getY() > level.getMinBuildHeight() && (s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS) || !s.getFluidState().isEmpty() || !s.isCollisionShapeFullBlock(level, p))) {
         p.move(0, -1, 0);
         s = level.getBlockState(p);
      }
      this.land.put(key, p.getY());
      this.setDirty();
      return p.getY();
   }

   private static Chapter3Ground load(CompoundTag tag, HolderLookup.Provider lookup) {
      Chapter3Ground g = new Chapter3Ground();
      long[] keys = tag.getLongArray("columns");
      int[] values = tag.getIntArray("heights");
      for (int i = 0; i < keys.length; i++) {
         g.land.put(keys[i], values[i]);
      }
      g.middle = tag.getLong("middle");
      g.coloured = tag.getBoolean("coloured");
      g.drain = tag.getInt("drain");
      g.stamp = tag.getInt("stamp");
      g.cloths = tag.getBoolean("cloths");
      g.scarf = tag.getBoolean("scarf");
      return g;
   }

   @Override
   public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
      long[] keys = this.land.keySet().toLongArray();
      int[] values = new int[keys.length];
      for (int i = 0; i < keys.length; i++) {
         values[i] = this.land.get(keys[i]);
      }
      tag.putLongArray("columns", keys);
      tag.putIntArray("heights", values);
      tag.putLong("middle", this.middle);
      tag.putBoolean("coloured", this.coloured);
      tag.putInt("drain", this.drain);
      tag.putInt("stamp", this.stamp);
      tag.putBoolean("cloths", this.cloths);
      tag.putBoolean("scarf", this.scarf);
      return tag;
   }
}
