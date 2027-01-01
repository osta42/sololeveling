package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter3Pictures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Pictures of Madder: :campaign:runViewsClient -Pviews=chapter3, with -Pdir=land on the real land of seed 3220. What is seen and
 * who stands there is {@link Chapter3Pictures}'.
 */
final class Chapter3Shots {
   private int titled, stood, t, i, drawn;
   private boolean begun, done, started;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      if (this.done) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (!this.begun) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titled == 60) {
            this.begun = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(12);
            mc.options.hideGui = true;
            mc.getWindow().setWindowed(1600, 900);
            String name = "madder-" + System.currentTimeMillis() / 1000;
            GameRules rules = new GameRules();
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            boolean land = ModList.get().isLoaded("tectonic");
            mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.CREATIVE, false, Difficulty.NORMAL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(3220L, true, false),
               registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(land ? WorldPresets.NORMAL : WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
         if (mc.screen != null && ++this.stood % 60 == 0) {
            int skip = mc.screen instanceof BackupConfirmScreen ? 1 : mc.screen instanceof ConfirmScreen ? 0 : -1;
            if (skip >= 0) {
               ((Button)mc.screen.children().stream().filter(c -> c instanceof Button).skip(skip).findFirst().orElseThrow()).onPress();
            }
         }
         return;
      }
      if (++this.stood < 100) {
         return;
      }
      mc.mouseHandler.releaseMouse();
      if (mc.screen != null) {
         mc.setScreen(null);
      }
      var server = mc.getSingleplayerServer();
      if (!this.started) {
         this.started = true;
         server.execute(() -> Chapter3Pictures.prepare(server.getPlayerList().getPlayers().getFirst()));
         return;
      }
      if (!Chapter3Pictures.ready) {
         return;
      }
      if (this.i >= Chapter3Pictures.VIEWS.size()) {
         this.done = true;
         Campaign.LOG.info("[madder shots] done");
         mc.stop();
         return;
      }
      int n = this.i;
      if (this.t++ == 0) {
         this.drawn = 0;
         server.execute(() -> Chapter3Pictures.stand(server.getPlayerList().getPlayers().getFirst(), n));
      }
      int still = Chapter3Pictures.VIEWS.get(n).still();
      if (this.t > still) {
         boolean far = mc.level.getChunkSource().getLoadedChunksCount() >= 480;
         boolean all = far && mc.levelRenderer.countRenderedSections() > 5 && mc.levelRenderer.hasRenderedAllSections();
         if (all || ++this.drawn > (far ? 200 : 2400)) {
            String name = "madder-" + Chapter3Pictures.VIEWS.get(n).name() + ".png";
            Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[madder shots] {}", name));
            this.t = 0;
            this.i++;
         }
      }
   }
}
