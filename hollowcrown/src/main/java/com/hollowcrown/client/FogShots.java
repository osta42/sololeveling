package com.hollowcrown.client;

import com.hollowcrown.FogWall;
import com.hollowcrown.HollowCrown;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.opengl.GL33;

/**
 * The fog wall's own test run (gradle --offline :hollowcrown:runFogShotsClient): opens a normal world, looks at the
 * wall from outside, inside and within, walks a survival player into it, lifts it, and saves
 * hollowcrown/run/shots/screenshots/hc-fog-*.png, with what the wall costs a frame. What the wall did to the player is written to the log as
 * "[fog test]" lines. Only with -Dhollowcrown.fogshots=true.
 */
public final class FogShots {
   private static final String WORLD = "hollowcrown-fogshots";
   private static final long DAY = 5000, DUSK = 12600, NIGHT = 18000;

   /**
    * One step: stand `up` blocks above the ground `r` blocks from the centre at `z`, look, wait, take the picture.
    * `command` is run first, as the server; `shaders NAME` instead puts on a shader pack (`shaders off`: none).
    * A step without a name takes no picture. With `at` above 0 the picture is taken that many seconds into the opening.
    */
   private record Step(String name, double r, double z, double up, float yaw, float pitch, long time, int ticks, String command, float at) {
      Step(String name, double r, double z, double up, float yaw, float pitch, long time, int ticks, String command) {
         this(name, r, z, up, yaw, pitch, time, ticks, command, 0);
      }
   }

   // yaw: 0 looks south (+z), 90 west (towards the centre from here), -90 east (outwards); pitch below 0 looks UP
   private static final Step[] LOOKS = {
         new Step("out-150", 3170, 0, 4, 90, -14, DAY, 400, null),
         new Step("out-50", 3070, 0, 2, 90, -8, DAY, 300, null),
         new Step("out-30", 3050, 0, 2, 90, -14, DAY, 300, null),
         new Step("out-along", 3110, -60, 10, 40, -10, DAY, 300, null),
         new Step("out-hill", 3190, 0, 70, 70, 0, DAY, 300, null),
         new Step("above", 3130, 0, 300, 90, 40, DAY, 300, null),
         new Step("dusk", 3130, 0, 4, 90, -14, DUSK, 160, null),
         new Step("night", 3130, 0, 4, 90, -14, NIGHT, 160, null),
         new Step("night-50", 3070, 0, 2, 90, -8, NIGHT, 160, null),
         new Step("night-30", 3050, 0, 2, 90, -14, NIGHT, 160, null),
         new Step("within", 3000, 0, 2, 90, 0, DAY, 160, null),
         new Step("ash-150", 2850, 0, 3, -90, -12, DAY, 400, null)};
   private static final Step[] FAR = {new Step("far-400", 3400, 0, 8, 90, -6, DAY, 900, null)};
   private static final Step[] OPENING = {
         new Step(null, 3130, 0, 4, 90, -14, DAY, 160, "hollowcrown fog restore @a"),
         new Step("open-1", 3130, 0, 4, 90, -14, DAY, 400, "hollowcrown fog lift @a", 1),
         new Step("open-3", 3130, 0, 4, 90, -14, DAY, 400, null, 3),
         new Step("open-5", 3130, 0, 4, 90, -14, DAY, 400, null, 5),
         new Step("open-7", 3130, 0, 4, 90, -14, DAY, 400, null, 7),
         new Step("open-9", 3130, 0, 4, 90, -14, DAY, 400, null, 9),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 220, "hollowcrown fog restore @a")};
   private static final Step[] RULES = {
         // the rules: a survival player set down in the fog, then one walking speed deep; the log says where they ended
         new Step("thrown-back", 3014, 0, 0, 90, 0, DAY, 60, "gamemode survival @a"),
         new Step(null, 3003, 0, 0, 90, 0, DAY, 60, null),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 100, "gamemode creative @a"),
         // the show waits: earned far off it must not start, nor when looking away; then it starts by itself, once
         new Step("held-far", 3400, 0, 4, 90, -14, DAY, 100, "hollowcrown fog lift @a"),
         new Step("held-away", 3130, 0, 4, -90, 0, DAY, 100, null),
         new Step("held-seen", 3130, 0, 4, 90, -14, DAY, 100, null),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 220, "hollowcrown fog restore @a"),
         new Step(null, 3400, 0, 4, 90, -14, DAY, 60, "hollowcrown fog lift @a"),
         new Step("walked-in", 3000, 0, 2, 90, 0, DAY, 60, "gamemode survival @a"),
         new Step("walked-through", 3000, 0, 2, 90, 0, DAY, 160, null),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 200, "gamemode creative @a"),
         new Step("died", 3130, 0, 4, 90, -14, DAY, 160, "kill @a"),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 220, "hollowcrown fog restore @a")};
   private static final Step[] SYSTEM = {
         // with Solo Leveling in run/shots/mods: the System sets the quest at the warning, and level 85 gives the skill
         new Step("sys-quest", 3042, 0, 0, 90, -4, DAY, 70, "gamemode survival @a"),
         new Step("sys-thrown", 3014, 0, 0, 90, -4, DAY, 50, null),
         new Step("sys-skill", 3120, 0, 0, 90, -10, DAY, 75, "system level @p 85"),
         new Step("sys-lifted", 3120, 0, 0, 90, -10, DAY, 200, null),
         new Step(null, 3130, 0, 4, 90, -14, DAY, 20, "gamemode creative @a")};
   /** -Dhollowcrown.fogshots.sets=looks,opening,rules,far,system and ...packs=off;Name.zip: each pack is put on and all sets are gone through. */
   private static final Step[] STEPS = steps();

   private static Step[] steps() {
      List<Step> out = new ArrayList<>();
      String only = System.getProperty("hollowcrown.shots.only", "");
      for (String pack : System.getProperty("hollowcrown.fogshots.packs", "").split(";", -1)) {
         String tag = pack.isEmpty() || pack.equals("off") ? "" : pack.replaceAll("[^A-Za-z].*", "").toLowerCase(Locale.ROOT) + "-";
         if (!pack.isEmpty()) {
            out.add(new Step(null, 3130, 0, 4, 90, -14, DAY, 200, "shaders " + pack));
         }
         for (String set : System.getProperty("hollowcrown.fogshots.sets", "looks,opening,rules,system").split(",")) {
            Step[] steps = switch (set) {
               case "looks" -> LOOKS;
               case "far" -> FAR;
               case "opening" -> OPENING;
               case "rules" -> RULES;
               default -> net.neoforged.fml.ModList.get().isLoaded("solo_leveling") ? SYSTEM : new Step[0];
            };
            for (Step s : steps) {
               if (s.name == null || s.name.startsWith(only)) {
                  out.add(new Step(s.name == null ? null : tag + s.name, s.r, s.z, s.up, s.yaw, s.pitch, s.time, s.ticks, s.command, s.at));
               }
            }
         }
      }
      return out.toArray(Step[]::new);
   }

   // what the wall costs: the graphics card's and the processor's time between the first and the last to hear of its stage
   private final int[] marks = new int[2];
   private long began, spent, cardSpent;
   private int frames, cardFrames, fpsSum, fpsCount;
   private boolean asked;

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void before(RenderLevelStageEvent event) {
      if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
         if (this.marks[0] == 0) {
            GL33.glGenQueries(this.marks);
         }
         if (this.asked && GL33.glGetQueryObjecti(this.marks[1], GL33.GL_QUERY_RESULT_AVAILABLE) != 0) {
            this.cardSpent += GL33.glGetQueryObjecti64(this.marks[1], GL33.GL_QUERY_RESULT) - GL33.glGetQueryObjecti64(this.marks[0], GL33.GL_QUERY_RESULT);
            this.cardFrames++;
            this.asked = false;
         }
         this.began = System.nanoTime();
         if (!this.asked) {
            GL33.glQueryCounter(this.marks[0], GL33.GL_TIMESTAMP);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void after(RenderLevelStageEvent event) {
      if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
         if (!this.asked) {
            GL33.glQueryCounter(this.marks[1], GL33.GL_TIMESTAMP);
            this.asked = true;
         }
         this.spent += System.nanoTime() - this.began;
         this.frames++;
      }
   }

   /** Puts on a shader pack by Iris's own settings, asked for by name since Iris need not be there; the old one comes back at the end. */
   private static String wasPack;
   private static boolean wasOn;

   private static void shaders(String name, boolean end) {
      try {
         Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
         Object config = iris.getMethod("getIrisConfig").invoke(null);
         if (wasPack == null) {
            wasPack = ((java.util.Optional<?>) config.getClass().getMethod("getShaderPackName").invoke(config)).map(Object::toString).orElse("");
            wasOn = (Boolean) config.getClass().getMethod("areShadersEnabled").invoke(config);
         }
         boolean on = end ? wasOn : !name.equals("off");
         if (end || on) {
            config.getClass().getMethod("setShaderPackName", String.class).invoke(config, end ? wasPack : name);
         }
         config.getClass().getMethod("setShadersEnabled", boolean.class).invoke(config, on);
         config.getClass().getMethod("save").invoke(config);
         if (!end) {
            iris.getMethod("reload").invoke(null);
         }
         HollowCrown.LOG.info("[fog test] shaders {}", end ? "put back to " + wasPack : name);
      } catch (ReflectiveOperationException e) {
         HollowCrown.LOG.warn("[fog test] no shader pack: {}", e.toString());
      }
   }

   private boolean worldStarted, done, shot;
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
      if (mc.player.isDeadOrDying()) {
         mc.player.respawn();
      }
      if (++this.worldTicks < 60) {
         return;
      }
      if (this.step >= STEPS.length) {
         this.done = true;
         if (wasPack != null) {
            shaders("", true);
         }
         HollowCrown.LOG.info("[fog test] done");
         mc.stop();
         return;
      }
      var server = mc.getSingleplayerServer();
      Step now = STEPS[this.step];
      int phase = this.t++;
      boolean shoot = !this.shot && (now.at > 0 && FogRender.opened() >= now.at || phase == now.ticks - 5);
      if (phase == 0) {
         long handle = mc.getWindow().getWindow();
         if (mc.getWindow().getWidth() < 1500) {
            // the window was minimised or never took its size: pictures would come out 1 pixel wide
            org.lwjgl.glfw.GLFW.glfwRestoreWindow(handle);
            mc.getWindow().setWindowed(1600, 900);
         }
         mc.options.hideGui = now.name == null || !now.name.startsWith("thrown") && !now.name.startsWith("sys");
         mc.options.renderDistance().set(now.name != null && now.name.contains("far-") ? 32 : Integer.getInteger("hollowcrown.shots.distance", 12));
         mc.options.framerateLimit().set(260);
         mc.options.enableVsync().set(false);
         if (now.command != null && now.command.startsWith("shaders ")) {
            shaders(now.command.substring(8), false);
         }
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            if (now.command != null && !now.command.startsWith("shaders ")) {
               server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), now.command);
            }
            level.setDayTime(now.time);
            level.setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            level.getChunk((int) now.r >> 4, (int) now.z >> 4);
            double y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) now.r, (int) now.z) + now.up;
            player.getAbilities().flying = player.isCreative();
            player.onUpdateAbilities();
            if (!(now.at > 1)) player.teleportTo(level, now.r + 0.5, y, now.z + 0.5, Set.of(), now.yaw, now.pitch);
         });
      } else if (shoot) {
         this.shot = true; // once a step: an opening stays past its second for good
         String cost = String.format("wall %.2f ms processor, %.2f ms card, fps %d", this.spent / 1.0E6 / Math.max(1, this.frames), this.cardSpent / 1.0E6 / Math.max(1, this.cardFrames),
               this.fpsSum / Math.max(1, this.fpsCount));
         float opened = FogRender.opened();
         if (now.at > 0) {
            this.t = Math.max(this.t, now.ticks);
         }
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            HollowCrown.LOG.info("[fog test] step {} {} opened={} set at r={}: now r={} health={}/{} lifted={} mode={}", now.name, cost, opened, now.r,
                  String.format("%.1f", Math.sqrt(player.getX() * player.getX() + player.getZ() * player.getZ())), player.getHealth(), player.getMaxHealth(),
                  FogWall.lifted(player), player.gameMode.getGameModeForPlayer());
         });
         if (now.name != null) {
            String file = "hc-fog-" + now.name + ".png";
            Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[fog test] {}", file));
         }
      } else if (phase == now.ticks / 2) {
         this.spent = this.cardSpent = this.frames = this.cardFrames = this.fpsSum = this.fpsCount = 0;
      } else if (phase > now.ticks / 2 && phase % 20 == 0) {
         this.fpsSum += mc.getFps();
         this.fpsCount++;
      } else if (phase >= now.ticks) {
         this.step++;
         this.shot = false;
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
