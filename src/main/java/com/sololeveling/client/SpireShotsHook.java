package com.sololeveling.client;

import net.minecraft.server.level.ServerPlayer;

/** What the screenshot run asks of the floor menu. It sets the hunter up and opens the menu. */
final class SpireShotsHook {
   private SpireShotsHook() {
   }

   /** Shows the player the floor menu as a hunter who has cleared this many floors would see it. */
   static void menu(ServerPlayer player, int cleared) {
      com.sololeveling.Sys.setLevel(player, 120);
      com.sololeveling.Sys.data(player).num("spire.floor", cleared);
      player.syncData(com.sololeveling.SoloLeveling.DATA);
      com.sololeveling.Floors.showMenu(player);
   }
}
