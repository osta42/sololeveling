package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

/**
 * The loading screen in the System's look, with rotating hunter tips (owner, 2026-12-19, polish: pack-wide fit). It
 * takes the place of Minecraft's loading overlay (resource reloads) and of NeoForge's startup overlay, keeping their
 * logic: the same reload, the same finish callback, the same fades, and for the startup one, the early window closed
 * and NeoForge's progress meter completed at the end. It extends {@link LoadingOverlay} because Minecraft checks for
 * that class. If the fields can't be read, the original overlay is left alone.
 */
public class SystemLoadingOverlay extends LoadingOverlay {
   private static final Logger LOG = LogUtils.getLogger();
   static final int TIPS = 13;
   private static final long TIP_MILLIS = 4500L;
   private static boolean failed;

   private final Minecraft minecraft;
   private final ReloadInstance reload;
   private final Consumer<Optional<Throwable>> onFinish;
   private final boolean fadeIn;
   /** NeoForge's early window and progress meter, for the startup overlay; null otherwise. */
   private final Object displayWindow;
   private final Object progressMeter;
   private float progress;
   private long fadeInStart = -1L;
   private long fadeOutStart = -1L;
   private final long started = Util.getMillis();
   private final int firstTip = (int)(System.nanoTime() % TIPS);

   SystemLoadingOverlay(Minecraft mc, ReloadInstance reload, Consumer<Optional<Throwable>> onFinish, boolean fadeIn, Object displayWindow, Object progressMeter) {
      super(mc, reload, onFinish, fadeIn);
      this.minecraft = mc;
      this.reload = reload;
      this.onFinish = onFinish;
      this.fadeIn = fadeIn;
      this.displayWindow = displayWindow;
      this.progressMeter = progressMeter;
   }

   /** Each frame: an overlay of Minecraft's or NeoForge's still showing is swapped for this one. */
   @SuppressWarnings("unchecked")
   static void swap(Minecraft mc) {
      Overlay overlay = mc.getOverlay();
      if (failed || overlay == null || overlay instanceof SystemLoadingOverlay) {
         return;
      }
      boolean vanilla = overlay.getClass() == LoadingOverlay.class;
      boolean startup = overlay.getClass().getName().equals("net.neoforged.neoforge.client.loading.NeoForgeLoadingOverlay");
      if (!vanilla && !startup) {
         return;
      }
      try {
         Class<?> owner = startup ? overlay.getClass() : LoadingOverlay.class;
         ReloadInstance reload = (ReloadInstance) read(owner, overlay, "reload");
         Consumer<Optional<Throwable>> onFinish = (Consumer<Optional<Throwable>>) read(owner, overlay, "onFinish");
         boolean fadeIn = !startup && (Boolean) read(LoadingOverlay.class, overlay, "fadeIn");
         Object window = startup ? read(owner, overlay, "displayWindow") : null;
         Object meter = startup ? read(owner, overlay, "progressMeter") : null;
         mc.setOverlay(new SystemLoadingOverlay(mc, reload, onFinish, fadeIn, window, meter));
      } catch (ReflectiveOperationException | RuntimeException e) {
         failed = true;
         LOG.warn("[solo_leveling] could not take over the loading screen; Minecraft's stays", e);
      }
   }

   private static Object read(Class<?> owner, Object target, String name) throws ReflectiveOperationException {
      Field field = owner.getDeclaredField(name);
      field.setAccessible(true);
      return field.get(target);
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      long now = Util.getMillis();
      if (this.fadeIn && this.fadeInStart == -1L) {
         this.fadeInStart = now;
      }
      float out = this.fadeOutStart > -1L ? (now - this.fadeOutStart) / 1000.0F : -1.0F;
      float in = this.fadeInStart > -1L ? (now - this.fadeInStart) / 500.0F : -1.0F;
      float alpha;
      if (out >= 1.0F) {
         if (this.minecraft.screen != null) {
            this.minecraft.screen.render(g, 0, 0, partialTick);
         }
         alpha = 1.0F - Mth.clamp(out - 1.0F, 0.0F, 1.0F);
      } else if (this.fadeIn) {
         if (this.minecraft.screen != null && in < 1.0F) {
            this.minecraft.screen.render(g, mouseX, mouseY, partialTick);
         }
         alpha = Mth.clamp(in, 0.15F, 1.0F);
      } else {
         alpha = 1.0F;
      }
      this.progress = Mth.clamp(this.progress * 0.95F + this.reload.getActualProgress() * 0.05F, 0.0F, 1.0F);
      meter("setAbsolute", Mth.ceil(this.progress * 1000));
      this.draw(g, now, alpha, out < 1.0F ? 1.0F - Mth.clamp(out, 0.0F, 1.0F) : 0.0F);
      if (out >= 2.0F) {
         meter("complete", -1);
         this.minecraft.setOverlay(null);
         this.closeWindow();
      }
      if (this.fadeOutStart == -1L && this.reload.isDone() && (!this.fadeIn || in >= 2.0F)) {
         this.fadeOutStart = Util.getMillis();
         try {
            this.reload.checkExceptions();
            this.onFinish.accept(Optional.empty());
         } catch (Throwable throwable) {
            this.onFinish.accept(Optional.of(throwable));
         }
         if (this.minecraft.screen != null) {
            this.minecraft.screen.init(this.minecraft, this.minecraft.getWindow().getGuiScaledWidth(), this.minecraft.getWindow().getGuiScaledHeight());
         }
      }
   }

   /** The void, the System header, the bar with its percent, and a tip; {@code barAlpha} fades the bar out first. */
   void draw(GuiGraphics g, long now, float alpha, float barAlpha) {
      int w = g.guiWidth();
      int h = g.guiHeight();
      int a = Math.round(alpha * 255.0F);
      if (alpha >= 1.0F) {
         SystemTitleScreen.Backdrop.draw(g, w, h, now);
      } else {
         g.fill(0, 0, w, h, Ui.alpha(0xFF03060E, a));
      }
      int barW = Math.min(320, w * 3 / 5);
      int x = (w - barW) / 2;
      int y = h / 2 + 4;
      int ba = Math.round(a * barAlpha);
      if (ba > 4) {
         // the bar: a dark track, a glow round it, the cyan fill with a bright leading edge
         g.fill(x - 2, y - 2, x + barW + 2, y + 6, Ui.alpha(0xFF4FD8FF, ba / 8));
         g.fill(x - 1, y - 1, x + barW + 1, y + 5, Ui.alpha(0xFF2FA8E0, ba / 2));
         g.fill(x, y, x + barW, y + 4, Ui.alpha(0xFF06101E, ba));
         int filled = Math.round(barW * this.progress);
         if (filled > 0) {
            g.fillGradient(x, y, x + filled, y + 4, Ui.alpha(0xFF7FE8FF, ba), Ui.alpha(0xFF2FA8E0, ba));
            g.fill(x + filled - 1, y - 1, x + filled + 1, y + 5, Ui.alpha(0xFFFFFFFF, ba));
         }
      }
      Font font = this.minecraft.font;
      if (!fontReady(font) || ba <= 4) {
         return;
      }
      int ta = Math.round(ba * Mth.clamp((now - this.started) / 400.0F, 0.0F, 1.0F));
      if (ta <= 4) {
         return;
      }
      g.drawString(font, Component.translatable("title.solo_leveling.system"), x, y - 24, Ui.alpha(Ui.CYAN, ta), true);
      g.drawString(font, Component.translatable("loading.solo_leveling.preparing"), x, y - 13, Ui.alpha(Ui.TEXT, ta), true);
      String percent = Math.round(this.progress * 100.0F) + "%";
      g.drawString(font, percent, x + barW - font.width(percent), y - 13, Ui.alpha(Ui.BRIGHT, ta), true);
      // the tip: changes every few seconds, fading through
      long index = (now - this.started) / TIP_MILLIS;
      float phase = (now - this.started) % TIP_MILLIS / (float)TIP_MILLIS;
      float tipFade = Mth.clamp(Math.min(phase / 0.08F, (1.0F - phase) / 0.08F), 0.0F, 1.0F);
      int tipA = Math.round(ta * tipFade);
      if (tipA > 4) {
         Component label = Component.translatable("loading.solo_leveling.tip");
         // the keys as the hunter has bound them (QC 2026-12-21: the tips named the default keys)
         Component tip = Component.translatable("loading.solo_leveling.tip." + (int)((this.firstTip + index) % TIPS), SoloLevelingClient.DODGE.getTranslatedKeyMessage(),
            SoloLevelingClient.PARRY.getTranslatedKeyMessage(), SoloLevelingClient.STATUS.getTranslatedKeyMessage(), SoloLevelingClient.BOARD.getTranslatedKeyMessage(),
            SoloLevelingClient.SKILL_SET.getTranslatedKeyMessage());
         int lineW = font.width(label) + 6 + font.width(tip);
         int tx = (w - lineW) / 2;
         g.drawString(font, label, tx, y + 16, Ui.alpha(Ui.GOLD, tipA), true);
         g.drawString(font, tip, tx + font.width(label) + 6, y + 16, Ui.alpha(Ui.DIM, tipA), true);
      }
   }

   /** Whether the font has loaded: before it has, every letter is the same missing-glyph box. */
   static boolean fontReady(Font font) {
      return font.width("i") != font.width("\uE000");
   }

   private void meter(String method, int value) {
      if (this.progressMeter == null) {
         return;
      }
      try {
         if (value >= 0) {
            this.progressMeter.getClass().getMethod(method, int.class).invoke(this.progressMeter, value);
         } else {
            this.progressMeter.getClass().getMethod(method).invoke(this.progressMeter);
         }
      } catch (ReflectiveOperationException | RuntimeException e) {
         LOG.debug("[solo_leveling] progress meter: {}", e.toString());
      }
   }

   private void closeWindow() {
      if (this.displayWindow == null) {
         return;
      }
      try {
         this.displayWindow.getClass().getMethod("close").invoke(this.displayWindow);
      } catch (ReflectiveOperationException | RuntimeException e) {
         LOG.warn("[solo_leveling] could not close the early loading window", e);
      }
   }
}
