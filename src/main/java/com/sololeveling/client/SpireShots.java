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
      new View("whole", -170, 120, 170, -135, 0, 5000, 0),
      new View("above", 110, 330, 110, 135, 50, 5000, 0),
      new View("foot", 30, 4, 84, 160, -30, 5000, 0),
      new View("gate", 7, 1, 62, 174, -14, 5000, 0),
      new View("crown", 50, 235, 50, 135, -8, 5000, 0),
      new View("hall", 0, 3, 24, 180, -8, 5000, 0),
      new View("hall-up", 5, 2, 5, 180, -75, 5000, 0),
      new View("night", -170, 120, 170, -135, 0, 18000, 0),
      new View("dusk", 170, 120, 170, 135, 0, 12600, 0),
      new View("menu-new", 0, 2, 12, 180, 0, 5000, 1),
      new View("menu-mid", 0, 2, 12, 180, 0, 5000, 15),
      new View("menu-boss", 0, 2, 12, 180, 0, 5000, 20),
      new View("menu-done", 0, 2, 12, 180, 0, 5000, 41),
      // a negative menu enters that floor in the pocket space
      new View("floor-placeholder", 0, 2, 12, 180, 0, 5000, -3),
      // the eight landscapes (-Ponly=land, or land-3 for one): at the entry, above it, and from the north
      land(1, 1), land(1, 1001), land(1, 2001), land(2, 6), land(2, 1006), land(2, 2006), land(3, 11), land(3, 1011), land(3, 2011),
      land(4, 16), land(4, 1016), land(4, 2016), land(5, 21), land(5, 1021), land(5, 2021), land(6, 26), land(6, 1026), land(6, 2026),
      land(7, 31), land(7, 1031), land(7, 2031), land(8, 36), land(8, 1036), land(8, 2036)};

   private static View land(int landscape, int floor) {
      return new View("land-" + landscape + "-" + (floor / 1000 == 0 ? "a" : floor / 1000 == 1 ? "b" : "c"), 0, 2, 12, 180, 0, 5000, -floor);
   }
   private static final View[] VIEWS = java.util.Arrays.stream(ALL).filter(view -> java.util.Arrays.stream(ONLY.split(",")).anyMatch(view.name::startsWith)).toArray(View[]::new);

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
            } else if (view.menu < 0) {
               SpireShotsHook.floor(player, -view.menu);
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
