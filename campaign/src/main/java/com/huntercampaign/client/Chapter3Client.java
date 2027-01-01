package com.huntercampaign.client;

import com.huntercampaign.chapters.Chapter3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Chapter 3: its models and what it shows. Owned by its builder. */
final class Chapter3Client {
   private Chapter3Client() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> event.registerLayerDefinition(Chapter3MothModel.LAYER, Chapter3MothModel::build));
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
         event.registerEntityRenderer(Chapter3.VAT_MOTH.get(), context -> new Chapter3MothRender<>(context, 0.5F, "vat_moth", "vat_moth_fed", "vat_moth", "vat_moth", "vat_moth", "vat_moth_ash"));
         event.registerEntityRenderer(Chapter3.BOLT_EATER.get(), context -> new Chapter3MothRender<>(context, 0.9F, "bolt_eater", "bolt_eater_stripes", "bolt_eater_rings", "bolt_eater_waves", "vat_moth", "vat_moth_ash"));
         event.registerEntityRenderer(Chapter3.MOTLEY.get(), context -> new Chapter3MothRender<>(context, 1.6F, "motley", "motley_red", "motley_yellow", "motley_blue", "motley_clear"));
         event.registerEntityRenderer(Chapter3.HESPER.get(), PeopleRender::new);
         event.registerEntityRenderer(Chapter3.CLOTH.get(), Chapter3ClothRender::new);
         event.registerEntityRenderer(Chapter3.THING.get(), Chapter3ThingRender::new);
      });
      NeoForge.EVENT_BUS.addListener(Chapter3Dyed::tick);
      if ("chapter3".equals(System.getProperty("huntercampaign.views"))) {
         NeoForge.EVENT_BUS.register(new Chapter3Shots());
      }
   }
}
