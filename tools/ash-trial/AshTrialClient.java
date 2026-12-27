package com.sololeveling.client;

import com.sololeveling.AshTrial;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** The seeing half of {@link AshTrial}: makes the world, takes the pictures it asks for, and closes the game. Only in the game while tools/ash-trial.sh runs. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class AshTrialClient {
   private static final boolean ON = System.getProperty("sololeveling.ashtrial") != null;
   private static boolean started, over;
   private static int title, wait;

   private AshTrialClient() {
   }

   @SubscribeEvent
   static void tick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!ON || over) {
         return;
      }
      if (!started) {
         if (mc.getOverlay() == null && mc.level == null && ++title == 80) {
            started = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            mc.options.renderDistance().set(14);
            mc.options.simulationDistance().set(10);
            LevelSettings settings = new LevelSettings("ash-trial", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("ash-trial", settings, new WorldOptions(1L, false, false),
               registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
         }
         return;
      }
      if (AshTrial.over) {
         over = true;
         mc.stop();
         return;
      }
      if (mc.level == null || mc.player == null || mc.screen instanceof LevelLoadingScreen) {
         return;
      }
      AshTrial.ready = true;
      if (mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen)) {
         mc.setScreen(null);
      }
      String shot = AshTrial.shot;
      if (shot == null) {
         wait = 0;
         return;
      }
      mc.options.hideGui = !shot.contains("hud");
      mc.options.setCameraType(shot.contains("back") ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
      if (++wait == AshTrial.settle) {
         Screenshot.grab(mc.gameDirectory, shot + ".png", mc.getMainRenderTarget(), msg -> {
         });
         AshTrial.shot = null;
      }
   }
}
