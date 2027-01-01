package com.huntercampaign.places;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Hundreds of thousands of blocks at once leave whole chunks dark: the game's light follows single changes, not a hole this
 * large. So each chunk the Pit touches is lit again from its sources when the writing is done, and sent to who sees it.
 */
final class TollPitLight {
   private TollPitLight() {
   }

   static void again(ServerLevel level, int x0, int z0, int x1, int z1) {
      ServerChunkCache chunks = level.getChunkSource();
      ThreadedLevelLightEngine light = chunks.getLightEngine();
      for (int x = x0 >> 4; x <= x1 >> 4; x++) {
         for (int z = z0 >> 4; z <= z1 >> 4; z++) {
            LevelChunk chunk = level.getChunk(x, z);
            ChunkPos pos = chunk.getPos();
            light.initializeLight(chunk, true);
            light.lightChunk(chunk, false).thenRunAsync(() -> {
               chunk.setUnsaved(true);
               List.copyOf(chunks.chunkMap.getPlayers(pos, false)).forEach(one -> one.connection.send(new ClientboundLightUpdatePacket(pos, light, null, null)));
            }, level.getServer());
         }
      }
      light.tryScheduleUpdate();
   }
}
