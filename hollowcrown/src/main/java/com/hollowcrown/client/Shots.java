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
   private static final int WAIT = Integer.getInteger("hollowcrown.shots.wait", 700);

   /** `y` is blocks above the ground at x, z when `above` is set, otherwise the y itself. */
   private record View(String name, double x, double y, double z, boolean above, float yaw, float pitch) {
      double eyeY() {
         return this.above ? com.hollowcrown.Terrain.height((int) this.x, (int) this.z) + this.y : this.y;
      }
   }

   /** A view from a point on one of the four routes, `r` blocks from the centre. */
   private static View onRoute(String name, int route, double r, double up, float yaw, float pitch) {
      double a = com.hollowcrown.Terrain.routeAngle(route, r);
      return new View(name, r * Math.cos(a), up, r * Math.sin(a), true, yaw, pitch);
   }

   /** A view from x, up, z (up is blocks above the ground there) towards the point tx, ty, tz. */
   private static View look(String name, double x, double up, double z, double tx, double ty, double tz) {
      double eye = com.hollowcrown.Terrain.height((int) x, (int) z) + up, dx = tx - x, dz = tz - z;
      float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
      float pitch = (float) -Math.toDegrees(Math.atan2(ty - eye, Math.sqrt(dx * dx + dz * dz)));
      return new View(name, x, up, z, true, yaw, pitch);
   }

   // yaw: 0 looks south (+z), 90 west, 180 north, -90 east
   // pitch: below 0 looks UP, above 0 looks down
   private static final View[] ALL_VIEWS = {
         new View("valley-from-south", 0, 300, 700, false, 180, 30),
         new View("valley-forest", -430, 4, 40, true, -90, -4),
         new View("palace-west-gate", -352, 12, 6, true, -90, 4),
         // the palace sample: the west gate and the walls north of it are the PALE look, the east gate the GREY one
         look("palace-pale-gate-front", -352, 10, 0, -300, 116, 0),
         look("palace-pale-gate-side", -345, 16, 52, -302, 116, 0),
         look("palace-pale-gate-close", -322, 4, 9, -304, 114, 0),
         look("palace-pale-wall", -338, 14, -40, -270, 112, -140),
         look("palace-pale-corner-tower", -262, 22, -262, -209, 122, -209),
         look("palace-pale-from-above", -390, 75, -70, -296, 112, -10),
         look("palace-pale-inside", -248, 8, 22, -296, 114, 0),
         look("palace-grey-gate-front", 352, 10, 0, 300, 116, 0),
         look("palace-grey-gate-side", 345, 16, -52, 302, 116, 0),
         look("palace-grey-gate-close", 322, 4, -9, 304, 114, 0),
         look("palace-grey-wall", 338, 14, 40, 270, 112, 140),
         look("palace-grey-corner-tower", 262, 22, 262, 209, 122, 209),
         look("palace-grey-from-above", 390, 75, 70, 296, 112, 10),
         new View("great-lake", 520, 60, 40, true, 180, 22),
         new View("river", -330, 30, 560, true, 150, 25),
         new View("greywaste-camp", -2228, 9, 10, true, -90, 6),
         new View("greywaste-signpost", -2462, 6, 5, true, -90, 0),
         new View("edge-ash-meets-seed", 2940, 60, 0, true, -90, 30),
         new View("mtn-frost-from-waste", 0, 30, -1680, true, 0, -14),
         new View("mtn-frost-from-valley", 0, 40, -520, true, 180, -16),
         new View("mtn-frost-glacier", -445, 45, -880, true, 180, 14),
         onRoute("mtn-frost-switchbacks", com.hollowcrown.Terrain.FROST_TRAIL, 1010, 30, 180, 4),
         new View("mtn-ember-from-waste", 1680, 30, 0, true, 90, -14),
         new View("mtn-ember-from-valley", 520, 40, 60, true, -90, -14),
         onRoute("mtn-ember-ravine", com.hollowcrown.Terrain.EMBER_TRAIL, 1250, 8, 90, -12),
         new View("mtn-verdant-from-waste", 0, 30, 1680, true, 180, -12),
         new View("mtn-verdant-from-valley", 0, 40, 520, true, 0, -12),
         onRoute("mtn-verdant-trail", com.hollowcrown.Terrain.VERDANT_TRAIL, 1250, 30, 180, 0),
         new View("mtn-west-from-waste", -1700, 30, 0, true, -90, -12),
         new View("mtn-west-from-valley", -520, 40, 0, true, 90, -14),
         onRoute("mtn-royal-pass-inside", com.hollowcrown.Terrain.PASS, 1250, 14, -90, -6),
         // far views, for a run with Distant Horizons in run/shots/mods (-Ponly=far -Pwait=1600): the range from the
         // palace gates and from above the palace, and from out in the Greywaste
         new View("far-crown-from-above", 0, 420, 0, false, 180, 12),
         new View("far-north-gate", 0, 30, -330, true, 180, -8),
         new View("far-east-gate", 330, 30, 0, true, -90, -8),
         new View("far-south-gate", 0, 30, 330, true, 0, -8),
         new View("far-west-gate", -330, 30, 0, true, 90, -8),
         new View("far-crown-again", 0, 420, 0, false, 180, 12),
         new View("far-from-west-waste", -2300, 40, 0, true, -90, -5)};
   /** -Dhollowcrown.shots.only=mtn keeps the views whose names start with that. */
   private static final View[] VIEWS = java.util.Arrays.stream(ALL_VIEWS)
         .filter(view -> view.name.startsWith(System.getProperty("hollowcrown.shots.only", ""))).toArray(View[]::new);

   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, t;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.worldStarted) {
         // counts once loading is over, whatever screen another mod may have put in front of the title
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
         mc.options.renderDistance().set(view.name.startsWith("far") ? 12 : 32);
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            level.setDayTime(5000);
            level.setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, view.x, view.eyeY(), view.z, Set.of(), view.yaw, view.pitch);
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
