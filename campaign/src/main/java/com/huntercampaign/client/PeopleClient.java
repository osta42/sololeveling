package com.huntercampaign.client;

import com.huntercampaign.people.Look;
import com.huntercampaign.people.People;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Models and renderers of the package "people". Owned by its builder. */
final class PeopleClient {
   private PeopleClient() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> Look.ALL.forEach((who, look) -> event.registerLayerDefinition(PeopleModel.layer(who), () -> PeopleModel.build(look))));
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(People.FOLK.get(), PeopleRender::new));
      if (System.getProperty("huntercampaign.views", "").equals("people")) {
         NeoForge.EVENT_BUS.register(new PeopleShots());
      }
   }
}
