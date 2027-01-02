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
   static final net.minecraft.client.KeyMapping JOURNAL = new net.minecraft.client.KeyMapping("key.hunter_campaign.journal", org.lwjgl.glfw.GLFW.GLFW_KEY_HOME, "key.categories.hunter_campaign");

   public CampaignClient(IEventBus bus) {
      PeopleClient.init(bus);
      FoesClient.init(bus);
      ScenesClient.init(bus);
      Chapter2Client.init(bus);
      Chapter3Client.init(bus);
      Chapter4Client.init(bus);
      Chapter5Client.init(bus);
      EndingClient.init(bus);
      TunesClient.init();
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> event.registerLayerDefinition(TessModel.LAYER, TessModel::layer));
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(Campaign.TESS.get(), TessRender::new));
      bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> event.registerLayerDefinition(RuddockModel.LAYER, () -> TessModel.layer(RuddockParts.ALL)));
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(Campaign.RUDDOCK.get(), RuddockModel.Render::new));
      bus.addListener((RegisterGuiLayersEvent event) -> event.registerBelowAll(Campaign.id("fell"), FellHud::draw));
      NeoForge.EVENT_BUS.addListener(FellHud::tick);
      com.huntercampaign.Steps.fell = FellHud::take;
      bus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(Campaign.id("talk"), TalkHud::draw));
      bus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(Campaign.id("goal"), GoalHud::draw));
      bus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) -> event.register(JOURNAL));
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event) -> {
         while (JOURNAL.consumeClick()) {
            net.minecraft.client.Minecraft.getInstance().setScreen(new JournalScreen());
         }
      });
      com.huntercampaign.Steps.goal = GoalHud::take;
      com.huntercampaign.Who.known = known -> JournalScreen.people = known.people();
      com.huntercampaign.Steps.card = GoalHud::take;
      Talk.shown = TalkScreen::show;
      Talk.passed = TalkHud::say;
      if (Boolean.getBoolean("huntercampaign.shots")) {
         NeoForge.EVENT_BUS.register(new TessShots());
      }
   }
}
