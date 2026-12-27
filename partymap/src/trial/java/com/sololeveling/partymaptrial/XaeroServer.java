package com.sololeveling.partymaptrial;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** The highest answer Xaero gets from all systems registered with it. Only loaded with Xaero there. */
final class XaeroServer {
   static int minimap(MinecraftServer server, ServerPlayer a, ServerPlayer b) {
      int best = 0;
      for (var s : xaero.common.server.MinecraftServerData.get(server).getSyncedPlayerTrackerSystemManager().getSystems()) {
         best = Math.max(best, s.getTrackingLevel(a, b));
      }
      return best;
   }

   static int world(MinecraftServer server, ServerPlayer a, ServerPlayer b) {
      int best = 0;
      for (var s : xaero.map.server.MinecraftServerData.get(server).getSyncedPlayerTrackerSystemManager().getSystems()) {
         best = Math.max(best, s.getTrackingLevel(a, b));
      }
      return best;
   }
}
