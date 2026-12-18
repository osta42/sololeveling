package com.sololeveling.client;

import net.minecraft.server.level.ServerPlayer;

/** What the screenshot run asks of the floor menu. It sets the hunter up and opens the menu. */
final class SpireShotsHook {
   private SpireShotsHook() {
   }

   /** Shows the player the floor menu as a hunter who has cleared this many floors would see it. */
   static void menu(ServerPlayer player, int cleared) {
      com.sololeveling.Sys.setLevel(player, 120);
      com.sololeveling.Floors.setCleared(player.getServer(), cleared);
      com.sololeveling.Floors.showMenu(player);
   }

   /** Takes the player onto a floor in the pocket space, as if the world had climbed to it. */
   static void floor(ServerPlayer player, int floor) {
      if (floor >= 1000) {
         // another view of the floor just entered: 1xxx above the entry, 2xxx from the north
         com.sololeveling.SpireLandscapes.shotView(player, floor % 1000, floor / 1000);
         return;
      }
      if (com.sololeveling.Floors.floor(player) != 0) {
         com.sololeveling.Floors.eject(player, "hall");
      }
      com.sololeveling.Floors.setCleared(player.getServer(), floor - 1);
      boolean went = com.sololeveling.Floors.start(player, floor);
      com.mojang.logging.LogUtils.getLogger().info("[spire shots] floor {}: entered {}, now in {} at {}", floor, went, player.level().dimension().location(), player.blockPosition());
   }
}
