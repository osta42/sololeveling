package com.sololeveling.partymap;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import xaero.map.server.MinecraftServerData;
import xaero.map.server.radar.tracker.ISyncedPlayerTrackerSystem;

/** Loaded only when Xaero's World Map is there. */
final class WorldMapLink implements ISyncedPlayerTrackerSystem {
   /** Xaero's levels: 0 not shown, 1 an ally, 2 a member of the party. */
   private static final int MEMBER = 2;

   private WorldMapLink() {
   }

   static void register(MinecraftServer server) {
      MinecraftServerData.get(server).getSyncedPlayerTrackerSystemManager().register(PartyMap.ID, new WorldMapLink());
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
