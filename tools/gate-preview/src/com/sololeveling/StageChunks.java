package com.sololeveling;

import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

/** Chunks of a {@link StageLevel}: there are none, and nobody is told of anything. */
final class StageChunks extends ServerChunkCache {
   private StageChunks() {
      super(null, null, null, null, null, null, 0, 0, false, null, null, null);
   }

   @Override
   public <T> void addRegionTicket(TicketType<T> type, ChunkPos at, int far, T what) {
   }

   @Override
   public <T> void addRegionTicket(TicketType<T> type, ChunkPos at, int far, T what, boolean ticks) {
   }

   @Override
   public <T> void removeRegionTicket(TicketType<T> type, ChunkPos at, int far, T what) {
   }

   @Override
   public void broadcast(Entity one, Packet<?> what) {
   }

   @Override
   public void broadcastAndSend(Entity one, Packet<?> what) {
   }

   @Override
   public boolean hasChunk(int x, int z) {
      return true;
   }
}
