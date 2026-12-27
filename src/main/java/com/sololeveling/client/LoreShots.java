package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.Lore;
import com.sololeveling.LoreStage;
import com.sololeveling.Net;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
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
 * The reading machine in pictures and checked on a client (gradle --offline runLoreShotsClient): pages in three sizes and four looks at two window
 * sizes, the Records empty, half and full, a question from its dots to its envelope, the notes at the edge. Pictures whose name begins with
 * lore-story show words of the story and are for builders only; all others carry a stand-in text.
 */
public final class LoreShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling loreshots] ", WORLD = "sl-loreshots";
   static final String[] LONG = {"The ferryman's third notice", "a stand-in for pictures",
      "To whoever finds this sheet: it says nothing. It is as long as the longest page of the story and stands here so that the paper, the letters and the arrows can be looked at.\n\n"
         + "1 past. The first line of a list.\n2 past. The second line of a list, which is longer than the paper is wide and goes on below.\n3 past. The third.\n\n"
         + "**What matters is set in thick letters.** *Another hand writes in its own ink, and leans a little.* Then the first hand goes on, as if nobody had written between.\n\n"
         + "A last paragraph, so that there is certainly a second page. It counts the boats on the river: one, two, three, four, and one that is only a log. The log is the fastest.\n\n---\n"
         + "*This part begins on a page of its own, whatever came before.*\n\nAnd ends here."};
   static final String[] SHORT = {"A short note", "nobody", "Back at noon."};
   static final String[] SIGN = {"A milestone", "a stand-in", "NORTH: A ROAD\nSOUTH: A ROAD\nEAST: A FIELD\nMIND THE GOAT"};
   static final String[] THING = {"A bent spoon", "a stand-in", "A spoon of tin, bent once and bent back. On the handle somebody has scratched a small fish.\n\nIt still works."};

   private record View(String name, int width, int height, int scale, int size, boolean plain, Consumer<ServerPlayer> server, Runnable open) {
   }

   private final List<View> views = new ArrayList<>();
   private boolean started, done;
   private int titleTicks, waitTicks, worldTicks, index, tick, pass, fail;

   public LoreShots() {
      for (int size = 0; size < 3; size++) {
         this.page("long-size" + size, 1600, 900, 3, size, false, "h01", LONG, 0);
         this.page("short-size" + size, 1600, 900, 3, size, false, "h01", SHORT, 0);
         this.page("long-small-size" + size, 854, 480, 2, size, false, "h01", LONG, 0);
      }
      this.page("long-page2", 1600, 900, 3, 0, false, "h01", LONG, 1);
      this.page("long-plain", 1600, 900, 3, 1, true, "h01", LONG, 0);
      this.page("sign", 1600, 900, 3, 0, false, "v01", SIGN, 0);
      this.page("sign-plain", 1600, 900, 3, 2, true, "v01", SIGN, 0);
      this.page("thing", 1600, 900, 3, 0, false, "l03", THING, 0);
      this.page("wide", 1920, 1057, 2, 2, false, "h01", LONG, 0);
      for (int[] window : new int[][]{{1600, 900, 3}, {854, 480, 2}}) {
         String at = window[0] < 1000 ? "-small" : "";
         this.records("records-empty" + at, window, p -> LoreStage.none(p), 'f', 0);
         this.records("records-half" + at, window, p -> LoreStage.half(p), 'f', 0);
         this.records("records-full" + at, window, p -> LoreStage.full(p), 'f', 0);
         this.records("questions-half" + at, window, p -> LoreStage.half(p), '?', 0);
         this.records("season-half" + at, window, p -> LoreStage.half(p), 'g', 0);
         this.records("season-full" + at, window, p -> LoreStage.full(p), 'g', 0);
         this.records("questions-full" + at, window, p -> LoreStage.full(p), '?', 0);
      }
      this.views.add(new View("notes", 1600, 900, 3, 0, false, LoreStage::none, () -> {
         LoreHud.onNote(new Net.LoreNote(Lore.number("f01"), 24, 124));
         LoreHud.onHeld(new Net.LoreHeld("Maro", Lore.number("l03"), true));
      }));
      this.views.add(new View("placed", 1600, 900, 3, 0, false, LoreStage::placed, () -> {
         LoreHud.clear();
         Minecraft.getInstance().setScreen(null);
      }));
      String only = System.getProperty("sololeveling.loreshots.only", "");
      if (!only.isEmpty()) {
         this.views.removeIf(v -> java.util.Arrays.stream(only.split(",")).noneMatch(v.name::contains));
      }
   }

   private void page(String name, int width, int height, int scale, int size, boolean plain, String piece, String[] text, int page) {
      this.views.add(new View(name, width, height, scale, size, plain, null, () -> {
         LoreScreen screen = new LoreScreen(Lore.PIECES.get(piece), null, text);
         Minecraft.getInstance().setScreen(screen);
         screen.page = page;
         screen.layout();
      }));
   }

   private void records(String name, int[] window, Consumer<ServerPlayer> server, char open, int question) {
      this.views.add(new View(name, window[0], window[1], window[2], 0, false, server, () -> {
         RecordsPage.open = open;
         RecordsPage.question = question;
         RecordsPage.scroll = 0;
         Minecraft.getInstance().setScreen(new StatusScreen(StatusScreen.Page.RECORDS));
      }));
   }

   private void check(String what, boolean ok) {
      if (ok) {
         this.pass++;
         LOG.info(P + "PASS {}", what);
      } else {
         this.fail++;
         LOG.error(P + "FAIL {}", what);
      }
   }

   /** Every piece in every size at both windows: all of it lands on pages, no line is wider than its paper. */
   private void everyPiece(Minecraft mc) {
      boolean fits = true;
      int most = 0;
      for (int size = 0; size < 3; size++) {
         Reading.set(Reading.SIZE, size);
         for (Lore.Piece piece : Lore.PIECES.values()) {
            LoreScreen screen = new LoreScreen(piece, null);
            mc.setScreen(screen);
            fits &= screen.pages() > 0 && screen.whole();
            most = Math.max(most, screen.pages());
         }
      }
      Reading.set(Reading.SIZE, 0);
      mc.setScreen(null);
      this.check("all 124 pieces fit their pages in all three sizes at " + mc.getWindow().getGuiScaledWidth() + " x " + mc.getWindow().getGuiScaledHeight() + " (at most " + most + " pages)", fits);
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.started) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titleTicks == 60) {
            this.started = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(WORLD + "-" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
               registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
         }
         return;
      }
      if (this.done) {
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         if (++this.waitTicks > 20 * 300) {
            this.check("the world loads", false);
            this.finish(mc);
         }
         return;
      }
      if (++this.worldTicks < 100) {
         return;
      }
      if (this.index >= this.views.size()) {
         this.finish(mc);
         return;
      }
      View view = this.views.get(this.index);
      int t = this.tick++;
      if (t == 0) {
         mc.setScreen(null);
         mc.gui.getChat().clearMessages(true);
         mc.getWindow().setWindowed(view.width, view.height);
         mc.options.guiScale().set(view.scale);
         mc.resizeDisplay();
         if (view.server != null) {
            mc.getSingleplayerServer().execute(() -> view.server.accept(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst()));
         }
      } else if (t == 10) {
         mc.resizeDisplay();
         Reading.set(Reading.SIZE, view.size);
         Reading.set(Reading.PLAIN, view.plain);
         if (this.index == 0 || view.name.equals("long-small-size0")) {
            this.everyPiece(mc);
            Reading.set(Reading.SIZE, view.size);
         }
         view.open.run();
      } else if (t == 30) {
         if (view.name.startsWith("records-half")) {
            this.check("the client knows what is in the Records (" + Lore.have(Sys.data(mc.player), 'f') + " of " + Lore.count('f') + ")", Lore.have(Sys.data(mc.player), 'f') == 10);
         }
         this.shoot(mc, view.name);
         if (view.name.startsWith("questions-full")) {
            // on into one question: its envelope, then the answer
            RecordsPage.question = RecordsPage.questions().getFirst().n();
         } else if (view.name.startsWith("questions-half")) {
            RecordsPage.question = RecordsPage.questions().getFirst().n();
         } else {
            this.next();
         }
      } else if (t == 45) {
         this.shoot(mc, view.name + "-one");
         boolean full = view.name.startsWith("questions-full");
         net.neoforged.neoforge.network.PacketDistributor.sendToServer(new Net.Action(full ? com.sololeveling.Actions.LORE_ENVELOPE : com.sololeveling.Actions.LORE_NUDGE, RecordsPage.question, 0));
      } else if (t == 60) {
         boolean full = view.name.startsWith("questions-full");
         this.check((full ? "the answer" : "the hint") + " reached this hunter's window", LoreHud.LETTERS.containsKey(RecordsPage.question + (full ? 100 : 0)));
         this.shoot(mc, view.name + "-two");
         LoreHud.LETTERS.clear();
         this.next();
      }
   }

   private void next() {
      this.index++;
      this.tick = 0;
   }

   private void shoot(Minecraft mc, String name) {
      String file = "lore-" + (name.startsWith("records") || name.startsWith("questions") || name.equals("notes") || name.equals("placed") ? "story-" : "") + name + ".png";
      Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", file));
   }

   private void finish(Minecraft mc) {
      this.done = true;
      LOG.info(P + "{}: {} passed, {} failed", this.fail == 0 ? "PASSED" : "FAILED", this.pass, this.fail);
      mc.stop();
   }
}
