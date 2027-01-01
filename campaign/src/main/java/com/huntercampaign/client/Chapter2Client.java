package com.huntercampaign.client;

import com.huntercampaign.chapters.Chapter2;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Chapter 2: its models and what it shows. Owned by its builder. */
final class Chapter2Client {
   private Chapter2Client() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
         event.registerLayerDefinition(Chapter2Models.STRAW, () -> TessModel.layer(Chapter2Parts.STRAW));
         event.registerLayerDefinition(Chapter2Models.LODGER, () -> TessModel.layer(Chapter2Parts.LODGER));
      });
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
         event.registerEntityRenderer(Chapter2.STRAW.get(), Chapter2Models.StrawRender::new);
         event.registerEntityRenderer(Chapter2.LODGER.get(), Chapter2Models.LodgerRender::new);
         event.registerEntityRenderer(Chapter2.PLATE.get(), Chapter2Models.PlateRender::new);
      });
      if (System.getProperty("huntercampaign.views", "").equals("chapter2")) {
         NeoForge.EVENT_BUS.register(new Chapter2Shots());
      }
      if (System.getProperty("huntercampaign.views", "").equals("chapter2land")) {
         NeoForge.EVENT_BUS.register(new Chapter2Land());
      }
   }
}
