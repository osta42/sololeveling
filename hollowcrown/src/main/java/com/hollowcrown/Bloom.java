package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * What the ending does to the valley (docs/STORY.md): once the king is at rest, white flowers come up all through the
 * Stillvale, spreading out from round each hunter there. Every chunk blooms once and is noted (Clears.bloomed), so
 * whatever players do with the land afterwards stays as they left it. Only grass, fern and empty air on the valley's own
 * untouched ground give way: nothing anyone has built or dug, no path, no other flower.
 */
final class Bloom {
   /** The valley's reach, how far round a hunter chunks are looked for, and how many bloom in a tick. */
   static final int OUT = 960, ROUND = 10, A_TICK = 1;
   /** Tell the clients, wake no neighbour. */
   private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
   private static final List<ChunkPos> WAITING = new ArrayList<>();

   private Bloom() {
   }

   static void onLevelTick(LevelTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getLevel() instanceof ServerLevel level) || level != level.getServer().overworld()) {
         return;
      }
      if (level.getGameTime() % 20 == 0) {
         look(level);
      }
      for (int i = 0; i < A_TICK && !WAITING.isEmpty(); i++) {
         ChunkPos at = WAITING.removeFirst();
         LevelChunk chunk = level.getChunkSource().getChunkNow(at.x, at.z);
         if (chunk != null) {
            bloom(level, at);
            Clears clears = Clears.of(level);
            clears.bloomed.add(at.toLong());
            clears.setDirty();
         }
      }
   }

   /** The loaded chunks round the hunters in the valley that have not bloomed, nearest first. */
   private static void look(ServerLevel level) {
      WAITING.clear();
      Clears clears = Clears.of(level);
      if (!clears.rest) {
         return;
      }
      for (ServerPlayer player : level.players()) {
         if (Math.hypot(player.getX(), player.getZ()) > OUT + ROUND * 16) {
            continue;
         }
         ChunkPos middle = player.chunkPosition();
         List<ChunkPos> near = new ArrayList<>();
         ChunkPos.rangeClosed(middle, ROUND).forEach(at -> {
            if (Math.hypot(at.getMiddleBlockX(), at.getMiddleBlockZ()) < OUT && !clears.bloomed.contains(at.toLong()) && !WAITING.contains(at)
                  && level.getChunkSource().getChunkNow(at.x, at.z) != null) {
               near.add(at);
            }
         });
         near.sort(java.util.Comparator.comparingInt(at -> at.distanceSquared(middle)));
         WAITING.addAll(near.subList(0, Math.min(near.size(), 20 * A_TICK)));
      }
   }

   static int bloom(ServerLevel level, ChunkPos at) {
      int count = 0;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int x = at.getMinBlockX(); x <= at.getMaxBlockX(); x++) {
         for (int z = at.getMinBlockZ(); z <= at.getMaxBlockZ(); z++) {
            BlockState flower = flower(x, z);
            if (flower == null) {
               continue;
            }
            int y = Terrain.height(x, z);
            BlockState ground = level.getBlockState(pos.set(x, y, z));
            if (!ground.is(Blocks.GRASS_BLOCK) && !ground.is(Blocks.MOSS_BLOCK)) {
               continue;
            }
            BlockState was = level.getBlockState(pos.set(x, y + 1, z));
            boolean tall = was.is(Blocks.TALL_GRASS) || was.is(Blocks.LARGE_FERN);
            if (!tall && !was.isAir() && !was.is(Blocks.SHORT_GRASS) && !was.is(Blocks.FERN)) {
               continue;
            }
            // a floor or a roof low over it means somebody lives here
            BlockState above = level.getBlockState(pos.set(x, y + 2, z));
            if (tall ? !above.is(was.getBlock()) : !above.isAir()) {
               continue;
            }
            if (tall) {
               level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET);
            }
            level.setBlock(pos.set(x, y + 1, z), flower, QUIET);
            count++;
         }
      }
      return count;
   }

   /** The flower for this column, or null: drifts of one white kind, close to solid white in the open (owner, 2026-12-24: "Make them thicker"), thin under the trees. */
   private static BlockState flower(int x, int z) {
      double drift = Terrain.noise(x / 23.0, z / 23.0, 1201) + 0.4 * Terrain.noise(x / 7.0, z / 7.0, 1202);
      double shade = Terrain.smooth(0.0, 0.06, Valley.woods(x, z));
      if (Land.unit(x, z, 1203) > thick(drift, shade)) {
         return null;
      }
      double kind = Terrain.noise(x / 31.0, z / 31.0, 1204) + 0.25 * (Land.unit(x, z, 1205) - 0.5);
      return (kind < -0.25 ? Blocks.LILY_OF_THE_VALLEY : kind < 0.2 ? Blocks.WHITE_TULIP : kind < 0.45 ? Blocks.OXEYE_DAISY : Blocks.AZURE_BLUET).defaultBlockState();
   }

   /** How much of the ground flowers, 0 to 1: 40 to 97 in a hundred in the open, 8 to 31 under the trees. */
   private static double thick(double drift, double shade) {
      double open = 0.40 + 0.57 * Terrain.smooth(-0.5, 0.3, drift), under = 0.08 + 0.23 * Terrain.smooth(-0.35, 0.45, drift);
      return open + (under - open) * shade;
   }
}
