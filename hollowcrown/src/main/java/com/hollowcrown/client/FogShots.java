package com.hollowcrown.client;

import com.hollowcrown.FogWall;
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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * The fog wall's own test run (gradle --offline :hollowcrown:runFogShotsClient): opens a normal world, looks at the
 * wall from outside, inside and within, walks a survival player into it, lifts it, and saves
 * hollowcrown/run/shots/screenshots/hc-fog-*.png. What the wall did to the player is written to the log as
 * "[fog test]" lines. Only with -Dhollowcrown.fogshots=true.
 */
public final class FogShots {
   private static final String WORLD = "hollowcrown-fogshots";
   private static final long DAY = 5000, DUSK = 12600, NIGHT = 18000;

   /**
    * One step: stand `up` blocks above the ground `r` blocks east of the centre (at z), look, wait, take the picture.
    * `command` is run first, as the server. A step without a name takes no picture.
    */
   private record Step(String name, double r, double z, double up, float yaw, float pitch, long time, int ticks, String command) {
   }

   // yaw: 0 looks south (+z), 90 west (towards the centre from here), -90 east (outwards); pitch below 0 looks UP
   private static final Step[] ALL_STEPS = {
         new Step("edge-of-sight", 3200, 0, 6, 90, -6, DAY, 500, null),
         new Step("outside", 3135, 0, 4, 90, -14, DAY, 500, null),
         new Step("outside-along", 3110, -60, 10, 50, -10, DAY, 400, null),
         new Step("foot", 3052, 0, 2, 90, -12, DAY, 400, null),
         new Step("entering", 3026, 0, 2, 90, 0, DAY, 200, null),
         new Step("within", 3000, 0, 2, 90, 0, DAY, 200, null),
         new Step("within-looking-up", 3004, 0, 2, 40, -35, DAY, 120, null),
         new Step("inside-foot", 2950, 0, 2, -90, -12, DAY, 400, null),
         new Step("inside", 2700, 0, 14, -90, -6, DAY, 500, null),
         new Step("from-above", 3130, 0, 300, 90, 40, DAY, 500, null),
         new Step("dusk", 3130, 0, 4, 90, -14, DUSK, 400, null),
         new Step("night", 3130, 0, 4, 90, -14, NIGHT, 200, null),
         // the rules: a survival player set down in the fog, then one walking speed deep; the log says where they ended
         new Step("thrown-back", 3014, 0, 0, 90, 0, DAY, 60, "gamemode survival @a"),
         new Step(null, 3003, 0, 0, 90, 0, DAY, 60, null),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 200, "gamemode creative @a"),
         // the lifting, as the hunter who earns the skill sees it
         new Step("lifting-1", 3130, 0, 4, 90, -14, DAY, 55, "hollowcrown fog lift @a"),
         new Step("lifting-2", 3130, 0, 4, 90, -14, DAY, 50, null),
         new Step("lifted", 3130, 0, 4, 90, -14, DAY, 120, null),
         new Step("lifted-walked-through", 3000, 0, 2, 90, 0, DAY, 200, "gamemode survival @a"),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 20, "gamemode creative @a"),
         // with Solo Leveling in run/shots/mods: the System sets the quest at the warning, and level 85 gives the skill
         new Step(null, 3130, 0, 4, 90, -14, DAY, 30, "hollowcrown fog restore @a"),
         new Step("sys-quest", 3042, 0, 0, 90, -4, DAY, 70, "gamemode survival @a"),
         new Step("sys-thrown", 3014, 0, 0, 90, -4, DAY, 50, null),
         new Step("sys-skill", 3120, 0, 0, 90, -10, DAY, 75, "system level @p 85"),
         new Step("sys-lifted", 3120, 0, 0, 90, -10, DAY, 200, null),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 20, "gamemode creative @a")};
   private static final Step[] STEPS = java.util.Arrays.stream(ALL_STEPS)
         .filter(step -> step.name == null || step.name.startsWith(System.getProperty("hollowcrown.shots.only", "")))
         .filter(step -> net.neoforged.fml.ModList.get().isLoaded("solo_leveling") || !(step.name != null && step.name.startsWith("sys") || step.command != null && step.command.startsWith("system"))).toArray(Step[]::new);

   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, step, t;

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
         if (++this.waitTicks > 20 * 400) {
            HollowCrown.LOG.error("[fog test] the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) {
         // another window took the focus: the pause menu would stop the world and sit in every picture
         mc.setScreen(null);
      }
      mc.options.pauseOnLostFocus = false;
      if (++this.worldTicks < 60) {
         return;
      }
      if (this.step >= STEPS.length) {
         this.done = true;
         HollowCrown.LOG.info("[fog test] done");
         mc.stop();
         return;
      }
      var server = mc.getSingleplayerServer();
      Step now = STEPS[this.step];
      int phase = this.t++;
      if (phase == 0) {
         long handle = mc.getWindow().getWindow();
         if (mc.getWindow().getWidth() < 1500) {
            // the window was minimised or never took its size: pictures would come out 1 pixel wide
            org.lwjgl.glfw.GLFW.glfwRestoreWindow(handle);
            mc.getWindow().setWindowed(1600, 900);
         }
         mc.options.hideGui = now.name == null || !now.name.startsWith("thrown") && !now.name.startsWith("sys");
         mc.options.renderDistance().set(Integer.getInteger("hollowcrown.shots.distance", 12));
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            if (now.command != null) {
               server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), now.command);
            }
            level.setDayTime(now.time);
            level.setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            level.getChunk((int) now.r >> 4, (int) now.z >> 4);
            double y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) now.r, (int) now.z) + now.up;
            player.getAbilities().flying = player.isCreative();
            player.onUpdateAbilities();
            player.teleportTo(level, now.r + 0.5, y, now.z + 0.5, Set.of(), now.yaw, now.pitch);
         });
      } else if (phase == now.ticks - 5) {
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            HollowCrown.LOG.info("[fog test] step {} fps={} set at r={}: now r={} health={}/{} lifted={} mode={}", now.name, mc.getFps(), now.r,
                  String.format("%.1f", Math.sqrt(player.getX() * player.getX() + player.getZ() * player.getZ())), player.getHealth(), player.getMaxHealth(),
                  FogWall.lifted(player), player.gameMode.getGameModeForPlayer());
         });
         if (now.name != null) {
            String file = "hc-fog-" + now.name + ".png";
            Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[fog test] {}", file));
         }
      } else if (phase >= now.ticks) {
         this.step++;
         this.t = 0;
      }
   }

   private void startWorld(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves) && !Boolean.getBoolean("hollowcrown.shots.keep")) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            HollowCrown.LOG.warn("[fog test] could not clear the old world", e);
         }
      }
      if (Files.exists(saves)) {
         mc.createWorldOpenFlows().openWorld(WORLD, () -> mc.setScreen(new TitleScreen()));
         return;
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(Long.getLong("hollowcrown.seed", 1L), false, false),
            registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
