package com.huntercampaign.client;

import com.huntercampaign.chapters.Chapter4;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Chapter 4: its models and what it shows. Owned by its builder. */
final class Chapter4Client {
   private Chapter4Client() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
         event.registerLayerDefinition(Chapter4SlagModel.at("clinker"), () -> Chapter4SlagModel.layer(Chapter4Parts.CLINKER));
         event.registerLayerDefinition(Chapter4SlagModel.at("slagback"), () -> Chapter4SlagModel.layer(Chapter4Parts.SLAGBACK));
      });
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
         event.registerEntityRenderer(Chapter4.GREER.get(), Chapter4People.Greer::new);
         event.registerEntityRenderer(Chapter4.HAND.get(), Chapter4People.Hands::new);
         event.registerEntityRenderer(Chapter4.CLINKER.get(), c -> new Chapter4SlagModel.Render<>(c, "clinker", Chapter4Parts.CLINKER, 0.5F));
         event.registerEntityRenderer(Chapter4.SLAGBACK.get(), c -> new Chapter4SlagModel.Render<>(c, "slagback", Chapter4Parts.SLAGBACK, 1.5F));
      });
   }
}
