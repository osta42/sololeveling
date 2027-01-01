package com.huntercampaign.client;

import com.huntercampaign.foes.Foes;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Models and renderers of the package "foes". Owned by its builder. */
final class FoesClient {
   private FoesClient() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
         for (var type : java.util.List.of(Foes.SWORD, Foes.SHIELD, Foes.WAITER, Foes.OVERSEER, Foes.COLD, Foes.WEIGHER, Foes.CAPTIVE)) {
            event.registerEntityRenderer(type.get(), NoopRenderer::new);
         }
      });
   }
}
