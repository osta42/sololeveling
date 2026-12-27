package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.ClassStage;
import com.sololeveling.Jobs;
import com.sololeveling.MageStage;
import com.sololeveling.Skills;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.stream.Stream;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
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
 * The Guardian, the Berserker and the Blade Dancer in pictures (gradle --offline runClassShotsClient): a flat world, the nine
 * later skills, the gauge half and full, the skill pages; run/classshots/screenshots/class-*.png. Needs no other mod.
 */
public final class ClassShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling classshots] ", WORLD = "sl-classshots";
   private static final double SPOT = 20000.5;

   /** One scene: set up on the server, then {@code play} runs on the client each tick from 0, and pictures are taken at {@code shots}. */
   private record View(String name, boolean behind, float pitch, Consumer<ServerPlayer> setUp, IntConsumer play, int... shots) {
   }

   private final List<View> views = new ArrayList<>();
   private final AtomicBoolean ready = new AtomicBoolean();
   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, index, tick;

   public ClassShots() {
      this.skill(Skills.Skill.GATEBREAKER, 100.0F, 12.0F, 2, 5, 9);
      this.skill(Skills.Skill.SANCTUM, 50.0F, 30.0F, 4, 25, 60);
      this.skill(Skills.Skill.OATHWALL, 50.0F, 20.0F, 4, 40, 169, 172, 176);
      this.skill(Skills.Skill.WARPATH, 50.0F, 12.0F, 3, 6, 9, 12, 15, 18, 22);
      this.skill(Skills.Skill.RED_HARVEST, 50.0F, 25.0F, 3, 10, 17, 24);
      this.skill(Skills.Skill.UNBOWED, 50.0F, 12.0F, 3, 30);
      this.skill(Skills.Skill.SLIPSTREAM, 50.0F, 12.0F, 3, 22, 25);
      this.skill(Skills.Skill.RAZOR_WALTZ, 50.0F, 25.0F, 4, 20, 45);
      this.skill(Skills.Skill.LAST_DANCE, 100.0F, 12.0F, 4, 12, 24, 34);
      for (Jobs.Job job : new Jobs.Job[]{Jobs.Job.GUARDIAN, Jobs.Job.BERSERKER, Jobs.Job.BLADE_DANCER}) {
         this.views.add(new View("gauge-half-" + job.name().toLowerCase(java.util.Locale.ROOT), false, 6.0F, p -> this.stage(p, job, 55.0F), t -> hold(55.0F), 14));
         this.views.add(new View("gauge-full-" + job.name().toLowerCase(java.util.Locale.ROOT), false, 6.0F, p -> this.stage(p, job, 100.0F), t -> hold(100.0F), 14));
         this.views.add(new View("skills-" + job.name().toLowerCase(java.util.Locale.ROOT), false, 6.0F, p -> this.stage(p, job, 100.0F), t -> {
            Minecraft mc = Minecraft.getInstance();
            if (t == 0) {
               mc.setScreen(new StatusScreen(StatusScreen.Page.SKILLS));
            } else if (t == 22 && mc.screen instanceof StatusScreen screen) {
               screen.skillScroll = 60;
            }
         }, 20, 30));
      }
      // -Ponly=warpath,gauge: just the scenes whose name holds one of these
      String only = System.getProperty("sololeveling.classshots.only", "");
      if (!only.isEmpty()) {
         this.views.removeIf(v -> java.util.Arrays.stream(only.split(",")).noneMatch(v.name::contains));
      }
   }

   /** Keeps the gauge where it is until the picture. */
   private static void hold(float gauge) {
      onServer(p -> ClassStage.gauge(p, gauge));
   }

   private void stage(ServerPlayer player, Jobs.Job job, float gauge) {
      ClassStage.hunter(player, job, gauge);
      ClassStage.bind(player, java.util.Arrays.stream(Skills.Skill.values()).filter(s -> s.source == Skills.Source.JOB && s.job == job).limit(8).toArray(Skills.Skill[]::new));
   }

   private static void onServer(Consumer<ServerPlayer> what) {
      var server = Minecraft.getInstance().getSingleplayerServer();
      server.execute(() -> what.accept(server.getPlayerList().getPlayers().getFirst()));
   }

   /** A skill seen from behind, with three creatures in front. */
   private void skill(Skills.Skill skill, float gauge, float pitch, int... shots) {
      this.views.add(new View(skill.id(), true, pitch, p -> {
         this.stage(p, skill.job, gauge);
         MageStage.creature(p, 0.0, 4.0, null);
         MageStage.creature(p, 2.4, 3.2, null);
         MageStage.creature(p, -2.4, 3.4, null);
         if (skill == Skills.Skill.WARPATH) {
            ClassStage.loose(p);
         }
      }, t -> {
         if (t == 0) {
            onServer(p -> MageStage.skill(p, skill));
         } else if (t == 20 && skill == Skills.Skill.SLIPSTREAM) {
            onServer(ClassStage::dodge);
         }
      }, shots));
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.worldStarted) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titleTicks == 60) {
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
         if (++this.waitTicks > 20 * 300) {
            LOG.error(P + "the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      if (mc.screen != null && mc.screen.getClass().getName().startsWith("punchy")) {
         mc.setScreen(null); // Punchy Moves offers its animation pack over the first pictures
      }
      if (this.worldTicks == 0) {
         // far from the middle of the world, where the Hollow Crown builds its Citadel in the whole pack
         mc.getSingleplayerServer().execute(() -> {
            ServerPlayer player = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            player.teleportTo(player.serverLevel(), SPOT, -60.0, 0.5, Set.of(), 0.0F, 6.0F);
         });
      }
      if (++this.worldTicks < 200) {
         return;
      }
      if (this.index >= this.views.size()) {
         this.done = true;
         LOG.info(P + "done");
         mc.stop();
         return;
      }
      View view = this.views.get(this.index);
      if (this.tick == 0) {
         this.ready.set(false);
         mc.setScreen(null);
         mc.gui.getChat().clearMessages(true);
         mc.getToasts().clear();
         mc.options.renderDistance().set(8);
         mc.options.guiScale().set(3);
         mc.options.setCameraType(view.behind ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
         mc.resizeDisplay();
         mc.getSingleplayerServer().execute(() -> {
            try {
               ServerPlayer player = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
               player.setGameMode(GameType.SURVIVAL);
               player.serverLevel().setDayTime(6000);
               player.server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, player.server);
               player.server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, player.server);
               player.teleportTo(player.serverLevel(), SPOT, -60.0, 0.5, Set.of(), 0.0F, view.pitch);
               view.setUp.accept(player);
               LOG.info(P + "view {}", view.name);
            } catch (RuntimeException e) {
               LOG.error(P + "view " + view.name + " failed", e);
            }
            this.ready.set(true);
         });
         this.tick = -1;
         return;
      }
      if (this.tick == -1) {
         if (this.ready.get()) {
            this.tick = 1;
         }
         return;
      }
      // 50 ticks for the staff to come up, the level-up banner to go and the world to be drawn
      int t = this.tick++ - 50;
      if (t < 0) {
         return;
      }
      view.play.accept(t);
      for (int i = 0; i < view.shots.length; i++) {
         if (view.shots[i] == t) {
            String name = String.format("class-%s-%d.png", view.name, i + 1);
            Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
         }
      }
      if (t > view.shots[view.shots.length - 1] + 5) {
         if (view.behind) {
            onServer(p -> LOG.info(P + "{}: {}", view.name, ClassStage.toll(p, 3)));
         }
         if (this.index == this.views.size() - 1) {
            onServer(p -> LOG.info(P + "descent bosses: {}", ClassStage.deepBosses(p)));
         }
         this.tick = 0;
         this.index++;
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
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(1L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
