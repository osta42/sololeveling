package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.Spire;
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
import org.slf4j.Logger;

/**
 * The Spire's screenshot run (gradle --offline runSpireClient): opens a NORMAL world with Hollow Crown loaded beside
 * this mod, flies to fixed views of the tower, opens the floor menu, saves run/spire/screenshots/spire-*.png and quits.
 * Only with -Dsololeveling.spireshots=true. The window opens on the primary display.
 */
public final class SpireShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling spireshots] ";
   private static final String WORLD = "sl-spireshots";
   private static final int WAIT = Integer.getInteger("sololeveling.spireshots.wait", 300);
   private static final String ONLY = System.getProperty("sololeveling.spireshots.only", "");

   /**
    * x, z from the centre; y above the Spire's ground floor. time is the time of day. menu: 0 none, otherwise the
    * floors cleared plus one (so 1 shows a new hunter's menu), with the menu open in the picture.
    */
   private record View(String name, double x, double y, double z, float yaw, float pitch, int time, int menu) {
   }

   // yaw: 0 looks south (+z), 90 west, 180 north, -90 east. pitch: below 0 looks UP.
   private static final View[] ALL = {
      new View("far-south", 0, 250, 520, 180, -4, 5000, 0),
      new View("far-southwest", -330, 170, 330, -135, -14, 5000, 0),
      new View("valley-west-gate", -330, 30, 0, -90, -24, 5000, 0),
      new View("above", 150, 520, 150, 135, 40, 5000, 0),
      new View("foot", 40, 6, 120, 160, -38, 5000, 0),
      new View("gate", 9, 5, 104, 174, -12, 5000, 0),
      new View("crown", 70, 500, 70, 135, -12, 5000, 0),
      new View("hall", 0, 4, 34, 180, -14, 5000, 0),
      new View("hall-up", 6, 2, 6, 180, -80, 5000, 0),
      new View("night", -260, 120, 300, -139, -26, 18000, 0),
      new View("dusk", 300, 60, 260, 131, -30, 12600, 0),
      new View("menu-new", 0, 2, 12, 180, 0, 5000, 1),
      new View("menu-mid", 0, 2, 12, 180, 0, 5000, 38),
      new View("menu-done", 0, 2, 12, 180, 0, 5000, 101)};
   private static final View[] VIEWS = java.util.Arrays.stream(ALL).filter(view -> view.name.startsWith(ONLY)).toArray(View[]::new);

   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, t;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.worldStarted) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titleTicks == 100) {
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
         if (++this.waitTicks > 20 * 600) {
            LOG.error(P + "the world did not load");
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
         LOG.info(P + "done");
         mc.stop();
         return;
      }
      View view = VIEWS[i];
      if (phase == 0) {
         mc.setScreen(null);
         mc.options.hideGui = true;
         mc.options.renderDistance().set(32);
         mc.options.guiScale().set(view.menu > 0 ? Integer.getInteger("sololeveling.spireshots.scale", 3) : 0);
         mc.resizeDisplay();
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            int base = Spire.state(level).base();
            level.setDayTime(view.time);
            level.setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, view.x + 0.5, base + view.y, view.z + 0.5, Set.of(), view.yaw, view.pitch);
            if (view.menu > 0) {
               SpireShotsHook.menu(player, view.menu - 1);
            }
            LOG.info(P + "view {} (ground floor y {})", view.name, base);
         });
      } else if (phase == WAIT - 5) {
         String name = "spire-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
      }
   }

   private void startWorld(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            LOG.warn(P + "could not clear the old world", e);
         }
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(Long.getLong("sololeveling.seed", 1L), false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
