package com.huntercampaign.places;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.HashSet;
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

/**
 * The land as it lay before anything was built on it, kept with the world: so the town comes out the same when it is built again
 * on ground it has changed itself. Also what has been added to the town since ({@link Town#grow}).
 */
final class TownGround extends SavedData {
   private static final Factory<TownGround> FACTORY = new Factory<>(TownGround::new, TownGround::load);
   private static final int DRY = -999;
   /** Column to (height, water height or DRY). */
   private final Long2LongOpenHashMap land = new Long2LongOpenHashMap();
   final Set<String> parts = new HashSet<>();
   /** The middle of the town it was built round, as a long; the post house is never built a second time. */
   long middle = Long.MIN_VALUE;
   boolean posthouse;
   long[] smoke = {};
   /** Places whose trees have been felled; what has been taken away from the road ({@link Road#cart}). */
   final Set<String> cleared = new HashSet<>(), gone = new HashSet<>();

   static TownGround of(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "hunter_campaign_town");
   }

   private static long key(int x, int z) {
      return (long) x << 32 | z & 0xFFFFFFFFL;
   }

   /** Reads a column, unless it is known already. */
   void look(ServerLevel level, int x, int z) {
      long key = key(x, z);
      if (this.land.containsKey(key)) {
         return;
      }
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
      this.land.put(key, (long) p.getY() << 32 | water & 0xFFFFFFFFL);
      this.setDirty();
   }

   private static boolean ground(BlockState s, ServerLevel level, BlockPos p) {
      return !s.is(BlockTags.LEAVES) && !s.is(BlockTags.LOGS) && !s.is(Blocks.PUMPKIN) && !s.is(Blocks.MELON) && !s.is(Blocks.BEE_NEST)
         && !s.is(Blocks.BROWN_MUSHROOM_BLOCK) && !s.is(Blocks.RED_MUSHROOM_BLOCK) && !s.is(Blocks.MUSHROOM_STEM) && s.getFluidState().isEmpty() && s.isCollisionShapeFullBlock(level, p);
   }

   int height(ServerLevel level, int x, int z) {
      this.look(level, x, z);
      return (int) (this.land.get(key(x, z)) >> 32);
   }

   /** The height of the water's top block, or null on dry land. */
   Integer water(ServerLevel level, int x, int z) {
      this.look(level, x, z);
      int w = (int) this.land.get(key(x, z));
      return w == DRY ? null : w;
   }

   /** For drawing beside the game: nobody else touches this one. */
   TownGround copy() {
      TownGround g = new TownGround();
      g.land.putAll(this.land);
      g.parts.addAll(this.parts);
      g.middle = this.middle;
      g.posthouse = this.posthouse;
      return g;
   }

   /** Columns the copy has looked at and this has not. */
   void learn(TownGround other) {
      if (other != this) {
         other.land.long2LongEntrySet().forEach(one -> this.land.putIfAbsent(one.getLongKey(), one.getLongValue()));
      }
   }

   static TownGround read(CompoundTag tag) {
      return load(tag, null);
   }

   private static TownGround load(CompoundTag tag, HolderLookup.Provider lookup) {
      TownGround g = new TownGround();
      long[] keys = tag.getLongArray("columns"), values = tag.getLongArray("heights");
      for (int i = 0; i < keys.length; i++) {
         g.land.put(keys[i], values[i]);
      }
      tag.getList("parts", 8).forEach(part -> g.parts.add(part.getAsString()));
      g.middle = tag.getLong("middle");
      g.smoke = tag.getLongArray("smoke");
      g.posthouse = tag.getBoolean("posthouse");
      tag.getList("cleared", 8).forEach(name -> g.cleared.add(name.getAsString()));
      tag.getList("gone", 8).forEach(name -> g.gone.add(name.getAsString()));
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
      tag.put("parts", list(this.parts));
      tag.putLong("middle", this.middle);
      tag.putLongArray("smoke", this.smoke);
      tag.putBoolean("posthouse", this.posthouse);
      tag.put("cleared", list(this.cleared));
      tag.put("gone", list(this.gone));
      return tag;
   }

   private static ListTag list(Set<String> names) {
      ListTag list = new ListTag();
      names.stream().sorted().forEach(name -> list.add(StringTag.valueOf(name)));
      return list;
   }
}
