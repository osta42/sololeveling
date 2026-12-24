package com.hollowcrown.client;

import net.minecraft.client.Minecraft;

/** Closes the test client from a check that runs on the server's side. Only touched when there is a client. */
public final class QuitGame {
   private QuitGame() {
   }

   public static void now() {
      Minecraft mc = Minecraft.getInstance();
      mc.execute(mc::stop);
   }
}
