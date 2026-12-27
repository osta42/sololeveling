package com.hollowcrown;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The one change of the Pale Kneel after {@link Clears#rest}, once for the world. Nobody may see it happen: it is decided at a moment when none
 * of the place's chunks is loaded, or no hunter is within sight. From then on each chunk is changed as soon as it is there, before anybody is sent
 * it. While hunters stay in sight it waits. What a player has built, taken or put there is left as it is. Nobody is told.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
final class KneelChange extends SavedData {
   /** For pictures only: as if the time had come. */
   private static final boolean SHOW = Boolean.getBoolean("hollowcrown.kneel.show");
   private static final String FILE = "hollow_crown_kneel";
   private static final SavedData.Factory<KneelChange> TYPE = new SavedData.Factory<>(KneelChange::new, (tag, registries) -> read(tag));
   /** No neighbour is asked, nothing drops. */
   private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

   /** Whether it has been decided; the chunks that have had their part; where the desk stands, once it does. */
   boolean changed;
   final Set<Long> done = new HashSet<>();
   BlockPos desk;

   private static Map<Long, List<WasteSitePaleKneel.Swap>> parts;
   private static final Set<Long> CAME = java.util.concurrent.ConcurrentHashMap.newKeySet();

   static KneelChange of(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE, FILE);
   }

   private static KneelChange read(CompoundTag tag) {
      KneelChange c = new KneelChange();
      c.changed = tag.getBoolean("changed");
      for (long chunk : tag.getLongArray("done")) {
         c.done.add(chunk);
      }
      c.desk = tag.contains("desk") ? BlockPos.of(tag.getLong("desk")) : null;
      return c;
   }

   @Override
   public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
      tag.putBoolean("changed", this.changed);
      tag.putLongArray("done", this.done.stream().mapToLong(Long::longValue).toArray());
      if (this.desk != null) {
         tag.putLong("desk", this.desk.asLong());
      }
      return tag;
   }

   /** What a restart of the server does: written, and read back. For the check. */
   static void again(ServerLevel level) {
      level.getServer().overworld().getDataStorage().set(FILE, read(of(level).save(new CompoundTag(), level.registryAccess())));
   }

   private static WasteSitePaleKneel place() {
      return Places.of("pale-kneel") instanceof WasteSitePaleKneel p ? p : null;
   }

   /** The change, by chunk. */
   static Map<Long, List<WasteSitePaleKneel.Swap>> parts() {
      if (parts == null) {
         Map<Long, List<WasteSitePaleKneel.Swap>> by = new HashMap<>();
         place().swaps().forEach(s -> by.computeIfAbsent(ChunkPos.asLong(s.at()), c -> new java.util.ArrayList<>()).add(s));
         parts = by;
      }
      return parts;
   }

   static boolean there(ServerLevel level, long chunk) {
      return level.getChunkSource().getChunkNow(ChunkPos.getX(chunk), ChunkPos.getZ(chunk)) != null;
   }

   /** As far as a hunter could make anything out: what the server sends them, and a little more. */
   static double sight(ServerLevel level) {
      return Math.max(200, level.getServer().getPlayerList().getViewDistance() * 16 + 48);
   }

   private static boolean watched(ServerLevel level, WasteSite place) {
      double far = sight(level);
      return level.players().stream().anyMatch(p -> Math.hypot(p.getX() - place.x, p.getZ() - place.z) < far);
   }

   @SubscribeEvent
   static void onLoad(ChunkEvent.Load event) {
      ChunkPos at = event.getChunk().getPos();
      // the place's own corner of the world, asked cheaply: this runs for every chunk there is
      if (event.getLevel() instanceof ServerLevel level && at.x >= 72 && at.x <= 77 && at.z >= -138 && at.z <= -132 && WasteHostiles.ours(level)) {
         CAME.add(at.toLong());
      }
   }

   @SubscribeEvent
   static void onLevelTick(LevelTickEvent.Post event) {
      if (event.getLevel() instanceof ServerLevel level && WasteHostiles.ours(level) && place() != null) {
         look(level);
         if (level.getGameTime() % 20 == 11) {
            quiet(level, place());
         }
      }
   }

   /** Whoever left the world on her shoulders comes back to a place where they are not: they come down gently. */
   @SubscribeEvent
   static void onLogin(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p && place() != null && WasteHostiles.ours(p.serverLevel()) && Clears.of(p.serverLevel()).rest
            && Math.hypot(p.getX() - place().x, p.getZ() - place().z) < 34 && p.getY() > Terrain.height(place().x, place().z) + 3) {
         p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 300, 0, true, false));
      }
   }

   static void look(ServerLevel level) {
      if (!SHOW && !Clears.of(level).rest) {
         CAME.clear();
         return;
      }
      KneelChange c = of(level);
      if (c.changed && c.done.size() >= parts().size() && CAME.isEmpty()) {
         return;
      }
      if (!c.changed) {
         if (parts().keySet().stream().anyMatch(at -> there(level, at)) && watched(level, place())) {
            CAME.clear();
            return; // somebody might be looking
         }
         c.changed = true;
         c.setDirty();
      }
      parts().forEach((at, part) -> {
         if (there(level, at) && (!c.done.contains(at) || CAME.contains(at) && stands(level, part))) {
            c.change(level, part);
            c.done.add(at);
            c.setDirty();
         }
      });
      CAME.clear();
   }

   /** Whether a chunk that has had its part is as it was before all the same: a world set back, or a chunk made anew. */
   private static boolean stands(ServerLevel level, List<WasteSitePaleKneel.Swap> part) {
      int all = 0, still = 0;
      for (WasteSitePaleKneel.Swap s : part) {
         if (s.from() != null && !s.from().isAir() && s.to().isAir()) {
            all++;
            still += same(level.getBlockState(s.at()), s.from()) ? 1 : 0;
         }
      }
      return all > 40 && still > all * 0.8;
   }

   /** As it was built. A stair takes another shape when something beside it changes; it is still the same stair. */
   private static boolean same(BlockState now, BlockState built) {
      return now.equals(built) || built.getBlock() instanceof net.minecraft.world.level.block.StairBlock && now.is(built.getBlock())
            && now.getValue(net.minecraft.world.level.block.StairBlock.FACING) == built.getValue(net.minecraft.world.level.block.StairBlock.FACING);
   }

   private void change(ServerLevel level, List<WasteSitePaleKneel.Swap> part) {
      for (WasteSitePaleKneel.Swap s : part) {
         BlockState now = level.getBlockState(s.at());
         boolean desk = s.to().is(Blocks.LECTERN);
         if (s.from() == null || s.from().isAir() ? now.isAir() || now.canBeReplaced() && now.getFluidState().isEmpty() : same(now, s.from())) {
            level.setBlock(s.at(), s.to(), QUIET);
            this.desk = desk ? s.at() : this.desk;
         } else if (desk) {
            this.desk = elsewhere(level, s.at());
         }
      }
   }

   /** Somebody has built where the desk should stand: the nearest free spot instead. */
   private static BlockPos elsewhere(ServerLevel level, BlockPos wanted) {
      for (int r = 1; r <= 5; r++) {
         for (BlockPos at : BlockPos.betweenClosed(wanted.offset(-r, 0, -r), wanted.offset(r, 2, r))) {
            if (there(level, ChunkPos.asLong(at)) && there(level, ChunkPos.asLong(at.south())) && level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir() && level.getBlockState(at.south()).isAir()
                  && level.getBlockState(at.below()).isCollisionShapeFullBlock(level, at.below())) {
               BlockPos spot = at.immutable();
               level.setBlock(spot, WasteSitePaleKneel.desk(), QUIET);
               return spot;
            }
         }
      }
      HollowCrown.LOG.warn("no free spot for the desk of the Pale Kneel near {}", wanted.toShortString());
      return null;
   }

   /** Nothing that hunts comes here. */
   private static void quiet(ServerLevel level, WasteSite place) {
      if (level.players().stream().noneMatch(p -> Math.hypot(p.getX() - place.x, p.getZ() - place.z) < 120)) {
         return;
      }
      int r = place.reach + 6, y = Terrain.height(place.x, place.z);
      for (Mob m : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(place.x - r, y - 6, place.z - r, place.x + r, y + 40, place.z + r),
            m -> m instanceof net.minecraft.world.entity.monster.Enemy && !m.isPersistenceRequired() && !m.hasCustomName()
                  && m.getTags().stream().anyMatch(t -> t.equals(WasteHostiles.LIFE_TAG) || t.startsWith(WasteHostiles.ELITE_TAG)))) {
         WasteHostiles.burst(level, m);
         m.discard();
      }
   }
}
