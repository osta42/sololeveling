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
   private record View(String name, String quest, boolean open, boolean small) {
      View(String name, String quest, boolean open) {
         this(name, quest, open, false);
      }
   }

   private static final List<View> VIEWS = views();

   private static List<View> views() {
      List<View> v = new java.util.ArrayList<>(List.of(
         // every chapter, in the book's order, each at a page near its middle
         new View("01-act-1", "cr_raid", false), new View("02-act-2", "cr_land85", false), new View("04-act-4", "cr_heart", false), new View("05-act-5", "kw_abomination", false),
         new View("06-act-6", "st_floor15", false), new View("08-kingswake", "ex_camps28", false), new View("09-infirmary", "sp_rank_a", false), new View("10-patient", "sp_15", false),
         new View("11-gates", "ga_rank_b", false), new View("12-reading", "re_house_all", false), new View("13-questions", "qu_6", false), new View("14-first-steps", "aw_home", false),
         new View("15-jobs", "jo_stones", false), new View("16-arms", "ar_graded", false), new View("17-hunts", "en_elder", false),
         new View("18-lands", "ex_land_regions_unexplored_prismachasm", false), new View("19-wide-world", "ex_raids_all", false), new View("20-dragons", "dk_all", false),
         new View("21-smithy", "sm_anvil", false), new View("22-work", "wo_villager", false), new View("23-kitchen", "co_croptopia", false), new View("24-forever", "fw_120", false)));
      for (View view : List.copyOf(v)) {
         v.add(new View(view.name() + "-small", view.quest(), false, true));
      }
      // pages open: steps of the story, one with much text, one whose words wait for the page before, one to read
      for (String page : new String[] {"aw_start", "st_gate", "kw_warden", "st_floor1", "st_floor5", "re_first"}) {
         v.add(new View("page-" + page, page, true));
         v.add(new View("page-" + page + "-small", page, true, true));
      }
      v.add(new View("hidden-before", "st_floor20", false));
      v.add(new View("hidden-after", "sp_quiet", false));
      v.add(new View("hidden-after-small", "sp_quiet", false, true));
      v.add(new View("page-fw_open", "fw_open", true));
      if (Boolean.getBoolean("sololeveling.packshots")) {
         v.removeIf(view -> !view.name().startsWith("grade-") && !Boolean.getBoolean("sololeveling.packshots.book")); // the book was seen
         // the whole pack: graded materials' tooltips (Legendary Tooltips frames) and a placed System Refinery
         v.add(new View("grade-s", "#0", false));
         v.add(new View("grade-a", "#1", false));
         v.add(new View("grade-c", "#2", false));
         v.add(new View("grade-e", "#3", false));
         v.add(new View("refinery", "#refinery", false));
      }
      return v;
   }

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

   /** Whether this hunter's book shows the page that hides until it is done. */
   private static void seen(String when, boolean wanted) {
      try {
         Class<?> file = Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile");
         Object book = file.getMethod("getInstance").invoke(null), quest = book.getClass().getMethod("getQuest", long.class).invoke(book, id("sp_quiet"));
         boolean is = (Boolean)quest.getClass().getMethod("isVisible", Class.forName("dev.ftb.mods.ftbquests.quest.TeamData")).invoke(quest, file.getField("selfTeamData").get(book));
         LOG.info(P + "{} the hidden page {} it is done: {}", is == wanted ? "PASS" : "FAIL", when, is ? "seen" : "not seen");
      } catch (ReflectiveOperationException | LinkageError e) {
         LOG.error(P + "FAIL the hidden page", e);
      }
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
            boolean told = com.sololeveling.Milestones.award(player, "vale_road") && !com.sololeveling.Milestones.award(player, "vale_road") && !com.sololeveling.Milestones.award(player, "no_such_deed");
            LOG.info(P + "{} a milestone awarded by its name comes once, an unknown name does nothing", told ? "PASS" : "FAIL");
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
      if (view.quest().startsWith("#")) {
         this.special(mc, server, view);
         return;
      }
      if (this.tick == 0) {
         mc.getWindow().setWindowed(view.small() ? 854 : 1600, view.small() ? 480 : 900);
         mc.options.guiScale().set(view.small() ? 2 : 3);
         mc.resizeDisplay();
         if (view.name().equals("hidden-after")) {
            seen("before", false);
            this.finish(server, "sp_20");
            this.finish(server, "sp_quiet");
            this.finish(server, "fw_open");
         }
         try {
            open(view.quest(), view.open());
            LOG.info(P + "view {} ({})", view.name(), mc.screen == null ? "no screen" : mc.screen.getClass().getSimpleName());
         } catch (ReflectiveOperationException | LinkageError e) {
            LOG.error(P + "could not open the book", e);
         }
      } else if (this.tick == 40) {
         if (view.name().equals("hidden-after")) {
            seen("after", true);
         }
         String name = "quest-" + view.name() + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
      }
      if (++this.tick >= 50) {
         this.tick = 0;
         this.index++;
         mc.setScreen(null);
      }
   }

   private void finish(MinecraftServer server, String quest) {
      server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
         "ftbquests change_progress " + server.getPlayerList().getPlayers().getFirst().getGameProfile().getName() + " complete " + String.format("%016X", id(quest))));
   }

   /** Graded materials put in the hotbar: S, A, C and E, from the boss-drop lists of their rank. */
   private static final String[][] GRADED = {{"sgexpansion:equilibrium_alloy_ingot", "S"}, {"sgexpansion:starmetal_ingot", "A"},
      {"silentgear:azure_silver_ingot", "C"}, {"minecraft:iron_ingot", "E"}};
   private boolean stocked;

   /** "#n": the inventory open with the mouse on hotbar slot n; "#refinery": a Refinery placed in front of the hunter. */
   private void special(Minecraft mc, MinecraftServer server, View view) {
      if (this.tick == 0) {
         mc.setScreen(null);
         mc.options.guiScale().set(3);
         mc.resizeDisplay();
         if (!this.stocked) {
            this.stocked = true;
            server.execute(() -> {
               var player = server.getPlayerList().getPlayers().getFirst();
               player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); // the survival inventory, not the creative tabs
               for (int i = 0; i < GRADED.length; i++) {
                  var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(GRADED[i][0]));
                  var stack = com.sololeveling.GearGrades.roll(new net.minecraft.world.item.ItemStack(item, 4), com.sololeveling.Rank.valueOf(GRADED[i][1]),
                     player.getRandom());
                  player.getInventory().setItem(5 + i, stack); // the join books sit in the first slots
                  LOG.info(P + "slot {}: {} graded {}", i, GRADED[i][0], com.sololeveling.GearGrades.gradeOf(stack));
               }
            });
         }
         if (view.quest().equals("#refinery")) {
            mc.options.hideGui = true;
            server.execute(() -> {
               var player = server.getPlayerList().getPlayers().getFirst();
               var level = server.overworld();
               net.minecraft.core.BlockPos at = player.blockPosition().offset(0, 0, 3);
               level.setBlock(at, com.sololeveling.Refinery.BLOCK.get().defaultBlockState(), 3);
               level.setBlock(at.offset(2, 0, 1), net.minecraft.world.level.block.Blocks.LANTERN.defaultBlockState(), 3);
               level.setDayTime(18000);
               player.teleportTo(level, at.getX() + 0.5 - 1.6, at.getY() + 1.3, at.getZ() + 0.5 - 2.4, java.util.Set.of(), -34.0F, 22.0F);
            });
         } else {
            mc.options.hideGui = false;
            mc.setScreen(new TooltipView(5 + Integer.parseInt(view.quest().substring(1))));
         }
      } else if (this.tick == 60) {
         String name = "pack-" + view.name() + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
      }
      if (++this.tick >= 70) {
         this.tick = 0;
         this.index++;
         mc.setScreen(null);
         mc.options.hideGui = false;
      }
   }

   /** Draws one inventory item's tooltip, as hovering would (Legendary Tooltips adds its frame on the way). */
   private static final class TooltipView extends net.minecraft.client.gui.screens.Screen {
      private final int slot;

      TooltipView(int slot) {
         super(net.minecraft.network.chat.Component.empty());
         this.slot = slot;
      }

      @Override
      public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partial) {
         super.render(graphics, mouseX, mouseY, partial);
         var stack = Minecraft.getInstance().player.getInventory().getItem(this.slot);
         graphics.renderItem(stack, this.width / 2 - 120, this.height / 2 - 40);
         graphics.renderTooltip(this.font, stack, this.width / 2 - 100, this.height / 2 - 30);
      }

      @Override
      public boolean isPauseScreen() {
         return false;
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
