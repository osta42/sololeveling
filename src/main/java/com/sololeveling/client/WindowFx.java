package com.sololeveling.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * System windows open and close like the System's own (look and feel 5, owner's quiz 2026-12-20): every screen this
 * mod draws unfolds from a line across its middle while a scan line sweeps down it, and folds back to a line as it
 * closes, with the System's open and close sounds.
 */
final class WindowFx {
   static final long UNFOLD = 180L;
   static final long SCAN = 300L;
   static final long FOLD = 170L;
   private static Screen opened;
   private static long openedAt;
   private static long closedAt;
   private static boolean pushed;

   private WindowFx() {
   }

   /** The screens this mod draws, the title screen apart (it has its own entrance). */
   static boolean system(Screen screen) {
      return screen instanceof StatusScreen || screen instanceof SpireScreen || screen instanceof CampScreen || screen instanceof CampRespawnScreen;
   }

   static void onInit(ScreenEvent.Init.Post event) {
      Screen screen = event.getScreen();
      // a resize or a page change re-inits the same window: it opens only once
      if (system(screen) && screen != opened) {
         opened = screen;
         openedAt = System.currentTimeMillis();
         SystemSounds.play(SystemSounds.Cue.OPEN);
      }
   }

   static void onClosing(ScreenEvent.Closing event) {
      if (system(event.getScreen())) {
         opened = null;
         closedAt = System.currentTimeMillis();
         SystemSounds.play(SystemSounds.Cue.CLOSE);
      }
   }

   static void onRenderPre(ScreenEvent.Render.Pre event) {
      long t = System.currentTimeMillis() - openedAt;
      if (event.getScreen() != opened || t >= UNFOLD) {
         return;
      }
      // unfold: squashed to a line about the middle, opening out, fading in
      float p = t / (float)UNFOLD;
      float open = 1.0F - (1.0F - p) * (1.0F - p) * (1.0F - p);
      GuiGraphics g = event.getGuiGraphics();
      float mid = g.guiHeight() / 2.0F;
      g.pose().pushPose();
      g.pose().translate(0.0F, mid, 0.0F);
      g.pose().scale(1.0F, Math.max(0.02F, open), 1.0F);
      g.pose().translate(0.0F, -mid, 0.0F);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, Math.min(1.0F, 0.25F + p));
      pushed = true;
   }

   static void onRenderPost(ScreenEvent.Render.Post event) {
      GuiGraphics g = event.getGuiGraphics();
      if (pushed) {
         pushed = false;
         g.pose().popPose();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
      long t = System.currentTimeMillis() - openedAt;
      if (event.getScreen() != opened || t >= SCAN) {
         return;
      }
      // the scan line: a bright line with a soft trail sweeping down the window as it opens
      float p = t / (float)SCAN;
      int y = Math.round(g.guiHeight() * (1.0F - (1.0F - p) * (1.0F - p)));
      int fade = (int)(255 * (1.0F - p * p));
      g.fill(0, y, g.guiWidth(), y + 1, Ui.alpha(0xC8F4FF, fade));
      for (int i = 1; i <= 8; i++) {
         g.fill(0, y - i * 2, g.guiWidth(), y - i * 2 + 2, Ui.alpha(0x4FD8FF, fade * (9 - i) / 40));
      }
   }

   /** On the HUD after a System window closes: the window folding back to a line that shrinks to nothing. */
   static void renderFold(GuiGraphics g) {
      long t = System.currentTimeMillis() - closedAt;
      if (t >= FOLD || closedAt == 0L) {
         return;
      }
      float p = t / (float)FOLD;
      int w = g.guiWidth(), h = g.guiHeight();
      int half = Math.round(h * 0.35F * (1.0F - p) * (1.0F - p));
      int mid = h / 2;
      int a = (int)(150 * (1.0F - p));
      g.fill(0, mid - half, w, mid + half, Ui.alpha(0x02060C, a / 2));
      int lineW = Math.round(w * (1.0F - p * p));
      g.fill((w - lineW) / 2, mid - 1, (w + lineW) / 2, mid + 1, Ui.alpha(0xC8F4FF, (int)(255 * (1.0F - p))));
   }
}
