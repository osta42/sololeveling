package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.DeepBoss;
import com.sololeveling.DeepTrial;
import com.sololeveling.FirstPatient;
import com.sololeveling.HeadSurgeon;
import com.sololeveling.Spire;
import java.util.Arrays;
import java.util.function.Consumer;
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
 * The descent's boss floors in pictures, and both bosses fought to the end (gradle --offline runDeepClient, -Ponly= for
 * some of it). Saves run/deep/screenshots/deep-*.png and quits. Only with -Dsololeveling.deepshots=true.
 */
public final class DeepShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String ONLY = System.getProperty("sololeveling.deepshots.only", "");

   /** A picture taken this many ticks after its setting up. */
   private record Shot(String name, int after, Consumer<ServerPlayer> setup) {
   }

   private static Shot look(String name, int after, int hall, double x, double y, double z, float yaw, float pitch) {
      return new Shot(name, after, player -> DeepTrial.look(player, hall, x, y, z, yaw, pitch));
   }

   private static Shot act(String name, int at, int hall, int form, int act, double bz, double cx, double cy, double cz, float yaw, float pitch) {
      return new Shot(name, at, player -> {
         DeepTrial.look(player, hall, cx, cy, cz, yaw, pitch);
         DeepTrial.pose(player, hall, 0, hall == 3 ? 10 : 0, bz, 0.0F, form, act);
      });
   }

   private static final Shot[] ALL = {
      new Shot("surgeon-0-before", 60, DeepTrial::leave),
      new Shot("surgeon-0", 100, player -> DeepTrial.enter(player, 10)),
      look("surgeon-way", 100, 1, 0, 1, 40, 180, -4),
      look("surgeon-hall", 100, 1, 0, 2, 26, 180, -14),
      look("surgeon-high", 100, 1, 30, 40, 38, 141, 26),
      look("surgeon-up", 100, 1, 6, 1, 10, 180, -72),
      look("surgeon-jars", 60, 1, 12, 1, 0, -90, -8),
      act("surgeon-asleep", 60, 1, 1, DeepBoss.SLEEP, -2, 5, 2, 7, 150, -4),
      act("surgeon-wake", 50, 1, 1, DeepBoss.WAKE, 0, 3, 2, 8, 160, -10),
      act("surgeon-scalpel", 13, 1, 1, HeadSurgeon.SCALPEL, 0, 4, 2, 8, 153, -8),
      act("surgeon-saw", 25, 1, 1, HeadSurgeon.SAW, 0, 5, 2, 9, 151, -8),
      act("surgeon-hook", 20, 1, 1, HeadSurgeon.HOOK, 0, 11, 3, 8, 120, 0),
      act("surgeon-needle", 18, 1, 1, HeadSurgeon.NEEDLE, 0, 6, 2, 8, 145, -8),
      act("surgeon-lantern", 16, 1, 1, HeadSurgeon.LANTERN, 0, 5, 2, 9, 151, -8),
      act("surgeon-stitch", 60, 1, 1, HeadSurgeon.STITCH, -2, 7, 3, 4, 130, 2),
      act("surgeon-lamp", 38, 1, 1, HeadSurgeon.DARK, 0, 0, 2, 16, 180, -26),
      act("surgeon-dark", 90, 1, 1, HeadSurgeon.DARK, 0, 5, 2, 9, 151, -8),
      new Shot("patient-0-before", 60, DeepTrial::leave),
      new Shot("patient-0", 100, player -> DeepTrial.enter(player, 20)),
      look("patient-nave", 100, 2, 0, 3, 36, 180, -10),
      look("patient-window", 100, 2, 0, 4, 0, 180, -24),
      look("patient-side", 100, 2, 24, 10, 10, 130, -4),
      look("patient-back", 60, 2, 0, 20, -44, 0, 4),
      look("patient-bed", 60, 2, 5, 17, -40, 152, 2),
      look("patient-fed", 60, 2, 0, 16, -38, 180, -2),
      act("patient-knight", 60, 2, 2, DeepBoss.REST, -10, 4, 2, 0, 158, -4),
      act("patient-cleave", 26, 2, 2, FirstPatient.CLEAVE, -10, 6, 3, 0, 149, -2),
      act("patient-sweep", 20, 2, 2, FirstPatient.SWEEP, -10, 6, 3, 0, 149, -2),
      act("patient-lunge", 22, 2, 2, FirstPatient.LUNGE, -14, 9, 3, -2, 130, 0),
      act("patient-quake", 34, 2, 2, FirstPatient.QUAKE, -10, 9, 5, 4, 146, 10),
      act("patient-beds", 34, 2, 2, FirstPatient.BEDS, -10, 6, 4, 8, 160, -14),
      act("patient-tear", 118, 2, 2, FirstPatient.TEAR, -20, 0, 4, 4, 180, -16),
      new Shot("void-0", 120, player -> {
      }),
      look("void-island", 100, 3, 0, 3, 16, 180, -14),
      look("void-high", 100, 3, 40, 30, 50, 141, 16),
      look("void-below", 60, 3, 60, -20, 60, 135, -10),
      look("void-up", 60, 3, 0, 2, 0, 180, -60),
      act("void-volley", 18, 3, 3, FirstPatient.VOLLEY, -40, 0, 3, 6, 180, -14),
      act("void-hands", 40, 3, 3, FirstPatient.HANDS, -40, 0, 3, 6, 180, -14),
      act("void-crown", 60, 3, 3, FirstPatient.CROWN, -40, 0, 3, 6, 180, -14),
      act("void-open", 60, 3, 3, FirstPatient.OPEN, -40, 8, 4, -12, 158, -8),
      // the way home from the island: -Ponly=home
      new Shot("home-0-before", 60, DeepTrial::leave),
      new Shot("home-0", 100, player -> DeepTrial.enter(player, 20)),
      act("home-1-tear", 400, 2, 2, FirstPatient.TEAR, -20, 0, 4, 4, 180, -16),
      new Shot("home-2-worn", 620, player -> {
         DeepTrial.look(player, 3, 18, 14, 34, 150, 25);
         DeepTrial.thin(player);
      }),
      new Shot("home-3-coming", 90, DeepTrial::fell),
      new Shot("home-4-lower", 40, player -> {
      }),
      look("home-5-front", 120, 3, 0, 1, 2, 0, -2),
      look("home-6-side", 60, 3, 10, 3, 9, 60, 8),
      look("home-7-back", 60, 3, -9, 4, 24, 220, 12),
      look("home-8-under", 60, 3, 9, -9, 26, 145, -28),
      look("home-9-up", 60, 3, 5, 0.2, 7, 320, -55),
      look("home-a-far", 60, 3, 34, 16, 44, 142, 6),
      look("home-b-inside", 60, 3, 0, 0, 12, 0, 12),
      new Shot("churn-1", 20, player -> DeepTrial.jump(player, 10)),
      new Shot("churn-2", 70, player -> DeepTrial.jump(player, 20)),
      new Shot("churn-3", 90, player -> DeepTrial.jump(player, 10)),
      new Shot("churn-4", 110, player -> DeepTrial.jump(player, 20)),
      new Shot("churn-5", 45, player -> DeepTrial.jump(player, 10)),
      new Shot("churn-6", 80, player -> DeepTrial.jump(player, 20)),
      new Shot("churn-7", 100, player -> DeepTrial.jump(player, 10)),
      new Shot("churn-8", 65, player -> DeepTrial.jump(player, 20)),
      new Shot("fight-10-before", 60, DeepTrial::leave),
      new Shot("fight-10", -10, player -> DeepTrial.fight(player, 10)),
      new Shot("fight-20-before", 60, DeepTrial::leave),
      new Shot("fight-20", -20, player -> DeepTrial.fight(player, 20))};
   private static final Shot[] SHOTS = java.util.stream.Stream.concat(Arrays.stream(ALL).filter(s -> Arrays.stream(ONLY.split(",")).anyMatch(s.name::startsWith)),
      floors().stream()).toArray(Shot[]::new);

   /** The floors with a plan of their own, when asked for by number: -Ponly=f03 for all of it, f03-views or f03-fight for half. */
   private static java.util.List<Shot> floors() {
      java.util.List<Shot> all = new java.util.ArrayList<>();
      java.util.List<String> asked = Arrays.asList(ONLY.split(","));
      for (com.sololeveling.FloorPlan plan : com.sololeveling.FloorPlan.all()) {
         String id = "f" + com.sololeveling.FloorPlan.two(plan.floor);
         if (asked.contains(id) || asked.contains(id + "-views")) {
            all.add(new Shot(id + "-0-before", 40, DeepTrial::leave));
            all.add(new Shot(id + "-0", 100, player -> DeepTrial.enter(player, plan.floor)));
            for (com.sololeveling.FloorPlan.View view : plan.views()) {
               all.add(new Shot(id + "-" + view.name(), view.after(), player -> DeepTrial.view(player, plan, view)));
            }
         }
         if (asked.contains(id) || asked.contains(id + "-fight")) {
            all.add(new Shot(id + "-1-before", 60, DeepTrial::leave));
            all.add(new Shot(id + "-fight", -plan.floor, player -> DeepTrial.fight(player, plan.floor)));
         }
      }
      return all;
   }

   private boolean started, done;
   private int title, ticks, i, t;
   private volatile boolean over;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.started) {
         if (mc.getOverlay() == null && mc.level == null && ++this.title == 60) {
            this.started = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            LevelSettings settings = new LevelSettings("sl-deep", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("sl-deep-" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
               registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
         }
         return;
      }
      if (this.done || mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         return;
      }
      var server = mc.getSingleplayerServer();
      if (++this.ticks < 60) {
         return;
      }
      if (this.ticks == 60) {
         mc.setScreen(null);
         mc.options.renderDistance().set(16);
         server.execute(() -> {
            Spire.State spire = Spire.state(server.overworld());
            if (!spire.complete()) {
               Spire.test(server.overworld());
            }
         });
         return;
      }
      if (this.ticks < 100) {
         return;
      }
      if (this.i >= SHOTS.length) {
         // on purpose while land is still being made: quitting then used to hang for ever (mixin.ChunkMapMixin)
         if (this.t++ == 0) {
            if (!ONLY.contains("churn")) {
               server.execute(() -> DeepTrial.leave(server.getPlayerList().getPlayers().getFirst()));
            }
         }
         if (this.t == 25) {
            server.execute(() -> DeepTrial.stuck(server, "at the end"));
         }
         if (this.t < 30) {
            return;
         }
         this.done = true;
         LOG.info(DeepTrial.P + "done");
         mc.stop();
         return;
      }
      Shot shot = SHOTS[this.i];
      boolean fight = shot.after < 0;
      if (this.t++ == 0) {
         mc.setScreen(null);
         mc.options.hideGui = !fight;
         this.over = false;
         server.execute(() -> shot.setup.accept(server.getPlayerList().getPlayers().getFirst()));
         return;
      }
      if (fight) {
         server.execute(() -> {
            if (!this.over && DeepTrial.step(server.getPlayerList().getPlayers().getFirst())) {
               this.over = true;
            }
         });
         if (this.t % 160 == 0) {
            this.shoot(mc, shot.name + "-" + this.t / 160);
         }
         if (this.over && this.t > 20) {
            this.next();
         }
      } else if (this.t > shot.after) {
         this.shoot(mc, shot.name);
         LOG.info(DeepTrial.P + "{} at {} fps", shot.name, mc.getFps());
         this.next();
      }
   }

   private void next() {
      this.i++;
      this.t = 0;
   }

   private void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, "deep-" + name + ".png", mc.getMainRenderTarget(), msg -> {
      });
   }
}
