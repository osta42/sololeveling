package com.sololeveling.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * The title screen in the System's look (owner, 2026-12-19, polish: pack-wide fit). The System void behind it (deep
 * blue-black, a slow grid, drifting motes); the Minecraft logo; one System window on the left with a welcome line and
 * the menu as rows. Every function of the vanilla screen is kept: singleplayer, multiplayer (with its safety warning),
 * mods, options, language, accessibility, quit, the credits link and NeoForge's version lines. Realms is left out.
 */
public class SystemTitleScreen extends Screen {
   static final int PANEL_W = 256;
   static final int ROW_H = 20;
   private static final Component CREDITS = Component.translatable("title.credits");
   private final LogoRenderer logo = new LogoRenderer(false);
   private long openedAt;

   public SystemTitleScreen() {
      super(Component.translatable("narrator.screen.title"));
   }

   /** Swaps the vanilla title screen for this one whenever the game opens it. */
   static void onOpening(ScreenEvent.Opening event) {
      if (event.getNewScreen() != null && event.getNewScreen().getClass() == TitleScreen.class) {
         event.setNewScreen(new SystemTitleScreen());
      }
   }

   @Override
   protected void init() {
      if (this.openedAt == 0L) {
         this.openedAt = System.currentTimeMillis();
      }
      int x = this.left();
      int y = this.menuTop();
      boolean multiplayer = this.minecraft.allowsMultiplayer();
      this.addRenderableWidget(new Row(x, y, Component.translatable("menu.singleplayer"), "I", () -> this.minecraft.setScreen(new SelectWorldScreen(this))));
      Row online = this.addRenderableWidget(new Row(x, y + ROW_H, Component.translatable("menu.multiplayer"), "II",
         () -> this.minecraft.setScreen(this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this))));
      online.active = multiplayer;
      this.addRenderableWidget(new Row(x, y + ROW_H * 2, Component.translatable("fml.menu.mods"), "III",
         () -> this.minecraft.setScreen(new net.neoforged.neoforge.client.gui.ModListScreen(this))));
      this.addRenderableWidget(new Row(x, y + ROW_H * 3, Component.translatable("menu.options"), "IV",
         () -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options))));
      // language and accessibility: one row, two halves
      int half = (PANEL_W - 24) / 2;
      this.addRenderableWidget(new Row(x, y + ROW_H * 4, half + 12, Component.translatable("options.language"), "",
         () -> this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()))));
      this.addRenderableWidget(new Row(x + half + 12, y + ROW_H * 4, PANEL_W - 24 - half - 12, Component.translatable("title.solo_leveling.accessibility"), "",
         () -> this.minecraft.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options))));
      this.addRenderableWidget(new Row(x, y + ROW_H * 5 + 6, Component.translatable("menu.quit"), "", this.minecraft::stop).quit());
      int creditsW = this.font.width(CREDITS);
      this.addRenderableWidget(new PlainTextButton(this.width - creditsW - 4, this.height - 12, creditsW, 10, CREDITS,
         button -> this.minecraft.setScreen(new CreditsAndAttributionScreen(this)), this.font));
   }

   /** The left edge of the window and the logo. */
   int left() {
      return Math.max(16, Math.min(48, this.width / 12));
   }

   int logoTop() {
      return Math.max(8, this.height / 2 - 132);
   }

   int panelTop() {
      return this.logoTop() + 52;
   }

   int menuTop() {
      return this.panelTop() + 34;
   }

   int panelHeight() {
      return 34 + ROW_H * 6 + 6 + 8;
   }

   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      Backdrop.draw(g, this.width, this.height, System.currentTimeMillis());
      this.window(g);
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.render(g, mouseX, mouseY, partialTick);
      float in = Mth.clamp((System.currentTimeMillis() - this.openedAt) / 600.0F, 0.0F, 1.0F);
      int x = this.left();
      // the Minecraft logo, centred over the window
      this.logo.renderLogo(g, (x + PANEL_W / 2) * 2, in, this.logoTop());
      int y = this.panelTop();
      Font font = this.font;
      g.drawString(font, Component.translatable("title.solo_leveling.system"), x + 10, y + 7, Ui.CYAN, true);
      g.drawString(font, Component.translatable("title.solo_leveling.welcome", this.minecraft.getUser().getName()), x + 10, y + 19, Ui.TEXT, true);
      // NeoForge's version lines, bottom left, as the vanilla screen shows them
      net.neoforged.neoforge.internal.BrandingControl.forEachLine(true, true,
         (line, text) -> g.drawString(font, text, 4, this.height - (10 + line * (font.lineHeight + 1)), Ui.DIM, false));
   }

   @Override
   protected void renderMenuBackground(GuiGraphics g) {
   }

   @Override
   public void renderTransparentBackground(GuiGraphics g) {
   }

   /** Drawn with the background: the window, behind the rows. */
   void window(GuiGraphics g) {
      int x = this.left();
      int y = this.panelTop();
      Ui.panel(g, x, y, PANEL_W, this.panelHeight());
      g.fill(x + 10, y + 31, x + PANEL_W - 10, y + 32, Ui.alpha(Ui.CYAN, 0x60));
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   /** The void behind the title screen and the loading screen: gradient, slow grid, drifting motes, vignette. */
   static final class Backdrop {
      private Backdrop() {
      }

      static void draw(GuiGraphics g, int w, int h, long millis) {
         g.fillGradient(0, 0, w, h, 0xFF050A16, 0xFF02040A);
         // a glow low on the screen, as if light came from below
         g.fillGradient(0, h / 2, w, h, 0x00102A4A, 0x40103A66);
         // the grid, drifting slowly down and to the left
         int cell = 32;
         int ox = (int)(millis / 120L % cell);
         int oy = (int)(millis / 90L % cell);
         for (int gx = -cell + ox; gx < w; gx += cell) {
            g.fill(gx, 0, gx + 1, h, 0x0E4FD8FF);
         }
         for (int gy = -cell + oy; gy < h; gy += cell) {
            g.fill(0, gy, w, gy + 1, 0x0E4FD8FF);
         }
         // motes: 60 of them, each rising at its own speed and twinkling
         for (int i = 0; i < 60; i++) {
            long seed = i * 2654435761L;
            float sx = (seed >>> 8 & 0xFFFF) / 65535.0F;
            float speed = 4.0F + (seed >>> 24 & 0xFF) / 255.0F * 10.0F;
            float phase = (seed >>> 32 & 0xFFFF) / 65535.0F;
            float t = millis / 1000.0F;
            int mx = Math.round(sx * w + (float)Math.sin(t * 0.4F + i) * 6.0F);
            int my = Math.round(h - ((t * speed + phase * h) % (h + 20.0F)) + 10.0F);
            int alpha = (int)(70 + 60 * Math.sin(t * 2.0F + i * 1.7F));
            int size = i % 7 == 0 ? 2 : 1;
            g.fill(mx, my, mx + size, my + size, Ui.alpha(i % 5 == 0 ? Ui.BRIGHT : Ui.CYAN, Math.clamp(alpha, 10, 140)));
         }
         // vignette
         int edge = Math.max(24, w / 10);
         g.fillGradient(0, 0, w, h / 6, 0x90000000, 0x00000000);
         g.fillGradient(0, h - h / 6, w, h, 0x00000000, 0x90000000);
         for (int i = 0; i < edge; i += 2) {
            int a = (int)(0x60 * (1.0F - i / (float)edge));
            g.fill(i, 0, i + 2, h, a << 24);
            g.fill(w - i - 2, 0, w - i, h, a << 24);
         }
      }
   }

   /** A menu row: a numeral, the label, and on hover or focus a cyan bar, a lit band and an arrow. */
   final class Row extends AbstractButton {
      private final Runnable action;
      private final String numeral;
      private boolean quit;

      Row(int x, int y, Component label, String numeral, Runnable action) {
         this(x, y, PANEL_W - 24, label, numeral, action);
      }

      Row(int x, int y, int w, Component label, String numeral, Runnable action) {
         super(x + 12, y, w, ROW_H - 2, label);
         this.action = action;
         this.numeral = numeral;
      }

      Row quit() {
         this.quit = true;
         return this;
      }

      @Override
      public void onPress() {
         this.action.run();
      }

      @Override
      protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
         Font font = Minecraft.getInstance().font;
         boolean lit = this.active && (this.isHovered() || this.isFocused());
         int accent = this.quit ? 0xFFFF6A6A : Ui.CYAN;
         int x = this.getX();
         int y = this.getY();
         if (lit) {
            g.fillGradient(x, y, x + this.width, y + this.height, Ui.alpha(accent, 0x38), Ui.alpha(accent, 0x10));
            g.fill(x, y, x + 2, y + this.height, accent);
            g.drawString(font, "\u203a", x + this.width - 10, y + (this.height - 8) / 2, accent, true);
         } else {
            g.fill(x, y + this.height - 1, x + this.width, y + this.height, 0x182FA8E0);
         }
         int tx = x + 8;
         if (!this.numeral.isEmpty()) {
            g.drawString(font, this.numeral, tx, y + (this.height - 8) / 2, lit ? accent : Ui.FAINT, false);
            tx += 22;
         }
         int color = !this.active ? Ui.FAINT : lit ? Ui.BRIGHT : (this.quit ? 0xFFE0A0A0 : Ui.TEXT);
         g.drawString(font, this.getMessage(), tx + (lit ? 2 : 0), y + (this.height - 8) / 2, color, true);
      }

      @Override
      protected void updateWidgetNarration(NarrationElementOutput output) {
         this.defaultButtonNarrationText(output);
      }
   }
}
