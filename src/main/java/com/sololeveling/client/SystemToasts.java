package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.event.ToastAddEvent;
import org.slf4j.Logger;

/**
 * Pop-ups in the System's look (owner, 2026-12-20, polish: pack-wide fit). Advancements become System boxes, queued with
 * the System's other messages; recipe unlocks and tutorial hints are not shown at all; every other pop-up, vanilla's or a
 * mod's, keeps its own content but is drawn on the System's panel: its background is left out (any texture with "toast"
 * in its name, or one that covers the whole pop-up) and dark text is lit so it reads on the dark panel.
 */
public final class SystemToasts {
   private static final Logger LOG = LogUtils.getLogger();
   private static Field advancement;
   private static boolean broken;
   /** How many pop-up frames have been drawn in the System frame; for the client self-test. */
   static int framed;

   private SystemToasts() {
   }

   /** On every pop-up the game is about to queue. */
   static void onAdd(ToastAddEvent event) {
      Toast toast = event.getToast();
      if (toast instanceof RecipeToast || toast instanceof TutorialToast) {
         event.setCanceled(true);
      } else if (toast instanceof AdvancementToast found) {
         AdvancementHolder holder = advancement(found);
         DisplayInfo display = holder == null ? null : holder.value().display().orElse(null);
         if (display != null) {
            event.setCanceled(true);
            SystemHud.push(message(display));
         }
      }
   }

   /** The System box for an advancement: its kind in the heading, its title, its description. */
   static SystemHud.Message message(DisplayInfo display) {
      boolean challenge = display.getType() == AdvancementType.CHALLENGE;
      return new SystemHud.Message(
         Component.translatable("system.solo_leveling.advancement.heading." + display.getType().getSerializedName()),
         display.getTitle(),
         display.getDescription(),
         challenge ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.PLAYER_LEVELUP,
         challenge ? 1.0F : 1.6F);
   }

   private static AdvancementHolder advancement(AdvancementToast toast) {
      if (broken) {
         return null;
      }
      try {
         if (advancement == null) {
            advancement = AdvancementToast.class.getDeclaredField("advancement");
            advancement.setAccessible(true);
         }
         return (AdvancementHolder)advancement.get(toast);
      } catch (ReflectiveOperationException | RuntimeException e) {
         broken = true;
         LOG.warn("[solo_leveling] can't read advancement pop-ups; they stay as they are", e);
         return null;
      }
   }

   /** Called by the mixin in place of {@code toast.render}: the System panel, then the pop-up drawn without its own background. */
   public static Toast.Visibility render(Toast toast, GuiGraphics g, ToastComponent component, long time) {
      int w = toast.width();
      int h = toast.height();
      // solid underneath: pop-ups sit over the level box, which must not show through
      g.fill(0, 0, w, h, 0xFF060B16);
      Ui.panel(g, 0, 0, w, h);
      SystemToasts.framed++;
      Framed framed = new Framed(component.getMinecraft(), g, w, h);
      Toast.Visibility visibility = toast.render(framed, component, time);
      framed.flush();
      return visibility;
   }

   /** Draws as the screen's graphics do, but leaves out the pop-up's background and lights dark text. */
   static final class Framed extends GuiGraphics {
      private final int w;
      private final int h;

      Framed(Minecraft mc, GuiGraphics g, int w, int h) {
         super(mc, g.bufferSource());
         this.pose().last().pose().set(g.pose().last().pose());
         this.pose().last().normal().set(g.pose().last().normal());
         this.w = w;
         this.h = h;
      }

      /** A background: a toast texture, or anything that covers nearly the whole pop-up from its corner. */
      boolean background(ResourceLocation texture, int x, int y, int width, int height) {
         return texture.getPath().contains("toast") || x <= 0 && y <= 0 && x + width >= this.w - 2 && y + height >= this.h - 2;
      }

      static int lit(int color) {
         int r = color >> 16 & 0xFF;
         int g = color >> 8 & 0xFF;
         int b = color & 0xFF;
         // text meant for a light background: too dark to read on the System's panel
         return r * 3 + g * 6 + b < 0x60 * 10 ? (color & 0xFF000000) | (Ui.TEXT & 0xFFFFFF) : color;
      }

      @Override
      public void blitSprite(ResourceLocation sprite, int x, int y, int blitOffset, int width, int height) {
         if (!this.background(sprite, x, y, width, height)) {
            super.blitSprite(sprite, x, y, blitOffset, width, height);
         }
      }

      /** Wide pop-ups draw their background in slices through this one. */
      @Override
      public void blitSprite(ResourceLocation sprite, int textureWidth, int textureHeight, int u, int v, int x, int y, int blitOffset, int width, int height) {
         if (!this.background(sprite, x, y, width, height)) {
            super.blitSprite(sprite, textureWidth, textureHeight, u, v, x, y, blitOffset, width, height);
         }
      }

      @Override
      public void blit(ResourceLocation texture, int x, int y, int blitOffset, float u, float v, int width, int height, int textureWidth, int textureHeight) {
         if (!this.background(texture, x, y, width, height)) {
            super.blit(texture, x, y, blitOffset, u, v, width, height, textureWidth, textureHeight);
         }
      }

      @Override
      public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int uWidth, int vHeight, int textureWidth, int textureHeight) {
         if (!this.background(texture, x, y, width, height)) {
            super.blit(texture, x, y, width, height, u, v, uWidth, vHeight, textureWidth, textureHeight);
         }
      }

      @Override
      public int drawString(Font font, String text, int x, int y, int color, boolean shadow) {
         return super.drawString(font, text, x, y, lit(color), shadow);
      }

      @Override
      public int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
         return super.drawString(font, text, x, y, lit(color), shadow);
      }
   }
}
