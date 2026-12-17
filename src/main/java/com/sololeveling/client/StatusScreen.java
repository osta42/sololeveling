package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Jobs;
import com.sololeveling.Mastery;
import com.sololeveling.Net;
import com.sololeveling.Passives;
import com.sololeveling.Work;
import com.sololeveling.PlayerData;
import com.sololeveling.Quests;
import com.sololeveling.Rank;
import com.sololeveling.Shades;
import com.sololeveling.Skills;
import com.sololeveling.Stat;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The System window (K). One framed panel with a row of tabs; every page is drawn with fills and text only.
 * Pages register their clickable areas while they draw, so a button is one call.
 */
public class StatusScreen extends Screen {
   static final int W = 272;
   static final int H = 254;
   static final int PAD = 12;
   /** Where a page's content starts, below the title and the tabs. */
   static final int TOP = 46;
   private static final int ROW = 15;
   private static final int BUTTON = 11;
   private static final long OPEN_MS = 160L;

   public enum Page {
      STATUS, SKILLS, QUESTS, JOB, SHADES, MASTERY, WORK, GUIDE;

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

   private final long openedAt = System.currentTimeMillis();
   private final List<Hit> hits = new ArrayList<>();
   Page page;
   /** The self-test points at a row without a mouse; -1 in normal play. */
   int forcedHover = -1;
   private int mouseX;
   private int mouseY;

   public StatusScreen() {
      this(lastPage);
   }

   public StatusScreen(Page page) {
      super(Component.translatable("gui.solo_leveling.status"));
      this.page = page;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public boolean isInGameUi() {
      return true;
   }

   /** The world stays visible behind the panel: only a light dim, no blur. */
   @Override
   public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
      g.fill(0, 0, this.width, this.height, 0x50020812);
      this.minecraft.gui.hud.extractDeferredSubtitles();
   }

   private int left() {
      return (this.width - W) / 2;
   }

   private int top() {
      return Math.max(4, (this.height - H) / 2);
   }

   private boolean over(int x0, int y0, int x1, int y1) {
      return this.forcedHover < 0 && this.mouseX >= x0 && this.mouseX < x1 && this.mouseY >= y0 && this.mouseY < y1;
   }

   private void hit(int x0, int y0, int x1, int y1, java.util.function.Consumer<Boolean> action) {
      this.hits.add(new Hit(x0, y0, x1, y1, action));
   }

   private void click(float pitch) {
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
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
         case SHADES -> this.shadesPage(g, data, x, y);
         case MASTERY -> this.masteryPage(g, data, x, y);
         case WORK -> this.workPage(g, data, x, y);
         case GUIDE -> this.guidePage(g, x, y);
      }

      if (unfolding) {
         g.disableScissor();
      }
   }

   /** The row of page names; the open page is bright and underlined. */
   private void tabs(GuiGraphicsExtractor g, int x, int y) {
      Page[] pages = Page.values();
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
               lastPage = p;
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
      return data.rank(stat) < Stat.MAX_RANK && data.points >= Stat.cost(data.rank(stat));
   }

   private void statusPage(GuiGraphicsExtractor g, LocalPlayer player, PlayerData data, int x, int y) {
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
         Component chip = Component.translatable(running ? "gui.solo_leveling.trial.running" : "gui.solo_leveling.trial.begin", nextRank.name());
         int cx = x + PAD + 44 + this.font.width(Component.translatable("gui.solo_leveling.rank.value", rank.name())) + 6;
         int cw = this.font.width(chip) + 8;
         boolean hovered = !running && this.over(cx, cy + 9, cx + cw, cy + 20);
         g.fill(cx, cy + 9, cx + cw, cy + 20, Ui.alpha(nextRank.color, running ? 0x18 : hovered ? 0x70 : 0x38));
         g.outline(cx, cy + 9, cw, 11, Ui.alpha(nextRank.color, running ? 0x60 : 0xFF));
         Ui.text(g, this.font, chip, cx + 4, cy + 11, running ? Ui.DIM : hovered ? Ui.BRIGHT : nextRank.color);
         if (!running) {
            this.hit(cx, cy + 9, cx + cw, cy + 20, shift -> {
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
      int lw = 58;
      int lx = right - lw;
      int ly = cy - 1;
      g.fillGradient(lx, ly, lx + lw, ly + 43, 0x404FD8FF, 0x104FD8FF);
      g.outline(lx, ly, lw, 43, Ui.FRAME);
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
      this.bar(g, x, cy + 67, "gui.solo_leveling.mp", 0xFF6BA8FF, data.mana / maxMana, 0xFF6BA8FF, 0xFF2040B0,
         Component.literal((int)data.mana + " / " + (int)maxMana));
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
         Ui.textRight(g, this.font, Component.literal(Integer.toString(value)), x + 150, ry + 3, value > 0 ? stat.color : Ui.TEXT);
         Ui.text(g, this.font, Component.literal("/ " + Stat.MAX_RANK), x + 154, ry + 3, Ui.FAINT);
         boolean atMax = value >= Stat.MAX_RANK;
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
      Component hint = hover >= 0 ? Component.translatable(stats[hover].key() + ".desc") : Component.translatable("gui.solo_leveling.hint");
      Ui.text(g, this.font, hint, x + PAD, fy + 21, hover >= 0 ? stats[hover].color : Ui.FAINT);
   }

   private void info(GuiGraphicsExtractor g, int x, int y, String label, Component value, int color) {
      Ui.text(g, this.font, Component.translatable(label), x + PAD, y, Ui.DIM);
      Ui.text(g, this.font, value, x + PAD + 44, y, color);
   }

   private void bar(GuiGraphicsExtractor g, int x, int y, String label, int labelColor, float fraction, int light, int dark, Component value) {
      Ui.text(g, this.font, Component.translatable(label), x + PAD, y, labelColor);
      Ui.bar(g, x + PAD + 22, y, 140, 8, fraction, light, dark);
      Ui.textRight(g, this.font, value, x + W - PAD, y, Ui.TEXT);
   }

   /** The + button: a small framed square, bright when the next rank can be bought, lit when the mouse is on it. */
   private void plus(GuiGraphicsExtractor g, int x, int y, boolean enabled, boolean hovered) {
      int frame = enabled ? (hovered ? Ui.BRIGHT : Ui.CYAN) : 0xFF2A4258;
      int sign = enabled ? (hovered ? 0xFFFFFFFF : Ui.BRIGHT) : 0xFF3A566E;
      g.fill(x, y, x + BUTTON, y + BUTTON, enabled ? (hovered ? 0x904FD8FF : 0x384FD8FF) : 0x30102030);
      g.outline(x, y, BUTTON, BUTTON, frame);
      g.fill(x + 3, y + 5, x + 8, y + 6, sign);
      g.fill(x + 5, y + 3, x + 6, y + 8, sign);
   }

   /** Asks the server for one rank of the stat, or up to five with shift. Returns false when the next rank can't be bought. */
   boolean allocate(Stat stat, boolean five) {
      LocalPlayer player = this.minecraft.player;
      if (player == null || !canBuy(Sys.data(player), stat)) {
         return false;
      }
      ClientPacketDistributor.sendToServer(new Net.Allocate(stat.ordinal(), five ? 5 : 1));
      this.click(five ? 1.25F : 1.5F);
      return true;
   }

   // ---------------------------------------------------------------- mastery

   private void masteryPage(GuiGraphicsExtractor g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      Mastery.Weapon[] weapons = Mastery.Weapon.values();
      int pitch = 22;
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
   private int guideLine(GuiGraphicsExtractor g, int x, int y, Component name, int color, Component text) {
      Ui.text(g, this.font, name, x + PAD, y, color);
      Ui.text(g, this.font, text, x + PAD + 72, y, Ui.DIM);
      return y + 11;
   }

   private int guideHeading(GuiGraphicsExtractor g, int x, int y, String key) {
      Ui.text(g, this.font, Component.translatable(key), x + PAD, y + 2, Ui.CYAN);
      Ui.divider(g, x + PAD + this.font.width(Component.translatable(key)) + 6, x + W - PAD, y + 6);
      return y + 14;
   }

   private void guidePage(GuiGraphicsExtractor g, int x, int y) {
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
      };
   }

   private void workPage(GuiGraphicsExtractor g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      Work.Trade[] trades = Work.Trade.values();
      int pitch = 26;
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
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.work.hint2"), x + PAD, fy + 19, Ui.FAINT);
   }

   // ---------------------------------------------------------------- skills

   private void action(int op, int a, int b) {
      ClientPacketDistributor.sendToServer(new Net.Action(op, a, b));
      this.click(1.4F);
   }

   /** A small framed button with a short label; bright while {@code lit}. */
   private void chip(GuiGraphicsExtractor g, int x, int y, int w, Component label, boolean lit, boolean enabled, int color, Runnable action) {
      boolean hovered = enabled && this.over(x, y, x + w, y + 11);
      g.fill(x, y, x + w, y + 11, lit ? Ui.alpha(color, 0x70) : hovered ? Ui.alpha(color, 0x40) : 0x30102030);
      g.outline(x, y, w, 11, !enabled ? 0xFF2A4258 : lit || hovered ? color : Ui.alpha(color, 0x90));
      Ui.textCentered(g, this.font, label, x + w / 2 + 1, y + 2, !enabled ? 0xFF3A566E : lit || hovered ? Ui.TEXT : Ui.DIM);
      if (enabled) {
         this.hit(x, y, x + w, y + 11, shift -> action.run());
      }
   }

   private void skillsPage(GuiGraphicsExtractor g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      long time = this.minecraft.level.getGameTime();
      Skills.Skill[] skills = Skills.Skill.values();
      Component hover = null;
      int hoverColor = Ui.FAINT;
      // six skills in the room five had
      int pitch = 21;
      for (int i = 0; i < skills.length; i++) {
         Skills.Skill skill = skills[i];
         int ry = cy + i * pitch;
         int level = Skills.level(data, skill);
         boolean rowHover = this.forcedHover == i || this.over(x + PAD - 3, ry - 1, right + 3, ry + pitch - 3);
         if (rowHover) {
            g.fill(x + PAD - 3, ry - 2, right + 3, ry + pitch - 3, 0x204FD8FF);
            hover = Component.translatable(skill.key() + ".desc");
            hoverColor = skill.color;
         }
         // icon
         g.fillGradient(x + PAD, ry, x + PAD + 20, ry + 20, 0xC00A1C36, 0xC0030A16);
         g.fill(x + PAD + 1, ry + 1, x + PAD + 19, ry + 19, Ui.alpha(skill.color, level > 0 ? 0x30 : 0x10));
         g.outline(x + PAD, ry, 20, 20, level > 0 ? skill.color : 0xFF2A4258);
         Icons.draw(g, level > 0 ? Icons.of(skill) : Icons.LOCK, x + PAD + 4, ry + 4, level > 0 ? skill.color : 0xFF3A566E);
         int tx = x + PAD + 26;
         Component name = Component.translatable(skill.key());
         Ui.text(g, this.font, name, tx, ry + 1, level > 0 ? Ui.TEXT : Ui.DIM);
         if (level == 0) {
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.skill.locked", skill.unlockLevel), tx, ry + 11, Ui.FAINT);
            continue;
         }
         boolean maxed = level >= Skills.MAX_LEVEL;
         Ui.text(g, this.font, Component.translatable("hud.solo_leveling.level", level), tx + this.font.width(name) + 6, ry + 1, maxed ? Ui.GOLD : Ui.CYAN);
         Component second;
         if (maxed) {
            second = Component.translatable("gui.solo_leveling.skill.cost", Skills.manaCost(data, skill), trim(skill.cooldown / 20.0));
         } else if (level >= Skills.USE_CAP) {
            second = Component.translatable("gui.solo_leveling.skill.needs_rune");
         } else {
            second = Component.translatable("gui.solo_leveling.skill.uses", Skills.manaCost(data, skill), trim(skill.cooldown / 20.0), Skills.uses(data, skill),
               Skills.usesFor(level));
         }
         Ui.text(g, this.font, second, tx, ry + 11, Ui.DIM);
         // rune upgrade
         int sx = right - (Skills.SLOTS * 12 + (Skills.SLOTS - 1) * 2);
         if (!maxed && level >= Skills.USE_CAP) {
            boolean can = Skills.runes(data) > 0;
            int bx = tx + this.font.width(second) + 5;
            g.fill(bx, ry + 10, bx + 11, ry + 21, can ? 0x50FFD866 : 0x30102030);
            g.outline(bx, ry + 10, 11, 11, can ? Ui.GOLD : 0xFF2A4258);
            g.fill(bx + 3, ry + 15, bx + 8, ry + 16, can ? Ui.GOLD : 0xFF3A566E);
            g.fill(bx + 5, ry + 13, bx + 6, ry + 18, can ? Ui.GOLD : 0xFF3A566E);
            if (can) {
               this.hit(bx - 1, ry + 9, bx + 12, ry + 22, shift -> this.action(Actions.UPGRADE, skill.ordinal(), 0));
            }
         }
         // slot chips: the lit one is where the skill sits
         for (int s = 0; s < Skills.SLOTS; s++) {
            boolean here = Skills.slot(data, s) == skill;
            int slot = s;
            this.chip(g, sx + s * 14, ry + 5, 12, Component.literal(Integer.toString(s + 1)), here, true, skill.color,
               () -> this.action(Actions.ASSIGN, slot, here ? -1 : skill.ordinal()));
         }
      }
      int py = cy + skills.length * pitch;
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
      Ui.text(g, this.font, hover != null ? hover : Component.translatable("gui.solo_leveling.skill.hint"), x + PAD, fy + 6, hoverColor);
   }

   // ---------------------------------------------------------------- quests

   /** A wide framed button. */
   private void button(GuiGraphicsExtractor g, int x, int y, int w, Component label, boolean enabled, int color, Runnable action) {
      boolean hovered = enabled && this.over(x, y, x + w, y + 17);
      g.fillGradient(x, y, x + w, y + 17, enabled ? Ui.alpha(color, hovered ? 0x80 : 0x40) : 0x30102030, enabled ? Ui.alpha(color, hovered ? 0x50 : 0x18) : 0x30102030);
      g.outline(x, y, w, 17, enabled ? (hovered ? Ui.BRIGHT : color) : 0xFF2A4258);
      Ui.textCentered(g, this.font, label, x + w / 2, y + 5, enabled ? Ui.TEXT : 0xFF4E6C86);
      if (enabled) {
         this.hit(x, y, x + w, y + 17, shift -> action.run());
      }
   }

   /** A small square that is ticked when {@code done}. */
   private static void tick(GuiGraphicsExtractor g, int x, int y, boolean done) {
      g.fill(x, y, x + 9, y + 9, done ? 0x504FD8FF : 0x30102030);
      g.outline(x, y, 9, 9, done ? Ui.CYAN : 0xFF2A4258);
      if (done) {
         g.fill(x + 2, y + 4, x + 3, y + 6, Ui.BRIGHT);
         g.fill(x + 3, y + 5, x + 4, y + 7, Ui.BRIGHT);
         g.fill(x + 4, y + 4, x + 5, y + 6, Ui.BRIGHT);
         g.fill(x + 5, y + 3, x + 6, y + 5, Ui.BRIGHT);
         g.fill(x + 6, y + 2, x + 7, y + 4, Ui.BRIGHT);
      }
   }

   private void questsPage(GuiGraphicsExtractor g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      java.time.LocalDateTime now = java.time.LocalDateTime.now();
      long minutes = java.time.Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay()).toMinutes();
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.daily"), x + PAD, cy, Ui.CYAN);
      Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.quest.resets", minutes / 60, minutes % 60), right, cy, Ui.DIM);
      Quests.Task[] tasks = Quests.Task.values();
      for (int i = 0; i < tasks.length; i++) {
         Quests.Task task = tasks[i];
         int ry = cy + 17 + i * 28;
         boolean done = Quests.done(data, task);
         tick(g, x + PAD, ry, done);
         Ui.text(g, this.font, Component.translatable(task.key(), Quests.goal(data, task)), x + PAD + 14, ry + 1, done ? Ui.DIM : Ui.TEXT);
         Ui.textRight(g, this.font, Component.literal(Quests.progress(data, task) + " / " + Quests.goal(data, task)), right, ry + 1, done ? Ui.CYAN : Ui.TEXT);
         Ui.bar(g, x + PAD, ry + 13, W - 2 * PAD, 5, (float)Quests.progress(data, task) / Quests.goal(data, task), 0xFF7FE8FF, 0xFF1890C0);
      }
      int ry = cy + 17 + tasks.length * 28;
      Ui.divider(g, x + PAD, right, ry);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.reward"), x + PAD, ry + 7, Ui.CYAN);
      int half = (W - 2 * PAD) / 2;
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.reward.points", Quests.REWARD_POINTS), x + PAD, ry + 20, Ui.TEXT);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.reward.xp", Quests.rewardXp(data)), x + PAD + half, ry + 20, Ui.TEXT);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.reward.heal"), x + PAD, ry + 31, Ui.TEXT);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.reward.box"), x + PAD + half, ry + 31, Ui.TEXT);
      boolean claimed = Quests.claimed(data);
      boolean ready = Quests.allDone(data) && !claimed;
      this.button(g, x + PAD, ry + 47, W - 2 * PAD,
         Component.translatable(claimed ? "gui.solo_leveling.quest.claimed" : ready ? "gui.solo_leveling.quest.claim" : "gui.solo_leveling.quest.unfinished"), ready, Ui.CYAN,
         () -> this.action(Actions.QUEST_CLAIM, 0, 0));
      Ui.divider(g, x + PAD, right, ry + 71);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.streak", Quests.streak(data)), x + PAD, ry + 78, Quests.streak(data) > 0 ? Ui.GOLD : Ui.FAINT);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.quest.hint"), x + PAD, ry + 89, Ui.FAINT);
   }

   // ---------------------------------------------------------------- job

   /** The job picked on the page before the trial begins. */
   Jobs.Job jobPick = Jobs.Job.NONE;

   private void jobPage(GuiGraphicsExtractor g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      Jobs.Job job = Jobs.of(data);
      Jobs.Job trial = Jobs.trial(data);
      if (job != Jobs.Job.NONE || trial != Jobs.Job.NONE) {
         Jobs.Job shown = job != Jobs.Job.NONE ? job : trial;
         Ui.textCentered(g, this.font, Component.translatable(job != Jobs.Job.NONE ? "gui.solo_leveling.job.yours" : "gui.solo_leveling.job.trial"), x + W / 2, cy + 6, Ui.DIM);
         Ui.textScaled(g, this.font, Component.translatable(shown.key()), x + W / 2.0F, cy + 22, 2.0F, shown.color);
         Ui.textCentered(g, this.font, Component.translatable("title.solo_leveling." + shown.id()), x + W / 2, cy + 44, Ui.DIM);
         Ui.divider(g, x + PAD + 30, right - 30, cy + 58);
         Ui.textCentered(g, this.font, Component.translatable(shown.key() + ".desc"), x + W / 2, cy + 68, Ui.TEXT);
         if (job == Jobs.Job.NONE) {
            int ty = cy + 96;
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.job.kills"), x + PAD, ty, Ui.TEXT);
            Ui.textRight(g, this.font, Component.literal(Jobs.trialKills(data) + " / " + Jobs.TRIAL_KILLS), right, ty, Ui.TEXT);
            Ui.bar(g, x + PAD, ty + 12, W - 2 * PAD, 5, (float)Jobs.trialKills(data) / Jobs.TRIAL_KILLS, shown.color, Ui.alpha(shown.color, 0xA0));
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.job.elites"), x + PAD, ty + 28, Ui.TEXT);
            Ui.textRight(g, this.font, Component.literal(Jobs.trialElites(data) + " / " + Jobs.TRIAL_ELITES), right, ty + 28, Ui.TEXT);
            Ui.bar(g, x + PAD, ty + 40, W - 2 * PAD, 5, (float)Jobs.trialElites(data) / Jobs.TRIAL_ELITES, shown.color, Ui.alpha(shown.color, 0xA0));
            Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.job.trial.hint"), x + W / 2, ty + 62, Ui.FAINT);
         } else {
            Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.job.permanent"), x + W / 2, cy + 96, Ui.FAINT);
         }
         return;
      }
      boolean open = data.level >= Jobs.JOB_LEVEL;
      Jobs.Job[] jobs = Jobs.Job.values();
      for (int i = 1; i < jobs.length; i++) {
         Jobs.Job option = jobs[i];
         int ry = cy + (i - 1) * 26;
         boolean picked = this.jobPick == option;
         boolean hovered = open && this.over(x + PAD - 3, ry - 2, right + 3, ry + 22);
         if (picked || hovered) {
            g.fill(x + PAD - 3, ry - 2, right + 3, ry + 22, Ui.alpha(option.color, picked ? 0x38 : 0x1C));
         }
         if (picked) {
            g.outline(x + PAD - 3, ry - 2, W - 2 * PAD + 6, 24, option.color);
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
      int by = cy + 6 * 26 + 4;
      boolean ready = open && this.jobPick != Jobs.Job.NONE;
      Component label = !open ? Component.translatable("gui.solo_leveling.job.locked", Jobs.JOB_LEVEL)
         : ready ? Component.translatable("gui.solo_leveling.job.begin", Component.translatable(this.jobPick.key()).getString().toUpperCase(Locale.ROOT)) : Component.translatable("gui.solo_leveling.job.choose");
      this.button(g, x + PAD, by, W - 2 * PAD, label, ready, ready ? this.jobPick.color : Ui.CYAN, () -> this.action(Actions.JOB_TRIAL, this.jobPick.ordinal(), 0));
      Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.job.hint", Jobs.TRIAL_KILLS, Jobs.TRIAL_ELITES), x + W / 2, by + 24, Ui.FAINT);
   }

   // ---------------------------------------------------------------- shades

   private void shadesPage(GuiGraphicsExtractor g, PlayerData data, int x, int y) {
      int right = x + W - PAD;
      int cy = y + TOP;
      if (Jobs.of(data) != Jobs.Job.SUMMONER) {
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.shades.locked"), x + W / 2, cy + 70, Ui.DIM);
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.shades.locked2", Jobs.JOB_LEVEL), x + W / 2, cy + 83, Ui.FAINT);
         return;
      }
      java.util.List<Shades.Entry> roster = Shades.roster(data);
      int capacity = Shades.capacity(data);
      int out = data.num("shades.out");
      long time = this.minecraft.level.getGameTime();
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.shades.army", roster.size(), capacity), x + PAD, cy, Ui.CYAN);
      Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.shades.out", out), right, cy, out > 0 ? Jobs.Job.SUMMONER.color : Ui.DIM);
      for (int i = 0; i < 7; i++) {
         int ry = cy + 15 + i * 17;
         g.fill(x + PAD, ry, right, ry + 15, i < capacity ? 0x28102848 : 0x14102030);
         if (i >= roster.size()) {
            if (i < capacity) {
               Ui.text(g, this.font, Component.translatable("gui.solo_leveling.shades.empty"), x + PAD + 6, ry + 4, Ui.FAINT);
            }
            continue;
         }
         Shades.Entry entry = roster.get(i);
         g.fill(x + PAD, ry, x + PAD + 2, ry + 15, Jobs.Job.SUMMONER.color);
         Component name = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(entry.type()).map(net.minecraft.world.entity.EntityType::getDescription)
            .orElse(Component.literal(entry.type().toString()));
         Ui.text(g, this.font, name, x + PAD + 6, ry + 4, entry.boss() ? Ui.GOLD : Ui.TEXT);
         long rest = entry.restUntil() - time;
         Component state = rest > 0L ? Component.translatable("gui.solo_leveling.shades.resting", rest / 1200L, String.format(java.util.Locale.ROOT, "%02d", rest / 20L % 60L))
            : Component.translatable("gui.solo_leveling.shades.ready");
         Ui.textRight(g, this.font, state, right - 18, ry + 4, rest > 0L ? Ui.DIM : Ui.CYAN);
         // release
         int bx = right - 13;
         boolean hovered = this.over(bx, ry + 2, bx + 11, ry + 13);
         g.outline(bx, ry + 2, 11, 11, hovered ? 0xFFFF5C5C : 0xFF3A566E);
         for (int d = 0; d < 5; d++) {
            g.fill(bx + 3 + d, ry + 5 + d, bx + 4 + d, ry + 6 + d, hovered ? 0xFFFF8C8C : Ui.DIM);
            g.fill(bx + 7 - d, ry + 5 + d, bx + 8 - d, ry + 6 + d, hovered ? 0xFFFF8C8C : Ui.DIM);
         }
         int index = i;
         this.hit(bx, ry + 2, bx + 11, ry + 13, shift -> {
            // letting a shade go can't be undone, so it takes a shift-click
            if (shift) {
               this.action(Actions.SHADE_RELEASE, index, 0);
            }
         });
      }
      int by = cy + 15 + 7 * 17 + 4;
      this.button(g, x + PAD, by, W - 2 * PAD, Component.translatable(out > 0 ? "gui.solo_leveling.shades.dismiss" : "gui.solo_leveling.shades.call"),
         !roster.isEmpty(), Jobs.Job.SUMMONER.color, () -> this.action(Actions.SHADE_CALL, 0, 0));
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.shades.hint", SoloLevelingClient.BIND.getTranslatedKeyMessage()), x + PAD, by + 24, Ui.FAINT);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.shades.hint2", SoloLevelingClient.CALL.getTranslatedKeyMessage()), x + PAD, by + 35, Ui.FAINT);
   }

   // ---------------------------------------------------------------- input

   @Override
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (event.button() == 0) {
         for (Hit hit : List.copyOf(this.hits)) {
            if (hit.contains(event.x(), event.y())) {
               hit.action().accept(event.hasShiftDown());
               return true;
            }
         }
      }
      return super.mouseClicked(event, doubleClick);
   }

   /** The status key closes the window it opened. */
   @Override
   public boolean keyPressed(KeyEvent event) {
      if (SoloLevelingClient.STATUS.matches(event)) {
         this.onClose();
         return true;
      }
      return super.keyPressed(event);
   }
}
