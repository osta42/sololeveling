package com.hollowcrown.client;

import com.hollowcrown.Flora;
import com.hollowcrown.HollowCrown;
import com.hollowcrown.Terrain;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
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
 * The mountains and meadow screenshot run (gradle --offline :hollowcrown:runTerrainShotsClient): a fresh normal
 * world, fixed views of the four ranges from the Greywaste and from the valley, and of the valley's meadows, saved
 * as hollowcrown/run/shots/screenshots/hc-mm-*.png. Its own class so it shares no lines with Shots.
 * Only with -Dhollowcrown.terrainshots=true. -Ponly=mm-frost keeps the views whose names start with that.
 */
public final class TerrainShots {
   private static final String WORLD = "hollowcrown-terrain-shots";
   private static final int WAIT = Integer.getInteger("hollowcrown.shots.wait", 600);

   private record View(String name, double x, double y, double z, float yaw, float pitch) {
      /** Ticks at this view: the tall mountain chunks take far longer to make than the valley's. */
      int ticks() {
         return this.name.matches(".*(meadow|valley-above|ring|pond|open).*") ? WAIT : WAIT * 5 / 2;
      }
   }

   /** From x, z (`up` blocks above the ground there) towards the point tx, ty, tz. */
   private static View look(String name, double x, double up, double z, double tx, double ty, double tz) {
      double eye = Terrain.height((int) x, (int) z) + up, dx = tx - x, dz = tz - z;
      float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
      float pitch = (float) -Math.toDegrees(Math.atan2(ty - eye, Math.sqrt(dx * dx + dz * dz)));
      return new View(name, x, eye, z, yaw, pitch);
   }

   /**
    * The valley's most open spots, found from the land itself so the run shows a meadow whatever the layout is:
    * the points furthest inside open ground, well apart, away from water, trails and the palace.
    */
   private static List<int[]> meadows(int count) {
      List<double[]> found = new ArrayList<>();
      for (int x = -720; x <= 720; x += 24) {
         for (int z = -720; z <= 720; z += 24) {
            double r = Math.hypot(x, z);
            if (r < 400 || r > 700 || Terrain.shore(x, z) < 30 || Terrain.trail(x, z) < 30) {
               continue;
            }
            double open = 0;
            for (int i = 0; i < 8; i++) {
               open = Math.max(open, Flora.woods(x + (int) Math.round(40 * Math.cos(i * Math.PI / 4)), z + (int) Math.round(40 * Math.sin(i * Math.PI / 4))));
            }
            open = Math.max(open, Flora.woods(x, z));
            found.add(new double[] {x, z, open});
         }
      }
      found.sort(Comparator.comparingDouble(p -> p[2]));
      List<int[]> picked = new ArrayList<>();
      for (double[] p : found) {
         boolean apart = true;
         for (int[] q : picked) {
            apart &= Math.hypot(p[0] - q[0], p[1] - q[1]) > 300;
         }
         if (apart) {
            picked.add(new int[] {(int) p[0], (int) p[1]});
            if (picked.size() == count) {
               break;
            }
         }
      }
      return picked;
   }

   private static View[] views() {
      List<View> v = new ArrayList<>(List.of(
            // each range from outside and from the valley. The game draws 512 blocks, so every view stands within
            // that of the peak it looks at; the whole skyline is judged in the offline renders (tools/RenderView)
            look("mm-frost-from-waste", 480, 60, -1470, 340, 440, -1050),
            look("mm-frost-from-valley", 250, 50, -640, 340, 440, -1050),
            look("mm-frost-high", 60, 80, -1150, 340, 470, -1050),
            look("mm-west-from-waste", -1500, 60, -560, -1040, 420, -480),
            look("mm-west-from-valley", -640, 50, -250, -1040, 420, -480),
            look("mm-verdant-from-waste", 700, 60, 1440, 600, 340, 990),
            look("mm-verdant-from-valley", -250, 50, 560, -360, 230, 930),
            look("mm-ember-from-waste", 1560, 60, -300, 1150, 330, -380),
            look("mm-ember-from-valley", 640, 50, -330, 1090, 400, -420),
            look("mm-ember-cauldron", 1215, 75, -545, 1090, 425, -420),
            // the valley from above: woods and meadows together
            look("mm-valley-above-west", -430, 70, 330, -560, 100, 60),
            look("mm-valley-above-north", 120, 70, -380, 330, 100, -600),
            // the redesign's landmarks
            look("mm-ring-north", 262, 14, -590, 208, Terrain.height(208, -624) + 3, -624),
            look("mm-ring-east", 650, 12, 190, 600, Terrain.height(600, 150) + 3, 150),
            look("mm-pond-west", -592, 26, 76, -544, 98, 112),
            look("mm-pond-west-2", -488, 26, 84, -544, 98, 112),
            look("mm-pillars", -250, 40, 760, -330, Terrain.height(-330, 905) + 30, 905)));
      int n = 0;
      // the same three spots as the pictures taken before the redesign (then the most open ground of the valley)
      for (int[] m : new int[][] {{-552, -144}, {-48, -648}, {192, 432}}) {
         n++;
         v.add(look("mm-meadow-" + n + "-ground", m[0], 3, m[1], m[0] - 60, Terrain.height(m[0] - 60, m[1] + 20) + 4, m[1] + 20));
         v.add(look("mm-meadow-" + n + "-above", m[0] + 46, 26, m[1] + 30, m[0], Terrain.height(m[0], m[1]), m[1]));
      }
      // and the most open ground as the land is now
      n = 0;
      for (int[] m : meadows(2)) {
         n++;
         v.add(look("mm-open-" + n + "-ground", m[0], 3, m[1], m[0] - 60, Terrain.height(m[0] - 60, m[1] + 20) + 4, m[1] + 20));
         v.add(look("mm-open-" + n + "-above", m[0] + 46, 26, m[1] + 30, m[0], Terrain.height(m[0], m[1]), m[1]));
      }
      String[] only = System.getProperty("hollowcrown.shots.only", "").split(",", -1);
      return v.stream().filter(view -> Arrays.stream(only).anyMatch(view.name::startsWith)).toArray(View[]::new);
   }

   private static final View[] VIEWS = views();

   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, t, view;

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
            HollowCrown.LOG.error("[terrain shots] the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      if (++this.worldTicks < 60) {
         return;
      }
      var server = mc.getSingleplayerServer();
      if (this.view >= VIEWS.length) {
         this.done = true;
         HollowCrown.LOG.info("[terrain shots] done");
         mc.stop();
         return;
      }
      View view = VIEWS[this.view];
      int phase = this.t++, wait = view.ticks();
      // the owner may be at the computer: a click or a key must not pause the run, turn the camera or hold the cursor
      if (mc.screen != null) {
         mc.setScreen(null);
      }
      mc.mouseHandler.releaseMouse();
      if (phase > 0) {
         mc.player.setYRot(view.yaw);
         mc.player.setXRot(view.pitch);
         mc.player.yRotO = view.yaw;
         mc.player.xRotO = view.pitch;
         mc.player.setDeltaMovement(0, 0, 0);
      }
      if (phase == 0) {
         mc.options.hideGui = true;
         mc.options.renderDistance().set(32);
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            level.setDayTime(view.name.contains("meadow") ? 3000 : 5000);
            level.setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, view.x, view.y, view.z, Set.of(), view.yaw, view.pitch);
         });
      } else if (phase == wait - 5) {
         String name = "hc-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[terrain shots] {} at {} {} {}", name, (int) view.x, (int) view.y, (int) view.z));
      } else if (phase >= wait - 1) {
         this.view++;
         this.t = 0;
      }
   }

   private void startWorld(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            HollowCrown.LOG.warn("[terrain shots] could not clear the old world", e);
         }
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(Long.getLong("hollowcrown.seed", 1L), false, false),
            registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
