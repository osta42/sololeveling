package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter5Bird;
import com.huntercampaign.chapters.Chapter5Looks;
import com.huntercampaign.chapters.Chapter5Net;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.Look;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;

/** What chapter 5 draws. Owned by its builder. */
final class Chapter5Client {
   private static Chapter5People people;

   private Chapter5Client() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
         for (String who : Chapter5Looks.EVERY) {
            event.registerLayerDefinition(Chapter5Body.layer(who), () -> Chapter5Body.build(Chapter5People.parts(who), 128, who.equals("ivo") ? Chapter5Parts.ivo().h() : FolkParts.of(Look.of(who)).h()));
         }
         event.registerLayerDefinition(Chapter5Body.layer("bird"), () -> Chapter5Body.build(Chapter5Parts.bird().parts(), Chapter5Parts.bird().w(), Chapter5Parts.bird().h()));
      });
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(Chapter5Bird.TYPE.get(), Chapter5BirdRender::new));
      bus.addListener((EntityRenderersEvent.AddLayers event) -> people = new Chapter5People(event.getContext()));
      bus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(Campaign.id("c5_signs"), Chapter5Hud::draw));
      Chapter5Net.signed = Chapter5Hud::take;
      Chapter5Air.init();
      // everybody of this chapter is one of the people, but has pictures and, if he is Ivo, a body of their own
      NeoForge.EVENT_BUS.addListener((RenderLivingEvent.Pre<?, ?> event) -> {
         if (event.getEntity() instanceof Folk one && people != null && people.has(one.who()) && event.getRenderer() != people) {
            event.setCanceled(true);
            if (!one.gone()) {
               float partial = event.getPartialTick();
               people.render(one, net.minecraft.util.Mth.rotLerp(partial, one.yRotO, one.getYRot()), partial, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
            }
         }
      });
      if (System.getProperty("huntercampaign.views", "").equals("chapter5")) {
         NeoForge.EVENT_BUS.register(new Chapter5Shots());
      }
   }
}
