package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Jobs;
import com.sololeveling.Mastery;
import com.sololeveling.Net;
import com.sololeveling.Party;
import com.sololeveling.Passives;
import com.sololeveling.Raids;
import com.sololeveling.Work;
import com.sololeveling.PlayerData;
import com.sololeveling.Quests;
import com.sololeveling.Rank;
import com.sololeveling.Skills;
import com.sololeveling.Stat;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The System window (K). One framed panel with a row of tabs; every page is drawn with fills and text only.
 * Pages register their clickable areas while they draw, so a button is one call.
 */
public class StatusScreen extends Screen {
   static final int W = 312;
   static final int H = 254;
   static final int PAD = 12;
   /** Where a page's content starts, below the title and the tabs. */
   static final int TOP = 46;
   private static final int ROW = 15;
   private static final int BUTTON = 11;
   /** The width of the big level box on the Status page. */
   private static final int LEVEL_BOX = 58;
   private static final long OPEN_MS = 160L;

   public enum Page {
      STATUS, SKILLS, QUESTS, JOB, MASTERY, WORK, RECORDS, PARTY, RAIDS, BOSSES, SETTINGS, GUIDE;

      /** Party, raids, bosses and the settings are the hunter board, a window of its own on its own key; the rest is the System window. */
      boolean board() {
         return this == PARTY || this == RAIDS || this == BOSSES || this == SETTINGS;
      }

      Component label() {
         return Component.translatable("gui.solo_leveling.tab." + this.name().toLowerCase(Locale.ROOT));
      }
   }

   /** A clickable area and what it does (the flag is true for a shift-click). */
   private record Hit(int x0, int y0, int x1, int y1, java.util.function.Consumer<Boolean> action) {
      boolean contains(double x, double y) {
         return x >= this.x0 && x < this.x1 && y >= this.y0 && y < this.y1;
      }
   }

   /** The page the window was last on; it reopens there. */
   private static Page lastPage = Page.STATUS;
   private static Page lastBoard = Page.PARTY;

   private final long openedAt = System.currentTimeMillis();
   private final List<Hit> hits = new ArrayList<>();
   Page page;
   /** The self-test points at a row without a mouse; -1 in normal play. */
   int forcedHover = -1;
   int bossScroll;
   private int bossMax;
   private int mouseX;
   private int mouseY;

   public StatusScreen() {
      this(lastPage);
   }

   /** The hunter board, on the page it was last on. */
   public static StatusScreen board() {
      return new StatusScreen(lastBoard);
   }

   public StatusScreen(Page page) {
      super(Component.translatable("gui.solo_leveling.status"));
      this.page = page;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   public boolean isInGameUi() {
      return true;
   }

   /** The world stays visible behind the panel: only a light dim, no blur. */
   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float a) {
      g.fill(0, 0, this.width, this.height, 0x50020812);
   }

   private int left() {
      return (this.width - W) / 2;
   }

   private int top() {
      return Math.max(4, (this.height - H) / 2);
   }

   boolean over(int x0, int y0, int x1, int y1) {
      return this.forcedHover < 0 && this.mouseX >= x0 && this.mouseX < x1 && this.mouseY >= y0 && this.mouseY < y1;
   }

   void hit(int x0, int y0, int x1, int y1, java.util.function.Consumer<Boolean> action) {
      this.hits.add(new Hit(x0, y0, x1, y1, action));
   }

   void click(float pitch) {
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float a) {
      this.renderBackground(g, mouseX, mouseY, a);
      LocalPlayer player = this.minecraft.player;
      if (player == null) {
         return;
      }
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.hits.clear();
      PlayerData data = Sys.data(player);
      int x = this.left();
      int y = this.top();
      int right = x + W - PAD;

      // the panel unfolds from its middle line when it opens
      float open = Math.clamp((System.currentTimeMillis() - this.openedAt) / (float)OPEN_MS, 0.0F, 1.0F);
      open = 1.0F - (1.0F - open) * (1.0F - open);
      boolean unfolding = open < 1.0F;
      if (unfolding) {
         int half = Math.round((H / 2 + 3) * open);
         g.enableScissor(x - 3, y + H / 2 - half, x + W + 3, y + H / 2 + half);
      }

      Ui.panel(g, x, y, W, H);
      Ui.textScaled(g, this.font, Component.translatable("gui.solo_leveling.page." + this.page.name().toLowerCase(Locale.ROOT)), x + W / 2.0F, y + 8, 1.5F,
         Ui.BRIGHT);
      this.tabs(g, x, y + 27);
      Ui.divider(g, x + PAD, right, y + 39);

      switch (this.page) {
         case STATUS -> this.statusPage(g, player, data, x, y);
         case SKILLS -> this.skillsPage(g, data, x, y);
         case QUESTS -> this.questsPage(g, data, x, y);
         case JOB -> this.jobPage(g, data, x, y);
         case MASTERY -> this.masteryPage(g, data, x, y);
         case WORK -> this.workPage(g, data, x, y);
         case RECORDS -> RecordsPage.render(this, g, data, x, y);
         case PARTY -> this.partyPage(g, player, x, y);
         case RAIDS -> this.raidsPage(g, player, data, x, y);
         case BOSSES -> this.bossesPage(g, data, x, y);
         case SETTINGS -> this.settingsPage(g, x, y);
         case GUIDE -> this.guidePage(g, x, y);
      }

      if (unfolding) {
         g.disableScissor();
      }
   }

   /** The row of page names; the open page is bright and underlined. */
   private void tabs(GuiGraphics g, int x, int y) {
      Page[] pages = java.util.Arrays.stream(Page.values()).filter(p -> p.board() == this.page.board()).toArray(Page[]::new);
      int total = 0;
      for (Page p : pages) {
         total += this.font.width(p.label());
      }
      int room = W - 2 * PAD;
      int gap = pages.length > 1 ? Math.min(18, (room - total) / (pages.length - 1)) : 0;
      int tx = x + (W - total - gap * (pages.length - 1)) / 2;
      for (Page p : pages) {
         Component label = p.label();
         int w = this.font.width(label);
         boolean active = p == this.page;
         boolean hovered = this.over(tx - 3, y - 3, tx + w + 3, y + 11);
         Ui.text(g, this.font, label, tx, y, active ? Ui.BRIGHT : hovered ? Ui.TEXT : Ui.DIM);
         if (active) {
            g.fill(tx - 1, y + 10, tx + w, y + 11, Ui.CYAN);
         } else {
            this.hit(tx - 3, y - 3, tx + w + 3, y + 11, shift -> {
               this.page = p;
               if (p.board()) {
                  lastBoard = p;
               } else {
                  lastPage = p;
               }
               this.click(1.2F);
            });
         }
         tx += w + gap;
      }
   }

   // ---------------------------------------------------------------- status

   private int statsY() {
      return this.top() + TOP + 98;
   }

   /** The stat row under the mouse, or -1. */
   private int statRow() {
      if (this.forcedHover >= 0) {
         return this.forcedHover;
      }
      int x = this.left();
      if (this.mouseX < x + PAD - 2 || this.mouseX >= x + W - PAD + 2) {
         return -1;
      }
      for (int i = 0; i < Stat.values().length; i++) {
         int ry = this.statsY() + i * ROW;
         if (this.mouseY >= ry && this.mouseY < ry + ROW - 1) {
            return i;
         }
      }
      return -1;
   }

   private static boolean canBuy(PlayerData data, Stat stat) {
      return data.rank(stat) < stat.limit() && data.points >= Stat.cost(data.rank(stat));
   }

   private void statusPage(GuiGraphics g, LocalPlayer player, PlayerData data, int x, int y) {
      Rank rank = Sys.rank(data);
      int right = x + W - PAD;
      int cy = y + TOP;

      // who
      Component none = Component.translatable("gui.solo_leveling.none");
      this.info(g, x, cy, "gui.solo_leveling.name", player.getName(), Ui.TEXT);
      this.info(g, x, cy + 11, "gui.solo_leveling.rank", Component.translatable("gui.solo_leveling.rank.value", rank.name()), rank.color);
      // the trial for the next rank, once the level allows it
      Rank nextRank = com.sololeveling.Trials.next(data);
      if (nextRank != null) {
         boolean running = data.num("trial.wave") > 0;
         // without the boss raid the chip says what is missing; pressing it has the System explain
         boolean locked = !running && com.sololeveling.Trials.needsBossRaid(data, nextRank);
         Component chip = Component.translatable(running ? "gui.solo_leveling.trial.running" : locked ? (nextRank == Rank.C ? "gui.solo_leveling.trial.locked.any" : "gui.solo_leveling.trial.locked") : "gui.solo_leveling.trial.begin", nextRank.name());
         // after the rank, but never nearer the level box than 10 pixels; a chip too long for that goes up beside
         // the name instead (the owner saw "RANK C TRIAL" touching the box)
         int rankEnd = x + PAD + 44 + this.font.width(Component.translatable("gui.solo_leveling.rank.value", rank.name()));
         int cw = this.font.width(chip) + 8;
         int limit = right - LEVEL_BOX - 10;
         int cx = Math.min(rankEnd + 8, limit - cw);
         int chipY = cy + 9;
         if (cx < rankEnd + 5) {
            cx = limit - cw;
            chipY = cy - 2;
         }
         boolean hovered = !running && this.over(cx, chipY, cx + cw, chipY + 11);
         g.fill(cx, chipY, cx + cw, chipY + 11, Ui.alpha(nextRank.color, running || locked && !hovered ? 0x18 : hovered ? 0x70 : 0x38));
         g.renderOutline(cx, chipY, cw, 11, Ui.alpha(nextRank.color, running || locked ? 0x60 : 0xFF));
         Ui.text(g, this.font, chip, cx + 4, chipY + 2, running ? Ui.DIM : hovered ? Ui.BRIGHT : locked ? Ui.DIM : nextRank.color);
         if (!running) {
            this.hit(cx, chipY, cx + cw, chipY + 11, shift -> {
               this.action(Actions.RANK_TRIAL, 0, 0);
               this.onClose();
            });
         }
      }
      Jobs.Job job = Jobs.of(data);
      boolean hasJob = job != Jobs.Job.NONE;
      this.info(g, x, cy + 22, "gui.solo_leveling.job", hasJob ? Component.translatable(job.key()) : none, hasJob ? job.color : Ui.DIM);
      this.info(g, x, cy + 33, "gui.solo_leveling.title", hasJob ? Component.translatable("title.solo_leveling." + job.id()) : none, hasJob ? Ui.TEXT : Ui.DIM);

      // level, large, in its own box
      int lw = LEVEL_BOX;
      int lx = right - lw;
      int ly = cy - 1;
      g.fillGradient(lx, ly, lx + lw, ly + 43, 0x404FD8FF, 0x104FD8FF);
      g.renderOutline(lx, ly, lw, 43, Ui.FRAME);
      Ui.textScaled(g, this.font, Component.literal(Integer.toString(data.level)), lx + lw / 2.0F + 0.5F, ly + 6, 2.0F, Ui.TEXT);
      Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.level"), lx + lw / 2 + 1, ly + 29, Ui.CYAN);

      Ui.divider(g, x + PAD, right, cy + 48);

      // bars
      float maxHealth = player.getMaxHealth();
      float maxMana = Sys.maxMana(data);
      boolean maxed = data.level >= Sys.MAX_LEVEL;
      long need = Sys.xpForLevel(data.level);
      this.bar(g, x, cy + 55, "gui.solo_leveling.hp", 0xFFFF6B6B, player.getHealth() / maxHealth, 0xFFFF6B6B, 0xFFA02030,
         Component.literal(Mth.ceil(player.getHealth()) + " / " + Mth.ceil(maxHealth)));
      this.bar(g, x, cy + 67, "gui.solo_leveling.mp", 0xFF6BA8FF, Math.min(1.0F, data.mana / maxMana), 0xFF6BA8FF, 0xFF2040B0,
         Component.literal((int)Math.min(data.mana, maxMana) + " / " + (int)maxMana)); // never shows more than the maximum (a job change lowers it before the next sync)
      this.bar(g, x, cy + 79, "gui.solo_leveling.xp", Ui.CYAN, maxed ? 1.0F : (float)data.xp / need, 0xFF7FE8FF, 0xFF1890C0,
         maxed ? Component.translatable("gui.solo_leveling.max") : Component.literal(data.xp + " / " + need));

      Ui.divider(g, x + PAD, right, cy + 92);

      // stats
      int hover = this.statRow();
      Stat[] stats = Stat.values();
      int bx = right - BUTTON;
      for (int i = 0; i < stats.length; i++) {
         Stat stat = stats[i];
         int ry = this.statsY() + i * ROW;
         int value = data.rank(stat);
         if (i == hover) {
            g.fill(x + PAD - 3, ry - 1, right + 3, ry + ROW - 2, 0x204FD8FF);
         }
         g.fill(x + PAD, ry + 2, x + PAD + 2, ry + 11, stat.color);
         Ui.text(g, this.font, Component.translatable(stat.key()), x + PAD + 7, ry + 3, Ui.TEXT);
         Ui.textRight(g, this.font, Component.literal(Integer.toString(value)), x + 150, ry + 3, value > Stat.MAX_RANK ? Ui.GOLD : value > 0 ? stat.color : Ui.TEXT);
         if (value <= Stat.MAX_RANK) {
            Ui.text(g, this.font, Component.literal("/ " + Stat.MAX_RANK), x + 154, ry + 3, Ui.FAINT);
         }
         boolean atMax = value >= stat.limit();
         Component cost = atMax ? Component.translatable("gui.solo_leveling.max") : Component.translatable("gui.solo_leveling.cost", Stat.cost(value));
         Ui.textRight(g, this.font, cost, bx - 8, ry + 3, atMax ? Ui.GOLD : Ui.DIM);
         if (!atMax) {
            this.plus(g, bx, ry + 1, canBuy(data, stat), this.over(bx - 1, ry, bx + BUTTON + 1, ry + BUTTON + 2));
            this.hit(bx - 1, ry, bx + BUTTON + 1, ry + BUTTON + 2, shift -> this.allocate(stat, shift));
         }
      }

      int fy = this.statsY() + stats.length * ROW;
      Ui.divider(g, x + PAD, right, fy + 2);

      // footer: points to spend, and either what the hovered stat does or how to spend faster
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.points"), x + PAD, fy + 9, Ui.TEXT);
      Ui.textRight(g, this.font, Component.literal(Integer.toString(data.points)), right, fy + 9, data.points > 0 ? Ui.CYAN : Ui.DIM);
      Component hint = hover >= 0 ? Component.translatable(stats[hover].key() + (data.rank(stats[hover]) >= Stat.MAX_RANK && stats[hover] != Stat.AGILITY ? ".desc.past" : ".desc")) : Component.translatable("gui.solo_leveling.hint");
      Ui.text(g, this.font, hint, x + PAD, fy + 21, hover >= 0 ? stats[hover].color : Ui.FAINT);
   }

   private void info(GuiGraphics g, int x, int y, String label, Component value, int color) {
      Ui.text(g, this.font, Component.translatable(label), x + PAD, y, Ui.DIM);
      Ui.text(g, this.font, value, x + PAD + 44, y, color);
   }

   private void bar(GuiGraphics g, int x, int y, String label, int labelColor, float fraction, int light, int dark, Component value) {
      Ui.text(g, this.font, Component.translatable(label), x + PAD, y, labelColor);
      Ui.bar(g, x + PAD + 22, y, 140, 8, fraction, light, dark);
      Ui.textRight(g, this.font, value, x + W - PAD, y, Ui.TEXT);
   }

   /** The + button: a small framed square, bright when the next rank can be bought, lit when the mouse is on it. */
   private void plus(GuiGraphics g, int x, int y, boolean enabled, boolean hovered) {
      int frame = enabled ? (hovered ? Ui.BRIGHT : Ui.CYAN) : 0xFF2A4258;
      int sign = enabled ? (hovered ? 0xFFFFFFFF : Ui.BRIGHT) : 0xFF3A566E;
      g.fill(x, y, x + BUTTON, y + BUTTON, enabled ? (hovered ? 0x904FD8FF : 0x384FD8FF) : 0x30102030);
      g.renderOutline(x, y, BUTTON, BUTTON, frame);
      g.fill(x + 3, y + 5, x + 8, y + 6, sign);
      g.fill(x + 5, y + 3, x + 6, y + 8, sign);
   }

   /** Asks the server for one rank of the stat, or up to five with shift. Returns false when the next rank can't be bought. */
   boolean allocate(Stat stat, boolean five) {
      LocalPlayer player = this.minecraft.player;
      if (player == null || !canBuy(Sys.data(player), stat)) {
         return false;
      }
      PacketDistributor.sendToServer(new Net.Allocate(stat.ordinal(), five ? 5 : 1));
      this.click(five ? 1.25F : 1.5F);
      return true;
   }

   // ---------------------------------------------------------------- mastery

   private void masteryPage(GuiGraphics g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      Mastery.Weapon[] weapons = Mastery.Weapon.values();
      int pitch = 19;
      for (int i = 0; i < weapons.length; i++) {
         Mastery.Weapon weapon = weapons[i];
         int ry = cy + i * pitch;
         int level = Mastery.level(data, weapon);
         boolean maxed = level >= Mastery.MAX_LEVEL;
         Ui.text(g, this.font, Component.translatable(weapon.key()), x + PAD, ry, level > 0 ? Ui.TEXT : Ui.DIM);
         Ui.textRight(g, this.font, Component.translatable("hud.solo_leveling.level", level), right, ry, maxed ? Ui.GOLD : level > 0 ? Ui.CYAN : Ui.DIM);
         if (level > 0) {
            Component bonus = weapon == Mastery.Weapon.DUAL
               ? Component.translatable("gui.solo_leveling.mastery.speed", trim(level * Mastery.DUAL_SPEED_PER_LEVEL * 100.0))
               : Component.translatable("gui.solo_leveling.mastery.damage", trim(level * Mastery.DAMAGE_PER_LEVEL * 100.0));
            Ui.textRight(g, this.font, bonus, right - 44, ry, Ui.DIM);
         }
         Ui.bar(g, x + PAD, ry + 11, W - 2 * PAD, 5, Mastery.progress(data, weapon), maxed ? Ui.GOLD : 0xFF7FE8FF, maxed ? 0xFFB08820 : 0xFF1890C0);
      }
      int fy = cy + weapons.length * pitch;
      Ui.divider(g, x + PAD, right, fy + 1);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.mastery.hint"), x + PAD, fy + 8, Ui.FAINT);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.mastery.hint2"), x + PAD, fy + 19, Ui.FAINT);
   }

   /** 6.0 -> "6", 7.5 -> "7.5". */
   static String trim(double value) {
      double rounded = Math.round(value * 10.0) / 10.0;
      return rounded == Math.rint(rounded) ? Long.toString((long)rounded) : String.format(Locale.ROOT, "%.1f", rounded);
   }

   // ---------------------------------------------------------------- guide

   /** One line of the guide: a name in its colour and what it is. */
   private int guideLine(GuiGraphics g, int x, int y, Component name, int color, Component text) {
      Ui.text(g, this.font, name, x + PAD, y, color);
      Ui.text(g, this.font, text, x + PAD + 72, y, Ui.DIM);
      return y + 10;
   }

   private int guideHeading(GuiGraphics g, int x, int y, String key) {
      Ui.text(g, this.font, Component.translatable(key), x + PAD, y + 2, Ui.CYAN);
      Ui.divider(g, x + PAD + this.font.width(Component.translatable(key)) + 6, x + W - PAD, y + 6);
      return y + 14;
   }

   private void guidePage(GuiGraphics g, int x, int y) {
      int cy = y + TOP - 4;
      cy = this.guideHeading(g, x, cy, "gui.solo_leveling.guide.moves");
      String[] moves = {"dodge", "slide", "air_step", "plunge", "parry", "launcher"};
      for (String move : moves) {
         Component key = move.equals("dodge") ? SoloLevelingClient.DODGE.getTranslatedKeyMessage()
            : move.equals("parry") ? SoloLevelingClient.PARRY.getTranslatedKeyMessage() : Component.empty();
         cy = this.guideLine(g, x, cy, Component.translatable("gui.solo_leveling.guide." + move), Ui.TEXT,
            Component.translatable("gui.solo_leveling.guide." + move + ".desc", key));
      }
      cy = this.guideHeading(g, x, cy, "gui.solo_leveling.guide.affixes");
      for (com.sololeveling.Affixes.Affix affix : com.sololeveling.Affixes.Affix.values()) {
         cy = this.guideLine(g, x, cy, Component.translatable(affix.key()), affix.color, Component.translatable(affix.key() + ".desc"));
      }
      cy = this.guideHeading(g, x, cy, "gui.solo_leveling.guide.world");
      for (String topic : new String[]{"hunts", "gates", "meals", "jobs"}) {
         cy = this.guideLine(g, x, cy, Component.translatable("gui.solo_leveling.guide." + topic), Ui.TEXT,
            Component.translatable("gui.solo_leveling.guide." + topic + ".desc"));
      }
   }

   // ---------------------------------------------------------------- work

   /** What a trade's level gives, as the number that goes into its perk line. */
   private static String perk(Work.Trade trade, int level) {
      return switch (trade) {
         case MINING, LOGGING -> trim(level * Work.BREAK_SPEED_PER_LEVEL * 100.0);
         case FARMING -> trim(level * Work.SECOND_HARVEST_PER_LEVEL * 100.0);
         case FISHING -> trim(level * Work.LUCK_PER_LEVEL);
         case COOKING -> trim(level * Work.MEAL_HEAL_PER_LEVEL / 2.0);
         case SMITHING -> Integer.toString(level / Work.ANVIL_LEVELS_PER_REFUND);
         case TAMING -> trim(level * Work.PET_GUARD_PER_LEVEL * 100.0);
      };
   }

   private static long share(long used, long allowance) {
      return Math.min(100L, Math.round(100.0 * used / Math.max(1L, allowance)));
   }

   private void workPage(GuiGraphics g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      Work.Trade[] trades = Work.Trade.values();
      // seven trades: 22 a row keeps the two lines below inside the window
      int pitch = 22;
      for (int i = 0; i < trades.length; i++) {
         Work.Trade trade = trades[i];
         int ry = cy + i * pitch;
         int level = Work.level(data, trade);
         boolean maxed = level >= Work.MAX_LEVEL;
         Ui.text(g, this.font, Component.translatable(trade.key()), x + PAD, ry, level > 0 ? Ui.TEXT : Ui.DIM);
         Ui.textRight(g, this.font, Component.translatable("hud.solo_leveling.level", level), right, ry, maxed ? Ui.GOLD : level > 0 ? Ui.CYAN : Ui.DIM);
         Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.work." + trade.id(), perk(trade, level)), right - 44, ry, level > 0 ? Ui.DIM : Ui.FAINT);
         int floor = Work.pointsFor(level);
         float fraction = maxed ? 1.0F : (float)(Work.points(data, trade) - floor) / (Work.pointsFor(level + 1) - floor);
         Ui.bar(g, x + PAD, ry + 11, W - 2 * PAD, 5, fraction, maxed ? Ui.GOLD : 0xFF7FE8FF, maxed ? 0xFFB08820 : 0xFF1890C0);
      }
      int fy = cy + trades.length * pitch;
      Ui.divider(g, x + PAD, right, fy + 1);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.work.hint"), x + PAD, fy + 8, Ui.FAINT);
      long allowance = Work.sideAllowance(data.level);
      Component today = Component.translatable("gui.solo_leveling.work.today", share(Work.farmUsed(data, this.minecraft.level.getGameTime()), Work.farmAllowance(data.level)), share(Work.sideUsed(data, this.minecraft.level.getGameTime()), allowance), share(Work.smeltUsed(data, this.minecraft.level.getGameTime()), allowance));
      Ui.text(g, this.font, today, x + PAD, fy + 19, Ui.DIM);
   }

   // ---------------------------------------------------------------- skills

   private void action(int op, int a, int b) {
      PacketDistributor.sendToServer(new Net.Action(op, a, b));
      this.click(1.4F);
   }

   /** A small framed button with a short label; bright while {@code lit}. */
   void chip(GuiGraphics g, int x, int y, int w, Component label, boolean lit, boolean enabled, int color, Runnable action) {
      boolean hovered = enabled && this.over(x, y, x + w, y + 11);
      g.fill(x, y, x + w, y + 11, lit ? Ui.alpha(color, 0x70) : hovered ? Ui.alpha(color, 0x40) : 0x30102030);
      g.renderOutline(x, y, w, 11, !enabled ? 0xFF2A4258 : lit || hovered ? color : Ui.alpha(color, 0x90));
      Ui.textCentered(g, this.font, label, x + w / 2 + 1, y + 2, !enabled ? 0xFF3A566E : lit || hovered ? Ui.TEXT : Ui.DIM);
      if (enabled) {
         this.hit(x, y, x + w, y + 11, shift -> action.run());
      }
   }

   /** What one line of the skills list is. */
   enum RowKind {
      /** A group: JOB SKILLS, GENERAL, BOSS SKILLS. */
      HEADING,
      /** A small line under a heading. */
      NOTE,
      /** A job's name inside the job group. */
      JOB,
      SKILL,
      /** Mistward: a passive skill with no slot (the Hollow Crown fog wall). */
      MISTWARD, SHELL,
      /** Resolve, Fury and Flow: always on for the Guardian, the Berserker and the Blade Dancer. */
      GAUGE;

      /** A passive skill's line, with a mark in place of the slot chips. */
      boolean passive() {
         return this == MISTWARD || this == SHELL || this == GAUGE;
      }
   }

   /** The passive's picture. */
   static String[] gaugeIcon(Jobs.Job job) {
      return switch (job) {
         case GUARDIAN -> Icons.RESOLVE;
         case BERSERKER -> Icons.FURY;
         default -> Icons.FLOW;
      };
   }

   /** One line of the skills list. {@code job} is set on JOB lines. */
   record SkillRow(RowKind kind, Skills.Skill skill, Jobs.Job job, Component text, int color, int height) {
      static SkillRow skill(Skills.Skill skill) {
         return new SkillRow(RowKind.SKILL, skill, null, null, 0, SKILL_ROW);
      }
   }

   private static final int SKILL_ROW = 21;
   private static final int SKILL_HEADING = 14;
   private static final int SKILL_NOTE = 13;
   /** The list shows six skill rows at a time and scrolls. */
   static final int SKILL_VIEW = 6 * SKILL_ROW;
   int skillScroll;
   private int skillMax;
   /** The scrollbar's grab area {x0, y0, x1, y1, thumb height}, or null when the list fits. */
   private int[] skillTrack;
   /** While the thumb is dragged: how far below the thumb's top it was taken; otherwise -1. */
   private int skillDrag = -1;

   private static final int MISTWARD_COLOR = 0xFF9FE8FF;
   /** The small slot chips on a skill row: two rows of four, one per set. */
   private static final int SLOT_CHIP = 11;
   private static final int SLOT_CHIP_H = 9;

   /** A skill's square: dark glass, its colour behind, a frame, and the icon (or a lock). */
   private void skillIcon(GuiGraphics g, int x, int y, String[] icon, int color, boolean open) {
      g.fillGradient(x, y, x + 20, y + 20, 0xC00A1C36, 0xC0030A16);
      g.fill(x + 1, y + 1, x + 19, y + 19, Ui.alpha(color, open ? 0x30 : 0x10));
      g.renderOutline(x, y, 20, 20, open ? color : 0xFF2A4258);
      Icons.draw(g, icon, x + 4, y + 4, open ? color : 0xFF3A566E);
   }

   /** One slot chip: 11 by 9, a number, lit where the skill sits. */
   private void slotChip(GuiGraphics g, int x, int y, String label, boolean lit, boolean enabled, int color, Runnable action) {
      boolean hovered = enabled && this.over(x, y, x + SLOT_CHIP, y + SLOT_CHIP_H);
      g.fill(x, y, x + SLOT_CHIP, y + SLOT_CHIP_H, lit ? Ui.alpha(color, 0x70) : hovered ? Ui.alpha(color, 0x40) : 0x30102030);
      g.renderOutline(x, y, SLOT_CHIP, SLOT_CHIP_H, lit || hovered ? color : Ui.alpha(color, 0x70));
      g.drawString(this.font, label, x + (SLOT_CHIP - this.font.width(label)) / 2 + 1, y + 1, lit || hovered ? Ui.TEXT : Ui.DIM, false);
      if (enabled) {
         this.hit(x, y, x + SLOT_CHIP, y + SLOT_CHIP_H, shift -> action.run());
      }
   }

   /**
    * The list in order (the owner's choice of 2026-12-18): job skills, every job's, the hunter's own first; general
    * skills by level with Mistward among them at its level; then the boss skills.
    */
   static List<SkillRow> skillRows(PlayerData data) {
      List<SkillRow> rows = new ArrayList<>();
      Jobs.Job own = Jobs.of(data);
      rows.add(new SkillRow(RowKind.HEADING, null, null, Component.translatable("gui.solo_leveling.skills.job"), Ui.CYAN, SKILL_HEADING));
      if (own == Jobs.Job.NONE) {
         rows.add(new SkillRow(RowKind.NOTE, null, null, Component.translatable("gui.solo_leveling.skills.job.none", Jobs.JOB_LEVEL), Ui.FAINT, SKILL_NOTE));
      }
      List<Jobs.Job> jobs = new ArrayList<>();
      if (own != Jobs.Job.NONE) {
         jobs.add(own);
      }
      for (Jobs.Job job : Jobs.Job.values()) {
         if (job != Jobs.Job.NONE && job != own) {
            jobs.add(job);
         }
      }
      for (Jobs.Job job : jobs) {
         rows.add(new SkillRow(RowKind.JOB, null, job, Component.translatable(job.key()).copy(), job.color, SKILL_NOTE));
         for (Skills.Skill skill : Skills.Skill.values()) {
            if (skill.source == Skills.Source.JOB && skill.job == job && com.sololeveling.Support.pathOf(skill) < 0) {
               rows.add(SkillRow.skill(skill));
            }
         }
         if (job == Jobs.Job.MAGE) {
            rows.add(new SkillRow(RowKind.SHELL, null, job, null, 0, SKILL_ROW));
            int walked = com.sololeveling.Support.is(data) ? 1 : 0;
            for (int path : new int[] {walked, 1 - walked}) {
               rows.add(new SkillRow(RowKind.NOTE, null, null, Component.translatable(com.sololeveling.Support.pathKey(path)), job == own && path == walked ? Ui.TEXT : Ui.FAINT, SKILL_NOTE));
               for (Skills.Skill skill : Skills.Skill.values()) {
                  if (com.sololeveling.Support.pathOf(skill) == path) {
                     rows.add(SkillRow.skill(skill));
                  }
               }
            }
         }
         if (com.sololeveling.ClassKit.gauged(job)) {
            rows.add(new SkillRow(RowKind.GAUGE, null, job, null, 0, SKILL_ROW));
         }
      }
      rows.add(new SkillRow(RowKind.HEADING, null, null, Component.translatable("gui.solo_leveling.skills.general"), Ui.CYAN, SKILL_HEADING));
      boolean mistward = false;
      for (Skills.Skill skill : Skills.Skill.values()) {
         if (skill.source != Skills.Source.GENERAL) {
            continue;
         }
         if (!mistward && skill.unlockLevel > com.sololeveling.Mistward.LEVEL) {
            rows.add(new SkillRow(RowKind.MISTWARD, null, null, null, 0, SKILL_ROW));
            mistward = true;
         }
         rows.add(SkillRow.skill(skill));
      }
      if (!mistward) {
         rows.add(new SkillRow(RowKind.MISTWARD, null, null, null, 0, SKILL_ROW));
      }
      rows.add(new SkillRow(RowKind.HEADING, null, null, Component.translatable("gui.solo_leveling.skills.boss"), Ui.GOLD, SKILL_HEADING));
      for (Skills.Skill skill : Skills.Skill.values()) {
         if (skill.source == Skills.Source.BOSS) {
            rows.add(SkillRow.skill(skill));
         }
      }
      return rows;
   }

   /** What a locked skill's second line says: how to unlock it. */
   private static Component lockedLine(PlayerData data, Skills.Skill skill) {
      return switch (skill.source) {
         case GENERAL -> Component.translatable("gui.solo_leveling.skill.locked", skill.unlockLevel);
         case JOB -> Jobs.of(data) == skill.job && com.sololeveling.Support.pathOf(skill) >= 0 && com.sololeveling.Support.pathOf(skill) != (com.sololeveling.Support.is(data) ? 1 : 0)
            ? Component.translatable("gui.solo_leveling.skill.locked.path", Component.translatable(com.sololeveling.Support.pathKey(com.sololeveling.Support.pathOf(skill)))) : Jobs.of(data) == skill.job ? Component.translatable("gui.solo_leveling.skill.locked", skill.unlockLevel) : Jobs.of(data) == Jobs.Job.NONE
            ? Component.translatable("gui.solo_leveling.skill.locked.job.trial", Component.translatable(skill.job.key()), Jobs.JOB_LEVEL)
            : Component.translatable("gui.solo_leveling.skill.locked.job.other", Component.translatable(skill.job.key()));
         case BOSS -> Component.translatable(com.sololeveling.MoreSkills.scrollPool(true, false).contains(skill) ? "gui.solo_leveling.skill.sealed.raid"
            : "gui.solo_leveling.skill.sealed.spire");
      };
   }

   private void skillsPage(GuiGraphics g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      Component hover = null;
      int hoverColor = Ui.FAINT;
      List<SkillRow> rows = skillRows(data);
      int content = 0;
      for (SkillRow row : rows) {
         content += row.height();
      }
      int listTop = cy - 2;
      int listBottom = listTop + SKILL_VIEW;
      this.skillMax = Math.max(0, content - SKILL_VIEW);
      this.skillScroll = Math.clamp(this.skillScroll, 0, this.skillMax);
      int edge = this.skillMax > 0 ? right - 7 : right;
      boolean mouseInList = this.mouseY >= listTop && this.mouseY < listBottom;
      g.enableScissor(x + PAD - 3, listTop, right + 3, listBottom);
      int rowY = listTop - this.skillScroll;
      int index = -1;
      for (SkillRow row : rows) {
         int top = rowY;
         rowY += row.height();
         if (row.kind() == RowKind.SKILL || row.kind().passive()) {
            index++;
         }
         if (rowY < listTop || top > listBottom) {
            continue;
         }
         switch (row.kind()) {
            case HEADING -> {
               int tx = x + PAD;
               if (row.color() == Ui.GOLD) {
                  Icons.draw(g, Icons.SCROLL, tx, top + 1, Ui.GOLD);
                  tx += 16;
               }
               Ui.text(g, this.font, row.text(), tx, top + 3, row.color());
               Ui.divider(g, tx + this.font.width(row.text()) + 6, edge, top + 7);
               continue;
            }
            case NOTE -> {
               Ui.text(g, this.font, row.text(), x + PAD + 4, top + 1, row.color());
               continue;
            }
            case JOB -> {
               // a small diamond in the job's colour, its name, and "your job" against the hunter's own
               boolean mine = Jobs.of(data) == row.job();
               int jx = x + PAD + 4;
               int my = top + 4;
               g.fill(jx + 2, my, jx + 3, my + 5, row.color());
               g.fill(jx + 1, my + 1, jx + 4, my + 4, row.color());
               g.fill(jx, my + 2, jx + 5, my + 3, row.color());
               Component name = Component.literal(row.text().getString().toUpperCase(Locale.ROOT));
               Ui.text(g, this.font, name, jx + 9, top + 2, mine ? row.color() : Ui.alpha(row.color(), 0x90));
               if (mine) {
                  Ui.text(g, this.font, Component.translatable("gui.solo_leveling.skills.job.yours"), jx + 9 + this.font.width(name) + 6, top + 2, Ui.DIM);
               }
               continue;
            }
            case MISTWARD, SHELL, GAUGE -> {
               int sy = top + 1;
               // the ones that are always on: Mistward, the Mage's Mana Shell, and the gauges of the three who fight up close
               boolean shell = row.kind() == RowKind.SHELL;
               boolean gauge = row.kind() == RowKind.GAUGE;
               boolean earned = gauge ? Jobs.of(data) == row.job() : shell ? com.sololeveling.Mage.shell(data) : com.sololeveling.Mistward.earned(data);
               int tint = gauge ? row.job().color : shell ? 0xFF000000 | com.sololeveling.Mage.SHELL_COLOR : MISTWARD_COLOR;
               String own = gauge ? com.sololeveling.ClassKit.key(row.job()) : shell ? "skill.solo_leveling.mana_shell" : "skill.solo_leveling.mistward";
               String[] picture = gauge ? gaugeIcon(row.job()) : shell ? Icons.MANA_SHELL : Icons.MISTWARD;
               boolean rowHover = this.forcedHover == index || mouseInList && this.over(x + PAD - 3, sy - 1, edge + 3, sy + SKILL_ROW - 3);
               if (rowHover) {
                  g.fill(x + PAD - 3, sy - 2, edge + 3, sy + SKILL_ROW - 3, 0x204FD8FF);
                  hover = Component.translatable(own + ".desc");
                  hoverColor = tint;
               }
               this.skillIcon(g, x + PAD, sy, earned ? picture : Icons.LOCK, tint, earned);
               int tx = x + PAD + 26;
               Ui.text(g, this.font, Component.translatable(own), tx, sy + 1, earned ? Ui.TEXT : Ui.DIM);
               Ui.text(g, this.font, earned ? Component.translatable("gui." + own.replace("skill.solo_leveling", "solo_leveling.skill"))
                  : row.job() != null && Jobs.of(data) != row.job() ? Component.translatable("gui.solo_leveling.skill.locked.job.other", Component.translatable(row.job().key()))
                  : Component.translatable("gui.solo_leveling.skill.locked", shell ? com.sololeveling.MageNumbers.SHELL_LEVEL : com.sololeveling.Mistward.LEVEL), tx, sy + 11, earned ? Ui.DIM : Ui.FAINT);
               // in place of slot chips: it is always on
               Component passive = Component.translatable("gui.solo_leveling.skill.passive");
               int pw = this.font.width(passive) + 12;
               int px = edge - pw;
               g.fill(px, sy + 5, px + pw, sy + 16, Ui.alpha(tint, earned ? 0x30 : 0x10));
               g.renderOutline(px, sy + 5, pw, 11, earned ? Ui.alpha(tint, 0xC0) : 0xFF2A4258);
               Ui.textCentered(g, this.font, passive, px + pw / 2 + 1, sy + 7, earned ? tint : 0xFF3A566E);
               continue;
            }
            case SKILL -> {
            }
         }
         Skills.Skill skill = row.skill();
         int sy = top + 1;
         int level = Skills.level(data, skill);
         boolean rowHover = this.forcedHover == index || mouseInList && this.over(x + PAD - 3, sy - 1, edge + 3, sy + SKILL_ROW - 3);
         if (rowHover) {
            g.fill(x + PAD - 3, sy - 2, edge + 3, sy + SKILL_ROW - 3, 0x204FD8FF);
            hover = Component.translatable(skill.key() + ".desc");
            hoverColor = skill.color;
         }
         this.skillIcon(g, x + PAD, sy, level > 0 ? Icons.of(skill) : Icons.LOCK, skill.color, level > 0);
         int tx = x + PAD + 26;
         Component name = Component.translatable(skill.key());
         Ui.text(g, this.font, name, tx, sy + 1, level > 0 ? Ui.TEXT : Ui.DIM);
         if (level == 0) {
            Ui.text(g, this.font, lockedLine(data, skill), tx, sy + 11, Ui.FAINT);
            continue;
         }
         boolean maxed = level >= Skills.MAX_LEVEL;
         Ui.text(g, this.font, Component.translatable("hud.solo_leveling.level", level), tx + this.font.width(name) + 6, sy + 1, maxed ? Ui.GOLD : Ui.CYAN);
         Component second;
         if (maxed) {
            second = Component.translatable(paidIn("cost", skill), Skills.manaCost(data, skill), trim(skill.cooldown / 20.0));
         } else if (level >= Skills.USE_CAP) {
            second = Component.translatable("gui.solo_leveling.skill.needs_rune");
         } else {
            second = Component.translatable(paidIn("uses", skill), Skills.manaCost(data, skill), trim(skill.cooldown / 20.0), Skills.uses(data, skill),
               Skills.usesFor(level));
         }
         Ui.text(g, this.font, second, tx, sy + 11, Ui.DIM);
         // rune upgrade
         if (!maxed && level >= Skills.USE_CAP) {
            boolean can = Skills.runes(data) > 0;
            int bx = tx + this.font.width(second) + 5;
            g.fill(bx, sy + 10, bx + 11, sy + 21, can ? 0x50FFD866 : 0x30102030);
            g.renderOutline(bx, sy + 10, 11, 11, can ? Ui.GOLD : 0xFF2A4258);
            g.fill(bx + 3, sy + 15, bx + 8, sy + 16, can ? Ui.GOLD : 0xFF3A566E);
            g.fill(bx + 5, sy + 13, bx + 6, sy + 18, can ? Ui.GOLD : 0xFF3A566E);
            if (can && sy + 9 >= listTop && sy + 22 <= listBottom) {
               this.hit(bx - 1, sy + 9, bx + 12, sy + 22, shift -> this.action(Actions.UPGRADE, skill.ordinal(), 0));
            }
         }
         // slot chips, set I over set II: the lit one is where the skill sits; only chips wholly in view can be pressed
         int sx = edge - Skills.BAR * (SLOT_CHIP + 1) + 1;
         int live = Skills.activeSet(data);
         for (int set = 0; set < Skills.SETS; set++) {
            int cy0 = sy + set * (SLOT_CHIP_H + 1);
            boolean pressable = cy0 >= listTop && cy0 + SLOT_CHIP_H <= listBottom;
            String numeral = set == 0 ? "I" : "II";
            Ui.textRight(g, this.font, Component.literal(numeral), sx - 4, cy0 + 1, set == live ? Ui.CYAN : Ui.FAINT);
            for (int s = 0; s < Skills.BAR; s++) {
               int slot = set * Skills.BAR + s;
               boolean here = Skills.slot(data, slot) == skill;
               this.slotChip(g, sx + s * (SLOT_CHIP + 1), cy0, Integer.toString(s + 1), here, pressable, skill.color,
                  () -> this.action(Actions.ASSIGN, slot, here ? -1 : skill.ordinal()));
            }
         }
      }
      // rows running past the edges fade into the panel, so the cut is soft
      if (this.skillScroll > 0) {
         g.fillGradient(x + PAD - 3, listTop, edge + 3, listTop + 8, 0xF007142A, 0x0007142A);
      }
      if (this.skillScroll < this.skillMax) {
         g.fillGradient(x + PAD - 3, listBottom - 10, edge + 3, listBottom, 0x0007142A, 0xF007142A);
      }
      g.disableScissor();
      if (this.skillMax > 0) {
         // a slim bar: a faint track, the thumb in cyan, a touch wider and brighter under the mouse or while dragged
         int thumb = Math.max(12, SKILL_VIEW * SKILL_VIEW / content);
         int ty = listTop + (SKILL_VIEW - thumb) * this.skillScroll / this.skillMax;
         boolean grab = this.skillDrag >= 0 || this.over(right - 5, listTop, right + 3, listBottom);
         g.fill(right - 1, listTop, right, listBottom, 0x28FFFFFF);
         g.fill(right - (grab ? 3 : 2), ty, right, ty + thumb, grab ? Ui.BRIGHT : Ui.CYAN);
         this.skillTrack = new int[] {right - 5, listTop, right + 3, listBottom, thumb};
      } else {
         this.skillTrack = null;
      }
      int py = listBottom + 2;
      Ui.divider(g, x + PAD, right, py);

      // passives, two to a row
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.passives"), x + PAD, py + 6, Ui.CYAN);
      Component runes = Component.translatable("gui.solo_leveling.runes", Skills.runes(data));
      Ui.textRight(g, this.font, runes, right, py + 6, Skills.runes(data) > 0 ? Ui.GOLD : Ui.DIM);
      Icons.draw(g, Icons.RUNE, right - this.font.width(runes) - 15, py + 4, Skills.runes(data) > 0 ? Ui.GOLD : Ui.FAINT);
      Passives.Passive[] passives = Passives.Passive.values();
      int cell = (W - 2 * PAD - 8) / 2;
      for (int i = 0; i < passives.length; i++) {
         Passives.Passive passive = passives[i];
         int px = x + PAD + (i % 2) * (cell + 8);
         int ry = py + 19 + (i / 2) * 20;
         int level = Passives.level(data, passive);
         if (this.over(px - 2, ry - 2, px + cell + 2, ry + 17)) {
            hover = Component.translatable(passive.key() + ".desc");
            hoverColor = Ui.TEXT;
         }
         Ui.text(g, this.font, Component.translatable(passive.key()), px, ry, level > 0 ? Ui.TEXT : Ui.DIM);
         Ui.textRight(g, this.font, Component.literal(level + " / " + Passives.MAX_LEVEL), px + cell, ry, level >= Passives.MAX_LEVEL ? Ui.GOLD : level > 0 ? Ui.CYAN : Ui.FAINT);
         int floor = level == 0 ? 0 : passive.thresholds[level - 1];
         float fraction = level >= Passives.MAX_LEVEL ? 1.0F : (float)(Passives.progress(data, passive) - floor) / (passive.thresholds[level] - floor);
         Ui.bar(g, px, ry + 10, cell, 4, fraction, 0xFF7FE8FF, 0xFF1890C0);
      }
      int fy = py + 19 + 40;
      Ui.divider(g, x + PAD, right, fy);
      Ui.text(g, this.font, hover != null ? hover : Component.translatable("gui.solo_leveling.skill.hint", SoloLevelingClient.SKILL_SET.getTranslatedKeyMessage()), x + PAD, fy + 6, hoverColor);
   }

   // ---------------------------------------------------------------- quests

   /** A wide framed button. */
   private void button(GuiGraphics g, int x, int y, int w, Component label, boolean enabled, int color, Runnable action) {
      boolean hovered = enabled && this.over(x, y, x + w, y + 17);
      g.fillGradient(x, y, x + w, y + 17, enabled ? Ui.alpha(color, hovered ? 0x80 : 0x40) : 0x30102030, enabled ? Ui.alpha(color, hovered ? 0x50 : 0x18) : 0x30102030);
      g.renderOutline(x, y, w, 17, enabled ? (hovered ? Ui.BRIGHT : color) : 0xFF2A4258);
      Ui.textCentered(g, this.font, label, x + w / 2, y + 5, enabled ? Ui.TEXT : 0xFF4E6C86);
      if (enabled) {
         this.hit(x, y, x + w, y + 17, shift -> action.run());
      }
   }

   /** A small square that is ticked when {@code done}. */
   private static void tick(GuiGraphics g, int x, int y, boolean done) {
      g.fill(x, y, x + 9, y + 9, done ? 0x504FD8FF : 0x30102030);
      g.renderOutline(x, y, 9, 9, done ? Ui.CYAN : 0xFF2A4258);
      if (done) {
         g.fill(x + 2, y + 4, x + 3, y + 6, Ui.BRIGHT);
         g.fill(x + 3, y + 5, x + 4, y + 7, Ui.BRIGHT);
         g.fill(x + 4, y + 4, x + 5, y + 6, Ui.BRIGHT);
         g.fill(x + 5, y + 3, x + 6, y + 5, Ui.BRIGHT);
         g.fill(x + 6, y + 2, x + 7, y + 4, Ui.BRIGHT);
      }
   }

   private void questsPage(GuiGraphics g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = this.guideBlock(g, data, x, y + TOP);
      java.time.LocalDateTime now = java.time.LocalDateTime.now();
      long minutes = java.time.Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay()).toMinutes();
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.daily"), x + PAD, cy, Ui.CYAN);
      Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.quest.resets", minutes / 60, minutes % 60), right, cy, Ui.DIM);
      Quests.Task[] tasks = Quests.Task.values();
      for (int i = 0; i < tasks.length; i++) {
         Quests.Task task = tasks[i];
         int ry = cy + 14 + i * 21;
         boolean done = Quests.done(data, task);
         tick(g, x + PAD, ry, done);
         Ui.text(g, this.font, Component.translatable(task.key(), Quests.goal(data, task)), x + PAD + 14, ry + 1, done ? Ui.DIM : Ui.TEXT);
         Ui.textRight(g, this.font, Component.literal(Quests.progress(data, task) + " / " + Quests.goal(data, task)), right, ry + 1, done ? Ui.CYAN : Ui.TEXT);
         Ui.bar(g, x + PAD + 14, ry + 12, W - 2 * PAD - 14, 4, (float)Quests.progress(data, task) / Quests.goal(data, task), 0xFF7FE8FF, 0xFF1890C0);
      }
      int ry = cy + 14 + tasks.length * 21;
      Ui.divider(g, x + PAD, right, ry);
      Component reward = Component.translatable("gui.solo_leveling.quest.reward");
      Ui.text(g, this.font, reward, x + PAD, ry + 6, Ui.CYAN);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.reward.all", Quests.rewardPoints(data.level), Quests.rewardXp(data)), x + PAD + this.font.width(reward) + 8, ry + 6,
         Ui.TEXT);
      boolean claimed = Quests.claimed(data);
      boolean ready = Quests.allDone(data) && !claimed;
      this.button(g, x + PAD, ry + 19, W - 2 * PAD,
         Component.translatable(claimed ? "gui.solo_leveling.quest.claimed" : ready ? "gui.solo_leveling.quest.claim" : "gui.solo_leveling.quest.unfinished"), ready, Ui.CYAN,
         () -> this.action(Actions.QUEST_CLAIM, 0, 0));
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.streak", Quests.streak(data)), x + PAD, ry + 42, Quests.streak(data) > 0 ? Ui.GOLD : Ui.FAINT);
      Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.quest.hint"), right, ry + 42, Ui.FAINT);
   }

   /**
    * The guide line's open step at the top of the quest page: its name, what to do, how far along, and what it pays.
    * Returns where the daily quest starts.
    */
   private int guideBlock(GuiGraphics g, PlayerData data, int x, int cy) {
      int right = x + W - PAD;
      int total = com.sololeveling.Guide.Step.values().length;
      com.sololeveling.Guide.Step step = com.sololeveling.Guide.step(data);
      boolean given = data.num("guide.given") == 1;
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.guide"), x + PAD, cy, Ui.GOLD);
      int doneCount = step == null ? total : step.ordinal();
      // one pip per step: done ones filled, the open one outlined bright
      for (int i = 0; i < total; i++) {
         int px = right - (total - i) * 9 + 2;
         boolean done = given && i < doneCount;
         boolean open = given && step != null && i == step.ordinal();
         g.fill(px, cy + 1, px + 6, cy + 7, done ? Ui.GOLD : 0x60102030);
         g.renderOutline(px, cy + 1, 6, 6, done ? Ui.GOLD : open ? Ui.BRIGHT : 0xFF3A566E);
      }
      int bx = x + PAD;
      int by = cy + 12;
      int bw = W - 2 * PAD;
      int bh = 44;
      g.fillGradient(bx, by, bx + bw, by + bh, Ui.alpha(Ui.GOLD, 0x24), Ui.alpha(Ui.GOLD, 0x08));
      g.renderOutline(bx, by, bw, bh, Ui.alpha(Ui.GOLD, 0x90));
      g.fill(bx, by, bx + 2, by + bh, Ui.GOLD);
      if (!given || step == null) {
         Ui.text(g, this.font, Component.translatable(given ? "gui.solo_leveling.guide.done" : "gui.solo_leveling.guide.waiting"), bx + 9, by + 8, Ui.BRIGHT);
         Ui.text(g, this.font, Component.translatable(given ? "gui.solo_leveling.guide.done.detail" : "gui.solo_leveling.guide.waiting.detail"), bx + 9, by + 21, Ui.DIM);
         return by + bh + 9;
      }
      net.minecraft.client.player.LocalPlayer player = this.minecraft.player;
      boolean overworld = player.level().dimension() == net.minecraft.world.level.Level.OVERWORLD;
      double distance = com.sololeveling.Rings.distance(player.level(), player.getX(), player.getZ());
      Ui.text(g, this.font, Component.translatable(step.key()), bx + 9, by + 6, Ui.BRIGHT);
      Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.guide.step", step.ordinal() + 1, total), right - 6, by + 6, Ui.DIM);
      Component detail = switch (step) {
         case INWARD -> overworld ? Component.translatable("gui.solo_leveling.guide.inward", com.sololeveling.Rings.zoneLevel(distance))
            : Component.translatable("gui.solo_leveling.guide.overworld");
         case RAID -> Component.translatable("gui.solo_leveling.guide.raid", data.num("raid.cleared"));
         case LEVEL -> Component.translatable("gui.solo_leveling.guide.level", data.level, com.sololeveling.Mistward.LEVEL);
         case FOG -> overworld ? Component.translatable("gui.solo_leveling.guide.fog", (int)Math.max(0.0, distance - com.sololeveling.Guide.PAST_FOG))
            : Component.translatable("gui.solo_leveling.guide.overworld");
         case CAMP -> Component.translatable("gui.solo_leveling.guide.camp");
         case SPIRE -> Component.translatable("gui.solo_leveling.guide.spire");
      };
      Ui.text(g, this.font, detail, bx + 9, by + 18, Ui.TEXT);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.guide.reward", com.sololeveling.Guide.rewardXp(data.level)), bx + 9, by + 30, Ui.FAINT);
      float progress = com.sololeveling.Guide.progress(data, step, overworld ? distance : Double.MAX_VALUE);
      int barW = 96;
      Ui.bar(g, right - 6 - barW, by + 31, barW, 5, progress, 0xFFFFE08A, 0xFFB8860B);
      return by + bh + 9;
   }

   // ---------------------------------------------------------------- job

   /** The job picked on the page before the trial begins. */
   Jobs.Job jobPick = Jobs.Job.NONE;

   private void jobPage(GuiGraphics g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      Jobs.Job job = Jobs.of(data);
      Jobs.Job trial = Jobs.trial(data);
      // with a Job Change Rune absorbed: the new job's trial, or the choice again, while the old job stays
      boolean changing = Jobs.changing(data);
      if (job != Jobs.Job.NONE && !changing || trial != Jobs.Job.NONE) {
         boolean won = trial == Jobs.Job.NONE;
         Jobs.Job shown = won ? job : trial;
         Ui.textCentered(g, this.font, Component.translatable(won ? "gui.solo_leveling.job.yours" : "gui.solo_leveling.job.trial"), x + W / 2, cy + 6, Ui.DIM);
         Ui.textScaled(g, this.font, Component.translatable(shown.key()), x + W / 2.0F, cy + 22, 2.0F, shown.color);
         Ui.textCentered(g, this.font, Component.translatable("title.solo_leveling." + shown.id()), x + W / 2, cy + 44, Ui.DIM);
         Ui.divider(g, x + PAD + 30, right - 30, cy + 58);
         Ui.textCentered(g, this.font, Component.translatable(shown.key() + ".desc"), x + W / 2, cy + 68, Ui.TEXT);
         if (!won) {
            int ty = cy + 96;
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.job.kills"), x + PAD, ty, Ui.TEXT);
            Ui.textRight(g, this.font, Component.literal(Jobs.trialKills(data) + " / " + Jobs.TRIAL_KILLS), right, ty, Ui.TEXT);
            Ui.bar(g, x + PAD, ty + 12, W - 2 * PAD, 5, (float)Jobs.trialKills(data) / Jobs.TRIAL_KILLS, shown.color, Ui.alpha(shown.color, 0xA0));
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.job.elites"), x + PAD, ty + 28, Ui.TEXT);
            Ui.textRight(g, this.font, Component.literal(Jobs.trialElites(data) + " / " + Jobs.TRIAL_ELITES), right, ty + 28, Ui.TEXT);
            Ui.bar(g, x + PAD, ty + 40, W - 2 * PAD, 5, (float)Jobs.trialElites(data) / Jobs.TRIAL_ELITES, shown.color, Ui.alpha(shown.color, 0xA0));
            Ui.textCentered(g, this.font, Component.translatable(changing ? "gui.solo_leveling.job.change.hint" : "gui.solo_leveling.job.trial.hint"), x + W / 2, ty + 62, Ui.FAINT);
         } else {
            boolean mage = job == Jobs.Job.MAGE;
            if (mage) {
               this.paths(g, data, x, cy + 82);
            }
            Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.job.permanent"), x + W / 2, mage ? cy + 82 + PATH_H + 18 : cy + 96, Ui.FAINT);
         }
         return;
      }
      boolean level = data.level >= Jobs.JOB_LEVEL;
      Jobs.Job[] jobs = Jobs.Job.values();
      for (int i = 1; i < jobs.length; i++) {
         Jobs.Job option = jobs[i];
         int ry = cy + (i - 1) * 26;
         // the job held now can't be chosen again
         boolean open = level && option != job;
         boolean picked = this.jobPick == option;
         boolean hovered = open && this.over(x + PAD - 3, ry - 2, right + 3, ry + 22);
         if (picked || hovered) {
            g.fill(x + PAD - 3, ry - 2, right + 3, ry + 22, Ui.alpha(option.color, picked ? 0x38 : 0x1C));
         }
         if (picked) {
            g.renderOutline(x + PAD - 3, ry - 2, W - 2 * PAD + 6, 24, option.color);
         }
         g.fill(x + PAD, ry + 1, x + PAD + 2, ry + 19, open ? option.color : Ui.alpha(option.color, 0x60));
         Ui.text(g, this.font, Component.translatable(option.key()), x + PAD + 8, ry + 1, open ? option.color : Ui.DIM);
         Ui.text(g, this.font, Component.translatable(option.key() + ".desc"), x + PAD + 8, ry + 11, open ? Ui.DIM : Ui.FAINT);
         if (open) {
            this.hit(x + PAD - 3, ry - 2, right + 3, ry + 22, shift -> {
               this.jobPick = option;
               this.click(1.2F);
            });
         }
      }
      int by = cy + (jobs.length - 1) * 26 + 4;
      boolean ready = level && this.jobPick != Jobs.Job.NONE && this.jobPick != job;
      Component label = !level ? Component.translatable("gui.solo_leveling.job.locked", Jobs.JOB_LEVEL)
         : ready ? Component.translatable("gui.solo_leveling.job.begin", Component.translatable(this.jobPick.key()).getString().toUpperCase(Locale.ROOT)) : Component.translatable("gui.solo_leveling.job.choose");
      this.button(g, x + PAD, by, W - 2 * PAD, label, ready, ready ? this.jobPick.color : Ui.CYAN, () -> this.action(Actions.JOB_TRIAL, this.jobPick.ordinal(), 0));
      Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.job.hint", Jobs.TRIAL_KILLS, Jobs.TRIAL_ELITES), x + W / 2, by + 24, Ui.FAINT);
   }

   private static final int PATH_H = 80;

   /** A Mage's two paths side by side: the one walked is lit, the other a click away outside a fight. */
   private void paths(GuiGraphics g, PlayerData data, int x, int y) {
      int now = com.sololeveling.Support.is(data) ? 1 : 0;
      int w = (W - 2 * PAD - 8) / 2;
      for (int path = 0; path < 2; path++) {
         int px = x + PAD + path * (w + 8);
         int color = path == 1 ? Skills.Skill.MENDING_LIGHT.color : Jobs.Job.MAGE.color;
         boolean mine = path == now;
         boolean hovered = !mine && this.over(px, y, px + w, y + PATH_H);
         g.fillGradient(px, y, px + w, y + PATH_H, Ui.alpha(color, mine ? 0x3C : hovered ? 0x28 : 0x10), Ui.alpha(color, mine ? 0x10 : 0x06));
         g.renderOutline(px, y, w, PATH_H, mine ? color : Ui.alpha(color, hovered ? 0xC0 : 0x50));
         this.skillIcon(g, px + 6, y + 6, path == 1 ? Icons.MENDING_LIGHT : Icons.of(Skills.Skill.LAST_WORD), color, true);
         String key = com.sololeveling.Support.pathKey(path);
         Ui.text(g, this.font, Component.translatable(key), px + 31, y + 8, mine || hovered ? color : Ui.TEXT);
         Ui.text(g, this.font, Component.translatable(mine ? "path.solo_leveling.yours" : "path.solo_leveling.take"), px + 31, y + 18, mine ? Ui.TEXT : hovered ? Ui.CYAN : Ui.FAINT);
         for (int line = 1; line <= 4; line++) {
            Ui.text(g, this.font, Component.translatable(key + "." + line), px + 7, y + 23 + line * 11, mine || hovered ? Ui.TEXT : Ui.DIM);
         }
         if (!mine) {
            int to = path;
            this.hit(px, y, px + w, y + PATH_H, shift -> {
               this.click(1.2F);
               this.action(Actions.MAGE_PATH, to, 0);
            });
         }
      }
      boolean refused = com.sololeveling.Support.refused(data, this.minecraft.level.getGameTime());
      Ui.textCentered(g, this.font, Component.translatable(refused ? "path.solo_leveling.refused" : "path.solo_leveling.hint"), x + W / 2, y + PATH_H + 6, refused ? 0xFFFF8C9C : Ui.DIM);
   }

   // ---------------------------------------------------------------- party

   private int lookTicks;

   /** While the Party or Raids page is open the server is asked once a second how the party stands and who is near. */
   @Override
   public void tick() {
      super.tick();
      if (this.page != Page.PARTY && this.page != Page.RAIDS) {
         this.lookTicks = 0;
      } else if (this.lookTicks++ % 20 == 0) {
         PacketDistributor.sendToServer(new Net.Action(Actions.PARTY_LOOK, 0, 0));
      }
   }

   private void partyPage(GuiGraphics g, LocalPlayer player, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      Net.PartyState state = PartyClient.state;
      if (state.id() == 0) {
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.party.alone"), x + W / 2, cy + 3, Ui.DIM);
         this.button(g, x + PAD, cy + 17, W - 2 * PAD, Component.translatable("gui.solo_leveling.party.create"), true, Ui.CYAN,
            () -> this.action(Actions.PARTY_CREATE, 0, 0));
         int ly = this.guideHeading(g, x, cy + 46, "gui.solo_leveling.party.near");
         List<Net.PartyState.Near> near = PartyClient.near;
         if (near.isEmpty()) {
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.party.near.none", (int)Party.JOIN_RANGE), x + PAD, ly + 3, Ui.FAINT);
         }
         for (int i = 0; i < Math.min(near.size(), 6); i++) {
            Net.PartyState.Near n = near.get(i);
            int ry = ly + i * 18;
            if (this.over(x + PAD - 3, ry - 1, right + 3, ry + 15)) {
               g.fill(x + PAD - 3, ry - 1, right + 3, ry + 15, 0x204FD8FF);
            }
            g.fill(x + PAD, ry + 1, x + PAD + 2, ry + 13, n.open() != 0 ? Ui.CYAN : Ui.FAINT);
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.party.of", n.leader()), x + PAD + 7, ry + 3, n.open() != 0 ? Ui.TEXT : Ui.DIM);
            Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.party.size", n.size(), Party.MAX_SIZE), right - 116, ry + 3, Ui.TEXT);
            Ui.textRight(g, this.font, Component.translatable("hud.solo_leveling.hunt.distance", n.blocks()), right - 58, ry + 3, Ui.DIM);
            this.chip(g, right - 48, ry + 1, 48, Component.translatable(n.open() == 2 ? "gui.solo_leveling.party.asked" : n.open() != 0 ? "gui.solo_leveling.party.join" : "gui.solo_leveling.party.closed"), false,
               n.open() == 1, Ui.CYAN, () -> this.action(Actions.PARTY_JOIN, n.id(), 0));
         }
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.party.hint", (int)Party.JOIN_RANGE), x + PAD, y + H - 31, Ui.FAINT);
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.party.hint2", Party.MAX_SIZE), x + PAD, y + H - 20, Ui.FAINT);
         return;
      }
      boolean checking = (state.flags() & Net.PartyState.CHECKING) != 0;
      boolean engaged = (state.flags() & Net.PartyState.ENGAGED) != 0;
      java.util.UUID self = player.getUUID();
      List<Net.PartyState.Member> members = state.members();
      boolean lead = false;
      for (Net.PartyState.Member m : members) {
         lead |= m.id().equals(self) && m.is(Net.PartyState.LEADER);
      }
      int pitch = 33;
      int x0 = x + PAD - 3;
      int x1 = right + 3;
      for (int i = 0; i < Party.MAX_SIZE; i++) {
         int ry = cy + i * pitch;
         if (i >= members.size()) {
            g.renderOutline(x0, ry, x1 - x0, 29, 0xFF1F3348);
            Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.party.slot"), x + W / 2, ry + 11, Ui.FAINT);
            continue;
         }
         Net.PartyState.Member m = members.get(i);
         boolean me = m.id().equals(self);
         boolean online = m.is(Net.PartyState.ONLINE);
         Rank rank = PartyClient.rank(m.rank());
         int color = online ? rank.color : Ui.FAINT;
         g.fill(x0, ry, x1, ry + 29, me ? 0x284FD8FF : 0x30102840);
         g.renderOutline(x0, ry, x1 - x0, 29, Ui.alpha(color, me ? 0xD0 : 0x80));
         g.fill(x0, ry, x0 + 2, ry + 29, color);
         int nx = x + PAD + 6;
         if (m.is(Net.PartyState.LEADER)) {
            PartyClient.leaderMark(g, nx, ry + 4);
            nx += 9;
         }
         Ui.text(g, this.font, Component.literal(m.name()), nx, ry + 4, online ? Ui.TEXT : Ui.DIM);
         nx += this.font.width(m.name()) + 5;
         if (me) {
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.party.you"), nx, ry + 4, Ui.DIM);
            nx += this.font.width(Component.translatable("gui.solo_leveling.party.you")) + 5;
         }
         // the pets that are with them, after the name
         String pets = String.join(", ", PartyClient.pets.stream().filter(pet -> pet.owner().equals(m.id())).map(pet -> pet.name().getString()).toList());
         int petRoom = right - 80 - nx - 10;
         if (online && !pets.isEmpty() && petRoom > 20) {
            PartyClient.paw(g, nx, ry + 4, Vitals.MOUNT[0]);
            Ui.text(g, this.font, Component.literal(this.font.width(pets) > petRoom ? this.font.plainSubstrByWidth(pets, petRoom - 6) + ".." : pets), nx + 10, ry + 4, Ui.DIM);
         }
         if (online) {
            Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.party.level", m.level(), rank.name()), right, ry + 4, color);
         }
         int bx = x + PAD + 6;
         Component away = PartyClient.away(m);
         if (away != null) {
            Ui.text(g, this.font, away, bx, ry + 17, m.is(Net.PartyState.DOWN) ? PartyClient.RED : Ui.FAINT);
         } else {
            Ui.bar(g, bx, ry + 17, 120, 7, m.health(), 0xFFFF6B6B, 0xFFA02030);
            if (!me) {
               double dx = m.x() + 0.5 - player.getX();
               double dz = m.z() + 0.5 - player.getZ();
               Ui.text(g, this.font, Component.translatable("hud.solo_leveling.hunt.distance", (int)Math.round(Math.sqrt(dx * dx + dz * dz))), bx + 127, ry + 17, Ui.DIM);
            }
         }
         if (checking) {
            int answer = m.ready();
            PartyClient.mark(g, right - 9, ry + 16, answer);
            Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.party.answer." + Math.clamp(answer, 1, 3)), right - 14, ry + 17,
               answer == Party.YES ? PartyClient.GREEN : answer == Party.NO ? PartyClient.RED : Ui.DIM);
         } else if (lead && !me) {
            int index = i;
            this.chip(g, right - 52, ry + 15, 52, Component.translatable("gui.solo_leveling.party.remove"), false, true, PartyClient.RED,
               () -> this.action(Actions.PARTY_KICK, index, 0));
         }
      }
      int by = cy + Party.MAX_SIZE * pitch + 1;
      Ui.divider(g, x + PAD, right, by);
      int half = (W - 2 * PAD - 6) / 2;
      this.button(g, x + PAD, by + 7, half, Component.translatable(checking ? "gui.solo_leveling.party.checking" : "gui.solo_leveling.party.ready"),
         !checking && members.size() > 1, Ui.CYAN, () -> this.action(Actions.PARTY_READY, 0, 0));
      this.button(g, x + PAD + half + 6, by + 7, half, Component.translatable("gui.solo_leveling.party.leave"), true, PartyClient.RED,
         () -> this.action(Actions.PARTY_LEAVE, 0, 0));
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.party.share", (int)Party.SHARE_RANGE), x + PAD, by + 32, Ui.FAINT);
      Ui.text(g, this.font, Component.translatable(engaged ? "gui.solo_leveling.party.fighting" : "gui.solo_leveling.party.hint", (int)Party.JOIN_RANGE), x + PAD, by + 43,
         engaged ? Ui.GOLD : Ui.FAINT);
   }

   // ---------------------------------------------------------------- raids

   private void row(GuiGraphics g, int x, int y, String label, Component value, int color) {
      Ui.text(g, this.font, Component.translatable(label), x + PAD, y, Ui.DIM);
      Ui.text(g, this.font, value, x + PAD + 62, y, color);
   }

   /**
    * The entrance panel's map button: puts the raid's System line in chat again, with Xaero's waypoint click when that
    * mod is there (only the coordinates otherwise). Shown once the server has said where the raid is.
    */
   private void markButton(GuiGraphics g, PlayerData data, Raids.Info info, int right, int top) {
      String dimension = data.extra.getString("raid.mark.dim");
      if (dimension.isEmpty()) {
         return;
      }
      Component label = Component.translatable(RaidMarks.xaero() ? "gui.solo_leveling.raids.mark" : "gui.solo_leveling.raids.mark.chat");
      int w = this.font.width(label) + 12;
      int x0 = right - w;
      boolean hovered = this.over(x0, top, right, top + 14);
      g.fillGradient(x0, top, right, top + 14, Ui.alpha(Ui.GOLD, hovered ? 0x70 : 0x30), Ui.alpha(Ui.GOLD, hovered ? 0x40 : 0x0C));
      g.renderOutline(x0, top, w, 14, hovered ? Ui.BRIGHT : Ui.alpha(Ui.GOLD, 0xC0));
      Ui.textCentered(g, this.font, label, x0 + w / 2, top + 3, Ui.GOLD);
      this.hit(x0, top, right, top + 14, shift -> {
         RaidMarks.post(info.id(), dimension, data.num("raid.mark.x"), data.num("raid.mark.y"), data.num("raid.mark.z"), info.rank());
         this.click(1.1F);
      });
   }

   /** The raid the hunter stands before or is inside: its name and rank, what is known of it, and the way in. Returns where the page goes on. */
   private int raidPanel(GuiGraphics g, LocalPlayer player, PlayerData data, int x, int cy, int state) {
      int right = x + W - PAD;
      Raids.Info info = Raids.info(data);
      Rank rank = PartyClient.rank(info.rank());
      boolean inside = state == Raids.INSIDE;

      // the rank, large, in its own box
      int lw = 58;
      int lx = right - lw;
      g.fillGradient(lx, cy - 1, lx + lw, cy + 42, Ui.alpha(rank.color, 0x48), Ui.alpha(rank.color, 0x10));
      g.renderOutline(lx, cy - 1, lw, 43, rank.color);
      Ui.textScaled(g, this.font, Component.literal(rank.name()), lx + lw / 2.0F + 0.5F, cy + 5, 2.0F, rank.color);
      Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.raids.rank"), lx + lw / 2 + 1, cy + 28, Ui.TEXT);

      int room = W - 2 * PAD - lw - 10;
      float mid = x + PAD + room / 2.0F;
      Ui.textCentered(g, this.font, Component.translatable(inside ? "gui.solo_leveling.raids.inside" : "gui.solo_leveling.raids.entrance"), (int)mid, cy, Ui.DIM);
      String name = this.font.plainSubstrByWidth(Raids.title(info.id()).getString(), (int)(room / 1.5F));
      Ui.textScaled(g, this.font, Component.literal(name), mid, cy + 12, 1.5F, Ui.BRIGHT);
      com.sololeveling.Families.Family family = com.sololeveling.Families.Family.at(info.family());
      Ui.textCentered(g, this.font, Component.translatable(family == null ? "gui.solo_leveling.raids.family.mixed" : family.key()), (int)mid, cy + 30,
         family == null ? Ui.DIM : family.color);
      Ui.divider(g, x + PAD, right, cy + 48);

      int ry = cy + 55;
      if (!inside) {
         this.row(g, x, ry, "gui.solo_leveling.raids.grade", Component.empty(), Ui.TEXT);
         for (int i = 0; i < Raids.MAX_GRADE; i++) {
            boolean lit = i < info.grade();
            g.fill(x + PAD + 62 + i * 8, ry + 1, x + PAD + 68 + i * 8, ry + 7, lit ? rank.color : 0x60102030);
            g.renderOutline(x + PAD + 62 + i * 8, ry + 1, 6, 6, lit ? Ui.alpha(rank.color, 0xFF) : 0xFF3A566E);
         }
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.raids.grade." + Math.clamp(info.grade(), 1, Raids.MAX_GRADE)), x + PAD + 108, ry, Ui.TEXT);
         this.row(g, x, ry + 12, "gui.solo_leveling.raids.boss", Component.translatable(info.boss() ? "gui.solo_leveling.raids.boss.yes" : "gui.solo_leveling.raids.boss.no"),
            info.boss() ? Ui.GOLD : Ui.DIM);
         int size = PartyClient.state.members().size();
         this.row(g, x, ry + 24, "gui.solo_leveling.raids.party",
            size > 1 ? Component.translatable("gui.solo_leveling.raids.party.many", size) : Component.translatable("gui.solo_leveling.raids.party.alone"), Ui.TEXT);
         this.markButton(g, data, info, right, ry + 9);
         int back = Raids.backIn(data);
         if (back > 0) {
            // a cleared raid: no way in until it comes back
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.raids.cleared.rule"), x + PAD, ry + 39, Ui.FAINT);
            int bx = x + PAD;
            int bw = W - 2 * PAD;
            g.fillGradient(bx, ry + 52, bx + bw, ry + 69, Ui.alpha(Ui.GOLD, 0x30), Ui.alpha(Ui.GOLD, 0x0C));
            g.renderOutline(bx, ry + 52, bw, 17, Ui.alpha(Ui.GOLD, 0xA0));
            Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.raids.cleared.back", back), bx + bw / 2, ry + 57, Ui.GOLD);
            return ry + 78;
         }
         boolean above = info.rank() > Sys.rank(data).ordinal();
         Ui.text(g, this.font, above ? Component.translatable("gui.solo_leveling.raids.above", rank.name()) : Component.translatable("gui.solo_leveling.raids.rule", Raids.MAX_DEATHS),
            x + PAD, ry + 39, above ? PartyClient.RED : Ui.FAINT);
         this.button(g, x + PAD, ry + 52, W - 2 * PAD, Component.translatable(size > 1 ? "gui.solo_leveling.raids.enter.party" : "gui.solo_leveling.raids.enter"), true,
            rank.color, () -> this.action(Actions.RAID_ENTER, 0, 0));
         return ry + 78;
      }
      long time = player.level().getGameTime();
      this.row(g, x, ry, "hud.solo_leveling.raid.time", Component.literal(Raids.clock(time - data.time("raid.since"))), Ui.TEXT);
      this.row(g, x, ry + 12, "gui.solo_leveling.raids.monsters", Component.translatable("gui.solo_leveling.raids.alive", data.num("raid.mobs")), Ui.TEXT);
      this.row(g, x, ry + 24, "hud.solo_leveling.raid.kills", Component.literal(Integer.toString(data.num("raid.kills"))), Ui.TEXT);
      this.row(g, x, ry + 36, "hud.solo_leveling.raid.deaths", Component.empty(), Ui.TEXT);
      RaidHud.deaths(g, x + PAD + 62, ry + 37, data.num("raid.deaths"));
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.raids.rule.short"), x + PAD + 62 + 26, ry + 36, Ui.FAINT);
      int boss = data.num("raid.boss");
      if (boss == Raids.BOSS_ALIVE) {
         this.row(g, x, ry + 48, "gui.solo_leveling.raids.boss", Component.empty(), Ui.TEXT);
         int hp = data.num("raid.boss.hp");
         Ui.bar(g, x + PAD + 62, ry + 48, 140, 8, hp / 100.0F, 0xFFFF6B6B, 0xFFA02030);
         Ui.textRight(g, this.font, Component.literal(hp + "%"), right, ry + 48, Ui.TEXT);
      } else {
         this.row(g, x, ry + 48, "gui.solo_leveling.raids.boss",
            Component.translatable(boss == Raids.BOSS_DEAD ? "hud.solo_leveling.raid.boss.dead" : "gui.solo_leveling.raids.boss.no"), boss == Raids.BOSS_DEAD ? Ui.GOLD : Ui.DIM);
      }
      return ry + 66;
   }

   private void raidsPage(GuiGraphics g, LocalPlayer player, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      int state = Raids.state(data);
      int ly = state == Raids.NONE ? cy - 2 : this.raidPanel(g, player, data, x, cy, state);
      List<Raids.Entry> log = Raids.log(data);
      ly = this.guideHeading(g, x, ly, "gui.solo_leveling.raids.log");
      if (log.isEmpty()) {
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.raids.log.none"), x + PAD, ly + 3, Ui.FAINT);
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.raids.log.none2"), x + PAD, ly + 14, Ui.FAINT);
      }
      for (int i = 0; i < log.size() && ly + i * 13 + 11 <= y + H - 22; i++) {
         Raids.Entry entry = log.get(i);
         int ry = ly + 2 + i * 13;
         Rank rank = PartyClient.rank(entry.rank());
         PartyClient.mark(g, x + PAD, ry, entry.cleared() ? Party.YES : Party.NO);
         Ui.text(g, this.font, Component.literal(rank.name()), x + PAD + 14, ry + 1, rank.color);
         Ui.text(g, this.font, Component.literal(this.font.plainSubstrByWidth(Raids.title(entry.id()).getString(), 132)), x + PAD + 26, ry + 1, entry.cleared() ? Ui.TEXT : Ui.DIM);
         Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.raids.kills", entry.kills()), right - 46, ry + 1, Ui.DIM);
         Ui.textRight(g, this.font, Component.literal(Raids.clock(entry.ticks())), right, ry + 1, Ui.TEXT);
      }
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.raids.total", data.num("raid.cleared")), x + PAD, y + H - 20, Ui.FAINT);
   }

   // ---------------------------------------------------------------- bosses

   private static final int BOSS_ROW = 13;

   /** The boss ladder: every boss by name, grouped by mod, ticked once beaten. The list scrolls. */
   private void bossesPage(GuiGraphics g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      List<BossLadder.Row> rows = BossLadder.rows();
      net.minecraft.nbt.CompoundTag beaten = data.extra.getCompound("bosses");
      int done = 0;
      for (BossLadder.Row row : rows) {
         done += !row.heading() && beaten.getInt(row.id()) > 0 ? 1 : 0;
      }
      int total = BossLadder.count();
      Component tally = Component.translatable("gui.solo_leveling.bosses.beaten", done, total);
      Ui.text(g, this.font, tally, x + PAD, cy, Ui.TEXT);
      int barX = x + PAD + this.font.width(tally) + 10;
      Ui.bar(g, barX, cy + 2, right - barX, 5, total == 0 ? 0.0F : done / (float)total, 0xFFFFD866, 0xFFB8860B);
      int listTop = cy + 14;
      int listBottom = y + H - 24;
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.bosses.hint"), x + PAD, y + H - 20, Ui.FAINT);
      if (rows.isEmpty()) {
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.bosses.none"), x + PAD, listTop + 4, Ui.FAINT);
         return;
      }
      int view = listBottom - listTop;
      int content = rows.size() * BOSS_ROW;
      this.bossMax = Math.max(0, content - view);
      this.bossScroll = Math.clamp(this.bossScroll, 0, this.bossMax);
      int listRight = this.bossMax > 0 ? right - 8 : right;
      g.enableScissor(x + PAD - 2, listTop, right + 2, listBottom);
      for (int i = 0; i < rows.size(); i++) {
         int ry = listTop + i * BOSS_ROW - this.bossScroll;
         if (ry + BOSS_ROW < listTop || ry > listBottom) {
            continue;
         }
         BossLadder.Row row = rows.get(i);
         if (row.heading()) {
            Ui.text(g, this.font, row.name(), x + PAD, ry + 3, Ui.CYAN);
            Ui.divider(g, x + PAD + this.font.width(row.name()) + 6, listRight, ry + 7);
            continue;
         }
         int kills = beaten.getInt(row.id());
         if (kills > 0) {
            PartyClient.mark(g, x + PAD, ry + 1, Party.YES);
         } else {
            g.renderOutline(x + PAD, ry + 1, 9, 9, Ui.alpha(Ui.FAINT, 0xA0));
         }
         Ui.text(g, this.font, Component.literal(this.font.plainSubstrByWidth(row.name().getString(), 150)), x + PAD + 14, ry + 2, kills > 0 ? Ui.TEXT : Ui.DIM);
         if (row.health() > 0) {
            Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.bosses.hp", row.health()), listRight - 30, ry + 2, Ui.FAINT);
         }
         if (kills > 0) {
            Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.bosses.kills", kills), listRight, ry + 2, Ui.GOLD);
         }
      }
      g.disableScissor();
      if (this.bossMax > 0) {
         int thumb = Math.max(12, view * view / content);
         int ty = listTop + (view - thumb) * this.bossScroll / this.bossMax;
         g.fill(right - 2, listTop, right, listBottom, 0x30FFFFFF);
         g.fill(right - 2, ty, right, ty + thumb, Ui.CYAN);
      }
   }

   // ---------------------------------------------------------------- settings

   /** What this player's own screen shows of the party (docs/PARTY-PING.md) and of its enemies (docs/HEALTH-BARS.md): four switches and two sizes. */
   private void settingsPage(GuiGraphics g, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP + 2;
      cy = this.setting(g, x, cy, "ping", MarkSettings.PINGS);
      cy = this.setting(g, x, cy, "friends", MarkSettings.FRIENDS);
      cy = this.setting(g, x, cy, "head_bar", MarkSettings.HEAD_BAR);
      cy = this.setting(g, x, cy, "enemy_bars", MarkSettings.ENEMY_BARS);
      cy = this.sizes(g, x, cy, "size", MarkSettings.size(), MarkSettings.SIZE);
      cy = this.sizes(g, x, cy, "enemy_size", MarkSettings.enemySize(), MarkSettings.ENEMY_SIZE);
      Ui.divider(g, x + PAD, right, cy);
      int ky = cy + 6;
      int kx = PartyClient.keycap(g, this.font, x + PAD, ky, SoloLevelingClient.PING.getTranslatedKeyMessage(), Component.translatable("key.solo_leveling.ping"), Ui.CYAN);
      Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.settings.key"), Math.max(right, kx), ky + 2, Ui.DIM);
   }

   private int sizes(GuiGraphics g, int x, int y, String id, int now, net.neoforged.neoforge.common.ModConfigSpec.IntValue value) {
      int right = x + W - PAD;
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.settings." + id), x + PAD, y + 2, Ui.TEXT);
      for (int i = 0; i < 3; i++) {
         int size = i;
         this.chip(g, right - 156 + i * 53, y, 50, Component.translatable("gui.solo_leveling.settings.size." + i), now == i, true, Ui.CYAN, () -> {
            MarkSettings.set(value, size);
            this.click(1.2F);
         });
      }
      return y + 19;
   }

   private int setting(GuiGraphics g, int x, int y, String id, net.neoforged.neoforge.common.ModConfigSpec.BooleanValue value) {
      int right = x + W - PAD;
      boolean on = MarkSettings.on(value);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.settings." + id), x + PAD, y + 2, on ? Ui.TEXT : Ui.DIM);
      this.chip(g, right - 50, y, 50, Component.translatable(on ? "gui.solo_leveling.settings.on" : "gui.solo_leveling.settings.off"), on, true, Ui.CYAN, () -> {
         MarkSettings.set(value, !on);
         this.click(on ? 0.9F : 1.3F);
      });
      this.lines(g, "gui.solo_leveling.settings." + id + ".desc", x + PAD, y + 14);
      Ui.divider(g, x + PAD, right, y + 26);
      return y + 31;
   }

   private void lines(GuiGraphics g, String key, int x, int y) {
      for (net.minecraft.util.FormattedCharSequence line : this.font.split(Component.translatable(key), W - 2 * PAD)) {
         g.drawString(this.font, line, x, y, Ui.DIM, false);
         y += 10;
      }
   }

   @Override
   public boolean mouseScrolled(double mx, double my, double dx, double dy) {
      if (this.page == Page.BOSSES && dy != 0.0) {
         this.bossScroll = Math.clamp(this.bossScroll - (int)Math.round(dy * BOSS_ROW * 3), 0, this.bossMax);
         return true;
      }
      if (this.page == Page.RECORDS && dy != 0.0) {
         RecordsPage.scroll(dy);
         return true;
      }
      if (this.page == Page.SKILLS && dy != 0.0) {
         this.skillScroll = Math.clamp(this.skillScroll - (int)Math.round(dy * SKILL_ROW), 0, this.skillMax);
         return true;
      }
      return super.mouseScrolled(mx, my, dx, dy);
   }

   // ---------------------------------------------------------------- input

   @Override
   public boolean mouseClicked(double mx, double my, int button) {
      int[] track = this.skillTrack;
      if (button == 0 && this.page == Page.SKILLS && track != null && mx >= track[0] && mx < track[2] && my >= track[1] && my < track[3]) {
         // on the thumb: hold it where it was taken; on the track: the thumb's middle jumps there
         int thumbTop = track[1] + (track[3] - track[1] - track[4]) * this.skillScroll / Math.max(1, this.skillMax);
         this.skillDrag = my >= thumbTop && my < thumbTop + track[4] ? (int)my - thumbTop : track[4] / 2;
         this.dragSkills(my);
         return true;
      }
      if (button == 0) {
         for (Hit hit : List.copyOf(this.hits)) {
            if (hit.contains(mx, my)) {
               hit.action().accept(hasShiftDown());
               return true;
            }
         }
      }
      return super.mouseClicked(mx, my, button);
   }

   private void dragSkills(double my) {
      int[] track = this.skillTrack;
      if (track == null) {
         return;
      }
      int room = track[3] - track[1] - track[4];
      if (room > 0) {
         this.skillScroll = Math.clamp(Math.round((float)((my - this.skillDrag - track[1]) * this.skillMax / room)), 0, this.skillMax);
      }
   }

   @Override
   public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
      if (this.skillDrag >= 0) {
         this.dragSkills(my);
         return true;
      }
      return super.mouseDragged(mx, my, button, dx, dy);
   }

   @Override
   public boolean mouseReleased(double mx, double my, int button) {
      if (this.skillDrag >= 0 && button == 0) {
         this.skillDrag = -1;
         return true;
      }
      return super.mouseReleased(mx, my, button);
   }

   /** The status key closes the window it opened. */
   @Override
   public boolean keyPressed(int key, int scan, int mods) {
      // a window's own key closes it; the other window's key switches to that one
      boolean status = SoloLevelingClient.STATUS.matches(key, scan);
      if (status || SoloLevelingClient.BOARD.matches(key, scan)) {
         if (status == this.page.board()) {
            this.minecraft.setScreen(status ? new StatusScreen() : board());
         } else {
            this.onClose();
         }
         return true;
      }
      return super.keyPressed(key, scan, mods);
   }

   /** Blood Oath is paid in health and Last Word in all the mana there is: their rows say so instead of "0 MP". */
   private static String paidIn(String line, Skills.Skill skill) {
      return "gui.solo_leveling.skill." + line + (skill == Skills.Skill.BLOOD_OATH ? ".health" : skill == Skills.Skill.LAST_WORD ? ".all" : "");
   }
}
