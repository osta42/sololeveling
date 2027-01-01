package com.huntercampaign.client;

import net.neoforged.bus.api.IEventBus;

/** Chapters 6 to 8: its models and what it shows. Owned by its builder. */
final class EndingClient {
   private EndingClient() {
   }

   private static net.minecraft.world.entity.Entity aimed;

   static void init(IEventBus bus) {
      // no bar of health over somebody one only talks to: the System's target frame does not see them
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderGuiEvent.Pre event) -> {
         var mc = net.minecraft.client.Minecraft.getInstance();
         aimed = mc.crosshairPickEntity;
         if (aimed instanceof com.huntercampaign.people.Folk || aimed instanceof com.huntercampaign.Tess) {
            mc.crosshairPickEntity = null;
         }
      });
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) -> {
         net.minecraft.client.Minecraft.getInstance().crosshairPickEntity = aimed;
         aimed = null;
      });
      if (System.getProperty("huntercampaign.views", "").matches("ending|endinghome")) {
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(new EndingShots());
      }
   }
}
