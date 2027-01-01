package com.huntercampaign.client;

import com.huntercampaign.foes.Foes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Models and renderers of the package "foes". Owned by its builder. */
final class FoesClient {
   private FoesClient() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
         event.registerLayerDefinition(FoeModel.at("toll_sword"), () -> FoeModel.layer(FoeParts.SWORD));
         event.registerLayerDefinition(FoeModel.at("toll_shield"), () -> FoeModel.layer(FoeParts.SHIELD));
         event.registerLayerDefinition(FoeModel.at("toll_waiter"), () -> FoeModel.layer(FoeParts.WAITER));
         event.registerLayerDefinition(FoeModel.at("toll_cold"), () -> FoeModel.layer(FoeParts.COLD));
         event.registerLayerDefinition(FoeModel.at("toll_overseer"), () -> FoeModel.layer(FoeParts.OVERSEER));
         event.registerLayerDefinition(FoeModel.at("weigher"), () -> FoeModel.layer(FoeParts.WEIGHER));
         event.registerLayerDefinition(FoeModel.at("captive"), () -> FoeModel.layer(FoeParts.CAPTIVE));
      });
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
         event.registerEntityRenderer(Foes.SWORD.get(), c -> new FoeModel.Render<>(c, "toll_sword", FoeParts.SWORD, 1.04F));
         event.registerEntityRenderer(Foes.SHIELD.get(), c -> new FoeModel.Render<>(c, "toll_shield", FoeParts.SHIELD, 1.0F));
         event.registerEntityRenderer(Foes.WAITER.get(), c -> new FoeModel.Render<>(c, "toll_waiter", FoeParts.WAITER, 1.02F));
         event.registerEntityRenderer(Foes.COLD.get(), c -> new FoeModel.Render<>(c, "toll_cold", FoeParts.COLD, 0.96F));
         event.registerEntityRenderer(Foes.OVERSEER.get(), c -> new FoeModel.Render<>(c, "toll_overseer", FoeParts.OVERSEER, 1.0F));
         event.registerEntityRenderer(Foes.WEIGHER.get(), c -> new FoeModel.Render<>(c, "weigher", FoeParts.WEIGHER, 1.5F));
         event.registerEntityRenderer(Foes.CAPTIVE.get(), FoeModel.People::new);
      });
      if ("foes".equals(System.getProperty("huntercampaign.views"))) {
         NeoForge.EVENT_BUS.register(new FoeShots());
      }
   }
}
