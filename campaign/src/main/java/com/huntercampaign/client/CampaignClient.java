package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Talk;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Campaign.MODID, dist = Dist.CLIENT)
public final class CampaignClient {
   public CampaignClient(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> event.registerLayerDefinition(TessModel.LAYER, TessModel::layer));
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(Campaign.TESS.get(), TessRender::new));
      bus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(Campaign.id("talk"), TalkHud::draw));
      Talk.shown = TalkScreen::show;
      Talk.passed = TalkHud::say;
      if (Boolean.getBoolean("huntercampaign.shots")) {
         NeoForge.EVENT_BUS.register(new TessShots());
      }
   }
}
