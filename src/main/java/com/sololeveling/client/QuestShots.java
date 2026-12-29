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
         new View("03-act-3", "va_beacon", false), new View("06-vigil", "va_rest", false), new View("07-valley", "ev_westgate", false), new View("07-lords", "lo_vael", false), new View("08-kingswake", "ex_camps28", false),
         new View("11-gates", "ga_rank_b", false), new View("12-reading", "re_house_all", false), new View("13-questions", "qu_6", false), new View("14-first-steps", "aw_home", false),
         new View("15-jobs", "jo_stones", false), new View("16-arms", "ar_graded", false), new View("17-hunts", "en_elder", false),
         new View("18-lands", "ex_land_regions_unexplored_prismachasm", false), new View("19-wide-world", "ex_raids_all", false), new View("20-dragons", "dk_all", false),
         new View("21-smithy", "sm_anvil", false), new View("22-work", "wo_villager", false), new View("23-kitchen", "co_croptopia", false), new View("24-forever", "fw_120", false)));
      for (View view : List.copyOf(v)) {
         v.add(new View(view.name() + "-small", view.quest(), false, true));
      }
      // pages open: steps of the story, one with much text, one whose words wait for the page before, one to read
      for (String page : new String[] {"aw_start", "st_gate", "kw_warden", "re_first", "lo_start", "va_rest", "lo_crake", "lo_vael", "ev_westgate", "ev_first", "st_captain", "fw_beacons", "va_ten", "st_barrow", "va_cistern", "qu_4", "ev_choir", "st_kneel"}) {
         v.add(new View("page-" + page, page, true));
         v.add(new View("page-" + page + "-small", page, true, true));
      }
      // the chapters of floors and the last acts, as far as a hunter has come: "@n" wins everything up to floor n first (@0: the castle)
      for (String[] stage : new String[][] {{"@", "kw_cleared"}, {"@0", "st_floor1", "sp_enter"}, {"@3", "st_floor5", "sp_3"}, {"@10", "st_floor10", "sp_10", "sp_11"}, {"@20", "st_floor20", "sp_10", "sp_15", "sp_quiet"}}) {
         for (int n = 1; n < stage.length; n++) {
            v.add(new View("won" + stage[0] + "-" + stage[n], (n == 1 ? stage[0] + " " : "") + stage[n], false));
            v.add(new View("won" + stage[0] + "-" + stage[n] + "-small", stage[n], false, true));
         }
      }
      v.add(new View("page-fw_open", "fw_open", true));
      // the scale the owner plays at: the whole window at GUI scale 2
      for (View view : List.copyOf(v)) {
         if (List.of("01-act-1", "14-first-steps", "19-wide-world", "page-aw_start", "page-st_gate").contains(view.name())) {
            v.add(new View(view.name() + "-wide", view.quest(), view.open()));
         }
      }
      v.add(new View("pins", "#pins", false)); // the pinned quests at the side of the screen
      String only = System.getProperty("sololeveling.questshots.only", "");
      if (!only.isEmpty()) {
         List<String> names = List.of(only.split(","));
         v.removeIf(view -> !names.contains(view.name()));
      }
   if (Boolean.getBoolean("sololeveling.packshots.story")) {
      // the story in the whole pack (docs/story/BUILT.md): a new world of the real kind, the Records, a page and the book in the pack's fonts, pieces where they lie
      v.clear();
      for (String size : new String[] {"", "-small"}) {
         boolean small = !size.isEmpty();
         for (String page : new String[] {"#records", "#questions", "#season", "#page", "#sign"}) {
            v.add(new View("story-" + page.substring(1) + size, page, false, small));
         }
         for (String page : new String[] {"cr_raid", "ga_gates10", "re_first"}) {
            v.add(new View("story-book-" + page + size, page, false, small));
         }
         v.add(new View("story-book-page" + size, "ga_sealed", true, small));
      }
      for (String piece : new String[] {"c01", "v18", "e02", "v32", "v19", "v25", "v26", "v23", "v29", "e01", "e06", "v24", "e10", "v21", "v22"}) {
         v.add(new View("story-at-" + piece, "#at " + piece, false));
      }
      return v;
   }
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

   /** Which of these pages this hunter's book shows. */
   private static List<String> shown(List<String> keys) throws ReflectiveOperationException {
      Class<?> file = Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile"), team = Class.forName("dev.ftb.mods.ftbquests.quest.TeamData");
      Object book = file.getMethod("getInstance").invoke(null), own = file.getField("selfTeamData").get(book);
      List<String> shown = new java.util.ArrayList<>();
      for (String key : keys) {
         Object quest = book.getClass().getMethod("getQuest", long.class).invoke(book, id(key));
         if ((Boolean)quest.getClass().getMethod("isVisible", team).invoke(quest, own)) {
            shown.add(key);
         }
      }
      return shown;
   }

   private static final List<String> FLOORS = java.util.stream.IntStream.rangeClosed(1, 20).mapToObj(n -> n == 1 ? "sp_enter" : "sp_" + n).toList();
   private static final List<String> LAST = List.of("st_floor1", "st_floor5", "st_floor10", "st_floor15", "st_floor19", "st_floor20", "sp_quiet", "fw_open");
   private static final List<String> SIDES = List.of("sp_rank_a", "tr_together", "tr_solo", "tr_swift", "sp_pages1", "tr_surgeon", "sp_level100", "sp_pages2", "tr_patient");

   /** After so many floors won (-1: the castle still stands): nothing of what comes later may be there. */
   private static void seen(int won) {
      try {
         int floors = won < 0 ? 0 : Math.min(20, won + 1);
         int last = won < 0 ? 0 : won < 1 ? 1 : won < 5 ? 2 : won < 10 ? 3 : won < 15 ? 4 : won < 19 ? 5 : won < 20 ? 6 : 8;
         int sides = won < 1 ? 0 : won < 10 ? 4 : won < 11 ? 6 : won < 20 ? 7 : 9;
         List<String> f = shown(FLOORS), l = shown(LAST), s = shown(SIDES);
         boolean right = f.equals(FLOORS.subList(0, floors)) && l.equals(LAST.subList(0, last)) && s.equals(SIDES.subList(0, sides));
         LOG.info(P + "{} {} floors won: {} floor pages, {} pages of the last acts, {} side pages to be seen, and no other", right ? "PASS" : "FAIL " + f + l + s, won, floors, last, sides);
      } catch (ReflectiveOperationException | LinkageError e) {
         LOG.error(P + "FAIL the hidden pages", e);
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
      if (view.quest().startsWith("@")) {
         // the real way: milestones, and the book finds out by itself
         int won = view.quest().startsWith("@ ") ? -1 : Integer.parseInt(view.quest().substring(1, view.quest().indexOf(' ')));
         if (this.tick == 0 && won >= 0) {
            server.execute(() -> {
               var player = server.getPlayerList().getPlayers().getFirst();
               com.sololeveling.Milestones.award(player, "citadel_cleared");
               for (int n = 1; n <= won; n++) {
                  com.sololeveling.Milestones.award(player, "spire_" + n);
               }
            });
         }
         if (++this.tick < 60) {
            return;
         }
         this.tick = 0;
         seen(won);
         view = new View(view.name(), view.quest().substring(view.quest().indexOf(' ') + 1), view.open(), view.small());
         VIEWS.set(this.index, view);
      }
      if (view.quest().startsWith("#") && Boolean.getBoolean("sololeveling.packshots.story")) {
         this.story(mc, server, view);
         return;
      }
      if (view.quest().equals("#pins")) {
         this.pins(mc);
         return;
      }
      if (view.quest().startsWith("#")) {
         this.special(mc, server, view);
         return;
      }
      if (this.tick == 0) {
         mc.getWindow().setWindowed(view.small() ? 854 : 1600, view.small() ? 480 : 900);
         mc.options.guiScale().set(view.small() || view.name().endsWith("-wide") ? 2 : 3);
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

   /** Two finished quests and an open one pinned by hand: only the open one may stand at the side of the screen. */
   private void pins(Minecraft mc) {
      String[] keys = {"aw_start", "aw_skill", "cr_land30"};
      try {
         Class<?> file = Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile"), tracker = Class.forName("dev.ftb.mods.ftbquests.client.PinnedQuestsTracker");
         Object own = file.getField("selfTeamData").get(file.getMethod("getInstance").invoke(null));
         if (this.tick == 0) {
            mc.setScreen(null);
            Method pin = own.getClass().getMethod("setQuestPinned", net.minecraft.world.entity.player.Player.class, long.class, boolean.class);
            for (String key : keys) {
               pin.invoke(own, mc.player, id(key), true);
            }
         } else if (this.tick == 60) {
            Object book = file.getMethod("getInstance").invoke(null);
            Method completed = own.getClass().getMethod("isCompleted", Class.forName("dev.ftb.mods.ftbquests.quest.QuestObject"));
            StringBuilder done = new StringBuilder();
            for (String key : keys) {
               done.append(completed.invoke(own, book.getClass().getMethod("getQuest", long.class).invoke(book, id(key))).equals(true) ? "1" : "0");
            }
            java.lang.reflect.Field data = tracker.getDeclaredField("renderData");
            data.setAccessible(true);
            Object drawn = data.get(tracker.getField("INSTANCE").get(null));
            Method ids = drawn.getClass().getDeclaredMethod("lineQuestIds");
            ids.setAccessible(true);
            java.util.Set<Object> shown = new java.util.HashSet<>((java.util.Collection<?>)ids.invoke(drawn));
            boolean right = done.toString().equals("110") && shown.equals(java.util.Set.of(id("cr_land30")));
            LOG.info(P + "{} finished quests leave the pinned list: done {}, shown {}", right ? "PASS" : "FAIL", done, shown);
            Screenshot.grab(mc.gameDirectory, "quest-pins.png", mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot quest-pins.png"));
         }
      } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
         LOG.error(P + "FAIL the pinned list", e);
      }
      if (++this.tick >= 70) {
         this.tick = 0;
         this.index++;
      }
   }

   /** The story's own screens, with test texts, and pieces where they lie in the world. */
   private void story(Minecraft mc, MinecraftServer server, View view) {
      boolean there = view.quest().startsWith("#at ");
      if (this.tick == 0) {
         mc.setScreen(null);
         mc.getWindow().setWindowed(view.small() ? 854 : 1600, view.small() ? 480 : 900);
         mc.options.guiScale().set(view.small() ? 2 : 3);
         mc.resizeDisplay();
         server.execute(() -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            if (there) {
               com.sololeveling.LoreStage.at(player, view.quest().substring(4));
            } else {
               com.sololeveling.LoreStage.half(player);
            }
         });
      } else if (this.tick == 20 && !there) {
         String what = view.quest().substring(1);
         RecordsPage.open = what.equals("questions") ? '?' : what.equals("season") ? 'g' : 'h';
         RecordsPage.question = 0;
         RecordsPage.scroll = 0;
         mc.setScreen(what.equals("page") ? new LoreScreen(com.sololeveling.Lore.PIECES.get("h01"), null, LoreShots.LONG)
            : what.equals("sign") ? new LoreScreen(com.sololeveling.Lore.PIECES.get("v01"), null, LoreShots.SIGN) : new StatusScreen(StatusScreen.Page.RECORDS));
      } else if (this.tick == (there ? 900 : 60)) {
         String name = "quest-" + view.name() + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
         if (there) {
            server.execute(() -> LOG.info(P + "{} {} lies in its place", com.sololeveling.LoreStage.lies(server.overworld(), view.quest().substring(4)) ? "PASS" : "FAIL", view.quest().substring(4)));
         }
      }
      if (++this.tick >= (there ? 920 : 70)) {
         this.tick = 0;
         this.index++;
         mc.setScreen(null);
      }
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
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(Boolean.getBoolean("sololeveling.packshots.story") ? WorldPresets.NORMAL : WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
