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

   // ---------------------------------------------------------------- what the cloths cost

   private static final String[] MEASURED = {"square", "coloured-square", "cellar"};
   private static final String[] HOW = {"no cloths", "all in full", "as played"};
   private final double[][] best = new double[3][3], sum = new double[3][3];
   private final int[][] cloths = new int[3][3];
   private final java.util.List<Long> frames = new java.util.ArrayList<>();
   private int place, round, wait;
   private boolean there;

   @SubscribeEvent
   public void onFrame(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event) {
      if (this.there) {
         this.frames.add(System.nanoTime());
      }
   }

   /** Three places, three ways to draw, five turns of two seconds each, one after another so that whatever else the PC does hits all alike. */
   private boolean measure(Minecraft mc, net.minecraft.server.MinecraftServer server) {
      if (this.place >= MEASURED.length) {
         Chapter3ClothRender.mode = 2;
         return false;
      }
      if (!this.there) {
         if (this.wait++ == 0) {
            mc.options.enableVsync().set(false);
            mc.options.framerateLimit().set(260);
            mc.getWindow().setFramerateLimit(260);
            String name = MEASURED[this.place];
            server.execute(() -> Chapter3Pictures.stand(server.getPlayerList().getPlayers().getFirst(), Chapter3Pictures.find(name)));
         }
         if (this.wait > 160) {
            this.there = true;
            this.wait = this.round = 0;
            this.frames.clear();
         }
         return true;
      }
      if (this.wait == 0) {
         Chapter3ClothRender.mode = this.round % 3;
      }
      if (this.wait == 8) {
         this.frames.clear();
         Chapter3ClothRender.shown = 0;
      }
      if (++this.wait < 48) {
         return true;
      }
      int how = this.round % 3, n = this.frames.size() - 1;
      double ms = n < 1 ? 999 : (this.frames.get(n) - this.frames.get(0)) / 1.0E6 / n;
      this.sum[this.place][how] += ms;
      this.best[this.place][how] = this.best[this.place][how] == 0 ? ms : Math.min(ms, this.best[this.place][how]);
      this.cloths[this.place][how] = Chapter3ClothRender.shown / Math.max(1, n);
      this.wait = 0;
      if (++this.round >= 15) {
         for (int i = 0; i < 3; i++) {
            Campaign.LOG.info("[madder frames] {}, {}: {} ms a frame on average, {} at best, {} cloths drawn", MEASURED[this.place], HOW[i], String.format("%.2f", this.sum[this.place][i] / 5), String.format("%.2f", this.best[this.place][i]), this.cloths[this.place][i]);
         }
         this.there = false;
         this.wait = this.round = 0;
         this.place++;
      }
      return true;
   }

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
      if (this.i >= Chapter3Pictures.VIEWS.size() && this.measure(mc, server)) {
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
