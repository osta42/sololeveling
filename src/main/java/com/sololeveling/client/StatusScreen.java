package com.sololeveling.client;

import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import com.sololeveling.Rank;
import com.sololeveling.Stat;
import com.sololeveling.Sys;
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

/** The status window (K): who the hunter is, their bars, and the five stats with a + button each. Drawn with fills only. */
public class StatusScreen extends Screen {
   static final int W = 272;
   static final int H = 240;
   private static final int PAD = 12;
   private static final int STATS_Y = 130;
   private static final int ROW = 15;
   private static final int BUTTON = 11;
   private static final long OPEN_MS = 160L;

   private final long openedAt = System.currentTimeMillis();
   /** The self-test points at a row without a mouse; -1 in normal play. */
   int forcedHover = -1;

   public StatusScreen() {
      super(Component.translatable("gui.solo_leveling.status"));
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

   private int buttonX() {
      return this.left() + W - PAD - BUTTON;
   }

   private int rowY(int row) {
      return this.top() + STATS_Y + row * ROW;
   }

   /** The stat row under the point, or -1. */
   private int rowAt(double mouseX, double mouseY) {
      if (this.forcedHover >= 0) {
         return this.forcedHover;
      }
      int x = this.left();
      if (mouseX < x + PAD - 2 || mouseX >= x + W - PAD + 2) {
         return -1;
      }
      for (int i = 0; i < Stat.values().length; i++) {
         if (mouseY >= this.rowY(i) && mouseY < this.rowY(i) + ROW - 1) {
            return i;
         }
      }
      return -1;
   }

   private boolean onButton(int row, double mouseX, double mouseY) {
      int bx = this.buttonX();
      int by = this.rowY(row) + 1;
      return mouseX >= bx - 1 && mouseX < bx + BUTTON + 1 && mouseY >= by - 1 && mouseY < by + BUTTON + 1;
   }

   private static boolean canBuy(PlayerData data, Stat stat) {
      return data.rank(stat) < Stat.MAX_RANK && data.points >= Stat.cost(data.rank(stat));
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
      LocalPlayer player = this.minecraft.player;
      if (player == null) {
         return;
      }
      PlayerData data = Sys.data(player);
      Rank rank = Rank.of(data.level);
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
      Ui.textScaled(g, this.font, this.title, x + W / 2.0F, y + 8, 1.5F, Ui.BRIGHT);
      Ui.divider(g, x + PAD, right, y + 25);

      // who
      Component none = Component.translatable("gui.solo_leveling.none");
      this.info(g, x, y + 32, "gui.solo_leveling.name", player.getName(), Ui.TEXT);
      this.info(g, x, y + 43, "gui.solo_leveling.rank", Component.translatable("gui.solo_leveling.rank.value", rank.name()), rank.color);
      this.info(g, x, y + 54, "gui.solo_leveling.job", none, Ui.DIM);
      this.info(g, x, y + 65, "gui.solo_leveling.title", none, Ui.DIM);

      // level, large, in its own box
      int lw = 58;
      int lx = right - lw;
      int ly = y + 31;
      g.fillGradient(lx, ly, lx + lw, ly + 43, 0x404FD8FF, 0x104FD8FF);
      g.outline(lx, ly, lw, 43, Ui.FRAME);
      Ui.textScaled(g, this.font, Component.literal(Integer.toString(data.level)), lx + lw / 2.0F + 0.5F, ly + 6, 2.0F, Ui.TEXT);
      Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.level"), lx + lw / 2 + 1, ly + 29, Ui.CYAN);

      Ui.divider(g, x + PAD, right, y + 80);

      // bars
      float maxHealth = player.getMaxHealth();
      float maxMana = Sys.maxMana(data);
      boolean maxed = data.level >= Sys.MAX_LEVEL;
      long need = Sys.xpForLevel(data.level);
      this.bar(g, x, y + 87, "gui.solo_leveling.hp", 0xFFFF6B6B, player.getHealth() / maxHealth, 0xFFFF6B6B, 0xFFA02030,
         Component.literal(Mth.ceil(player.getHealth()) + " / " + Mth.ceil(maxHealth)));
      this.bar(g, x, y + 99, "gui.solo_leveling.mp", 0xFF6BA8FF, data.mana / maxMana, 0xFF6BA8FF, 0xFF2040B0,
         Component.literal((int)data.mana + " / " + (int)maxMana));
      this.bar(g, x, y + 111, "gui.solo_leveling.xp", Ui.CYAN, maxed ? 1.0F : (float)data.xp / need, 0xFF7FE8FF, 0xFF1890C0,
         maxed ? Component.translatable("gui.solo_leveling.max") : Component.literal(data.xp + " / " + need));

      Ui.divider(g, x + PAD, right, y + 124);

      // stats
      int hover = this.rowAt(mouseX, mouseY);
      Stat[] stats = Stat.values();
      for (int i = 0; i < stats.length; i++) {
         Stat stat = stats[i];
         int ry = this.rowY(i);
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
         Ui.textRight(g, this.font, cost, this.buttonX() - 8, ry + 3, atMax ? Ui.GOLD : Ui.DIM);
         if (!atMax) {
            this.plus(g, this.buttonX(), ry + 1, canBuy(data, stat), this.forcedHover < 0 && this.onButton(i, mouseX, mouseY));
         }
      }

      Ui.divider(g, x + PAD, right, y + STATS_Y + stats.length * ROW + 2);

      // footer: points to spend, and either what the hovered stat does or how to spend faster
      int fy = y + STATS_Y + stats.length * ROW + 9;
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.points"), x + PAD, fy, Ui.TEXT);
      Ui.textRight(g, this.font, Component.literal(Integer.toString(data.points)), right, fy, data.points > 0 ? Ui.CYAN : Ui.DIM);
      Component hint = hover >= 0 ? Component.translatable(stats[hover].key() + ".desc") : Component.translatable("gui.solo_leveling.hint");
      Ui.text(g, this.font, hint, x + PAD, fy + 12, hover >= 0 ? Ui.alpha(stats[hover].color, 0xFF) : Ui.FAINT);

      if (unfolding) {
         g.disableScissor();
      }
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
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, five ? 1.25F : 1.5F));
      return true;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (event.button() == 0) {
         Stat[] stats = Stat.values();
         for (int i = 0; i < stats.length; i++) {
            if (this.onButton(i, event.x(), event.y())) {
               this.allocate(stats[i], event.hasShiftDown());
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
