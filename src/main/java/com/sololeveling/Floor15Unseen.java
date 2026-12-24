package com.sololeveling;

import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client only: the places where the Broodmother can be struck ({@link Floor15Part}) are drawn by nothing. */
@EventBusSubscriber(modid = SoloLeveling.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class Floor15Unseen {
   private Floor15Unseen() {
   }

   @SubscribeEvent
   public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
      if (Floor15.PART != null) {
         event.registerEntityRenderer(Floor15.PART.get(), NoopRenderer::new);
      }
   }
}
