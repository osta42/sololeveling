package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.scenes.ScenesTest;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Chapter 1 on the real land of seed 3220: :campaign:runViewsClient -Pviews=scenesland -Pdir=land makes the world, and ScenesTest
 * plays its runs in it. This one goes along behind the hunter and takes a picture at every new beat that is worth one.
 */
final class SceneLand {
   private int titled, stood, left;
   private boolean begun;
   private String last = "";
   private int since;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.begun) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titled == 60) {
            this.begun = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(10);
            mc.options.hideGui = true;
            mc.getWindow().setWindowed(1600, 900);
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
      if (ScenesTest.finished) {
         if (++this.left == 60) {
            mc.stop();
         }
         return;
      }
      var server = mc.getSingleplayerServer();
      server.execute(() -> {
         Entity hunter = ScenesTest.hunter();
         var eyes = server.getPlayerList().getPlayers().stream().filter(one -> one.getUUID().equals(mc.player.getUUID())).findFirst().orElse(null);
         if (hunter == null || eyes == null) {
            return;
         }
         eyes.setGameMode(GameType.SPECTATOR);
         net.minecraft.world.phys.Vec3 from = hunter.getEyePosition().add(0.0, 0.15, 0.0), to = ScenesTest.sight().subtract(from);
         eyes.teleportTo(server.overworld(), from.x, from.y - eyes.getEyeHeight(), from.z, java.util.Set.of(), (float)Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0F, (float)-Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
      });
      String now = ScenesTest.where();
      if (!now.equals(this.last)) {
         this.last = now;
         this.since = 0;
      } else if (++this.since == 14 && !now.isEmpty()) {
         String name = "land-" + now.replaceAll("[^a-zA-Z0-9]+", "-") + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[scene land] {}", name));
      }
   }

   private static void world(Minecraft mc) {
      String name = "scene-land";
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(name);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (java.io.IOException e) {
            Campaign.LOG.warn("[scene land] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SPECTATOR, false, Difficulty.NORMAL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(3220L, true, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
