package com.sololeveling.client;

import com.sololeveling.Mastery;
import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import com.sololeveling.Rank;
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
      STATUS, MASTERY;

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
         case MASTERY -> this.masteryPage(g, data, x, y);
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
      this.info(g, x, cy + 22, "gui.solo_leveling.job", none, Ui.DIM);
      this.info(g, x, cy + 33, "gui.solo_leveling.title", none, Ui.DIM);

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
