package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

/** Takes the pictures of ValeCheck, which runs on the server's side. Only touched when there is a client. */
public final class ValePictures {
   private ValePictures() {
   }

   public static void take(String name) {
      Minecraft mc = Minecraft.getInstance();
      mc.execute(() -> Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[vale check] picture {}", name)));
   }

   public static int fps() {
      return Minecraft.getInstance().getFps();
   }
}
