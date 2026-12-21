package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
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
 * The quest book's screenshot run (gradle --offline -PwithQuests runQuestShotsClient; docs/QUESTS.md): a flat world,
 * a hunter at level 12, then FTB Quests' book opened at each chapter, saving run/quests/screenshots/quest-*.png.
 * Needs the book in run/quests/config/ftbquests/quests. Only with -Dsololeveling.questshots=true.
 */
public final class QuestShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling questshots] ";
   private static final String WORLD = "sl-questshots";

   /** One picture: the quest the book opens at (a key from tools/GenQuests.java) and whether its panel opens too. */
   private record View(String name, String quest, boolean open) {
   }

   private static final List<View> VIEWS = List.of(
      new View("1-awakening", "aw_rank_d", false), new View("2-arms", "ar_refined", false), new View("3-gates", "ga_rank_b", false),
      new View("4-crown", "cr_heart", false), new View("5-spire", "sp_40", false), new View("6-dragons", "dr_rider", false),
      new View("7-endgame", "en_100", false), new View("8-quest-open", "aw_level10", true));

   private boolean worldStarted, done, levelled;
   private int titleTicks, waitTicks, worldTicks, index, tick;

   /** The same ids GenQuests writes. */
   static long id(String name) {
      long h = 1125899906842597L;
      for (char ch : ("sololeveling/quest/" + name).toCharArray()) {
         h = 31 * h + ch;
      }
      h ^= h >>> 29;
      h *= 0xBF58476D1CE4E5B9L;
      h ^= h >>> 32;
      h &= Long.MAX_VALUE;
      return h == 0 ? 1 : h;
   }

   private static void open(String key, boolean panel) throws ReflectiveOperationException {
      Class<?> file = Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile");
      Object instance = file.getMethod("getInstance").invoke(null);
      Method getQuest = instance.getClass().getMethod("getQuest", long.class);
      Object quest = getQuest.invoke(instance, id(key));
      if (quest == null) {
         LOG.error(P + "quest {} is not in the book", key);
         file.getMethod("openGui").invoke(null);
         return;
      }
      Object screen = file.getMethod("openGui", Class.forName("dev.ftb.mods.ftbquests.quest.Quest"), boolean.class).invoke(null, quest, panel);
      if (!panel && screen != null) {
         screen.getClass().getMethod("closeQuest").invoke(screen);
      }
   }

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
         if (++this.waitTicks > 20 * 300) {
            LOG.error(P + "the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      MinecraftServer server = mc.getSingleplayerServer();
      if (!this.levelled) {
         this.levelled = true;
         server.execute(() -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            com.sololeveling.Sys.data(player).level = 12;
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
               "ftbquests change_progress " + player.getGameProfile().getName() + " complete " + String.format("%016X", id("aw_start")));
            LOG.info(P + "the hunter is level 12");
         });
      }
      // milestones are checked every 5 seconds: give them two rounds
      if (++this.worldTicks < 260) {
         return;
      }
      if (this.index >= VIEWS.size()) {
         this.done = true;
         LOG.info(P + "done");
         mc.stop();
         return;
      }
      View view = VIEWS.get(this.index);
      if (this.tick == 0) {
         mc.options.guiScale().set(3);
         mc.resizeDisplay();
         try {
            open(view.quest(), view.open());
            LOG.info(P + "view {} ({})", view.name(), mc.screen == null ? "no screen" : mc.screen.getClass().getSimpleName());
         } catch (ReflectiveOperationException | LinkageError e) {
            LOG.error(P + "could not open the book", e);
         }
      } else if (this.tick == 40) {
         String name = "quest-" + view.name() + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
      }
      if (++this.tick >= 50) {
         this.tick = 0;
         this.index++;
         mc.setScreen(null);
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
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(1L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
