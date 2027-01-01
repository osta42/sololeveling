package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter2Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Chapter 2 on the real land of seed 3220: :campaign:runViewsClient -Pviews=chapter2land -Pdir=land makes the world chapter2-land
 * anew, and chapters/Chapter2Test plays both its runs there. This goes along behind the hunter and takes a picture at each beat.
 */
final class Chapter2Land {
   private int titled, stood, left, since;
   private boolean begun;
   private String last = "";

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.begun) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titled == 60) {
            this.begun = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(10);
            mc.options.hideGui = true;
            mc.getWindow().setWindowed(1280, 720);
            world(mc);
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
      if (mc.screen != null && !(mc.screen instanceof LevelLoadingScreen)) {
         mc.setScreen(null);
      }
      if (Chapter2Test.finished) {
         if (++this.left == 60) {
            mc.stop();
         }
         return;
      }
      var server = mc.getSingleplayerServer();
      server.execute(() -> {
         Entity hunter = Chapter2Test.hunter();
         var eyes = server.getPlayerList().getPlayers().stream().filter(one -> one.getUUID().equals(mc.player.getUUID())).findFirst().orElse(null);
         if (hunter == null || eyes == null) {
            return;
         }
         eyes.setGameMode(GameType.SPECTATOR);
         Vec3 from = hunter.getEyePosition();
         eyes.teleportTo(server.overworld(), from.x, from.y - eyes.getEyeHeight() + 0.15, from.z, java.util.Set.of(), hunter.getYHeadRot(), hunter.getXRot());
      });
      String now = Chapter2Test.where();
      if (!now.equals(this.last)) {
         this.last = now;
         this.since = 0;
      } else if (++this.since == 16 && !now.isEmpty()) {
         String name = "c2-play-" + now.replaceAll("[^a-zA-Z0-9]+", "-") + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[chapter2 land] {}", name));
      }
   }

   private static void world(Minecraft mc) {
      String name = "chapter2-land";
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(name);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (java.io.IOException e) {
            Campaign.LOG.warn("[chapter2 land] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SPECTATOR, false, Difficulty.NORMAL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(3220L, true, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
