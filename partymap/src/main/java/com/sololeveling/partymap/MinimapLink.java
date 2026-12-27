package com.sololeveling.partymap;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import xaero.common.server.MinecraftServerData;
import xaero.common.server.radar.tracker.ISyncedPlayerTrackerSystem;

/** Loaded only when Xaero's Minimap is there. */
final class MinimapLink implements ISyncedPlayerTrackerSystem {
   /** Xaero's levels: 0 not shown, 1 an ally, 2 a member of the party. */
   private static final int MEMBER = 2;

   private MinimapLink() {
   }

   static void register(MinecraftServer server) {
      MinecraftServerData.get(server).getSyncedPlayerTrackerSystemManager().register(PartyMap.ID, new MinimapLink());
   }

   @Override
   public int getTrackingLevel(Player viewer, Player other) {
      return Friends.shown(viewer, other) ? MEMBER : 0;
   }

   @Override
   public boolean isPartySystem() {
      return true;
   }
}
