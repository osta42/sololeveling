package com.huntercampaign.client;

import com.huntercampaign.people.People;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Models and renderers of the package "people". Owned by its builder. */
final class PeopleClient {
   private PeopleClient() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(People.FOLK.get(), context ->
         new HumanoidMobRenderer<com.huntercampaign.people.Folk, HumanoidModel<com.huntercampaign.people.Folk>>(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.45F) {
            @Override
            public ResourceLocation getTextureLocation(com.huntercampaign.people.Folk one) {
               return ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");
            }
         }));
   }
}
