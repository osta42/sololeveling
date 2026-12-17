package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * The screenshot run (gradle --offline :hollowcrown:runShotsClient): opens a normal world, flies to fixed views of
 * the region, saves hollowcrown/run/shots/screenshots/hc-*.png and quits. Only with -Dhollowcrown.shots=true.
 */
public final class Shots {
   private static final String WORLD = "hollowcrown-shots";
   /** Ticks at each view before its picture: time for the chunks to be made and drawn. */
   private static final int WAIT = 500;

   private record View(String name, double x, double y, double z, float yaw, float pitch) {
   }

   // yaw: 0 looks south (+z), 90 west, 180 north, -90 east
   private static final View[] VIEWS = {
         new View("valley-from-south", 0, 330, 760, 180, 28),
         new View("palace-west-gate", -352, 112, 6, -90, 4),
         new View("great-lake", 520, 135, 20, 180, 22),
         new View("royal-pass-from-west", -1640, 190, 0, -90, 2),
         new View("royal-pass-inside", -1150, 122, -40, -90, -8),
         new View("frost-from-north", 0, 250, -1680, 0, -10),
         new View("frost-switchbacks", 60, 330, -1330, 30, 20),
         new View("ember-from-east", 1700, 250, 0, 90, -6),
         new View("ember-ravine", 1150, 140, 30, 90, -10),
         new View("verdant-from-south", 0, 250, 1700, 180, -8),
         new View("greywaste-camp", -2228, 96, 10, -90, 2),
         new View("greywaste-signpost", -2462, 92, 5, -90, 0),
         new View("edge-blend", 3190, 170, 0, 90, 18)};

   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, t;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.worldStarted) {
         if (mc.screen instanceof TitleScreen && ++this.titleTicks == 40) {
            this.worldStarted = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            this.startWorld(mc);
         }
         return;
      }
      if (this.done) {
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         if (++this.waitTicks > 20 * 400) {
            HollowCrown.LOG.error("[hollowcrown shots] the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      if (++this.worldTicks < 60) {
         return;
      }
      var server = mc.getSingleplayerServer();
      int i = this.t / WAIT, phase = this.t % WAIT;
      this.t++;
      if (i >= VIEWS.length) {
         this.done = true;
         HollowCrown.LOG.info("[hollowcrown shots] done");
         mc.stop();
         return;
      }
      View view = VIEWS[i];
      if (phase == 0) {
         mc.options.hideGui = true;
         mc.options.renderDistance().set(24);
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            level.setDayTime(5000);
            level.setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, view.x, view.y, view.z, Set.of(), view.yaw, view.pitch);
         });
      } else if (phase == WAIT - 5) {
         String name = "hc-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[hollowcrown shots] {}", name));
      }
   }

   private void startWorld(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            HollowCrown.LOG.warn("[hollowcrown shots] could not clear the old world", e);
         }
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(Long.getLong("hollowcrown.seed", 1L), false, false),
            registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
